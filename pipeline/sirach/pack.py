"""Sirach study packs: one in/sNN.txt per writer, from the WEB USFM. `python3 pipeline/sirach/pack.py`."""
import pathlib, sys, zipfile
D = pathlib.Path(__file__).parent
sys.path.insert(0, str(D.parent.parent / 'tools'))
import build_bible_db as b

PARTS = 12


def verses():
    text = zipfile.ZipFile(D / 'eng-web_usfm.zip').read('46-SIReng-web.usfm').decode('utf-8-sig')
    # parse_usfm only knows the 66-book codes; the code is just a gate, so parse under GEN.
    return b.parse_usfm(text.replace('\\id SIR', '\\id GEN', 1)).verses


BRIEF_BOOK = """Book: Sirach (The Wisdom of Jesus the Son of Sirach, also called Ecclesiasticus). Written in Hebrew by a
Jerusalem teacher, Jesus son of Sirach (Ben Sira), about 200-175 BC; his grandson translated it into Greek in Egypt
after 132 BC. Much of the Hebrew was later found again in part. Catholic and Orthodox Christians count it as
Scripture; Protestants and Jews generally don't, though many have valued it. Say "many" where unsure."""

if __name__ == '__main__':
    vs = verses()
    size = -(-len(vs) // PARTS)
    for n in range(PARTS):
        part = vs[n * size:(n + 1) * size]
        lines = [BRIEF_BOOK, '']
        for v in part:
            text = b.extract_jesus_ranges(b.strip_inline(' '.join(v.raw)))[0]
            if text:
                lines.append(f'SIR.{v.chapter}.{v.verse}\t{text}')
        (D / 'in' / f's{n + 1:02d}.txt').write_text('\n'.join(lines) + '\n')
    print(len(vs), 'verses in', PARTS, 'packs of', size, '; chapters', len({v.chapter for v in vs}))
