#!/usr/bin/env python3
"""
The RPG story of Uniparty: rooms (built here with a few helpers), people, enemy groups, shops and scripts.
Checks that every room can be crossed with the field actions the heroes have at that point of the story, then
writes levels/quest.txt (readable) and app/src/it/pixelquest/core/QuestSrc.java (read by QuestData).

Map characters:
  .  ground        ,  path / paving       *  flowers       s  sand        c  carpet
  #  wall / cliff  ~  deep water or lava  _  stream / hole (a jump; two side by side: the big jump)
  =  bridge        T  tree / column       b  bush          R  boulder     r  cracked boulder (hammer)
  F  fence (big jump)   f  burning bush (water)   H W D ^  house: wall, window, door, roof
  S  market stall  B  bookshelf   k  desk   L  lamp   w  windmill   h  fountain   P  barrel / boat
  ?  block (jump under it)   !  high block (big jump)   N  the student record book (save)
Entity lines (after the map):
  @npc X Y SPRITE SCRIPT [alt=FLAG:SCRIPT] [need=FLAG] [gone=FLAG]
  @shop X Y SPRITE SCRIPT SHOPID ...      @sign X Y SCRIPT        @decor X Y SPRITE ...
  @foe X Y GROUP ...    @exit X Y W H ROOM TX TY ...    @event X Y W H SCRIPT once=FLAG ...
  @chest X Y coins:N|item:K:N|gear:G|ability:A    @blk X Y CONTENT (a "?" block with something special)
  @gate X Y FLAG   @lever X Y FLAG (hammer)   @target X Y FLAG (water)
"""
import sys
from collections import deque

OUT_TXT = "levels/quest.txt"
OUT_JAVA = "app/src/it/pixelquest/core/QuestSrc.java"
SOLID = set("#~HW^TbRrFfSBkLwhP")
VALID = set(".,*sc#~_=TbRrFfHWD^SBkLwhP?!N")


class Room:
    def __init__(self, rid, theme, music, arena, w, h, name, ground='.'):
        self.id, self.theme, self.music, self.arena, self.name = rid, theme, music, arena, name
        self.w, self.h = w, h
        self.g = [[ground] * w for _ in range(h)]
        self.ents = []
        self.need = []   # things that must be reachable: (kind, x, y)
        self.abilities = set()
        self.entries = []

    def set(self, x, y, c):
        if 0 <= x < self.w and 0 <= y < self.h:
            self.g[y][x] = c

    def rect(self, x, y, w, h, c):
        for yy in range(y, y + h):
            for xx in range(x, x + w):
                self.set(xx, yy, c)

    def hl(self, x, y, w, c):
        self.rect(x, y, w, 1, c)

    def vl(self, x, y, h, c):
        self.rect(x, y, 1, h, c)

    def put(self, x, y, s):
        for i, c in enumerate(s):
            if c != ' ':
                self.set(x + i, y, c)

    def e(self, line):
        self.ents.append(line)

    def rows(self):
        return ["".join(r) for r in self.g]


ROOMS = []


def room(*a, **k):
    r = Room(*a, **k)
    ROOMS.append(r)
    return r


# =====================================================================================================================
# PROLOGO: Capo d'Orlando
# =====================================================================================================================
r = room("capo_piazza", "CAPO", "TOWN", 0, 32, 16, "PIAZZA DELLA FESTA")
r.hl(0, 0, 32, '#')
r.hl(0, 1, 32, '^')
r.put(0, 2, "HWHHDHWHHWHHDHWHHWHHDHWHHWHHDHWH")
r.hl(0, 3, 32, ',')
r.put(0, 4, "TL....*......S...S......*....LT")
r.hl(7, 5, 18, ',')
r.vl(7, 5, 7, ',')
r.vl(24, 5, 7, ',')
r.hl(7, 11, 25, ',')
r.put(2, 6, "*")
r.put(29, 6, "*")
r.set(2, 10, 'h')
r.set(27, 9, 'N')
r.put(0, 12, "..*..........*.........*.......")
r.put(0, 13, "T.....b....*.....b.......T.....")
r.hl(0, 14, 32, 's')
r.hl(0, 15, 32, '~')
r.vl(0, 4, 10, 'T')
r.vl(31, 4, 7, 'T')
r.set(31, 13, 'T')
r.e("@decor 15 8 piedistallo_pieno gone=1")
r.e("@decor 15 8 piedistallo need=1")
r.e("@npc 4 7 nonna nonna1 alt=10:nonna2")
r.e("@npc 21 12 bimbo bimbo1 alt=3:bimbo2")
r.e("@npc 15 5 venditore venditore1")
r.e("@npc 11 9 studentessa festa1 alt=3:festa2")
r.e("@sign 29 10 cartello_lungo")
r.e("@exit 31 11 1 2 capo_lungomare 1 7 need=3")
r.entries = [(8, 9)]
r.need = [("exit", 31, 11), ("npc", 4, 7)]

r = room("capo_lungomare", "CAPO", "FIELD", 0, 44, 16, "IL LUNGOMARE")
r.hl(0, 0, 44, '#')
r.put(0, 1, "TTbTTbTT.TT.TTbTT.TT.TbT.TT.TTbT.TTbT.TT.TT")
r.hl(0, 7, 44, ',')
r.hl(0, 8, 44, ',')
r.hl(0, 12, 44, 's')
r.hl(0, 13, 44, 's')
r.hl(0, 14, 44, '~')
r.hl(0, 15, 44, '~')
for y in list(range(2, 7)) + list(range(9, 12)):
    r.set(0, y, 'T')
    r.set(43, y, 'T')
r.vl(10, 1, 13, '_')
r.vl(24, 1, 13, '_')
r.vl(38, 1, 13, 'R')
r.set(38, 7, 'r')
r.set(38, 8, 'r')
for (x, y) in [(4, 4), (6, 4), (15, 4), (17, 4), (29, 10), (34, 4)]:
    r.set(x, y, '?')
r.put(2, 10, "b......*")
r.put(13, 10, "*...b.....*")
r.put(30, 2, "b.b")
r.put(32, 11, "b*")
r.put(26, 3, "*")
r.set(20, 10, 'P')
r.e("@chest 31 2 ability:0")
r.e("@sign 7 6 cartello_salto")
r.e("@foe 15 9 g_cap1")
r.e("@foe 20 4 g_cap2")
r.e("@foe 28 9 g_cap3")
r.e("@foe 34 6 g_cap1")
r.e("@event 5 7 2 2 ev_ruscello once=101")
r.e("@event 35 7 2 2 ev_massi once=105")
r.e("@exit 0 7 1 2 capo_piazza 30 11")
r.e("@exit 43 7 1 2 capo_molo 1 7")
r.entries = [(1, 7), (42, 7)]
r.need = [("exit", 43, 7), ("chest", 31, 2)]
r.abilities = {"hammer"}

r = room("capo_molo", "CAPO", "FIELD", 0, 34, 16, "IL MOLO")
r.hl(0, 0, 34, '#')
r.rect(13, 1, 21, 15, '~')
r.put(0, 1, "TTbTT.TTbT.TT")
r.rect(0, 2, 13, 12, '.')
r.hl(0, 7, 13, ',')
r.hl(0, 8, 13, ',')
r.rect(10, 2, 3, 12, 's')
r.hl(0, 14, 13, 's')
r.hl(0, 15, 13, '~')
r.hl(13, 7, 15, '=')
r.hl(13, 8, 15, '=')
r.rect(28, 4, 6, 8, ',')
r.vl(0, 2, 5, 'T')
r.vl(0, 9, 5, 'T')
r.set(4, 4, '?')
r.set(8, 11, '?')
r.set(3, 11, 'b')
r.set(31, 5, 'P')
r.set(31, 10, 'P')
r.set(2, 3, 'h')
r.e("@npc 11 5 turi turi1 alt=11:turi2")
r.e("@foe 6 5 g_molo")
r.e("@foe 7 11 g_gull")
r.e("@decor 31 8 boar gone=12")
r.e("@event 24 7 2 2 ev_boar once=102")
r.e("@exit 0 7 1 2 capo_lungomare 42 7")
r.entries = [(1, 7)]
r.need = [("event", 24, 7)]
r.abilities = {"hammer"}

# =====================================================================================================================
# CAPITOLO 1: Paceco
# =====================================================================================================================
r = room("paceco_strada", "SALINE", "FIELD", 1, 46, 16, "LA STRADA PER PACECO")
r.hl(0, 0, 46, '#')
r.put(0, 1, "TbTTb.TT.bTT.TbT.TTb.TT.bTT.TbT.TTb.TT.bTT.TbT")
r.hl(0, 7, 46, ',')
r.hl(0, 8, 46, ',')
r.hl(0, 13, 46, '~')
r.hl(0, 14, 46, '~')
r.hl(0, 15, 46, '#')
for y in list(range(2, 7)) + list(range(9, 13)):
    r.set(0, y, 'b')
    r.set(45, y, 'b')
