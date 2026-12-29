SUMMARY = "Soul Room device agent and enrollment CLI"
HOMEPAGE = "https://github.com/prashantdivate/soul-room-edge-platform"
LICENSE = "MIT & BSD-3-Clause"
LIC_FILES_CHKSUM = "file://LICENSE;md5=bdcbfa7b27d21fd752b6af22fea3b870 \
                    file://${WORKDIR}/go/LICENSE;md5=7998cb338f82d15c0eff93b7004d272a"

# Kirkstone and Scarthgap predate the module's Go 1.27 requirement.
SRC_URI = "git://github.com/prashantdivate/soul-room-edge-platform.git;protocol=https;branch=master \
           https://go.dev/dl/go1.27.5.linux-amd64.tar.gz;name=compiler"
SRC_URI[compiler.sha256sum] = "174b28eaedab04ef98bf14ee72d24122d14f66fcde618c76028b61d9f88fff91"
SRCREV = "18696c6909d932c2291a2ba0482ce3859cd750b5"
PV = "0.1.0+git${SRCPV}"
S = "${WORKDIR}/git/agent"
B = "${WORKDIR}/build"

inherit systemd features_check

REQUIRED_DISTRO_FEATURES = "systemd"
COMPATIBLE_HOST = "^(x86_64|aarch64|arm)-.*linux.*"
SYSTEMD_SERVICE:${PN} = "edge-agent.service"
CONFFILES:${PN} = "${sysconfdir}/edge-agent/config.yaml"

do_compile() {
    [ "${BUILD_ARCH}" = x86_64 ] || bbfatal "The pinned Go compiler requires an x86-64 Linux build host"
    export GOPATH="${B}/gopath"
    export GOROOT="${WORKDIR}/go" GOCACHE="${B}/cache"
    export GOTOOLCHAIN=local GOPROXY=off CGO_ENABLED=0 GOOS=linux
    case "${TARGET_ARCH}" in
        x86_64) export GOARCH=amd64 ;;
        aarch64) export GOARCH=arm64 ;;
        arm) export GOARCH=arm GOARM=7 ;;
    esac
    cd "${S}"
    "${GOROOT}/bin/go" build -trimpath -buildvcs=false -mod=readonly \
        -o "${B}/" ./cmd/edge-agent ./cmd/edge-agentctl
}

do_install() {
    install -d ${D}${bindir} ${D}${sysconfdir}/edge-agent ${D}${systemd_system_unitdir}
    install -m 0755 edge-agent edge-agentctl ${D}${bindir}/
    install -m 0644 ${S}/configs/embedded-linux.yaml ${D}${sysconfdir}/edge-agent/config.yaml

    # A fresh image must wait for per-device enrollment.
    sed -e '/^\[Unit\]/a RequiresMountsFor=/var/lib/edge-agent\nConditionPathExists=/etc/edge-agent/ca.pem\nConditionPathExists=/var/lib/edge-agent/identity/device.crt' \
        -e 's|/usr/bin/edge-agent |${bindir}/edge-agent |' \
        ${S}/packaging/systemd/edge-agent.service > ${D}${systemd_system_unitdir}/edge-agent.service
}
