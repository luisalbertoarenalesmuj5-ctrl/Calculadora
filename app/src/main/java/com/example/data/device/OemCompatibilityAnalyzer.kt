package com.example.data.device

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings

enum class DeviceCompatibilityStatus {
    SUPPORTED_TARGET_OEM,
    SUPPORTED_GENERIC_ANDROID,
    EXCLUDED_SAMSUNG,
    UNSUPPORTED_OLD_ANDROID
}

data class DeviceRuntimeProfile(
    val manufacturer: String,
    val brand: String,
    val model: String,
    val androidVersionName: String,
    val sdkInt: Int,
    val isAndroid8OrNewer: Boolean,
    val status: DeviceCompatibilityStatus,
    val matchedProfileTitle: String,
    val statusSummary: String
)

data class OemCompatibilityEntry(
    val id: String,
    val manufacturerName: String,
    val systemUiName: String,
    val minAndroidVersion: String,
    val nativeHideFeatureName: String,
    val integrationSteps: List<String>,
    val supportsVaultSpace: Boolean = true
)

object OemCompatibilityAnalyzer {

    // Target manufacturers explicitly supported (Samsung intentionally excluded)
    val supportedOemCatalog: List<OemCompatibilityEntry> = listOf(
        OemCompatibilityEntry(
            id = "xiaomi",
            manufacturerName = "Xiaomi",
            systemUiName = "MIUI / HyperOS",
            minAndroidVersion = "Android 8.0+",
            nativeHideFeatureName = "Ocultar aplicaciones y Segundo Espacio",
            integrationSteps = listOf(
                "Importa la app dentro de Calculator Vault Pro para abrirla desde tu Espacio Privado con PIN.",
                "Opcional: En Ajustes de Xiaomi > Aplicaciones > Bloqueo de aplicaciones > Ocultar aplicaciones, oculta el icono del lanzador principal sin borrar la app.",
                "Calculator Vault Pro mantiene las apps intactas y accesibles tras la calculadora."
            )
        ),
        OemCompatibilityEntry(
            id = "redmi",
            manufacturerName = "Redmi",
            systemUiName = "MIUI / HyperOS",
            minAndroidVersion = "Android 8.0+",
            nativeHideFeatureName = "Ocultar aplicaciones nativo",
            integrationSteps = listOf(
                "Agrega tus apps privadas al Espacio Privado de Calculator Vault Pro.",
                "En Redmi (MIUI/HyperOS), abre la app Seguridad > Ocultar aplicaciones para ocultar el acceso directo en el cajón del sistema.",
                "No se elimina ni modifica la instalación original."
            )
        ),
        OemCompatibilityEntry(
            id = "motorola",
            manufacturerName = "Motorola",
            systemUiName = "MyUX / Hello UI",
            minAndroidVersion = "Android 8.0+",
            nativeHideFeatureName = "Carpeta Segura / Moto Secure",
            integrationSteps = listOf(
                "Importa tus apps compatibles en Calculator Vault Pro para proteger su acceso tras PIN y contraseña.",
                "En modelos Motorola con Moto Secure (Android 13+), puedes combinarlo con Carpeta Segura del sistema.",
                "Para ocultar iconos en lanzadores estándar, utiliza Moto Secure o el modo Espacio Privado de Android 15+."
            )
        ),
        OemCompatibilityEntry(
            id = "huawei",
            manufacturerName = "Huawei",
            systemUiName = "EMUI / HarmonyOS",
            minAndroidVersion = "Android 8.0+",
            nativeHideFeatureName = "Espacio Privado y Bloqueo de aplicaciones",
            integrationSteps = listOf(
                "Organiza tus apps dentro de Calculator Vault Pro sin alterar los paquetes originales.",
                "En EMUI: Ajustes > Privacidad > Espacio Privado o Seguridad > Bloqueo de aplicaciones para reforzar la privacidad del sistema.",
                "Compatible con servicios estándar de Android y AppGallery."
            )
        ),
        OemCompatibilityEntry(
            id = "honor",
            manufacturerName = "Honor",
            systemUiName = "MagicOS / Magic UI",
            minAndroidVersion = "Android 8.0+",
            nativeHideFeatureName = "Espacio Privado / Bloqueo de apps",
            integrationSteps = listOf(
                "Importa las apps compatibles a Calculator Vault Pro para lanzarlas de forma discreta.",
                "En MagicOS: Ajustes > Seguridad > Bloqueo de aplicaciones y Espacio Privado complementan el bloqueo.",
                "Totalmente compatible desde Android 8 hasta versiones recientes."
            )
        ),
        OemCompatibilityEntry(
            id = "oppo",
            manufacturerName = "OPPO",
            systemUiName = "ColorOS",
            minAndroidVersion = "Android 8.0+",
            nativeHideFeatureName = "Ocultar aplicaciones (ColorOS)",
            integrationSteps = listOf(
                "Añade las apps al Espacio Privado de Calculator Vault Pro.",
                "En ColorOS: Ajustes > Privacidad > Ocultar aplicaciones permite ocultar iconos del escritorio del sistema con código de acceso.",
                "Las apps originales permanecen intactas y actualizables."
            )
        ),
        OemCompatibilityEntry(
            id = "realme",
            manufacturerName = "Realme",
            systemUiName = "Realme UI",
            minAndroidVersion = "Android 8.0+",
            nativeHideFeatureName = "Ocultar aplicaciones y Caja Fuerte",
            integrationSteps = listOf(
                "Protege el acceso rápido desde Calculator Vault Pro.",
                "En Realme UI: Ajustes > Privacidad > Ocultar aplicaciones para ocultar el icono del lanzador oficial.",
                "El sistema conserva todos los datos de tus aplicaciones originales."
            )
        ),
        OemCompatibilityEntry(
            id = "vivo",
            manufacturerName = "Vivo",
            systemUiName = "Funtouch OS / OriginOS",
            minAndroidVersion = "Android 8.0+",
            nativeHideFeatureName = "Encriptación y ocultación de aplicaciones",
            integrationSteps = listOf(
                "Importa tus apps compatibles en Calculator Vault Pro.",
                "En Funtouch OS: iManager > Utilidades > Encriptación de aplicaciones > Ocultar aplicaciones.",
                "Compatible con lanzamiento directo desde el espacio privado."
            )
        ),
        OemCompatibilityEntry(
            id = "tecno",
            manufacturerName = "Tecno",
            systemUiName = "HiOS",
            minAndroidVersion = "Android 8.0+",
            nativeHideFeatureName = "App Hider / Freezer (HiOS)",
            integrationSteps = listOf(
                "Usa Calculator Vault Pro como lanzador discreto protegido por PIN.",
                "En HiOS: Pellizca la pantalla de inicio o abre Phone Master > App Lock / Hider para ocultar accesos del escritorio.",
                "Tus aplicaciones originales no se eliminan ni alteran."
            )
        ),
        OemCompatibilityEntry(
            id = "infinix",
            manufacturerName = "Infinix",
            systemUiName = "XOS",
            minAndroidVersion = "Android 8.0+",
            nativeHideFeatureName = "XHide (Ocultar apps en XOS)",
            integrationSteps = listOf(
                "Centraliza tus apps privadas dentro de Calculator Vault Pro.",
                "En Infinix XOS: Desliza con dos dedos hacia arriba en el escritorio o entra en Phone Master > XHide para complementar el ocultamiento en el launcher.",
                "Total compatibilidad con lanzador protegido por PIN."
            )
        ),
        OemCompatibilityEntry(
            id = "other",
            manufacturerName = "Otros Android compatibles",
            systemUiName = "Android AOSP / Pixel / OnePlus / Nothing / Sony",
            minAndroidVersion = "Android 8.0 – 15+",
            nativeHideFeatureName = "Espacio Privado Android 15+ / Perfil de trabajo",
            integrationSteps = listOf(
                "Calculator Vault Pro funciona en cualquier dispositivo Android 8.0 (API 26) o superior compatible.",
                "En Android 15+, Ajustes > Seguridad y privacidad > Espacio privado añade ocultamiento nativo a nivel de sistema.",
                "En versiones anteriores, Calculator Vault Pro brinda un entorno privado protegido con PIN sin root."
            )
        )
    )

