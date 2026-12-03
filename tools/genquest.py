#!/usr/bin/env python3
"""
The RPG story of Uniparty, "Il Segnale del Tempo": rooms (drawn as text maps), people, enemy groups, shops and
scripts. Checks that every room can be crossed with the field actions the heroes have at that point of the story,
then writes levels/quest.txt (readable) and app/src/it/pixelquest/core/QuestSrc.java (read by QuestData).

Map characters:
  .  ground        ,  path / paving       *  flowers       s  sand        c  carpet / a line of light
  #  wall / cliff  ~  deep water, lava, acid, the void      _  stream / hole (a jump; two side by side: the big jump)
  =  bridge        T  tree / column / villus / pillar       b  bush        R  boulder     r  cracked boulder (hammer)
  F  fence (big jump)   H W D ^  house: wall, window, door, roof     S  market stall   B  bookshelf   k  desk, console
  L  lamp   w  windmill   h  fountain   P  barrel / boat
  i  ice (hot air melts it)   n  thick fog (hot air blows it away)   u  a little tunnel (only the little ones)
  ?  block (jump under it)   !  high block (big jump)   N  the student record book (save)
Entity lines (after the map):
  @npc X Y SPRITE SCRIPT [alt=FLAG:SCRIPT] [need=FLAG] [gone=FLAG]
  @shop X Y SPRITE SCRIPT SHOPID ...      @sign X Y SCRIPT        @decor X Y SPRITE ...
  @foe X Y GROUP ...    @exit X Y W H ROOM TX TY [time] ...    @event X Y W H SCRIPT once=FLAG ...
  @chest X Y coins:N|item:K:N|gear:G|ability:A|sticker|crystal    @blk X Y CONTENT (a "?" block with something special)
  @gate X Y FLAG   @lever X Y FLAG (hammer)   @target X Y FLAG (hot air)
  @mod era=2012|2026 tint=fog|snow|dark|body|dream giant body inside=ROOM,X,Y
  @swap FLAG X Y TILES (when FLAG is on: the tiles from X,Y; "/" = next row, "+" = leave it; FLAG !N: while N is off)
Story flags 1-99, the levers and targets of a room 100-199.
"""
import sys
from collections import deque

OUT_TXT = "levels/quest.txt"
OUT_JAVA = "app/src/it/pixelquest/core/QuestSrc.java"
SOLID = set("#~HW^TbRrFfSBkLwhPinu")
VALID = set(".,*sc#~_=TbRrFfHWD^SBkLwhP?!Ninu")


class Room:
    def __init__(self, rid, theme, music, name, rows, era=0, tint=None, giant=False, body=False, inside=None, ab=""):
        self.id, self.theme, self.music, self.arena, self.name = rid, theme, music, 0, name
        if isinstance(rows, tuple):  # (w, h, fill): an empty map to draw on
            rows = "\n".join(rows[2] * rows[0] for _ in range(rows[1]))
        rows = [l for l in rows.strip("\n").split("\n")]
        self.w, self.h = len(rows[0]), len(rows)
        for i, l in enumerate(rows):
            if len(l) != self.w:
                raise SystemExit("%s row %d: %d wide, not %d: %s" % (rid, i, len(l), self.w, l))
        self.g = [list(l) for l in rows]
        self.ents = []
        self.mods = []
        if era:
            self.mods.append("era=%d" % era)
        if tint:
            self.mods.append("tint=" + tint)
        if giant:
            self.mods.append("giant")
        if body:
            self.mods.append("body")
        if inside:
            self.mods.append("inside=" + inside)
        self.giant = giant
        self.need = []   # things that must be reachable: (kind, x, y)
        self.abilities = set(ab.split())
        self.entries = []
        self.swaps = []

    def set(self, x, y, c):
        if 0 <= x < self.w and 0 <= y < self.h:
            self.g[y][x] = c

    def rect(self, x, y, w, h, c):
        for yy in range(y, y + h):
            for xx in range(x, x + w):
                self.set(xx, yy, c)

    def box(self, x, y, w, h, c):
        """the outline of a rectangle"""
        self.hl(x, y, w, c)
        self.hl(x, y + h - 1, w, c)
        self.vl(x, y, h, c)
        self.vl(x + w - 1, y, h, c)

    def hl(self, x, y, w, c):
        self.rect(x, y, w, 1, c)

    def vl(self, x, y, h, c):
        self.rect(x, y, 1, h, c)

    def put(self, x, y, s):
        for i, c in enumerate(s):
            if c != ' ':
                self.set(x + i, y, c)

    def scatter(self, c, pts):
        for (x, y) in pts:
            self.set(x, y, c)

    def e(self, line):
        self.ents.append(line)

    def swap(self, flag, x, y, tiles):
        self.swaps.append((flag, x, y, tiles))

    def rows(self):
        return ["".join(r) for r in self.g]


ROOMS = []


def room(*a, **k):
    r = Room(*a, **k)
    ROOMS.append(r)
    return r


def variant(rows, changes):
    """a copy of a map with some tiles changed: {(x, y): "TILES"}"""
    g = [list(l) for l in rows.strip("\n").split("\n")]
    for (x, y), s in changes.items():
        for i, c in enumerate(s):
            g[y][x + i] = c
    return "\n".join("".join(l) for l in g)

# =====================================================================================================================
# PROLOGO: Unipa, 2026
# =====================================================================================================================
CORTILE = """
####################################
^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
HWHHWHHWHHWHHWHHDHHWHHWHHWHHWHHWHHWH
,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,
T....b...........,..........b.....T.
..*..............,..........*.......
......L....,,,,,,,,,,,.....L........
...........,.........,..............
...b.......,...h.....,.......b......
...........,.........,..............
..*........,,,,,,,,,,,.........*....
.................,..................
T....b...........,...........b....T.
,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,
####################################
"""
r = room("cortile26", "UNIPA", "UNIPA", "IL CORTILE DI UNIPA", CORTILE, era=2026, ab="")
r.set(30, 5, 'N')
r.e("@decor 18 7 macchina gone=10")
r.e("@npc 7 9 studentessa stud1 alt=10:stud1b")
r.e("@npc 27 11 studente stud2 alt=10:stud2b alt=35:stud2c")
r.e("@npc 24 4 professore prof1 alt=10:prof1b")
r.e("@npc 32 10 autista autista1 alt=12:autista2")
r.e("@decor 33 12 bus")
r.e("@sign 31 8 cartello_bus")
r.e("@foe 6 11 g_c26a need=10 gone=42")
r.e("@foe 28 7 g_c26b need=10 gone=42")
r.e("@exit 16 2 1 1 corridoio26 1 7")
r.e("@exit 35 7 1 4 paese26 1 7 need=10")
r.entries = [(18, 9)]
r.need = [("exit", 16, 2)]

CORRIDOIO = """
########################################
#BBkBBk#BBkBBk#BBBB#BBkBBk#BBkBBk#BBBBB#
#......#......#....#......#......#.....#
#......#......#....#......#..b...#.....#
#......#......#....#......#......#.....#
###,######,######n######,######,#####,##
,,,,,,,,,,r,,,,,,,,,,,,,,,,,,,,,,,,,,,,,
,,,,,,,,,,r,,,,,,,,,,,,,,,,,,,,,,,,,,,,,
.T........r.T...........T...........T...
..........r..........b..................
########################################
"""
r = room("corridoio26", "UNIPA", "UNIPA", "I CORRIDOI DI UNIPA", CORRIDOIO, era=2026, ab="blow")
for (x, y) in [(10, 2), (22, 2), (3, 3)]:
    r.set(x, y, '?')
r.e("@blk 22 2 sticker")
r.e("@chest 4 8 ability:0")
r.e("@chest 16 3 crystal")
r.e("@chest 36 3 item:3:2")
r.e("@npc 29 3 francesco francesco26 alt=61:francesco26b")
r.e("@npc 35 8 bidello bidello1 alt=35:bidello2 alt=71:bidello3")
r.e("@npc 4 2 studente stud3")
r.e("@foe 20 8 g_c26c need=10 gone=42")
r.e("@foe 30 7 g_c26a need=10 gone=42")
r.e("@exit 0 6 1 2 cortile26 16 3")
r.e("@exit 39 6 1 2 lab26 1 6")
r.need = [("exit", 39, 6), ("chest", 4, 8)]

LAB = """
##############################
#BBkk#kkBB##########BBkk#kkBB#
#............................#
#............................#
#..........,,,,,,,...........#
#..........,.....,...........#
,,,,,,,,,,,,.....,,,,,,,,,,,.#
,,,,,,,,,,,,.....,...........#
#..........,,,,,,,...........#
#..b.....................b...#
#.......k...k.......k...k....#
##############################
"""
r = room("lab26", "UNIPA", "UNIPA", "IL LABORATORIO DI GARBO", LAB, era=2026, ab="hammer")
r.set(26, 3, 'N')
r.e("@decor 14 2 macchina")
r.e("@npc 19 4 garbo garbo1 alt=12:garbo2 alt=15:garbo3 alt=35:garbo4 alt=42:garbo5 alt=68:garbo6 gone=34")
r.e("@npc 19 4 garbo_svanito garbo_svanito need=34 gone=42")
r.e("@npc 19 4 garbo garbo5 need=42")
r.e("@shop 3 3 distributore distributore1 unipa")
r.e("@event 12 4 5 4 lab_phon once=12 need=14")
r.e("@event 12 4 5 4 lab_fading once=35 need=34")
r.e("@decor 14 6 pedana flat need=10")
r.e("@exit 14 6 1 1 faro12 12 5 time need=10")
r.e("@decor 22 8 pedana_celeste flat need=35 gone=42")
r.e("@exit 22 8 1 1 nave_hangar 2 7 time need=35 gone=42")
r.e("@decor 6 8 pedana_segreta flat need=68")
r.e("@exit 6 8 1 1 segreto 5 7 time need=68")
r.e("@exit 0 6 1 2 corridoio26 38 6")
r.need = [("exit", 0, 6), ("npc", 19, 4)]

# =====================================================================================================================
# CAPITOLO 1: Capo d'Orlando, 2012 (e 2026)
# =====================================================================================================================
FARO = """
~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
~~~~~ssssssssssssss~~~~~~~~~~~~~
~~~ss..R.......*..ss~~~~~~~~~~~~
~~ss.............b.ss~~~~~~~~~~~
~~s....*....,.......ss~~~~~~~~~~
~~s.........,........s~~~~~~~~~~
~~s..b......,....*...ss~~~~~~~~~
~~ss........,,,,,,....ss~~~~~~~~
~~~s.R..*.........,....sss~~~~~~
~~~ss....b........,,,,...sss~~~~
~~~~ss...............,.....ssss~
~~~~~sss.....R.......,,,,,,,,,,,
~~~~~~~ssss..........b.....sssss
~~~~~~~~~~sssssssssssssssss~~~~~
~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
"""
r = room("faro12", "CAPO", "BEACH", "IL FARO DI CAPO", FARO, era=2012, ab="hammer")
r.e("@decor 6 4 faro")
r.e("@decor 12 2 varco")
r.e("@event 10 4 5 4 faro_arrivo once=11")
r.e("@exit 12 3 1 1 faro26 12 5 time need=13")
r.e("@exit 31 11 1 1 spiaggia12 1 7")
r.e("@foe 16 9 g_f12 need=13 gone=27")
r.entries = [(12, 5)]
r.need = [("exit", 31, 11)]

FARO26 = variant(FARO, {(5, 9): "i", (4, 8): "ii", (8, 2): "ii"})
r = room("faro26", "CAPO", "FROST", "IL FARO DI CAPO", FARO26, era=2026, tint="snow", ab="hammer kids")
r.e("@decor 6 4 faro_spento")
r.e("@decor 12 2 varco")
r.e("@chest 5 8 coins:40")
r.e("@npc 18 5 guardiano faro26")
r.e("@exit 12 3 1 1 faro12 12 5 time")
r.e("@exit 31 11 1 1 paese26 19 1")
r.e("@foe 15 9 g_f26")
r.need = [("exit", 31, 11), ("exit", 12, 3)]

SPIAGGIA = """
TTbTTbTTTbTTbTTTbTTbTTTbTTbT############
...*.........b..........*...#..........#
........,,,,,,,,,,,,,,,.....#..........#
,,,,,,,,,..............,,,,,u..........#
...b...................b....############
.................................#......
..*......................,,,,,,,,,,,,,,,
,,,,,,,,,,,,,,,,,,,,,,,,,,,,.....#......
...........P.....................#..b...
sssssssssssssssssssssssssssssssss#ssssss
sssssssssssssssssssssssssssssssss#ssssss
~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
"""
r = room("spiaggia12", "CAPO", "BEACH", "LA SPIAGGIA DI CAPO", SPIAGGIA, era=2012, ab="hammer kids")
r.e("@lever 33 2 100")
r.e("@gate 33 6 100")
r.e("@chest 37 1 sticker")
r.e("@event 13 4 5 5 spiaggia_piccoli once=13")
r.e("@npc 20 1 bimba bimba12")
r.e("@foe 24 7 g_s12 need=13")
r.e("@foe 9 2 g_s12b need=13")
r.e("@exit 0 7 1 1 faro12 30 11")
r.e("@exit 39 5 1 4 lido12 1 6")
r.need = [("exit", 39, 5), ("chest", 37, 1)]

LIDO = """
^^^^^^^^^^^^TbTTbTTbTTbTTbTTTbT.,,.T
HWHHDHHWHHWHT.................b.,,.T
,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,.T
...*.......,.......*.........b....bT
...........,........................
.b.........,.......,,,,,,,..........
,,,,,,,,,,,,,,,,,,,,,....,..........
,,,,,,,,,,,,,,,,,,,,,....,..........
....P......,.......,,,,,,,......P...
sssssssssssssssssssssssssssssssssss.
sssssssssssssssssssssssssssssssssss.
~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
"""
r = room("lido12", "CAPO", "BEACH", "IL LIDO DI NONNA PINA", LIDO, era=2012, ab="hammer kids")
r.set(27, 4, 'N')
r.set(15, 4, '?')
r.e("@shop 6 3 nonna nonna12 lido alt=62:nonna12b")
r.e("@npc 14 6 piccolo_francesco pfra1 alt=60:pfra2 alt=59:pfra3 alt=61:pfra4")
r.e("@npc 30 7 bimbo bimbo12")
r.e("@decor 9 9 ombrellone")
r.e("@decor 17 9 ombrellone")
r.e("@decor 25 9 ombrellone")
r.e("@foe 22 4 g_s12 need=13 gone=15")
r.e("@exit 0 6 1 2 spiaggia12 38 6")
r.e("@exit 32 0 2 1 paese12 14 14")
r.need = [("exit", 32, 0), ("npc", 6, 3)]

PAESE = """
TT....b.....,,,,,,,,,,,,,,......b...TT
......*.....,............,.....*......
~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
ss*......b.........*.........b.....TTT
^^^^^^^......,,,,,,,,,,,......^^^^^TTT
HWHDHWH......,........,......HWHHDTTTT
,,,,,,,,,,,,,,...h....,,,,,,,,,,,nn,,,
,,,,,,,,,,,,,,........,,,,,,,,,,,nn,,,
^^^^^^^......,........,......^^^^^TTTT
HWHDHWH......,,,,,,,,,,......HWHHDTTTT
......*................L...........TTT
..b.........,,,,,,.......b.........TTT
TT..........,,,,,,..................TT
............,,,,,,..................TT
TTTTTTTTTTTT,,,,,,TTTTTTTTTTTTTTTTTTTT
"""
r = room("paese12", "CAPO", "BEACH", "IL PAESE (CAPO D'ORLANDO)", PAESE, era=2012, ab="hammer kids blow")
r.set(8, 11, '?')
r.e("@blk 8 11 sticker")
r.e("@npc 6 12 gelso gelso12 alt=62:gelso12b alt=63:gelso12c")
r.e("@decor 19 4 alberello need=14")
r.e("@event 12 12 6 3 paese_seme once=14")
r.e("@npc 24 8 pescatore pesc12 alt=15:pesc12b")
r.e("@npc 10 7 contadino cont12 alt=15:cont12b")
r.e("@npc 30 12 bimba bimba12b")
r.e("@sign 2 8 cartello_nebrodi")
r.e("@sign 31 9 cartello_molo")
r.e("@foe 27 12 g_p12 need=13 gone=15")
r.e("@exit 12 15 6 1 lido12 32 1")
r.e("@exit 37 7 1 2 molo12 1 2")
r.e("@exit 0 7 1 2 bosco_ingresso12 20 16 need=15")
r.entries = [(14, 14)]
r.need = [("exit", 12, 15), ("npc", 6, 12)]

