# Baenhi

---

## v2.5 — Material 3 expressive redesign, animation, bug fixes

Kotlin + Jetpack Compose + Material 3 (explicit `androidx.compose.animation`
dependency added; version 2.5 / code 15).

### Package rename: `com.example.baenhi`
- `namespace` and `applicationId` are now both **`com.example.baenhi`**
  (not `com.example.app` — that is Tabut's package, and two apps with the
  same package cannot co-exist on one phone; install failed as "invalid")
  every source file moved to `com/example/app/...` and all package/import
  lines updated.
- Old generated traces removed: `.env.example`, `metadata.json`,
  the old theme/database/settings names (now
  `BaenhiTheme`, `baenhi_database`, `baenhi_settings`).
  App label was already "Baenhi".
- **⚠️ A package change means a fresh install.** Android treats
  `com.example.baenhi` as a different app, so v2.5 will NOT install over the
  old Baenhi and settings/events/Caltape do not carry across by themselves.
  Migration: in the OLD app use Settings → Backup, install v2.5, Restore the
  backup in the new app, re-add home-screen widgets, then uninstall the old
  app. The old app's updater may offer the v2.5 APK — installing it just
  adds the new app alongside; that is expected, finish the backup/restore
  steps above. From v2.5 onward updates install over each other normally.

### Logo + brand theme (white+red / black+red)
- New logo (user-supplied red mark, cleaned: background/shadow removed,
  transparent PNG) is the launcher icon (adaptive + all legacy densities +
  round), in-app logo asset, and notification diamond silhouette.
- Default theme is now **red**: light = clean white surfaces + logo red
  (#E60012), dark = true black surfaces + red accent. Other theme families
  remain available in Settings; red is listed first.

### Auto-update (GitHub Releases)
- Checks `github.com/masudibnbelat/Baenhi` releases on app open and every minute while open (ETag conditional requests),
  every 6 hours in the background (alarm + boot receiver, goAsync so the
  download finishes even with the app closed), and from Settings → Check for
  updates. A newer release APK downloads automatically in the background
  (universal asset preferred, else device ABI), then a notification + the
  in-app install modal appear. Settings has an auto-download toggle
  (default on) and last-checked time.

### Design
- **Floating pill bottom bar**: rounded, shadowed, width-capped and centred on
  tablets; the selected tab gets an animated indicator pill, a spring icon pop
  and a bold label. Real tab semantics (role + selected) for accessibility.
- **Full Material 3 color scheme** derived from the chosen theme family —
  tertiary, surface-container, outline-variant, inverse and error roles were
  previously unset, so menus/fields/switches fell back to baseline colors.
- **Animated theme change**: switching family or light/dark cross-fades every
  palette token (420 ms) instead of snapping.
- **Full M3 type scale** in the user's chosen font (only 5 of 15 styles were
  set before; headlines/labels ignored the font setting), with line heights
  roomy enough for Bengali glyphs. M3 shape scale + rounder cards (24 dp).
- Shared components polished: cards get a soft shadow in light mode, section
  headers get an accent bar, pills are fully rounded, the favourite star pops.

### Animation (`presentation/common/Motion.kt` — one motion language)
- `Modifier.entrance(index)`: staggered fade + rise + settle spring, used by the
  home hero, quick actions, section header and card grid.
- `Modifier.pressScale(...)`: spring press feedback on cards, quick actions
  and bottom-bar tabs. Nothing loops forever, so low-end phones stay smooth.
- Screen transitions are now Material shared-axis style (fade + slide + scale),
  the bottom bar slides in/out instead of vanishing, and dialogs finally play
  their exit animation (they were removed from composition instantly before).

### Bug fixes
- **Update install dialog flashed and vanished** — it marked itself "opened"
  on first composition, which immediately hid it again.
- **Holiday alarm never scheduled on a fresh install** (only on reboot);
  now scheduled on app open, and re-armed when the clock/timezone changes.
- **Notifications never appeared on Android 13+** — `POST_NOTIFICATIONS` was
  declared but never requested. Now asked once, never nagged after refusal.
