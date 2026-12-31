"""Checked writer output -> out/studies/{1MA,2MA}.c.v.json; --discover also lists the themed ones. Run from pipeline/."""
import datetime, hashlib, json, pathlib, re, sys
D = pathlib.Path(__file__).parent
sys.path.insert(0, str(D))
import check

PROSE = ('meaning', 'historicalContext', 'lifeInBibleTimes', 'theology', 'didYouKnow', 'applyIt')
CITATION = {'source': 'World English Bible with Deuterocanon (eBible.org)', 'licence': 'Public domain', 'url': 'https://ebible.org/web/'}

def trim(text):
    """Drop short fragments tacked on to reach a word count ("Listen.", "Start small.")."""
    parts = re.split(r'(?<=[.!?])\s+', text.strip())
    while len(parts) > 1 and len(parts[-1].split()) <= 6:
        parts.pop()
    return ' '.join(parts)


names = [f'm{n:02d}' for n in range(1, 11)]
bad = [n for n in names if check.check(n)]
if bad:
    sys.exit(f'packs not passing: {bad}')
rows = {r['id']: r for n in names for r in map(json.loads, filter(str.strip, (D / 'out' / f'{n}.jsonl').read_text().splitlines()))}
key = lambda i: (i.split('.')[0], *map(int, i.split('.')[1:]))
order = sorted(rows, key=key)
now = datetime.datetime.now(datetime.timezone.utc).strftime('%Y-%m-%dT%H:%M:%SZ')
for i in order:
    prose = {k: trim(rows[i].get(k, '')) for k in PROSE}
    study = {'id': i, 'schemaVersion': 3,
             'contentVersion': hashlib.sha256(json.dumps(prose, sort_keys=True).encode()).hexdigest()[:12],
             'originalLanguage': {'language': 'greek', 'textBasis': 'critical', 'words': []},
             'crossReferences': [], **prose, 'citations': [CITATION], 'status': 'auto_checked',
             'meta': {'model': 'claude-sonnet-5-6', 'generatedAt': now}}
    (D.parent / 'out' / 'studies' / f'{i}.json').write_text(json.dumps(study, ensure_ascii=False, indent=2) + '\n')
print(len(order), 'studies written')

if '--discover' in sys.argv:
    # Cards show in file order, so new ones are spread evenly through the list instead of appended.
    listing = D.parent / 'discover.txt'
    lines = listing.read_text().splitlines()
    have = {l.split()[0] for l in lines if l.strip() and not l.startswith('#')}
    new = [f"{i} {rows[i]['theme']}" for i in order if rows[i]['theme'] != 'SKIP' and i not in have]
    cards = sum(1 for l in lines if l.strip() and not l.startswith('#'))
    step, seen, out, todo = max(1, cards // (len(new) + 1)), 0, [], iter(new)
    for l in lines:
        out.append(l)
        if l.strip() and not l.startswith('#'):
            seen += 1
            if seen % step == 0 and (x := next(todo, None)):
                out.append(x)
    listing.write_text('\n'.join(out + list(todo)) + '\n')
    print(len(new), 'added to discover.txt')