PAESE26 = variant(PAESE, {(12, 15): "TTTTTT", (33, 7): "TT", (33, 8): "TT", (36, 7): "TT", (36, 8): "TT", (5, 4): "i.i",
                          (22, 12): "i", (23, 13): "i"})
r = room("paese26", "CAPO", "FROST", "IL PAESE (CAPO D'ORLANDO)", PAESE26, era=2026, tint="snow", ab="hammer kids blow")
r.swap(14, 18, 2, "==/==")
r.swap("!14", 18, 2, "~~/~~")
r.e("@decor 17 4 carrubo need=14")
r.e("@npc 6 12 ceppo ceppo26")
r.e("@npc 20 11 nonna_vecchia nonna26 alt=62:nonna26b alt=63:nonna26c alt=64:nonna26d")
r.e("@npc 24 8 pescatore pesc26")
r.e("@npc 10 7 contadino cont26")
r.e("@npc 3 9 autista autista26")
r.e("@chest 6 4 crystal")
r.e("@event 17 1 5 1 paese26_albero once=17 need=14")
r.e("@foe 28 12 g_p26")
r.e("@foe 15 0 g_p26 need=14")
r.e("@exit 12 0 14 1 faro26 30 11")
r.e("@exit 0 7 1 2 cortile26 34 9")
r.need = [("exit", 0, 7)]

MOLO = """
^^^^^^^^^^^^TTbTTbTTbTTbTTbTTbTTbTTTTTTT
HWHHDHHWHHWH..*.....b........*....b..TTT
,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,..TTT
,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,..TT
....P....ii......P..........i.....P...TT
ssssssssssssssssssssssssss===sssssssssss
~~~~~~~~~~~~~~~~~~~~~~~~~~===~~~~~~~~~~~
~~~~~~~~~~~~~~~~~~~~~~~~~~===~~~~~~~~~~~
~~~~~~~~~~~~~~~~~~~~~~~~~~=========~~~~~
~~~~~~~~~~~~~~~~~~~~~~~~~~=========~~~~~
~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~==sss~~~
~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~sss.ss~~~
~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ss...s~~~
~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~sssss~~~
"""
r = room("molo12", "CAPO", "BEACH", "IL MOLO", MOLO, era=2012, ab="hammer kids blow")
r.set(20, 3, '!')
r.e("@blk 20 3 crystal")
r.e("@decor 35 12 astronave")
r.e("@npc 9 3 pescatore_ghiacciato pescg gone=15")
r.e("@npc 9 3 pescatore pescm need=15")
r.e("@npc 28 3 marinaio mar12 alt=15:mar12b")
r.e("@chest 3 4 item:1:2")
r.e("@foe 14 3 g_m12a")
r.e("@foe 30 9 g_m12b gone=15")
r.e("@event 31 10 5 3 molo_boss once=15")
r.e("@exit 0 2 1 2 paese12 36 7")
r.need = [("event", 31, 10), ("npc", 28, 3)]

# =====================================================================================================================
# CAPITOLO 2: il Bosco Sonnolento (Nebrodi, 2012) e dentro Andrea
# =====================================================================================================================
r = room("bosco_ingresso12", "BOSCO", "HILL", "IL BOSCO SONNOLENTO", (42, 18, '.'), era=2012, tint="dream", ab="hammer kids blow")
r.box(0, 0, 42, 18, 'T')
r.hl(19, 0, 4, ',')
r.hl(19, 1, 4, ',')
r.hl(1, 2, 40, 'T')
r.hl(19, 2, 4, 'F')
r.vl(20, 3, 15, ',')
r.vl(21, 3, 15, ',')
r.hl(19, 17, 4, ',')
r.hl(1, 10, 40, '_')
r.hl(6, 5, 26, ',')
r.vl(6, 5, 9, ',')
r.hl(6, 13, 30, ',')
# the little ones' corner: through the tunnel
r.box(32, 4, 10, 6, 'T')
r.set(32, 6, 'u')
r.scatter('b', [(3, 4), (10, 7), (15, 12), (26, 8), (28, 15), (3, 15), (12, 3), (36, 13), (39, 15), (24, 4)])
r.scatter('*', [(4, 8), (13, 15), (25, 12), (30, 3), (9, 16), (37, 11)])
r.scatter('R', [(16, 3), (17, 7), (2, 12)])
r.scatter('?', [(11, 4), (29, 12)])
r.set(37, 15, 'N')
r.e("@chest 3 6 ability:1")
r.e("@chest 38 5 sticker")
r.e("@event 35 7 2 2 bosco_pallone once=66 need=65")
r.e("@npc 9 14 contadino_dorme dorme1")
r.e("@npc 30 14 contadina_dorme dorme2")
r.e("@npc 24 15 contadino papa_paolo alt=27:papa_paolo2")
r.e("@shop 26 4 venditore venditore_bosco bosco")
r.e("@event 19 14 4 3 bosco_arrivo once=20")
r.e("@foe 14 7 g_b1")
r.e("@foe 27 12 g_b2")
r.e("@foe 9 3 g_b3")
r.e("@foe 33 15 g_b1")
r.e("@exit 19 17 4 1 paese12 1 7")
r.e("@exit 19 0 4 1 bosco_cuore12 16 14")
r.need = [("exit", 19, 0), ("chest", 3, 6), ("chest", 38, 5)]
r.entries = [(20, 16)]

r = room("bosco_cuore12", "BOSCO", "DREAM", "IL CUORE DEL BOSCO", (34, 16, '.'), era=2012, tint="dream", ab="hammer kids blow super")
r.box(0, 0, 34, 16, 'T')
r.hl(16, 15, 2, ',')
r.hl(16, 0, 2, ',')
r.vl(16, 9, 6, ',')
r.vl(17, 9, 6, ',')
r.vl(16, 1, 3, ',')
r.vl(17, 1, 3, ',')
r.scatter('T', [(5, 4), (8, 9), (27, 5), (25, 11), (4, 12), (29, 13), (11, 3)])
r.scatter('b', [(3, 7), (30, 8), (12, 13), (22, 13), (7, 2), (26, 2)])
r.scatter('*', [(14, 5), (20, 5), (13, 9), (21, 9), (10, 6), (23, 7)])
r.rect(2, 13, 4, 2, '~')
r.e("@decor 17 4 bozzolo need=20 gone=27")
r.e("@npc 17 5 piccolo_paolo ppaolo1 alt=65:ppaolo2 alt=66:ppaolo3 alt=67:ppaolo4 need=27")
r.e("@event 13 6 9 3 bosco_boss once=21")
r.e("@exit 16 15 2 1 bosco_ingresso12 20 1")
r.e("@exit 16 0 2 1 etna_pendici12 19 16 need=27")
r.need = [("event", 13, 6)]
r.entries = [(16, 14)]

# --------------------------------------------------------------------------------------------- inside Andrea
r = room("corpo_polmoni", "CORPO", "BODY", "I POLMONI DI ANDREA", (36, 14, '.'), tint="body", body=True, ab="hammer kids blow super")
r.box(0, 0, 36, 14, '#')
r.rect(1, 1, 34, 1, '#')
r.hl(1, 7, 34, ',')
r.scatter('T', [(4, 3), (8, 4), (12, 3), (20, 4), (26, 3), (30, 5), (6, 10), (15, 11), (23, 10), (31, 11)])
r.scatter('b', [(10, 9), (18, 2), (28, 9), (33, 3)])
r.vl(13, 2, 5, '#')
r.vl(13, 8, 5, '#')
r.set(13, 7, 'r')
r.vl(24, 2, 11, '_')
r.scatter('?', [(9, 3), (29, 4)])
r.e("@chest 33 11 item:4:1")
r.e("@foe 18 9 g_c1")
r.e("@foe 29 6 g_c2")
r.e("@npc 3 4 globulo globulo1")
r.e("@exit 35 6 1 3 corpo_cervello 1 7")
r.entries = [(3, 7)]
r.need = [("exit", 35, 6)]

r = room("corpo_cervello", "CORPO", "BODY", "IL CERVELLO DI ANDREA", (34, 15, '.'), tint="body", body=True, ab="hammer kids blow super")
r.box(0, 0, 34, 15, '#')
r.hl(0, 7, 34, ',')
r.vl(16, 1, 13, ',')
r.vl(17, 1, 13, ',')
# three rooms of nerves, one after the other
r.box(2, 1, 10, 5, '#')
r.set(6, 5, ',')
r.box(22, 1, 10, 5, '#')
r.set(26, 5, ',')
r.box(2, 9, 10, 5, '#')
r.set(6, 9, ',')
r.scatter('T', [(14, 3), (19, 3), (14, 11), (20, 11), (25, 10), (29, 12)])
r.e("@lever 4 3 101")
r.e("@gate 26 5 101")
r.e("@lever 28 3 102")
r.e("@gate 6 9 102")
r.e("@lever 8 11 103")
r.e("@decor 17 1 guida")
r.e("@event 15 2 4 2 cervello_cammina once=3 need=103")
r.e("@npc 22 8 neurone guida_npc need=3")
r.e("@exit 0 6 1 3 corpo_polmoni 34 7")
r.e("@exit 33 6 1 3 corpo_braccio 1 6 need=23")
r.e("@exit 16 14 2 1 corpo_stomaco 18 1 need=25")
r.entries = [(1, 7), (16, 10)]
r.need = [("event", 15, 2)]

r = room("corpo_braccio", "CORPO", "BODY", "IL BRACCIO DI ANDREA", (40, 12, '.'), tint="body", body=True, ab="hammer kids blow super")
r.box(0, 0, 40, 12, '#')
for y in (2, 4, 8, 10):  # the fibres of the muscle
    r.hl(1, y, 38, 'T')
r.hl(1, 6, 38, ',')
r.scatter('.', [(8, 2), (8, 4), (8, 8), (8, 10), (30, 2), (30, 4), (30, 8), (30, 10)])
r.vl(14, 1, 10, '#')
r.set(14, 6, 'r')
r.set(20, 4, '.')
r.vl(26, 1, 10, '#')
r.set(26, 9, 'u')
r.box(27, 7, 6, 4, '#')
r.set(30, 7, 'u')
r.set(26, 9, '#')
r.set(26, 3, 'u')
r.e("@lever 29 9 105")
r.e("@gate 26 6 105")
r.e("@lever 37 6 104")
r.e("@event 35 5 3 3 braccio_pugno once=4 need=104")
r.e("@foe 20 6 g_c3")
r.e("@foe 33 3 g_c2")
r.e("@chest 3 9 item:5:2")
r.e("@exit 0 5 1 3 corpo_cervello 32 7")
r.entries = [(1, 6)]
r.need = [("event", 35, 5)]

r = room("corpo_stomaco", "CORPO", "BODY", "LO STOMACO DI ANDREA", (38, 16, '.'), tint="body", body=True, ab="hammer kids blow super")
r.box(0, 0, 38, 16, '#')
r.rect(4, 6, 30, 7, '~')
for x in range(3, 35):  # stepping stones in the acid: one jump each
    r.set(x, 9, '.' if x % 2 == 1 else '_')
r.rect(15, 8, 8, 3, '.')
r.vl(18, 1, 5, ',')
r.vl(19, 1, 5, ',')
r.hl(1, 3, 36, ',')
r.vl(2, 3, 11, ',')
r.vl(35, 3, 11, ',')
r.hl(2, 13, 34, ',')
r.vl(18, 13, 1, ',')
r.scatter('b', [(8, 2), (28, 2), (6, 14), (31, 14)])
r.e("@decor 19 9 totem")
r.e("@event 16 8 7 3 stomaco_boss once=26")
r.e("@foe 10 14 g_c3")
r.e("@foe 27 3 g_c1")
r.e("@chest 36 14 item:1:2")
r.e("@exit 18 0 2 1 corpo_cervello 16 13")
r.entries = [(18, 1)]
r.need = [("event", 16, 8)]

# --------------------------------------------------------------------------------------------- Andrea Gigante
r = room("gigante_bosco", "BOSCO", "GIANTW", "I NEBRODI", (48, 22, '.'), era=2012, giant=True, inside="corpo_cervello,16,10", ab="giant punch fire")
r.box(0, 0, 48, 22, 'T')
r.hl(1, 10, 46, ',')
r.hl(1, 11, 46, ',')
# toy houses and toy trees: Andrea is as big as a house
for (x, y) in [(4, 3), (10, 15), (27, 4), (30, 16)]:
    r.put(x, y, "^^^")
    r.put(x, y + 1, "HDH")
r.scatter('T', [(9, 4), (13, 6), (5, 17), (15, 18), (24, 7), (36, 4), (40, 17), (25, 18), (34, 15), (43, 5)])
r.scatter('b', [(7, 7), (17, 15), (22, 3), (38, 7), (44, 14)])
# the boulders (fist), then the ice of the Trivella (fire)
r.vl(20, 1, 20, 'R')
r.vl(21, 1, 20, 'R')
r.vl(34, 1, 20, 'i')
r.vl(35, 1, 20, 'i')
r.e("@chest 27 13 crystal")
r.e("@decor 42 10 trivella")
r.e("@event 16 8 3 6 gigante_braccia once=23")
r.e("@event 30 8 3 6 gigante_ghiaccio once=25 need=4")
r.e("@event 38 8 3 6 gigante_trivella once=27 need=5")
r.entries = [(6, 11)]
r.need = [("event", 16, 8)]

# =====================================================================================================================
# CAPITOLO 3: il Monte Fumoso (Etna, 2012 e 2026)
# =====================================================================================================================
def etna(r, frozen):
    r.box(0, 0, 40, 18, '#')
    r.rect(1, 6, 38, 2, 's' if frozen else '~')  # the river of lava (in 2026: frozen)
    r.vl(19, 8, 10, ',')
    r.vl(20, 8, 10, ',')
    r.hl(6, 12, 30, ',')
    r.vl(19, 1, 5, ',')
    r.vl(20, 1, 5, ',')
    r.scatter('R', [(4, 3), (9, 10), (14, 15), (27, 9), (31, 15), (36, 3), (11, 2)])
    r.scatter('r', [(6, 14), (26, 14)])
    r.scatter('b', [(3, 9), (24, 3), (35, 10), (8, 16)])
    r.scatter('_', [(12, 9), (13, 9), (28, 11), (28, 13)])


r = room("etna_pendici12", "ETNA", "MOUNT", "LE PENDICI DELL'ETNA", (40, 18, '.'), era=2012, ab="hammer kids blow super")
etna(r, False)
r.set(16, 15, '?')
r.e("@decor 33 11 varco")
r.e("@exit 33 12 1 1 etna_pendici26 33 13 time")
r.e("@event 18 14 4 3 etna_arrivo once=30")
r.e("@npc 8 13 vulcanologo vulc12")
r.e("@foe 12 11 g_e1")
r.e("@foe 27 15 g_e2")
r.e("@foe 24 9 g_e1")
r.e("@exit 19 17 2 1 bosco_cuore12 16 1")
r.entries = [(19, 16)]
r.need = [("exit", 33, 12)]

r = room("etna_pendici26", "ETNA", "FROST", "LE PENDICI DELL'ETNA", (40, 18, '.'), era=2026, tint="snow", ab="hammer kids blow super")
etna(r, True)
r.hl(1, 5, 38, 'i')
r.scatter('#', [(5, 5), (12, 5), (27, 5), (33, 5)])
r.box(30, 1, 9, 4, '#')
r.set(30, 3, 'u')
r.e("@chest 36 2 sticker")
r.e("@decor 33 11 varco")
r.e("@decor 20 2 varco")
r.e("@exit 33 12 1 1 etna_pendici12 33 13 time")
r.e("@exit 20 3 1 1 etna_cratere12 18 14 time")
r.e("@npc 8 13 vulcanologo_vecchio vulc26")
r.e("@foe 12 11 g_e26a")
r.e("@foe 26 3 g_e26b")
r.e("@foe 9 15 g_e26a")
r.entries = [(33, 13)]
r.need = [("exit", 20, 3), ("chest", 36, 2)]