- **Widgets showed yesterday's date after midnight** for up to 30 minutes;
  all three widgets now refresh on `DATE_CHANGED` / `TIME_SET` /
  `TIMEZONE_CHANGED`. Next-prayer widget tap now opens the prayer screen
  (its deep-link extra was ignored), it no longer renders twice per refresh,
  and it refreshes when district/settings change like the other widgets.
- **Status-bar icons could vanish on the default theme** (`green:system` was
  treated as light even when the system was dark).
- **Tab switching threw away each tab's state/scroll**; now standard M3
  `saveState`/`restoreState`. Scripture/calculator correctly highlight Tools.
- **Update check ran every 1 minute** (test mode): battery drain + OEM
  killers. Now 12 hours, as the docs always promised.
- Non-clickable `AppCard`s were *disabled* clickable cards (greyed content,
  wrong accessibility); quick actions/list rows used radio-button semantics
  instead of button semantics and missed the 48 dp touch target.
- Age calculator: birthday today said ~365 days left (now 0); totals for a
  past/future target date mixed in the current clock. Hijri conversion now
  clamps invalid month/day. Settings values are range-checked on read.
  `formatDouble` no longer depends on the device locale (decimal-comma bug)
  and survives bad precision/NaN. Backup restore skips corrupt rows and caps
  item counts. Developer e-mail typo fixed on the About dialog.
- Loan/BMI/unit tools: huge inputs overflowed to NaN and crashed
  (`roundToInt()` on NaN); unit converter ignored the chosen "from" unit;
  Bengali-digit input now parses everywhere.
- Caltape: recalculation was non-atomic (process death lost the whole tape),
  double-taps duplicated entries with stale totals, and `NaN`/`Infinity`
  amounts poisoned the running total forever.
- Update download: a truncated file counted as success and the previous
  installable APK was deleted before downloading. Now temp-file + size +
  package verification, old APK kept until the new one is proven.
- Bible/Torah: one network failure cached placeholder verses for the whole
  process; only real fetched text is cached now.
- Quran audio: tapping another surah (or Close) while one was preparing left
  it playing, leaked and unstoppable; an error made that surah unplayable
  until the bar was closed. Generation-token player + error shown in the bar.
- Ramadan table was fabricated (invented times/weekdays, district ignored) —
  now computed from the real Hijri Ramadan dates + per-district prayer
  calculator. Tide times are now honestly labelled as illustrative samples
  (they shift ~50 min/day; check the official tide table for safety).
- Fasting status: 15 Sha'ban was unreachable behind Ayyam al-Beed, and
  Friday/Saturday-alone makruh was never returned. Calendar month navigation
  at the year bounds jumped ∓11 months; date-jump ignored the Hijri
  adjustment setting. English-calendar/fasting lists clipped their last item.
  Icon-only backspace/clear-search buttons now have accessibility labels.

### Tests
`./gradlew :app:testDebugUnitTest` — new `V25RegressionTest` covers the age,
Hijri, update-interval, number-format and typography fixes above.

---

## Redesigned build (v2.1) — what changed

This version is a Kotlin / Jetpack Compose / Material 3 refresh of the original project.

### Build & release hygiene
- Removed the committed `release.keystore` and hard-coded signing config. **Rotate that key if it was ever used for a published build** — it was public in the git history.
- Removed unused secrets / google-services plugin wiring (the app uses no Firebase config).
- Gradle wrapper (9.3.1) added so the project builds with `./gradlew assembleDebug` out of the box.
- Release build now enables R8 minify + resource shrinking, and `desugar_jdk_libs` for API 24/25. Version bumped to 12 / 2.1.

### New features
- Home: shared 64-district searchable picker (Bengali + English), live clock pill, sunrise/sunset + day-length card, next holiday countdown, quick actions, animated river-light hero.
- Calendar: year jump picker, asynchronous full-screen holiday list (any year), Gregorian ⇄ Bangla ⇄ Hijri toggle chips, selected-day insight card.
- Settings: app language, light/dark/system theme, district, hijri adjustment, Bengali numerals, widget options — all persisted.
- Calculator: Bengali digits input (০-৯, ÷ × − +), scientific notation results can be reused in the next expression.
- Misc tools: searchable bilingual tool grid with favourites (long-press the star) and a filter for favourites only.