    fun analyzeCurrentDevice(): DeviceRuntimeProfile {
        val rawManufacturer = Build.MANUFACTURER.orEmpty().trim()
        val rawBrand = Build.BRAND.orEmpty().trim()
        val rawModel = Build.MODEL.orEmpty().trim()
        val sdkInt = Build.VERSION.SDK_INT
        val release = Build.VERSION.RELEASE.orEmpty().ifBlank { sdkInt.toString() }
        val isAndroid8OrNewer = sdkInt >= Build.VERSION_CODES.O

        val combined = "${rawManufacturer.lowercase()} ${rawBrand.lowercase()} ${rawModel.lowercase()}"

        if (combined.contains("samsung")) {
            return DeviceRuntimeProfile(
                manufacturer = rawManufacturer.ifBlank { "Samsung" },
                brand = rawBrand,
                model = rawModel,
                androidVersionName = "Android $release",
                sdkInt = sdkInt,
                isAndroid8OrNewer = isAndroid8OrNewer,
                status = DeviceCompatibilityStatus.EXCLUDED_SAMSUNG,
                matchedProfileTitle = "Dispositivo Samsung detectado",
                statusSummary = "Samsung no está incluido como dispositivo objetivo en Calculator Vault Pro. Puedes usar la calculadora estándar, pero las funciones OEM están diseñadas para Xiaomi, Redmi, Motorola, Huawei, Honor, OPPO, Realme, Vivo, Tecno, Infinix y otros Android compatibles."
            )
        }

        if (!isAndroid8OrNewer) {
            return DeviceRuntimeProfile(
                manufacturer = rawManufacturer,
                brand = rawBrand,
                model = rawModel,
                androidVersionName = "Android $release",
                sdkInt = sdkInt,
                isAndroid8OrNewer = false,
                status = DeviceCompatibilityStatus.UNSUPPORTED_OLD_ANDROID,
                matchedProfileTitle = "Versión Android anterior a 8.0",
                statusSummary = "Se recomienda Android 8.0 (API 26) o superior para compatibilidad completa."
            )
        }

        val matchedOem = findMatchingOem(combined)
        return if (matchedOem != null && matchedOem.id != "other") {
            DeviceRuntimeProfile(
                manufacturer = rawManufacturer.ifBlank { matchedOem.manufacturerName },
                brand = rawBrand,
                model = rawModel,
                androidVersionName = "Android $release",
                sdkInt = sdkInt,
                isAndroid8OrNewer = true,
                status = DeviceCompatibilityStatus.SUPPORTED_TARGET_OEM,
                matchedProfileTitle = "${matchedOem.manufacturerName} (${matchedOem.systemUiName})",
                statusSummary = "Dispositivo compatible verificado. Espacio Privado con PIN activo y guía nativa ${matchedOem.nativeHideFeatureName} disponible."
            )
        } else {
            DeviceRuntimeProfile(
                manufacturer = rawManufacturer.ifBlank { "Android" },
                brand = rawBrand,
                model = rawModel,
                androidVersionName = "Android $release",
                sdkInt = sdkInt,
                isAndroid8OrNewer = true,
                status = DeviceCompatibilityStatus.SUPPORTED_GENERIC_ANDROID,
                matchedProfileTitle = "Android Compatible ($rawManufacturer $rawModel)".trim(),
                statusSummary = "Compatible con Calculator Vault Pro (Android 8.0+). Consulta las limitaciones del sistema para ocultar iconos del lanzador."
            )
        }
    }