r = room("etna_cratere12", "ETNA", "MOUNT", "IL CRATERE", (36, 16, '.'), era=2012, ab="hammer kids blow super")
r.box(0, 0, 36, 16, '#')
r.rect(10, 2, 16, 4, '~')
r.rect(12, 1, 12, 1, '~')
r.hl(2, 8, 32, ',')
r.vl(18, 8, 7, ',')
r.scatter('R', [(3, 3), (31, 3), (6, 12), (29, 12), (4, 6)])
r.scatter('b', [(8, 10), (27, 10)])
r.set(32, 12, 'N')
r.e("@decor 30 13 varco")
r.e("@exit 30 14 1 1 etna_pendici26 20 4 time")
r.e("@event 14 7 9 3 cratere_boss once=32")
r.entries = [(18, 14)]
r.need = [("event", 14, 7), ("exit", 30, 14)]

r = room("gigante_etna", "ETNA", "GIANTW", "IL CRATERE", (40, 18, '.'), era=2012, giant=True, ab="giant punch fire")
r.box(0, 0, 40, 18, '#')
r.hl(1, 8, 38, ',')
r.hl(1, 9, 38, ',')
r.rect(14, 1, 3, 16, 'R')
r.rect(24, 1, 3, 16, 'i')
r.scatter('b', [(5, 3), (8, 14), (20, 4), (19, 13), (31, 3), (33, 14)])
r.rect(30, 2, 6, 3, '~')
r.e("@decor 35 9 golem")
r.e("@event 31 7 3 4 gigante_golem once=33")
r.entries = [(4, 9)]
r.need = [("event", 31, 7)]

# =====================================================================================================================
# CAPITOLO 4: la Nave Madre dei Brumanti
# =====================================================================================================================
r = room("nave_hangar", "NAVE", "ALIEN", "LA NAVE MADRE: L'HANGAR", (42, 16, '.'), ab="hammer blow super")
r.box(0, 0, 42, 16, '#')
r.hl(1, 7, 40, ',')
r.hl(1, 8, 40, ',')
r.rect(6, 2, 6, 3, '~')
r.rect(28, 11, 8, 3, '~')
r.scatter('T', [(4, 11), (15, 3), (22, 12), (33, 3), (38, 11)])
r.scatter('k', [(9, 12), (17, 12), (25, 3), (37, 4)])
r.vl(14, 1, 14, 'i')
r.vl(27, 1, 14, 'n')
r.rect(17, 1, 9, 6, '_')
r.rect(19, 2, 5, 3, '.')
r.e("@chest 21 3 sticker")
r.e("@chest 3 13 item:6:1")
r.e("@foe 20 8 g_n1")
r.e("@foe 33 7 g_n2")
r.e("@foe 9 9 g_n1")
r.e("@event 1 6 2 4 nave_arrivo once=36")
r.e("@exit 41 7 1 2 nave_prigioni 1 8")
r.e("@decor 1 12 pedana_celeste flat")
r.e("@exit 1 12 1 1 lab26 22 10 time")
r.entries = [(2, 7)]
r.need = [("exit", 41, 7)]

r = room("nave_prigioni", "NAVE", "ALIEN", "LA NAVE MADRE: LE CELLE", (40, 16, '.'), ab="hammer kids blow super")
r.box(0, 0, 40, 16, '#')
r.hl(1, 8, 38, ',')
r.hl(1, 9, 38, ',')
# the cells: the little ones, the young Garbo, the people of Capo
for x in (3, 13, 23):
    r.box(x, 1, 9, 6, '#')
r.e("@gate 7 6 101")
r.e("@gate 17 6 102")
r.e("@gate 27 6 103")
r.e("@lever 9 10 101")
# the vents: only the little ones get through
r.box(31, 10, 8, 5, '#')
r.set(31, 12, 'u')
r.box(33, 1, 6, 5, '#')
r.set(35, 5, 'u')
r.e("@lever 36 3 102")
r.e("@lever 36 12 103")
r.e("@chest 34 12 crystal")
r.e("@event 5 3 5 3 prigione_piccoli once=40")
r.e("@npc 17 3 garbo_giovane garbo_cella gone=41")
r.e("@npc 6 3 piccolo_mattia piccoli_cella gone=40")
r.e("@npc 8 3 piccolo_giuseppe piccoli_cella gone=40")
r.e("@event 15 2 5 4 prigione_garbo once=41")
r.e("@npc 26 3 pescatore celle_pesc")
r.e("@npc 29 4 bimba celle_bimba")
r.e("@shop 25 4 brumante mercante nave")
r.e("@foe 22 12 g_n2")
r.e("@foe 12 12 g_n3")
r.e("@exit 0 8 1 2 nave_hangar 40 7")
r.e("@exit 39 8 1 2 nave_ponte 1 7 need=41")
r.entries = [(1, 8)]
r.need = [("event", 5, 3), ("event", 15, 2), ("exit", 39, 8)]

r = room("nave_ponte", "NAVE", "ALIEN", "LA NAVE MADRE: IL PONTE", (34, 14, '.'), ab="hammer kids blow super")
r.box(0, 0, 34, 14, '#')
r.hl(1, 7, 32, ',')
r.hl(10, 3, 14, 'c')
r.rect(2, 1, 6, 3, '~')
r.rect(26, 1, 6, 3, '~')
r.scatter('k', [(4, 11), (12, 11), (21, 11), (29, 11)])
r.scatter('T', [(9, 5), (24, 5)])
r.set(3, 9, 'N')
r.e("@decor 17 2 trono")
r.e("@event 14 4 7 4 ponte_regina once=42")
r.e("@exit 0 6 1 3 nave_prigioni 38 8")
r.entries = [(1, 7)]
r.need = [("event", 14, 4)]

# =====================================================================================================================
# FINALE: Unipa, 2012, conquistata
# =====================================================================================================================
r = room("cortile12", "UNIPA", "DARK", "IL CORTILE DI UNIPA", CORTILE, era=2012, tint="dark", ab="hammer kids blow super")
r.set(30, 5, 'N')
r.scatter('i', [(9, 7), (26, 9)])
r.scatter('n', [(3, 12), (32, 6)])
r.e("@decor 18 7 cristallo_nero gone=52")
r.e("@npc 7 9 studente_ghiacciato ghiaccio12")
r.e("@npc 27 11 studentessa_ghiacciata ghiaccio12")
r.e("@event 15 10 7 3 cortile12_arrivo once=50")
r.e("@foe 6 11 g_u1")
r.e("@foe 28 7 g_u2")
r.e("@foe 12 4 g_u1")
r.e("@exit 16 2 1 1 corridoio12 17 7 need=51")
r.e("@decor 33 5 varco need=52")
r.e("@exit 33 6 1 1 cortile26 18 9 time need=52")
r.entries = [(18, 12)]
r.need = [("exit", 16, 2)]

r = room("gigante_unipa", "UNIPA", "GIANTW", "UNIPA", (46, 18, '.'), era=2012, tint="dark", giant=True, ab="giant punch fire")
r.box(0, 0, 46, 18, '#')
r.hl(1, 8, 44, ',')
r.hl(1, 9, 44, ',')
for (x, y) in [(3, 2), (9, 3), (3, 13), (11, 14), (24, 2), (24, 13)]:
    r.put(x, y, "^^^^")
    r.put(x, y + 1, "HWDH")
r.rect(17, 1, 3, 16, 'R')
r.rect(30, 1, 3, 16, 'i')
r.scatter('T', [(16, 5), (21, 12), (28, 4), (35, 14), (36, 3)])
r.e("@decor 41 8 castello")
r.e("@event 36 7 3 4 gigante_castello once=51")
r.entries = [(4, 9)]
r.need = [("event", 36, 7)]

CORR12 = variant(CORRIDOIO, {(17, 5): ",", (10, 6): ",", (10, 7): ",", (10, 8): "r", (10, 9): "r"})
r = room("corridoio12", "UNIPA", "DARK", "I CORRIDOI DI UNIPA", CORR12, era=2012, tint="dark", ab="hammer kids blow super")
r.scatter('n', [(24, 6), (24, 7), (24, 9)])
r.scatter('i', [(31, 8), (31, 9)])
r.set(16, 3, 'N')
r.e("@foe 6 8 g_u2")
r.e("@foe 20 7 g_u3")
r.e("@foe 34 8 g_u3")
r.e("@chest 36 3 item:4:2")
r.e("@chest 3 3 item:1:3")
r.e("@exit 0 6 1 2 cortile12 16 3")
r.e("@exit 39 6 1 2 lab12 1 6")
r.need = [("exit", 39, 6)]

r = room("lab12", "UNIPA", "VILLAIN", "IL MAGAZZINO DI UNIPA", LAB, era=2012, tint="dark", ab="hammer kids blow super")
r.e("@decor 14 2 trasmettitore")
r.e("@event 11 4 7 5 finale once=52")
r.e("@exit 0 6 1 2 corridoio12 38 6")
r.entries = [(1, 6)]
r.need = [("event", 11, 4)]

# =====================================================================================================================
# IL SEGRETO: il varco dei cristalli
# =====================================================================================================================
r = room("segreto", "TORRE", "TITLE", "IL VARCO DEI CRISTALLI", (30, 14, '~'), tint="dream", ab="hammer kids blow super")
r.rect(2, 2, 26, 10, '.')
r.hl(2, 7, 26, ',')
r.scatter('T', [(5, 3), (24, 3), (5, 10), (24, 10)])
r.e("@decor 3 7 pedana flat")
r.e("@exit 3 7 1 1 lab26 6 10 time")
r.e("@event 18 5 5 5 segreto_boss once=69")
r.entries = [(5, 7)]
r.need = [("event", 18, 5)]

# =====================================================================================================================
# enemy groups: id level field|boss|giant|giantboss|villain|final FOE,FOE (spaces in names as _)
# =====================================================================================================================
GROUPS = """
g_intro 1 field BRUMINO,BRUMINO
g_c26a 2 field BRUMINO,NEBBIOLO
g_c26b 2 field NEBBIOLO,BRUMINO
g_c26c 3 field GHIACCIOLO,BRUMINO
g_f12 2 field GRANCHIO,BRUMINO
g_kids 2 field BRUMINO,GHIACCIOLO
g_s12 3 field GHIACCIOLO,BRUMINO
g_s12b 3 field GABBIANO,NEBBIOLO
g_p12 3 field NEBBIOLO,NEBBIOLO
g_f26 4 field GHIACCIOLO,NEBBIOLO
g_p26 4 field GHIACCIOLO,GHIACCIOLO,BRUMINO
g_m12a 4 field SOLDATO_BRUMANTE
g_m12b 5 field SOLDATO_BRUMANTE,GHIACCIOLO
g_grandine 7 boss GENERALE_GRANDINE,BRUMINO
g_b1 6 field FUNGO_DORMIGLIONE,PECORA_SONNAMBULA
g_b2 7 field PECORA_SONNAMBULA,LUCCIOLA_DEL_SONNO
g_b3 7 field LUCCIOLA_DEL_SONNO,FUNGO_DORMIGLIONE,LUCCIOLA_DEL_SONNO
g_sbadiglio 9 boss MAGO_SBADIGLIO,LUCCIOLA_DEL_SONNO
g_c1 8 field GERMINO,GERMINO
g_c2 8 field VIRUSINO,GERMINO
g_c3 9 field VIRUSINO,VIRUSINO,GERMINO
g_germi 10 boss RE_DEI_GERMI
g_trivella 13 giantboss TRIVELLA_BRUMANTE
g_e1 10 field SPIRITO_DI_FUOCO,SOLDATO_BRUMANTE
g_e2 10 field GOLEM_DI_PIETRA,SPIRITO_DI_FUOCO
g_e26a 11 field LUPO_DI_BRINA,CRISTALLINO
g_e26b 11 field PINGUINO,LUPO_DI_BRINA,PINGUINO
g_nevischio 13 boss CAPITANO_NEVISCHIO,SOLDATO_BRUMANTE
g_golem 15 giantboss GOLEM_DI_BRINA
g_n1 12 field ROBO-BRUMANTE,SOLDATO_BRUMANTE
g_n2 13 field ROBO-BRUMANTE,DRONE
g_n3 13 field SOLDATO_BRUMANTE,SOLDATO_BRUMANTE,NEBBIOLO
g_regina 15 boss REGINA_BRUMA
g_u1 15 field OMBRA_DI_NEBBIA,LIBRO_VOLANTE
g_u2 15 field OMBRA_DI_NEBBIA,ROBO-BRUMANTE
g_u3 16 field OMBRA_DI_NEBBIA,OMBRA_DI_NEBBIA,DISTRIBUTORE
g_castello 17 giantboss CASTELLO_DI_NEBBIA
g_rumore 18 villain DOTT._RUMORE
g_bianco 19 final RUMORE_BIANCO
g_guardiano 20 boss GUARDIANO_DEL_TEMPO
g_bid1 13 field DISTRIBUTORE,LIBRO_VOLANTE,DRONE
g_bid2 14 field TARTARUGA,DISTRIBUTORE,TARTARUGA
g_bid3 15 boss PROF._PRINCIPATO
"""

SHOPS = """
unipa i0:10 i2:12 i1:25 i3:30
lido i0:10 i2:12 i1:25 i3:30 g0:40 g6:60 g2:80
bosco i1:25 i3:30 i5:40 i7:45 g5:90 g3:140
nave i1:25 i3:30 i5:40 i6:60 i7:45 i4:50 g1:150
"""

