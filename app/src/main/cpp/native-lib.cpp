#include <jni.h>
#include <cstddef>
#include <cstdint>
#include <string>

namespace {

constexpr uint8_t kMask[4] = {0x3C, 0x7A, 0x55, 0xA9};

std::string decodeXor(const uint8_t* data, std::size_t len) {
    std::string out(len, '\0');
    for (std::size_t i = 0; i < len; ++i) {
        out[i] = static_cast<char>(data[i] ^ kMask[i & 3]);
    }
    return out;
}

} // namespace

extern "C" JNIEXPORT jstring JNICALL
Java_com_vineyard_Tts_app_security_NativeBridge_nativeGetDefaultApiBaseUrl(
        JNIEnv* env,
        jobject /* this */) {
    // Encoded Gemini Dedicated TTS v1beta base URL
    static constexpr uint8_t kBaseUrlData[] = {
        0x54, 0x0E, 0x21, 0xD9,
        0x4F, 0x40, 0x7A, 0x86,
        0x5B, 0x1F, 0x3B, 0xCC,
        0x4E, 0x1B, 0x21, 0xC0,
        0x4A, 0x1F, 0x39, 0xC8,
        0x52, 0x1D, 0x20, 0xC8,
        0x5B, 0x1F, 0x7B, 0xCE,
        0x53, 0x15, 0x32, 0xC5,
        0x59, 0x1B, 0x25, 0xC0,
        0x4F, 0x54, 0x36, 0xC6,
        0x51, 0x55, 0x23, 0x98,
        0x5E, 0x1F, 0x21, 0xC8
    };
    std::string decoded = decodeXor(kBaseUrlData, sizeof(kBaseUrlData));
    return env->NewStringUTF(decoded.c_str());
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_vineyard_Tts_app_security_NativeBridge_nativeGetLibraryVersion(
        JNIEnv* env,
        jobject /* this */) {
    // Encoded native bridge identifier: "ttsstudio_native/1.0"
    static constexpr uint8_t kVersionData[] = {
        0x48, 0x0E, 0x26, 0xDA,
        0x48, 0x0F, 0x31, 0xC0,
        0x53, 0x25, 0x3B, 0xC8,
        0x48, 0x13, 0x23, 0xCC,
        0x13, 0x4B, 0x7B, 0x99
    };
    std::string decoded = decodeXor(kVersionData, sizeof(kVersionData));
    return env->NewStringUTF(decoded.c_str());
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_vineyard_Tts_app_security_NativeBridge_nativeGetContactEndpoint(
        JNIEnv* env,
        jobject /* this */) {
    // Encoded Formspree Contact Us endpoint
    static constexpr uint8_t kContactData[] = {
        0x54, 0x0E, 0x21, 0xD9,
        0x4F, 0x40, 0x7A, 0x86,
        0x5A, 0x15, 0x27, 0xC4,
        0x4F, 0x0A, 0x27, 0xCC,
        0x59, 0x54, 0x3C, 0xC6,
        0x13, 0x1C, 0x7A, 0xD1,
        0x45, 0x00, 0x30, 0xC7,
        0x50, 0x1B, 0x3A
    };
    std::string decoded = decodeXor(kContactData, sizeof(kContactData));
    return env->NewStringUTF(decoded.c_str());
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_vineyard_Tts_app_security_NativeBridge_nativeGetAdMobBannerUnitId(
        JNIEnv* env,
        jobject /* this */) {
    // Encoded AdMob banner ad unit ID
    static constexpr uint8_t kBannerData[] = {
        0x5F, 0x1B, 0x78, 0xC8,
        0x4C, 0x0A, 0x78, 0xD9,
        0x49, 0x18, 0x78, 0x9B,
        0x0E, 0x48, 0x66, 0x91,
        0x0C, 0x49, 0x61, 0x99,
        0x09, 0x4E, 0x65, 0x9A,
        0x0B, 0x48, 0x62, 0x86,
        0x08, 0x42, 0x62, 0x9E,
        0x0C, 0x49, 0x60, 0x9A,
        0x04, 0x4B
    };
    std::string decoded = decodeXor(kBannerData, sizeof(kBannerData));
    return env->NewStringUTF(decoded.c_str());
}
