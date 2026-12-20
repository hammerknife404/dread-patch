"""Dread Patch's pages in Ice and Fire's Bestiary (1.0.36): their drawings and their text. Python 3 with Pillow.

Run from anywhere: python3 tools/sprites/make_bestiary.py. Deterministic, so re-running gives identical files.

Ice and Fire reads a page's text from iceandfire:lang/bestiary/<lang>_0/<name>_<n>.txt (en_us as the fallback) and its
drawings only from iceandfire:textures/gui/bestiary/, a 512x512 sheet cut by <image><file x y u v w h scale>. So both
ship under Ice and Fire's namespace, every file of ours named dreadpatch_*, none of its own replaced or copied.

- The drawings sheet, dreadpatch_drawings.png: the Dread Queen in her regalia and the Dread Fish rendered from our own
  models and textures (tools/models), the rest (a Rimefrost dragon, a dread phantom, a spire, a Dread Gate) drawn here,
  each shrunk to pixel art and outlined in black as Ice and Fire's drawings are.
- The text: tools/bestiary/<name>_<n>.txt (one spread each), written as Ice and Fire's are (its screen draws a file's
  first 20 lines that aren't tags down the left page, the next 20 down the right), plus:
  - '@right' on a line of its own: the left page padded to its 20 lines, the rest on the right;
  - <@drawing x y scale>: a drawing on the sheet at (x, y) in the book's pixels (390x245), made Ice and Fire's <image>;
  - <#item id x y scale> and <#block id x y scale>: a stack at (x, y) in the book's pixels, written at half that over
    its scale, as Ice and Fire draws one at twice its written spot times its scale.
  Each line is checked to fit (MAX_LINE) and each spread's lines its two pages. --preview DIR lays each spread out
  roughly, and shows the sheet.
"""
import math
import pathlib
import random
import re
import sys
import tempfile

from PIL import Image, ImageDraw

REPO = pathlib.Path(__file__).resolve().parents[2]
sys.path.insert(0, str(REPO / "tools/models"))
import make_dread_fish as fish  # noqa: E402
import make_regalia as regalia  # noqa: E402

PAGES = REPO / "tools/bestiary"
OUT_TEXT = REPO / "src/main/resources/assets/iceandfire/lang/bestiary/en_us_0"
OUT_SHEET = REPO / "src/main/resources/assets/iceandfire/textures/gui/bestiary/dreadpatch_drawings.png"
SHEET = "dreadpatch_drawings.png"
SHEET_SIZE = 512
# Ice and Fire's own lines run to 36 at most; its screen draws each at a fixed spot whatever its width.
MAX_LINE = 34
LINES_PER_PAGE = 20

OUTLINE = (0, 0, 0, 255)
SOOT = (0x16, 0x18, 0x20)
SLATE = (0x2E, 0x34, 0x44)
SLATE_LIGHT = (0x4A, 0x55, 0x6C)
BONE = (0xD8, 0xDE, 0xE9)
BONE_DIM = (0x9A, 0xA4, 0xB8)
CYAN = (0x00, 0xCB, 0xFF)
CYAN_LIGHT = (0x8C, 0xEE, 0xFF)
DREADSTONE = (0x5A, 0x62, 0x70)
DREADSTONE_DARK = (0x3A, 0x40, 0x4C)
DREADSTONE_LIGHT = (0x7C, 0x86, 0x96)
ICE = (0xA9, 0xCD, 0xF5)
ICE_DIM = (0x74, 0xA0, 0xDA)
PACKED = (0x8E, 0xB4, 0xE6)
SNOW = (0xF0, 0xF6, 0xFC)
GATE = (0x0A, 0x1C, 0x2E)


# --- Shrinking and outlining ---

def key_out(im, background):
    """The render's flat background made clear, cropped to what's left."""
    im = im.convert("RGBA")
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            if px[x, y][:3] == background[:3]:
                px[x, y] = (0, 0, 0, 0)
    return im.crop(im.getbbox())