# =====================================================================================================================
# the scripts: say WHO text (| = new line), note, page, wait, flag, unflag, give, learn, heal, battle, actor NAME SPRITE
# X Y [Z], move NAME X Y [SPEED], hide, face, emote, music, sfx, shake, warp, timewarp, outside, cam, shop, save, ending.
# WHO: M G (Mattia, Giuseppe), m g (the little ones), B (Bip), R (Dott. Rumore) or the name of someone.
# =====================================================================================================================
SCRIPTS = r"""
@script start
page UNIPARTY RPG|IL SEGNALE DEL TEMPO
page PALERMO, 2026|FESTA DELLA MATRICOLA NEL CORTILE DI UNIPA.|IL PROF. GARBO HA PROMESSO UNA DIMOSTRAZIONE|CHE "CAMBIERA' LA STORIA". LETTERALMENTE.
music UNIPA
actor garbo garbo 16 7
actor rumore rumore 20 7
actor bip bip 18 5 16
say garbo SIGNORE E SIGNORI, MATRICOLE, COLLEGHI! ECCO A VOI IL TRASFORMATORE DI FOURIER TEMPORALE!
say garbo FOURIER TRASFORMA UN SEGNALE NEL TEMPO IN UN SEGNALE IN FREQUENZA. IO, MODESTAMENTE, TRASFORMO UN SEGNALE... IN UN VARCO NEL TEMPO.
say M GIUSEPPE, HAI CAPITO QUALCOSA?
say G HO CAPITO CHE C'E' IL BUFFET DOPO. MI BASTA.
say garbo IL MIO ASSISTENTE, IL DOTT. RUMORE, CI MANDERA' UN SEGNALINO NEL PASSATO. NIENTE DI PERICOLOSO. DOTTORE, PREGO!
say R ...CERTO, PROFESSORE. NIENTE DI PERICOLOSO.
emote rumore ...
sfx POWER
shake 40
music VILLAIN
say garbo EHM... DOTTORE? PERCHE' LA MANOPOLA E' SU "MASSIMO"?
say R OPS.
sfx ROAR
shake 30
actor b1 foe:BRUMINO 14 9
actor b2 foe:BRUMINO 22 9
say B BIP! BIP-BIP! (ATTENZIONE: CREATURE NON IDENTIFICATE! TEMPERATURA IN CALO!)
say garbo DAL VARCO ESCONO... ALIENI?! FATTI DI NEBBIA E DI BRINA! RAGAZZI, AIUTO!
say M GIUSEPPE, IL BUFFET PUO' ASPETTARE!
say G IL BUFFET NON ASPETTA MAI NESSUNO! FACCIAMO PRESTO!
say B BIP! (MANUALE DI BATTAGLIA: QUANDO TOCCA A VOI, SOPRA LA TESTA GIRANO I BLOCCHI. MATTIA SCEGLIE CON A, GIUSEPPE CON B.)
say B BIP-BIP! (OGNI MOSSA HA UN MOMENTO GIUSTO: PREMETE QUANDO SI CHIUDE L'ANELLO. QUANDO ATTACCANO LORO, SALTATE CON IL VOSTRO TASTO!)
battle g_intro
hide b1
hide b2
music VILLAIN
say garbo BRAVISSIMI! MA... DOV'E' IL DOTT. RUMORE?
sfx THUD
move rumore 18 1 3
hide rumore
say G E' SPARITO NELLA NEBBIA! L'HANNO RAPITO!
say garbo POVERO RUMORE... E IL SEGNALE? IL SEGNALE E' FINITO NEL... 2012! E' DA LI' CHE ARRIVANO QUESTE CREATURE!
say garbo SE CAMBIANO IL PASSATO, CAMBIA ANCHE IL PRESENTE. GUARDATE: LA NEBBIA STA GIA' COPRENDO TUTTO. E A LUGLIO FA FREDDO!
say M NEL 2012 AVEVAMO NOVE ANNI. ERAVAMO IN VACANZA A CAPO D'ORLANDO...
say garbo ALLORA SIETE LE PERSONE GIUSTE! ANDATE NEL MIO LABORATORIO, IN FONDO AI CORRIDOI. LA MACCHINA PUO' MANDARVI LI'.
say garbo E PORTATE BIP, IL MIO DRONE. E' MOLTO INTELLIGENTE. PARLA SOLO IN BIP, MA SI CAPISCE TUTTO.
say B BIP! (PIACERE. IO SONO BIP. VOI SIETE IN RITARDO.)
hide garbo
hide bip
flag 10
flag 1
music ROOM
note IL LABORATORIO DI GARBO E' IN FONDO AI CORRIDOI: LA PORTA DEL PALAZZO, IN ALTO.
goal VAI NEL LABORATORIO DEL PROF. GARBO: LA PORTA IN ALTO NEL CORTILE, POI I CORRIDOI VERSO DESTRA. NEL LABORATORIO, CAMMINA SUL CERCHIO DI LUCE.
@end

@script stud1
say studentessa IL PROF. GARBO HA DETTO CHE OGGI FAREMO LA STORIA. IO SPERAVO NELLO STUZZICHINO.
@end
@script stud1b
say studentessa HO FREDDO... E NON MI RICORDO PIU' COM'E' FATTA L'ESTATE. IL MARE ERA... CALDO? STRANO.
@end
@script stud2
say studente DICONO CHE IL DOTT. RUMORE NON SORRIDA MAI. L'ANNO SCORSO HA STACCATO LA CORRENTE ALLA FESTA PERCHE' LA MUSICA ERA TROPPO ALTA.
@end
@script stud2b
say studente IL DOTT. RUMORE RAPITO DAGLI ALIENI... POVERINO. ANCHE SE ALMENO ADESSO C'E' SILENZIO IN BIBLIOTECA.
@end
@script stud2c
say studente IL PROF. GARBO STA... SVANENDO? L'HO VISTO TRASPARENTE COME UN LUCIDO DA PROIETTORE!
@end
@script prof1
say professore FOURIER APPLICATO AL TEMPO. E POI COSA? LAPLACE APPLICATO AL PRANZO?
@end
@script prof1b
say professore QUEGLI ALIENI SONO FATTI DI NEBBIA. LA NEBBIA E' ACQUA FREDDA. SERVIREBBE QUALCOSA DI CALDO... UN PHON, PER ESEMPIO.
@end
@script autista1
say autista L'AUTOBUS PER CAPO D'ORLANDO PARTE QUANDO VOLETE. TANTO OGGI NON C'E' NESSUNO: FA TROPPO FREDDO PER IL MARE.
@end
@script autista2
say autista CAPO D'ORLANDO? SALITE! DICONO CHE LASSU' NEVICHI DA GIORNI. A LUGLIO. MAH.
@end
@script cartello_bus
note FERMATA: AUTOBUS PER CAPO D'ORLANDO (VERSO DESTRA).
@end
@script stud3
say studente STAVO STUDIANDO ANALISI. POI E' ENTRATA LA NEBBIA E HO DIMENTICATO TUTTO. ...NO, ASPETTA, QUELLO ERA GIA' SUCCESSO PRIMA.
@end
@script francesco26
say francesco MATTIA! GIUSEPPE! SAPETE CHE DA PICCOLO A CAPO D'ORLANDO FACEVO L'ALBUM DELLE FIGURINE? MI MANCAVANO SEI FIGURINE. SEI!
say francesco NON L'HO MAI FINITO. E' IL GRANDE RIMPIANTO DELLA MIA VITA. ...INSIEME A QUELLA VOLTA CHE HO PRESO 18 AD ANALISI.
@end
@script francesco26b
say francesco RAGAZZI! STAMATTINA HO TROVATO IL MIO VECCHIO ALBUM... ED E' COMPLETO! NON MI RICORDO COME, MA E' COMPLETO!
say francesco NELL'ULTIMA PAGINA C'E' SCRITTO, CON UNA CALLIGRAFIA DA BAMBINO: "GRAZIE AI DUE SIGNORI CON I PICCOLI IN SPALLA". CHISSA' CHI ERANO.
@end
@script bidello1
say bidello I CORRIDOI PIENI DI NEBBIA, I MOSTRI NELLE AULE... E POI CHI PULISCE? SEMPRE IO.
@end
@script bidello2
say bidello VOI DUE! AVETE L'ARIA DI CHI SA MENARE LE MANI. NELLO SCANTINATO SI SONO RIFUGIATI UN PO' DI MOSTRI. LA SFIDA DEL BIDELLO: TRE ROUND. CI STATE?
say M SFIDA ACCETTATA!
battle g_bid1
say bidello NON MALE! SECONDO ROUND!
battle g_bid2
say bidello E ADESSO IL BOSS DELLO SCANTINATO... CHE IN REALTA' E' UN PROFESSORE CHE NON VOLEVA ANDARE IN PENSIONE.
battle g_bid3
say bidello CAMPIONI! ECCO IL MIO TESORO: L'OROLOGIO CHE HO TROVATO NEL CORRIDOIO NEL 2012. FA TIC TAC AL CONTRARIO.
give gear:8
flag 71
@end
@script bidello3
say bidello CAMPIONI DEL CORRIDOIO! SE PASSATE DI QUI, PULITEVI LE SCARPE.
@end

@script garbo1
say garbo LA MACCHINA E' PRONTA. VEDETE IL CERCHIO DI LUCE PER TERRA, AL CENTRO DELLA STANZA, DENTRO IL TAPPETO ROSSO? CAMMINATECI SOPRA E VI RITROVERETE NEL 2012, AL FARO DI CAPO D'ORLANDO.
say garbo BIP RESTERA' IN CONTATTO CON ME. E RICORDATE: NON TOCCATE NIENTE NEL PASSATO. ...TRANNE GLI ALIENI. QUELLI TOCCATELI FORTE.
@end
@script garbo2
say garbo IL PHON FUNZIONA? E' QUELLO DI MIA MOGLIE. SE TORNA A CASA E NON LO TROVA, NEL 2026 SI APRE UN ALTRO TIPO DI VARCO.
@end
@script garbo3
say garbo UNA NAVE ALIENA NEL MARE DI CAPO, NEL 2012! E LA SUA MAPPA PORTA AI NEBRODI... LA', NEL BOSCO SONNOLENTO, LA NEBBIA E' PIU' FITTA CHE MAI.
@end
@script garbo4
say garbo NON... NON MI SENTO BENE. MI VEDO LE MANI E NON LE VEDO. SALVATE IL ME DI ALLORA, RAGAZZI. LA CHIAVE CELESTE VI PORTERA' SULLA LORO NAVE.
@end
@script garbo5
say garbo SONO DI NUOVO... INTERO! AVETE SALVATO IL ME DEL 2012. E COMUNQUE DA GIOVANE ERO PROPRIO UN BEL RAGAZZO, VERO?
@end
@script garbo6
say garbo I CINQUE CRISTALLI DEL TEMPO! HANNO APERTO UN VARCO TUTTO LORO, LI' IN BASSO A SINISTRA. NON SO DOVE PORTI. E NON SO SE VOGLIO SAPERLO.
@end
@script garbo_svanito
say garbo SONO... ANCORA... QUI... PIU' O MENO. ANDATE SULLA NAVE, PRESTO!
@end
@script distributore1
say distributore BZZT. BENVENUTI AL DISTRIBUTORE AUTOMATICO DI UNIPA. ACCETTIAMO MONETE. NON RESTITUIAMO IL RESTO DAL 2009.
shop unipa
@end

@script lab_phon
music UNIPA
actor garbo2 garbo 15 3
say garbo SIETE TORNATI! E... CHI SONO QUESTI DUE CHE AVETE IN SPALLA?!
say m SIAMO NOI! CIOE' LORO! CIOE'... SIAMO NOI DA PICCOLI!
say g LO SAI CHE NEL FUTURO MATTIA HA ANCORA LO STESSO TAGLIO DI CAPELLI? CHE TRISTEZZA.
say garbo UN PARADOSSO TEMPORALE CON LE GAMBE CORTE. BENE, BENE. E LA NEBBIA? AVETE DETTO CHE BLOCCA LA STRADA PER IL MOLO?
say M SI', PROF. UN MURO DI NEBBIA SPESSA. NON SI PASSA.
say garbo LA NEBBIA E' ACQUA FREDDA. CI VUOLE ARIA CALDA. E IO HO... QUESTO!
sfx POWER
learn 2
say garbo IL PHON DI MIA MOGLIE, MODIFICATO DA ME: SCIOGLIE IL GHIACCIO, SPAZZA VIA LA NEBBIA E STORDISCE I BRUMANTI. SI', LI CHIAMO COSI'. "BRUMANTI". BELLO, NO?
say garbo IL CERCHIO DI LUCE PUO' DI NUOVO RIPORTARVI AL FARO DEL 2012. ANDATE: IL MOLO VI ASPETTA.
goal TORNA NEL PAESE DEL 2012 (CERCHIO DI LUCE, SPIAGGIA, LIDO) E SPAZZA VIA IL MURO DI NEBBIA A DESTRA COL SOFFIO CALDO (S SCEGLIE, C USA).
hide garbo2
@end

@script faro_arrivo
music BEACH
say B BIP-BIP! (ARRIVO COMPLETATO. ANNO: 2012. LUOGO: IL FARO DI CAPO D'ORLANDO. TEMPERATURA: TROPPO BASSA PER LUGLIO.)
say M CAPO D'ORLANDO... NEL 2012! GUARDA, GIUSEPPE: LE BARCHE, IL FARO... E' TUTTO COME ALLORA!
say G IO DA PICCOLO VENIVO QUI A PESCARE. NON PRENDEVO MAI NIENTE, PERO' MI DIVERTIVO.
say B BIP. (QUEL VARCO DIETRO DI VOI E' NATO CON IL SEGNALE: COLLEGA QUESTO FARO NEL 2012 E LO STESSO FARO NEL 2026. PER ORA E' INSTABILE.)
say B BIP-BIP! (RILEVO GRIDA DI BAMBINI SULLA SPIAGGIA. ANDATE A DESTRA!)
goal SCENDI ALLA SPIAGGIA, A DESTRA DEL FARO: QUALCUNO CHIEDE AIUTO.
@end
@script faro26
say guardiano IL FARO E' SPENTO DA QUANDO E' ARRIVATA LA NEBBIA. LE NAVI NON VEDONO NIENTE... E IO NON MI RICORDO PIU' PERCHE' LO ACCENDEVO.
say guardiano DA QUELLA PARTE C'E' IL PAESE. UNA VOLTA CI SI ARRIVAVA DALLA SPIAGGIA, MA ORA IL MARE E' GHIACCIATO E LA STRADA E' CHIUSA.
@end

@script spiaggia_piccoli
music BATTLE
actor pm piccolo_mattia 16 6
actor pg piccolo_giuseppe 17 6
actor b1 foe:BRUMINO 19 6
actor b2 foe:GHIACCIOLO 20 5
say m VATTENE, MOSTRO DI GELATO! HO UN MARTELLO E NON HO PAURA DI USARLO!
say g E IO HO UNA FIONDA! ...E UN PANINO, SE SERVE.
say M QUEI DUE BAMBINI... GIUSEPPE, MA QUELLO SONO IO!
say G E QUELLO CON LA FIONDA SONO IO! NON MI RICORDAVO DI ESSERE COSI' CORAGGIOSO. NE' COSI' BASSO.
say M FORZA, AIUTIAMOLI!
battle g_kids
hide b1
hide b2
music BEACH
say m GRAZIE, SIGNORI! MA... TU SEI UGUALE A ME! SEI MIO ZIO?
say M SONO... UN TUO PARENTE MOLTO STRETTO. MOLTO, MOLTO STRETTO.
say g E TU HAI I MIEI STESSI OCCHI! E LA MIA STESSA FAME. TI SENTO LO STOMACO DA QUI.
say B BIP-BIP! (ATTENZIONE: NON DITE AI PICCOLI CHI SIETE. RISCHIO DI PARADOSSO. E DI DOMANDE IMBARAZZANTI.)
say m QUEI MOSTRI SONO ARRIVATI CON LA COMETA CHE E' CADUTA IN MARE, VICINO AL MOLO. VENIAMO CON VOI! CI METTIAMO IN SPALLA, COSI' FACCIAMO PRIMA!
say G IN SPALLA? ...VA BENE. MA NIENTE SABBIA NELLE ORECCHIE.
hide pm
hide pg
flag 2
sfx POWER
note I PICCOLI VIAGGIANO CON VOI!|IN BATTAGLIA: C FA ATTACCARE IL PICCOLO MATTIA, S IL PICCOLO GIUSEPPE (IL BLOCCO ROSA SOPRA LA TESTA).|IN DIFESA, QUANDO VEDI LAMPEGGIARE UN PICCOLO, PREMI IL SUO TASTO: SALE SULLA TESTA E COLPISCE COL MARTELLO.
note SULLA MAPPA: L'AZIONE "PICCOLI" (S PER SCEGLIERLA, C PER USARLA) FA SCENDERE I PICCOLI.|DA SOLI PASSANO NEI CUNICOLI, DOVE I GRANDI NON ENTRANO, E COL MARTELLINO AZIONANO LE LEVE.|PER RIUNIRVI: TORNATE DAI GRANDI, OPPURE AZIONE "RIUNITEVI".
say B BIP! (IL CANCELLO A DESTRA SI APRE CON UNA LEVA. LA LEVA E' OLTRE QUEL MURETTO... C'E' UN BUCO PICCOLO PICCOLO.)
goal APRI IL CANCELLO A DESTRA: CON L'AZIONE PICCOLI (S SCEGLIE, C USA) I PICCOLI PASSANO NEL BUCO DEL MURETTO E COLPISCONO LA LEVA. POI IL LIDO E IL PAESE.
music ROOM
@end
@script bimba12
say bimba LA SETTIMANA SCORSA E' CADUTA UNA COMETA IN MARE. DA ALLORA L'ACQUA E' GELATA. MIO PAPA' DICE CHE E' COLPA DEL GOVERNO.
@end
@script nonna12
say nonna BENVENUTI AL LIDO DI NONNA PINA! ...SI', SONO NONNA ANCHE SE HO SOLO CINQUANT'ANNI: HO COMINCIATO PRESTO. GRANITA, ARANCINI, CANNOLI!
shop lido
@end
@script nonna12b
say nonna I GELSI? QUELLO DELLA PIAZZA E' IL PIU' BUONO DEL PAESE. CI FACCIO IL GELATO DA QUANDO ERO RAGAZZA. LO FARO' FINCHE' CAMPO!
shop lido
@end
@script pfra1
say pfra CIAO! IO SONO FRANCESCO, HO OTTO ANNI E MEZZO. STO FACENDO L'ALBUM DEI CALCIATORI E MI MANCANO SEI FIGURINE!
say pfra IL VENTO GELATO MI HA FATTO VOLARE VIA LE BUSTINE. SONO FINITE DAPPERTUTTO... SE LE TROVATE ME LE PORTATE? VI DO UNA COSA BELLISSIMA!
say g SEI FIGURINE? LE TROVIAMO NOI! IO SONO BRAVISSIMO A TROVARE LE COSE. TRANNE I CALZINI.
flag 60
@end
@script pfra2
say pfra NE AVETE TROVATE? NE MANCANO SEI IN TUTTO. NON MOLLATE! FORSE ALCUNE SONO VOLATE... MOLTO LONTANO. ANCHE NEL TEMPO, CHISSA'.
@end
@script pfra3
say pfra TUTTE E SEI! L'ALBUM E' COMPLETO! E' IL GIORNO PIU' BELLO DELLA MIA VITA!
say pfra ECCO: GLI OCCHIALI DA SOLE DI MIO ZIO. LI USAVA SUL PESCHERECCIO. SONO MAGICI: QUANDO LI METTI DIVENTI PIU' VELOCE. CREDO.
give gear:10
say pfra SCRIVO UNA DEDICA NELL'ULTIMA PAGINA: "GRAZIE AI DUE SIGNORI CON I PICCOLI IN SPALLA". COSI' NON ME LO SCORDO MAI!
flag 61
@end
@script pfra4
say pfra QUANDO SARO' GRANDE VOGLIO ANDARE ALL'UNIVERSITA' A PALERMO. COSI' NESSUNO MI DIRA' PIU' CHE SONO PICCOLO.
@end
@script bimbo12
say bimbo MIO NONNO DICE CHE QUEST'ESTATE E' LA PIU' STRANA DI SEMPRE. IO DICO CHE E' LA PIU' BELLA: HO VISTO UN ALIENO!
@end

@script paese_seme
actor pm piccolo_mattia 16 12
actor pg piccolo_giuseppe 17 12
say g ASPETTATE! QUESTO E' IL SEME DI CARRUBO CHE MI HA DATO NONNA PINA. DICE CHE I CARRUBI VIVONO CENT'ANNI!
say m PIANTIAMOLO VICINO AL CANALE! COSI' QUANDO SAREMO GRANDI CI SARA' UN ALBERO ENORME, TUTTO NOSTRO!
move pm 19 5
move pg 20 5
wait 30
sfx LIFE
flag 14
say g ECCO FATTO! CRESCI, ALBERELLO! CRESCI TANTO!
say M (GIUSEPPE... TU TE LO RICORDI, QUESTO ALBERO?)
say G (NO... MA NEL 2026, LI' SUL CANALE, C'E' UN CARRUBO GIGANTE. LO CHIAMANO "L'ALBERO DEI DUE PICCOLI"...)
move pm 16 12
move pg 17 12
hide pm
hide pg
say B BIP-BIP! (ANALISI: LA STRADA A DESTRA, VERSO IL MOLO, E' CHIUSA DA UN MURO DI NEBBIA SOLIDA. SERVE CALORE. MOLTO CALORE.)
say B BIP! (IL PROF. GARBO HA SEMPRE UN PHON NEL LABORATORIO. NEL 2026. TORNIAMO DAL VARCO DEL FARO E POI IN AUTOBUS FINO A UNIPA!)
goal LA NEBBIA BLOCCA LA STRADA PER IL MOLO: SERVE IL PHON DEL PROF. GARBO, NEL 2026. TORNA AL FARO (LIDO, SPIAGGIA, FARO) E ENTRA NEL VARCO VIOLA ACCANTO AL FARO.
@end
@script gelso12
say M UN ALBERO DI GELSO, CARICO DI MORE NERE. BUONISSIME... MA MACCHIANO TUTTO.
@end
@script gelso12b
say M I GELSI NERI PER LA NONNA PINA DEL 2026! NE RACCOGLIAMO UN CESTINO.
sfx LIFE
flag 63
note AVETE RACCOLTO UN CESTINO DI GELSI NERI DEL 2012. NONNA PINA (QUELLA DEL 2026) NE SARA' FELICE.
@end
@script gelso12c
say G NE ABBIAMO GIA' PRESI ABBASTANZA. SE NE MANGIO ANCORA DIVENTO VIOLA.
@end
@script pesc12
say pescatore LA COMETA E' CADUTA LAGGIU', OLTRE IL MOLO. DA ALLORA ESCONO MOSTRI DI NEBBIA E IL MARE GELA. E LA NEBBIA HA CHIUSO LA STRADA!
@end
@script pesc12b
say pescatore LA NAVE ALIENA E' SPENTA E IL MARE E' TORNATO TIEPIDO. STASERA SI PESCA! ...BEH, SI PROVA.
@end
@script cont12
say contadino IL MIO TRATTORE NON PARTE: IL GASOLIO E' GHIACCIATO. A LUGLIO! QUI SUCCEDE QUALCOSA DI GROSSO.
@end
@script cont12b
say contadino DICONO CHE NEI NEBRODI LA GENTE SI ADDORMENTA E NON SI SVEGLIA PIU'. COLPA DI UNA NEBBIA STRANA. STATE ATTENTI.
@end
@script bimba12b
say bimba HO FATTO UN PUPAZZO DI NEVE! A LUGLIO! LO CHIAMO "OLAF DI CAPO". ...NON DITELO A NESSUNO, MI VERGOGNO DEL NOME.
@end
@script cartello_nebrodi
note A SINISTRA: STRADA PER I NEBRODI (CHIUSA PER NEBBIA).
@end
@script cartello_molo
note A DESTRA: IL MOLO.
@end
@script ceppo26
say M QUI NEL 2012 C'ERA UN GELSO CARICO DI MORE. ADESSO E' RIMASTO SOLO IL CEPPO, COPERTO DI NEVE.
@end
@script nonna26
say nonnaV OH... CHE BEI RAGAZZI. MI RICORDATE DUE SIGNORI CHE VENNERO AL MIO LIDO, TANTI ANNI FA. CON DUE BAMBINI IN SPALLA.
say nonnaV SAPETE COSA MI MANCA? IL GELATO DI GELSI NERI. L'ALBERO DELLA PIAZZA E' MORTO DA ANNI. SE SOLO POTESSI ASSAGGIARLO UN'ULTIMA VOLTA...
flag 62
@end
@script nonna26b
say nonnaV I GELSI DI UNA VOLTA... ERANO DOLCISSIMI. QUELL'ALBERO STAVA LI', DOVE ORA C'E' IL CEPPO. NEL 2012 ERA PIENO DI MORE.
@end
@script nonna26c
say nonnaV GELSI NERI?! FRESCHI COME... COME QUELLI DEL 2012! MA COME AVETE FATTO?
say M DICIAMO CHE CONOSCIAMO UNA SCORCIATOIA.
sfx LIFE
say nonnaV ECCO: I GUANTI CHE USAVO PER IMPASTARE. CON QUESTI LE MANI NON SI STANCANO MAI. E QUESTI GELATI PER IL VIAGGIO!
give gear:9
give item:2:3
flag 64
@end
@script nonna26d
say nonnaV IL GELATO DI GELSI... MI SEMBRA DI ESSERE DI NUOVO GIOVANE. GRAZIE, RAGAZZI.
@end
@script pesc26
say pescatore UNA VOLTA QUI SI PESCAVA. ORA IL MARE E' DURO COME IL MARMO. E NESSUNO SE NE STUPISCE... COME SE FOSSE SEMPRE STATO COSI'.
@end
@script cont26
say contadino L'ESTATE? COS'E' L'ESTATE? AH, SI'... QUELLA COSA CON IL SOLE. NON ME LA RICORDO BENE.
@end
@script autista26
say autista L'AUTOBUS PER PALERMO, PER UNIPA! SALITE DA QUESTA PARTE, A SINISTRA.
@end
@script paese26_albero
say m IL NOSTRO CARRUBO! E' DIVENTATO ENORME! I RAMI FANNO UN PONTE SUL CANALE!
say g L'ABBIAMO PIANTATO DIECI MINUTI FA E HA GIA' QUATTORDICI ANNI. LA NATURA E' VELOCISSIMA.
say B BIP. (NON E' LA NATURA. E' IL TEMPO. QUELLO CHE FATE NEL 2012 RESTA NEL 2026.)
goal ATTRAVERSA IL CANALE SUL CARRUBO E VAI TUTTO A SINISTRA: L'AUTOBUS PER UNIPA. POI IL LABORATORIO DEL PROF. GARBO.
@end
@script pescg
say M QUESTO PESCATORE E' CHIUSO IN UN BLOCCO DI GHIACCIO! E' VIVO, MA NON PUO' PARLARE.
say B BIP. (IL GHIACCIO DEI BRUMANTI SI SCIOGLIERA' QUANDO SARA' SCONFITTO CHI LO COMANDA.)
@end
@script pescm
say pescatore BRRR! GRAZIE, RAGAZZI! QUEL GENERALE MI AVEVA CONGELATO PERCHE' GLI AVEVO DETTO CHE AVEVA IL CAPPELLO STORTO.
@end
@script mar12
say marinaio LA COMETA, DICE LA GENTE. MA LE COMETE NON HANNO LE LUCI E LE PORTE. QUELLA LAGGIU' E' UNA NAVE!
@end
@script mar12b
say marinaio UNA NAVE ALIENA AL MIO MOLO. QUANDO LO RACCONTO AL BAR NESSUNO MI CREDERA'. COME QUANDO HO PESCATO IL TONNO DA DUE QUINTALI.
@end

@script molo_boss
music VILLAIN
actor gen foe:GENERALE_GRANDINE 35 11
actor b1 foe:BRUMINO 33 10
say generale ALT! CHI VA LA'? DUE UMANI GRANDI E DUE UMANI PICCOLI! IL PEGGIOR TIPO DI UMANI!
say generale IO SONO IL GENERALE GRANDINE, DELL'ESERCITO DEI BRUMANTI! QUESTA E' LA NOSTRA NAVE ESPLORATRICE, E VOI NON LA TOCCHERETE!
say M CHE CI FATE QUI? PERCHE' STATE CONGELANDO TUTTO?
say generale ORDINI DEL CAPO! IL SILENZIO E IL FREDDO, PER SEMPRE! NIENTE PIU' ESTATE, NIENTE PIU' CICALE, NIENTE PIU' MUSICA DALLE MACCHINE!
say g IO NON VOGLIO UN MONDO SENZA ESTATE! E SENZA GRANITE!
say generale ALLORA SARETE I PRIMI A ESSERE GRANDINATI! ALL'ATTACCO!
battle g_grandine
hide gen
hide b1
music BEACH
sfx THUD
say generale NO... LA MIA GRANDINE... SI SCIOGLIE...
say B BIP-BIP! (LA NAVE E' SPENTA. HO SCARICATO LA SUA MAPPA: IL SEGNALE DEL CAPO VIENE DAI NEBRODI. DAL BOSCO SONNOLENTO.)
actor as andreas 30 9
move as 32 10
say andreas RAGAZZI! FINALMENTE VI TROVO!
say M ANDREA?! ANDREA SAPIENZA? CHE CI FAI NEL 2012?
say andreas IL PROF. GARBO MI HA MANDATO CON LA MACCHINA. DICE CHE VI SERVE UNO CHE SA ORIENTARSI NEI BOSCHI. E IO SUI NEBRODI CI SONO CRESCIUTO!
say g CHI E' QUESTO? E' FORTE? E' GRANDE?
say andreas PIU' GRANDE DI QUANTO PENSI, PICCOLETTO. PIU' DI QUANTO PENSI.
say andreas VI ASPETTO ALL'INGRESSO DEL BOSCO. DALLA PIAZZA, LA STRADA A SINISTRA.
move as 30 9
hide as
flag 15
note SI E' APERTA LA STRADA PER I NEBRODI (DALLA PIAZZA DEL PAESE, A SINISTRA).
goal VAI NEI NEBRODI: DALLA PIAZZA DEL PAESE DEL 2012, LA STRADA A SINISTRA.
@end

@script bosco_arrivo
music DREAM
actor as andreas 22 14
actor papa contadino 18 13
say papa AIUTO! QUALCUNO MI AIUTI! IL MIO PAOLO... IL MIO BAMBINO!
say andreas CALMA, SIGNORE. CHE E' SUCCESSO?
say papa UNA NEBBIA VIOLA L'HA AVVOLTO COME UN BOZZOLO E L'HA PORTATO NEL CUORE DEL BOSCO! E TUTTI QUELLI CHE CI ENTRANO SI ADDORMENTANO!
say g PAOLO? IO CONOSCO UN PAOLO! HA SETTE ANNI E TIRA FORTISSIMO A PALLONE!
say M (PAOLO ZINGALES... DA PICCOLO. GIUSEPPE, DOBBIAMO SALVARLO!)
say andreas IL CUORE DEL BOSCO E' A NORD, OLTRE LO STECCATO. SERVE UN SALTO BELLO ALTO PER SUPERARLO.
say andreas VI ASPETTO DI LA'. IO, NEL FRATTEMPO, ANNUSO UN PO' QUESTA NEBBIA... HA UN ODORE STRANO. SA DI ZUCCHERO FILATO.
say M ANDREA, NON ANNUSARE LA NEBBIA STRANA!
goal IL CUORE DEL BOSCO E' A NORD, OLTRE LO STECCATO: SERVE UN SALTO ALTISSIMO. CERCA NEL BOSCO.
move as 21 1 3
hide as
hide papa
@end
@script dorme1
say contadino ZZZ... NO, MAMMA, ALTRI CINQUE MINUTI... ZZZ...
@end
@script dorme2
say contadina ZZZ... LA PASTA CON LE SARDE... CON IL FINOCCHIETTO... ZZZ...
@end
@script papa_paolo
say contadino IL MIO PAOLO E' NEL CUORE DEL BOSCO... VI PREGO, RIPORTATEMELO!
@end
@script papa_paolo2
say contadino PAOLO E' SALVO! NON SO COME RINGRAZIARVI. ...ANZI, LO SO: NIENTE, PERCHE' SONO UN CONTADINO E NON HO SOLDI. MA VI VOGLIO BENE!
@end
@script venditore_bosco
say venditore MERCE PER VIAGGIATORI ASSONNATI! CAFFE' FORTISSIMO, ROBA CHE TIENE SVEGLIO UN GHIRO!
shop bosco
@end
@script bosco_pallone
sfx LIFE
note IN UN ANGOLO NASCOSTO C'E' UN PALLONE DA CALCIO, TUTTO GRAFFIATO. DEVE ESSERE QUELLO DEL PICCOLO PAOLO!
@end

@script bosco_boss
music VILLAIN
actor mago foe:MAGO_SBADIGLIO 17 3
actor as andreas 13 8
say mago UAAAAH... CHI OSA SVEGLIARMI? IO SONO IL MAGO SBADIGLIO, IL BRUMANTE CHE FA DORMIRE IL MONDO.
say M LIBERA SUBITO IL BAMBINO!
say mago IL PICCOLO PAOLO? DORME COSI' BENE NEL SUO BOZZOLO... COME DORMIRA' TUTTA LA SICILIA, QUANDO IL CAPO AVRA' FINITO. NIENTE PIU' RUMORE. MAI PIU'.
say andreas EHI, RAGAZZI... QUESTA NEBBIA SA DAVVERO DI ZUCCHERO FILATO... *SNIFF*
say mago CONTRO DI ME, ALLORA! VI FARO' DORMIRE COME GHIRI!
battle g_sbadiglio
music VILLAIN
say mago UAAH... NON CE LA FACCIO... A RESTARE SVEGLIO... MA VI LASCIO UN REGALO: LA NEBBIA GONFIANTE!
sfx ROAR
shake 30
hide mago
say andreas *SNIFF*... OH NO. MI SENTO... GONFIO. MOLTO GONFIO. MOLTO, MOLTO, MOLTO...
sfx POWER
shake 60
hide as
actor ag andrea_gigante 13 7
say g ANDREA E' DIVENTATO ENORME! E' ALTO COME UNA CASA! COME DUE CASE!
say andreas COSA... CHI... DOVE SONO? MI GIRA LA TESTA... HO UN PO' DI FAME...
say M ANDREA, CALMO! RESPIRA! ...ANZI, NO, NON RESPIRARE!
say andreas UUUUH... *INSPIRA*
sfx SPIN
shake 40
hide ag
page ANDREA GIGANTE HA INSPIRATO TUTTO:|LA NEBBIA, LE FOGLIE, DUE FUNGHI...|E ANCHE VOI.
warp corpo_polmoni 3 7
music BODY
say B BIP-BIP! (POSIZIONE: L'INTERNO DI ANDREA SAPIENZA. PRECISAMENTE: I POLMONI. ODORE: ZUCCHERO FILATO.)
say g SIAMO DENTRO ANDREA! CHE SCHIFO! CHE FIGATA! CHE SCHIFO!
say m E' TUTTO ROSA E MORBIDO. COME UN CANNOLO GIGANTE.
say B BIP. (ANDREA FUORI E' CONFUSO E NON SI MUOVE. SE RAGGIUNGIAMO IL SUO CERVELLO, POSSIAMO AIUTARLO DA DENTRO. IL CERVELLO E' A DESTRA, OLTRE I NERVI.)
goal RAGGIUNGI IL CERVELLO DI ANDREA (A DESTRA) E COLPISCI COL MARTELLO I TRE NERVI: OGNUNO APRE LA STANZA DEL PROSSIMO.
@end
@script ppaolo1
say paolo GRAZIE! ERO NEL BOZZOLO E SOGNAVO DI SEGNARE ALLA FINALE DEI MONDIALI. STAVO PER TIRARE IL RIGORE!
say paolo PERO' HO PERSO IL MIO PALLONE NEL BOSCO... E' IN UN POSTO STRETTO STRETTO, DOVE I GRANDI NON PASSANO. ME LO RIPORTATE?
flag 65
@end
@script ppaolo2
say paolo IL MIO PALLONE E' NEL BOSCO, IN UN ANGOLO CHIUSO DAGLI ALBERI. CI SI ENTRA SOLO DA UN BUCO PICCOLO.
@end
@script ppaolo3
say paolo IL MIO PALLONE! LO SAPEVO CHE LO AVRESTE TROVATO! ECCO, PRENDETE LE MIE SCARPE DA CALCETTO DI RISERVA. CON QUESTE SI CORRE COME IL VENTO!
give gear:7
flag 67
@end
@script ppaolo4
say paolo DA GRANDE VOGLIO FARE IL CALCIATORE. O L'INGEGNERE. O TUTTE E DUE: L'INGEGNERE CHE TIRA I RIGORI.
@end

@script globulo1
say globulo SONO UN GLOBULO ROSSO! PORTO L'OSSIGENO! VOI SIETE... VIRUS? NO, AVETE TROPPE GAMBE.
say globulo IL CERVELLO? SEMPRE DRITTO, OLTRE IL NODO DI SANGUE (UN COLPO DI MARTELLO E PASSATE) E IL RUSCELLO.
@end
@script cervello_cammina
music BODY
sfx POWER
say B BIP-BIP! (TRE NERVI ATTIVATI. COLLEGAMENTO CON LE GAMBE: STABILITO.)
say M ANDREA! CI SENTI? SIAMO NOI, DENTRO LA TUA TESTA!
say andreas (UNA VOCE NELLA MIA TESTA... SARA' LA COSCIENZA. NON LE HO MAI DATO RETTA. MA FORSE E' IL CASO DI COMINCIARE.)
say B BIP! (DA QUI POSSIAMO GUIDARE ANDREA. AL "POSTO DI GUIDA" SI VA FUORI. FUORI, CON S SI TORNA QUI DENTRO.)
flag 3
note ANDREA GIGANTE CAMMINA! FUORI LO GUIDI CON LE FRECCE.|PIU' AVANTI: A PER I PUGNI, B PER IL FUOCO (QUANDO LI AVRETE SBLOCCATI DA DENTRO).|S: TORNA DENTRO ANDREA.
goal GUIDA ANDREA GIGANTE VERSO DESTRA.
warp gigante_bosco 6 11
music GIANTW
@end
@script guida_npc
say neurone SONO UN NEURONE! IL MIO LAVORO E' PENSARE. DI SOLITO PENSO AL PRANZO. VOLETE USCIRE A GUIDARE ANDREA?
outside
@end
@script gigante_braccia
say andreas UN MURO DI MASSI! SE RIUSCISSI A MUOVERE LE BRACCIA... MA SONO COME ADDORMENTATE.
say B BIP-BIP! (I NERVI DEL BRACCIO SONO INTORPIDITI DALLA NEBBIA. TORNATE DENTRO, CON S, E ANDATE NEL BRACCIO: E' A DESTRA DEL CERVELLO.)
goal S: TORNA DENTRO ANDREA E VAI NEL BRACCIO (A DESTRA DEL CERVELLO). LA LEVA DEL CANCELLO E' DOVE ARRIVANO SOLO I PICCOLI.
@end
@script braccio_pugno
sfx POWER
say B BIP-BIP! (NERVO DEL BRACCIO RIATTIVATO! ANDREA PUO' DARE PUGNI: FUORI, PREMI A.)
flag 4
say g FORZA ANDREA! SPACCA TUTTO! ...TRANNE NOI, CHE SIAMO DENTRO.
goal SPACCA I MASSI CON I PUGNI (A) E VAI AVANTI VERSO DESTRA.
outside
@end
@script gigante_ghiaccio
say andreas UN MURO DI GHIACCIO! I PUGNI RIMBALZANO... SERVIREBBE IL FUOCO. IL FUOCO DEL MIO TOTEM...
say G IL TOTEM? QUELLO CHE ANDREA PORTA SEMPRE CON SE'?
say B BIP. (ANDREA L'HA... INGOIATO QUANDO E' DIVENTATO GIGANTE. E' NELLO STOMACO. TORNATE DENTRO: LO STOMACO E' SOTTO IL CERVELLO.)
goal S: TORNA DENTRO E SCENDI NELLO STOMACO (L'USCITA IN BASSO NEL CERVELLO). IL TOTEM E' SULL'ISOLA IN MEZZO ALL'ACIDO.
@end
@script stomaco_boss
music VILLAIN
actor re foe:RE_DEI_GERMI 19 7
say re_germi AH-AH! SONO IL RE DEI GERMI! QUESTO STOMACO E' IL MIO REGNO E QUESTO TOTEM E' IL MIO TRONO!
say M QUEL TOTEM E' DI ANDREA! RIDALLO!
say re_germi MAI! E' CALDO, E' COMODO, E' IL TRONO PIU' BELLO CHE ABBIA MAI AVUTO. DI SOLITO MI SIEDO SU UNA LENTICCHIA.
battle g_germi
hide re
music BODY
sfx POWER
say B BIP-BIP! (IL TOTEM SI E' RIACCESO! ANDREA PUO' SPUTARE FUOCO: FUORI, PREMI B.)
flag 5
say andreas (CHE BRUCIORE DI STOMACO... MA E' UN BRUCIORE BUONO. MI SENTO PIENO DI ENERGIA!)
goal SCIOGLI IL MURO DI GHIACCIO COL FUOCO (B) E RAGGIUNGI LA TRIVELLA, A DESTRA.
outside
@end
@script gigante_trivella
music GIANT
say andreas QUELLA MACCHINA... STA BUCANDO LA MONTAGNA E SPARA NEBBIA! E' DA LI' CHE VIENE TUTTO!
say B BIP-BIP! (TRIVELLA BRUMANTE! BATTAGLIA GIGANTE: A PER ATTACCARE. IN DIFESA, A PER IL PUGNO E B PER ABBASSARTI.)
battle g_trivella
music DREAM
sfx THUD
say andreas L'HO RIDOTTA A UN CAVATAPPI! ...EH? MI SENTO... SGONFIARE...
page LA NEBBIA GONFIANTE SE NE VA...|ANDREA TORNA DELLA SUA MISURA|E VOI TORNATE ALL'ARIA APERTA.
flag 27
warp bosco_cuore12 17 8
music DREAM
actor as andreas 15 8
say andreas EHI... SIETE USCITI. DA DOVE SIETE USCITI? ...NO, NON VOGLIO SAPERLO.
say paolo DOVE SONO? HO SOGNATO UN GIGANTE CHE PICCHIAVA UNA TRIVELLA!
say g PAOLO! SEI LIBERO! IO SONO GIUSEPPE, LUI E' MATTIA. TI PIACE IL PALLONE? A NOI SI'!
say andreas LA TRIVELLA VENIVA DAI BRUMANTI DELL'ETNA. HANNO UNA BASE SUL VULCANO: VOGLIONO SPEGNERE IL CALORE DELLA SICILIA!
say andreas IO HO CONSERVATO UN PO' DI QUELLA NEBBIA GONFIANTE IN UN BARATTOLO. NON SI SA MAI. ANDIAMO ALL'ETNA: LA STRADA E' A NORD.
say B BIP. (TENERE NEBBIA MAGICA IN UN BARATTOLO DI MARMELLATA: PESSIMA IDEA. MA FORSE UTILE.)
goal VAI ALL'ETNA: LA STRADA E' A NORD, OLTRE IL CUORE DEL BOSCO.
hide as
@end

@script etna_arrivo
music MOUNT
actor as andreas 22 15
say andreas IL MONTE FUMOSO! L'ETNA! GUARDATE: LASSU', VICINO AL CRATERE, CI SONO LE TORRI DEI BRUMANTI.
say G E IN MEZZO C'E' UN FIUME DI LAVA. A MENO CHE QUALCUNO NON SAPPIA NUOTARE NELLA LAVA, NON SI PASSA.
say B BIP-BIP! (RILEVO UN VARCO TEMPORALE A DESTRA. PORTA ALLO STESSO POSTO, NEL 2026. NEL 2026 I BRUMANTI HANNO GIA' CONGELATO IL VULCANO.)
say M SE LA LAVA NEL 2026 E' GHIACCIATA... CI SI CAMMINA SOPRA!
say andreas IO VI ASPETTO AL CRATERE. CONOSCO UNA SCORCIATOIA... CHE PURTROPPO E' SOLO PER UNO.
goal PRENDI IL VARCO A DESTRA: NEL 2026 LA LAVA E' GHIACCIATA. LI' SCIOGLI IL MURO DI GHIACCIO E PRENDI IL VARCO IN ALTO, CHE PORTA AL CRATERE DEL 2012.
hide as
@end
@script vulc12
say vulcanologo STRANO, STRANISSIMO. LA TEMPERATURA DEL VULCANO SCENDE OGNI GIORNO. SE CONTINUA COSI', TRA QUALCHE ANNO L'ETNA SARA' UN GHIACCIOLO.
@end
@script vulc26
say vulcanologo_vecchio L'ETNA SPENTA DA QUATTORDICI ANNI... IO STUDIAVO IL VULCANO, ORA STUDIO LA NEVE. NON E' LA STESSA COSA.
say vulcanologo_vecchio SE QUALCUNO, NEL PASSATO, AVESSE FERMATO QUELLE TRIVELLE... MA E' INUTILE PENSARCI, NO?
@end

@script cratere_boss
music VILLAIN
actor nev foe:CAPITANO_NEVISCHIO 18 5
actor s1 foe:SOLDATO_BRUMANTE 16 6
say nevischio AHOY, TERRESTRI! IO SONO IL CAPITANO NEVISCHIO, PIRATA DEL GELO E COMANDANTE DELLE TRIVELLE!
say nevischio IL GENERALE GRANDINE? IL MAGO SBADIGLIO? DILETTANTI! IO HO GIA' QUASI CONGELATO IL CUORE DELLA MONTAGNA!
say m HAI UNA BENDA SULL'OCCHIO! SEI UN PIRATA VERO!
say nevischio SI', PICCOLETTO. E' UNA BENDA DI GHIACCIO. MI FA MALE L'OCCHIO DAL FREDDO, MA FA MOLTO PIRATA.
battle g_nevischio
hide nev
hide s1
sfx ROAR
shake 60
say nevischio AH-AH... AVETE VINTO... MA IL MIO GOLEM DI BRINA... SI E' GIA' SVEGLIATO!
say G LA MONTAGNA TREMA! C'E' UNA COSA ENORME CHE SALE DAL CRATERE!
actor as andreas 14 9
say andreas E' IL MOMENTO DEL BARATTOLO! RAGAZZI, ENTRATE NELLA MIA TASCA... ANZI, NO, NELLA MIA BOCCA. E' PIU' SICURO, FIDATEVI.
say M CHE SCHIFO.
say G LO RIFAREI.
sfx POWER
shake 40
hide as
page ANDREA APRE IL BARATTOLO DI NEBBIA GONFIANTE...|E CRESCE, CRESCE, CRESCE.
warp gigante_etna 4 9
music GIANTW
note ANDREA GIGANTE! A: PUGNO (I MASSI), B: FUOCO (IL GHIACCIO).
goal PUGNI SUI MASSI, FUOCO SUL GHIACCIO: RAGGIUNGI IL GOLEM, A DESTRA.
@end
@script gigante_golem
music GIANT
say andreas UN GOLEM FATTO DI NEVE E BRINA! BENE: IO SONO FATTO DI ARANCINI E DETERMINAZIONE!
battle g_golem
music VILLAIN
sfx THUD
page IL GOLEM DI BRINA SI SCIOGLIE NELLA LAVA.|ANDREA TORNA PICCOLO.|E SUL BORDO DEL CRATERE... QUALCUNO APPLAUDE.
warp etna_cratere12 18 10
actor as andreas 15 10
actor pm piccolo_mattia 19 11
actor pg piccolo_giuseppe 20 11
actor rumore rumore 18 4
say R BRAVI. BRAVISSIMI. CLAP. CLAP. CLAP.
say M IL DOTT. RUMORE?! E' VIVO! NON ERA STATO RAPITO?
say R RAPITO? IO? AH-AH. NO, CARO MATTIA. I BRUMANTI NON RAPISCONO NESSUNO. I BRUMANTI... OBBEDISCONO. A ME.
sfx ROAR
shake 30
say R VEDETE QUESTO? E' IL CRISTALLO DEL SILENZIO. CON LUI COMANDO LA REGINA BRUMA, E LA REGINA COMANDA TUTTO IL SUO POPOLO.
say G MA... PERCHE'? PERCHE' VUOLE CONGELARE LA SICILIA?
say R PERCHE' ODIO IL RUMORE! LE CICALE! I MOTORINI! LE FESTE IN PIAZZA! I CLACSON! LA GENTE CHE PARLA AL TELEFONO SUL TRENO!
say R CON IL FREDDO E LA NEBBIA, TUTTO TACE. LA GENTE RESTA A CASA. DORME. DIMENTICA L'ESTATE. E FINALMENTE... SILENZIO.
say andreas E' IL PIANO PIU' TRISTE CHE ABBIA MAI SENTITO. E IO HO SENTITO IL PIANO DI STUDI DI INGEGNERIA.
say R E NON E' FINITA. SAPETE DOV'E' IL GIOVANE GARBO, IL GARBO DEL 2012? E' SULLA MIA NAVE. SENZA DI LUI, LA MACCHINA DEL TEMPO NON VERRA' MAI INVENTATA.
say R E NESSUNO POTRA' PIU' VENIRE A DISTURBARMI. ...ANZI, VISTO CHE CI SONO, PRENDO ANCHE QUESTI DUE.
sfx SPIN
move pm 18 5 4
move pg 18 5 4
wait 20
hide pm
hide pg
unflag 2
flag 34
say m AIUTO! MATTIAAAA!
say g GIUSEPPEEE! IL MIO PANINO!
say R SENZA I PICCOLI MATTIA E GIUSEPPE, I GRANDI MATTIA E GIUSEPPE... NON ESISTERANNO PIU'. TIC, TAC. ADDIO.
sfx THUD
hide rumore
music SAD
say M GIUSEPPE... MI VEDO LE MANI UN PO' TRASPARENTI.
say G ANCH'IO. E HO PURE FAME. PER LA PRIMA VOLTA NELLA MIA VITA, LA FAME E' L'ULTIMO DEI MIEI PROBLEMI.
say B BIP... BIP-BIP. (TRASMISSIONE DAL 2026: IL PROF. GARBO STA SVANENDO. DOBBIAMO TORNARE SUBITO AL LABORATORIO!)
say andreas ANDATE. IO RESTO QUI A CONTROLLARE CHE IL VULCANO SI RIACCENDA. E... RIPORTATECI I PICCOLI.
hide as
timewarp lab26 14 7
@end

@script lab_fading
music SAD
say garbo RAGAZZI... SIETE QUI. VI VEDO... VI VEDO POCO. O SONO IO CHE MI VEDO POCO?
say M PROF! IL DOTT. RUMORE E' IL CATTIVO! HA RAPITO IL LEI DEL 2012... E I NOI DEL 2012!
say garbo RUMORE... ME LO SENTIVO. NON RIDEVA MAI ALLE MIE BATTUTE. E LE MIE BATTUTE SONO BELLISSIME.
say garbo ASCOLTATE. QUESTA E' LA CHIAVE CELESTE. NEL 2012, DOPO IL SEGNALE, HO REGISTRATO LA POSIZIONE DELLA LORO NAVE MADRE: E' SOPRA IL MARE DI CAPO, NASCOSTA NELLE NUVOLE.
sfx POWER
flag 35
say garbo HO APERTO UN CERCHIO AZZURRO LI' IN BASSO A DESTRA, PER TERRA. VI PORTERA' A BORDO. SALVATE I PICCOLI. SALVATE IL ME GIOVANE. E SALVATE... L'ESTATE.
say B BIP. (ANCHE IO SONO PREOCCUPATO. PERO' VOLO LO STESSO.)
goal IL CERCHIO AZZURRO PER TERRA, IN BASSO A DESTRA NEL LABORATORIO, PORTA SULLA NAVE MADRE.
@end

@script nave_arrivo
music ALIEN
say B BIP-BIP! (SIAMO A BORDO DELLA NAVE MADRE DEI BRUMANTI. TEMPERATURA: MENO VENTI. MORALE: BASSO.)
say G SENZA I PICCOLI IN SPALLA MI SENTO LEGGERO... E TRISTE. NON PENSAVO CHE MI SAREBBERO MANCATI COSI'.
say M LI RITROVIAMO, GIUSEPPE. LORO NON CI MOLLEREBBERO MAI. CIOE'... NOI NON CI MOLLEREMMO MAI.
say B BIP. (IN BATTAGLIA SARETE SOLO IN DUE. ATTENZIONE: I SOLDATI DELLA NAVE SONO I PIU' FORTI CHE ABBIAMO INCONTRATO.)
goal TROVA LE CELLE, A DESTRA: SCIOGLI IL GHIACCIO E SPAZZA VIA LA NEBBIA COL SOFFIO CALDO.
@end
@script prigione_piccoli
music BEACH
say m MATTIA! LO SAPEVO CHE SARESTI VENUTO!
say g GIUSEPPE! HAI PORTATO DA MANGIARE? QUI DENTRO DANNO SOLO GHIACCIOLI. SENZA GUSTO.
say G (CHE BELLO RIVEDERLI... MI SENTO DI NUOVO INTERO. ANCHE LE MANI.)
say m IL CATTIVO HA CHIUSO UN SIGNORE CON GLI OCCHIALI NELLA CELLA ACCANTO. NON FA ALTRO CHE PARLARE DI UN CERTO "FOURIER".
say g E CI SONO I TUBI DELL'ARIA! SONO PICCOLI PICCOLI: CI PASSIAMO SOLO NOI. LE LEVE SONO LI' DENTRO!
goal I PICCOLI NEI TUBI DELL'ARIA (A DESTRA, IN ALTO): LA LEVA APRE LA CELLA DEL GIOVANE GARBO. POI RIUNITEVI ED ENTRATE NELLA SUA CELLA, QUELLA IN MEZZO.
flag 2
sfx POWER
music ALIEN
@end
@script prigione_garbo
actor gg garbo_giovane 17 3
say garbo_giovane FINALMENTE QUALCUNO! IO SONO GIOVANNI GARBO, RICERCATORE DI UNIPA. STAVO STUDIANDO UN SEGNALE STRANISSIMO QUANDO MI HANNO RAPITO.
say M PROF... CIOE', DOTTOR GARBO! LEI DEVE TORNARE A CASA. UN GIORNO INVENTERA' UNA COSA IMPORTANTISSIMA.
say garbo_giovane IO? DAVVERO? IO NON RIESCO NEMMENO A FAR FUNZIONARE LA STAMPANTE DEL DIPARTIMENTO.
say g LA STAMPANTE NON FUNZIONA NEMMENO NEL 2026. CERTE COSE NON CAMBIANO.
say garbo_giovane AVETE DETTO... 2026? INTERESSANTE. MOLTO INTERESSANTE. MI SA CHE APPENA TORNO MI METTO A STUDIARE FOURIER... E IL TEMPO.
say garbo_giovane IL CATTIVO E' SUL PONTE DI COMANDO, CON LA REGINA. LEI HA UN CRISTALLO ROSSO SULLA FRONTE: E' QUELLO CHE LA COMANDA. ROMPETELO!
hide gg
flag 41
say B BIP-BIP! (TRASMISSIONE DAL 2026: IL PROF. GARBO HA SMESSO DI SVANIRE! HA DETTO: "ERO UN BEL RAGAZZO, EH?")
goal IL PONTE DI COMANDO E' A DESTRA, OLTRE LE CELLE.
@end
@script garbo_cella
say garbo_giovane EHI, VOI! SONO CHIUSO QUI DENTRO! LA LEVA DELLA MIA CELLA E' NEI TUBI DELL'ARIA, LASSU' A DESTRA. CI PASSA SOLO QUALCUNO MOLTO PICCOLO...
@end
@script piccoli_cella
say m MATTIA! GIUSEPPE! SIAMO QUI! C'E' UNA LEVA NEL CORRIDOIO, LI' FUORI: UNA MARTELLATA E LA PORTA SI APRE!
@end
@script celle_pesc
say pescatore SIETE QUELLI DEL MOLO! GRAZIE! QUESTI ALIENI MI HANNO PRESO PERCHE' CANTAVO SOTTO LA DOCCIA. SONO PERMALOSI COL RUMORE.
@end
@script celle_bimba
say bimba GRAZIE PER AVERCI APERTO! HO VISTO LA REGINA DEI BRUMANTI. NON E' CATTIVA, SECONDO ME. AVEVA GLI OCCHI TRISTI... E UN CRISTALLO ROSSO CHE LE FACEVA MALE.
@end
@script mercante
say brumante PSST. IO SONO UN BRUMANTE... BUONO. NON MI PIACE IL DOTT. RUMORE. VENDO ROBA. VI FACCIO LO SCONTO DEL NEMICO DEL MIO NEMICO.
shop nave
@end

@script ponte_regina
music VILLAIN
actor reg foe:REGINA_BRUMA 17 3
say regina CHI... CHI SIETE? ANDATE VIA... IL CRISTALLO... NON VUOLE VISITE...
say M REGINA! IL CRISTALLO DEL SILENZIO TI CONTROLLA! LASCIA CHE TI AIUTIAMO!
say regina AIUTARE... NO... IO DEVO... DIFENDERE... IL SILENZIO! IL CRISTALLO... ORDINA!
music VBOSS
battle g_regina
music ALIEN
sfx BREAK
shake 30
say regina IL CRISTALLO... SI E' ROTTO. LA TESTA... NON MI FA PIU' MALE. VEDO DI NUOVO.
say regina VI DEVO DELLE SCUSE. IL MIO POPOLO VIENE DA UN PIANETA CHE STA MORENDO DI FREDDO. CERCAVAMO UNA NUOVA CASA, UN POSTO CALDO.
say regina IL DOTT. RUMORE CI HA TROVATO CON IL SUO SEGNALE. CI HA PROMESSO UNA CASA, IN CAMBIO DEL NOSTRO AIUTO. POI MI HA MESSO IL CRISTALLO... E NON HO PIU' SCELTO NIENTE.
say G UN PIANETA FREDDO... E LUI VI HA FATTO CONGELARE LA TERRA. CHE CATTIVERIA.
say regina RUMORE E' A PALERMO, NEL 2012, NELL'UNIVERSITA'. HA COSTRUITO IL TRASMETTITORE DEL SILENZIO: QUANDO SARA' ACCESO, IL FREDDO NON FINIRA' MAI PIU'.
say regina HA RIEMPITO UNIPA DI MOSTRI E HA FATTO SORGERE UN CASTELLO DI NEBBIA. VI APRO UN VARCO. E' L'UNICA COSA CHE POSSO FARE.
say m GRAZIE, REGINA! QUANDO E' FINITO TUTTO, VIENI A PRENDERE UNA GRANITA? COSI' TI SCALDI!
say regina UNA... GRANITA? E' CALDA?
say g ...ECCO, NO. MA E' BUONISSIMA.
flag 42
page VERSO L'ULTIMA BATTAGLIA:|UNIPA, 2012.
timewarp cortile12 18 12
@end

@script ghiaccio12
say M E' UNO STUDENTE DEL 2012... CHIUSO NEL GHIACCIO. COME TUTTA UNIPA.
@end
@script cortile12_arrivo
music DARK
say G E' IL CORTILE DI UNIPA... MA E' TUTTO BUIO. E' PIENO DI MOSTRI. E' COME UN INCUBO DOPO UN ESAME ANDATO MALE.
say m QUESTA E' L'UNIVERSITA'? E' BRUTTISSIMA! IO DA GRANDE NON CI VENGO!
say M (TRANQUILLO, PICCOLO. DI SOLITO E' PIU' ALLEGRA. UN PO'.)
sfx ROAR
shake 60
say B BIP-BIP-BIP! (ENERGIA ENORME DAL CENTRO DEL CORTILE! UNA COSTRUZIONE DI NEBBIA STA... CRESCENDO!)
actor as andreas 15 12
say andreas RAGAZZI! SONO ARRIVATO DALL'ETNA CON LA REGINA. E HO ANCORA UN FONDO DI BARATTOLO.
say andreas QUEL CASTELLO DI NEBBIA E' GROSSO. ANCHE IO, TRA POCO. ENTRATE!
sfx POWER
shake 40
hide as
warp gigante_unipa 4 9
music GIANTW
goal ABBATTI IL CASTELLO DI NEBBIA: PUGNI SUI MASSI, FUOCO SUL GHIACCIO, VERSO DESTRA.
@end
@script gigante_castello
music GIANT
say andreas IL CASTELLO DI NEBBIA HA LE TORRI CHE SPARANO GHIACCIO. NIENTE PAURA: HO PRANZATO CON SEI ARANCINI. SONO CARICO.
battle g_castello
sfx THUD
shake 40
music DARK
page IL CASTELLO DI NEBBIA CROLLA.|DIETRO DI LUI, LA PORTA DELLA FACOLTA' E' DI NUOVO APERTA.
warp cortile12 18 10
actor as andreas 16 10
say andreas EH... SONO DI NUOVO PICCOLO. E IL BARATTOLO E' VUOTO. ORA TOCCA A VOI.
say andreas RUMORE E' DENTRO, NEL MAGAZZINO IN FONDO AI CORRIDOI. DOVE, NEL 2026, CI SARA' IL LABORATORIO DI GARBO.
goal ENTRA NELLA FACOLTA' (LA PORTA IN ALTO NEL CORTILE) E RAGGIUNGI IL MAGAZZINO IN FONDO AI CORRIDOI.
hide as
@end

@script finale
music VILLAIN
actor rumore rumore 14 3
say R GUARDA CHI SI RIVEDE. I DUE RUMOROSI. CON I DUE RUMOROSI PICCOLI. E UN DRONE CHE FA BIP.
say B BIP. (IO FACCIO BIP QUANTO MI PARE.)
say R IL TRASMETTITORE DEL SILENZIO E' QUASI CARICO. TRA POCO IL FREDDO COPRIRA' TUTTO: OGNI ESTATE, OGNI FESTA, OGNI RISATA.
say M DOTTORE, IL RUMORE NON E' SOLO FASTIDIO. E' LA GENTE CHE VIVE! LE CICALE, LE FESTE, I BAMBINI CHE GIOCANO A PALLONE...
say g E IL MERCATO! LA GENTE CHE URLA "PANI CA' MEUSA"! E' BELLISSIMO!
say R E' INSOPPORTABILE! ...MA NON IMPORTA. SE NON VOLETE ESSERE SILENZIOSI CON LE BUONE... LO SARETE CON LE CATTIVE.
battle g_rumore
music FINAL
sfx ROAR
shake 80
say R NO... NO! NON FINIRA' COSI'! IL CRISTALLO... IL TRASMETTITORE... DIVENTEREMO UNA COSA SOLA!
say R IO SONO... IL RUMORE BIANCO! IL SUONO DI TUTTI I SUONI, CHE COPRE OGNI ALTRO SUONO! SSSHHHHHHHHHH!
say G E' DIVENTATO... UN TELEVISORE NON SINTONIZZATO GIGANTE!
say M TUTTI INSIEME, ADESSO! GRANDI E PICCOLI! PER L'ESTATE!
say m PER L'ESTATE!
say g PER LE GRANITE!
battle g_bianco
music ENDING
sfx THUD
page IL RUMORE BIANCO SI SPEGNE...|E NEL SILENZIO, PER UN ATTIMO,|SI SENTE UNA CICALA.
say R ...CHE... CHE COS'E' QUESTO SUONO?
say m E' UNA CICALA. VUOL DIRE CHE E' ESTATE.
say R E'... ABBASTANZA BELLO. NON DITELO A NESSUNO.
page IL TRASMETTITORE E' DISTRUTTO.|LA REGINA BRUMA PORTA IL SUO POPOLO VERSO UN PIANETA CALDO,|CHE IL GIOVANE GARBO HA TROVATO CON I SUOI CALCOLI.
page IL DOTT. RUMORE VA IN UN POSTO MOLTO TRANQUILLO:|LA BIBLIOTECA. A RIORDINARE I LIBRI. PER SEMPRE.
page I PICCOLI MATTIA E GIUSEPPE TORNANO A CAPO D'ORLANDO.|DA GRANDI RICORDERANNO SOLO "UN'ESTATE STRANA"...|E UN CARRUBO PIANTATO VICINO AL CANALE.
page PALERMO, 2026.|NEL CORTILE DI UNIPA SPLENDE IL SOLE.|E' LUGLIO, FA CALDO, E C'E' UN BUFFET.
say G IL BUFFET! FINALMENTE! ...MATTIA, PERCHE' PIANGI?
say M NIENTE. MI MANCANO UN PO' I PICCOLI. TI RICORDI COME CORRERE SUI NEBRODI CON QUEI DUE IN SPALLA?
say G ...SI'. E SAI UNA COSA? IO ME LO RICORDO ANCHE DA PICCOLO. ADESSO ME LO RICORDO.
say B BIP. (ANCH'IO.)
goal IL VARCO NEL CORTILE DEL 2012 TI RIPORTA NEL 2026: FINISCI LE MISSIONI E CERCA I CINQUE CRISTALLI DEL TEMPO.
flag 52
ending
@end

@script segreto_boss
music BOSS
actor gua foe:GUARDIANO_DEL_TEMPO 20 7
say guardiano_tempo CHI HA RACCOLTO I CINQUE CRISTALLI? CHI OSA ENTRARE NEL CUORE DEL TEMPO?
say M NOI! CIOE'... PASSAVAMO DI QUI.
say guardiano_tempo IO SONO IL GUARDIANO DEL TEMPO. CUSTODISCO OGNI SECONDO DAL PRIMO ALL'ULTIMO. E VOI SIETE IN RITARDO DI QUATTORDICI ANNI.
say g ANCHE BIP DICE SEMPRE CHE SIAMO IN RITARDO!
say guardiano_tempo DIMOSTRATEMI CHE IL VOSTRO TEMPO VALE QUALCOSA!
battle g_guardiano
hide gua
sfx LIFE
say guardiano_tempo ...BEN FATTO. IL TEMPO E' FATTO DI MOMENTI COME QUESTO. PRENDETE L'ARMATURA DEL PALADINO: RESISTE PERSINO AI SECOLI.
give gear:4
flag 69
@end
"""

