#!/bin/bash
source build/envsetup.sh
export SOONG_ALLOW_MISSING_DEPENDENCIES=true
lunch silvermont-aosp_current-eng
