#!/usr/bin/env python3
"""
Append the deuterocanonical books (WEB, from eBible's eng-web edition) to app/src/main/assets/bible.db after
Revelation, so the 66 books keep their ids and feed ordinals. Run after build_bible_db.py (which writes the 66).

    python3 tools/add_deuterocanon.py path/to/eng-web_usfm.zip
"""
import re
import sqlite3
import sys
import zipfile

import build_bible_db as b

# id, code, name, file in the zip. Ids are stored in user data and study files: append only.
BOOKS = [
    (67, "SIR", "Sirach", "46-SIReng-web.usfm"),
    (68, "1MA", "1 Maccabees", "52-1MAeng-web.usfm"),
    (69, "2MA", "2 Maccabees", "53-2MAeng-web.usfm"),
    (70, "TOB", "Tobit", "41-TOBeng-web.usfm"),
    (71, "JDT", "Judith", "42-JDTeng-web.usfm"),
    (72, "WIS", "Wisdom", "45-WISeng-web.usfm"),
    (73, "BAR", "Baruch", "47-BAReng-web.usfm"),
    (74, "ESG", "Esther (Greek)", "43-ESGeng-web.usfm"),
    (75, "DAG", "Daniel (Greek)", "66-DAGeng-web.usfm"),
]
USER_VERSION = 5   # BibleDatabase.VERSION


def read(path, name):
    text = zipfile.ZipFile(path).read(name).decode("utf-8-sig")
    # parse_usfm only accepts the 66 book codes; the code is just a gate here.
    parsed = b.parse_usfm(re.sub(r"\\id \w{3}", r"\\id GEN", text, count=1))
    for v in parsed.verses:
        plain = b.extract_jesus_ranges(b.strip_inline(" ".join(v.raw)))[0]
        # Footnote-only verses have no text; a bridge like "\\v 9-10" (omitted verses) parses as the text "-10".
        if plain and not re.fullmatch(r"-\d+", plain):
            yield v.chapter, v.verse, plain


def main(source, out=b.DEFAULT_OUT):
    db = sqlite3.connect(out)
    with db:
        for table, column in (("books", "id"), ("chapters", "book_id"), ("verses", "book_id")):
            db.execute(f"DELETE FROM {table} WHERE {column} > 66")
        ordinal = db.execute("SELECT MAX(ordinal) FROM verses WHERE translation_id = 'WEB'").fetchone()[0]
        for book_id, code, title, name in BOOKS:
            verses = list(read(source, name))
            chapters = sorted({c for c, _, _ in verses})
            db.execute("INSERT INTO books (id, code, name, testament, chapter_count) VALUES (?, ?, ?, 'DC', ?)",
                       (book_id, code, title, len(chapters)))
            for c in chapters:
                db.execute("INSERT INTO chapters (translation_id, book_id, chapter, verse_count, superscription) VALUES ('WEB', ?, ?, ?, NULL)",
                           (book_id, c, sum(1 for x in verses if x[0] == c)))
            for c, v, text in verses:
                ordinal += 1
                db.execute("INSERT INTO verses (translation_id, book_id, chapter, verse, ordinal, text, jesus_ranges) VALUES ('WEB', ?, ?, ?, ?, ?, NULL)",
                           (book_id, c, v, ordinal, text))
            print(f"{title}: {len(verses)} verses in {len(chapters)} chapters")
        db.execute(f"PRAGMA user_version = {USER_VERSION}")
    db.execute("VACUUM")


if __name__ == "__main__":
    main(sys.argv[1])
