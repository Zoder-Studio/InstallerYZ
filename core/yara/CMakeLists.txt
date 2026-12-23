cmake_minimum_required(VERSION 3.22.1)

project("installeryz_yara" LANGUAGES C CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -fexceptions -frtti -O2 -Wall")

# Include directories for JNI headers are provided by the NDK via
# ${ANDROID_NDK}. libyara integration is added in Phase 5; this scaffold
# establishes the JNI boundary and builds cleanly against the NDK toolchain.

find_library(android-lib android)
find_library(log-lib log)

add_library(
    installeryz_yara
    SHARED
    src/main/cpp/yara_jni.cpp
)

target_link_libraries(
    installeryz_yara
    ${android-lib}
    ${log-lib}
)

# Target all four Android ABIs: arm64-v8a, armeabi-v7a, x86, x86_64
# ABI filters are set via ndk.abiFilters in build.gradle