# =====================================================================================================================
# checks and output
# =====================================================================================================================
def parse_ents(r):
    return [line.split() for line in r.ents]


def opts_of(p):
    return {o.split('=')[0]: o.split('=')[1] for o in p if '=' in o and not o.startswith('alt=')}


def ent_on(p, flags):
    o = opts_of(p)
    if 'need' in o and int(o['need']) not in flags:
        return False
    if 'gone' in o and int(o['gone']) in flags:
        return False
    return True


def grid_with_swaps(r, flags):
    g = [row[:] for row in r.g]
    for (f, x, y, tiles) in r.swaps:
        fs = str(f)
        on = (int(fs[1:]) not in flags) if fs.startswith("!") else (int(fs) in flags)
        if not on:
            continue
        xx, yy = x, y
        for c in tiles:
            if c == '/':
                yy += 1
                xx = x
                continue
            if c != '+':
                g[yy][xx] = c
            xx += 1
    return g


def ent_solid_tiles(r, flags):
    s = set()
    for p in parse_ents(r):
        k = p[0]
        if k in ("@mod", "@swap"):
            continue
        x, y = int(p[1]), int(p[2])
        if not ent_on(p, flags):
            continue
        if k in ("@npc", "@shop", "@chest", "@lever", "@target") or k == "@decor" and "flat" not in p:
            s.add((x, y))
        if k == "@gate" and int(p[3]) not in flags:
            s.add((x, y))
    return s


