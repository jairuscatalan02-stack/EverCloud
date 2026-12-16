package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class OsFamily(val displayName: String, val shortBadge: String) {
    IOS("iPhone · iOS", "iOS"),
    ANDROID("Android Flagship", "Android"),
    GAMING("Gaming 144Hz", "Gaming"),
    TABLET("Fold & Tablet", "Tablet");

    companion object {
        fun fromRaw(raw: String): OsFamily =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ANDROID
    }
}

enum class PhoneStatus(val label: String) {
    RUNNING("Online · ∞"),
    STANDBY("Standby"),
    REBOOTING("Rebooting");

    companion object {
        fun fromRaw(raw: String): PhoneStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: RUNNING
    }
}

@Keep
@IgnoreExtraProperties
data class CloudPhone(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val profileId: String = "iphone_16_pro_max",
    val osFamily: String = OsFamily.IOS.name,
    val deviceModel: String = "iPhone 16 Pro Max",
    val osVersion: String = "iOS 18.4",
    val region: String = "Singapore",
    val ramGb: Long = 12L,
    val storageGb: Long = 256L,
    val refreshHz: Long = 120L,
    val status: String = PhoneStatus.RUNNING.name,
    val foreverMode: Boolean = true,
    val darkAppearance: Boolean = true,
    val wallpaperIndex: Long = 0L,
    val installedApps: List<String> = DEFAULT_CLOUD_APPS,
    val notesText: String = "EverCloud instance running 24/7 with zero time limit.",
    val uptimeMinutes: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedOsFamily: OsFamily get() = OsFamily.fromRaw(osFamily)
    val parsedStatus: PhoneStatus get() = PhoneStatus.fromRaw(status)

    companion object {
        val DEFAULT_CLOUD_APPS = listOf(
            "Browser",
            "Terminal",
            "Notes",
            "Calculator",
            "App Library",
            "Settings"
        )
    }
}

@Keep
@IgnoreExtraProperties
data class PhoneSnapshot(
    @DocumentId val id: String = "",
    val userId: String = "",
    val phoneId: String = "",
    val phoneName: String = "",
    val deviceModel: String = "",
    val osFamily: String = OsFamily.IOS.name,
    val label: String = "",
    val installedApps: List<String> = emptyList(),
    val notesText: String = "",
    val sizeMb: Long = 420L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedOsFamily: OsFamily get() = OsFamily.fromRaw(osFamily)
}

data class DeviceProfile(
    val id: String,
    val modelName: String,
    val osFamily: OsFamily,
    val osVersion: String,
    val chipName: String,
    val defaultRamGb: Long,
    val defaultStorageGb: Long,
    val defaultRefreshHz: Long,
    val highlight: String
)

data class CloudRegion(
    val name: String,
    val code: String,
    val pingMs: Int
)

data class VirtualAppCatalogItem(
    val name: String,
    val category: String,
    val description: String,
    val sizeMb: Int,
    val preinstalled: Boolean = false
)

