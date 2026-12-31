from pipeline.books import BOOKS, BY_OSIS, BY_STEP, BY_TSK, BY_USFM


def test_66_books_with_unique_codes():
    assert [b.id for b in BOOKS] == list(range(1, 67))
    assert len(BY_STEP) == len(BY_OSIS) == 66
    assert len(BY_USFM) == 75 and [BY_USFM[c].id for c in ("SIR", "1MA", "2MA", "TOB", "JDT", "WIS", "BAR", "ESG", "DAG")] == list(range(67, 76))  # publishing only
    assert len(BY_TSK) == sum(len(b.tsk) for b in BOOKS)
