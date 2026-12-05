#!/usr/bin/env python3
"""Generates the hat models (hats.json), the texture atlas and the mod icon.
Hat space: units = skin pixels, origin = top of the head, +y up, +z = front of face,
+x = the wearer's left (the viewer's right when looking at the face)."""
import json, math, random, os
from PIL import Image, ImageDraw

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
ASSETS = os.path.join(ROOT, "src/main/resources/assets/witchhats")
T, COLS = 32, 8
atlas = Image.new("RGBA", (T * COLS, T * COLS), (0, 0, 0, 0))
mats = {}

def rgb(h, a=255):
    return (int(h[1:3], 16), int(h[3:5], 16), int(h[5:7], 16), a)

def mat(name, fn):
    i = len(mats)
    ox, oy = (i % COLS) * T, (i // COLS) * T
    r = random.Random(name)
    for y in range(T):
        for x in range(T):
            atlas.putpixel((ox + x, oy + y), fn(x, y, r))
    mats[name] = (ox, oy)

def pixmat(name, rows, pal):
    """pixel art that is stretched over a whole face"""
    i = len(mats)
    ox, oy = (i % COLS) * T, (i // COLS) * T
    assert len(set(map(len, rows))) == 1, name
    for y, row in enumerate(rows):
        for x, c in enumerate(row):
            if c != ".":
                atlas.putpixel((ox + x, oy + y), rgb(pal[c]))
    mats[name] = (ox, oy, len(row), len(rows))

def gray(v):
    v = max(0, min(255, int(v)))
    return (v, v, v, 255)

def solid(name, colors):
    mat(name, lambda x, y, r: rgb(r.choice(colors)))

# tintable materials (grey, multiplied by the chosen colour in game)
mat("felt", lambda x, y, r: gray((236 if (x // 1 + y) % 2 == 0 else 204) + r.randint(-12, 14) - (14 if (x // 4 + y // 4) % 3 == 0 else 0)))
mat("band", lambda x, y, r: gray(225 + r.randint(-18, 18) - (45 if y % 4 == 3 else 0)))

# plaid taken from the skin's skirt colours
def plaid(x, y, r):
    base = "#470000"
    if y % 4 in (2, 3): base = "#120000"
    if x % 6 in (0,): base = "#870000" if y % 4 not in (2, 3) else "#470000"
    if x % 6 == 3 and y % 4 in (0, 1): base = "#6d0505"
    return rgb(base)
mat("plaid", plaid)
mat("lace", lambda x, y, r: rgb(("#faf3e4" if (x + y) % 2 == 0 else "#4a4539") if y % 3 != 2 else "#f7e8c9"))

solid("gold", ["#e8b72e", "#d9a21f", "#f7d65a"])
solid("silver", ["#b9c2cc", "#d8dfe6", "#8e98a5"])
solid("iron", ["#3c4254", "#4a5166", "#30354a"])
solid("leather", ["#5a2f1a", "#4c2715", "#66371f"])
solid("paper", ["#f2ecd0", "#e6dfbd", "#faf5dd"])
solid("wax", ["#f1dfc0", "#e8d2ae", "#f8ead0"])
solid("waxdrip", ["#d9b48e", "#c99f7a"])
solid("wick", ["#2a1a10"])
solid("orange", ["#d9720f", "#c8630a", "#e5831a"])
solid("stem", ["#5a3a14", "#6b481b"])
solid("leaf", ["#4c9427", "#3d7d1f", "#5eab31"])
solid("darkleaf", ["#1f3a1a", "#2a4a22", "#173014"])
solid("pink", ["#e6b4ea", "#d69add", "#f3d0f5"])
solid("rose", ["#8f0309", "#7d0206", "#ad1218"])
solid("rosedark", ["#4d0003", "#600407"])
solid("ruby", ["#c0121c", "#e0303a", "#8f0710"])
solid("glass", ["#9fd8c0", "#86c4ac"])
solid("cork", ["#9a7248", "#85603b"])
solid("bone", ["#e4e2da", "#d2cfc4", "#efede6"])
solid("shroom", ["#b3201c", "#9c1815"])
solid("white", ["#f4f1ea"])
solid("black", ["#141118", "#1a161f"])

PUMP = {"o": "#d9720f", "d": "#a84f08", "y": "#ffd34a", "w": "#fff3a8", "l": "#ee8a1c"}
pixmat("pumpface", ["odlooldo", "oyloolyo", "yyyooyyy", "odlooldo", "odlyyldo", "ywyooywy", "oyywwyyo", "odloyldo"], PUMP)
pixmat("pumpside", ["odlooldo"] * 8, PUMP)
LAN = {"i": "#3c4254", "o": "#d96f1c", "y": "#ffc94a", "w": "#fff7b0", "r": "#8a3a14"}
pixmat("lantern", ["iiiiii", "irooor", "ioyyoi", "ioywyi", "ioywyi", "ioyyoi", "irooor", "iiiiii"], LAN)
SOUL = {"i": "#3c4254", "o": "#1d8fa6", "y": "#4fd9e6", "w": "#d6ffff", "r": "#145a70"}
pixmat("soul", ["iiiiii", "irooor", "ioyyoi", "ioywyi", "ioywyi", "ioyyoi", "irooor", "iiiiii"], SOUL)
FL = {"r": "#d9560d", "o": "#ff9418", "y": "#ffd23c", "w": "#fff6c4"}
pixmat("flame", ["..r.", "..r.", ".or.", ".oo.", "oyyo", "oywo", "oywo", ".ww."], FL)
pixmat("skull", ["bbbbbb", "bbbbbb", "bkkbkk", "bkkbkk", "bbbkbb", ".bkbk."], {"b": "#e4e2da", "k": "#1d1a22"})
pixmat("feather", [
    ".......k", "......kk", ".....kpk", "....kpsk", "...kppsk", "...kpsk.", "..kppskk", "..kpskpk",
    ".kppspk.", ".kpsppk.", "kk.sppk.", "kppskk..", ".kpsk...", "..ks....", "..s.....", ".s......"],
    {"k": "#15121f", "p": "#2c2545", "s": "#6a6288"})
pixmat("ribbontail", ["rrrr", "rddr", "rddr", "rrrr", "rddr", "rddr", "rrrr", "r..r"], {"r": "#720000", "d": "#470000"})
pixmat("moon", ["..gggg..", ".ggg....", "ggg.....", "gg......", "gg......", "ggg....g", ".gggggg.", "..gggg.."], {"g": "#f2c94c"})

pixmat("silvermoon", ["..gggg..", ".ggg....", "ggg.....", "gg......", "gg......", "ggg....g", ".gggggg.", "..gggg.."], {"g": "#dfe5ec"})

class Hat:
    def __init__(s, hid, name, felt, band, band_mat):
        s.d = dict(id=hid, name=name, felt=felt, band=band, bandMaterial=band_mat, bones=[], cubes=[], decorations=[])
        s.bone("root", None, (0, 0, 0))
    def bone(s, name, parent, pivot, rot=(0, 0, 0), sway=0.0, phase=0.0, flicker=0.0):
        s.d["bones"].append(dict(name=name, parent=parent, pivot=[round(v, 3) for v in pivot], rot=list(rot), sway=sway, phase=phase, flicker=flicker))
        return name
    def deco(s, key, label):
        s.d["decorations"].append(dict(id=key, label=label))
    def cube(s, c, size, m, bone="root", group="", role="", glow=False, faces=None, only=None):
        """c = centre, size = (w,h,d); faces overrides materials per face name"""
        lo = [c[i] - size[i] / 2 for i in range(3)]
        hi = [c[i] + size[i] / 2 for i in range(3)]
        w, h, d = size
        dims = dict(north=(w, h), south=(w, h), east=(d, h), west=(d, h), up=(w, d), down=(w, d))
        uv = {}
        r = random.Random(f"{c}{size}")
        for f, (a, b) in dims.items():
            if only and f not in only: continue
            mm = (faces or {}).get(f, m)
            t = mats[mm]
            if len(t) == 4:
                ox, oy, pw, ph = t
                uv[f] = [ox, oy, ox + pw, oy + ph]
            else:
                ox, oy = t
                dens = 1.0 if mm in ("felt",) else 2.0
                tw, th = min(T, max(1, a * dens)), min(T, max(1, b * dens))
                u = r.randint(0, int(T - tw)); v = r.randint(0, int(T - th))
                uv[f] = [ox + u, oy + v, round(ox + u + tw, 2), round(oy + v + th, 2)]
        s.d["cubes"].append(dict(bone=bone, group=group, role=role, glow=glow,
                                 lo=[round(v, 3) for v in lo], hi=[round(v, 3) for v in hi], uv=uv))

def rmat(b):
    def ax(i, a):
        a = math.radians(a); c, sn = math.cos(a), math.sin(a)
        m = [[1.0 * (p == q) for q in range(3)] for p in range(3)]
        j, k = ((1, 2), (2, 0), (0, 1))[i]
        m[j][j] = m[k][k] = c; m[j][k] = -sn; m[k][j] = sn
        return m
    r = b["rot"]
    return mul(mul(ax(2, r[2]), ax(1, r[1])), ax(0, r[0]))

def mul(a, b):
    return [[sum(a[i][k] * b[k][j] for k in range(3)) for j in range(3)] for i in range(3)]

def hanger(h, name, y, sway, phase):
    """a bone at the hat tip whose rest rotation cancels the cone's bend, so it hangs straight down"""
    bones = {b["name"]: b for b in h.d["bones"]}
    chain, n = [], "s5"
    while n: chain.append(bones[n]); n = bones[n]["parent"]
    m = [[1.0 * (p == q) for q in range(3)] for p in range(3)]
    for b in reversed(chain): m = mul(m, rmat(b))
    t = [list(x) for x in zip(*m)]
    ry = math.asin(max(-1, min(1, -t[2][0])))
    rx = math.atan2(t[2][1], t[2][2]); rz = math.atan2(t[1][0], t[0][0])
    rot = [round(math.degrees(v), 3) for v in (rx, ry, rz)]
    return h.bone(name, "s5", (0, y, 0), rot, sway=sway, phase=phase)

def base(h, bandm="band"):
    f = dict(role="felt")
    # wide, softly ragged brim made of 1px strips
    R = 11.0
    r = random.Random(h.d["id"] + "brim")
    for i in range(-11, 11):
        z = i + 0.5
        hw = math.sqrt(max(0, R * R - z * z)) * 1.04
        hw = min(10.5, max(3.5, round(hw * 2) / 2 + r.choice([-.5, 0, 0, 0])))
        droop = -0.25 if abs(z) > 7.5 else 0
        h.cube((0, -1.0 + droop + (i % 2) * 0.004, z), (hw * 2, 0.6, 1.0), "felt", **f)
    # crown, lower tier encloses the head's hat layer
    h.cube((0, 0.35, 0), (10.4, 2.1, 10.4), "felt", **f)
    h.cube((0, 2.35, 0), (9.2, 1.9, 9.2), bandm, role="band")
    h.cube((0, 3.9, 0), (8.6, 1.2, 8.6), "felt", **f)
    # bent, tapering cone
    segs = [("s1", 4.3, 7.0, 2.8, (-7, 0, 2), .5), ("s2", 6.9, 5.4, 2.7, (-13, 0, -3), 1.0),
            ("s3", 9.4, 3.9, 2.6, (-20, 0, -11), 1.7), ("s4", 11.7, 2.6, 2.4, (-30, 0, -24), 2.6),
            ("s5", 13.8, 1.5, 2.1, (-34, 0, -30), 3.5)]
    parent = "root"
    for k, (n, y, w, ht, rot, sway) in enumerate(segs):
        h.bone(n, parent, (0, y, 0), rot, sway=sway * .55, phase=k * .6)
        h.cube((0, y + ht / 2 - .25, 0), (w, ht + .3, w), "felt", bone=n, **f)
        parent = n
    return (0, 15.7, 0)

def buckle(h, z, m="gold", group="", w=4.2, ht=3.6, y=2.4):
    h.cube((0, y + ht / 2 - .4, z), (w, .8, .7), m, group=group)
    h.cube((0, y - ht / 2 + .4, z), (w, .8, .7), m, group=group)
    for sx in (-1, 1):
        h.cube((sx * (w / 2 - .4), y, z), (.8, ht - 1.5, .68), m, group=group)

def pumpkin(h, x, z, s, yaw):
    n = h.bone(f"pk{x}", "root", (x, -.7, z), (0, yaw, 0))
    y = -.7 + s * .45
    h.cube((x, y, z), (s, s * .9, s), "orange", bone=n, group="pumpkins", glow=False, faces=dict(north="pumpside", east="pumpside", west="pumpside", south="pumpside"), only=["north", "east", "west", "up", "down"])
    h.cube((x, y, z), (s, s * .9, s), "pumpface", bone=n, group="pumpkins", glow=True, only=["south"])
    h.cube((x, -.7 + s * .9 + .4, z), (.6, .9, .6), "stem", bone=n, group="pumpkins")

def lantern(h, x, z, group, m="lantern", y=-.7, yaw=0):
    n = h.bone(f"ln{group}", "root", (x, y, z), (0, yaw, 0))
    h.cube((x, y + .3, z), (3.6, .6, 3.6), "iron", bone=n, group=group)
    h.cube((x, y + 2.4, z), (3.2, 3.8, 3.2), m, bone=n, group=group, glow=True, only=["north", "south", "east", "west"])
    h.cube((x, y + 4.6, z), (3.6, .7, 3.6), "iron", bone=n, group=group)
    h.cube((x, y + 5.3, z), (2.2, .8, 2.2), "iron", bone=n, group=group)
    for sx in (-.65, .65): h.cube((x + sx, y + 6.1, z), (.35, .9, .35), "iron", bone=n, group=group)
    h.cube((x, y + 6.5, z), (1.65, .35, .35), "iron", bone=n, group=group)

def candle(h, x, z, ht, idx, group="candles"):
    h.cube((x, -.45, z), (2.6, .5, 2.6), "waxdrip", group=group)
    h.cube((x, -.2 + ht / 2, z), (1.8, ht, 1.8), "wax", group=group)
    h.cube((x + .75, ht - 1.2, z + .75), (.55, 1.7, .55), "waxdrip", group=group)
    top = -.2 + ht
    h.cube((x, top + .3, z), (.3, .6, .3), "wick", group=group)
    n = h.bone(f"fl{idx}", "root", (x, top + .4, z), (0, 30, 0), flicker=1.0, phase=idx * 2.1)
    for a, b, o in ((1.4, 0, ["north", "south"]), (0, 1.4, ["east", "west"])):
        h.cube((x, top + 1.8, z), (a, 2.8, b), "flame", bone=n, group=group, glow=True, only=o)

def rose(h, x, y, z, s, key):
    n = h.bone(f"rs{key}", "root", (x, y, z), (-18, 20 if x > 0 else -20, 0))
    g = "roses"
    h.cube((x, y, z), (s, s, s * .55), "rosedark", bone=n, group=g)
    for dx, dy, w, ht in ((0, .55, .75, .3), (0, -.55, .75, .3), (-.55, 0, .3, .75), (.55, 0, .3, .75)):
        h.cube((x + dx * s, y + dy * s, z + .12), (w * s, ht * s, s * .55), "rose", bone=n, group=g)
    h.cube((x + .05 * s, y, z + s * .32), (s * .55, s * .2, s * .2), "rose", bone=n, group=g)
    h.cube((x - .12 * s, y + .12 * s, z + s * .36), (s * .2, s * .42, s * .2), "ruby", bone=n, group=g)
    for dx, dy in ((-.85, -.5), (.85, -.45)):
        h.cube((x + dx * s, y + dy * s, z - .25), (s * .75, s * .38, .35), "darkleaf", bone=n, group=g)

hats = []
# 1 ---- Midnight Hollow: navy felt, violet band, gold buckle, jack-o'-lanterns
h = Hat("midnight", "Midnight Hollow", "#2f264f", "#7434ad", "band"); tip = base(h)
h.deco("buckle", "Gold buckle"); h.deco("pumpkins", "Jack-o'-lanterns"); h.deco("scroll", "Spell scroll"); h.deco("charm", "Star charm")
buckle(h, 4.95, group="buckle", ht=4.2, y=2.5)
h.cube((0, 5.1, 4.7), (4.6, 1.1, 1.1), "paper", group="scroll")
for sx in (-2.55, 2.55): h.cube((sx, 5.1, 4.7), (.5, 1.4, 1.4), "leather", group="scroll")
pumpkin(h, 6.4, 5.4, 4.0, 14); pumpkin(h, 8.4, 1.6, 2.8, 48)
c = hanger(h, "charm", 15.5, 4, 1.4)
h.cube((0, 14.2, 0), (.2, 2.6, .2), "gold", bone=c, group="charm")
h.cube((0, 12.0, 0), (.7, 2.2, .6), "gold", bone=c, group="charm", glow=True); h.cube((0, 12.0, 0), (2.2, .7, .55), "gold", bone=c, group="charm", glow=True)
h.cube((0, 12.0, 0), (1.3, 1.3, .65), "gold", bone=c, group="charm", glow=True)
hats.append(h)
# 2 ---- Mosswood: olive green, leather band, lantern, tulip, potion, toadstool
h = Hat("mosswood", "Mosswood", "#42611c", "#5c2e18", "band"); tip = base(h)
h.deco("lantern", "Lantern"); h.deco("flower", "Tulip and leaves"); h.deco("potion", "Potion bottle"); h.deco("mushroom", "Toadstools")
lantern(h, 4.8, 7.0, "lantern", yaw=8)
n = h.bone("tulip", "root", (-6.6, -.7, 2.5), (0, -20, 8), sway=1.2, phase=2)
h.cube((-6.6, 2.4, 2.5), (.5, 6.2, .5), "leaf", bone=n, group="flower")
for dx, ht in ((-.8, 2.2), (0, 1.6), (.8, 2.2)):
    h.cube((-6.6 + dx, 5.5 + ht / 2, 2.5), (.85, ht, 1.5), "pink", bone=n, group="flower")
h.cube((-6.6, 5.7, 2.5), (2.3, 1.0, 1.7), "pink", bone=n, group="flower")
for dx, y, ht, rz in ((-1.4, 1.4, 3.8, 24), (1.2, 1.0, 3.0, -28)):
    ln = h.bone(f"lf{dx}", "root", (-6.6, -.7, 2.5), (0, -15, rz))
    h.cube((-6.6, y, 2.6), (1.2, ht, .4), "leaf", bone=ln, group="flower")
h.cube((-7.6, .65, 5.0), (2.0, 2.6, 2.0), "glass", group="potion"); h.cube((-7.6, 2.4, 5.0), (1.0, 1.0, 1.0), "glass", group="potion"); h.cube((-7.6, 3.25, 5.0), (1.2, .7, 1.2), "cork", group="potion")
for x, z, s in ((7.8, -2.5, 1.0), (6.6, -5.0, .7)):
    h.cube((x, -.7 + 1.1 * s, z), (1.0 * s, 2.2 * s, 1.0 * s), "bone", group="mushroom")
    h.cube((x, -.7 + 2.7 * s, z), (3.4 * s, 1.2 * s, 3.4 * s), "shroom", group="mushroom")
    h.cube((x, -.7 + 3.6 * s, z), (2.0 * s, .7 * s, 2.0 * s), "shroom", group="mushroom")
    for dx, dz in ((-.9, .6), (.7, -.5)):
        h.cube((x + dx * s, -.7 + 3.35 * s, z + dz * s), (.55 * s, .2, .55 * s), "white", group="mushroom")
    h.cube((x, -.7 + 2.7 * s, z + 1.72 * s), (.6 * s, .6 * s, .08), "white", group="mushroom")
hats.append(h)
# 3 ---- Ravenwick: black, candles, raven feather, skull, soul lantern
h = Hat("ravenwick", "Ravenwick", "#17141f", "#17141f", "band"); tip = base(h)
h.deco("candles", "Candles"); h.deco("feather", "Raven feather"); h.deco("skull", "Little skull"); h.deco("soul", "Soul lantern")
candle(h, 6.6, 5.4, 5.6, 0); candle(h, 8.4, 3.4, 4.0, 1); candle(h, 4.8, 7.6, 2.8, 2)
n = h.bone("feather", "root", (-4.8, 2.5, 1.0), (-14, 24, 16), sway=1.6, phase=.8)
h.cube((-5.4, 8.0, 1.0), (5.5, 11.5, 0), "feather", bone=n, group="feather", only=["north", "south"])
n = h.bone("skull", "root", (-6.4, -.7, 5.4), (0, -24, 0))
h.cube((-6.4, 1.1, 5.4), (3.0, 2.8, 2.8), "bone", bone=n, group="skull", faces=dict(south="skull"))
h.cube((-6.4, -.5, 5.7), (2.0, .6, 1.9), "bone", bone=n, group="skull")
lantern(h, 5.8, -6.4, "soul", "soul", yaw=-35)
hats.append(h)
# 4 ---- Vampire Luna: matched to the skin (black, crimson plaid, cream checker lace, silver chain)
h = Hat("crimson", "Vampire Luna", "#1b1519", "#ffffff", "plaid"); tip = base(h, "plaid")
h.deco("lace", "Checker lace"); h.deco("roses", "Crimson roses"); h.deco("chain", "Silver chain"); h.deco("moon", "Crescent moon"); h.deco("ribbon", "Ribbon bow"); h.deco("gem", "Ruby brooch")
# crimson trim ring around the brim edge and under-crown stripe
h.cube((0, 3.45, 0), (9.45, .35, 9.45), "rose")
h.cube((0, 1.15, 0), (10.65, .7, 10.65), "lace", group="lace")
for i in range(-4, 5, 2):
    h.cube((i, .62, 5.32), (.9, .4, .12), "white", group="lace")
    for sx in (-5.32, 5.32): h.cube((sx, .62, i), (.12, .4, .9), "white", group="lace")
buckle(h, 4.95, "silver", "gem", w=3.4, ht=3.2, y=2.45)
h.cube((0, 2.45, 5.1), (1.5, 1.7, .7), "ruby", group="gem", glow=True)
rose(h, 4.8, 1.9, 6.0, 2.8, "a"); rose(h, 7.7, .7, 2.6, 2.1, "b"); rose(h, 2.0, .35, 8.2, 1.6, "c")
# crimson stitching round the brim and a crimson tip
strips = sorted([c for c in h.d["cubes"] if c["bone"] == "root" and c["role"] == "felt" and c["hi"][2] - c["lo"][2] < 1.01], key=lambda c: c["lo"][2])
for i, c in enumerate(strips):
    half = c["hi"][0]
    near = [strips[j]["hi"][0] if 0 <= j < len(strips) else 0 for j in (i - 1, i + 1)]
    w = min(half, max(.8, half - min(near) + .4))
    y, z = (c["lo"][1] + c["hi"][1]) / 2, (c["lo"][2] + c["hi"][2]) / 2
    for sx in (-1, 1):
        h.cube((sx * (half - w / 2 + .01), y, z), (w, .64, 1.01), "rose")
for c in h.d["cubes"]:
    if c["bone"] == "s5" and c["role"] == "felt":
        c["role"] = ""; ox, oy = mats["rose"]
        c["uv"] = {f: [ox, oy, ox + 4, oy + 4] for f in c["uv"]}
h.cube((0, 9.6, 0), (4.25, .7, 4.25), "rose", bone="s2")
# draped chain across the front-left with ruby and lace charms
pts = [(-4.9, 2.2), (-4.0, 1.55), (-3.0, 1.1), (-2.0, 1.15), (-1.2, 1.7)]
for i, (x, y) in enumerate(pts):
    h.cube((x, y, 5.65), (.75, .45, .45), "silver", group="chain")
for k, (x, y, m) in enumerate(((-4.0, 1.55, "ruby"), (-2.8, 1.1, "lace"), (-1.7, 1.25, "silver"))):
    n = h.bone(f"ch{k}", "root", (x, y, 5.85), sway=7, phase=k * 1.9)
    h.cube((x, y - .55, 5.85), (.15, .8, .15), "silver", bone=n, group="chain")
    h.cube((x, y - 1.25, 5.85), (.75, .75, .5), m, bone=n, group="chain", glow=(m == "ruby"))
n = hanger(h, "moon", 15.5, 4, .4)
h.cube((0, 14.3, 0), (.2, 2.4, .2), "silver", bone=n, group="moon")
for dz in (-.2, 0, .2): h.cube((0, 11.6, dz), (3.4, 3.4, 0), "silvermoon", bone=n, group="moon", glow=True, only=["north", "south"])
h.cube((0, 2.4, -5.0), (2.0, 1.8, 1.0), "rose", group="ribbon")
for sx in (-1, 1):
    h.cube((sx * 2.3, 2.7, -4.95), (2.8, 2.4, .7), "rose", group="ribbon"); h.cube((sx * 2.3, 2.7, -5.35), (1.4, 1.0, .15), "rosedark", group="ribbon")
    n = h.bone(f"tail{sx}", "root", (sx * .8, 1.8, -5.5), (22, 0, sx * 14), sway=3.5, phase=sx + 1)
    h.cube((sx * .8, -1.7, -5.5 - (sx + 1) * .03), (1.8, 7.0, 0), "ribbontail", bone=n, group="ribbon", only=["north", "south"])
# the brim pushes the ribbon tails out behind it
for b in h.d["bones"]:
    if b["name"].startswith("tail"):
        b["pivot"][2] = -11.0; b["pivot"][1] = -.9
for c in h.d["cubes"]:
    if c["bone"].startswith("tail"):
        dz = -5.6; c["lo"][2] += dz; c["hi"][2] += dz; c["lo"][1] -= 2.7; c["hi"][1] -= 2.7
hats.append(h)

# 5 ---- Nightcat: an original cat hat in the skin's black, crimson, cream and silver
solid("smoke", ["#3c3a3a", "#353333", "#454242"])
solid("cream", ["#faf3e4", "#f7e8c9"])
GH = {"r": "#470000", "o": "#870000", "y": "#b5141b", "w": "#faf3e4"}
pixmat("ghost", ["...r..", "...r..", "..or..", ".ooo..", ".oyyo.", "oywyo.", "oywwyo", ".oyyo."], GH)
pixmat("catface", ["ssssss", "ssssss", "skssks", "skssks", "cccccc", "ccppcc"], {"s": "#3c3a3a", "k": "#d0151d", "c": "#faf3e4", "p": "#720000"})
pixmat("talisman", ["pppp", "prrp", "pprp", "pprp", "pprp", "pprp", "pprp", "pppp"], {"p": "#faf3e4", "r": "#870000"})
h = Hat("twintail", "Nightcat", "#1b191c", "#ffffff", "plaid"); tip = base(h, "plaid")
h.deco("cat", "Dozing cat"); h.deco("fire", "Ghost fire"); h.deco("bell", "Silver bell"); h.deco("talisman", "Paper charm")
n = h.bone("cat", "root", (5.8, -.7, 5.6), (0, 22, 0))
h.cube((5.8, .55, 5.0), (4.6, 2.5, 3.4), "smoke", bone=n, group="cat")
h.cube((6.8, 1.15, 6.8), (3.0, 2.7, 2.6), "smoke", bone=n, group="cat", faces=dict(south="catface"))
for dx in (-1.0, 1.0):
    h.cube((6.8 + dx, 2.85, 6.8), (.9, .8, .8), "smoke", bone=n, group="cat")
    h.cube((6.8 + dx, 3.45, 6.8), (.45, .45, .6), "smoke", bone=n, group="cat")
for x in (5.6, 7.9): h.cube((x, -.35, 7.6), (.9, .7, 1.3), "cream", bone=n, group="cat")
for i, (x, y, z) in enumerate(((-9.6, 5.0, 3.0), (-7.0, 10.0, -2.0), (9.8, 8.5, -1.0))):
    b = h.bone(f"fire{i}", "root", (x, y, z), sway=6, phase=i * 2.4, flicker=1.0)
    for dz in (-.2, .2): h.cube((x, y, z + dz), (2.6, 3.4, 0), "ghost", bone=b, group="fire", glow=True, only=["north", "south"])
    h.cube((x, y - .8, z), (.9, .9, .38), "ghost", bone=b, group="fire", glow=True)
h.cube((0, 1.15, 0), (10.65, .7, 10.65), "lace")
b = h.bone("bell", "root", (-1.4, 3.0, 4.9), sway=4, phase=.9)
h.cube((-1.4, 2.5, 5.2), (.3, 1.0, .3), "leather", bone=b, group="bell")
h.cube((-1.4, 1.35, 5.45), (1.8, 1.6, 1.2), "silver", bone=b, group="bell")
h.cube((-1.4, .9, 6.08), (1.2, .25, .1), "wick", bone=b, group="bell")
b = h.bone("talisman", "root", (-4.6, 2.8, 5.0), (0, -12, -6), sway=3, phase=2.2)
h.cube((-4.6, .75, 5.65), (2.2, 4.4, .2), "talisman", bone=b, group="talisman", faces=dict(east="cream", west="cream", up="cream", down="cream"))
h.cube((-4.6, 3.0, 5.5), (.7, .7, .6), "rose", bone=b, group="talisman")
hats.append(h)

os.makedirs(ASSETS + "/textures/hat", exist_ok=True)
atlas.save(ASSETS + "/textures/hat/atlas.png")
json.dump(dict(atlasSize=T * COLS, hats=[h.d for h in hats]), open(ASSETS + "/hats.json", "w"), separators=(",", ":"))
print(len(mats), "materials;", [len(h.d["cubes"]) for h in hats], "cubes")
