#!/bin/bash
#repo init -b master-art -u https://android.googlesource.com/platform/manifest
repo init -b ohos-art -u https://github.com/mkz/aosp-manifest -m default.xml
repo sync -j32
source build/envsetup.sh
export SOONG_ALLOW_MISSING_DEPENDENCIES=true
lunch silvermont-aosp_current-eng
./art/tools/buildbot-build.sh --host
./art/test.py --host -r -g
