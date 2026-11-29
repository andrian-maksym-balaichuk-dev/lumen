# Features and rules

The exact behaviour of every feature in Lumen. Screenshots are in
[screenshots.md](screenshots.md).

## Game modes

| | Classic | Marathon |
|---|---|---|
| Questions | 10 | Until the first mistake |
| Time per question | 15 s | 15 s |
| Ends | After the 10th answer | On the first wrong answer or timeout, or when no unseen question is left (a win) |
| Saved | Every answer | Every answer, including the one that ended the run |

- The quiz configuration is the mode, the difficulty (any, easy, medium, hard), the question type
  (multiple choice or true/false) and the category (any or one Open Trivia DB category). The last
  configuration is remembered.
- The timer starts when the question is fully on screen, not while it animates in, and it does not
  run while the app is in the background.
- Answer options are shuffled for both question types. HTML entities from the API are decoded.
- When a question is answered (or times out), the correct option is highlighted, the result is
  announced to TalkBack and the next question follows after a short reveal.
- Leaving a running game asks for confirmation. A quit game is not saved.
- If settings have too few questions, the game shows "Not enough questions" with an Exit button.
  The second try with the same settings fails instantly without a request.

## Questions and the network

- Open Trivia DB allows one request every 5 seconds per IP, so every call is spaced 5.1 s apart.
- A session token, kept for 6 hours, makes sure the same question is not asked twice. When all
  questions for some settings have been seen, the token is reset in the background and the cycle
  starts again.
- The marathon keeps a buffer of up to 60 questions and loads 50 more when 10 remain, so the player
  rarely waits. If the connection is lost and the buffer runs out, the game waits without running the
  timer and offers Retry or Quit and discard.
- Errors are shown in words, not codes: offline, timeout, rate limited, not enough questions, server
  error.

## Streak: 7 in a row

- A day **qualifies** when at least one finished game that day scored **80 % or more**
  (`correct * 100 / total`, rounded down; for a marathon, correct / answered). One such game is
  enough, even after weaker games that day.
- The **current streak** is the run of qualifying days ending today or yesterday. It resets after a
  missed day and keeps counting past 7.
- Every full 7 days inside a run count as one **completed challenge**, so a 14-day run counts as two.
- The streak is **at risk** when it ended yesterday and today has no qualifying game yet. The Awards
  tab then shows a badge.
- The streak is calculated from the stored games every time, never stored separately, so it cannot
  drift from the history. The current date updates at midnight and when the time zone changes.

## Marathon personal best

- The personal best is the highest number of correct answers in a single marathon.
- Beating it shows "New personal best" with confetti on Results and posts a notification on the
  *Achievements* channel that opens that game's results.

## Reminders

A background check runs about every 4 hours and posts at most one notification:

| Order | Condition | Result |
|---|---|---|
| 1 | Notifications not allowed | Nothing |
| 2 | Between 22:00 and 09:00 | Nothing (quiet hours) |
| 3 | Come-back reminders on, the app not opened for 3+ days, none sent in the last 3 days | "New questions are waiting, <name>" |
| 4 | Streak reminders on, 17:00 to 22:00, no qualifying game today, none sent today | "Keep your streak alive" (or "Start your 7-day challenge") |

- Saving a qualifying game removes a pending streak reminder.
- Notification permission is asked after an explainer at the end of onboarding, or when a reminder
  switch is turned on in Profile.
- *Run reminder check now* in Profile runs the same check immediately (ignoring quiet hours and the
  evening window) and shows queued, checking and the result.

## Settings

| Setting | Options |
|---|---|
| Theme | System, light, dark |
| Language | System, English, Slovak (also in Android Settings → Apps → Lumen → Language) |
| Match wallpaper colors | Material You dynamic color on/off |
| Reduce transparency | Solid surfaces instead of glass blur |
| Reduce motion | No shaking, drifting or confetti; follows the system setting by default |
| Streak and come-back reminders | On/off |

## Definitions

- **Duration**: monotonic time from the first fully visible question to the last answer or timeout.
  Results, history, the share text and the *Fastest* sort use it.
- **Answer time**: the sum of the per-question times. The average answer time is based on it.
- **Wrong** includes timeouts; the number of timeouts is shown separately.
- **Accuracy / score**: `correct * 100 / total`, rounded down.

## How to verify with the APK

| Feature | Steps |
|---|---|
| Reminder | Profile → *Run reminder check now*. The subtitle shows queued, checking, the result and the next periodic check |
| Personal best | Play a marathon and miss early, then beat that score: confetti on Results and an *Achievements* notification |
| Offline | Airplane mode on the Play tab shows a banner and disables Start; during a marathon, once the buffer runs out, Retry or Quit and discard appear |
| Not enough questions | Vehicles, Easy, True/False: "Not enough questions" with Exit; the second try is instant |
| Process death | Start a game, send the app to the background, run `adb shell am kill sk.mpage.lumen`, reopen: the same question continues with its original deadline |
| Language | Profile → Language → Slovenčina: the whole UI switches immediately |