r.set(5, 4, 'w')
r.set(41, 4, 'w')
r.put(2, 10, "b...*....b")
# Paolo's fenced corner with the high block
r.hl(16, 2, 5, 'F')
r.hl(16, 5, 5, 'F')
r.vl(16, 2, 4, 'F')
r.vl(20, 2, 4, 'F')
r.set(18, 3, '!')
# the wide canal
r.vl(23, 1, 12, '_')
r.vl(24, 1, 12, '_')
for (x, y) in [(7, 10), (33, 4), (35, 4), (40, 11)]:
    r.set(x, y, '?')
r.put(28, 10, "b..*..b")
r.e("@blk 18 3 gear:7")
r.e("@npc 13 5 paolo paolo1 alt=20:paolo2")
r.e("@sign 21 7 cartello_canale")
r.e("@foe 9 4 g_pac1")
r.e("@foe 30 9 g_pac2")
r.e("@foe 36 5 g_pac3")
r.e("@foe 41 10 g_pac1")
r.e("@event 2 7 2 2 ev_paceco once=103")
r.e("@exit 45 7 1 2 paceco_borgo 1 7")
r.entries = [(2, 8), (44, 7)]
r.need = [("exit", 45, 7), ("npc", 13, 5), ("block", 18, 3)]
r.abilities = {"hammer", "super"}

r = room("paceco_borgo", "SALINE", "TOWN", 1, 34, 16, "IL BORGO DI PACECO")
r.hl(0, 0, 34, '#')
r.hl(0, 1, 34, '^')
r.put(0, 2, "HWHDHWHHWHDHWHHWHDHWHHWHDHWHHWHDH")
r.hl(0, 3, 34, ',')
r.hl(0, 7, 34, ',')
r.hl(0, 8, 34, ',')
r.vl(16, 3, 11, ',')
r.vl(17, 3, 11, ',')
r.hl(0, 13, 34, ',')
r.hl(0, 14, 34, ',')
r.hl(0, 15, 34, '#')
r.put(7, 4, "S.S")
r.set(13, 5, 'h')
r.set(22, 5, 'N')
r.put(2, 10, "b.*.b")
r.put(25, 10, "*.b.*")
r.put(1, 5, "L")
r.put(31, 5, "L")
for y in [4, 5, 6, 9, 10, 11, 12]:
    r.set(0, y, 'b')
    r.set(33, y, 'b')
r.e("@shop 8 5 francesco francesco1 paceco")
r.e("@npc 24 10 contadino contadino1 alt=26:contadino2")
r.e("@npc 11 11 bimba bimba1")
r.e("@npc 28 5 studente studente1")
r.e("@decor 21 14 bus need=26")
r.e("@event 16 12 8 3 ev_bus_naso need=26")
r.e("@exit 0 7 1 2 paceco_strada 44 7")
r.e("@exit 33 7 1 2 saline 1 8")
r.entries = [(1, 7), (32, 7)]
r.need = [("exit", 33, 7), ("shop", 8, 5)]
r.abilities = {"hammer", "super"}

r = room("saline", "SALINE", "DUNGEON", 1, 50, 18, "LE SALINE")
r.hl(0, 0, 50, '#')
r.hl(0, 17, 50, '#')
r.vl(0, 1, 16, '#')
r.vl(49, 1, 16, '#')
r.hl(1, 8, 48, ',')
r.hl(1, 9, 48, ',')
# section A: salt piles to break, the first lever
r.rect(7, 1, 1, 16, '~')
r.set(7, 8, 'r')
r.set(7, 9, 'r')
for y in [3, 5, 12, 14]:
    r.put(2, y, "r.r")
r.set(4, 13, '?')
r.vl(15, 1, 16, '~')
# section B: canals to jump
for x in [18, 22, 26]:
    r.vl(x, 1, 16, '_')
r.hl(16, 4, 14, '_')
r.hl(16, 13, 14, '_')
r.set(20, 2, '?')
r.set(24, 15, '?')
r.vl(31, 1, 16, '~')
# section C: a wide canal, a fenced corner with the third lever
r.vl(35, 1, 16, '_')
r.vl(36, 1, 16, '_')
r.hl(39, 2, 5, 'F')
r.hl(39, 6, 5, 'F')
r.vl(39, 2, 5, 'F')
r.vl(43, 2, 5, 'F')
r.vl(45, 1, 16, '~')
r.rect(46, 1, 3, 16, ',')
r.set(38, 12, 'N')
r.set(41, 14, '?')
r.set(44, 13, 'h')
r.e("@lever 11 3 23")
r.e("@gate 15 8 23")
r.e("@gate 15 9 23")
r.e("@lever 28 15 24")
r.e("@gate 31 8 24")
r.e("@gate 31 9 24")
r.e("@lever 41 4 25")
r.e("@gate 45 8 25")
r.e("@gate 45 9 25")
r.e("@chest 28 2 item:1:2")
r.e("@foe 11 12 g_sal1")
r.e("@foe 20 10 g_sal2")
r.e("@foe 28 6 g_sal3")
r.e("@foe 40 11 g_sal2")
r.e("@event 9 8 2 2 ev_saline once=106")
r.e("@decor 48 9 scarab gone=26")
r.e("@event 46 8 1 2 ev_scarab once=104")
r.e("@exit 0 8 1 2 paceco_borgo 32 7")
r.entries = [(1, 8)]
r.need = [("event", 46, 8), ("chest", 28, 2)]
r.abilities = {"hammer", "super"}

# =====================================================================================================================
# CAPITOLO 2: Naso e l'Etna
# =====================================================================================================================
r = room("naso_bosco", "BOSCO", "FIELD", 3, 44, 18, "IL BOSCO DI NASO")
r.hl(0, 0, 44, '#')
r.hl(0, 17, 44, '#')
r.hl(0, 1, 44, 'T')
r.hl(0, 16, 44, 'T')
r.vl(0, 1, 16, 'T')
r.vl(43, 1, 16, 'T')
r.hl(1, 8, 42, ',')
r.hl(1, 9, 42, ',')
for x in range(3, 41, 3):
    for y in [3, 5, 12, 14]:
        if (x + y) % 2 == 0:
            r.set(x, y, 'T')
r.vl(14, 2, 14, '_')
r.vl(21, 1, 16, 'T')
r.set(21, 8, 'f')
r.set(21, 9, 'f')
r.vl(30, 1, 16, 'T')
r.set(30, 8, 'f')
r.set(30, 9, 'f')
r.rect(32, 3, 4, 3, '.')
r.put(32, 6, "f")
r.set(9, 11, '?')
r.set(17, 4, '?')
r.set(25, 12, '?')
r.set(38, 5, '?')
r.e("@npc 7 6 andreas andreas1 alt=30:andreas2")
r.e("@chest 34 3 item:6:1")
r.e("@foe 17 11 g_bos1")
r.e("@foe 25 5 g_bos2")
r.e("@foe 34 12 g_bos3")
r.e("@event 2 8 2 2 ev_naso once=107")
r.e("@exit 43 8 1 2 etna_pendici 1 8")
r.entries = [(2, 9)]
r.need = [("exit", 43, 8), ("npc", 7, 6), ("chest", 34, 3)]
r.abilities = {"hammer", "super", "water"}

r = room("etna_pendici", "ETNA", "FIELD", 3, 46, 18, "LE PENDICI DELL'ETNA")
r.hl(0, 0, 46, '#')
r.hl(0, 17, 46, '#')
r.vl(0, 1, 16, '#')
r.vl(45, 1, 16, '#')
r.hl(1, 8, 44, ',')
r.hl(1, 9, 44, ',')
r.rect(1, 1, 44, 2, '~')
r.rect(1, 15, 44, 2, '~')
r.vl(8, 3, 12, '_')
r.vl(15, 3, 12, '_')
r.vl(16, 3, 12, '_')
r.vl(22, 3, 12, 'R')
r.set(22, 8, 'f')
r.set(22, 9, 'f')
r.vl(28, 3, 12, '~')
r.vl(34, 3, 12, '_')
r.vl(35, 3, 12, '_')
r.vl(39, 3, 12, '~')
r.put(10, 4, "R.b")
r.put(10, 13, "b.R")
r.set(25, 4, 'N')
r.set(24, 6, 'h')
r.set(12, 11, '?')
r.set(19, 4, '?')
r.set(31, 12, '!')
r.hl(23, 11, 5, 'F')
r.hl(23, 14, 5, 'F')
r.vl(23, 11, 4, 'F')
r.vl(27, 11, 4, 'F')
r.e("@chest 25 12 gear:3")
r.e("@target 26 4 31")
r.e("@gate 28 8 31")
r.e("@gate 28 9 31")
r.e("@target 41 12 32")
r.e("@gate 39 8 32")
r.e("@gate 39 9 32")
r.e("@foe 11 6 g_etna1")
r.e("@foe 19 11 g_etna2")
r.e("@foe 32 5 g_etna3")
r.e("@event 30 8 2 2 ev_polv2 once=108")
r.e("@exit 0 8 1 2 naso_bosco 42 8")
r.e("@exit 45 8 1 2 etna_cratere 1 8")
r.entries = [(1, 8)]
r.need = [("exit", 45, 8), ("chest", 25, 12), ("event", 30, 8)]
r.abilities = {"hammer", "super", "water"}