object CloudCatalog {
    val deviceProfiles: List<DeviceProfile> = listOf(
        DeviceProfile(
            id = "iphone_16_pro_max",
            modelName = "iPhone 16 Pro Max",
            osFamily = OsFamily.IOS,
            osVersion = "iOS 18.4",
            chipName = "A18 Pro Cloud",
            defaultRamGb = 12L,
            defaultStorageGb = 256L,
            defaultRefreshHz = 120L,
            highlight = "Dynamic Island · ProMotion 120Hz · Metal GPU"
        ),
        DeviceProfile(
            id = "iphone_15_pro",
            modelName = "iPhone 15 Pro",
            osFamily = OsFamily.IOS,
            osVersion = "iOS 18.2",
            chipName = "A17 Pro Cloud",
            defaultRamGb = 8L,
            defaultStorageGb = 256L,
            defaultRefreshHz = 120L,
            highlight = "Titanium Frame · Spatial Cloud Audio"
        ),
        DeviceProfile(
            id = "iphone_se_classic",
            modelName = "iPhone SE Classic",
            osFamily = OsFamily.IOS,
            osVersion = "iOS 17.6",
            chipName = "A16 Bionic Cloud",
            defaultRamGb = 6L,
            defaultStorageGb = 128L,
            defaultRefreshHz = 60L,
            highlight = "Compact Retina · Ultra-Low Bandwidth"
        ),
        DeviceProfile(
            id = "pixel_9_pro_xl",
            modelName = "Pixel 9 Pro XL",
            osFamily = OsFamily.ANDROID,
            osVersion = "Android 16",
            chipName = "Tensor G4 Cloud",
            defaultRamGb = 16L,
            defaultStorageGb = 512L,
            defaultRefreshHz = 120L,
            highlight = "Stock Android 16 · Root-Optional Sandbox"
        ),
        DeviceProfile(
            id = "galaxy_s25_ultra",
            modelName = "Galaxy S25 Ultra",
            osFamily = OsFamily.ANDROID,
            osVersion = "Android 16 · One UI",
            chipName = "Snapdragon 8 Elite",
            defaultRamGb = 16L,
            defaultStorageGb = 512L,
            defaultRefreshHz = 120L,
            highlight = "DeX Ready · Quad-HD+ Virtual Canvas"
        ),
        DeviceProfile(
            id = "rog_phone_9_pro",
            modelName = "ROG Phone 9 Pro",
            osFamily = OsFamily.GAMING,
            osVersion = "Android 15 · X-Mode",
            chipName = "Adreno Cloud 144Hz",
            defaultRamGb = 24L,
            defaultStorageGb = 1024L,
            defaultRefreshHz = 144L,
            highlight = "144Hz Gaming Stream · Zero Thermal Throttle"
        ),
        DeviceProfile(
            id = "galaxy_z_fold_6",
            modelName = "Galaxy Z Fold 6",
            osFamily = OsFamily.TABLET,
            osVersion = "Android 15 · Dual",
            chipName = "Snapdragon Cloud",
            defaultRamGb = 16L,
            defaultStorageGb = 512L,
            defaultRefreshHz = 120L,
            highlight = "Wide Multitasking Canvas · Split Apps"
        ),
        DeviceProfile(
            id = "ipad_pro_m4",
            modelName = "iPad Pro M4",
            osFamily = OsFamily.TABLET,
            osVersion = "iPadOS 18.4",
            chipName = "M4 Cloud Silicon",
            defaultRamGb = 16L,
            defaultStorageGb = 512L,
            defaultRefreshHz = 120L,
            highlight = "Tandem OLED Aspect · Stage Manager"
        )
    )

    val regions: List<CloudRegion> = listOf(
        CloudRegion("Singapore", "SIN-01", 14),
        CloudRegion("Tokyo", "NRT-02", 22),
        CloudRegion("Virginia", "IAD-01", 28),
        CloudRegion("Frankfurt", "FRA-03", 31),
        CloudRegion("London", "LHR-01", 34),
        CloudRegion("São Paulo", "GRU-01", 49)
    )

    val virtualAppCatalog: List<VirtualAppCatalogItem> = listOf(
        VirtualAppCatalogItem("Browser", "System", "Low-latency cloud Chromium/WebKit navigator", 48, preinstalled = true),
        VirtualAppCatalogItem("Terminal", "Developer", "Interactive Linux/Darwin cloud shell", 24, preinstalled = true),
        VirtualAppCatalogItem("Notes", "Productivity", "Cloud-synced scratchpad inside this phone", 18, preinstalled = true),
        VirtualAppCatalogItem("Calculator", "Utilities", "Precision scientific & quick calculator", 12, preinstalled = true),
        VirtualAppCatalogItem("App Library", "System", "Install free virtual cloud apps anytime", 16, preinstalled = true),
        VirtualAppCatalogItem("Settings", "System", "Virtual OS appearance, specs & toggles", 20, preinstalled = true),
        VirtualAppCatalogItem("Game Booster", "Gaming", "144Hz frame benchmark & touch latency tester", 95),
        VirtualAppCatalogItem("Cloud Drive", "Storage", "Virtual filesystem & mounted ISO explorer", 64),
        VirtualAppCatalogItem("Code Pad", "Developer", "Quick script & JSON inspector inside OS", 52),
        VirtualAppCatalogItem("Media Deck", "Media", "Ambient synth & 120fps motion test deck", 78),
        VirtualAppCatalogItem("Net Monitor", "Network", "Real-time cloud packet & DNS diagnostics", 36)
    )
}
