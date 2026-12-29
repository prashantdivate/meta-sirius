# Soul Room Edge Agent

Add a Linux device to [Soul Room](https://github.com/prashantdivate/soul-room-edge-platform)
for fleet telemetry and diagnostics. The server runs separately. Existing
images stay unchanged until you select the package.

## Build

With meta-sirius in BBLAYERS and systemd as the init manager, add one line
to your image recipe or local.conf.

```bitbake
IMAGE_INSTALL:append = " edge-agent"
```

Run `bitbake edge-agent` to build the package alone, then rebuild and flash
your usual image. The recipe builds both commands from pinned source on
an x86-64 Linux host using a checksum-verified Go compiler. Targets are
x86-64, ARM64 and ARMv7 or newer 32-bit ARM.

## Connect one board

1. In **Fleet → Add device**, generate a one-time token. Obtain the gateway
   CA certificate from your administrator or the development setup.
2. As root, save the CA as `/etc/edge-agent/ca.pem`. In
   `/etc/edge-agent/config.yaml`, replace the example `server.endpoint`
   with the HTTPS gateway URL, including its port. Check the board clock
   and DNS before enrolling.
3. Run the following on the board. Supply `TOKEN` through your provisioning
   environment. Use a unique hostname for each board.

```sh
edge-agentctl config validate
edge-agentctl enroll -token "${TOKEN:?Set a one-time device token}" -name "$(hostname)"
unset TOKEN
systemctl start edge-agent
edge-agentctl status
```

Confirm the board appears online in Fleet. On later boots systemd starts
the agent automatically once the CA and device certificate exist. If the
unit is skipped, check `systemctl status edge-agent` for an unmet condition.
For connection errors, run `journalctl -u edge-agent -b`.

## Production images

Keep `/var/lib/edge-agent` on writable, persistent storage mounted before
enrollment and service startup. Never clone enrolled state or put tokens
or private keys in an image. For a read-only root filesystem, supply
the endpoint and public CA in your product layer or mount a provisioned
configuration directory. Use a separate identity per device.
