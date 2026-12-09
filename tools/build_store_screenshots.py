#!/usr/bin/env python3
"""
Builds the Google Play phone screenshots (1080 x 1920, 9:16) from real app screens. Positioning, audiences and the
storyboard are in docs/store-listing.md.

    store/raw/*.png  (full phone screenshots from the qa build, 1080 x 2408)
        -> store/en/01_feed.png ..., store/es/... : a big headline, the screen in a phone frame running off the bottom
           edge, and one "callout": a detail lifted out of the same screenshot and enlarged so it reads at thumbnail size.
        -> store/feature_graphic.png, store/feature_graphic_es.png (1024 x 500): the image 1 hook beside a tilted phone.

    python3 tools/build_store_screenshots.py

Needs Google Chrome (headless) and ffmpeg. Edit SHOTS to change headlines, screens or callouts.
"""
from __future__ import annotations

import html
import subprocess
import tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
STORE = ROOT / "store"
RAW = STORE / "raw"
FONTS = ROOT / "web/fonts"
LOGO = ROOT / "web/img/logo.png"
CHROME = "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"

PAPER = dict(bg="#FAF6EF", title="#1F1B17", sub="#5A524A", accent="#825400", frame="#1F1B17", ring="#FAF6EF")
CHARCOAL = dict(bg="#1B1A19", title="#ECE6DF", sub="#B9B1A8", accent="#F0C062", frame="#4A4541", ring="#1B1A19")

#: Raw rows shown in the phone stop above the tab bar (2040), except where the shot gives its own last row: light
#: screens may show their (light) tab bar, but the feed and Discover screenshots predate the 2026-11-25 tab-bar fix.
SCREEN_BOTTOM = 2040
SCREEN_BOTTOM_FOR = {"home2": 2275, "home2_es": 2275}

#: Phone geometry on the 1080 x 1920 image (see CSS): screen top edge (frame + .screen padding) and scale from raw pixels.
SCREEN_TOP = 542 + 48
SCALE = 800 / 1080

#: name, raw screenshot, first raw row shown in the phone, theme, headline (*accent*), callout:
#:   ("crop", x, y, w, h, width_px): that part of the raw screenshot, enlarged to width_px and centred on where it sits
#:   in the phone, so it reads as lifted out of the screen; ("chip", text, top_px); or None.
SHOTS = {
    "en": [
        ("01_feed", "feed_light", 100, PAPER, "Don’t ~~doom~~scroll.|*Bible* scroll.", ("hero", "Get closer to God, with every scroll.")),
        ("02_meaning", "study", 100, PAPER, "Know what it *means*", ("crop", 40, 1170, 1000, 470, 940)),
        ("03_greek", "study_s4", 100, PAPER, "Read the original *Greek*", ("crop", 440, 790, 300, 160, 500)),
        ("04_daily", "home2", 300, PAPER, "Your daily *five minutes*", ("crop", 50, 815, 980, 635, 900)),
        ("05_discover", "discover_light", 100, PAPER, "Find verses *for today*", None),
        ("06_give", "community", 100, PAPER, "Choose where *we give*", ("crop", 90, 1630, 860, 140, 880)),
        ("07_trust", None, 0, CHARCOAL, "No ads. No account. *Just Scripture.*", None),
    ],
    # Spanish UI, RV1909. The study and Greek images reuse the English captures (studies are in English only, and no
    # phone was connected to retake them in Spanish); Discover's theme labels and insights are still in English too.
    "es": [
        ("01_feed", "feed_light_es", 100, PAPER, "Menos ~~doom~~scroll.|Más *Biblia*.", ("hero", "Acércate a Dios en cada scroll.")),
        ("02_meaning", "study", 100, PAPER, "Entiende lo que *significa*", ("crop", 40, 1170, 1000, 470, 940)),
        ("03_greek", "study_s4", 100, PAPER, "Lee el *griego* original", ("crop", 440, 790, 300, 160, 500)),
        ("04_daily", "home2_es", 210, PAPER, "Tus *cinco minutos* diarios", ("crop", 50, 725, 980, 640, 900)),
        ("05_discover", "discover_light_es", 100, PAPER, "Versículos *para hoy*", None),
        ("06_give", "community_es", 100, PAPER, "Elige a quién *donamos*", ("crop", 90, 1630, 860, 140, 880)),
        ("07_trust", None, 0, CHARCOAL, "Sin anuncios. Sin cuenta. *Solo la Palabra.*", None),
    ],
}