### Correctness fixes
- Solar math: sunrise/sunset sign error removed; times are now minute-rounded consistently and match across Home, Calendar and Date Detail.
- Hijri: `toLocalDate` rewritten to invert `fromLocalDate` exactly; Ramadan 1445 now maps to 12 March 2024 and round-trips for ±2 day adjustments.
- Prayer times: minute carry/wrap fixed, countdown has a valid end at any hour, recalculates on date rollover.
- Holidays: year cache added, cross-year upcoming list bounded.
- Calculator: locale-independent ISO/format output, divide-by-zero detection fixed, implicit-multiplication parsing hardened.
- District now actually saves from Home and Settings (repository-backed).
- Widgets: work moved off the main thread, broadcasts filtered, settings observed.

### Tests
`./gradlew :app:testDebugUnitTest` runs `RegressionTest` (calendar round-trips, holidays, prayer rounding, calculator, locale independence) plus the original example tests.

---

## Design system (v2.2) — modern, responsive, fully reusable

### Single source of truth for colors
- `ui/theme/AppColors.kt` now exposes a raw **`Palette`** object (emerald, slate, midnight, coral,
  gold ramps) plus **`AccentColors`** for gradient-safe colors. `AppThemeColors` is built from those
  tokens for light and dark; `BrandGradientLight` / `BrandGradientDark` are named.
- Screens no longer invent colors: every former `Color(0xFF10B981)` / `Color(0xFFDC2626)` literal
  across prayer, caltape, calendar, settings, scripture and misc screens was replaced by a palette
  token (≈120 replacements).

### Spacing, shape and typography tokens
- `ui/theme/Dimens.kt`: **`AppDimens`** (screen gutter, section gap, card gap/padding, touch target,
  content max width) + **`rememberAppDimens()`**, which scales tokens for phone / small tablet /
  tablet using Material 3 window size classes. `AppShape` centralizes corner radii.
- `ui/theme/AppTextStyles.kt`: named text styles so bespoke composables stop hard-coding font sizes.

### Reusable component library (`presentation/common/`)
| Component | Purpose |
|---|---|
| `AppCard` | The one card: radius, border, press-scale animation, token padding |
| `StatCard` | Info tile used by the home "at a glance" grid |
| `AppPill` / `AppFilterChips` | Category badges and filter chip rows |
| `SectionHeader` / `ScreenHeader` | Consistent screen and section titles |
| `QuickAction` / `HeroMetric` | Home quick actions and gradient hero metrics |
| `AppListRow` / `Chevron` | Settings-style tappable rows |
| `EmptyState` / `FavoriteToggle` | Empty lists and favorites star |
| **`AppDialog`** | **The single modal shell** (see below) |
| `ConfirmDialog` / `TextInputDialog` | Standard confirm + input modals |
| `DistrictPicker` | Shared 64-district searchable picker |
| `ResponsiveContent` / `PairedCardsRow` / `adaptiveColumns` | Responsive layout helpers |

### One modal for the whole app
`AppDialog(visible, onDismissRequest, title, style = FullScreenPage | Centered | Alert, …)` provides:
the same scrim, rounded surface, header (badge, title, subtitle, back/close), spring slide+fade entry,
scrollable body, pinned footer and responsive width (full-bleed on phones, capped and centered on
tablets). Migrated modals: home card detail, about, district picker, subscription, holiday calendar,
universal date jump, event add/edit, delete-event confirm, clear-history, clear-tape, tape note,
tape edit and insert-step dialogs. New modals should use it instead of raw `Dialog` / `AlertDialog`.

### Responsive layout
- Home, Tools and Settings content is width-capped and centered (`contentMaxWidth`) so tablets and
  foldables get comfortable line lengths; gutters grow with the window size class.
- `PairedCardsRow` stacks vertically on very narrow screens instead of squeezing two cards.
- The tools grid and dialogs size themselves from available width.

### Motion
- Cards press-scale, footer buttons ripple, modals spring in/out, and the bottom navigation now
  animates icon tint + indicator elevation with a hairline top border.

