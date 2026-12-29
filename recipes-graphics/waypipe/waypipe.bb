SUMMARY = "Waypipe - A Wayland proxy for remote desktop connections"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://COPYING;md5=8d7db6ad0f23e19c0b06843828b6ec4f"

SRC_URI = "git://gitlab.freedesktop.org/mstoeckl/waypipe.git;protocol=https;nobranch=1"
SRCREV = "db328a8984382a4b985c4e4a3b69b11ad1e078a0"
PV = "0.9.2"

DEPENDS = "weston wayland-native"
#DEPENDS = "wayland liblz4 libzstd libgbm libdrm ffmpeg libva scdoc ssh x264"

inherit meson pkgconfig

EXTRA_OEMESON += " \
    --buildtype debugoptimized \
    "

FILES:${PN} += "${datadir}"