#: Feature graphic per language: headline (same markup as SHOTS), subline, raw feed screenshot, output file.
FEATURE = {
    "en": ("Don’t ~~doom~~scroll.|*Bible* scroll.", "Get closer to God, with every scroll.", "feed_light", "feature_graphic.png"),
    "es": ("Menos ~~doom~~scroll.|Más *Biblia*.", "Acércate a Dios en cada scroll.", "feed_light_es", "feature_graphic_es.png"),
}
ICON = ROOT / "app/src/main/ic_launcher-playstore.png"

#: Small print on the closing card.
CLOSING_NOTE = {"en": "WEB · KJV · BSB · Reina-Valera 1909", "es": "Reina-Valera 1909 · WEB · KJV · BSB"}

CSS = """
@font-face { font-family: Literata; src: url("FONTS/literata.ttf"); font-weight: 200 900; }
@font-face { font-family: Inter; src: url("FONTS/inter.ttf"); font-weight: 100 900; }
html, body { margin: 0; width: 1080px; height: 1920px; overflow: hidden; }
body { background: BG; font-family: Inter, sans-serif; position: relative; }
h1 { position: absolute; top: 150px; left: 80px; right: 80px; margin: 0; text-align: center;
  font: 650 116px/1.04 Literata, serif; letter-spacing: -2px; color: TITLE; }
h1 em { font-style: normal; color: ACCENT; }
.phone { position: absolute; left: 50%; top: 520px; width: 800px; transform: translateX(-50%);
  background: FRAME; border-radius: 96px; padding: 22px; }
.phone .screen { border-radius: 74px; overflow: hidden; background: BG; padding-top: 48px; }
.phone img { display: block; width: 100%; }
.callout { position: absolute; left: 50%; transform: translateX(-50%); border-radius: 36px; overflow: hidden;
  border: 8px solid RING; box-shadow: 0 40px 90px rgba(0,0,0,.30), 0 8px 24px rgba(0,0,0,.18); }
.callout img { display: block; width: 100%; }
.chip { position: absolute; left: 50%; transform: translateX(-50%); white-space: nowrap; background: ACCENT; color: BG;
  font: 600 46px Inter, sans-serif; padding: 30px 48px; border-radius: 999px; box-shadow: 0 30px 70px rgba(0,0,0,.35); }
.chip span { display: inline-block; margin-right: 18px; font-size: 52px; }
/* Hero (first image): the "doomscroll" hook on Paper, a big dark phone tilted and off-centre, showing the light (Paper) feed. */
body.hero { background: radial-gradient(1000px 1000px at 62% 64%, rgba(130,84,0,.10), rgba(130,84,0,0) 70%), BG; }
.hero h1 { top: 120px; font-size: 106px; line-height: 1.06; text-align: left; left: 80px; right: 20px; white-space: nowrap; }
.hero h1 s { text-decoration: line-through; text-decoration-color: ACCENT; text-decoration-thickness: 14px; color: SUB; }
.hero .sub { position: absolute; top: 380px; left: 84px; font: 500 46px Inter, sans-serif; color: SUB; margin: 0; }
.hero .phone { left: 590px; top: 560px; width: 860px; transform: translateX(-50%) rotate(-5deg);
  padding: 18px; border-radius: 104px; background: #1F1B17;
  box-shadow: 0 60px 120px rgba(31,27,23,.35), 0 12px 30px rgba(31,27,23,.20), inset 0 0 0 3px #4A4541; }
.hero .screen { border-radius: 86px; overflow: hidden; background: #FAF6EF; padding-top: 70px; }
.hero .phone img { border-radius: 0; }
.hero .cam { position: absolute; top: 46px; left: 50%; width: 30px; height: 30px; margin-left: -15px; border-radius: 50%;
  background: #0B0A0A; box-shadow: 0 0 0 4px #2A2826; }
.hero .btn { position: absolute; right: -10px; width: 10px; border-radius: 0 6px 6px 0; background: #3B3937; }
.end { position: absolute; inset: 0; display: flex; flex-direction: column; align-items: center; justify-content: center; }
.end img { width: 300px; height: 300px; border-radius: 70px; margin-bottom: 90px; }
.end h1 { position: static; font-size: 140px; line-height: 1.08; }
.end p { font: 500 40px Inter, sans-serif; color: SUB; margin: 90px 0 0; letter-spacing: 1px; }
"""