r = room("etna_cratere", "ETNA", "BOSS", 3, 34, 16, "IL CRATERE")
r.rect(0, 0, 34, 16, '~')
r.rect(2, 3, 30, 10, '.')
r.hl(0, 7, 6, ',')
r.hl(0, 8, 6, ',')
r.rect(10, 4, 14, 8, ',')
r.put(4, 4, "R")
r.put(28, 11, "R")
r.put(27, 4, "b")
r.set(3, 5, 'h')
r.set(3, 10, 'N')
r.e("@decor 22 7 magmus gone=34")
r.e("@event 13 6 2 4 ev_magmus once=109")
r.e("@exit 0 7 1 2 etna_pendici 44 8")
r.entries = [(1, 8)]
r.need = [("event", 13, 6)]
r.abilities = {"hammer", "super", "water"}

# =====================================================================================================================
# CAPITOLO 3: Palermo e Unipa
# =====================================================================================================================
r = room("palermo_ballaro", "PALERMO", "TOWN", 4, 40, 18, "IL MERCATO DI BALLARÒ")
r.hl(0, 0, 40, '#')
r.hl(0, 1, 40, '^')
r.put(0, 2, "HWHHWHHWHHWHHWHHWHDDHWHHWHHWHHWHHWHHWHH")
r.hl(0, 3, 40, ',')
r.rect(0, 4, 40, 12, ',')
r.hl(0, 16, 40, '#')
r.hl(0, 17, 40, '#')
for x in [3, 9, 27, 33]:
    r.put(x, 6, "SSS")
    r.put(x, 11, "SSS")
r.set(20, 9, 'h')
r.set(14, 5, 'N')
r.put(1, 4, "L")
r.put(38, 4, "L")
r.put(1, 14, "T")
r.put(38, 14, "T")
r.e("@shop 10 7 andreag andreag1 palermo")
r.e("@npc 4 12 venditrice venditrice1")
r.e("@npc 28 7 venditore ballaro1")
r.e("@npc 34 12 studentessa ballaro2")
r.e("@npc 24 10 bimbo ballaro3")
r.e("@event 18 4 4 2 ev_palermo once=110")
r.e("@exit 18 2 2 1 unipa_corridoi 19 16")
r.entries = [(19, 14)]
r.need = [("exit", 18, 2), ("shop", 10, 7)]
r.abilities = {"hammer", "super", "water"}

r = room("unipa_corridoi", "UNIPA", "DUNGEON", 5, 40, 18, "UNIPA: I CORRIDOI")
r.rect(0, 0, 40, 18, '#')
r.rect(1, 13, 38, 4, '.')     # the entrance hall
r.rect(2, 2, 36, 10, '.')
r.vl(19, 12, 6, ',')
r.vl(20, 12, 6, ',')
r.hl(2, 7, 36, ',')
r.hl(2, 6, 36, ',')
r.rect(1, 12, 38, 1, '#')
r.set(19, 12, ',')
r.set(20, 12, ',')
# west wing: holes, a lever; east wing: a wide hole, a target far away
r.vl(9, 2, 10, '_')
r.vl(30, 2, 10, '_')
r.vl(31, 2, 10, '_')
for x in [4, 13, 25, 35]:
    r.put(x, 3, "BB")
for x in [4, 13, 25, 35]:
    r.put(x, 10, "kk")
r.hl(12, 2, 16, '#')
r.hl(17, 1, 6, '#')
r.set(19, 2, ',')
r.set(20, 2, ',')
r.set(5, 15, 'N')
r.set(15, 9, '?')
r.set(33, 9, '?')
r.set(24, 4, '!')
r.e("@lever 3 8 42")
r.e("@target 37 3 43")
r.e("@gate 19 3 42")
r.e("@gate 20 3 43")
r.e("@chest 36 9 gear:1")
r.e("@foe 6 5 g_uni1")
r.e("@foe 16 9 g_uni2")
r.e("@foe 26 8 g_uni3")
r.e("@foe 34 5 g_uni4")
r.e("@npc 33 14 bidello bidello1")
r.e("@event 19 14 2 2 ev_unipa once=111")
r.e("@exit 19 17 2 1 palermo_ballaro 19 4")
r.e("@exit 19 2 2 1 unipa_biblioteca 14 13")
r.entries = [(19, 16)]
r.need = [("exit", 19, 2), ("chest", 36, 9)]
r.abilities = {"hammer", "super", "water"}

r = room("unipa_biblioteca", "UNIPA", "DUNGEON", 5, 30, 16, "LA BIBLIOTECA")
r.rect(0, 0, 30, 16, '#')
r.rect(2, 2, 26, 13, '.')
r.vl(14, 9, 7, ',')
r.vl(15, 9, 7, ',')
for x in range(3, 27, 4):
    r.put(x, 3, "BB")
r.rect(8, 6, 14, 4, 'c')
r.set(3, 12, 'h')
r.set(26, 12, 'N')
r.e("@decor 15 6 principato gone=44")
r.e("@event 13 9 4 2 ev_principato once=112")
r.e("@exit 14 15 2 1 unipa_corridoi 19 3")
r.entries = [(14, 13)]
r.need = [("event", 13, 9)]
r.abilities = {"hammer", "super", "water"}

# =====================================================================================================================
# CAPITOLO 4: Trapani
# =====================================================================================================================
r = room("trapani_mura", "TRAPANI", "FIELD", 7, 48, 18, "LE MURA DI TRAPANI")
r.rect(0, 0, 48, 18, '~')
r.rect(0, 6, 48, 5, ',')
r.rect(0, 2, 8, 4, ',')
r.put(0, 1, "^^^^^^^^")
r.put(0, 2, "HWHDHWHH")
r.vl(12, 6, 5, '_')
r.vl(19, 6, 5, '_')
r.vl(20, 6, 5, '_')
r.rect(24, 3, 6, 3, ',')
r.rect(24, 11, 6, 3, ',')
r.vl(33, 6, 5, '~')
r.vl(38, 6, 5, '_')
r.vl(39, 6, 5, '_')
r.vl(40, 6, 5, '_')
r.rect(41, 3, 7, 11, ',')
r.hl(22, 6, 10, 'F')
r.set(22, 7, 'F')
r.set(22, 9, 'F')
r.set(22, 10, 'F')
r.hl(22, 10, 10, 'F')
r.set(5, 4, 'N')
r.set(16, 8, '?')
r.set(27, 4, '!')
r.set(26, 12, '?')
r.set(46, 4, 'h')
r.e("@shop 3 4 marinaio marinaio1 trapani")
r.e("@target 35 4 50")
r.e("@gate 33 8 50")
r.e("@chest 28 12 gear:10")
r.e("@foe 15 8 g_tra1")
r.e("@foe 26 4 g_tra2")
r.e("@foe 36 9 g_tra3")
r.e("@foe 27 8 g_tra1")
r.e("@decor 45 8 tuna gone=52")
r.e("@event 42 7 2 3 ev_tonno once=113")
r.e("@event 1 7 2 2 ev_trapani once=114")
r.entries = [(2, 8)]
r.need = [("event", 42, 7), ("chest", 28, 12), ("shop", 3, 4)]
r.abilities = {"hammer", "super", "water"}

# =====================================================================================================================
# FINALE: la Torre di Scirocco
# =====================================================================================================================
r = room("torre", "TORRE", "DUNGEON", 6, 40, 20, "LA TORRE DI SCIROCCO")
r.rect(0, 0, 40, 20, '_')
r.rect(2, 16, 10, 3, ',')     # the cable car arrives here
r.rect(4, 11, 4, 5, ',')
r.rect(2, 7, 12, 4, '.')
r.vl(14, 7, 4, '_')
r.rect(15, 7, 8, 4, '.')
r.vl(23, 7, 4, '_')
r.vl(24, 7, 4, '_')
r.rect(25, 7, 10, 4, '.')
r.rect(28, 2, 6, 5, '.')
r.rect(28, 11, 6, 6, '.')
r.put(25, 8, "f")
r.put(25, 9, "f")
r.put(29, 11, "F")
r.hl(28, 13, 6, 'F')
r.rect(17, 1, 6, 4, '.')
r.vl(19, 5, 2, '.')
r.vl(20, 5, 2, '.')
r.put(3, 8, "T")
r.put(12, 8, "T")
r.set(6, 17, 'N')
r.set(9, 17, 'h')
r.set(8, 9, '?')
r.set(20, 9, '?')
r.set(31, 4, '!')
r.e("@lever 32 3 60")
r.e("@target 31 15 61")
r.e("@gate 19 5 60")
r.e("@gate 20 5 61")
r.e("@chest 30 15 gear:4")
r.e("@foe 6 9 g_tor1")
r.e("@foe 18 9 g_tor2")
r.e("@foe 30 9 g_tor3")
r.e("@event 16 8 2 2 ev_polv3 once=115")
r.e("@exit 19 1 2 1 torre_cima 14 13")
r.entries = [(6, 17)]
r.need = [("exit", 19, 1), ("chest", 30, 15)]
r.abilities = {"hammer", "super", "water"}

