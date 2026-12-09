# Google Play listing: positioning and screenshots

Drafted 2026-11-26. The screenshots are built by `tools/build_store_screenshots.py` (store/README.md).

## 1. What the app offers

| Feature | What the person gets |
|---|---|
| Verse feed | One verse per screen, swipe up for the next: the scrolling habit, pointed at Scripture |
| Likes, notes, bookmarks | Keep the verses that speak to you |
| Verse studies | Meaning, background, "Did you know?", how to apply it, the Greek or Hebrew word by word, cross references |
| Discover | A stream of verse cards with a one-line insight, by theme (generosity, anxiety, purpose...) |
| Devotional + reading plans | A short devotional every day; 29 plans (John in 21 days...) or build your own; picks up where you left off |
| Verse of the Day, reminder, streak | A daily nudge and a reason to come back |
| Home-screen widget | A verse on the home screen, three sizes; the large one has Like, Next and Study |
| Community vote | Each month readers pick a ministry; we donate to the winner |
| Translations | WEB, KJV, BSB in English; Reina-Valera 1909 in Spanish; Spanish app |
| Privacy | No account, no ads; notes and likes stay on the phone; works offline once downloaded (not "no tracking": Firebase Analytics and Crashlytics since 1.0.1) |

## 2. Who it's for, and what they need

| Segment | Who | Need (in their words) | What we show |
|---|---|---|---|
| **1. Scroll-guilty Christians (primary)** | 16 to 35, hours a day on short-video and social apps, believe but rarely open a Bible | "I waste so much time on my phone. I want that time to go somewhere good, without effort." | The feed: same gesture, better content |
| **2. New or returning readers** | New believers, people coming back to faith, Bible feels long and hard | "I don't understand what I'm reading." | Studies: plain meaning, background |
| **3. Curious deep-divers** | Small-group leaders, students, people who like the "why" | "What did it actually say in the original?" | Greek and Hebrew word by word |
| **4. Habit builders** | Busy adults who want a daily rhythm | "I want five minutes with God every day, and I keep forgetting." | Daily devotional, plans, widget, reminder |
| **5. Ad-weary and privacy-minded** | Tired of ad-filled, sign-up-first Bible apps | "Just let me read." | No ads, no account |
| **6. Givers** | Want their faith to do something | "I'd like to help, simply." | The monthly ministry vote |

Spanish speakers cut across all six (Spanish app and Reina-Valera 1909): a Spanish screenshot set is a cheap win later.

## 3. Positioning

**One line:** turn the time you spend scrolling into time in Scripture, and actually understand what you read.

**The order of the screenshots follows the decision:** most people see only the first two or three in search results,
so those carry the hook (segment 1) and the main difference from a plain Bible app (understanding, segments 2 and 3).
Habit, giving and trust follow for people who swipe on.

**Rules for the images:**
- One idea per image. A headline of 2 to 5 words, very large (Literata, about 110 px on a 1080 px image). No subtitle
  unless it adds a fact.
- Show the real app, large. One "callout" per image: the key detail lifted out of the phone and enlarged (a Greek
  word, the Vote button), so it reads at thumbnail size.
- The app's own look: Paper and Charcoal backgrounds, one amber word per headline, no gradients, no stickers.
- Honest: only claim what the app does today. Don't say "every verse" (not every verse has a study yet) or "free"
  (subscriptions are planned).

## 4. Storyboard

| # | Headline | Visual | Callout | Segment |
|---|---|---|---|---|
| 1 | Don’t ~~doom~~scroll. **Bible** scroll. (small: Get closer to God, with every scroll.) | Feed on Paper, John 3:16 liked, a big tilted phone | None | 1 |
| 2 | Know what it **means** | Study page | The Meaning section, enlarged | 2 |
| 3 | Read the original **Greek** | Word-by-word chips | One word chip, enlarged | 3 |
| 4 | Your daily **five minutes** | Home: devotional and plans | The devotional card | 4 |
| 5 | Find verses **for today** | Discover card, Luke 6:38 (light) | None | 1, 2 |
| 6 | Choose where **we give** | Community vote | The Vote button row | 6 |
| 7 | No ads. No account. **Just Scripture.** | App icon and name | None | 5 |

Not yet: a widget image ("A verse on your **home screen**") needs a real capture of the large widget on a home screen;
it would go in at position 5.

Feature graphic (1024 x 500, store/feature_graphic.png): the image 1 headline and subline on the left, the app icon and
name below, the tilted phone on the right. Google shows it as the cover of a promo video and in featured placements;
keep the centre clear (a video's play button sits there).

## 5. Spanish listing (es-419 and es-ES)

Studies and the word-by-word Greek are in English only (the app says so). The Spanish set still shows them (user
decision 2026-11-27), with Spanish headlines over the English screens, and the description says studies are in English.

**Short description (80 max):** Lee la Biblia como lees tu feed: un versículo por pantalla. Sin anuncios.

**Full description:**

> ¿Pasas horas deslizando el dedo por el móvil? Dale a ese tiempo un mejor destino.
>
> Bible Scroll te muestra la Biblia un versículo por pantalla. Desliza hacia arriba para pasar al siguiente, igual que
> en tus redes, pero cada vez te acercas más a Dios.
>
> **Lo que encontrarás**
> • La Reina-Valera 1909 en español, y WEB, KJV y BSB en inglés
> • Un devocional corto cada día y planes de lectura, como Juan en 21 días
> • Descubre: versículos por tema (generosidad, ansiedad, propósito...) para lo que estás viviendo hoy
> • Versículo del día, recordatorio diario y racha de lectura
> • Widget para la pantalla de inicio, en tres tamaños
> • Me gusta, notas y marcadores para guardar los versículos que te hablan
> • Comunidad: cada mes los lectores eligen un ministerio, y donamos al más votado
>
> **Sin anuncios. Sin cuenta. Solo la Palabra.**
> No necesitas registrarte. Tus notas y tus me gusta se quedan en tu teléfono, y la app funciona sin conexión.
>
> Los estudios bíblicos detallados están, por ahora, solo en inglés.

**Screenshots (store/es/):**

| # | Headline | Visual |
|---|---|---|
| 1 | Menos ~~doom~~scroll. Más **Biblia**. (small: Acércate a Dios en cada scroll.) | Feed on Paper, Juan 3:16 (RV1909) |
| 2 | Entiende lo que **significa** | Study page (English capture) |
| 3 | Lee el **griego** original | Word-by-word chips (English capture) |
| 4 | Tus **cinco minutos** diarios | Inicio: devocional y planes |
| 5 | Versículos **para hoy** | Descubrir (theme label and insight still in English) |
| 6 | Elige a quién **donamos** | Comunidad |
| 7 | Sin anuncios. Sin cuenta. **Solo la Palabra.** | Icon and name |

Feature graphic: store/feature_graphic_es.png, same layout with the Spanish headline.