def walkable(r, g, x, y, ab, solid_e, kids=False):
    if not (0 <= x < r.w and 0 <= y < r.h):
        return False
    c = g[y][x]
    if (x, y) in solid_e:
        return False
    if r.giant:
        if c in "_Fb":
            return True
        if c in "rR" and 'punch' in ab:
            return True
        if c in "in" and 'fire' in ab:
            return True
        return c not in SOLID
    if c == 'u':
        return kids
    if c == 'r' and 'hammer' in ab and not kids:
        return True
    if c in "in" and 'blow' in ab and not kids:
        return True
    return c not in SOLID and c != '_' and c != 'F'


def reach(r, ab, flags, starts=None, kids=False):
    g = grid_with_swaps(r, flags)
    solid_e = ent_solid_tiles(r, flags)

    def ok(x, y):
        if not walkable(r, g, x, y, ab, solid_e, kids):
            return False
        if r.giant:  # Andrea Gigante is two tiles wide
            return walkable(r, g, x - 1, y, ab, solid_e) or walkable(r, g, x + 1, y, ab, solid_e)
        return True
    seen = set()
    q = deque()
    for (x, y) in (starts if starts is not None else r.entries):
        if ok(x, y) and (x, y) not in seen:
            q.append((x, y))
            seen.add((x, y))
    while q:
        x, y = q.popleft()
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            n = [(x + dx, y + dy)]
            if not r.giant:
                if 0 <= x + dx < r.w and 0 <= y + dy < r.h and g[y + dy][x + dx] == '_':
                    n.append((x + 2 * dx, y + 2 * dy))
                if 'super' in ab and not kids:
                    for k in range(1, 4):
                        xx, yy = x + dx * k, y + dy * k
                        if not (0 <= xx < r.w and 0 <= yy < r.h) or g[yy][xx] not in "_F":
                            break
                        n.append((x + dx * (k + 1), y + dy * (k + 1)))
            for (nx, ny) in n:
                if (nx, ny) not in seen and ok(nx, ny):
                    seen.add((nx, ny))
                    q.append((nx, ny))
    return seen


