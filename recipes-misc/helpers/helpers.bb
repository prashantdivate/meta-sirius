# Copyright (C) 2025 Prashant Divate <diwateprashant44@gmail.com>
# Released under the MIT license (see COPYING.MIT for the terms)

SUMMARY = "helper scripts"
AUTHOR = "Prashant Divate <diwateprashant44@gmail.com>"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = "file://hotfix"

S = "${UNPACKDIR}"

inherit systemd

do_install() {
    install -d ${D}${base_bindir}
    install -m 755 ${UNPACKDIR}/hotfix ${D}${base_bindir}/
}

FILES:${PN} += "${base_bindir}/*"