r = room("torre_cima", "TORRE", "VILLAIN", 6, 30, 16, "LA CIMA DELLA TORRE")
r.rect(0, 0, 30, 16, '_')
r.rect(3, 3, 24, 12, '.')
r.rect(8, 5, 14, 8, 'c')
r.put(3, 3, "T")
r.put(26, 3, "T")
r.put(3, 14, "T")
r.put(26, 14, "T")
r.e("@event 12 10 6 3 ev_finale once=116")
r.entries = [(14, 13)]
r.need = [("event", 12, 10)]
r.abilities = {"hammer", "super", "water"}

# =====================================================================================================================
# enemy groups: id, level, field|boss|final, opponents
# =====================================================================================================================
GROUPS = """
g_polv1 1 boss POLVERINO
g_cap1 1 field GELATINA,GELATINA
g_cap2 1 field GRANCHIO
g_cap3 2 field GELATINA,GRANCHIO
g_molo 2 field GRANCHIO,GRANCHIO
g_gull 2 field GABBIANO,GELATINA
g_boar 3 boss RE_CINGHIALONE
g_pac1 3 field LUCERTOLA,GELATINA
g_pac2 3 field RICCIO,GELATINA
g_pac3 4 field LUCERTOLA,RICCIO
g_sal1 4 field GRANCHIO,SABBIOLINO
g_sal2 4 field SABBIOLINO,SABBIOLINO,VORTICINO
g_sal3 5 field CACTUS,SABBIOLINO
g_scarab 5 boss SCARABEO_DELLE_SALINE
g_bos1 5 field PIPISTRELLO,RANA
g_bos2 6 field RANA,RANA
g_bos3 6 field SPIRITO_DI_FUOCO,PIPISTRELLO
g_etna1 6 field SPIRITO_DI_FUOCO,PIPISTRELLO
g_etna2 7 field GOLEM_DI_PIETRA
g_etna3 7 field VORTICINO,SPIRITO_DI_FUOCO
g_polv2 7 boss POLVERINO,VORTICINO,VORTICINO
g_magmus 8 boss LORD_MAGMUS
g_uni1 8 field LIBRO_VOLANTE,LIBRO_VOLANTE
g_uni2 8 field DISTRIBUTORE
g_uni3 9 field DRONE,LIBRO_VOLANTE
g_uni4 9 field TARTARUGA,DISTRIBUTORE
g_principato 10 boss PROF._PRINCIPATO
g_tra1 10 field GABBIANO,GABBIANO
g_tra2 10 field GRANCHIO,GALLINA
g_tra3 11 field GABBIANO,GRANCHIO,GRANCHIO
g_tonno 12 boss RE_TONNO
g_tor1 12 field VORTICINO,SABBIOLINO,SABBIOLINO
g_tor2 12 field CACTUS,VORTICINO
g_tor3 13 field GOLEM_DI_PIETRA,SABBIOLINO
g_polv3 13 boss POLVERINO,SABBIOLINO,VORTICINO
g_conte1 13 final CONTE_SCIROCCO
g_conte2 14 final CONTE_SCIROCCO_FURIOSO
"""

SHOPS = """
paceco i0:10 i2:12 i1:25 g6:60 g2:80 g5:90
palermo i0:10 i1:25 i3:30 i5:40 i7:45 i6:60 i4:50 g1:120 g8:150 g9:280
trapani i1:25 i3:30 i5:40 i6:60 i7:45 i4:50 g8:150 g9:280
"""