def near(seen, x, y, d=1):
    return any((x + dx, y + dy) in seen for dx in range(-d, d + 1) for dy in range(-d, d + 1) if abs(dx) + abs(dy) <= d)


def blow_hits(r, g, seen, x, y):
    stops = SOLID - set("~FRbru")
    for (sx, sy) in seen:
        if sx == x and abs(sy - y) <= 6 or sy == y and abs(sx - x) <= 6:
            ok = True
            dx = (x > sx) - (x < sx)
            dy = (y > sy) - (y < sy)
            cx, cy = sx + dx, sy + dy
            while (cx, cy) != (x, y):
                if g[cy][cx] in stops:
                    ok = False
                    break
                cx += dx
                cy += dy
            if ok:
                return True
    return False


STORY = set(range(1, 100)) - {68, 69}


def solve(r):
    """what the heroes reach: the grown-ups (seen), the little ones (kseen), the flags opened in the room, the abilities"""
    ab = set(r.abilities)
    flags = set(STORY)
    for _ in range(12):
        seen = reach(r, ab, flags)
        kseen = reach(r, ab, flags, starts=list(seen), kids=True) if 'kids' in ab and not r.giant else set()
        new = False
        g = grid_with_swaps(r, flags)
        for p in parse_ents(r):
            if p[0] == "@lever" and int(p[3]) not in flags and (near(seen, int(p[1]), int(p[2])) and ('hammer' in ab or 'punch' in ab)
                                                             or near(kseen, int(p[1]), int(p[2]))):
                flags.add(int(p[3]))
                new = True
            if p[0] == "@target" and int(p[3]) not in flags and 'blow' in ab and blow_hits(r, g, seen, int(p[1]), int(p[2])):
                flags.add(int(p[3]))
                new = True
            if p[0] == "@chest" and p[3].startswith("ability:") and near(seen | kseen, int(p[1]), int(p[2])):
                a = ["hammer", "super", "blow"][int(p[3].split(":")[1])]
                if a not in ab:
                    ab.add(a)
                    new = True
        if not new:
            break
    return seen, kseen, flags, ab


