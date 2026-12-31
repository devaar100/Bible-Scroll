# Write Sirach verse studies

For each verse in your pack (pipeline/sirach/in/sNN.txt: `ID<TAB>WEB text`, in order, so neighbouring lines are the
context) write one JSON line to pipeline/sirach/out/sNN.jsonl:

{"id":"SIR.1.1","meaning":"…","historicalContext":"…","lifeInBibleTimes":"…","theology":"…","applyIt":"…","theme":"Wisdom"}

Write every verse yourself, judging it on its own words. No scripts that generate or template prose, no shared stock
sentences across verses. Append in batches of about 10 verses (so work survives an interruption; skip IDs already in
the out file). Use a unique helper filename if you need one.

Section word counts (whitespace words): meaning 40-90; historicalContext 40-90; lifeInBibleTimes 30-80;
theology 70-95; applyIt 25-60.

- Readers are Christians of many traditions and curious non-believers. Warm, plain English; short sentences.
- Say only what the verse and its neighbours say, or what is well established. No invented facts, quotes,
  statistics or archaeology; hedge what is uncertain ("probably", "often").
- meaning: what the verse says, in context. historicalContext: what is happening at this point of the passage, at
  most one short sentence of book background; never begin with "This verse", "The verse" or "Verse".
- lifeInBibleTimes: one custom, object or way of life the verse or its neighbours mention.
- theology: what it shows about God, people and faith. Don't argue the canon question. Be fair where traditions
  differ (e.g. almsgiving atoning for sins, prayer for the dead, free will): name the views briefly.
- applyIt: one gentle, concrete invitation. Hard sayings (on women, slaves, beating children) are said plainly and
  put in their ancient setting; never invite anyone to harm, and don't present them as rules for today.
- Never refer to verses by number or position ("verse 5", "the next verse"). Cite no Bible references at all.
  Name no Greek or Hebrew words. Don't mention the app, AI or these instructions. Plain text, no markdown.
- Do not quote more than a few words of the verse.

theme: the Discover feed label. One exactly as listed in pipeline/discover_label/themes.txt (curly apostrophe ’),
or "SKIP" when the verse is weak or misleading alone: lists and names, narrative setting, fragments that need the
next line, harsh sayings about women, slaves, children, enemies or foreigners. Ask: would someone scrolling be glad
to stop on this verse alone?

When your whole pack is written, run `python3 pipeline/sirach/check.py sNN` and fix what it reports until it says OK.