def headline(text: str) -> str:
    """*accent*, ~~struck through~~, | for a line break."""
    parts = html.escape(text).split("*")
    out = "".join(f"<em>{p}</em>" if i % 2 else p for i, p in enumerate(parts))
    parts = out.split("~~")
    out = "".join(f"<s>{p}</s>" if i % 2 else p for i, p in enumerate(parts))
    return out.replace("|", "<br>")


def crop(src: Path, box: tuple[int, int, int, int], out: Path) -> Path:
    x, y, w, h = box
    subprocess.run(["ffmpeg", "-v", "error", "-y", "-i", str(src), "-vf", f"crop={w}:{h}:{x}:{y}", str(out)], check=True)
    return out


def page(theme: dict, title: str, screen: Path | None, screen_y: int, callout, callout_img: Path | None, lang: str) -> str:
    css = CSS.replace("FONTS", FONTS.as_uri())
    for key in ("bg", "title", "sub", "accent", "frame", "ring"):
        css = css.replace(key.upper(), theme[key])
    if screen is None:
        title_html = headline(title).replace(". ", ".<br>")
        body = (f'<div class="end"><img src="{LOGO.as_uri()}"><h1>{title_html}</h1>'
                f'<p>{html.escape(CLOSING_NOTE[lang])}</p></div>')
        return f'<!doctype html><html><head><meta charset="utf-8"><style>{css}</style></head><body>{body}</body></html>'
    if callout and callout[0] == "hero":
        phone = (f'<div class="phone"><div class="screen"><img src="{screen.as_uri()}"></div><div class="cam"></div>'
                 '<div class="btn" style="top:300px;height:150px"></div><div class="btn" style="top:500px;height:90px"></div></div>')
        return (f'<!doctype html><html><head><meta charset="utf-8"><style>{css}</style></head>'
                f'<body class="hero"><h1>{headline(title)}</h1><p class="sub">{html.escape(callout[1])}</p>'
                f'{phone}</body></html>')
    body = f'<h1>{headline(title)}</h1><div class="phone"><div class="screen"><img src="{screen.as_uri()}"></div></div>'
    if callout and callout[0] == "crop":
        _, x, y, w, h, width = callout
        centre = SCREEN_TOP + (y + h / 2 - screen_y) * SCALE
        top = round(centre - (h * width / w + 16) / 2)
        body += f'<div class="callout" style="top:{top}px;width:{width}px"><img src="{callout_img.as_uri()}"></div>'
    elif callout and callout[0] == "chip":
        body += f'<div class="chip" style="top:{callout[2]}px"><span>↑</span>{html.escape(callout[1])}</div>'
    return f'<!doctype html><html><head><meta charset="utf-8"><style>{css}</style></head><body>{body}</body></html>'