    private fun findMatchingOem(normalizedCombined: String): OemCompatibilityEntry? {
        return when {
            normalizedCombined.contains("redmi") -> supportedOemCatalog.first { it.id == "redmi" }
            normalizedCombined.contains("xiaomi") || normalizedCombined.contains("poco") ->
                supportedOemCatalog.first { it.id == "xiaomi" }
            normalizedCombined.contains("motorola") || normalizedCombined.contains("moto") ->
                supportedOemCatalog.first { it.id == "motorola" }
            normalizedCombined.contains("huawei") -> supportedOemCatalog.first { it.id == "huawei" }
            normalizedCombined.contains("honor") -> supportedOemCatalog.first { it.id == "honor" }
            normalizedCombined.contains("oppo") -> supportedOemCatalog.first { it.id == "oppo" }
            normalizedCombined.contains("realme") -> supportedOemCatalog.first { it.id == "realme" }
            normalizedCombined.contains("vivo") || normalizedCombined.contains("iqoo") ->
                supportedOemCatalog.first { it.id == "vivo" }
            normalizedCombined.contains("tecno") -> supportedOemCatalog.first { it.id == "tecno" }
            normalizedCombined.contains("infinix") -> supportedOemCatalog.first { it.id == "infinix" }
            else -> supportedOemCatalog.first { it.id == "other" }
        }
    }

