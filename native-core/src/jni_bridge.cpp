#include <jni.h>
#include "gla/build_core.hpp"

extern "C" JNIEXPORT jintArray JNICALL
Java_com_gla_client_NativeCore_rotateOffsetNative(
    JNIEnv* env, jclass, jint x, jint z, jint quarter_turns) {
    try {
        const gla::BlockPos rotated = gla::rotate_offset(
            static_cast<int>(x), static_cast<int>(z), static_cast<int>(quarter_turns));
        jint values[2] = {
            static_cast<jint>(rotated.x),
            static_cast<jint>(rotated.z)
        };
        jintArray result = env->NewIntArray(2);
        if (result == nullptr) return nullptr;
        env->SetIntArrayRegion(result, 0, 2, values);
        return result;
    } catch (...) {
        return nullptr;
    }
}

extern "C" JNIEXPORT jint JNICALL
Java_com_gla_client_NativeCore_nativeVersionCodeNative(JNIEnv*, jclass) {
    return 2;
}