FEATURE_CSS = """
@font-face { font-family: Literata; src: url("FONTS/literata.ttf"); font-weight: 200 900; }
@font-face { font-family: Inter; src: url("FONTS/inter.ttf"); font-weight: 100 900; }
html, body { margin: 0; width: 1024px; height: 500px; overflow: hidden; }
body { position: relative; font-family: Inter, sans-serif; color: #1F1B17;
  background: radial-gradient(600px 500px at 78% 70%, rgba(130,84,0,.12), transparent 70%), #FAF6EF; }
h1 { position: absolute; left: 64px; top: 92px; margin: 0; font: 650 60px/1.05 Literata, serif; letter-spacing: -1px; }
h1 em { font-style: normal; color: #825400; }
h1 s { color: #5A524A; text-decoration: line-through; text-decoration-color: #825400; text-decoration-thickness: 8px; }
.sub { position: absolute; left: 64px; top: 236px; margin: 0; font: 500 24px Inter, sans-serif; color: #5A524A; }
.brand { position: absolute; left: 64px; bottom: 56px; display: flex; align-items: center; gap: 14px; font: 600 26px Inter; }
.brand img { width: 56px; height: 56px; border-radius: 14px; }
.phone { position: absolute; left: 668px; top: 70px; width: 320px; transform: rotate(-6deg); padding: 10px;
  border-radius: 52px; background: #1F1B17; box-shadow: 0 30px 60px rgba(31,27,23,.35), inset 0 0 0 2px #4A4541; }
.screen { border-radius: 43px; overflow: hidden; padding-top: 34px; background: #FAF6EF; }
.screen img { display: block; width: 100%; }
"""


def render(src: Path, out: Path, width: int, height: int) -> None:
    subprocess.run(
        [CHROME, "--headless=new", "--disable-gpu", "--hide-scrollbars", "--allow-file-access-from-files",
         "--force-device-scale-factor=1", f"--window-size={width},{height}", f"--screenshot={out}", src.as_uri()],
        check=True, capture_output=True,
    )


def feature_page(title: str, sub: str, screen: Path) -> str:
    css = FEATURE_CSS.replace("FONTS", FONTS.as_uri())
    return (f'<!doctype html><html><head><meta charset="utf-8"><style>{css}</style></head><body>'
            f'<h1>{headline(title)}</h1><p class="sub">{html.escape(sub)}</p>'
            f'<div class="brand"><img src="{ICON.as_uri()}">Bible Scroll</div>'
            f'<div class="phone"><div class="screen"><img src="{screen.as_uri()}"></div></div></body></html>')


def main() -> None:
    with tempfile.TemporaryDirectory() as tmp_dir:
        tmp = Path(tmp_dir)
        for lang, shots in SHOTS.items():
            out_dir = STORE / lang
            out_dir.mkdir(parents=True, exist_ok=True)
            for old in out_dir.glob("*.png"):
                old.unlink()
            for name, raw, screen_y, theme, title, callout in shots:
                bottom = SCREEN_BOTTOM_FOR.get(raw, SCREEN_BOTTOM)
                box = (0, screen_y, 1080, bottom - screen_y)
                screen = crop(RAW / f"{raw}.png", box, tmp / f"{name}_screen.png") if raw else None
                callout_img = None
                if callout and callout[0] == "crop":
                    callout_img = crop(RAW / f"{raw}.png", callout[1:5], tmp / f"{name}_callout.png")
                src = tmp / f"{name}.html"
                src.write_text(page(theme, title, screen, screen_y, callout, callout_img, lang))
                out = out_dir / f"{name}.png"
                render(src, out, 1080, 1920)
                print(f"Wrote {out.relative_to(ROOT)}")
        for lang, (title, sub, raw, file) in FEATURE.items():
            screen = crop(RAW / f"{raw}.png", (0, 100, 1080, 1500), tmp / f"feature_{lang}.png")
            src = tmp / f"feature_{lang}.html"
            src.write_text(feature_page(title, sub, screen))
            out = STORE / file
            render(src, out, 1024, 500)
            print(f"Wrote {out.relative_to(ROOT)}")


if __name__ == "__main__":
    main()