---

## Update system (v2.2) — GitHub release → background download → install modal

The app now updates itself from GitHub Releases, with no Play Store involved.

### How it works
1. `data/update/UpdateRepository.kt` queries
   `https://api.github.com/repos/masudibnbelat/Baenhi/releases/latest`.
   Draft/prerelease tags (`alpha`, `beta`, `rc`, `pre`) are ignored; the version is parsed from the tag
   (`v2.2` → `2.2`) and compared with the installed `versionName` using `compareVersions`.
2. `data/update/UpdateManager.kt` is a process-wide singleton state machine
   (`Idle / Checking / Available / Downloading / Ready / Installing / Error / UpToDate`).
   When a newer release with an `.apk` asset exists it downloads it **in the background** to
   `filesDir/updates/Baenhi-<version>.apk`, reporting progress through a `StateFlow`.
   The check interval is the single constant
   `UpdateManager.CHECK_INTERVAL_MINUTES` — currently **1 minute** (test mode). A production
   build should raise it to `60` or `720`: a 1-minute repeating alarm drains battery and gets
   killed by Xiaomi/Oppo/Vivo battery optimisers. The threshold is also cached in
   SharedPreferences, and an APK that is already on disk is reused instead of re-downloaded, so
   short intervals never restart a finished download.
3. `receiver/UpdateAlarmReceiver.kt` re-arms the `setInexactRepeating` alarm and runs one check
   after reboot, so updates also arrive while the app is closed.
4. When a download completes, a notification (`app_update_channel`) is posted. Tapping it, or simply
   opening the app, shows **`UpdateInstallDialog`** — built on the shared `AppDialog` shell, so it
   matches every other modal (version transition, size, date, release notes, progress bar, Install /
   Later, one-time "Install unknown apps" hand-off).
5. `UpdateManager.installNow()` opens the APK through the `${applicationId}.fileprovider`
   (`res/xml/file_paths.xml`) with `REQUEST_INSTALL_PACKAGES` declared in the manifest.
   Dismissing the modal stores the release tag, so the same version is not prompted again.

### Manifest additions
`REQUEST_INSTALL_PACKAGES`, `UpdateAlarmReceiver` (BOOT_COMPLETED + `com.example.baenhi.ACTION_CHECK_UPDATE`),
and a `FileProvider` restricted to the cached update directory.

---

## Themes (v2.2) — seven color families, light/dark/system each

`ui/theme/ThemePalettes.kt` adds `ThemeFamily` (green, violet, black, white, red, blue, amber) and
`appColorsFor(key, isDark)`. Settings stores a `"family:mode"` string (e.g. `violet:dark`) so every
family works in light, dark and system mode:

| Family | Light | Dark |
|---|---|---|
| green | emerald on soft mint surfaces | emerald on deep slate |
| violet | violet accents on lavender white | violet on midnight purple |
| black | — (AMOLED, always dark) | pure `#000000` with mint accent |
| white | clean white with emerald accent | — (forced light) |
| red | crimson on warm paper | crimson on deep maroon |
| blue | ocean blue on icy white | ocean blue on deep navy |
| amber | amber on warm cream | amber on dark brown |

`BaenhiTheme` resolves the key through `resolveAppColors()` and derives the Material 3
`ColorScheme` from the same tokens (`materialSchemeFrom`), so Material defaults, dialogs, ripples and
text-field colors follow the chosen theme instead of staying green. Legacy keys (`system`, `light`,
`dark`) still work, so existing installs keep their preference.

### Tests added
`app/src/test/java/com/example/UpdateAndThemeTest.kt` — version comparison (tags, padding,
prerelease suffix), every theme family resolving to tokens, forced dark/light families, legacy keys and
the `family:mode` suffix override. Runs alongside the 14 existing regression tests (19 total).

---

## Signing (why installs can fail with INSTALL_FAILED_UPDATE_INCOMPATIBLE)

Android only lets an APK replace an installed app when **both are signed with the same key**.
The Android Gradle plugin generates `~/.android/debug.keystore` *per machine*, so an APK built
on machine A can never be installed over an app installed from machine B — the install fails with:

