# Contributing

## Layout

Kotlin Multiplatform with native UIs:

- `sharedLogic/` — the shared core: panel definitions, image pipeline,
  tag protocols. Most code and tests live here (`src/commonMain`,
  `src/commonTest`).
- `sharedUI/` — Android UI in Compose (Compose Multiplatform, Android target
  only).
- `androidApp/` — Android entry point.
- `iosApp/` — Xcode project; SwiftUI UI. Its build phase runs Gradle to
  compile `sharedLogic` into a framework.

## Testing a promise

[docs/architecture/testing.md](docs/architecture/testing.md) maps each promise
the app makes to the check that guards it. A change that touches a promise
adds a check that would fail if the promise broke (a seeded property, a
simulator comparison or a recording, not only an example worked out from the
new code), updates that table, and says what to run by hand if CI can't
check it.

## Building and testing

Requires JDK 21. iOS builds require macOS with Xcode.

- Shared tests: `./gradlew :sharedLogic:testAndroidHostTest :sharedUI:testAndroidHostTest`
- iOS tests (macOS): `./gradlew :sharedLogic:iosSimulatorArm64Test`
- Android transport tests: `./gradlew :androidApp:testDebugUnitTest`
- iOS app tests (transports, image loading, the write screen; macOS): `xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'platform=iOS Simulator,name=<an iPhone simulator>' CODE_SIGNING_ALLOWED=NO test`
- Mutation testing (on demand, not in CI): `./gradlew :sharedLogic:pitest`; see
  [docs/reviews/testing/2026-10-18-mutation-testing.md](docs/reviews/testing/2026-10-18-mutation-testing.md)
- Fuzzing the tag-reply parsers: `./gradlew :fuzz:fuzz`; see
  [docs/operations/ci.md](docs/operations/ci.md#fuzzing)
- Android debug APK: `./gradlew :androidApp:assembleDebug`
- iOS app: open `iosApp/` in Xcode and run.

Both platforms' loader tests turn the photos in `fixtures/photos` into the
golden views beside them (`.pbm`, the expected `renderView` output). The
Android test (in the shared tests) writes a missing golden and fails; check it
by eye, commit it, and the iOS test must match it. `generate.py` there remakes
the photos.

Image pipeline tests check properties over at least 100 seeded inputs
(`kotlin.random.Random(seed)`); a failure names its seed so it can be replayed.

Protocol tests can also replay writes recorded from real tags; see
[docs/guides/record-a-tag-write.md](docs/guides/record-a-tag-write.md) to
record one.

CI has no NFC, so some checks run by hand on a phone and board; see
[docs/guides/run-hardware-tests.md](docs/guides/run-hardware-tests.md). Send
in a run with the **Hardware test run** issue form.

CI runs all of the above on every pull request; the debug APK is attached to
each run as an artifact.

Gradle checks every dependency against `gradle/verification-metadata.xml`.
A change that adds or bumps one refreshes that file; see
[docs/operations/ci.md](docs/operations/ci.md#gradle-dependency-verification).

Local builds use the default debug key unless you have the release key; see
[docs/operations/signing.md](docs/operations/signing.md).

### Screenshots

The README screenshots in `docs/images/screenshots` come from screenshot
tests that load `fixtures/screenshots/sample-label.png` (made by the
`generate.py` beside it) through each app's image loader and write it to a
simulated tag. After a UI change, refresh them and commit the images:

- Android: `./gradlew :sharedUI:testAndroidHostTest --tests '*ScreenshotTest' -Proborazzi.test.record=true`
  (Roborazzi, rendered on the JVM by Robolectric)
- iOS (macOS, Xcode 27.1 and an iPhone 17e simulator on iOS 27.0, which
  the test checks): `TEST_RUNNER_KEGINKER_SCREENSHOTS=record xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'platform=iOS Simulator,name=iPhone 17e,OS=27.0' CODE_SIGNING_ALLOWED=NO -only-testing:iosAppTests/ScreenshotTests test`
  (swift-snapshot-testing)

`-Proborazzi.test.verify=true` and `TEST_RUNNER_KEGINKER_SCREENSHOTS=verify`
check them instead, as CI does; a stale image fails the build, and CI
uploads the differences as an artifact. Android images match exactly and
come out byte-identical on every run. iOS images match when each pixel is
within 2% (`perceptualPrecision` 0.98): the toolbar's glass can shift by
one shade between simulator boots. Otherwise the screenshot tests run the
flow without capturing (Android) or skip (iOS).

CI's iOS check is [optional for now](docs/operations/ci.md), so run it
locally after changing an iOS screen.

### Pulling reports off a phone

A Debug build also saves each diagnostics and display report it shows, as
text in a `reports` folder in the app's container, named after the report and
the UTC time it was shown (`display-report-2026-10-26T14-22-33.123Z.txt`). It
is the text Share sends, with the same parts hidden, kept out of backups.
A report shown again (after test writes, say) is saved again, so take the
latest; nothing prunes the folder until the app's data is cleared. Release
builds save nothing. With the phone connected by USB:

- iOS (find the device's name or identifier with `xcrun devicectl list devices`):

  ```sh
  xcrun devicectl device info files --device <device> --domain-type appDataContainer \
    --domain-identifier io.github.cacack.keginker --subdirectory Documents/reports
  xcrun devicectl device copy from --device <device> --domain-type appDataContainer \
    --domain-identifier io.github.cacack.keginker --source Documents/reports/<file> --destination <file>
  ```

- Android:

  ```sh
  adb shell run-as io.github.cacack.keginker ls no_backup/reports
  adb exec-out run-as io.github.cacack.keginker cat no_backup/reports/<file> > <file>
  ```

## Commits

Conventional commits (`feat:`, `fix:`, `docs:`, `ci:` …).

## Pull request titles

Plain prose, not conventional commits: `Share a diagnostics report after a
write`, not `feat(ios): share a diagnostics report after a write`. PRs land as
merge commits whose body is the PR title, so a conventional title gives
release-please a second copy of every change and duplicates its changelog
entries. CI checks the title. Dependabot PRs are exempt: their `ci(deps)` and
`chore(deps)` titles are types the changelog hides.
