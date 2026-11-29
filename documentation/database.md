# Database and local storage

Lumen stores data in three places: **Room** (`lumen.db`) for games and the category cache,
**DataStore** (`user_prefs`) for the profile and settings, and **files** for the running game and
the custom avatar. Everything is observed as a `Flow`, so the UI updates whenever the data changes.

## Room

### ER diagram

[Link to diagram](https://mermaid.live/edit#pako:eNqtVd9v2jAQ_lcsP20SZeU3ibQHBOnE2rVdk0pbhWR5iUksJXZmO2sZ8L_vnBBaIGwvy1Ps7-6789139hqHMmLYxUzNOI0VzRYCwff1cf5EfM_353e3aLO5uJBr2PP8ANZkEgTel_sAuWiBE6rRO7CZeTde4KHpxJ9OZt77Ba54ppPA-3T38B1tZLtdcrzhtf48-iBoxpAWNNeJNC0kJLq6rv0P7NfVnv3mt8DrPSAeofvr1-3A-xagGPhIUQC0wI-3c0i7ZtubZHBoQMOUas1DtEEZVdQkUry1rGOE1LBYqhUpGUWRpvRHytBHRMXqhHlvbE91hEV8ueRhkZrVEfCzYNpwKYhZ5ew0AW2oMiwi1ED8uYClMCjTTbkuueA6-bttGTKVIU1JBNmC3Y1dzOz_3L9roo0KKI9NULNQikifWlChn5kihkPtMw2cusiQXKJyQ-dMGNKcsZEGEqkr0MAcSqVYaEgoC2FO4WclRVyBVk4iTIuI6TKuLExzyAo7x6ghIiM5UyFrgumvmOxOm-mjqjIREcWoBiGVwLZW8dHk_FvJ-2QYKBQKD_BVA5xLzW3d9lJHz9wkb7xOGv-qNfZi_od4DzVbbsm87CUk9dmHudVGcRGjlGtzOi-77lYVPQI1SwGzai7Rw-nbdbGpwVyTHW9z818FeUbH5wdoe3SvneskOE_u56ihAYe1rZ2K3M7i-bC4hWPFI-waVbAWzpjKqF3iMoEFNgkDWmyvVMi-eLkIZSqVdbeuORVPUma1t5JFnGB3SVMNqyr07vrfm4CUmZraCcHuqF9SYHeNX7Dbvxy2-_1BdzByep3uoNMdtvAKu-Nuezjs9Jxeb3Q5GPWd8baFf5dBL9uj7rjjOOOeM3A6zriFWcSNVF-qp6d8gbZ_ALYD9g8)

```mermaid
erDiagram
    QUIZ_SESSION ||--o{ QUESTION_ATTEMPT : "has (ON DELETE CASCADE)"
    CATEGORY |o..o{ QUIZ_SESSION : "id/name snapshot, no FK"
    QUIZ_SESSION {
        INTEGER id PK
        TEXT game_uuid "UNIQUE"
        TEXT mode "classic | marathon"
        INTEGER category_id "nullable = any"
        TEXT category_name
        TEXT difficulty
        TEXT question_type
        INTEGER started_at "Instant ms"
        INTEGER finished_at "Instant ms"
        TEXT local_date "LocalDate ISO"
        INTEGER duration_seconds
        INTEGER answer_time_ms "sum of time_spent_ms"
        INTEGER total_questions
        INTEGER correct_count
        INTEGER wrong_count "includes timeouts"
        INTEGER timeout_count
        INTEGER score_percent
        INTEGER avg_answer_ms
        TEXT end_reason
    }
    QUESTION_ATTEMPT {
        INTEGER id PK
        INTEGER session_id FK
        INTEGER position "UNIQUE with session_id"
        TEXT question_text
        TEXT category_name
        TEXT difficulty
        TEXT type
        TEXT options "JSON string list"
        TEXT correct_answer
        TEXT selected_answer "nullable = timeout"
        INTEGER is_correct
        INTEGER time_spent_ms
        INTEGER answered_at "Instant ms"
    }
    CATEGORY {
        INTEGER id PK "API id"
        TEXT name
        INTEGER updated_at "Instant ms"
    }
```

### Tables

- **`quiz_session`**: one row per finished game, with its configuration, timestamps, duration and
  totals.
- **`question_attempt`**: one row per question asked in a game (the 1:N relation). It stores the
  question, the options in the order they were shown, the correct answer, the player's answer
  (`null` for a timeout) and the time spent.
- **`category`**: a cache of the Open Trivia DB category list.

### Writing a finished game

`QuizSessionDao.insertFinishedGame` runs in one `@Transaction`:

1. If a session with the same `game_uuid` exists, it returns that ID with `alreadySaved = true`.
   A save repeated after process death or a retry therefore never creates a duplicate.
2. For a marathon it reads the previous best (`MAX(correct_count)`) before inserting, so the
   result screen can say "new personal best" without a race.
3. It inserts the session and then all attempts with the new session ID. Both inserts use
   `OnConflictStrategy.ABORT`; any failure rolls back the whole game, so there is never a session
   without its answers.

### Reading

| Query | Used by | Index |
|---|---|---|
| Newest first, optional category and mode filter | History (default) | `finished_at`, `(category_id, finished_at)` |
| Best score first | History sort | `score_percent` |
| Fastest first | History sort | `duration_seconds` |
| Session with all attempts (`@Relation`) | Session detail, results | `question_attempt(session_id, position)` |
| `DISTINCT local_date` where `score_percent >= 80` | Streak | `local_date` |
| `MAX(correct_count)` for marathons | Personal best | `(mode, correct_count)` |
| Played categories (`DISTINCT category_id, category_name`) | History filter | `(category_id, finished_at)` |

Sorting and filtering happen in SQL, not in Kotlin, so the list stays fast with thousands of games.

### Derived data

The streak and the marathon personal best have **no table of their own**. They are computed from
`quiz_session` on every emission, so they can never disagree with the history.

### Conventions

- Type converters store `Instant` as epoch milliseconds, `LocalDate` as ISO text, enums by their
  stable code and string lists (the shown options) as JSON.
- `local_date` is the day in the player's time zone when the game ended, fixed at save time. The
  streak uses it, so a later time zone change never moves a game to another day.
- The schema is exported to `core/database/schemas/` (`exportSchema = true`) for review and future
  migrations. The current version is 1.
- DAOs are only used by the local data sources in `core:database`; repositories in `core:data` map
  entities to domain models, so nothing above the data layer sees an entity.

## DataStore

One Preferences DataStore file, `user_prefs`, observed as a `Flow` by the repositories.

| Key | Type | Meaning |
|---|---|---|
| `profile_name` | String | Player name |
| `profile_avatar` | String | `preset:<key>` or the custom avatar file name |
| `onboarded` | Boolean | Onboarding finished |
| `theme_mode` | String | `system`, `light` or `dark` |
| `dynamic_color` | Boolean | Use wallpaper colors |
| `reduce_motion` | String | Unset follows the system; otherwise on or off |
| `reduce_transparency` | Boolean | Solid surfaces instead of glass |
| `notif_streak` | Boolean | Streak reminders on |
| `notif_inactivity` | Boolean | Come-back reminders on |
| `last_quiz_config` | String | JSON of the last `QuizConfig` |
| `session_token`, `session_token_at` | String, Long | Open Trivia DB token and when it was issued (valid 6 h) |
| `last_active_at`, `first_launched_at` | Long | App usage for the come-back reminder |
| `last_streak_reminder_date` | String | Day of the last streak reminder (one per day) |
| `last_inactivity_reminder_at` | Long | Time of the last come-back reminder (one per 3 days) |

The app language is not in DataStore: Android stores it per app through `LocaleManager`.

## Files

| File | Contents | Written |
|---|---|---|
| `files/active_game.json` | Checkpoint of the running game: `QuizState`, the question buffer and the seen IDs, plus the boot count | After every game action, with `AtomicFile` |
| `files/avatars/avatar_<time>.jpg` | The custom avatar copied from the gallery | Once, through a `.part` file that is renamed when complete; the previous custom avatar is deleted |

The checkpoint is deleted when the game finishes or is quit, and rejected after a reboot.