def outline(im):
    """A one-pixel black line round everything drawn, as Ice and Fire's drawings have, on a canvas a pixel larger each way."""
    out = Image.new("RGBA", (im.width + 2, im.height + 2), (0, 0, 0, 0))
    out.paste(im, (1, 1))
    src = out.copy().load()
    px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            if src[x, y][3]:
                continue
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                nx, ny = x + dx, y + dy
                if 0 <= nx < out.width and 0 <= ny < out.height and src[nx, ny][3]:
                    px[x, y] = OUTLINE
                    break
    return out


def solid(im):
    """Every pixel fully drawn or clear: no half-clear edges, as pixel art has none."""
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            px[x, y] = (r, g, b, 255) if a >= 128 else (0, 0, 0, 0)
    return im


def shrink(im, height):
    """Down to `height` pixels tall, each pixel the colour most of its block had (a box filter, then made solid)."""
    width = max(1, round(im.width * height / im.height))
    return solid(im.resize((width, height), Image.Resampling.BOX))


# --- Rendered from our models ---

def queen():
    """Her regalia's figure (tools/models/make_regalia.py: the armour, the wings folded, her sword and staff), from the front, a little turned."""
    sword = regalia.shift(regalia.sword_boxes(), -7)
    staff = regalia.shift(regalia.staff_boxes(), -13)
    parts, image = regalia.sheet()
    wing_parts, wing_image, _ = regalia.wing_sheet()
    textures = {"head": image, "chest": image, "legs": image, "feet": image, "wings": wing_image}
    allparts = parts + wing_parts
    mats = regalia.part_matrices(allparts, {**regalia.POSE, **regalia.WING_STATES["idle"]})
    quads = regalia.textured_quads(allparts, mats, textures) + regalia.body_quads(mats)
    right_hand = regalia.apply(mats["right_arm"], (-1, 10, -1))
    left_hand = regalia.apply(mats["left_arm"], (1, 10, -1))
    quads += regalia.weapon_quads(sword, (8, -1.5, 8), right_hand, -0.3)
    quads += regalia.weapon_quads(staff, (8, -5.5, 8), left_hand, 0.25)
    background = (0xFF, 0x00, 0xFF)
    with tempfile.TemporaryDirectory() as tmp:
        path = pathlib.Path(tmp) / "queen.png"
        regalia.render_quads(path, quads, 0.35, -0.08, 9.0, background=background)
        im = key_out(Image.open(path), background)
    return outline(shrink(im, 92))


def dread_fish():
    """A Dread Fish with its lure (tools/models/make_dread_fish.py), side on."""
    fish.pack()  # its boxes' places on its texture, as its own main() sets them
    with tempfile.TemporaryDirectory() as tmp:
        path = pathlib.Path(tmp) / "fish.png"
        fish.render(path, math.radians(250), math.radians(12))
        im = key_out(Image.open(path), (0x1C, 0x24, 0x34))
    return outline(shrink(im, 52))


# --- Drawn here: shapes at four times the size, shrunk (BOX) to pixel art ---

UP = 4


def canvas(w, h):
    im = Image.new("RGBA", (w * UP, h * UP), (0, 0, 0, 0))
    return im, ImageDraw.Draw(im)


def pts(points):
    return [(x * UP, y * UP) for x, y in points]


def finish(im, w, h):
    return outline(solid(im.resize((w, h), Image.Resampling.BOX)))


