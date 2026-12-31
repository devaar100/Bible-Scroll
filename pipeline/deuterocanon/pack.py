"""Study packs for Tobit, Judith, Wisdom, Baruch, Greek Esther and Greek Daniel, from the WEB USFM in ../sirach/."""
import pathlib, re, sys, zipfile
D = pathlib.Path(__file__).parent
sys.path.insert(0, str(D.parent.parent / 'tools'))
import build_bible_db as b

PARTS = 12
BOOKS = {
    'TOB': ('41-TOBeng-web.usfm', "Tobit: a story of a devout exile in Nineveh, his son Tobias, Sarah, and the angel Raphael. Probably written about 225-175 BC. A tale with a teaching purpose; don't argue how historical it is."),
    'JDT': ('42-JDTeng-web.usfm', "Judith: a story of a widow who saves her town from the general Holofernes. Probably written around 100 BC; its names and dates don't match known history, so many read it as a story with a lesson."),
    'WIS': ('45-WISeng-web.usfm', "Wisdom of Solomon: written in Greek, probably in Egypt in the first century BC or a little later, speaking in Solomon's voice to Jews living among Greek culture."),
    'BAR': ('47-BAReng-web.usfm', "Baruch: prayers, a poem on wisdom and comfort for Jerusalem, in the name of Jeremiah's scribe, set in the exile; chapter 6 is the Letter of Jeremiah against idols. Probably composed well after the exile."),
    'ESG': ('43-ESGeng-web.usfm', "Esther (Greek): the longer Greek edition of Esther, with added dreams, prayers and royal letters that name God openly. Much of it matches the Hebrew Esther."),
    'DAG': ('66-DAGeng-web.usfm', "Daniel (Greek): the Greek edition of Daniel, which adds the prayer of Azariah and the song of the three young men (in chapter 3), Susanna (chapter 13) and Bel and the Dragon (chapter 14). The rest matches the Hebrew and Aramaic Daniel."),
}
CANON = "Catholic and Orthodox Christians count it as Scripture (for Greek Esther and Daniel, the added parts); Protestants and Jews generally don't."

if __name__ == '__main__':
    rows = []
    for code, (name, about) in BOOKS.items():
        text = zipfile.ZipFile(D.parent / 'sirach' / 'eng-web_usfm.zip').read(name).decode('utf-8-sig')
        found = 0
        for v in b.parse_usfm(re.sub(r'\\id \w{3}', r'\\id GEN', text, count=1)).verses:
            plain = b.extract_jesus_ranges(b.strip_inline(' '.join(v.raw)))[0]
            if plain and not re.fullmatch(r'-\d+', plain):
                rows.append((code, f'{code}.{v.chapter}.{v.verse}\t{plain}'))
                found += 1
        print(code, found)
    size = -(-len(rows) // PARTS)
    for n in range(PARTS):
        lines, last = [], None
        for code, row in rows[n * size:(n + 1) * size]:
            if code != last:
                lines += ['', f'Book: {BOOKS[code][1]} {CANON}', '']
                last = code
            lines.append(row)
        (D / 'in' / f'd{n + 1:02d}.txt').write_text('\n'.join(lines).strip() + '\n')
    print(len(rows), 'verses in', PARTS, 'packs of', size)
