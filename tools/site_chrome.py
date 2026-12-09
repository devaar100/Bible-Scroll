"""Header and footer shared by every page of the public site (web/, https://biblescroll.web.app).

Used by tools/build_privacy_page.py (privacy pages) and tools/build_site.py (home, terms, support). Change the
header or footer here, then run both scripts.
"""

import html

APP = "Bible Scroll"
EMAIL = None  # filled in by callers from app/build.gradle.kts (supportEmail)

LINKS = {
    "en": [("privacy", "/privacy/", "Privacy"), ("terms", "/terms/", "Terms"), ("support", "/support/", "Support")],
    "es": [("privacy", "/privacy/es/", "Privacidad"), ("terms", "/terms/es/", "Condiciones"), ("support", "/support/es/", "Ayuda")],
}
HOME = {"en": "/", "es": "/es/"}
OTHER_LANG = {"en": ("es", "Español"), "es": ("en", "English")}


def page(lang: str, title: str, current: str, other_url: str, body: str, email: str, description: str = "", note: str = "") -> str:
    """A complete page. [current] is "home", "privacy", "terms" or "support"; [other_url] the same page in the other language."""
    nav = "".join(
        f'<a href="{url}"{" aria-current=\"page\"" if key == current else ""}>{html.escape(label)}</a>'
        for key, url, label in LINKS[lang]
    )
    other_code, other_label = OTHER_LANG[lang]
    full_title = APP if current == "home" else f"{title} – {APP}"
    desc = f'\n<meta name="description" content="{html.escape(description, quote=True)}">' if description else ""
    comment = f"\n<!-- {note} -->" if note else ""
    return f"""<!doctype html>{comment}
<html lang="{lang}">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>{html.escape(full_title)}</title>{desc}
<link rel="icon" href="/img/favicon.png" type="image/png">
<link rel="preload" href="/fonts/literata.ttf" as="font" type="font/ttf" crossorigin>
<link rel="stylesheet" href="/site.css">
</head>
<body>
<header class="top"><div class="wrap">
<a class="brand" href="{HOME[lang]}"><img src="/img/logo.png" alt="" width="36" height="36"><span>{APP}</span></a>
<nav class="links">{nav}</nav>
</div></header>
<main><div class="wrap{' doc' if current != 'home' else ''}">
{body.strip()}
</div></main>
<footer class="bottom"><div class="wrap">
<span class="spacer">© 2026 {APP}</span>
<a href="mailto:{html.escape(email, quote=True)}">{html.escape(email)}</a>
<a href="{other_url}" hreflang="{other_code}">{other_label}</a>
</div></footer>
</body>
</html>
"""
