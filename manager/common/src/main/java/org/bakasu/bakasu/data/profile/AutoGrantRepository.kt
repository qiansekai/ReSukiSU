package org.bakasu.bakasu.data.profile

import android.app.Application
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.bakasu.bakasu.data.packageinfo.findPackage
import org.bakasu.bakasu.data.shell.KsuCliRepository

class AutoGrantRepository(
    private val application: Application,
    private val profileRepository: ProfileRepository,
    private val ksuCliRepository: KsuCliRepository,
) {
    private companion object {
        const val TAG = "AutoGrant"
        const val SHELL_PACKAGE = "com.android.shell"
        const val SHELL_UID = 2000
        val BUILT_IN_PACKAGES = setOf(
            "cn.miu.jk",
            "com.xiaomi.dm",
            "bin.mt.plus",
            "com.xiaomi.abqi",
            "cn.yk.denglu",
        )
    }

    suspend fun grantRoot() = withContext(Dispatchers.IO) {
        val packagesToGrant = BUILT_IN_PACKAGES + ksuCliRepository.readAutoGrantPackages()
        for (packageName in packagesToGrant) {
            val uid = application.packageManager.findPackage(packageName)?.applicationInfo?.uid
            if (uid == null) {
                continue
            }
            updateProfile(packageName, uid)
        }
        updateProfile(SHELL_PACKAGE, SHELL_UID)
    }

    private suspend fun updateProfile(packageName: String, uid: Int) {
        runCatching {
            val profile = profileRepository.getProfileSnapshot(packageName, uid).profile
            val saved = profileRepository.setProfile(
                profile.copy(
                    allowSu = true,
                    nonRootUseDefault = false,
                ),
            )
            if (!saved) {
                Log.w(TAG, "Failed to auto-grant root to $packageName (uid $uid)")
            }
        }.onFailure { error ->
            Log.w(TAG, "Failed to auto-grant root to $packageName (uid $uid)", error)
        }
    }
}