```
INSTALL_FAILED_UPDATE_INCOMPATIBLE: Package com.example.baenhi signatures do not match
```

This is not a code bug: it means the phone already has a Baenhi signed with a different key
(an APK handed over from elsewhere, an older build, or a Play/other-machine build).

### The fixed setup in this project

`app/build.gradle.kts` now signs **debug and release with the same key**, read from
`signing.properties` (git-ignored) or `BAENHI_*` env vars. One command creates everything:

```bash
./scripts/setup-signing.sh        # new key + signing.properties (first time only)
./gradlew installDebug            # updates the app in place, data kept
```

If a phone already has an app signed with a *different* key, uninstall it once:

```bash
adb uninstall com.example.baenhi
```

⚠️ **Back up `baenhi-release.jks` + `signing.properties`.** Every future update APK (including one
delivered by the in-app updater) is only installable over an existing installation if it is signed
with the same key. Losing the key forces a full uninstall for every existing user.

⚠️ `signing.properties` and `*.jks` are in `.gitignore`, so the key is never committed.
The old `release.keystore` that used to be in this repository's history is public — never reuse it.

---

## v2.4 — crash fixes, performance, offline mode, new widget

### Crash fixes (reported: tapping the location name closed the app)
The shared district picker put a `LazyColumn` **inside** the dialog's `verticalScroll`
container. Compose throws
`Vertically scrollable component was measured with an infinity maximum height constraints`
for that, which is a hard crash. It affected **Home, Prayer times and Settings**, because all
three open the same picker. The World Clock city picker had the identical bug.

Fixed by giving the picker `scrollable = false` (the list scrolls itself, bounded by
`heightIn(max = 380.dp)`), both in `common/DistrictPicker.kt` and
`misc/FullScreenWorldClockDialog.kt`.

### System bars (reported: status-bar icons invisible, navigation bar white in dark mode)
`enableEdgeToEdge()` was called with no arguments, so AndroidX decided the icon colour from the
**system** theme instead of the app theme. Now:
- the style is explicit (`SystemBarStyle.auto`),
- every frame sets `isAppearanceLightStatusBars` / `isAppearanceLightNavigationBars` from the
  app's own resolved palette, so icons stay visible in every one of the 14 theme combinations,
- `themes.xml` sets a dark `windowBackground` (no white flash on launch) and disables the
  Android 10+ contrast scrims.

### Themes
- "System" removed from the theme selector — only **Light** and **Dark** remain, per request.
  Stored `system` values fall back to Light without breaking existing installs.
- Bangla calendar screen: chips and the "today" dot used hard-coded `Color.White`/`Black`,
  which made them invisible on light themes; they now use theme tokens (`onHeaderPrimary`).

### Tools page
- Staggered fade-and-rise entrance animation for every tool card (`itemsIndexed` +
  `animateFloatAsState` + `animateDpAsState`), so the grid no longer appears statically.
- Three new tools that actually do something new, all offline:
  **Unit Converter** (length, weight, Bangladeshi land units — katha/bigha/shotangsho — and
  temperature), **BMI calculator** (with healthy-weight range) and **Loan & EMI** calculator.

### Offline mode (default ON)
New `UserSettings.offlineMode` + `OfflineState` flag. When on, only three things may touch the
network — the app-update check, Bible/Torah chapter text and Quran audio; everything else
(prayer times, all three calendars, holidays, duas, Quran text, calculators, widgets) is computed
or bundled locally. The online scripture repositories now return empty (bundled fallback) instead
of firing requests.

### Widgets
New **"আজ এক নজরে"** widget (`NextPrayerWidgetProvider`): next prayer name, live countdown,
current waqt and today's Bangla + Hijri date, with a teal gradient card. Tapping it opens the
prayer screen. Runs entirely from local engines, refreshes every 30 minutes.

### Size & speed
- `resourceConfigurations = ["en", "bn"]` — unused locales dropped (`res` payload went from
  570 KB to 109 KB).
- `isCrunchPngs = true` for release.
- Gradle memory tuned (`-Xmx1400m`, single worker, in-process Kotlin) so the build no longer
  dies on low-RAM machines.