# =====================================================================================================================
# the scripts: say WHO text (| = new line), note, page, wait, flag, unflag, give, learn, piece, takepieces, heal,
# battle, actor NAME SPRITE X Y [Z], move NAME X Y [SPEED], hide, face, emote, music, sfx, shake, warp, cam, shop,
# save, ending. WHO: M G O C P (Mattia, Giuseppe, Orlandino, the Conte, Polverino) or the name of someone.
# =====================================================================================================================
SCRIPTS = r"""
@script start
page UNIPARTY RPG|LA LEGGENDA DELL'ARANCINA D'ORO
page TANTO TEMPO FA|UN CUOCO DI PALERMO FRISSE UN'ARANCINA COSI' BUONA|CHE IL SOLE IN PERSONA LA FECE DIVENTARE D'ORO.|FINCHE' L'ARANCINA D'ORO RESTA INTERA,|LA SICILIA RESTA UNITA, ALLEGRA E SOLEGGIATA.
page OGNI FINE ESTATE|L'ARANCINA VIENE PORTATA IN UN PAESE DIVERSO PER LA FESTA.|QUEST'ANNO TOCCA A CAPO D'ORLANDO...|E MATTIA E GIUSEPPE, APPENA AMMESSI A UNIPA,|NON SE LA PERDEREBBERO PER NIENTE AL MONDO.
actor orlandino orlandino 16 7 14
music TOWN
say O BENVENUTI ALLA FESTA DELL'ARANCINA D'ORO! IO SONO ORLANDINO, PALADINO DEI PUPI E CUSTODE DELL'ARANCINA.
say M CIAO ORLANDINO! MA... SEI UN PUPO? CON I FILI E TUTTO?
say O UN PUPO CON I FILI, SI'. E CON LA SPADA. NON FARMI ARRABBIARE: HO SCONFITTO TRECENTO SARACENI DI CARTAPESTA.
say G NOI VENIAMO DA LONTANO PER VEDERE L'ARANCINA. E' VERO CHE PROFUMA ANCORA, DOPO MILLE ANNI?
say O PROFUMA DI ZAFFERANO E DI SOLE. GUARDATELA PURE, MA NIENTE MORSI. L'ANNO SCORSO UN BAMBINO CI HA PROVATO E SI E' ROTTO UN DENTE D'ORO.
sfx POWER
shake 30
music VILLAIN
say nonna MADONNA, CHE VENTO! E' SCIROCCO! LE MIE LENZUOLA!
actor conte conte 25 6 10
actor polverino polverino 27 7 6
emote orlandino !
say C AH-AH-AH! BUONASERA, POPOLO DI CAPO D'ORLANDO! INCHINATEVI DAVANTI AL CONTE SCIROCCO, SIGNORE DEL VENTO CALDO!
say C L'ARANCINA D'ORO SARA' MIA! CON LEI LA SICILIA AVRA' UNA SOLA STAGIONE: LO SCIROCCO ETERNO! SABBIA OVUNQUE! UMIDITA' AL CENTO PER CENTO!
say P SI', CONTE! SABBIA NEI CANNOLI! SABBIA NELLE GRANITE! SABBIA... DENTRO LE SCARPE, CHE E' LA COSA PIU' FASTIDIOSA DEL MONDO!
say O GIU' LE MANI DALL'ARANCINA, MASCALZONE!
move conte 16 7 3
sfx ROAR
shake 20
flag 1
say C TROPPO TARDI, PUPAZZETTO! ...EHI, CHE SUCCEDE? SCOTTA!
sfx THUD
say O NO! L'ARANCINA SI E' ROTTA IN QUATTRO SPICCHI! IL VENTO LI STA PORTANDO VIA!
say C NON IMPORTA. DOVE VOLA UNO SPICCHIO, ARRIVA IL MIO VENTO. LI RIPRENDERO' UNO PER UNO! POLVERINO, PENSA TU A QUESTI DUE MOCCIOSI.
move conte 34 1 4
hide conte
say P CON PIACERE, CONTE! VOI DUE: PREPARATEVI A MANGIARE... POLVERE!
say O RAGAZZI, ASCOLTATEMI! LA BATTAGLIA SI FA A TURNI. QUANDO TOCCA A VOI, SOPRA LA TESTA COMPAIONO I BLOCCHI: MATTIA SCEGLIE CON A, GIUSEPPE CON B.
say O OGNI ATTACCO HA UN MOMENTO GIUSTO: PREMETE IL TASTO QUANDO SI CHIUDE L'ANELLO E COLPIRETE PIU' FORTE. QUANDO ATTACCA LUI, SALTATE CON IL VOSTRO TASTO!
battle g_polv1
say P AHIA! MI AVETE SPOLVERATO TUTTO! ...ME NE VADO, MA TORNERO' PIU' SPORCO DI PRIMA!
move polverino 33 2 4
hide polverino
music TOWN
move orlandino 12 8
say O BRAVI! SIETE PIU' FORTI DI QUANTO SEMBRIATE. E SEMBRAVATE MOLTO DEBOLI.
say G GRAZIE... CREDO.
say O GLI SPICCHI SONO VOLATI VERSO PACECO, L'ETNA, PALERMO E TRAPANI. SE IL CONTE LI RIUNISCE, ADDIO SICILIA: SOLO SABBIA E AFA PER SEMPRE.
say M E ALLORA LI TROVIAMO PRIMA NOI! VERO, GIUSEPPE?
say G ...C'E' L'ALTERNATIVA DI TORNARE A CASA E FARE UN PISOLINO?
say O NO. VENGO CON VOI: UN PALADINO NON ABBANDONA MAI LA SUA ARANCINA. E POI QUI DA SOLO MI SI INGARBUGLIANO I FILI.
hide orlandino
flag 2
note ORLANDINO SI UNISCE A VOI!|LEVETTA: CAMMINATE. A: SALTA MATTIA. B: SALTA GIUSEPPE.|I BLOCCHI "?" SI COLPISCONO SALTANDOCI SOTTO.
note A, DAVANTI A QUALCUNO: PARLA. LA FONTANA RIDA' TUTTE LE FORZE.|IL LIBRETTO UNIVERSITARIO ROSSO: SALTACI SOTTO PER SALVARE.|PAUSA: LA SQUADRA, GLI OGGETTI, I VESTITI.
say O IL LUNGOMARE E' A DESTRA, OLTRE LA PIAZZA. ANDIAMO!
flag 3
@end

@script nonna1
say nonna GIOVANOTTI, AVETE MANGIATO? NO? SI VEDE, SIETE TUTTI OSSA.
say nonna TENETE, DUE ARANCINI CALDI CALDI. FATTI CON LE MIE MANI, MICA CON IL VENTO.
give item:0:2
flag 10
@end

@script nonna2
say nonna QUANDO TORNATE VI FACCIO LA PASTA CON LE SARDE. E NON SI DICE DI NO ALLA NONNA.
@end

@script bimbo1
say bimbo IO DA GRANDE VOGLIO FARE IL PALADINO COME ORLANDINO! PERO' SENZA FILI, CHE POI TI SI ATTORCIGLIANO.
@end

@script bimbo2
say bimbo QUEL SIGNORE CON IL MANTELLO SOFFIAVA COSI' FORTE CHE MI HA PORTATO VIA IL GELATO. VOGLIO GIUSTIZIA. E UN ALTRO GELATO.
@end

@script venditore1
say venditore ARANCINE! ARANCINI! QUI A CAPO LI CHIAMIAMO TUTTI E DUE I MODI, COSI' NON SI ARRABBIA NESSUNO.
say venditore CHE COSA? SE E' MASCHIO O FEMMINA? SE E' TONDA E' FEMMINA, SE E' A PUNTA E' MASCHIO. FINE DELLA DISCUSSIONE.
@end

@script festa1
say studentessa CHE BELLA FESTA! QUEST'ANNO HANNO PORTATO PURE I PUPI.
@end

@script festa2
say studentessa SENZA L'ARANCINA LA FESTA E' FINITA. ANCHE I FUOCHI D'ARTIFICIO SONO SCAPPATI COL VENTO.
@end

@script cartello_lungo
note → IL LUNGOMARE|← LA PIAZZA DELLA FESTA
@end

@script cartello_salto
note IL RUSCELLO SI SALTA!|A FA SALTARE MATTIA, B FA SALTARE GIUSEPPE: OGNUNO DEVE SALTARE.|SE GIUSEPPE RESTA INDIETRO, PREMI B QUANDO E' SUL BORDO.
@end

@script ev_ruscello
say O UN RUSCELLO! SALTATELO TUTTI E DUE: MATTIA CON A, GIUSEPPE CON B. IO VOLO, CHE NON HO LE GAMBE BUONE.
say O E OCCHIO AI NEMICI SUL CAMMINO: SE CI SALTATE SOPRA PRIMA DI TOCCARLI, LA BATTAGLIA COMINCIA CON UN COLPO GRATIS!
@end

@script ev_massi
say O MASSI CREPATI... CI VORREBBE UN MARTELLO. FORSE NELLO SCRIGNO LASSU', DOPO IL SECONDO RUSCELLO?
@end

@script turi1
say turi AH, I RAGAZZI DELLA FESTA! IO SONO ZIO TURI, PESCATORE DA SESSANT'ANNI. QUEL CINGHIALE IN FONDO AL MOLO MI HA MANGIATO LE RETI.
say turi SE LO MANDATE VIA, VI PERDONO PURE DI ESSERE DI CITTA'. INTANTO PRENDETE QUESTO: VI TIENE ASCIUTTI E LEGGERI.
give gear:2
flag 11
@end

@script turi2
say turi IL MARE OGGI E' NERVOSO. COLPA DI QUESTO SCIROCCO. IL MARE, COME LE PERSONE, CON LO SCIROCCO DIVENTA SUSCETTIBILE.
@end

@script ev_boar
music BOSS
say O ATTENTI! IL RE CINGHIALONE! GLI SPICCHI LO HANNO SFIORATO E IL VENTO DEL CONTE LO HA FATTO IMPAZZIRE!
say M NON E' QUELLO CHE ABBIAMO GIA' BATTUTO AL CASTELLO? LO RICONOSCO DALLA CORONA STORTA.
say O LUI DICE DI NO. E' MOLTO ORGOGLIOSO. QUANDO CARICA, SE E' TROPPO ALTO DA SALTARE... ASPETTATELO COL MARTELLO, TASTO C!
battle g_boar
flag 12
music FIELD
say O FATTO! E' TORNATO NEL BOSCO, TUTTO CONFUSO. HA DETTO "SCUSATE" IN CINGHIALESE.
say G GUARDA, ARRIVA L'AUTOBUS! C'E' SCRITTO... PACECO!
actor bus bus 6 8
say O LO SPICCHIO PIU' VICINO E' VOLATO VERSO LE SALINE DI PACECO. SALIAMO!
warp paceco_strada 2 8
@end

@script ev_paceco
say O PACECO! SENTITE CHE ARIA SALATA? LE SALINE SONO A EST, DOPO IL BORGO.
say G E QUEL CANALE LARGO IN MEZZO ALLA STRADA? CON UN SALTO NORMALE NON CI ARRIVIAMO.
say O QUEL RAGAZZO CON IL PALLONE... NON E' UN VOSTRO AMICO?
@end

@script paolo1
say paolo MATTIA! GIUSEPPE! CHE CI FATE A PACECO? IO STAVO PALLEGGIANDO, MA IL VENTO MI PORTA IL PALLONE DA TUTTE LE PARTI.
say M HANNO RUBATO L'ARANCINA D'ORO! DOBBIAMO PASSARE IL CANALE, MA E' TROPPO LARGO.
say paolo FACILE: GIUSEPPE SALE SULLE SPALLE DI MATTIA E... TUM! SALTONE! COME QUANDO FACEVAMO LA PIRAMIDE PER PRENDERE IL PALLONE SUL TETTO DELLA SCUOLA.
say G E COME QUANDO SIAMO CADUTI SUL TETTO DELLA MACCHINA DEL PRESIDE?
say paolo ESATTO. MA STAVOLTA RIUSCITE. FIDATEVI.
learn 1
say paolo E LO VEDETE QUEL BLOCCO VIOLA DENTRO LO STECCATO? CON IL SALTONE ARRIVATE PURE LI'. CI HO MESSO UN REGALINO.
flag 20
@end

@script paolo2
say paolo CON IL SALTONE PASSATE I FOSSI LARGHI E GLI STECCATI, E ARRIVATE AI BLOCCHI VIOLA. E SE VEDETE IL MIO PALLONE, E' MIO.
@end

@script cartello_canale
note CANALE DELLE SALINE|LARGO DUE PASSI: CON UN SALTO NORMALE NON SI PASSA.
@end

@script francesco1
say francesco BENVENUTI ALLA BOTTEGA DI FRANCESCO! VENDO DI TUTTO, E TUTTO CON LO SCONTO STUDENTI. CIOE' AL PREZZO NORMALE, MA DETTO CON UN SORRISO.
shop paceco
@end

@script contadino1
say contadino IL SALE DELLE SALINE STA DIVENTANDO SABBIA. SABBIA! IO METTO LA SABBIA SUI POMODORI? NO!
say contadino DICONO CHE IN FONDO ALLE SALINE CI SIA UNO SCARABEO GIGANTE CHE BRILLA COME L'ORO. BRILLARE, BRILLA. MA GIGANTE E' GIGANTE.
@end

@script contadino2
say contadino IL SALE E' TORNATO SALE! STASERA FACCIO LE SARDE SALATE E VI PENSO.
@end

@script bimba1
say bimba MIO NONNO DICE CHE I MULINI GIRANO PER FARE IL VENTO. IO DICO CHE E' IL VENTO CHE FA GIRARE I MULINI. LITIGHIAMO OGNI GIORNO.
@end

@script studente1
say studente IO STUDIO INGEGNERIA A PALERMO. LO SAPETE CHE LO SCIROCCO PORTA LA SABBIA DAL DESERTO? PERO' QUESTO SCIROCCO HA UNA RISATA STRANA.
@end

@script ev_saline
say O LE SALINE. VEDETE I MUCCHI DI SALE CREPATI? COL MARTELLO SI ROMPONO. E LE LEVE APRONO LE CHIUSE DEI CANALI: MARTELLATA ANCHE LI'.
@end

@script ev_scarab
music BOSS
say O LO SCARABEO DELLE SALINE! HA LO SPICCHIO INCASTRATO NEL GUSCIO: E' PER QUESTO CHE BRILLA!
say G SCUSI, SIGNOR SCARABEO, CI RESTITUIREBBE LO SPICCHIO? E' UNA QUESTIONE DI PATRIMONIO REGIONALE.
say O NON MI PARE MOLTO D'ACCORDO. VOLA: IL MARTELLO NON LO PRENDE, MA I VOSTRI ATTACCHI SI'!
battle g_scarab
flag 26
piece
music TOWN
say O IL PRIMO SPICCHIO! CHE PROFUMO DI ZAFFERANO...
say M UNO SU QUATTRO! IL PROSSIMO?
say O L'ETNA. L'AUTOBUS PER NASO PASSA DAL BORGO: TORNIAMO INDIETRO A OVEST, VERSO IL BORGO, E PRENDIAMOLO. SI FERMA IN FONDO ALLA PIAZZA.
@end

@script ev_bus_naso
say O L'AUTOBUS PER NASO! PRONTI? DA LI' SI SALE VERSO L'ETNA.
warp naso_bosco 2 9
@end

@script ev_naso
music FIELD
say O IL BOSCO DI NASO... SENTITE ODORE DI BRUCIATO? QUALCUNO HA DATO FUOCO AI CESPUGLI.
say G CE N'E' UNO PROPRIO IN MEZZO AL SENTIERO. E NOI NON ABBIAMO ACQUA, A PARTE QUELLA DELLA BORRACCIA. CHE E' FINITA.
say O LAGGIU' C'E' QUALCUNO CON UN ANNAFFIATOIO... NON E' ANDREA?
@end

@script andreas1
say andreas RAGAZZI! VI GIURO CHE NON SONO STATO IO. ERO QUI CHE ANNAFFIAVO L'ORTO DI MIA ZIA E E' PASSATO UN TURBINE CHE RIDEVA E HA ACCESO TUTTO.
say M POLVERINO! LAVORA PER IL CONTE SCIROCCO. DOBBIAMO ARRIVARE ALL'ETNA.
say andreas ALLORA VI SERVE QUESTA: LA PISTOLA AD ACQUA DEL MIO CUGINO. TIENE DIECI LITRI E HA IL MIRINO. GIUSEPPE, TU HAI GIA' LA MIRA BUONA.
learn 2
say G IO HO LA MIRA BUONA SOLO CON LE PATATINE NEL CESTINO. MA CI PROVO.
say andreas E SE VEDETE UN BERSAGLIO ROSSO, SPARATECI: IN QUESTA ZONA APRONO I CANCELLI. NON CHIEDETEMI PERCHE', QUI FUNZIONA COSI'.
flag 30
@end

@script andreas2
say andreas IO RESTO A SPEGNERE I CESPUGLI. CON IL TOTEM. CHE NON SERVE A SPEGNERE NIENTE, MA FA SCENA.
@end

@script ev_polv2
music BOSS
actor polverino polverino 34 8 6
say P EH, EH, EH! RIECCOMI! E QUESTA VOLTA HO PORTATO I MIEI CUGINI VORTICINI!
say M POLVERINO! SEI TU CHE HAI DATO FUOCO AL BOSCO!
say P IO? MA FIGURATI. IO HO SOLO... SOFFIATO SUL FUOCO. E' DIVERSO. AVANTI, VORTICINI, A TURBINE!
hide polverino
battle g_polv2
music FIELD
say P GRRR... IL CONTE MI FARA' SPOLVERARE I SUOI MANTELLI PER UN MESE. ADDIO, MOCCIOSI!
say O CORAGGIO, IL CRATERE E' VICINO. SENTO LO SPICCHIO: FA CALDO... ANCHE PIU' DEL SOLITO.
@end

@script ev_magmus
music BOSS
say O LORD MAGMUS! LO SPICCHIO E' CADUTO NEL SUO CRATERE E LUI CI SI E' AFFEZIONATO.
say G E' QUELLO DEL VULCANO DI NASO? CI SIAMO GIA' CONOSCIUTI, NELL'ALTRA STORIA.
say O NELL'ALTRA STORIA? NON SO DI COSA PARLI. PREPARATEVI: TIRA PALLE DI FUOCO, SALTATELE!
battle g_magmus
flag 34
piece
music FIELD
say O IL SECONDO SPICCHIO! MAGMUS SI E' CALMATO: HA DETTO CHE SI ERA SOLO ACCESO UN PO'.
say O IL TERZO SPICCHIO E' VOLATO VERSO PALERMO. IL TRENO PARTE DALLA STAZIONE QUI SOTTO. ANDIAMO!
warp palermo_ballaro 19 14
@end

@script ev_palermo
music TOWN
say O PALERMO! IL MERCATO DI BALLARO'! SENTITE CHE VOCI?
say venditore "PANE E PANELLE! ARANCINE CALDE! PESCE FRESCO CHE ANCORA PARLA!"
say M LO SPICCHIO E' VOLATO A UNIPA, LA NOSTRA UNIVERSITA'. L'INGRESSO E' IN FONDO ALLA PIAZZA.
say G PRIMA FACCIAMO SCORTA. NON SI VA A LEZIONE A STOMACO VUOTO. E' IL REGOLAMENTO.
@end

@script andreag1
say andreag ANDREA GIORGIO, KFC DI TRAPANI, TRASFERTA SPECIALE A BALLARO'! POLLO FRITTO NO, MA ROBA BUONA SI'. E VESTITI, CHE IL CAPO NON SA.
shop palermo
@end

@script venditrice1
say venditrice ASSAGGIATE LE PANELLE! CECI, ACQUA, SALE E AMORE. IL SEGRETO E' L'AMORE. E LA FRIGGITRICE.
@end

@script ballaro1
say venditore A UNIPA STAMATTINA SONO VOLATI VIA TUTTI I COMPITI DI ANALISI. GLI STUDENTI HANNO FESTEGGIATO, I PROFESSORI NO.
@end

@script ballaro2
say studentessa IL PROF. PRINCIPATO SI E' CHIUSO IN BIBLIOTECA CON UNA COSA CHE BRILLA E NON VUOLE USCIRE. DICE CHE E' "ENERGIA POTENZIALE GRAVITAZIONALE".
@end

@script ballaro3
say bimbo LO SAPETE CHE A PALERMO SI DICE ARANCINA? A CATANIA ARANCINO. IO DICO "QUELLA COSA TONDA BUONA". COSI' VADO D'ACCORDO CON TUTTI.
@end

@script ev_unipa
music DUNGEON
say O UNIPA... SEMBRA VUOTA. I CORRIDOI SONO PIENI DI LIBRI CHE VOLANO E DISTRIBUTORI ARRABBIATI.
say G I DISTRIBUTORI SONO SEMPRE ARRABBIATI. MI HANNO MANGIATO DUE EURO L'ANNO SCORSO.
say O IL PASSAGGIO VERSO LA BIBLIOTECA HA DUE CANCELLI: UNO SI APRE CON UNA LEVA, L'ALTRO CON UN BERSAGLIO. CERCHIAMOLI.
@end

@script bidello1
say bidello IO SONO IL BIDELLO. VEDO TUTTO, SO TUTTO, NON DICO NIENTE. ...LA LEVA E' A OVEST, DOPO IL BUCO. IL BERSAGLIO A EST, OLTRE IL BUCO LARGO. NON VE L'HO DETTO IO.
@end

@script ev_principato
music BOSS
say principato FERMI LI'! QUESTA E' UN'AULA STUDIO. E QUESTO SPICCHIO MI SERVE PER UN ESPERIMENTO SULLA CADUTA DEI GRAVI.
say M PROFESSORE, QUELLO SPICCHIO E' DI TUTTA LA SICILIA! IL VENTO DEL CONTE L'HA CONFUSA!
say principato CONFUSO IO? HO PUBBLICATO TRECENTO ARTICOLI! ...E UNO SOLO SUL VENTO. ALLORA VEDIAMO SE SUPERATE L'ESAME!
battle g_principato
flag 44
piece
music DUNGEON
say principato ...UHM. MI GIRAVA LA TESTA. COME SE QUALCUNO MI AVESSE SOFFIATO NELLE ORECCHIE. PRENDETE PURE LO SPICCHIO. E RIPASSATE LA CINEMATICA.
actor garbo garbo 20 5
say garbo UN MOMENTO, RAGAZZI. SONO IL PROF. GARBO, TEORIA DEI SEGNALI. HO ANALIZZATO IL VENTO DI QUESTI GIORNI: NON E' UN VENTO NATURALE.
say garbo E' UN SEGNALE PERIODICO, CON UNA SORGENTE PRECISA: UNA TORRE DI SABBIA SOPRA LE NUVOLE, ALL'ALTEZZA DI ERICE. LI' C'E' IL VOSTRO CONTE.
say G PROFESSORE, LEI CHE DI SOLITO CI DA' I SEGNALI ALEATORI ALL'ESAME... STAVOLTA CI AIUTA?
say garbo UNA VOLTA OGNI TANTO. NON ABITUATEVI. L'ULTIMO SPICCHIO E' CADUTO SULLE MURA DI TRAPANI. ANDATE.
hide garbo
warp trapani_mura 2 8
@end

@script ev_trapani
music FIELD
say O TRAPANI! LE MURA SUL MARE, E LASSU' ERICE TRA LE NUVOLE.
say O LO SPICCHIO E' IN FONDO ALLE MURA. SERVIRANNO TUTTI I NOSTRI TRUCCHI: SALTONE, ACQUA E MARTELLO.
@end

@script marinaio1
say marinaio AHOY! IO VENDO ROBA PER IL VIAGGIO. E VE LO DICO: IL RE TONNO STAMATTINA NUOTAVA CON UNA COSA D'ORO IN BOCCA.
shop trapani
@end

@script ev_tonno
music BOSS
say O IL RE TONNO! HA LO SPICCHIO IN BOCCA E NON LO MOLLA.
say G VOSTRA MAESTA' TONNINA, CI DAREBBE QUELLO SPICCHIO? LE OFFRIAMO IN CAMBIO... UN PANINO?
say O NON GLI PIACE IL PANE. SALTA FUORI DALL'ACQUA E VI CADE ADDOSSO: MARTELLO!
battle g_tonno
flag 52
piece
say O L'ULTIMO SPICCHIO! CE LI ABBIAMO TUTTI E QUATTRO! ORA LI RIMETTIAMO INSIEME E...
music VILLAIN
shake 30
actor conte conte 38 7 12
say C AH-AH-AH! GRAZIE MILLE, MOCCIOSI! AVETE FATTO TUTTO IL LAVORO PER ME!
say M IL CONTE SCIROCCO!
say C CHI PENSATE CHE ABBIA SOFFIATO GLI SPICCHI PROPRIO DOVE C'ERANO I MOSTRI PIU' FORTI? IO VOLEVO SOLO CHE QUALCUNO LI RACCOGLIESSE. E VOI SIETE STATI BRAVISSIMI.
sfx POWER
takepieces
say O NO! IL VENTO CI HA STRAPPATO GLI SPICCHI!
say C ADESSO VADO NELLA MIA TORRE A RIUNIRLI. QUANDO L'ARANCINA SARA' INTERA E MIA, SULLA SICILIA SOFFIERA' SOLO LO SCIROCCO. PER SEMPRE! ADDIO!
move conte 47 0 4
hide conte
music FIELD
say G E ADESSO? LA TORRE E' SOPRA LE NUVOLE. NON SI VOLA, CON IL SALTONE.
say O LA FUNIVIA DI ERICE! ARRIVA FINO ALLE NUVOLE. E DA LI', SALTO DOPO SALTO, ALLA TORRE. ANDIAMO, PALADINI!
say M PALADINI? NOI?
say O SE AVETE IL CORAGGIO DI ANDARE LASSU', SI'. PALADINI DELLA SICILIA.
warp torre 6 17
@end

@script ev_polv3
music BOSS
actor polverino polverino 18 7 6
say P ALT! QUI NON SI PASSA! IL CONTE STA RIUNENDO L'ARANCINA E NON VUOLE ESSERE DISTURBATO!
say G POLVERINO, PERCHE' LAVORI PER LUI? NON TI PAGA NEMMENO. TI TRATTA COME UNO STRACCIO.
say P ...MI DA' UNA STANZA TUTTA PER ME. E' UN RIPOSTIGLIO, MA E' MIA. BASTA CHIACCHIERE! ALL'ATTACCO!
hide polverino
battle g_polv3
music DUNGEON
actor polverino polverino 18 7 6
say P ...AVETE RAGIONE. IL CONTE NON MI HA MAI DETTO GRAZIE. NEMMENO UNA VOLTA. NEMMENO A NATALE.
say P LA CIMA E' OLTRE I DUE CANCELLI: UNA LEVA SOPRA LO STECCATO E UN BERSAGLIO SOTTO. IO... IO VADO A FARE IL VENTILATORE AL KFC. HO SENTITO CHE PAGANO.
hide polverino
@end

@script ev_finale
say O PRIMA DELL'ULTIMA BATTAGLIA... UN PO' DELLA MIA FORZA DA PALADINO. PV E PA AL MASSIMO!
heal
sfx LIFE
music VILLAIN
actor conte conte 15 6 10
actor arancina arancina 15 4 24
say C SIETE ARRIVATI FIN QUASSU'? CHE TESTARDI. GUARDATE: L'ARANCINA D'ORO, DI NUOVO INTERA. E MIA!
say M NON E' TUA! E' DI TUTTA LA SICILIA! DI CAPO D'ORLANDO, DI PACECO, DI NASO, DI PALERMO, DI TRAPANI...
say G ...E ANCHE DI CATANIA, ANCHE SE LA CHIAMANO ARANCINO.
say C BASTA! CON IL SUO POTERE IL MIO SCIROCCO NON FINIRA' MAI! VI SPAZZERO' VIA COME GRANELLI DI SABBIA!
say O E' L'ULTIMA BATTAGLIA, RAGAZZI. RICORDATE TUTTO: I TEMPI, I SALTI, IL MARTELLO. IO FACCIO IL TIFO!
battle g_conte1
music VILLAIN
shake 40
say C IMPOSSIBILE! IO... SONO IL VENTO! IL VENTO NON SI PUO' FERMARE!
sfx ROAR
say C ARANCINA D'ORO, DAMMI TUTTO IL TUO POTERE!
say O STA USANDO L'ARANCINA! ...RAGAZZI, PRENDETE LE MIE ULTIME FORZE DA PALADINO: VI RIMETTO IN PIEDI!
heal
sfx LIFE
battle g_conte2
music TOWN
say C NO... NOOO... IL MIO VENTO... SI STA SGONFIANDO...
say C ...FA FRESCO. CHE BELLO, IL FRESCO. ERA DA SECOLI CHE NON SENTIVO UN PO' DI FRESCO.
say O L'ARANCINA D'ORO! E' LIBERA! E PROFUMA DI NUOVO DI ZAFFERANO E DI SOLE!
say M CE L'ABBIAMO FATTA, GIUSEPPE!
say G SI'... E ORA POSSIAMO FARE QUEL PISOLINO?
say O PRIMA LA FESTA. TUTTA CAPO D'ORLANDO VI ASPETTA. E POI LA PASTA CON LE SARDE DI NONNA PINA. NON SI DICE DI NO ALLA NONNA.
warp capo_piazza 15 10
actor orlandino orlandino 16 7 14
actor arancina arancina 15 7 20
actor nonnafin nonna 13 9
actor paolofin paolo 18 9
actor andreasfin andreas 11 10
actor andreagfin andreag 20 10
actor francescofin francesco 9 9
actor polverino polverino 22 7 6
music ENDING
say nonna LO SAPEVO! QUESTI RAGAZZI SONO TROPPO MAGRI PER ESSERE CATTIVI E TROPPO FORTI PER ESSERE MAGRI! A TAVOLA!
say paolo E IL CONTE?
say O FA IL VENTILATORE AL KFC CON POLVERINO. ANDREA GIORGIO DICE CHE E' IL MIGLIOR VENTILATORE CHE ABBIANO MAI AVUTO.
say andreag D'ESTATE E' UN MIRACOLO. D'INVERNO LO SPEGNIAMO E LUI SI OFFENDE.
say O MATTIA, GIUSEPPE: GRAZIE. DA OGGI SIETE PALADINI DELLA SICILIA. CON I FILI O SENZA.
ending
@end
"""


