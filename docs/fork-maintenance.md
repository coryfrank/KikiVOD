# Fork Maintenance

This fork keeps the Cockpit-specific auth, updater, and release workflow changes on top of the upstream NuvioTV codebase.

## Release artifacts

- `app-full-universal-release.apk` stays available for broad compatibility, but it will always be much larger because it bundles every ABI.
- `app-full-arm64-v8a-release.apk` is the recommended install for most Android TV devices.
- `app-full-armeabi-v7a-release.apk` is the fallback for older 32-bit devices.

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

- `app/build.gradle.kts`: updater owner/repo, panel API config, release signing behavior.
- `app/src/main/java/com/nuvio/tv/core/auth/**`: Cockpit panel auth replaces the original cloud auth path.
- `app/src/main/java/com/nuvio/tv/ui/screens/account/**`: the sign-in UX and account settings are fork-specific.
- `.github/workflows/**`: this fork builds and uploads `fullRelease` APKs for Cockpit releases.

## CI notes

- `upstream-sync.yml` is manual-only and stops on merge conflicts rather than discarding local or upstream changes.
- `android-release-build.yml` verifies `:app:assembleFullRelease` on pushes, pull requests, manual dispatches, and release tags.
- `android-release.yml` is the manual release flow and reads the actual `full/release` APK outputs.
- Pushing a tag such as `0.6.17-beta-cockpit` creates a GitHub prerelease automatically.
