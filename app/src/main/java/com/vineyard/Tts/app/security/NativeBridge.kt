package com.vineyard.Tts.app.security

object NativeBridge {

    private const val FALLBACK_BASE_URL = "https://generativelanguage.googleapis.com/v1beta"
    private const val FALLBACK_VERSION = "ttsstudio_jvm/1.0"
    private const val FALLBACK_CONTACT_ENDPOINT = "https://formspree.io/f/xyzenlao"
    private const val FALLBACK_ADMOB_BANNER_UNIT_ID = "ca-app-pub-2223803405403727/4877035381"

    val isNativeLoaded: Boolean = try {
        System.loadLibrary("ttsstudio_native")
        true
    } catch (_: UnsatisfiedLinkError) {
        false
    } catch (_: SecurityException) {
        false
    }

    private external fun nativeGetDefaultApiBaseUrl(): String
    private external fun nativeGetLibraryVersion(): String
    private external fun nativeGetContactEndpoint(): String
    private external fun nativeGetAdMobBannerUnitId(): String

    fun getDefaultApiBaseUrl(): String {
        return if (isNativeLoaded) {
            runCatching { nativeGetDefaultApiBaseUrl() }.getOrDefault(FALLBACK_BASE_URL)
        } else {
            FALLBACK_BASE_URL
        }
    }

    fun getLibraryVersion(): String {
        return if (isNativeLoaded) {
            runCatching { nativeGetLibraryVersion() }.getOrDefault(FALLBACK_VERSION)
        } else {
            FALLBACK_VERSION
        }
    }

    fun getContactEndpoint(): String {
        return if (isNativeLoaded) {
            runCatching { nativeGetContactEndpoint() }.getOrDefault(FALLBACK_CONTACT_ENDPOINT)
        } else {
            FALLBACK_CONTACT_ENDPOINT
        }
    }

    fun getAdMobBannerUnitId(): String {
        return if (isNativeLoaded) {
            runCatching { nativeGetAdMobBannerUnitId() }.getOrDefault(FALLBACK_ADMOB_BANNER_UNIT_ID)
        } else {
            FALLBACK_ADMOB_BANNER_UNIT_ID
        }
    }
}
