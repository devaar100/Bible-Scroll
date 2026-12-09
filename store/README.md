# store/: Google Play listing images

`en/` holds the phone screenshots for the listing: 1080 × 1920 PNG (9:16), 7 images, in upload order. Play allows
2 to 8 phone screenshots; at least 4 at 1080 px or more makes the app eligible for featured placements.

| # | File | Headline | Screen | Callout |
|---|---|---|---|---|
| 1 | 01_feed.png | Don’t ~~doom~~scroll. Bible scroll. (+ "Get closer to God, with every scroll.") | Feed, John 3:16 (liked), big tilted phone on Paper | Swipe-up gesture |
| 2 | 02_meaning.png | Know what it means | Study page | Meaning section |
| 3 | 03_greek.png | Read the original Greek | Word-by-word chips | One Greek word |
| 4 | 04_daily.png | Your daily five minutes | Home: reading, devotional, plans | Devotional card |
| 5 | 05_discover.png | Find verses for today | Discover card, Luke 6:38, dark | None |
| 6 | 06_give.png | Choose where we give | Community vote | Vote button row |
| 7 | 07_trust.png | No ads. No account. Just Scripture. | App icon, translations | None |

Why these, in this order: docs/store-listing.md (audiences, needs, rules for the images).

Rebuild after changing headlines or callouts (SHOTS in `tools/build_store_screenshots.py`) or replacing a raw screen:

```sh
python3 tools/build_store_screenshots.py
```

`raw/` holds full, unedited screenshots from the `qa` build on a phone (1080 × 2408, `adb exec-out screencap -p`).
The script crops the status bar and tab bar off and lifts the callouts out of the same screenshot.

Before publishing:
- Replace the app icon on 07 once the new logo is chosen (docs/logo-brief.md); it reads `web/img/logo.png`.
- Feed (01) and Discover (05) were taken before the 2026-11-25 tab-bar change: retake them (the tab bar is cropped off
  for now, so they still look right).
- Community (06) shows the ministries in `pipeline/community/ministries.json`; retake it if that list changes.
- Spanish listing (`es/`, same 7 images): 02 and 03 reuse the English study captures (`raw/study*.png`); retake them
  with the phone in Spanish (save as `raw/study_es.png`, `raw/study_s4_es.png`) and point the `es` SHOTS at them.
- A widget screenshot needs the widget placed on a real home screen; not included yet.

Note: raw/community_es.png is a real Spanish capture with the Caritas photo put back in (the phone was offline, so the
app showed its grey placeholder). Retake it on a connected phone if the Community screen changes.
