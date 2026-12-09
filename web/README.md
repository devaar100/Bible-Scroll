# web/: the public site (https://biblescroll.web.app)

A second Firebase Hosting site, `biblescroll`, in the `biblescroll-content` project (created 2026-11-25). It's the URL
for Google Play: privacy policy, terms and support.

| Page | English | Spanish | Source |
|---|---|---|---|
| Home | `/` | `/es/` | `_src/home.{en,es}.html` |
| Privacy policy | `/privacy/` | `/privacy/es/` | **generated** by `tools/build_privacy_page.py` from the app's privacy_* strings (the same text S8 Legal → Privacy shows). Never edit by hand |
| Terms of use | `/terms/` | `/terms/es/` | `_src/terms.{en,es}.html` (English prevails) |
| Support | `/support/` | `/support/es/` | `_src/support.{en,es}.html` |

Home, terms and support are body fragments in `web/_src/`, wrapped by `tools/build_site.py`. Every page gets the same
header (app icon, name, links) and footer from `tools/site_chrome.py`, and one stylesheet, `site.css`: the app's
Paper/Charcoal neutrals, Amber accent, Literata and Inter. Fonts and the icon (`img/`, from
app/src/main/ic_launcher-playstore.png) are served from this site, so pages make no third-party requests.

```sh
python3 tools/build_site.py                  # after editing web/_src/ or tools/site_chrome.py
python3 tools/build_privacy_page.py          # after changing any privacy_* string, PRIVACY_UPDATED, supportEmail or developerName
python3 tools/build_privacy_page.py --check  # fails if the pages are out of date (LegalTextTest runs the same check)
cd web && firebase deploy --only hosting --project biblescroll-content
```

Not on the content site (`biblescroll-content.web.app`): `pipeline publish` deploys `pipeline/out/site/` as a complete
release there, which would wipe these pages. This site has its own deploy history and the content publish can't touch it.

Before release: have the privacy policy and terms reviewed (docs/privacy-inventory.md → "For legal review"). When
subscriptions are built, update the terms (section 8 is drafted as "if we offer them") and the privacy policy.
