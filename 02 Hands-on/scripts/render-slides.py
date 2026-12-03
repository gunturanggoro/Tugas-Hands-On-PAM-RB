import argparse
import glob
import os
import re
import sys

import pymupdf


def slugify(name):
    name = os.path.splitext(os.path.basename(name))[0]
    name = re.sub(r"[^A-Za-z0-9]+", "_", name).strip("_")
    return name


def main():
    ap = argparse.ArgumentParser(description="Render slide PDFs to PNG pages.")
    ap.add_argument("--src", default=os.path.join("..", "01 Slide"),
                    help="Folder berisi file PDF slide.")
    ap.add_argument("--out", default=r"D:\hasil render",
                    help="Folder tujuan PNG.")
    ap.add_argument("--width", type=int, default=1400,
                    help="Lebar PNG dalam piksel (default 1400).")
    ap.add_argument("--dpi", type=int, default=None,
                    help="Override: pakai DPI bukan lebar.")
    ap.add_argument("--deck", default=None,
                    help="Render satu deck saja, cocokkan awalan nama file (mis. P1).")
    ap.add_argument("--start", type=int, default=1,
                    help="Halaman awal (1-based).")
    ap.add_argument("--end", type=int, default=None,
                    help="Halaman akhir (1-based, inklusif).")
    args = ap.parse_args()

    pdfs = sorted(glob.glob(os.path.join(args.src, "*.pdf")))
    if args.deck:
        key = args.deck.upper()
        pdfs = [p for p in pdfs
                if os.path.basename(p).upper().startswith(key)]
    if not pdfs:
        print("Tidak ada PDF cocok di", args.src, file=sys.stderr)
        return 1

    os.makedirs(args.out, exist_ok=True)
    index_lines = []
    total = 0

    for pdf in pdfs:
        deck = slugify(pdf)
        deck_dir = os.path.join(args.out, deck)
        os.makedirs(deck_dir, exist_ok=True)
        doc = pymupdf.open(pdf)
        n = len(doc)
        first = max(1, args.start)
        last = min(n, args.end) if args.end else n
        rendered = 0
        for i in range(first, last + 1):
            page = doc[i - 1]
            if args.dpi:
                pix = page.get_pixmap(dpi=args.dpi)
            else:
                scale = args.width / page.rect.width
                pix = page.get_pixmap(matrix=pymupdf.Matrix(scale, scale))
            out = os.path.join(deck_dir, f"{deck}_p{i:02d}.png")
            pix.save(out)
            rendered += 1
        doc.close()
        total += rendered
        print(f"{deck}: {rendered} halaman -> {deck_dir}")
        index_lines.append(f"{deck}\t{rendered} hal\t{deck_dir}")

    index_path = os.path.join(args.out, "index.txt")
    with open(index_path, "w", encoding="utf-8") as f:
        f.write("\n".join(index_lines) + "\n")
    print(f"TOTAL: {total} halaman. Index: {index_path}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