# =====================================================================================================================
# checks
# =====================================================================================================================
def parse_ents(r):
    out = []
    for line in r.ents:
        p = line.split()
        out.append(p)
    return out


def ent_solid_tiles(r, flags):
    s = set()
    for p in parse_ents(r):
        k = p[0]
        x, y = int(p[1]), int(p[2])
        opts = {o.split('=')[0]: o.split('=')[1] for o in p if '=' in o and not o.startswith('alt=')}
        if 'need' in opts and int(opts['need']) not in flags:
            continue
        if 'gone' in opts and int(opts['gone']) in flags:
            continue
        if k in ("@npc", "@shop", "@chest", "@lever", "@target", "@decor"):
            s.add((x, y))
        if k == "@gate" and int(p[3]) not in flags:
            s.add((x, y))
    return s


def walkable(r, x, y, ab, solid_e):
    if not (0 <= x < r.w and 0 <= y < r.h):
        return False
    c = r.g[y][x]
    if (x, y) in solid_e:
        return False
    if c == 'r' and 'hammer' in ab:
        return True
    if c == 'f' and 'water' in ab:
        return True
    return c not in SOLID and c != '_' and c != 'F'


def reach(r, ab, flags):
    solid_e = ent_solid_tiles(r, flags)
    seen = set()
    q = deque()
    for (x, y) in r.entries:
        if walkable(r, x, y, ab, solid_e):
            q.append((x, y))
            seen.add((x, y))
    while q:
        x, y = q.popleft()
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            n = [(x + dx, y + dy)]
            # a jump over one stream / hole
            if 0 <= x + dx < r.w and 0 <= y + dy < r.h and r.g[y + dy][x + dx] == '_':
                n.append((x + 2 * dx, y + 2 * dy))
            # the big jump: up to three streams or fences
            if 'super' in ab:
                for k in range(1, 4):
                    xx, yy = x + dx * k, y + dy * k
                    if not (0 <= xx < r.w and 0 <= yy < r.h) or r.g[yy][xx] not in "_F":
                        break
                    n.append((x + dx * (k + 1), y + dy * (k + 1)))
            for (nx, ny) in n:
                if (nx, ny) not in seen and walkable(r, nx, ny, ab, solid_e):
                    seen.add((nx, ny))
                    q.append((nx, ny))
    return seen


