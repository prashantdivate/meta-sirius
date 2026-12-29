SUMMARY = "Soul Room device agent and enrollment CLI"
HOMEPAGE = "https://github.com/prashantdivate/soul-room-edge-platform"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://src/${GO_IMPORT}/LICENSE;md5=bdcbfa7b27d21fd752b6af22fea3b870"

SRC_URI = "git://github.com/prashantdivate/soul-room-edge-platform.git;protocol=https;branch=master;subpath=agent;destsuffix=${GO_SRCURI_DESTSUFFIX}"
SRCREV = "18696c6909d932c2291a2ba0482ce3859cd750b5"
PV = "0.1.0+git"

inherit go-mod systemd features_check

GO_IMPORT = "github.com/soul-room/edge-agent"
GO_INSTALL = "${GO_IMPORT}/cmd/edge-agent ${GO_IMPORT}/cmd/edge-agentctl"
export GOTOOLCHAIN = "local"
REQUIRED_DISTRO_FEATURES = "systemd"
SYSTEMD_SERVICE:${PN} = "edge-agent.service"
CONFFILES:${PN} = "${sysconfdir}/edge-agent/config.yaml"

do_install:append() {
    install -d ${D}${sysconfdir}/edge-agent ${D}${systemd_system_unitdir}
    install -m 0644 ${S}/src/${GO_IMPORT}/configs/embedded-linux.yaml ${D}${sysconfdir}/edge-agent/config.yaml

    # A fresh image must wait for per-device enrollment.
    sed -e '/^\[Unit\]/a RequiresMountsFor=/var/lib/edge-agent\nConditionPathExists=/etc/edge-agent/ca.pem\nConditionPathExists=/var/lib/edge-agent/identity/device.crt' \
        -e 's|/usr/bin/edge-agent |${bindir}/edge-agent |' \
        ${S}/src/${GO_IMPORT}/packaging/systemd/edge-agent.service > ${D}${systemd_system_unitdir}/edge-agent.service
}