    fun getCurrentOemGuide(profile: DeviceRuntimeProfile): OemCompatibilityEntry {
        val combined = "${profile.manufacturer.lowercase()} ${profile.brand.lowercase()} ${profile.model.lowercase()}"
        return findMatchingOem(combined) ?: supportedOemCatalog.last()
    }

    fun openOemNativeHideOrSecurity(context: Context): Boolean {
        val profile = analyzeCurrentDevice()
        if (profile.status == DeviceCompatibilityStatus.EXCLUDED_SAMSUNG) {
            return openSystemSecuritySettings(context)
        }

        val pm = context.packageManager
        val matchedOemId = getCurrentOemGuide(profile).id
        val prioritizedPackages = when (matchedOemId) {
            "xiaomi", "redmi" -> listOf("com.miui.securitycenter")
            "oppo", "realme" -> listOf("com.oplus.safecenter", "com.coloros.safecenter")
            "vivo" -> listOf("com.iqoo.secure")
            "tecno", "infinix" -> listOf("com.transsion.phonemaster")
            "honor" -> listOf("com.hihonor.systemmanager", "com.huawei.systemmanager")
            "huawei" -> listOf("com.huawei.systemmanager")
            "motorola" -> listOf("com.motorola.moto")
            else -> emptyList()
        }

        val allOemPackages = (prioritizedPackages + listOf(
            "com.miui.securitycenter",
            "com.oplus.safecenter",
            "com.coloros.safecenter",
            "com.iqoo.secure",
            "com.transsion.phonemaster",
            "com.hihonor.systemmanager",
            "com.huawei.systemmanager",
            "com.motorola.moto"
        )).distinct()

        for (pkg in allOemPackages) {
            try {
                val launch = pm.getLaunchIntentForPackage(pkg)
                if (launch != null) {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(launch)
                    return true
                }
            } catch (_: Exception) {
                // Fallback to next candidate or system settings
            }
        }
        return openSystemSecuritySettings(context)
    }

    fun openSystemSecuritySettings(context: Context): Boolean {
        val candidates = listOf(
            Intent(Settings.ACTION_PRIVACY_SETTINGS),
            Intent(Settings.ACTION_SECURITY_SETTINGS),
            Intent(Settings.ACTION_SETTINGS)
        )
        for (intent in candidates) {
            try {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                if (intent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(intent)
                    return true
                }
            } catch (_: Exception) {
                // Try fallback intent
            }
        }
        return false
    }

    fun openManageApplicationsSettings(context: Context): Boolean {
        val candidates = listOf(
            Intent(Settings.ACTION_APPLICATION_SETTINGS),
            Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS),
            Intent(Settings.ACTION_SETTINGS)
        )
        for (intent in candidates) {
            try {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                if (intent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(intent)
                    return true
                }
            } catch (_: Exception) {
                // Try fallback intent
            }
        }
        return false
    }
}
