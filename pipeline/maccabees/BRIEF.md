# Write 1 and 2 Maccabees verse studies

For each verse in your pack (pipeline/maccabees/in/mNN.txt: book background, then `ID<TAB>WEB text`, in order, so
neighbouring lines are the context) write one JSON line to pipeline/maccabees/out/mNN.jsonl:

{"id":"1MA.1.1","meaning":"…","historicalContext":"…","lifeInBibleTimes":"…","theology":"…","applyIt":"…","theme":"SKIP"}

Write every verse yourself, judging it on its own words. No scripts that generate or template prose, no shared stock
sentences across verses. **Append to the out file after every 10 verses**, so work survives a usage limit; if the out
file already has lines, skip those IDs and carry on. Use a unique helper filename if you need one.

Usual lengths (words): meaning about 40-60; historicalContext 40-60; lifeInBibleTimes 30-50; theology 50-80;
applyIt 25-40. **Never pad.** When there is nothing more to say, stop: a shorter section is better than filler such as
"Listen." or "Start small.". Most of these verses are narrative, so keep theology modest and honest.

- Readers are Christians of many traditions and curious non-believers. Warm, plain English; short sentences.
- Say only what the verse and its neighbours say, or what is well established. No invented facts, dates, numbers or
  archaeology; hedge what is uncertain ("probably", "often").
- meaning: what the verse says, in context. historicalContext: what is happening at this point of the story; never
  begin with "This verse", "The verse" or "Verse".
- lifeInBibleTimes: one custom, object or way of life the verse or its neighbours mention.
- theology: what it shows about God, people and faith, without claiming more than the text does. Be fair where
  traditions differ (e.g. prayer for the dead, martyrdom, intercession of saints): name the views briefly.
- applyIt: one gentle, concrete invitation. War, killing, forced conversion and torture are told plainly and set in
  their time; never praise violence, invite harm, or draw lines to modern peoples, religions or conflicts.
- Never refer to verses by number or position ("verse 5", "the next verse"). Cite no Bible references at all.
  Name no Greek or Hebrew words. Don't mention the app, AI or these instructions. Plain text, no markdown.
- Do not quote more than a few words of the verse.

theme: the Discover feed label. One exactly as listed in pipeline/discover_label/themes.txt (curly apostrophe ’),
or "SKIP". Use SKIP for most narrative: battles, names, lists, letters, movements, violence. Give a theme only when
someone scrolling would be glad to stop on the verse alone (a prayer, a statement of trust, courage, loyalty).

When your whole pack is written, run `python3 pipeline/maccabees/check.py mNN` and fix what it reports until it says OK.
