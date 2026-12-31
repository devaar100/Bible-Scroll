"""`python3 pipeline/deuterocanon/check.py [dNN ...]`: every verse of each pack written once, within limits."""
import json, pathlib, re, sys
D = pathlib.Path(__file__).parent
THEMES = set((D.parent / 'discover_label' / 'themes.txt').read_text().splitlines()) - {''} | {'SKIP'}
LIMITS = {'meaning': (8, 110), 'historicalContext': (8, 110), 'lifeInBibleTimes': (8, 95),
          'theology': (8, 110), 'applyIt': (5, 75)}
BAD = re.compile(r"\b(verses? \d+|v\. ?\d|next verse|previous verse|verse before|\d+:\d+)\b|^(This verse|The verse|Verse)\b", re.I)


def check(name):
    ids = [l.split('\t')[0] for l in (D / 'in' / f'{name}.txt').read_text().splitlines() if l[:4] in ('TOB.', 'JDT.', 'WIS.', 'BAR.', 'ESG.', 'DAG.')]
    out = D / 'out' / f'{name}.jsonl'
    rows, problems = {}, []
    for n, line in enumerate(out.read_text().splitlines() if out.exists() else []):
        if not line.strip():
            continue
        try:
            row = json.loads(line)
            rows[row['id']] = row
        except (ValueError, KeyError):
            problems.append(f'line {n + 1}: bad JSON')
    problems += [f'{i} missing' for i in ids if i not in rows]
    problems += [f'{i} not in pack' for i in rows if i not in ids]
    for i, row in rows.items():
        for k, (lo, hi) in LIMITS.items():
            words = len(str(row.get(k, '')).split())
            if not lo <= words <= hi:
                problems.append(f'{i} {k} {words} words (want {lo}-{hi})')
            elif BAD.search(row[k]) and not (k != 'historicalContext' and re.match(r'(This|The) verse', row[k])):
                problems.append(f'{i} {k} refers to a verse number/position or has a banned opening')
        if row.get('theme') not in THEMES:
            problems.append(f"{i} unknown theme {row.get('theme')!r}")
    return problems


if __name__ == '__main__':
    failed = 0
    for name in sys.argv[1:] or [f'd{n:02d}' for n in range(1, 13)]:
        found = check(name)
        failed += bool(found)
        print(name, 'OK' if not found else f'{len(found)} problems')
        for p in found[:40]:
            print('  ' + p)
    sys.exit(1 if failed else 0)