def check_room(r, errors):
    seen, kseen, flags, ab = solve(r)
    for (ex, ey) in r.entries:
        s1 = reach(r, ab, flags, starts=[(ex, ey)])
        k1 = reach(r, ab, flags, starts=list(s1), kids=True) if 'kids' in ab and not r.giant else set()
        if not s1:
            errors.append("%s: the way in at %d,%d is on a wall" % (r.id, ex, ey))
            continue
        for p in parse_ents(r):
            if p[0] in ("@exit", "@event") and ent_on(p, flags):
                x, y, w, h = int(p[1]), int(p[2]), int(p[3]), int(p[4])
                both = s1 | k1 if p[0] == "@event" else s1
                if not any((xx, yy) in both for yy in range(y, y + h) for xx in range(x, x + w)):
                    errors.append("%s: from %d,%d the %s at %d,%d (%s) can't be reached" % (r.id, ex, ey, p[0][1:], x, y, p[5]))
    allseen = seen | kseen
    for (kind, x, y) in r.need:
        ok = near(seen, x, y) if kind in ("exit", "event") else near(allseen, x, y)
        if kind in ("exit", "event"):
            for p in parse_ents(r):
                if p[0] == "@" + kind and int(p[1]) == x and int(p[2]) == y:
                    w, h = int(p[3]), int(p[4])
                    ok = any((xx, yy) in seen for yy in range(y, y + h) for xx in range(x, x + w))
        if not ok:
            errors.append("%s: can't reach the %s at %d,%d" % (r.id, kind, x, y))
    for y in range(r.h):
        for x in range(r.w):
            if r.g[y][x] in "?!N" and (x, y) not in allseen:
                errors.append("%s: the block at %d,%d can't be reached" % (r.id, x, y))
    for p in parse_ents(r):
        if p[0] in ("@mod", "@swap"):
            continue
        x, y = int(p[1]), int(p[2])
        if p[0] == "@foe" and not near(seen, x, y, 2):
            errors.append("%s: the enemy at %d,%d stands where nobody gets" % (r.id, x, y))
        if p[0] in ("@chest", "@npc", "@shop") and ent_on(p, flags) and not near(allseen, x, y, 2 if r.giant else 1):
            errors.append("%s: the %s at %d,%d can't be reached" % (r.id, p[0][1:], x, y))


def show(rid):
    r = [x for x in ROOMS if x.id == rid][0]
    seen, kseen, flags, ab = solve(r)
    g = grid_with_swaps(r, flags)
    marks = {}
    for p in parse_ents(r):
        if p[0] in ("@mod", "@swap"):
            continue
        marks[(int(p[1]), int(p[2]))] = {"@gate": "G", "@lever": "V", "@target": "O", "@chest": "C", "@npc": "n", "@foe": "e",
                                         "@event": "E", "@exit": "X", "@decor": "d", "@shop": "$", "@sign": "s", "@blk": "?"}[p[0]]
    print(r.id, "abilities", sorted(ab))
    print("    " + "".join(str(x % 10) for x in range(r.w)))
    for y in range(r.h):
        line = ""
        for x in range(r.w):
            c = marks.get((x, y), g[y][x])
            if c == g[y][x] and c in ".,*sc=":
                c = "+" if (x, y) in seen else "k" if (x, y) in kseen else c
            line += c
        print("%3d %s" % (y, line))


ACUTE = ("PERCHE'", "FINCHE'", "POICHE'", "NE'", "SE'", "BENCHE'", "AFFINCHE'", "TRENTATRE'", "NE'")
KEEP = ("PO'", "MO'")


def accents(text):
    import re
    grave = {'A': 'À', 'E': 'È', 'I': 'Ì', 'O': 'Ò', 'U': 'Ù'}

    def fix(m):
        word = m.group(0)
        if word in KEEP:
            return word
        if word in ACUTE:
            return word[:-2] + 'É'
        return word[:-2] + grave[word[-2]]
    return re.sub(r"[A-Z]*[AEIOU]'(?![A-Z])", fix, text)


COMMANDS = ("say", "note", "page", "goal", "wait", "flag", "unflag", "give", "learn", "heal", "battle", "actor", "move", "hide", "face", "emote",
            "music", "sfx", "shake", "warp", "timewarp", "outside", "cam", "shop", "save", "ending")


def main():
    global SCRIPTS
    SCRIPTS = "\n".join(accents(l) if l.strip().split(" ")[0] in ("say", "note", "page", "goal") else l for l in SCRIPTS.split("\n"))
    for r in ROOMS:  # a gate stands on a path: open, it lets you through; an exit too, always
        for p in parse_ents(r):
            if p[0] == "@gate":
                r.set(int(p[1]), int(p[2]), ',')
            if p[0] == "@exit":
                x, y, w, h = int(p[1]), int(p[2]), int(p[3]), int(p[4])
                for yy in range(y, y + h):
                    for xx in range(x, x + w):
                        if r.g[yy][xx] in SOLID or r.g[yy][xx] in "_F":
                            r.set(xx, yy, ',')
    for r in ROOMS:
        for o in ROOMS:
            for p in parse_ents(o):
                if p[0] == "@exit" and p[5] == r.id and (int(p[6]), int(p[7])) not in r.entries:
                    r.entries.append((int(p[6]), int(p[7])))
        for line in SCRIPTS.split("\n"):
            w = line.split()
            if len(w) == 4 and w[0] in ("warp", "timewarp") and w[1] == r.id and (int(w[2]), int(w[3])) not in r.entries:
                r.entries.append((int(w[2]), int(w[3])))
        if r.giant and r.mods and any(m.startswith("inside=") for m in r.mods):
            pass
    for r in ROOMS:  # where "inside" leads
        for m in r.mods:
            if m.startswith("inside="):
                q = m[7:].split(",")
                o = [x for x in ROOMS if x.id == q[0]][0]
                if (int(q[1]), int(q[2])) not in o.entries:
                    o.entries.append((int(q[1]), int(q[2])))
    if len(sys.argv) > 2 and sys.argv[1] == "--show":
        show(sys.argv[2])
        return
    errors = []
    ids = {r.id for r in ROOMS}
    scripts = {}
    cur = None
    for line in SCRIPTS.split("\n"):
        line = line.strip()
        if line.startswith("@script"):
            cur = line.split()[1]
            if cur in scripts:
                errors.append("script %s twice" % cur)
            scripts[cur] = []
        elif line == "@end":
            cur = None
        elif cur and line:
            scripts[cur].append(line)
    groups = {}
    for line in GROUPS.strip().split("\n"):
        p = line.split()
        groups[p[0]] = p
    shops = {line.split()[0] for line in SHOPS.strip().split("\n")}
    used_scripts = set(["start"])
    for r in ROOMS:
        rows = r.rows()
        for y, row in enumerate(rows):
            bad = set(row) - VALID
            if bad:
                errors.append("%s row %d: bad chars %s" % (r.id, y, bad))
        for p in parse_ents(r):
            k = p[0]
            if k in ("@npc", "@shop", "@sign", "@event"):
                sc = p[4] if k in ("@npc", "@shop") else p[3] if k == "@sign" else p[5]
                used_scripts.add(sc)
                if sc not in scripts:
                    errors.append("%s: no script %s" % (r.id, sc))
                for o in p:
                    if o.startswith("alt="):
                        used_scripts.add(o.split(":")[1])
                        if o.split(":")[1] not in scripts:
                            errors.append("%s: no script %s" % (r.id, o))
            if k == "@shop" and p[5] not in shops:
                errors.append("%s: no shop %s" % (r.id, p[5]))
            if k == "@foe" and p[3] not in groups:
                errors.append("%s: no group %s" % (r.id, p[3]))
            if k == "@exit" and p[5] not in ids:
                errors.append("%s: no room %s" % (r.id, p[5]))
        check_room(r, errors)
    for sid, lines in scripts.items():
        if sid not in used_scripts:
            errors.append("script %s is never used" % sid)
        for l in lines:
            w = l.split()
            if w[0] == "battle" and w[1] not in groups:
                errors.append("script %s: no group %s" % (sid, w[1]))
            if w[0] in ("warp", "timewarp") and w[1] not in ids:
                errors.append("script %s: no room %s" % (sid, w[1]))
            if w[0] == "shop" and w[1] not in shops:
                errors.append("script %s: no shop %s" % (sid, w[1]))
            if w[0] not in COMMANDS:
                errors.append("script %s: unknown command %s" % (sid, w[0]))
    if errors:
        for e in errors:
            print("ERROR", e)
        sys.exit(1)
    out = ["#! Uniparty RPG, Il Segnale del Tempo: the story. Made by tools/genquest.py: edit that file, not this one."]
    for r in ROOMS:
        out.append("@room %s %s %s %d %s" % (r.id, r.theme, r.music, r.arena, r.name))
        out += r.rows()
        if r.mods:
            out.append("@mod " + " ".join(r.mods))
        for (f, x, y, tiles) in r.swaps:
            out.append("@swap %s %d %d %s" % (f, x, y, tiles))
        out += r.ents
        out.append("@end")
    for line in GROUPS.strip().split("\n"):
        out.append("@group " + line)
    for line in SHOPS.strip().split("\n"):
        out.append("@shop " + line)
    for line in SCRIPTS.strip().split("\n"):
        out.append(line.strip())
    open(OUT_TXT, "w", encoding="utf-8").write("\n".join(out) + "\n")

    def jstr(s):
        o = []
        for ch in s:
            if ch == '"':
                o.append('\\"')
            elif ch == '\\':
                o.append('\\\\')
            elif ord(ch) > 126:
                o.append("\\u%04x" % ord(ch))
            else:
                o.append(ch)
        return '"' + "".join(o) + '"'
    java = ["package it.pixelquest.core;", "", "/** The RPG story, generated from tools/genquest.py (levels/quest.txt). */", "final class QuestSrc {",
            "    static final String[] LINES = {"]
    for l in out:
        java.append("            " + jstr(l) + ",")
    java += ["    };", "}", ""]
    open(OUT_JAVA, "w", encoding="utf-8").write("\n".join(java))
    nsay = sum(1 for v in scripts.values() for l in v if l.startswith("say"))
    print("rooms %d, groups %d, scripts %d (%d lines spoken), all rooms can be crossed" % (len(ROOMS), len(groups), len(scripts), nsay))


main()
