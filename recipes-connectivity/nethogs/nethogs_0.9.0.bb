# Copyright (C) 2026 Prashant Divate <prashant.divate@madelevator.com>
# Released under the MIT license (see COPYING.MIT for the terms)

SUMMARY = "NetHogs is a small net top tool that groups bandwidth by process"
DESCRIPTION = "Instead of breaking the traffic down per protocol or per subnet, \
like most tools do, it groups bandwidth by process ID (PID)."
HOMEPAGE = "https://github.com/raboof/nethogs"
SECTION = "net"
LICENSE = "GPL-2.0-or-later"
LIC_FILES_CHKSUM = "file://COPYING;md5=b234ee4d69f5fce4486a80fdaf4a4263"

SRC_URI = "git://github.com/raboof/nethogs.git;branch=main;protocol=https"

SRCREV = "2d5e96c5af8edc9dbdfa61ca71464f636a2af291"
inherit meson pkgconfig

DEPENDS = "ncurses libpcap"

RDEPENDS:${PN} += "libpcap"

# Explicitly packages the binary path into the system configuration payload
FILES:${PN} += "${sbindir}/nethogs"