def near(seen, x, y):
    return any((x + dx, y + dy) in seen for dx, dy in ((0, 0), (1, 0), (-1, 0), (0, 1), (0, -1)))


def water_hits(r, seen, x, y):
    stops = SOLID - set("~FRbr")
    for (sx, sy) in seen:
        if sx == x and abs(sy - y) <= 7 or sy == y and abs(sx - x) <= 7:
            ok = True
            dx = (x > sx) - (x < sx)
            dy = (y > sy) - (y < sy)
            cx, cy = sx + dx, sy + dy
            while (cx, cy) != (x, y):
                if r.g[cy][cx] in stops:
                    ok = False
                    break
                cx += dx
                cy += dy
            if ok:
                return True
    return False


def check_room(r, errors):
    ab = r.abilities
    flags = set(range(0, 100))  # story flags: all the earlier story is done
    for f in [23, 24, 25, 31, 32, 42, 43, 50, 60, 61]:
        flags.discard(f)
    # levers and targets open gates: repeat until nothing new
    for _ in range(10):
        seen = reach(r, ab, flags)
        new = False
        for p in parse_ents(r):
            if p[0] == "@lever" and int(p[3]) not in flags and near(seen, int(p[1]), int(p[2])) and 'hammer' in ab:
                flags.add(int(p[3]))
                new = True
            if p[0] == "@target" and int(p[3]) not in flags and 'water' in ab and water_hits(r, seen, int(p[1]), int(p[2])):
                flags.add(int(p[3]))
                new = True
        if not new:
            break
    seen = reach(r, ab, flags)
    for (ex, ey) in r.entries:
        one = Room(r.id, r.theme, r.music, r.arena, r.w, r.h, r.name)
        one.g, one.ents, one.entries = r.g, r.ents, [(ex, ey)]
        if not walkable(r, ex, ey, ab, ent_solid_tiles(r, flags)):
            errors.append("%s: the way in at %d,%d is on a wall" % (r.id, ex, ey))
            continue
        s1 = reach(one, ab, flags)
        for p in parse_ents(r):
            if p[0] in ("@exit", "@event"):
                x, y, w, h = int(p[1]), int(p[2]), int(p[3]), int(p[4])
                if not any((xx, yy) in s1 for yy in range(y, y + h) for xx in range(x, x + w)):
                    errors.append("%s: from %d,%d the %s at %d,%d (%s) can't be reached" % (r.id, ex, ey, p[0][1:], x, y, p[5]))
    for (kind, x, y) in r.need:
        if kind == "block":
            ok = (x, y) in seen
        else:
            ok = near(seen, x, y)
        if not ok:
            errors.append("%s: can't reach the %s at %d,%d" % (r.id, kind, x, y))
    for y in range(r.h):
        for x in range(r.w):
            if r.g[y][x] in "?!N" and (x, y) not in seen:
                errors.append("%s: the block at %d,%d can't be reached" % (r.id, x, y))
    for p in parse_ents(r):
        if p[0] in ("@foe",) and not near(seen, int(p[1]), int(p[2])):
            errors.append("%s: the enemy at %s,%s stands where nobody gets" % (r.id, p[1], p[2]))
        if p[0] in ("@chest", "@npc", "@shop") and not near(seen, int(p[1]), int(p[2])):
            errors.append("%s: the %s at %s,%s can't be reached" % (r.id, p[0][1:], p[1], p[2]))


