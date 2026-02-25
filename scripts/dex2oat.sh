#!/bin/bash

# export ANDROID_PRINTF_LOG="brief"
# export ASAN_OPTIONS="detect_leaks=0"
export ANDROID_DATA="test_dex/bafea721"
# export DEX_LOCATION="test_dex/bafea721"
# export ANDROID_ROOT="out/host/linux-x86"
export ANDROID_I18N_ROOT="out/host/linux-x86/com.android.i18n"
# export ANDROID_ART_ROOT="out/host/linux-x86/com.android.art"
export ANDROID_TZDATA_ROOT="out/host/linux-x86/com.android.tzdata"
# export ANDROID_LOG_TAGS="*:i"
# export LD_LIBRARY_PATH="out/host/linux-x86/lib64:out/host/linux-x86/nativetest64"
# export PATH="$PATH:prebuilts/jdk/jdk21/linux-x86/bin:prebuilts/jdk/jdk21/linux-x86/bin:out/host/linux-x86/bin:out/host/linux-x86/bin:prebuilts/clang/host/linux-x86/llvm-binutils-stable:prebuilts/asuite/acloud/linux-x86:prebuilts/asuite/aidegen/linux-x86:prebuilts/asuite/atest/linux-x86:prebuilts/jdk/jdk21/linux-x86/bin:build/soong/bin:build/bazel/bin:development/scripts:prebuilts/devtools/tools:prebuilts/misc/linux-x86/dtc:prebuilts/misc/linux-x86/libufdt:/usr/local/bin:/usr/bin:/bin:/usr/local/games:/usr/games"

# out/host/linux-x86/bin/dalvikvm64 -Xcompiler-option --dump-cfg=/tmp/art/test/dc8004b2/graph.cfg -Xcompiler-option -j1 -Xcheck:jni -XX:ThreadSuspendTimeout=500000 -Djava.library.path=out/host/linux-x86/lib64:out/host/linux-x86/nativetest64 -XX:SlowDebug=true -Xcompiler-option --runtime-arg -Xcompiler-option -XX:SlowDebug=true -Xcompiler-option --compile-art-test -XjdwpProvider:none -Xbootclasspath:out/host/linux-x86/apex/com.android.art/javalib/core-oj.jar:out/host/linux-x86/apex/com.android.art/javalib/core-libart.jar:out/host/linux-x86/apex/com.android.art/javalib/okhttp.jar:out/host/linux-x86/apex/com.android.art/javalib/bouncycastle.jar:out/host/linux-x86/apex/com.android.art/javalib/apache-xml.jar:out/host/linux-x86/apex/com.android.i18n/javalib/core-icu4j.jar:out/host/linux-x86/apex/com.android.conscrypt/javalib/conscrypt.jar -Xbootclasspath-locations:out/host/linux-x86/apex/com.android.art/javalib/core-oj.jar:out/host/linux-x86/apex/com.android.art/javalib/core-libart.jar:out/host/linux-x86/apex/com.android.art/javalib/okhttp.jar:out/host/linux-x86/apex/com.android.art/javalib/bouncycastle.jar:out/host/linux-x86/apex/com.android.art/javalib/apache-xml.jar:out/host/linux-x86/apex/com.android.i18n/javalib/core-icu4j.jar:out/host/linux-x86/apex/com.android.conscrypt/javalib/conscrypt.jar -Xnorelocate -Xcompiler-option --generate-mini-debug-info -Xcompiler-option --generate-mini-debug-info -XXlib:libartd.so -Xjnigreflimit:512 -Xcheck:jni -Xusejit:false -Ximage:out/host/linux-x86/apex/art_boot_images/javalib/boot.art -XX:DumpNativeStackOnSigQuit:false -cp test_dex/bafea721/001-HelloWorld.jar Main arttestd

export GLIBC_TUNABLES=glibc.rtld.optional_static_tls=16384

#export LD_LIBRARY_PATH=${PWD}/cmake/build_host/lib:$LD_LIBRARY_PATH
export LD_LIBRARY_PATH=${PWD}/cmake/build_host/lib:out/host/linux-x86/lib64:$LD_LIBRARY_PATH

#export DEX2OAT=out/host/linux-x86/bin/dex2oat
export DEX2OAT=cmake/build_host/bin/dex2oat

# ${DEX2OAT} -Xbootclasspath:out/host/linux-x86/apex/com.android.art/javalib/core-oj.jar:out/host/linux-x86/apex/com.android.art/javalib/core-libart.jar:out/host/linux-x86/apex/com.android.art/javalib/okhttp.jar:out/host/linux-x86/apex/com.android.art/javalib/bouncycastle.jar:out/host/linux-x86/apex/com.android.art/javalib/apache-xml.jar:out/host/linux-x86/apex/com.android.i18n/javalib/core-icu4j.jar:out/host/linux-x86/apex/com.android.conscrypt/javalib/conscrypt.jar -Ximage:out/host/linux-x86/apex/art_boot_images/javalib/boot.art -cp test_dex/bafea721/001-HelloWorld.jar Main

ART_JAVALIB=out/host/linux-x86/apex/com.android.art/javalib
BCP="${ART_JAVALIB}/core-oj.jar:${ART_JAVALIB}/core-libart.jar:${ART_JAVALIB}/okhttp.jar:${ART_JAVALIB}/bouncycastle.jar:${ART_JAVALIB}/apache-xml.jar:out/host/linux-x86/apex/com.android.i18n/javalib/core-icu4j.jar:out/host/linux-x86/apex/com.android.conscrypt/javalib/conscrypt.jar"

ANDROID_ROOT=out/host/linux-x86 LD_LIBRARY_PATH=cmake/build/lib ${DEX2OAT} --dex-file=test_dex/bafea721/001-HelloWorld.jar --oat-file=/tmp/001-HelloWorld.oat --compiler-filter=verify --instruction-set=x86_64 --boot-image=out/host/linux-x86/apex/art_boot_images/javalib/boot.art --runtime-arg -Xbootclasspath:${BCP}
