# Fork Maintenance

This fork keeps the Cockpit-specific auth, updater, and release workflow changes on top of the upstream NuvioTV codebase.

## Release artifacts

- `app-full-universal-release.apk` stays available for broad compatibility, but it will always be much larger because it bundles every ABI.
- `app-full-arm64-v8a-release.apk` is the recommended install for most Android TV devices.
- `app-full-armeabi-v7a-release.apk` is the fallback for older 32-bit devices.

## KiKi VOD branding

- Keep the existing `full` distribution flavor; use `app/src/full/res/` for our launcher name, icons, TV banners and other branded Android resources. The overlay takes precedence over matching `main` resources. Replace artwork under matching resource names and qualifiers, not in upstream source directories.
- The launcher name is overridden in the default and existing localized resource directories. When upstream adds a translation containing `app_name`, add a matching full-flavor overlay for that locale. `app/src/fullDebug/res/values/strings.xml` sets the default debug app label.
- Artwork is intentionally unchanged for now; existing logos, TV banners, themed icon variants and hardcoded UI text are not rebranded by this change.
- `branding/kikivod.properties` is the authoritative, public build-time configuration for the panel URL and updater repo. Legacy `local.properties` / `local.dev.properties` entries for those three keys are deliberately ignored so old CI secrets cannot silently point to the demo. Keep all credentials and other existing settings in private properties/secrets.
- Both build types use the same panel and update configuration. The pre-build validation and full-flavor unit tests verify the expected endpoints. No changes to APK package ID, signing configuration, version code, build task names or artifact paths.

## Permanent APK signing

- Keep the private release keystore and its password in a secure offline backup. Never commit the keystore, passwords, or base64-encoded keystore to Git.
- Repository Actions secrets: `NUVIO_RELEASE_KEYSTORE_BASE64`, `NUVIO_RELEASE_KEY_ALIAS`, `NUVIO_RELEASE_KEY_PASSWORD`, `NUVIO_RELEASE_STORE_PASSWORD`.
- Own-branch release builds fail if any signing secret is absent. External PRs without secret access produce explicitly test-only debug-signed artifacts and cannot publish a release. The manual upstream-sync validation may use temporary debug signing solely for verification; its output is not distributed.
- The release build verifies the APK certificates and prints their public fingerprints. Keep the same signing key and application ID for all distributed updates; compare the certificate fingerprint before distributing a new version.

## Upstream sync workflow

Keep KiKi-specific work on `dev` and treat `Cockpit-Panel/NuvioTV:dev` as the upstream source.

### GitHub-first sync flow

1. Open Actions → Upstream Sync → Run workflow. The workflow is manual-only; it has no schedule.
2. Select `dev` for the upstream and target branches, or select an integration branch for review.
3. The workflow merges Cockpit upstream into the target branch without rewriting its history. If there is a conflict, it stops without pushing.
4. Before pushing, it checks the KiKi panel URL and updater repository and runs the existing Gradle verification and release build.
5. The existing Android Release Build workflow publishes releases on qualifying pushes or tags. If a sync push does not trigger that workflow (for example, a push made with the Actions token), start the desired build or release separately.

APK update checks in the full app point to releases in `coryfrank/KikiVOD`. Publish APKs signed with the same key and a compatible version code. Keep the existing stable/beta channel behavior.

### Local fallback flow

1. Add the original repository once:

```bash
git remote add upstream https://github.com/Cockpit-Panel/NuvioTV.git
```

2. Enable recorded conflict resolutions so repeat merges get easier:

```bash
git config rerere.enabled true
```

3. Pull upstream into an integration branch first, not directly into `dev`:

```bash
git fetch upstream
git checkout dev
git pull origin dev
git checkout -b upstream-sync
git merge upstream/dev
```

4. Resolve conflicts there, run the release build, then merge the integration branch back into `dev`.

## Expected conflict areas

- `app/build.gradle.kts`: retain the branding property loader, BuildConfig fields, validation task and release signing behavior.
- `app/src/main/java/com/nuvio/tv/core/auth/**`: Cockpit panel auth replaces the original cloud auth path.
- `app/src/main/java/com/nuvio/tv/ui/screens/account/**`: the sign-in UX and account settings are fork-specific.
- `.github/workflows/**`: this fork builds and uploads `fullRelease` APKs for Cockpit releases.

## CI notes

- `upstream-sync.yml` is manual-only and stops on merge conflicts rather than discarding local or upstream changes.
- `android-release-build.yml` verifies `:app:assembleFullRelease` on pushes, pull requests, manual dispatches, and release tags.
- `android-release.yml` is the manual release flow and reads the actual `full/release` APK outputs.
- Pushing a tag such as `0.6.17-beta-cockpit` creates a GitHub prerelease automatically.
