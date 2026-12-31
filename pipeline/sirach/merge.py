"""Checked writer output -> out/studies/SIR.c.v.json and, with --discover, discover.txt. Run from pipeline/."""
import datetime, hashlib, json, pathlib, re, sys
D = pathlib.Path(__file__).parent
sys.path.insert(0, str(D))
import check

PROSE = ('meaning', 'historicalContext', 'lifeInBibleTimes', 'theology', 'didYouKnow', 'applyIt')
CITATION = {'source': 'World English Bible with Deuterocanon (eBible.org)', 'licence': 'Public domain', 'url': 'https://ebible.org/web/'}
MODEL = 'claude-sonnet-5-6'

def trim(text):
    """Drop the short fragments writers tacked on to reach the word minimum ("Listen.", "Start small.")."""
    parts = re.split(r'(?<=[.!?])\s+', text.strip())
    while len(parts) > 1 and len(parts[-1].split()) <= 6:
        parts.pop()
    return ' '.join(parts)


names = [f's{n:02d}' for n in range(1, 13)]
bad = [n for n in names if check.check(n)]
if bad:
    sys.exit(f'packs not passing: {bad}')
rows = {}
for n in names:
    for line in (D / 'out' / f'{n}.jsonl').read_text().splitlines():
        if line.strip():
            row = json.loads(line)
            rows[row['id']] = row
dropped = {'SIR.11.15', 'SIR.16.15', 'SIR.19.18', 'SIR.22.9', 'SIR.26.19'}  # bridged, omitted verses
for i in dropped:
    rows.pop(i, None)
order = sorted(rows, key=lambda i: tuple(map(int, i.split('.')[1:])))
now = datetime.datetime.now(datetime.timezone.utc).strftime('%Y-%m-%dT%H:%M:%SZ')
studies = D.parent / 'out' / 'studies'
for i in order:
    prose = {k: trim(rows[i].get(k, '')) for k in PROSE}
    study = {'id': i, 'schemaVersion': 3,
             'contentVersion': hashlib.sha256(json.dumps(prose, sort_keys=True).encode()).hexdigest()[:12],
             # No word-level data exists for Sirach, so the app shows no original-words section.
             'originalLanguage': {'language': 'greek', 'textBasis': 'critical', 'words': []},
             'crossReferences': [], **prose, 'citations': [CITATION], 'status': 'auto_checked',
             'meta': {'model': MODEL, 'generatedAt': now}}
    (studies / f'{i}.json').write_text(json.dumps(study, ensure_ascii=False, indent=2) + '\n')
print(len(order), 'studies written')
if '--discover' in sys.argv:
    listing = D.parent / 'discover.txt'
    text = listing.read_text()
    have = {l.split()[0] for l in text.splitlines() if l.strip() and not l.startswith('#')}
    new = [f"{i} {rows[i]['theme']}" for i in order if rows[i]['theme'] != 'SKIP' and i not in have]
    listing.write_text(text + ('' if text.endswith('\n') else '\n') + ''.join(l + '\n' for l in new))
    print(len(new), 'added to discover.txt')
