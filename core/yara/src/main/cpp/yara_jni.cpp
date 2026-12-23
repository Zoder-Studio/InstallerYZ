#include <jni.h>
#include <string>
#include <android/log.h>

#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, "IYZ_YARA_JNI", __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, "IYZ_YARA_JNI", __VA_ARGS__)

/*
 * installeryz_yara native library scaffold.
 *
 * Phase 5 integrates libyara through JNI. This scaffold establishes the JNI
 * boundary, version reporting, and build linkage against the Android NDK
 * toolchain for arm64-v8a and x86_64. Actual YARA rule compilation/scanning
 * is wired in Phase 5 once libyara sources are vendored.
 */

extern "C" JNIEXPORT jstring JNICALL
Java_com_installeryz_core_yara_YaraNative_nativeGetVersion(JNIEnv* env, jobject /* thiz */) {
    return env->NewStringUTF("installeryz-yara-native/1.0.0-scaffold");
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_installeryz_core_yara_YaraNative_nativeGetLastError(JNIEnv* env, jobject /* thiz */) {
    return env->NewStringUTF("");
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_installeryz_core_yara_YaraNative_nativeIsInitialized(JNIEnv* env, jobject /* thiz */) {
    // Scaffold reports not initialized until libyara is integrated in Phase 5.
    return JNI_FALSE;
}

extern "C" JNIEXPORT jint JNICALL
Java_com_installeryz_core_yara_YaraNative_nativeInitialize(JNIEnv* env, jobject /* thiz */) {
    LOGI("YARA native initialize called (scaffold)");
    // Return 0 = success placeholder; Phase 5 performs real libyara init.
    return 0;
}

extern "C" JNIEXPORT jint JNICALL
Java_com_installeryz_core_yara_YaraNative_nativeCompileRuleset(
        JNIEnv* env, jobject /* thiz */,
        jstring rulesPath, jstring outCompiledPath) {
    LOGE("YARA compile_ruleset not implemented in scaffold (Phase 5)");
    return -1;
}

extern "C" JNIEXPORT jobjectArray JNICALL
Java_com_installeryz_core_yara_YaraNative_nativeScanFile(
        JNIEnv* env, jobject /* thiz */,
        jstring filePath, jstring compiledRulesPath, jint timeoutSeconds) {
    jclass stringClass = env->FindClass("java/lang/String");
    jobjectArray empty = env->NewObjectArray(0, stringClass, nullptr);
    LOGE("YARA scan_file not implemented in scaffold (Phase 5)");
    return empty;
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_installeryz_core_yara_YaraNative_nativeCancelScan(JNIEnv* env, jobject /* thiz */) {
    LOGE("YARA cancel_scan not implemented in scaffold (Phase 5)");
    return JNI_FALSE;
}