def spire():
    """A spire of the Dreadlands: dreadstone at its foot, banded with ice, packed ice and snow above, flaring to a summit."""
    w, h = 44, 132
    im, d = canvas(w, h)
    rng = random.Random(7)
    cx = w / 2
    # The tower's half-width at each height: wide at the foot, narrowing, flaring again near the top.
    def half(y):
        t = y / h
        if t < 0.12:
            return 15 - (0.12 - t) * 30  # the summit's flare
        return 6 + (t - 0.12) * 14
    for y in range(h):
        hw = half(y)
        t = y / h
        if t < 0.1:
            colour = SNOW
        elif t < 0.45:
            colour = PACKED if (y // 3) % 4 else ICE
        elif t < 0.75:
            colour = DREADSTONE if (y // 4) % 3 else ICE_DIM
        else:
            colour = DREADSTONE_DARK if (y // 5) % 2 else DREADSTONE
        d.rectangle([((cx - hw) * UP, y * UP), ((cx + hw) * UP, (y + 1) * UP)], fill=colour)
        # Shade the right side, light the left.
        d.rectangle([((cx + hw - 2) * UP, y * UP), ((cx + hw) * UP, (y + 1) * UP)], fill=tuple(int(k * 0.7) for k in colour))
        d.rectangle([((cx - hw) * UP, y * UP), ((cx - hw + 1.2) * UP, (y + 1) * UP)], fill=tuple(min(255, int(k * 1.12)) for k in colour))
    # Brick seams in the dreadstone.
    for y in range(int(h * 0.75), h, 5):
        hw = half(y)
        for x in range(int(cx - hw) + 2, int(cx + hw) - 1, 4):
            off = 2 if (y // 5) % 2 else 0
            d.line(pts([(x + off, y), (x + off, y + 5)]), fill=DREADSTONE_DARK, width=UP // 2)
    # Icicles under the summit's flare, and snow on its rim.
    for i in range(7):
        x = cx - 13 + i * 4.3
        d.polygon(pts([(x - 1, 12), (x + 1, 12), (x, 12 + 3 + rng.random() * 4)]), fill=ICE)
    d.rectangle([((cx - 15) * UP, 0), ((cx + 15) * UP, 2 * UP)], fill=SNOW)
    # Dread torches burning cyan on the dais.
    for x in (cx - 10, cx + 10):
        d.rectangle([((x - 0.5) * UP, -0.0), ((x + 0.5) * UP, 0)], fill=CYAN)
    return finish(im, w, h)


def gate():
    """A Dread Gate: a dreadstone frame round a dark, cold-fire face, snow drifted at its foot."""
    w, h = 50, 66
    im, d = canvas(w, h)
    d.rectangle([(0, 0), (w * UP, (h - 4) * UP)], fill=DREADSTONE)
    # Bricks.
    for y in range(0, h - 4, 4):
        for x in range(0, w, 8):
            off = 4 if (y // 4) % 2 else 0
            d.rectangle(pts([(x + off, y), (x + off + 7.4, y + 3.4)]), fill=DREADSTONE if (x + y) % 3 else DREADSTONE_LIGHT)
            d.line(pts([(x + off, y + 3.6), (x + off + 8, y + 3.6)]), fill=DREADSTONE_DARK, width=UP // 2)
    # The opening: its face, dark with cold fire rising in it.
    face = (8, 8, w - 8, h - 6)
    d.rectangle(pts([face[:2], face[2:]]), fill=GATE)
    rng = random.Random(3)
    for i in range(26):
        x = face[0] + 1 + rng.random() * (face[2] - face[0] - 2)
        y = face[1] + 4 + rng.random() * (face[3] - face[1] - 8)
        l = 3 + rng.random() * 6
        d.line(pts([(x, y), (x + rng.uniform(-1, 1), y - l)]), fill=CYAN if i % 3 else CYAN_LIGHT, width=UP)
    for i in range(10):
        x = face[0] + 2 + rng.random() * (face[2] - face[0] - 4)
        y = face[1] + 2 + rng.random() * (face[3] - face[1] - 4)
        d.rectangle(pts([(x, y), (x + 1, y + 1)]), fill=(0x1E, 0x4E, 0x78))
    # Chiseled skulls at the top corners.
    for x in (1, w - 7):
        d.rectangle(pts([(x, 1), (x + 6, 7)]), fill=DREADSTONE_LIGHT)
        d.rectangle(pts([(x + 1, 3), (x + 2.6, 4.6)]), fill=DREADSTONE_DARK)
        d.rectangle(pts([(x + 3.4, 3), (x + 5, 4.6)]), fill=DREADSTONE_DARK)
    # Snow drifted up round its foot.
    d.polygon(pts([(-1, h), (-1, h - 6), (8, h - 8), (w / 2, h - 7), (w - 8, h - 8), (w + 1, h - 6), (w + 1, h)]), fill=SNOW)
    d.polygon(pts([(8, h - 6), (w / 2, h - 5.5), (w - 8, h - 6), (w - 8, h - 5), (8, h - 5)]), fill=(0xD0, 0xDC, 0xEA))
    return finish(im, w, h)


def dragon():
    """A Rimefrost dragon in flight, side on: soot-black scales, bone showing through, torn wings, cyan eyes."""
    w, h = 150, 90
    im, d = canvas(w, h)
    shoulder, wrist = (70, 40), (84, 8)
    # The far wing, darker, behind: just its upper edge showing.
    d.polygon(pts([(64, 40), (76, 10), (70, 4), (60, 22), (56, 38)]), fill=SLATE)
    # Tail, sweeping back and down, thinning to a bone spade.
    d.polygon(pts([(100, 46), (120, 52), (136, 62), (146, 76), (138, 72), (124, 64), (106, 60), (96, 58)]), fill=SOOT)
    d.polygon(pts([(146, 76), (140, 68), (149, 70), (148, 80)]), fill=BONE)
    # Body: a heavy chest tapering to the hips.
    d.polygon(pts([(40, 46), (52, 34), (76, 32), (100, 40), (106, 50), (98, 60), (74, 64), (52, 62), (42, 56)]), fill=SOOT)
    d.polygon(pts([(50, 56), (74, 60), (96, 56), (98, 60), (74, 64), (52, 62)]), fill=SLATE)  # the belly's shade
    # Legs tucked under, bone claws.
    d.polygon(pts([(54, 58), (64, 58), (62, 70), (56, 76), (52, 74), (56, 68)]), fill=SOOT)
    d.polygon(pts([(86, 58), (96, 56), (96, 70), (90, 78), (86, 76), (90, 68)]), fill=SOOT)
    for x, y in ((53, 75), (87, 77)):
        d.polygon(pts([(x, y), (x - 4, y + 3), (x + 1, y + 1)]), fill=BONE)
    # Neck and head, reaching forward and up.
    d.polygon(pts([(52, 36), (40, 26), (28, 22), (24, 30), (34, 36), (44, 52)]), fill=SOOT)
    d.polygon(pts([(30, 20), (14, 22), (2, 28), (6, 31), (16, 31), (28, 30)]), fill=SOOT)
    d.polygon(pts([(14, 31), (4, 33), (8, 36), (20, 34)]), fill=SLATE)  # the jaw, hanging a little open
    for x in range(5, 17, 3):
        d.polygon(pts([(x, 31), (x + 1, 33), (x + 2, 31)]), fill=BONE)
    d.polygon(pts([(28, 20), (42, 12), (34, 21)]), fill=BONE)  # horns swept back
    d.polygon(pts([(26, 22), (38, 17), (32, 23)]), fill=BONE_DIM)
    d.rectangle(pts([(18, 24), (21, 26)]), fill=CYAN)
    # Bone showing through: ribs on the flank, a ridge of spines.
    for i in range(5):
        x = 62 + i * 7
        d.line(pts([(x, 40), (x - 3, 54)]), fill=BONE_DIM, width=UP)
    for x, y in ((30, 19), (38, 21), (46, 27), (54, 31), (62, 30), (70, 30), (78, 31), (86, 34), (94, 37), (104, 43), (114, 49), (124, 55)):
        d.polygon(pts([(x - 2, y + 2), (x, y - 3), (x + 2, y + 2)]), fill=BONE)
    # The near wing: its arm up to the wrist, fingers fanning back to a scalloped, torn edge.
    tips = [(104, 2), (122, 12), (130, 28), (118, 40)]
    edge = [wrist, tips[0], (106, 16), tips[1], (116, 26), tips[2], (114, 36), tips[3], (100, 40), (92, 44)]
    d.polygon(pts([shoulder] + edge), fill=SLATE_LIGHT)
    for a, b, c in (((110, 10), (116, 18), (108, 18)), ((118, 30), (124, 32), (116, 34)), ((98, 30), (104, 36), (96, 36))):
        d.polygon(pts([a, b, c]), fill=(0, 0, 0, 0))
    d.line(pts([shoulder, wrist]), fill=BONE, width=UP * 2)
    for tip in tips:
        d.line(pts([wrist, tip]), fill=BONE, width=UP + 1)
    d.polygon(pts([(wrist[0] - 1, wrist[1]), (wrist[0] - 6, wrist[1] - 6), (wrist[0] + 1, wrist[1] - 2)]), fill=BONE)  # its hooked claw
    return finish(im, w, h)


def phantom():
    """A dread phantom, wings spread, from above and a little ahead: soot and slate, pale bones, torn wings, cyan eyes."""
    w, h = 84, 40
    im, d = canvas(w, h)
    cx = w / 2
    # Wings: torn through to the finger bones.
    for side in (-1, 1):
        wing = [(cx + side * 6, 14), (cx + side * 22, 6), (cx + side * 40, 10), (cx + side * 36, 16),
                (cx + side * 30, 14), (cx + side * 28, 20), (cx + side * 20, 18), (cx + side * 16, 24), (cx + side * 6, 24)]
        d.polygon(pts(wing), fill=SLATE)
        for tip in ((cx + side * 22, 6), (cx + side * 40, 10), (cx + side * 30, 14)):
            d.line(pts([(cx + side * 6, 15), tip]), fill=BONE_DIM, width=UP)
    # Body and tail.
    d.polygon(pts([(cx - 6, 8), (cx + 6, 8), (cx + 5, 28), (cx + 2, 38), (cx - 2, 38), (cx - 5, 28)]), fill=SOOT)
    d.polygon(pts([(cx - 4, 30), (cx + 4, 30), (cx, 40)]), fill=SLATE)
    # Its head and spine, bone.
    d.rectangle(pts([(cx - 5, 2), (cx + 5, 10)]), fill=SLATE)
    for y in range(12, 30, 3):
        d.rectangle(pts([(cx - 1, y), (cx + 1, y + 1.4)]), fill=BONE)
    d.rectangle(pts([(cx - 4, 5), (cx - 1.4, 7)]), fill=CYAN)
    d.rectangle(pts([(cx + 1.4, 5), (cx + 4, 7)]), fill=CYAN)
    return finish(im, w, h)


DRAWINGS = (("queen", queen), ("dread_fish", dread_fish), ("spire", spire), ("gate", gate), ("dragon", dragon),
            ("phantom", phantom))


def pack(drawings):
    """Shelf-packed onto the sheet, two pixels apart: name -> (u, v, w, h)."""
    sheet = Image.new("RGBA", (SHEET_SIZE, SHEET_SIZE), (0, 0, 0, 0))
    where = {}
    x = y = shelf = 0
    for name, im in sorted(drawings.items(), key=lambda kv: -kv[1].height):
        if x + im.width > SHEET_SIZE:
            x, y, shelf = 0, y + shelf + 2, 0
        if y + im.height > SHEET_SIZE:
            raise SystemExit(f"the drawings don't fit the sheet at {name}")
        sheet.paste(im, (x, y))
        where[name] = (x, y, im.width, im.height)
        x += im.width + 2
        shelf = max(shelf, im.height)
    return sheet, where


# --- The text ---

DRAWING_TAG = re.compile(r"<@(\w+) (-?\d+) (-?\d+) ([\d.]+)>")
# An item or block at a spot on the page (x, y in the book's pixels). Ice and Fire draws one at twice its written spot
# times its scale (its forge's layers and its dread page's items sit there), so it's written at half that.
STACK_TAG = re.compile(r"<#(item|block) ([\w:]+) (-?\d+) (-?\d+) ([\d.]+)>")
RECIPE_TAG = re.compile(r"<recipe><([^>]*)>")


def expand(line, where):
    def drawing(m):
        name, x, y, scale = m.groups()
        if name not in where:
            raise SystemExit(f"no drawing named {name}")
        u, v, w, h = where[name]
        return f"<image><{SHEET} {x} {y} {u} {v} {w} {h} {scale}>"

    def stack(m):
        kind, item, x, y, scale = m.groups()
        s = float(scale)
        return f"<{kind}><{item} 0 {round(int(x) / (2 * s))} {round(int(y) / (2 * s))} {scale}>"
    return STACK_TAG.sub(stack, DRAWING_TAG.sub(drawing, line))


def is_tag(line):
    return "<" in line or ">" in line


def lay_out(path, lines):
    """The template's lines as Ice and Fire's file: '@right' moves on to the right page, the left padded to its 20
    lines; each text line checked to fit, and the two pages' lines counted."""
    out, text = [], 0
    for line in lines:
        if line.strip() == "@right":
            if text > LINES_PER_PAGE:
                raise SystemExit(f"{path.name}: the left page has {text} lines, more than {LINES_PER_PAGE}")
            out += [""] * (LINES_PER_PAGE - text)
            text = LINES_PER_PAGE
            continue
        if not is_tag(line):
            if len(line) > MAX_LINE:
                raise SystemExit(f"{path.name}: {len(line)} long (at most {MAX_LINE}): {line!r}")
            text += 1
        out.append(line)
    if text > 2 * LINES_PER_PAGE:
        raise SystemExit(f"{path.name}: {text} lines, more than its two pages' {2 * LINES_PER_PAGE}")
    while out and out[-1] == "":
        out.pop()
    return out


def preview_page(lines, sheet, where):
    """A rough picture of a spread as Ice and Fire's screen lays it out (book 390x245): its text where the screen
    writes it, its drawings, and a box where each item, block or recipe goes. To check the layout; the game draws it."""
    book = Image.new("RGBA", (390, 245), (0xE8, 0xD9, 0xB5, 255))
    d = ImageDraw.Draw(book)
    d.line([(195, 0), (195, 245)], fill=(0xB0, 0xA0, 0x80))
    i = 0
    for line in lines:
        m = DRAWING_TAG.search(line)
        if m:
            name, x, y, scale = m.groups()
            u, v, w, h = where[name]
            book.alpha_composite(sheet.crop((u, v, u + w, v + h)), (int(x), int(y)))
            continue
        m = STACK_TAG.search(line)
        if m:
            _, item, x, y, scale = m.groups()
            size = round(32 * float(scale))
            d.rectangle([(int(x), int(y)), (int(x) + size, int(y) + size)], outline=(0x30, 0x60, 0xA0))
            continue
        m = RECIPE_TAG.search(line)
        if m:
            parts = m.group(1).split()
            x, y, s = int(parts[-3]), int(parts[-2]), float(parts[-1])
            d.rectangle([(x, y), (x + round(170 * s), y + round(86 * s))], outline=(0xA0, 0x40, 0x40))
            continue
        if is_tag(line):
            continue
        pos = (15, 20 + i * 10) if i <= 19 else (220, (i - 19) * 10)
        d.text(pos, line, fill=(0x30, 0x30, 0x30))
        i += 1
    return book.resize((780, 490), Image.Resampling.NEAREST)


def main():
    drawings = {name: make() for name, make in DRAWINGS}
    sheet, where = pack(drawings)
    OUT_SHEET.parent.mkdir(parents=True, exist_ok=True)
    sheet.save(OUT_SHEET)
    for name, (u, v, w, h) in where.items():
        print(f"{name}: {u} {v} {w} {h}")
    OUT_TEXT.mkdir(parents=True, exist_ok=True)
    for old in OUT_TEXT.glob("dreadpatch_*.txt"):
        old.unlink()
    pages = sorted(PAGES.glob("*.txt"))
    laid = {}
    for page in pages:
        laid[page.stem] = lay_out(page, page.read_text().splitlines())
        (OUT_TEXT / ("dreadpatch_" + page.name)).write_text("\n".join(expand(l, where) for l in laid[page.stem]) + "\n")
    print(f"wrote {OUT_SHEET.relative_to(REPO)} and {len(pages)} pages")
    if "--preview" in sys.argv:
        out = pathlib.Path(sys.argv[sys.argv.index("--preview") + 1])
        out.mkdir(parents=True, exist_ok=True)
        big = Image.new("RGBA", sheet.size, (0xE8, 0xD9, 0xB5, 255))
        big.alpha_composite(sheet)
        big.resize((SHEET_SIZE * 2, SHEET_SIZE * 2), Image.Resampling.NEAREST).save(out / "sheet.png")
        for name, lines in laid.items():
            preview_page(lines, sheet, where).save(out / f"{name}.png")
        print("previews in", out)


if __name__ == "__main__":
    main()
