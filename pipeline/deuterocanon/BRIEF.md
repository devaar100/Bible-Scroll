# Write deuterocanon verse studies

For each verse in your pack (pipeline/deuterocanon/in/dNN.txt: book background, then `ID<TAB>WEB text`, in order, so
neighbouring lines are the context) write one JSON line to pipeline/deuterocanon/out/dNN.jsonl:

{"id":"TOB.1.1","meaning":"…","historicalContext":"…","lifeInBibleTimes":"…","theology":"…","applyIt":"…","theme":"SKIP"}

Write every verse yourself, judging it on its own words. No scripts that generate or template prose, no shared stock
sentences across verses. **Append to the out file after every 10 verses**, so work survives a usage limit; if the out
file already has lines, skip those IDs and carry on. Use a unique helper filename if you need one.

Usual lengths (words): meaning about 40-60; historicalContext 40-60; lifeInBibleTimes 30-50; theology 50-80;
applyIt 25-40. **Never pad.** When there is nothing more to say, stop: a shorter section is better than filler such as
"Listen." or "Start small.". Many of these verses are narrative, so keep theology modest and honest.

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
or "SKIP". **SKIP is the default.** Story, speeches that need their setting, lists, names, letters, violence and
half sentences are always SKIP. Give a theme only to a complete saying, prayer or statement of trust that someone
would be glad to read with nothing around it. In ESG and DAG, give themes only inside the added prayers and songs.

There is no length minimum beyond a real sentence or two per section.

When your whole pack is written, run `python3 pipeline/deuterocanon/check.py dNN` and fix what it reports until it says OK.
