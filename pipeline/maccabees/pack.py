"""1 and 2 Maccabees study packs: one in/mNN.txt per writer, from the WEB USFM in ../sirach/."""
import pathlib, re, sys, zipfile
D = pathlib.Path(__file__).parent
sys.path.insert(0, str(D.parent.parent / 'tools'))
import build_bible_db as b

BOOKS = {
    '1MA': ('52-1MAeng-web.usfm', 6, """Book: 1 Maccabees. A history of the Jewish revolt led by Mattathias and his sons
(Judas, Jonathan, Simon) against the Seleucid king Antiochus IV and his successors, about 175-134 BC. Probably written
in Hebrew in Judea around 100 BC by an unknown author; it survives in Greek."""),
    '2MA': ('53-2MAeng-web.usfm', 4, """Book: 2 Maccabees. A Greek retelling, condensed from a longer work by Jason of
Cyrene, of events about 180-161 BC: the temple crisis, the martyrs and Judas Maccabeus. It opens with two letters to
Jews in Egypt. Not a sequel to 1 Maccabees but a parallel, more theological account."""),
}
CANON = "\nCatholic and Orthodox Christians count it as Scripture; Protestants and Jews generally don't, though Jews keep Hanukkah, which celebrates events told here."

if __name__ == '__main__':
    n = 0
    for code, (name, parts, about) in BOOKS.items():
        text = zipfile.ZipFile(D.parent / 'sirach' / 'eng-web_usfm.zip').read(name).decode('utf-8-sig')
        rows = []
        for v in b.parse_usfm(re.sub(r'\\id \dMA', r'\\id GEN', text, count=1)).verses:
            plain = b.extract_jesus_ranges(b.strip_inline(' '.join(v.raw)))[0]
            if plain and not re.fullmatch(r'-\d+', plain):
                rows.append(f'{code}.{v.chapter}.{v.verse}\t{plain}')
        size = -(-len(rows) // parts)
        for i in range(parts):
            n += 1
            (D / 'in' / f'm{n:02d}.txt').write_text('\n'.join([about + CANON, ''] + rows[i * size:(i + 1) * size]) + '\n')
        print(code, len(rows), 'verses in', parts, 'packs of', size)
