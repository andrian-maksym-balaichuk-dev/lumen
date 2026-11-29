package sk.mpage.lumen

import android.os.Build
import android.os.StrictMode

internal fun installStrictMode() {
    StrictMode.setThreadPolicy(
        StrictMode.ThreadPolicy
            .Builder()
            .detectAll()
            .apply { if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) permitExplicitGc() }
            .penaltyLog()
            .build(),
    )
    StrictMode.setVmPolicy(
        StrictMode.VmPolicy
            .Builder()
            .detectAll()
            .penaltyLog()
            .build(),
    )
}