def show(rid):
    r = [x for x in ROOMS if x.id == rid][0]
    flags = set(range(0, 100))
    for f in [23, 24, 25, 31, 32, 42, 43, 50, 60, 61]:
        flags.discard(f)
    for _ in range(10):
        seen = reach(r, r.abilities, flags)
        for p in parse_ents(r):
            if p[0] == "@lever" and near(seen, int(p[1]), int(p[2])):
                flags.add(int(p[3]))
            if p[0] == "@target" and water_hits(r, seen, int(p[1]), int(p[2])):
                flags.add(int(p[3]))
    seen = reach(r, r.abilities, flags)
    marks = {}
    for p in parse_ents(r):
        if p[0] in ("@gate", "@lever", "@target", "@chest", "@npc", "@foe", "@event", "@exit", "@decor", "@shop"):
            marks[(int(p[1]), int(p[2]))] = {"@gate": "G", "@lever": "V", "@target": "O", "@chest": "C", "@npc": "n", "@foe": "e",
                                             "@event": "E", "@exit": "X", "@decor": "d", "@shop": "$"}[p[0]]
    print(r.id, "open flags:", sorted(f for f in flags if f >= 20 and f < 100 and f in (23, 24, 25, 31, 32, 42, 43, 50, 60, 61)))
    print("    " + "".join(str(x % 10) for x in range(r.w)))
    for y in range(r.h):
        line = ""
        for x in range(r.w):
            c = marks.get((x, y), r.g[y][x])
            if (x, y) in seen and c == r.g[y][x] and c in ".,*sc=":
                c = "+"
            line += c
        print("%3d %s" % (y, line))


ACUTE = ("PERCHE'", "FINCHE'", "POICHE'", "NE'", "SE'", "BENCHE'", "AFFINCHE'", "TRENTATRE'")
KEEP = ("PO'", "MO'")


def accents(text):
    """E' -> \u00c8, PIU' -> PI\u00d9 ...: an apostrophe after a vowel at the end of a word is an accent
    (except "PO'"); after a consonant (L'ARANCINA, QUEST'ANNO) it stays."""
    import re
    grave = {'A': '\u00c0', 'E': '\u00c8', 'I': '\u00cc', 'O': '\u00d2', 'U': '\u00d9'}

    def fix(m):
        word = m.group(0)
        if word in KEEP:
            return word
        if word in ACUTE:
            return word[:-2] + '\u00c9'
        return word[:-2] + grave[word[-2]]
    return re.sub(r"[A-Z]*[AEIOU]'(?![A-Z])", fix, text)


def main():
    global SCRIPTS
    SCRIPTS = "\n".join(accents(l) if l.strip().split(" ")[0] in ("say", "note", "page") else l for l in SCRIPTS.split("\n"))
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
    # every way into a room: its own start, the exits of the other rooms, the warps of the scripts
    for r in ROOMS:
        for o in ROOMS:
            for p in parse_ents(o):
                if p[0] == "@exit" and p[5] == r.id and (int(p[6]), int(p[7])) not in r.entries:
                    r.entries.append((int(p[6]), int(p[7])))
        for line in SCRIPTS.split("\n"):
            w = line.split()
            if len(w) == 4 and w[0] == "warp" and w[1] == r.id and (int(w[2]), int(w[3])) not in r.entries:
                r.entries.append((int(w[2]), int(w[3])))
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
    for r in ROOMS:
        rows = r.rows()
        for y, row in enumerate(rows):
            bad = set(row) - VALID
            if bad:
                errors.append("%s row %d: bad chars %s" % (r.id, y, bad))
        for p in parse_ents(r):
            k = p[0]
            if k == "@exit":
                if p[5] not in ids:
                    errors.append("%s: exit to unknown room %s" % (r.id, p[5]))
                else:
                    t = [x for x in ROOMS if x.id == p[5]][0]
                    tx, ty = int(p[6]), int(p[7])
                    if not walkable(t, tx, ty, {"hammer", "super", "water"}, set()):
                        errors.append("%s: exit lands on a wall in %s at %d,%d (%s)" % (r.id, t.id, tx, ty, t.g[ty][tx]))
            if k in ("@npc", "@shop", "@sign", "@event"):
                sc = p[4] if k in ("@npc", "@shop") else p[3] if k == "@sign" else p[5]
                if sc not in scripts:
                    errors.append("%s: no script %s" % (r.id, sc))
                for o in p:
                    if o.startswith("alt=") and o.split(":")[1] not in scripts:
                        errors.append("%s: no script %s" % (r.id, o))
            if k == "@shop" and p[5] not in shops:
                errors.append("%s: no shop %s" % (r.id, p[5]))
            if k == "@foe" and p[3] not in groups:
                errors.append("%s: no group %s" % (r.id, p[3]))
        check_room(r, errors)
    for sid, lines in scripts.items():
        for l in lines:
            w = l.split()
            if w[0] == "battle" and w[1] not in groups:
                errors.append("script %s: no group %s" % (sid, w[1]))
            if w[0] == "warp" and w[1] not in ids:
                errors.append("script %s: no room %s" % (sid, w[1]))
            if w[0] == "shop" and w[1] not in shops:
                errors.append("script %s: no shop %s" % (sid, w[1]))
            if w[0] not in ("say", "note", "page", "wait", "flag", "unflag", "give", "learn", "piece", "takepieces", "heal", "battle",
                            "actor", "move", "hide", "face", "emote", "music", "sfx", "shake", "warp", "cam", "shop", "save", "ending"):
                errors.append("script %s: unknown command %s" % (sid, w[0]))
    if errors:
        for e in errors:
            print("ERROR", e)
        sys.exit(1)
    # the text file
    out = ["#! Uniparty RPG: the story. Made by tools/genquest.py: edit that file, not this one."]
    for r in ROOMS:
        out.append("@room %s %s %s %d %s" % (r.id, r.theme, r.music, r.arena, r.name))
        out += r.rows()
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
        s = s.replace("\\u2192", "→").replace("\\u2190", "←")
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
