# forge-gui-ios: iOS backend (MobiVM)

A thin backend (`src/forge/ios/Main.java`, OS logging, OpenAL) plus the build pipeline that makes
the shared Java code run on iOS. Full write-up: `docs/Development/iOS-Builds.md`.

## Why it's special

- Not in the default Maven reactor (its dependencies are generated locally by the pipeline). Include
  it explicitly with `mvn -Pios ...`; normally the pipeline builds it.
- MobiVM only understands Java 8. `pipeline/ios-pipeline.sh` runs the compiled Forge jars through
  JvmDowngrader, then a bridge (`pipeline/bridge.cfg`, `pipeline/src`) that maps the remaining
  newer-Java calls onto real implementations (streamsupport, relocated ThreeTen, `src/forge/compat`).
- A newer Java API used anywhere in shared code can break iOS even if desktop and Android are fine.
  The audit catches this.

## Commands

Install the shared modules from the repo root, then run the pipeline from `forge-gui-ios/`:

```bash
mvn clean install -pl .,forge-core,forge-game,forge-gui,forge-gui-mobile,forge-ai -DskipTests   # repo root
pipeline/ios-pipeline.sh classpath   # downgrade + bridge into tmp/ios-m2, prints the audit report
pipeline/ios-pipeline.sh sim         # build, install and launch on the simulator
pipeline/ios-pipeline.sh device      # build, sign and install on a device
pipeline/ios-pipeline.sh audit       # the compatibility gate alone, no Apple tooling needed
```

- GitHub Actions (including the iOS compatibility gate) is off on this fork, so run
  `pipeline/ios-pipeline.sh audit` yourself after changing Java code that ships to mobile.
- `SKIP_CACHE_CLEAR=1` reuses the RoboVM AOT cache (content-hashed, safe) and saves about 15 minutes.
- Bundle id, signing identity and device UDIDs come from the untracked `.env` at the repo root;
  `robovm.properties` is generated from `robovm.properties.template` and is untracked. Don't commit
  either.

## When an audit fails

Prefer changing the shared code to an older API. Add a bridge rule or a `compat` shim only when the
API is used too widely to avoid; the bridge rules and their pitfalls are explained in the "Key facts"
section of `docs/Development/iOS-Builds.md`.
