# Project: free Android Bible-scrolling app

Full spec: docs/spec.md. Background: docs/context.md. Read the relevant spec section before building a screen.

## Hard rules
- Free for now; subscriptions come later (user decision 2026-11-25, docs/decisions.md). Until that session: no billing library (Qonversion pulls Play Billing in transitively, decisions #30; the app calls none of it), entitlement checks or "premium" flags in code, and no paywalls or upsell copy. Never: ads or tracking SDKs. When subscriptions are built, use Google Play Billing only, and update the privacy strings, docs/privacy-inventory.md, docs/network-calls.md, docs/data-safety.md and web/terms/ in the same change.
- Original name, copy, colours and art. Exception (user decision 2026-11-25): free-licence Unsplash stock photos on Home, plans and the onboarding welcome, bundled in res/drawable-nodpi and listed in feature/home/HomePhotos.kt with photographer and source (Unsplash License: no credit needed, none shown in the app). Add any new photo there too.

## Privacy & network (decided 2026-11-18; reasons in docs/decisions.md)
- No accounts, no sign-in, no sync. All user data stays on the device. A new phone is covered by Android Auto Backup plus manual export/import (S9 Data & backup, Session 29).
- No Firebase Auth, no App Check, and no ads SDK. No AD_ID permission in the merged manifest.
- Since 1.0.1 (user decision 2026-11-28, decisions #28): Firebase Analytics + Crashlytics, always on, release build only (BuildConfig.FIREBASE_COLLECTION; manifest starts both off). Screen views carry the screen name only, never verse/plan/note content. No other analytics or crash SDK, except Qonversion (user decision 2026-12-09, decisions #30): Analytics launch mode, launches only, every build type (no build flag; debug/qa launches count in the dashboard too), kids mode on (no advertising ID), no purchases reported until subscriptions exist. Keep R8 on: the Crashlytics plugin uploads the release mapping.
- Allowed network calls only: static content downloads from our CDN (no user identifiers), one anonymous Community vote counter in Cloud Firestore (add-one only, no IDs, no auth), Firebase Analytics/Crashlytics, Qonversion (api2/sdk-logs.qonversion.io), and Play In-App Review.
- Any new network call (host, library, worker or widget) must be added to docs/network-calls.md in the same change, and new stored or outgoing data to docs/privacy-inventory.md. After changing privacy_* strings: `python3 tools/build_privacy_page.py`. HTTPS only (network_security_config.xml).
- Keep updatedAt columns and tombstones on user tables: the Session 29 import merge depends on them.
- New user.db table or column: bump UserDatabase.VERSION, add it to data/backup/BackupFormat.kt (row class + entity mappers) and its merge key in BackupMerge.kt/BackupValidator.kt. ExportCoversSchemaTest fails until you do. New DataStore key: list it in BackupSettings.EXPORTED or NOT_EXPORTED.
- Backup rules are include-only (res/xml/backup_rules.xml, data_extraction_rules.xml): a new file that holds user data must be added there, or it won't survive a phone change.
- Run instrumented tests with `adb install -r` + `adb shell am instrument`, not `connectedAndroidTest`, on a phone with real data: Gradle uninstalls the app afterwards, which deletes its data.

## Phase 4 checklist (Data & Community)
- [x] Session 29: S9 Data & backup: Auto Backup rules, export/import with newest-change-wins merge on updatedAt, restore fix-ups, no-delete DB safety
- [x] Session 30a: RV1909 and BSB built into bible.db (tools/build_bible_db.py, eBible sources, LICENCES.md, tools/bible_db_report.md: RV1909 remapped to KJV keys, 18 merged verses, psalm titles split). App side done in 31b
- [x] Session 31a: localized plans/devotionals (pipeline `translate` with drift check; app shows them in the UI language), "studies are in English" note
- [x] Session 31b: bible.db v2 (BibleDatabase.VERSION bumps re-copy the asset; asset user_version must match), translation_info.has_red_letters read raw (picker note), onboarding Bible step on Spanish UIs (RV1909/WEB), reminder verses checked in all four translations
- [ ] Session 31c: wrap-up. Done: `qa` build type + docs/qa.md (checklist, size: AAB 18.3 MB, APK 13.9 MB), secrets scan of history (clean), docs/data-safety.md. All 63 instrumented tests pass on an SM-M146B (fixed Spanish book names showing in English: BookNames used a Resources sharing the AssetManager). qa run on the phone: onboarding (Spanish), feed, picker. Left: the rest of the docs/qa.md checklist (reminder, widget, Community test vote, backup restore, upgrade), by hand
- [x] Verse of the Day (H1 card + widget mode; definition in docs/spec.md)
- [x] H1 Home finished: Today's Reading (plans pager, Continue reading) and Verse Search (wheels + TalkBack dropdowns); card order in docs/spec.md
- [x] S7 Help & feedback + Report a problem (email intent only; support address bible.scroll.info@gmail.com, `supportEmail` in app/build.gradle.kts)
- [x] B8 Verse study from the feed (B7 "Study this verse", VOTD card): since 2026-11-25 these open the D2 study page (the sheet is gone), StudySession + StudyStateContent; debug-only study import (src/debug)
- [x] S5 Widget guide, S8 Legal (privacy, licences, sources, Licensee library list), S1 rows, docs/privacy-inventory.md, web/ public site at https://biblescroll.web.app (privacy generated, terms + support hand-written; deploy per web/README.md). Lawyer review list in docs/privacy-inventory.md
- [x] Verse scrubber (B1/B2/H11): segmented capsule track driven by the pager's continuous position, grab the active capsule to scrub, tap to jump, S2 Always / Only while scrolling / Off (spec "Verse scrubber", decisions #24). Screenshot and contrast tests per reading background
- [ ] Session 32: TBD
- [x] Session 33: C1/C2 Community anonymous monthly vote: local CommunityVote table (user.db v10) + Firestore REST add-one counter (backend/: rules, emulator tests need JDK 21, seed script). Fill pipeline/community/ministries.json with real ministries before release
- [ ] Session 34: TBD
- [x] 1.0.1 (build 2): Firebase Analytics + Crashlytics (release only), Play rating asks (data/rating/RatingAsks.kt; spec "Rating asks", decisions #29)

## Stack
Kotlin, Jetpack Compose, Material 3, minSdk 26. MVVM + unidirectional data flow, Hilt, Navigation Compose.
Room (bundled Bible DB via createFromAsset + separate user DB), DataStore for settings, Coil, WorkManager.

## Conventions
- All user-facing text in res/values/strings.xml: positional args (%1$s), plurals for counts, no "a + b" sentences. Two labels on one line: R.string.two_parts. Lists: formatList/localizedList (ListFormatter). Verse references: References (data/bible/References.kt), never "$name $c:$v". Book names come from BibleRepository.books() (localized via res/values*/books.xml). LocalizationTest guards these.
- After adding or changing strings: `python3 tools/export_strings.py` (docs/translation/). New strings appear in English in Spanish builds until translated.
- New screen with lots of text: add it to PseudoLocaleScreenshotTest (en-XA, 320 dp).
- One feature per session. Keep changes small; app must build and run after every task.
- Room reads off the main thread, exposed as Flow. ViewModels expose StateFlow<UiState>.
- UI sizes come from ui/theme/Tokens.kt: AppShapes (12/20/28 dp corners), Spacing (8 dp grid, 20 dp gutter), AppText roles (screenTitle, screenSubtitle, sectionLabel, cardTitle, itemTitle, button). No new corner sizes, gutters or typography `.copy(...)` styles; add a token if one is truly missing. Screens move onto them as they're redesigned (Community done). Look and feel: docs/ui-direction.md.
- Colour: neutrals plus one accent (the user's accent, colorScheme.primary; default Amber, chosen 2026-11-24 so it never blends with the red words of Jesus). The accent goes only on: the screen's main button, text links ("Read in context", "How it works"), "on" states (saved, bookmarked, studied, note added, "Your vote"), the selected tab, callout labels ("Did you know?", "Apply it") and the faint quote-mark ornament. Never on card backgrounds, panels or body text; no success/tint colours for decoration. Words of Jesus keep their own red, and likes are always red (Crimson; a red heart is the convention).
- Redesigning a screen: show the user an HTML mockup (light + dark, app colours and fonts) and get approval before writing Compose code.
- Fonts: Literata for Scripture/headlines, Inter for UI. Words of Jesus in red (tuned per reading background); likes are always red (Crimson on light, LikeRedDark #F04F57 on dark), whatever the accent.
- Use version catalog (gradle/libs.versions.toml) for all dependencies.
- After changes, run ./gradlew assembleDebug and fix errors before saying you're done.