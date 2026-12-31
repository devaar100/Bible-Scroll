"""Translated study books: separate files, only verses whose translation matches the English version."""
import copy
import gzip
import json

from conftest import put
from pipeline import publish as p


def test_translated_books_are_separate_files_with_matching_versions_only(store, written, tmp_path):
    for verse in ("JHN.3.16", "JHN.3.17"):
        put(store, dict(copy.deepcopy(written), id=verse, status="reviewed"))
    texts = {k: f"es {k}" for k in p.PROSE}
    folder = tmp_path / "es" / "studies"
    folder.mkdir(parents=True)
    (folder / "JHN.json").write_text(json.dumps({"lang": "es", "studies": {
        "JHN.3.16": {"sourceVersion": written["contentVersion"], **texts},
        "JHN.3.17": {"sourceVersion": "stale", **texts},
    }}))

    english = p.build_release(store, "https://x.web.app", discover=[])
    release = p.build_release(store, "https://x.web.app", discover=[], translations=tmp_path)

    assert "studyTranslations" not in english.manifest
    assert release.manifest["books"] == english.manifest["books"]  # English files are untouched
    entry = p.translated_books(release.manifest)["es/JHN"]
    assert p._site_path(entry["url"]) == f"studies/es/v{entry['contentVersion']}/JHN.json.gz"
    verses = json.loads(gzip.decompress(release.files[p._site_path(entry["url"])]))["verses"]
    assert [(v["id"], v["meaning"]) for v in verses] == [("JHN.3.16", "es meaning")]
    assert [name for name, _ in p.diff(release, english.manifest).translations_changed] == ["es/JHN"]
