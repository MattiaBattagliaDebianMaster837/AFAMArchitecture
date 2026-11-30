package it.pixelquest.core;

/**
 * The player. Shared moves for every hero: walk, run (stick pushed to the edge), variable jump,
 * spin jump (B), automatic wall slide + wall jump (A), running triple jump ending in a somersault.
 * C: hero ability (punch / pistol / gold coin / totem bat / soccer ball), boosted by fire and ice flowers.
 * S: special move, available when the energy bar (filled by defeating enemies) is full.
 */
public final class Player extends Entity {
    public static final int MAX_HP = 3, ENERGY_MAX = 100;
    static final float GRAV_HOLD = 0.25f, GRAV = 0.6f, MAX_FALL = 6.5f;

    public final Hero hero;
    public final int upg;
    public int hp = MAX_HP, invuln, starT, hurtT;
    public boolean dying;
    int deathT;

    // movement state
    int coyote, jumpBuf, spinBuf, chain, chainWindow, wallLock, wallStick, pushAway, jumpHoldMin;
    public boolean spinning, flipping, skidding, running, wallSliding, autoWalk;
    public int wallDir;
    float flipAngle;
    Entity riding;
    float prevBottom;
    boolean wasOnGround;
    int lastVxSign;

    // ability
    public int power;                 // Combat.NONE / FIRE / ICE
    public int actT, cd, cdTime;
    public int charges, maxCharges, rechargeT, rechargeTime;
    boolean batch;
    int comboUsed, comboMax, comboTimer;
    int curPunch;
    float reach;
    float ballSpeed;
    int ballBounces;
    boolean bigBat;
    /** turtle shell being carried (kicked with C) */
    public Uni.Shell carrying;
    /**
     * Andrea Giorgio: what the tail caught (an enemy, an enemy shot, a shell), out of the level until he throws it
     * with C; and whether the tail is lashing (only a real whip catches things, not the throw)
     */
    public Entity tailHeld;
    boolean whipping;
    // special
    public float energy;
    public int specialT;
    /** Mattia's special: the jumps left in mid air (the Super Saiyan has a double jump) */
    int airJumps;
    /** Mattia's special: charge ("KA-ME-HA-ME-HA"), then the beam; 10 more seconds of golden hair afterwards */
    /**
     * Mattia's special: Super Saiyan for 8 seconds. Punches 3 times as strong (twice on bosses), stomps twice, higher
     * jumps, faster, a double jump (a triple one in battle, with the spin of B). A burst of flames as he transforms.
     */
    static final int SSJ_T = 480, SSJ_AURA = 40;
    static final float SSJ_RUN = 1.25f, SSJ_JUMP = 1.15f;

    // ---- Andrea Giorgio's monkey tail
    /** hanging by the tail: 0 = no, 1 = from a bar (moves along it), 2 = from a hook (swings) */
    public int hang;
    /** where the tail holds on; swing angle (0 = straight down, positive = to the right) and its speed */
    float ancX, ancY, swA, swW;
    /** battle: the rival held by Andrea Giorgio's tail, the one holding this fighter, and the timers of the hold */
    public Player holding, heldBy;
    int holdT, punchT, grabCool;
    /** the last place he stood on solid ground (once the level is won, a sea or a pit puts him back there) */
    float safeX, safeY;
    /** frames before the tail can hold on again (after letting go), and before it can take the same one again */
    int hangCool, sameCool;
    /** the hook or bar just let go of (tile index) */
    int lastHold = -1;
    /** from the hook to the middle of the body, and the reach of the whip */
    static final float SWING_R = 22, WHIP = 28;
    /** Andrea Giorgio's special: the bucket of fried chicken (frames) */
    static final int BUCKET_T = 240;

    int anim;
    int frameIdx = HeroArt.IDLE0;

    // ---- battle mode (Smash-like): damage percentage, stocks, KO / respawn, CPU
    /** damage percentage: the higher it is, the farther hits send this fighter flying */
    public float dmg;
    public int stocks, koT, slot, kos, falls, place, frozenT;
    /** one spin jump in mid air (B) to get back to the arena; restored on landing or on a wall */
    public int airSpins = 1;
    public boolean cpu, out;
    /** outfit: 0 = the usual clothes, 1-2 = other colours (the same hero twice in a battle) */
    public int alt;
    /** damage dealt to the others (results screen) */
    public float dealt;
    public Player lastHitBy;
    public int lastHitT;
    /** ground under this hero (the level only remembers the last mover) */
    byte groundT;
    static final Input NO_INPUT = new Input();

    public Player(Level L, Hero hero, float x, float y) {
        this(L, hero, x, y, L.battle != null ? Battle.UPG : L.game.save.upgrade(hero.id));
        if (L.battle == null) {
            power = L.game.carryPower;
            energy = L.game.carryEnergy;
        }
    }

    /** A hero with the given upgrade level (battle; the friend's hero in a co-op level), no flower, no energy. */
    public Player(Level L, Hero hero, float x, float y, int upg) {
        this.L = L;
        this.hero = hero;
        this.x = x;
        this.y = y;
        safeX = x;
        safeY = y;
        w = 10;
        h = 22;
        facing = 1;
        boolean battle = L.battle != null;
        this.upg = upg;
        power = Combat.NONE;
        energy = 0;
        switch (hero.ability_) {
            case Hero.PUNCH:
                cdTime = upg >= 2 ? 15 : 24;
                comboMax = upg >= 1 ? 2 : 1;
                reach = upg >= 2 ? 21 : 16;
                break;
            case Hero.GUN:
                maxCharges = 2 + upg;
                batch = true;
                rechargeTime = battle ? 200 : 600;
                break;
            case Hero.COIN:
                maxCharges = upg >= 1 ? 2 : 1;
                rechargeTime = upg >= 2 ? 100 : 150;
                break;
            case Hero.BAT:
                cdTime = upg >= 2 ? 36 : 60;
                bigBat = upg >= 1;
                break;
            case Hero.TAIL: // upgrades: a longer tail (whip and hooks), then a faster one with stronger throws
                cdTime = upg >= 2 ? 14 : 22;
                reach = upg >= 1 ? 36 : WHIP;
                break;
            default:
                maxCharges = upg >= 1 ? 2 : 1;
                rechargeTime = 150;
                ballBounces = upg >= 2 ? 5 : 3;
                ballSpeed = upg >= 2 ? 4.8f : 4.0f;
                break;
        }
        charges = maxCharges;
    }

    // ------------------------------------------------------------------ update
    public void update(Input in) {
        t++;
        if (L.battle != null) {
            if (out) return;
            if (koT > 0) {
                if (--koT == 0) L.battle.respawn(this);
                return;
            }
            if (lastHitT > 0 && --lastHitT == 0) lastHitBy = null;
            if (frozenT > 0) frozenT--;
            if (grabCool > 0) grabCool--;
            // launched by a hit (hitstun) or frozen: no control
            if (hurtT > 0 || frozenT > 0) in = NO_INPUT;
        }
        if (dying) {
            deathT++;
            if (deathT > 30) {
                vy = Math.min(vy + 0.35f, 7);
                y += vy;
            }
            return;
        }
        prevBottom = bottom();
        if (invuln > 0) invuln--;
        if (starT > 0) {
            starT--;
            if (starT == 0 && L.battle == null) L.game.audio.music(L.arenaLocked ? Music.BOSS : L.def.music);
            if (t % 4 == 0) L.spawn(new Ents.Sparkle(x + (t * 7 % w), y + (t * 5 % h)));
        }
        if (power != Combat.NONE && t % 7 == 0)
            L.spawn(new Combat.Ember(x + (t * 3) % w, y + 4 + (t * 5) % 14, power == Combat.FIRE ? 0xFFFF9A2A : 0xFFDFF8FF));
        if (hurtT > 0) hurtT--;
        if (actT > 0) actT--;
        if (cd > 0) cd--;
        if (comboTimer > 0 && --comboTimer == 0) comboUsed = 0;
        rechargeTick();
        specialTick();
        boolean ssj = superSaiyan();
        if (heldBy != null && heldTick(in)) { // held in a tail: only struggling
            animate();
            return;
        }
        if (holding != null) { // holding a rival with the tail: punches and a throw
            holdTick(in);
            animate();
            return;
        }
        if (hero.ability_ == Hero.TAIL) {
            if (hangCool > 0) hangCool--;
            if (sameCool > 0) sameCool--;
            if (onGround) sameCool = 0;
            if (hang != 0) { // hanging by the tail: its own moves
                hangTick(in);
                if (in.sP && !autoWalk) {
                    if (energy >= ENERGY_MAX && specialT == 0) startSpecial();
                    else Sfx.play(Sfx.EMPTY);
                }
                if (y > L.th * Level.T + 24) die();
                animate();
                return;
            }
        }

        // ride platforms
        if (riding != null) {
            if (riding.dead) riding = null;
            else {
                x += riding.pdx;
                y += riding.pdy;
                if (riding.pdx != 0) L.moveX(this, 0.001f * Math.signum(riding.pdx));
            }
        }

        int dir = in.dir();
        boolean runHeld = in.runHeld();
        if (autoWalk) { // the walk after the level is won: it stops at an edge (a sea, a fryer, a pit)
            float fx = right() + 2;
            dir = !onGround || L.solidAt(fx, bottom() + 2) ? 1 : 0;
            runHeld = false;
        }
        if (hurtT > 10 || wallLock > 0) dir = wallLock > 0 ? 0 : dir;
        if (wallLock > 0) wallLock--;

        boolean onIce = onGround && groundT == Level.ICE;
        // ---------------------------------------------------------- horizontal
        float max = (runHeld ? hero.run : hero.walk) * (ssj ? SSJ_RUN : 1);
        running = runHeld && dir != 0;
        skidding = false;
        float acc;
        if (onGround) acc = Math.abs(vx) < hero.walk ? 0.24f : 0.17f;
        else acc = 0.17f;
        float dec = onGround ? 0.28f : 0.05f;
        if (onIce) {
            acc *= 0.35f;
            dec = 0.03f;
        }
        if (actT > 8 && onGround && (hero.ability_ == Hero.PUNCH || hero.ability_ == Hero.BAT)) dir = 0;
        if (dir != 0) {
            if (onGround && vx * dir < 0 && Math.abs(vx) > 0.6f) {
                vx += dir * (onIce ? 0.1f : 0.45f);
                skidding = true;
                if (t % 4 == 0) L.spawn(new Ents.Dust(cx() - dir * 4, bottom()));
                if (t % 10 == 0) Sfx.play(Sfx.SKID);
            } else if (vx * dir < max) {
                if (onGround && !onIce && vx * dir < 0.8f) vx = dir * Math.min(0.8f, max);
                vx += dir * acc;
                if (vx * dir > max) vx = max * dir;
            } else if (vx * dir > max) {
                vx -= dir * Math.min(dec * 0.5f, vx * dir - max);
            }
            if (!skidding && (onGround || wallLock == 0)) facing = dir;
        } else {
            if (Math.abs(vx) <= dec) vx = 0;
            else vx -= Math.signum(vx) * dec;
        }
        if (vx != 0) lastVxSign = vx > 0 ? 1 : -1;

        // ---------------------------------------------------------------- jumps
        // generous buffers: a press slightly before landing / just after leaving a ledge still jumps
        if (in.aP) jumpBuf = 9;
        if (in.bP) spinBuf = 9;
        if (onGround) {
            coyote = 7;
            if (chainWindow > 0) chainWindow--;
            else chain = 0;
        } else if (coyote > 0) coyote--;
        boolean canGroundJump = onGround || coyote > 0;
        if (onGround) airSpins = 1;
        if (onGround || wallSliding) airJumps = 1;
        if (jumpBuf > 0 && canGroundJump) doJump(false);
        else if (spinBuf > 0 && canGroundJump) doJump(true);
        // Super Saiyan: A in mid air is a second jump
        else if (ssj && in.aP && !onGround && wallDir == 0 && airJumps > 0) airJump();
        // battle: B in mid air (also sliding down the side of the arena) is the recovery spin, up along the wall
        else if (L.battle != null && spinBuf > 0 && jumpBuf == 0 && !onGround && airSpins > 0) airSpin(dir);
        else if ((jumpBuf > 0 || spinBuf > 0) && !onGround && wallDir != 0) wallJump(spinBuf > 0 && jumpBuf == 0);
        if (jumpBuf > 0) jumpBuf--;
        if (spinBuf > 0) spinBuf--;

        // -------------------------------------------------------------- gravity
        boolean hold = spinning ? (in.b || in.a) : in.a;
        if (autoWalk) hold = false;
        if (jumpHoldMin > 0) {
            jumpHoldMin--;
            hold = true;
        }
        float g = ((vy < 0 && hold) ? GRAV_HOLD : GRAV) * L.gravMul;
        vy = Math.min(vy + g, MAX_FALL);
        if (wallSliding && vy > 1.3f) vy = 1.3f;

        // ------------------------------------------------------------- movement
        wasOnGround = onGround;
        boolean wasRiding = riding != null;
        L.move(this, vx, vy);
        groundT = L.groundTile;
        if (hitL || hitR) {
            if (Math.abs(vx) > 2.4f && onGround) Sfx.play(Sfx.BUMP);
            vx = 0;
        }
        riding = null;
        if (vy >= 0) {
            for (Entity e : L.ents) {
                if (!e.platform || e.dead) continue;
                if (x + w <= e.x || x >= e.x + e.w) continue;
                float top = e.y;
                if (prevBottom <= top + 1 + Math.max(0, e.pdy) + (wasRiding ? 2 : 0) && bottom() >= top - 0.01f) {
                    y = top - h;
                    vy = 0;
                    onGround = true;
                    riding = e;
                    groundT = Level.STONE;
                    if (e instanceof Ents.Platform) ((Ents.Platform) e).stepped();
                    break;
                }
            }
        }
        if (onGround && !wasOnGround) land();
        if (onGround && riding == null && L.solidAt(cx(), bottom() + 1)) {
            safeX = x;
            safeY = y;
        }
        // conveyor belts carry the hero
        if (onGround && riding == null && (groundT == Level.CONV_L || groundT == Level.CONV_R))
            L.moveX(this, groundT == Level.CONV_L ? -1.2f : 1.2f);
        if (L.battle == null) { // in battle the arena is open: fly off the sides and it's a KO
            if (x < 0) {
                x = 0;
                vx = 0;
            }
            if (x + w > L.tw * Level.T) {
                x = L.tw * Level.T - w;
                vx = 0;
            }
        }

        // -------------------------------------------------------------- walls
        wallDir = 0;
        if (!onGround) {
            if (touchingWall(-1)) wallDir = -1;
            else if (touchingWall(1)) wallDir = 1;
        }
        if (wallDir != 0 && vy > 0 && !onGround) {
            if (dir == wallDir || lastVxSign == wallDir || wallStick > 0) wallStick = 1;
            if (dir == -wallDir) pushAway++;
            else pushAway = 0;
            if (pushAway > 8) wallStick = 0;
        } else {
            wallStick = 0;
            pushAway = 0;
        }
        boolean wasSliding = wallSliding;
        wallSliding = wallStick > 0 && wallDir != 0 && vy > 0;
        if (wallSliding) airSpins = 1;
        if (wallSliding) {
            facing = wallDir;
            spinning = false;
            flipping = false;
            if (!wasSliding) chain = 0;
            if (t % 6 == 0) L.spawn(new Ents.Dust(wallDir > 0 ? right() : x, y + 4));
        }

        if (flipping) flipAngle += 0.24f * facing;

        // the tail catches a hook or a bar it passes close to (not while pressing down)
        if (hero.ability_ == Hero.TAIL && !onGround && hangCool == 0 && !in.down() && hurtT == 0 && !dying) grab(false);
        if (hang != 0) {
            animate();
            return;
        }

        // ------------------------------------------------------- ability (C)
        if (in.cP && !autoWalk) useAbility();
        if (hero.ability_ == Hero.PUNCH && actT >= 5 && actT <= 14) punchHits();
        if (hero.ability_ == Hero.BAT && actT >= 6 && actT <= 14) batHits();
        if (hero.ability_ == Hero.TAIL && whipping && actT >= 4 && actT <= 11) whipHits();
        if (actT == 0) whipping = false;

        // ---------------------------------------------------------- special (S)
        if (in.sP && !autoWalk) {
            if (energy >= ENERGY_MAX && specialT == 0) startSpecial();
            else Sfx.play(Sfx.EMPTY);
        }

        if (y > L.th * Level.T + 24) die();

        animate();
    }

    // ================================================================ ability
    private void rechargeTick() {
        if (maxCharges <= 0 || charges >= maxCharges) {
            rechargeT = 0;
            return;
        }
        if (rechargeT <= 0) rechargeT = rechargeTime;
        if (--rechargeT == 0) {
            if (batch) charges = maxCharges;
            else charges++;
            Sfx.play(Sfx.RELOAD);
        }
    }

    /** Remaining reload as 0..1 (for the HUD). */
    public float reloadFrac() {
        if (maxCharges > 0) return charges >= maxCharges ? 0 : rechargeT / (float) rechargeTime;
        return cdTime > 0 ? cd / (float) cdTime : 0;
    }

    private void useAbility() {
        if (carrying != null) {
            carrying.kick(this);
            actT = 12;
            return;
        }
        switch (hero.ability_) {
            case Hero.PUNCH:
                if (cd > 0) return;
                actT = 18;
                curPunch = ++L.punchId;
                comboUsed++;
                if (comboUsed < comboMax) {
                    cd = 7;
                    comboTimer = 24;
                } else {
                    cd = cdTime;
                    comboUsed = 0;
                }
                Sfx.play(Sfx.PUNCH);
                if (onGround) vx += facing * 0.8f;
                if (power != Combat.NONE) shoot(Combat.PShot.orb(cx() + facing * 10, y + 10, facing, power));
                break;
            case Hero.GUN:
                if (cd > 0) return;
                cd = 12;
                if (charges <= 0) {
                    Sfx.play(Sfx.EMPTY);
                    return;
                }
                charges--;
                actT = 14;
                shoot(Combat.PShot.bullet(facing > 0 ? right() + 5 : x - 5, y + 11, facing, power));
                L.spawn(new Ents.Flash(facing > 0 ? right() + 6 : x - 6, y + 11));
                Sfx.play(Sfx.SHOOT);
                if (onGround) vx -= facing * 0.6f;
                break;
            case Hero.COIN:
                if (cd > 0) return;
                cd = 10;
                if (charges <= 0) {
                    Sfx.play(Sfx.EMPTY);
                    return;
                }
                charges--;
                actT = 14;
                shoot(Combat.PShot.coin(cx() + facing * 8, y + 6, facing, vx, power));
                // the banknotes are a real attack: they cut every enemy around him
                Combat.PShot.cashBurst(L, cx() + facing * 4, y + 9, facing, power, upg, this);
                Sfx.play(Sfx.COIN);
                break;
            case Hero.BAT:
                if (cd > 0) return;
                actT = 18;
                cd = cdTime;
                curPunch = ++L.punchId;
                Sfx.play(Sfx.SPIN);
                if (power != Combat.NONE) shoot(Combat.PShot.orb(cx() + facing * 12, y + 8, facing, power));
                break;
            case Hero.TAIL:
                // in the air, near a hook or a bar: C throws the tail at it
                if (!onGround && grab(true)) return;
                if (tailHeld != null) { // what the tail caught: thrown at the others
                    throwHeld();
                    return;
                }
                if (cd > 0) return;
                whip();
                break;
            default: // BALL
                if (cd > 0) return;
                cd = 10;
                if (charges <= 0) {
                    Sfx.play(Sfx.EMPTY);
                    return;
                }
                charges--;
                actT = 16;
                shoot(Combat.PShot.ball(cx() + facing * 9, bottom() - 6, facing, ballSpeed, ballBounces, power));
                Sfx.play(Sfx.KICK);
                break;
        }
    }

    /** Spawn a shot thrown by this hero (in battle it hits the other fighters, never its owner). */
    void shoot(Combat.PShot s) {
        s.owner = this;
        L.spawn(s);
    }

    private void punchHits() {
        float hx = facing > 0 ? right() - 2 : x - reach + 2, hy = y + 5;
        float hw = reach, hh = 12;
        for (int i = 0; i < L.ents.size(); i++) {
            Entity e = L.ents.get(i);
            if (e.dead || e.hitStamp == curPunch || !Combat.target(e)) continue;
            if (!e.overlaps(hx, hy, hw, hh)) continue;
            e.hitStamp = curPunch;
            boolean ssj = superSaiyan(); // Super Saiyan: 3 times as strong (twice on a boss)
            if (Combat.hit(L, e, ssj ? 6 : 2, ssj ? 2 : 1, power, PUNCH, false, cx())) {
                L.spawn(new Ents.Impact(facing > 0 ? hx + hw - 4 : hx + 4, hy + 6));
                L.shake = Math.max(L.shake, 4);
                Sfx.play(Sfx.HIT);
            }
        }
        if (L.battle != null) L.battle.melee(this, hx, hy, hw, hh, curPunch, superSaiyan() ? Battle.SSJ_PCT : Battle.PUNCH_PCT,
                superSaiyan() ? Battle.SSJ_KB : Battle.PUNCH_KB, power);
        int c = (int) Math.floor((facing > 0 ? hx + hw : hx) / Level.T);
        int r = (int) Math.floor((hy + hh / 2) / Level.T);
        byte tl = L.tile(c, r);
        if (tl == Level.BRICK || tl == Level.QBLOCK) {
            L.hitBlock(c, r, false);
            L.spawn(new Ents.Impact(c * Level.T + (facing > 0 ? 2 : 14), r * Level.T + 8));
            actT = Math.min(actT, 4);
        }
    }

    /** Totem bat swing: reflects enemy projectiles, launches enemies, smashes bricks. */
    private void batHits() {
        float bw = bigBat ? 30 : 24, bh = bigBat ? 32 : 26;
        float hx = facing > 0 ? cx() : cx() - bw, hy = bottom() - bh - 2;
        for (int i = 0; i < L.ents.size(); i++) {
            Entity e = L.ents.get(i);
            if (L.battle != null && e instanceof Combat.PShot && !e.dead && e.hitStamp != curPunch && e.overlaps(hx, hy, bw, bh)) {
                Combat.PShot s = (Combat.PShot) e; // battle: bat a rival's shot back at them
                if (s.owner != null && s.owner != this) {
                    s.hitStamp = curPunch;
                    s.reflectBy(this, facing);
                    L.spawn(new Ents.Impact(s.cx(), s.cy()));
                    Sfx.play(Sfx.HIT);
                }
                continue;
            }
            if (e.dead || e.hitStamp == curPunch || !Combat.target(e)) continue;
            if (!e.overlaps(hx, hy, bw, bh)) continue;
            e.hitStamp = curPunch;
            L.spawn(new Ents.Impact(e.cx(), e.cy()));
            L.shake = Math.max(L.shake, 5);
            Sfx.play(Sfx.HIT);
            if (e.projectile) {
                // send it back where it came from
                e.dead = true;
                L.spawn(Combat.PShot.reflect(e, facing));
            } else if (e.boss) {
                Combat.hit(L, e, 2, bigBat ? 2 : 1, power, PUNCH, false, cx());
            } else if (e instanceof Ents.Enemy) {
                Ents.Enemy en = (Ents.Enemy) e;
                if (en.frozen > 0 || power != Combat.NONE || en.hp > 2) {
                    en.damage(2, PUNCH, power);
                } else {
                    // knocked flying: the enemy becomes a projectile that hits others
                    en.enemy = false;
                    L.onKill(en);
                    en.dead = true;
                    L.spawn(Combat.PShot.batted(en, facing));
                }
            } else Combat.hit(L, e, 2, 1, power, PUNCH, false, cx());
        }
        if (L.battle != null) L.battle.melee(this, hx, hy, bw, bh, curPunch, Battle.BAT_PCT, Battle.BAT_KB, power);
        // smash the first brick along the swing, from the hero's front to the tip of the bat
        // (checking only the tip column missed a wall the hero was standing right against)
        int c0 = (int) Math.floor((facing > 0 ? right() - 1 : x + 1) / Level.T);
        int c1 = (int) Math.floor((facing > 0 ? hx + bw : hx) / Level.T);
        outer:
        for (int c = c0; facing > 0 ? c <= c1 : c >= c1; c += facing > 0 ? 1 : -1)
            for (int r = (int) (hy / Level.T); r <= (int) ((hy + bh - 1) / Level.T); r++) {
                byte tl = L.tile(c, r);
                if (tl == Level.BRICK || tl == Level.QBLOCK) {
                    L.hitBlock(c, r, false);
                    break outer;
                }
            }
    }

    // ================================================================ special
    public void addEnergy(float e) {
        if (specialT > 0) return;
        boolean wasFull = energy >= ENERGY_MAX;
        energy = Math.min(ENERGY_MAX, energy + e);
        if (!wasFull && energy >= ENERGY_MAX && !cpu) {
            Sfx.play(Sfx.CHECK);
            L.spawn(new Ents.FloatText(cx(), y - 8, "SPECIALE PRONTA!", 0xFFFFE070));
        }
    }

    private void startSpecial() {
        energy = 0;
        invuln = Math.max(invuln, 50);
        L.shake = Math.max(L.shake, 8);
        L.banner = hero.special + "!";
        L.bannerT = 70;
        Sfx.play(Sfx.POWER);
        switch (hero.ability_) {
            case Hero.PUNCH: // Super Saiyan: stronger, faster, higher jumps and a double jump for a while
                specialT = SSJ_T;
                airJumps = 1;
                for (int k = 0; k < 12; k++) L.spawn(new Ents.Sparkle(x - 4 + (k * 7) % 18, y - 6 + (k * 5) % 26));
                break;
            case Hero.TAIL: // the bucket of fried chicken
                specialT = BUCKET_T;
                break;
            case Hero.GUN:
                specialT = 330;
                L.spawn(new Combat.Henchman(this, -1));
                L.spawn(new Combat.Henchman(this, 1));
                break;
            case Hero.COIN:
                specialT = 170;
                break;
            case Hero.BAT:
                specialT = 270;
                L.spawn(new Combat.TotemSpirit(this));
                break;
            default:
                actT = 16;
                specialT = 60;
                shoot(Combat.PShot.giant(cx() + facing * 20, bottom() - 16, facing));
                Sfx.play(Sfx.KICK);
                break;
        }
    }

    /** Mattia is a Super Saiyan (his special). */
    public boolean superSaiyan() {
        return hero.ability_ == Hero.PUNCH && specialT > 0;
    }

    /** Super Saiyan: a second jump in mid air, with a golden flash. */
    private void airJump() {
        airJumps--;
        vy = -hero.jump * SSJ_JUMP * 0.95f;
        jumpHoldMin = 5;
        spinning = flipping = false;
        chain = 0;
        jumpBuf = 0;
        for (int k = 0; k < 5; k++) L.spawn(new Combat.Ember(cx() - 6 + k * 3, bottom(), 0xFFFFE070));
        Sfx.play(Sfx.JUMP2);
    }

    private void specialTick() {
        if (specialT <= 0) return;
        specialT--;
        if (hero.ability_ == Hero.PUNCH) { // golden sparks rising from the Super Saiyan
            if (t % 5 == 0) L.spawn(new Combat.Ember(x + (t * 7) % w, y + 2 + (t * 3) % 18, 0xFFFFE070));
            if (specialT == 60 && !cpu) L.spawn(new Ents.FloatText(cx(), y - 22, "SUPER SAIYAN: 1 SECONDO!", 0xFFFFE070));
            return;
        }
        if (hero.ability_ == Hero.TAIL) {
            // pieces of fried chicken fly out of the bucket over his head and rain down all around
            if (specialT % (L.battle != null ? 6 : 4) == 0) { // fewer in a battle (each one hits the rivals)
                int k = specialT / 4;
                float a = ((k * 37) % 17) / 16f, b = ((k * 13) % 7) / 6f;
                shoot(Combat.PShot.drumstick(cx(), y - 16, (a * 2 - 1) * 4.4f + facing * 0.8f, -4.4f - b * 2.2f));
            }
            if (specialT % 16 == 0) Sfx.play(Sfx.COIN);
            return;
        }
        if (hero.ability_ == Hero.COIN) {
            // Re Mida: a golden fountain of coins and banknotes in every direction
            if (specialT % 3 == 0) {
                double a = -Math.PI / 2 + StrictMath.sin(t * 0.7) * 1.25;
                float sp = 4.2f + (t * 7 % 10) * 0.25f;
                shoot(Combat.PShot.fountain(cx(), y + 2, (float) StrictMath.cos(a) * sp, (float) StrictMath.sin(a) * sp));
            }
            if (specialT % 5 == 0) L.spawn(new Combat.Banknote(cx(), y + 2, (float) StrictMath.sin(t) * 2.5f, -3f - (t % 3)));
            if (specialT % 4 == 0) L.spawn(new Ents.Sparkle(x + (t * 5) % 14 - 2, y + (t * 3) % 20));
            if (specialT % 12 == 0) Sfx.play(Sfx.COIN);
        }
    }

    // ================================================================ movement helpers
    private boolean touchingWall(int d) {
        float px = d < 0 ? x - 1 : right() + 0.5f;
        return L.solidAt(px, y + 5) && L.solidAt(px, bottom() - 5);
    }

    void touchTile(int c, int r) {
        if (L.tile(c, r) == Level.SPIKE) hurt(c * Level.T + 8, true);
    }

    private void doJump(boolean spin) {
        float speedFrac = Math.min(1f, Math.abs(vx) / hero.run);
        if (!spin) {
            if (chainWindow > 0 && Math.abs(vx) > hero.walk + 0.25f && chain < 2) chain++;
            else chain = 0;
        } else chain = 0;
        float jmp = hero.jump * (superSaiyan() ? SSJ_JUMP : 1);
        float v = jmp + 0.55f * speedFrac;
        if (chain == 1) v += 0.6f;
        if (chain == 2) v += 1.2f;
        if (spin) v = jmp - 0.25f + 0.3f * speedFrac;
        vy = -v;
        onGround = false;
        coyote = 0;
        jumpBuf = spinBuf = 0;
        spinning = spin;
        flipping = chain == 2;
        flipAngle = 0;
        riding = null;
        jumpHoldMin = 7;
        Sfx.play(spin ? Sfx.SPIN : chain == 2 ? Sfx.JUMP3 : chain == 1 ? Sfx.JUMP2 : Sfx.JUMP);
        if (chain == 2) L.spawn(new Ents.Dust(cx(), bottom()));
    }

    private void wallJump(boolean spin) {
        vy = -(hero.jump * (superSaiyan() ? SSJ_JUMP : 1) + 0.15f);
        vx = -wallDir * 2.7f;
        jumpHoldMin = 7;
        facing = -wallDir;
        wallLock = 11;
        wallStick = 0;
        wallSliding = false;
        chain = 0;
        spinning = spin;
        flipping = false;
        jumpBuf = spinBuf = 0;
        L.spawn(new Ents.Dust(wallDir > 0 ? right() : x, y + 12));
        Sfx.play(Sfx.WALLJUMP);
        wallDir = 0;
    }

    /** Battle only: one spin jump in mid air, with a push towards the stick, to get back on the arena. */
    private void airSpin(int dir) {
        vy = -(hero.jump + 1.2f);
        if (dir != 0) { // a push towards the stick, without cancelling the momentum of a launch
            vx += dir * 2.6f;
            if (vx * dir > 3.4f) vx = dir * 3.4f;
            facing = dir;
        }
        wallStick = 0;
        wallSliding = false;
        spinning = true;
        flipping = false;
        airSpins--;
        jumpBuf = spinBuf = 0;
        jumpHoldMin = 14;
        riding = null;
        Sfx.play(Sfx.SPIN);
        L.spawn(new Ents.Puff(cx(), bottom()));
    }

    // ================================================================ the tail
    /** Lash the tail forward: it hits enemies and breaks bricks a little farther than a punch. */
    private void whip() {
        whipping = true;
        actT = 16;
        cd = cdTime;
        curPunch = ++L.punchId;
        Sfx.play(Sfx.SPIN);
        if (power != Combat.NONE) shoot(Combat.PShot.orb(cx() + facing * 12, y + 10, facing, power));
    }

    boolean tailEmpty() {
        return tailHeld == null;
    }

    /** Every enemy but a boss (also a frozen one, an egg, a chick) and every enemy shot can be caught by the tail. */
    private static boolean tailCatches(Entity e) {
        if (e.boss) return false;
        if (e instanceof Ents.Enemy) return ((Ents.Enemy) e).ko == 0;
        if (e instanceof Uni.Shell) return ((Uni.Shell) e).state != Uni.Shell.CARRIED;
        return e.projectile && (e instanceof Ents.Shot || e instanceof Uni.UShot);
    }

    /** Throw what the tail holds: an enemy flies spinning and knocks down the others, a shot flies back. */
    private void throwHeld() {
        Entity e = tailHeld;
        tailHeld = null;
        e.x = facing > 0 ? right() + 2 : x - e.w - 2;
        e.y = y + 6;
        e.dead = false;
        whipping = false;
        if (e instanceof Uni.Shell) { // back in the level, kicked forward
            Uni.Shell sh = (Uni.Shell) e;
            sh.state = Uni.Shell.IDLE;
            L.spawn(sh);
            sh.kick(this);
        } else if (e instanceof Ents.Enemy) {
            Ents.Enemy en = (Ents.Enemy) e;
            en.enemy = false;
            en.frozen = 0;
            L.onKill(en); // it counts as defeated (energy for the special)
            en.dead = true;
            Combat.PShot ps = Combat.PShot.batted(en, facing);
            ps.vy = -0.6f; // thrown low and straight, at the others' height
            ps.grv = 0.1f;
            if (upg >= 2) ps.dmg++;
            shoot(ps);
        } else {
            e.dead = true;
            Combat.PShot ps = Combat.PShot.reflect(e, facing);
            if (upg >= 2) ps.dmg++;
            shoot(ps);
        }
        actT = 12;
        cd = 10;
        Sfx.play(Sfx.KICK);
    }

    /** Where the tail keeps what it caught: behind him, at the curl of the tail (by his hips when he hangs). */
    float[] tailSpot(float bw, float bh) {
        if (hang != 0) return new float[]{cx() - bw / 2f, y - 4};
        return new float[]{cx() - facing * 12 - bw / 2f, bottom() - 27 - Math.max(0, bh - 9)};
    }

    private void whipHits() {
        float hy = hang != 0 ? y + 12 : y + 6, hh = 10;
        float hx = facing > 0 ? cx() : cx() - reach;
        for (int i = 0; i < L.ents.size(); i++) {
            Entity e = L.ents.get(i);
            if (e.dead || e.hitStamp == curPunch || !Combat.target(e)) continue;
            if (!e.overlaps(hx, hy, reach, hh)) continue;
            e.hitStamp = curPunch;
            if (tailEmpty() && tailCatches(e)) { // the tail catches it and keeps it
                tailHeld = e;
                e.dead = true;
                Sfx.play(Sfx.SELECT);
                L.spawn(new Ents.Sparkle(e.cx(), e.cy()));
                continue;
            }
            if (Combat.hit(L, e, 2, 1, power, PUNCH, false, cx())) {
                L.spawn(new Ents.Impact(e.cx(), e.cy()));
                L.shake = Math.max(L.shake, 4);
                Sfx.play(Sfx.HIT);
            }
        }
        // battle: the tail wraps a rival and holds him (or, if it can't, it lashes him)
        if (L.battle != null && holding == null && hang == 0) {
            Player grab = null;
            for (Player f : L.battle.fighters)
                if (f != this && Battle.alive(f) && f.hitStamp != curPunch && f.overlaps(hx, hy, reach, hh) && f.heldBy == null
                        && f.holding == null && f.grabCool == 0 && f.invuln == 0 && f.starT == 0) {
                    grab = f;
                    break;
                }
            if (grab != null) startHold(grab);
            else L.battle.melee(this, hx, hy, reach, hh, curPunch, Battle.WHIP_PCT, Battle.WHIP_KB, power);
        }
        // things the tail can take: a shell (kept in the tail), power-ups, gems and coins (pulled to him)
        for (int i = 0; i < L.ents.size(); i++) {
            Entity e = L.ents.get(i);
            if (e.dead || !e.overlaps(hx, hy - 4, reach, hh + 8)) continue;
            if (e instanceof Uni.Shell) {
                Uni.Shell sh = (Uni.Shell) e;
                if (sh == carrying || sh.state == Uni.Shell.CARRIED) continue;
                if (tailEmpty()) { // kept in the tail, like everything else
                    tailHeld = sh;
                    sh.dead = true;
                    Sfx.play(Sfx.SELECT);
                    L.spawn(new Ents.Sparkle(sh.cx(), sh.cy()));
                } else if (sh.state == Uni.Shell.IDLE) sh.kick(this); // the tail is full: it flicks this one away
            } else if (e instanceof Ents.Item || e instanceof Ents.Gem) {
                e.x = cx() - e.w / 2f;
                e.y = y + 4;
                if (e instanceof Ents.Item) ((Ents.Item) e).rise = 0;
            }
        }
        for (int c = (int) Math.floor(hx / Level.T); c <= (int) Math.floor((hx + reach) / Level.T); c++)
            for (int r = (int) Math.floor((hy - 4) / Level.T); r <= (int) Math.floor((hy + hh + 4) / Level.T); r++)
                if (L.tile(c, r) == Level.COIN) {
                    L.setTile(c, r, Level.EMPTY);
                    L.addCoin(1);
                    L.spawn(new Ents.Sparkle(c * Level.T + 8, r * Level.T + 8));
                }
        // the first brick along the tail
        int c0 = (int) Math.floor(cx() / Level.T), c1 = (int) Math.floor((facing > 0 ? hx + reach : hx) / Level.T);
        int r = (int) Math.floor((hy + hh / 2) / Level.T);
        for (int c = c0; facing > 0 ? c <= c1 : c >= c1; c += facing > 0 ? 1 : -1) {
            byte tl = L.tile(c, r);
            if (tl == Level.BRICK || tl == Level.QBLOCK) {
                L.hitBlock(c, r, false);
                L.spawn(new Ents.Impact(c * Level.T + 8, r * Level.T + 8));
                break;
            }
            if (Level.solid(tl)) break;
        }
    }

    // ---------------------------------------------------------------- battle: the hold
    private void startHold(Player f) {
        holding = f;
        f.heldBy = this;
        f.hitStamp = curPunch;
        holdT = Battle.HOLD_T + (int) Math.min(60, f.dmg * 0.4f); // the more damage he has, the longer he stays held
        punchT = 6;
        actT = 0;
        f.vx = f.vy = 0;
        f.hurtT = 0;
        f.spinning = f.flipping = f.wallSliding = false;
        f.hang = 0;
        if (f.carrying != null) f.carrying.drop();
        if (f.holding != null) f.releaseHold();
        Sfx.play(Sfx.SELECT);
        L.spawn(new Ents.FloatText(f.cx(), f.y - 14, f.cpu ? "PRESO!" : "PRESO! PREMI I TASTI!", 0xFFFFE070));
    }

    /** The held rival: stuck in front of him, every button pressed loosens the tail. */
    private boolean heldTick(Input in) {
        Player h = heldBy;
        if (h == null || h.holding != this || h.out || h.koT > 0 || out || koT > 0) {
            heldBy = null;
            return false;
        }
        if (in.aP || in.bP || in.cP || in.sP || in.leftP || in.rightP || in.upP || in.downP) {
            h.holdT -= Battle.HOLD_MASH;
            if (t % 2 == 0) L.spawn(new Ents.Dust(cx(), bottom()));
        }
        x = h.facing > 0 ? h.right() + 5 : h.x - w - 5;
        y = h.y - 3;
        vx = vy = 0;
        onGround = false;
        facing = -h.facing;
        spinning = flipping = wallSliding = false;
        hang = 0;
        actT = 0;
        return true;
    }

    /** Holding a rival with the tail: C punches him, B throws him; the hold ends by itself. */
    private void holdTick(Input in) {
        Player v = holding;
        if (v == null || v.heldBy != this || v.out || v.koT > 0) {
            holding = null;
            return;
        }
        holdT--;
        if (punchT > 0) punchT--;
        vx = 0;
        vy = Math.min(vy + GRAV, MAX_FALL);
        L.move(this, 0, vy);
        if (in.cP && punchT == 0 && !autoWalk) {
            v.dmg = Math.min(999, v.dmg + Battle.HOLD_PCT);
            v.lastHitBy = this;
            v.lastHitT = 360;
            dealt += Battle.HOLD_PCT;
            addEnergy(Battle.HOLD_PCT * 1.1f);
            holdT -= Battle.HOLD_PUNCH;
            punchT = 12;
            actT = 10;
            L.spawn(new Ents.Impact(v.cx(), v.cy()));
            L.shake = Math.max(L.shake, 3);
            Sfx.play(Sfx.PUNCH);
        } else if (in.bP && !autoWalk) { // the throw
            releaseHold();
            v.battleHit(Battle.THROW_PCT, Battle.THROW_KB, v.cx() - facing * 10, this, power);
            actT = 14;
            Sfx.play(Sfx.KICK);
            return;
        }
        if (holdT <= 0) releaseHold();
    }

    /** The tail lets go (time up, a throw, or someone hit one of the two). */
    void releaseHold() {
        Player v = holding;
        holding = null;
        cd = Math.max(cd, 30);
        if (v == null || v.heldBy != this) return;
        v.heldBy = null;
        v.grabCool = Battle.GRAB_COOL;
        v.vx = facing * 1.6f;
        v.vy = -2.6f;
    }

    /**
     * Catch the nearest hook or bar with the tail. {@code thrown}: C was pressed, so it reaches farther; otherwise
     * only something he is passing right by.
     */
    private boolean grab(boolean thrown) {
        float bestD = Float.MAX_VALUE;
        int bc = -1, br = -1;
        byte bt = 0;
        int c0 = (int) Math.floor((cx() - 48) / Level.T), c1 = (int) Math.floor((cx() + 48) / Level.T);
        int r0 = (int) Math.floor((y - 48) / Level.T), r1 = (int) Math.floor((bottom() + 8) / Level.T);
        for (int r = r0; r <= r1; r++)
            for (int c = c0; c <= c1; c++) {
                byte tl = L.tile(c, r);
                float d;
                if (sameCool > 0 && r * L.tw + c == lastHold) continue; // not the one just let go of
                if (tl == Level.HOOK) {
                    float dx = c * Level.T + 8 - cx(), dy = r * Level.T + 8 - y;
                    d = (float) Math.sqrt(dx * dx + dy * dy);
                    if (d > (thrown ? (upg >= 1 ? 58 : 46) : 20)) continue;
                } else if (tl == Level.BAR) {
                    float by = r * Level.T + 5;
                    if (cx() < c * Level.T - 2 || cx() > c * Level.T + Level.T + 2) continue;
                    float dy = y - by; // the bar above the head
                    if (dy < -6 || dy > (thrown ? 30 : 9)) continue;
                    d = Math.abs(dy);
                } else continue;
                if (d < bestD) {
                    bestD = d;
                    bc = c;
                    br = r;
                    bt = tl;
                }
            }
        if (bc < 0) return false;
        lastHold = br * L.tw + bc;
        spinning = flipping = wallSliding = false;
        jumpHoldMin = 0;
        riding = null;
        actT = 0;
        if (bt == Level.BAR) {
            hang = 1;
            ancY = br * Level.T + 5;
            x = Math.max(bc * Level.T - w / 2f + 1, Math.min(bc * Level.T + Level.T - w / 2f - 1, x));
            ancX = cx();
            y = ancY + 6;
            vx = vy = 0;
        } else {
            hang = 2;
            ancX = bc * Level.T + 8;
            ancY = br * Level.T + 8;
            float dx = cx() - ancX, dy = cy() - ancY;
            swA = (float) StrictMath.atan2(dx, Math.max(1f, dy));
            swA = Math.max(-1.3f, Math.min(1.3f, swA));
            // keep the speed he arrived with, along the swing
            swW = ((float) StrictMath.cos(swA) * vx - (float) StrictMath.sin(swA) * vy) / SWING_R;
            swW = Math.max(-0.2f, Math.min(0.2f, swW));
            x = ancX + SWING_R * (float) StrictMath.sin(swA) - w / 2f;
            y = ancY + SWING_R * (float) StrictMath.cos(swA) - h / 2f;
        }
        Sfx.play(Sfx.SELECT);
        L.spawn(new Ents.Sparkle(bt == Level.BAR ? ancX : ancX, ancY));
        return true;
    }

    /** One frame hanging by the tail: along the bar, or swinging from the hook (left / right push the swing). */
    private void hangTick(Input in) {
        onGround = false;
        spinning = flipping = wallSliding = running = skidding = false;
        int dir = autoWalk ? 0 : in.dir();
        if (autoWalk) { // the level is won: down from the hook (back to safe ground if below there is the sea)
            letGo(false);
            return;
        }
        if (hang == 1) {
            vy = 0;
            vx = dir * 1.3f;
            if (dir != 0) {
                facing = dir;
                float ox = x;
                L.move(this, vx, 0);
                int c = (int) Math.floor(cx() / Level.T), r = (int) Math.floor(ancY / Level.T);
                if (L.tile(c, r) != Level.BAR) x = ox; // the end of the bar
            }
            ancX = cx();
            y = ancY + 6;
        } else {
            swW += -(GRAV / SWING_R) * (float) StrictMath.sin(swA);
            if (dir != 0) swW += dir * 0.0026f * (float) StrictMath.cos(swA);
            swW *= 0.997f;
            float na = swA + swW;
            if (na > 1.45f || na < -1.45f) {
                na = Math.max(-1.45f, Math.min(1.45f, na));
                swW = 0;
            }
            float tx = ancX + SWING_R * (float) StrictMath.sin(na) - w / 2f, ty = ancY + SWING_R * (float) StrictMath.cos(na) - h / 2f;
            L.move(this, tx - x, ty - y);
            if (hitL || hitR || hitCeil || onGround) swW = -swW * 0.3f; // bumped into a wall: back
            onGround = false;
            swA = (float) StrictMath.atan2(cx() - ancX, cy() - ancY);
            if (Math.abs(swW) > 0.01f) facing = swW > 0 ? 1 : -1;
            vx = SWING_R * swW * (float) StrictMath.cos(swA);
            vy = -SWING_R * swW * (float) StrictMath.sin(swA);
        }
        if (in.aP && !autoWalk) letGo(true);
        else if ((in.downP || in.bP) && !autoWalk) letGo(false);
        else if (in.cP && !autoWalk && cd == 0) whip();
        if (hang != 0 && whipping && actT >= 4 && actT <= 11) whipHits();
    }

    /** Let go of the hook or the bar; {@code jump}: with a jump (from a swing it keeps the speed of the swing). */
    void letGo(boolean jump) {
        if (hang == 2) {
            vx = Math.max(-5f, Math.min(5f, vx));
            vy = Math.max(-4f, Math.min(4f, vy));
        } else {
            vx = 0;
            vy = 0;
        }
        if (jump) {
            vy = Math.min(vy, 0) - (hang == 1 ? 5.0f : 3.4f);
            jumpHoldMin = 4;
            Sfx.play(Sfx.JUMP);
        }
        if (Math.abs(vx) > 0.3f) facing = vx > 0 ? 1 : -1;
        hang = 0;
        hangCool = 14;
        sameCool = 45;
        chain = 0;
        jumpBuf = spinBuf = 0;
    }

    private void land() {
        chainWindow = chain == 2 ? 0 : 9;
        if (chain == 2) chain = 0;
        spinning = false;
        flipping = false;
        if (prevBottom < bottom() - 3 || vy > 3) L.spawn(new Ents.Dust(cx(), bottom()));
    }

    /** Bounce after stomping something. */
    public void bounce(boolean big) {
        vy = big ? -6.4f : -4.6f;
        jumpHoldMin = 0;
        onGround = false;
        coyote = 0;
        if (flipping) flipping = false;
    }

    // --------------------------------------------------------- interactions
    public void interact(Entity e) {
        if (e.dead) return;
        if (!overlaps(e)) return;
        Ents.Enemy en = e instanceof Ents.Enemy ? (Ents.Enemy) e : null;
        boolean fromAbove = vy > 0 && prevBottom <= e.y + Math.max(6, e.vy + 5);
        if (e instanceof Uni.Shell) {
            ((Uni.Shell) e).touch(this, fromAbove);
            return;
        }
        if (en != null && en.frozen > 0) {
            // frozen enemies are harmless blocks of ice: stomping or spinning shatters them
            if (fromAbove) {
                en.shatter();
                bounce(L.input.a || L.input.b);
            }
            return;
        }
        if (!e.enemy) return;
        if (starT > 0 && !e.boss) {
            e.kill(STAR);
            Sfx.play(Sfx.STOMP);
            return;
        }
        if (e.boss) {
            Bosses.Boss b = (Bosses.Boss) e;
            if (fromAbove && b.stompableNow()) {
                b.hit(superSaiyan() ? 2 : 1, cx(), false);
                bounce(true);
                Sfx.play(Sfx.STOMP);
                y = Math.min(y, e.y - h);
                return;
            }
            // on its head while it can't be hit: a bounce, no damage (also when it is the boss that jumps up into him)
            boolean onTop = fromAbove || prevBottom <= e.y - Math.min(0, e.vy) + Math.max(12, e.h * 0.3f);
            if (onTop && b.safeTop() && !b.defeated) {
                bounce(false);
                Sfx.play(Sfx.BUMP);
                y = Math.min(y, e.y - h);
                return;
            }
            if (b.harmful()) hurt(e.cx(), false);
            return;
        }
        if (fromAbove) {
            if (spinning && e.spinKill) {
                if (en != null) en.spun();
                else e.kill(SPIN);
                L.spawn(new Ents.Puff(e.cx(), e.cy()));
                bounce(false);
                Sfx.play(Sfx.SPINKILL);
                return;
            }
            if (e.stompable) {
                if (en != null && superSaiyan() && en.hp > 1) en.damage(3, STOMP, Combat.NONE); // the Super Saiyan stomps harder
                else if (en != null) en.stomped();
                else e.kill(STOMP);
                bounce(L.input.a || L.input.b);
                Sfx.play(Sfx.STOMP);
                return;
            }
        }
        hurt(e.cx(), false);
    }

    public void hurt(float fromX, boolean spikes) {
        if (L.battle != null) { // hazards (spikes, a stray shell...) in battle
            battleHit(spikes ? 12 : 8, spikes ? 3.5f : 2.2f, fromX, null, Combat.NONE);
            return;
        }
        if (dying || invuln > 0 || starT > 0) return;
        if (L.state != Level.PLAY) return;
        if (!Rewind.predicting) L.game.attemptHits++;
        carrying = null;
        if (hang != 0) letGo(false);
        if (power != Combat.NONE) {
            // the flower power absorbs the hit
            power = Combat.NONE;
            for (int k = 0; k < 6; k++) L.spawn(new Ents.Sparkle(x + k * 2, y + (k * 5) % 20));
        } else {
            hp--;
            if (hp <= 0) {
                die();
                return;
            }
        }
        invuln = 100;
        hurtT = 20;
        jumpHoldMin = 0;
        vy = spikes ? -5f : -3.2f;
        vx = (cx() < fromX ? -1.6f : 1.6f);
        spinning = flipping = false;
        L.shake = 6;
        Sfx.play(Sfx.HURT);
    }

    /**
     * Battle: hit for {@code pct} percent. Knockback grows with the damage already taken, Smash style; the hero
     * is launched (no control for a moment) and, if it flies past the edges of the arena, it is a KO.
     */
    public void battleHit(float pct, float kb, float fromX, Player by, int element) {
        if (out || koT > 0 || invuln > 0 || starT > 0 || by == this) return;
        if (holding != null) releaseHold(); // hit while holding: the tail lets go
        if (heldBy != null) heldBy.releaseHold(); // hit while held: knocked out of the tail
        if (element == Combat.FIRE) pct += 3;
        dmg = Math.min(999, dmg + pct);
        float k = Math.min(13f, kb * (1 + dmg / 45f));
        int dir = cx() < fromX ? -1 : 1;
        vx = dir * k * 0.82f;
        vy = -(1.3f + k * 0.62f);
        onGround = false;
        riding = null;
        jumpHoldMin = 0;
        spinning = flipping = false;
        wallStick = 0;
        hurtT = 6 + (int) (k * 2.8f);
        invuln = 10;
        carrying = null;
        if (power != Combat.NONE) { // a hit costs the flower
            power = Combat.NONE;
            for (int q = 0; q < 6; q++) L.spawn(new Ents.Sparkle(x + q * 2, y + (q * 5) % 20));
        }
        if (element == Combat.ICE) frozenT = 45;
        lastHitBy = by;
        lastHitT = 360;
        if (by != null) {
            by.dealt += pct;
            by.addEnergy(pct * 1.1f);
        }
        L.shake = Math.max(L.shake, 3 + (int) k / 2);
        Sfx.play(k > 7 ? Sfx.BOSSHIT : Sfx.HURT);
        L.spawn(new Ents.Impact(cx(), cy()));
    }

    public void die() {
        if (L.battle != null) {
            L.battle.ko(this);
            return;
        }
        if (dying) return;
        if (L.state == Level.CLEAR || L.state == Level.BOSSWIN) { // the level is already won: nothing can kill him now
            x = safeX;
            y = safeY;
            vx = vy = 0;
            hang = 0;
            return;
        }
        dying = true;
        hp = 0;
        power = Combat.NONE;
        carrying = null;
        hang = 0;
        vy = -6.5f;
        deathT = 0;
        if (L.coop) L.heroDown(this);
        else L.playerDied();
    }

    /** Co-op: back in the game next to the friend, after falling. */
    void revive(float nx, float ny) {
        dying = false;
        deathT = 0;
        hp = MAX_HP;
        x = nx;
        y = ny;
        vx = vy = 0;
        invuln = 150;
        hurtT = 0;
        starT = 0;
        power = Combat.NONE;
        carrying = null;
        spinning = flipping = wallSliding = false;
        riding = null;
        autoWalk = false;
        onGround = false;
    }

    public void heal() {
        if (hp < MAX_HP) hp++;
    }

    public void setPower(int p) {
        power = p;
        if (hp < MAX_HP) hp = Math.max(hp, 1);
    }

    public void star() {
        starT = L.battle != null ? 480 : 600;
        if (L.battle == null) L.game.audio.music(Music.STAR);
    }

    // ------------------------------------------------------------- animation
    private int actFrame() {
        switch (hero.ability_) {
            case Hero.PUNCH: return actT > 14 ? HeroArt.ACT0 : HeroArt.ACT1;
            case Hero.GUN: return actT > 10 ? HeroArt.ACT1 : HeroArt.ACT0;
            case Hero.COIN: return actT > 11 ? HeroArt.ACT0 : HeroArt.ACT1;
            case Hero.BAT: return actT > 14 ? HeroArt.ACT0 : HeroArt.ACT1;
            case Hero.TAIL: return actT > 12 ? HeroArt.ACT0 : HeroArt.ACT1;
            default: return actT > 12 ? HeroArt.ACT0 : HeroArt.ACT1;
        }
    }

    private void animate() {
        anim++;
        if (dying) {
            frameIdx = HeroArt.DEAD;
            return;
        }
        if (hang != 0) { // upside down, by the tail
            frameIdx = actT > 0 ? HeroArt.ACT1 : HeroArt.JUMP;
            return;
        }
        if (heldBy != null) { // wriggling in the tail
            frameIdx = HeroArt.HURT;
            return;
        }
        if (holding != null) { // punching the one he holds
            frameIdx = actT > 0 ? HeroArt.ACT1 : HeroArt.IDLE0;
            return;
        }
        if (L.state == Level.CLEAR || L.state == Level.BOSSWIN) {
            if (onGround && L.stateT > 60) {
                frameIdx = HeroArt.VICTORY;
                vx = 0;
                autoWalk = false;
                return;
            }
        }
        if (hurtT > 0) {
            frameIdx = HeroArt.HURT;
            return;
        }
        if (actT > 0) {
            frameIdx = actFrame();
            return;
        }
        if (!onGround) {
            if (spinning) frameIdx = -1;
            else if (flipping) frameIdx = HeroArt.TUCK;
            else if (wallSliding) frameIdx = HeroArt.WALL;
            else frameIdx = vy < 0 ? HeroArt.JUMP : HeroArt.FALL;
            return;
        }
        float s = Math.abs(vx);
        if (skidding) frameIdx = HeroArt.SKID;
        else if (s > hero.walk + 0.3f) frameIdx = HeroArt.RUN0 + (t / Math.max(3, (int) (7 - s * 1.2f))) % 4;
        else if (s > 0.05f) frameIdx = HeroArt.WALK0 + (t / 7) % 4;
        else frameIdx = (t / 30) % 2 == 0 ? HeroArt.IDLE0 : HeroArt.IDLE1;
    }

    /** Overlay colour for star / flower power / Re Mida. */
    private int tint() {
        if (frozenT > 0) return 0xFF9AE8FF;
        if (starT > 0 && (t / 2) % 3 != 0) {
            int[] rb = {0xFFFFE040, 0xFFFF6AD0, 0xFF6AE0FF, 0xFF8AFF6A};
            return rb[(t / 2) % 4];
        }
        if (hero.ability_ == Hero.COIN && specialT > 0) return 0xFFFFD040;
        if (power == Combat.FIRE) return 0xFFFF7A2A;
        if (power == Combat.ICE) return 0xFF7AD8FF;
        return 0;
    }

    private int tintAlpha() {
        if (frozenT > 0) return 170;
        if (starT > 0) return 120;
        if (hero.ability_ == Hero.COIN && specialT > 0) return 150;
        return (t / 6) % 2 == 0 ? 70 : 50;
    }

    @Override
    public void render(Gfx g, int camX, int camY) {
        if (out || koT > 0) return;
        if (invuln > 0 && (invuln / 3) % 2 == 0 && !dying && specialT == 0) return;
        boolean gold = superSaiyan();
        Sprite[] f = gold ? hero.ssjFrames(alt) : hero.frames(alt);
        float px = cx() - camX, py = bottom() - camY;
        float up = gold ? Hero.SSJ_UP / 2f : 0; // the golden sprites are taller (the spikes): same centre
        if (gold && specialT > SSJ_T - SSJ_AURA && !dying) aura(g, px, py); // a burst of flames as he transforms
        int flash = tint(), fa = tintAlpha();
        boolean flip = facing < 0;
        if (skidding) flip = vx < 0;
        if (hero.ability_ == Hero.COIN && specialT > 0) g.circle((int) px, (int) py - 12, 20 + (t / 3) % 3, 0xFFFFE070, 70);
        if (frameIdx == -1) {
            int k = (t / 2) % 4;
            Sprite s = k == 0 ? f[HeroArt.FRONT] : k == 2 ? f[HeroArt.BACK] : f[HeroArt.JUMP];
            float sx = k == 1 || k == 3 ? 0.8f : 1f;
            g.blitEx(s, px, py - s.h / 2f + up, sx, 1, 0, k == 3, 255, 0);
            if (flash != 0) g.blitEx(s, px, py - s.h / 2f + up, sx, 1, 0, k == 3, fa, flash);
            return;
        }
        Sprite s = f[frameIdx];
        if (tailHeld != null && !dying) { // what the tail caught, at the curl of the tail
            Sprite hs = tailHeld instanceof Ents.Enemy ? ((Ents.Enemy) tailHeld).frame() : tailHeld instanceof Uni.Shell ? UniArt.shell[0]
                    : tailHeld instanceof Ents.Shot ? ((Ents.Shot) tailHeld).sprite() : ((Uni.UShot) tailHeld).sprite();
            float[] at = tailSpot(hs.w, hs.h);
            g.blit(hs, Math.round(at[0]) - camX, Math.round(at[1]) - camY, facing > 0, 255, 0);
        }
        if (hero.ability_ == Hero.TAIL && specialT > 0 && !dying) { // the bucket floating over his head
            float bob = (float) StrictMath.sin(t * 0.2) * 1.5f;
            g.blitEx(Trapani.bucket, px, py - 34 + bob, 1, 1, (float) StrictMath.sin(t * 0.3) * 0.25f, false, 255, 0);
        }
        if (hang != 0 && !dying) { // upside down, hanging by the tail
            float ang = hang == 2 ? -swA : 0;
            float bcx, bcy;
            if (hang == 2) {
                bcx = ancX + (SWING_R + 3) * (float) StrictMath.sin(swA) - camX;
                bcy = ancY + (SWING_R + 3) * (float) StrictMath.cos(swA) - camY;
            } else {
                bcx = cx() - camX;
                bcy = y + 14 - camY;
            }
            drawTail(g, camX, camY, bcx, bcy, ang, flip);
            g.blitEx(s, bcx, bcy, 1, -1, ang, flip, 255, 0);
            if (flash != 0) g.blitEx(s, bcx, bcy, 1, -1, ang, flip, fa, flash);
            return;
        }
        if (frameIdx == HeroArt.TUCK) {
            g.blitEx(s, px, py - s.h / 2f + up, 1, 1, flipAngle, flip, 255, 0);
            if (flash != 0) g.blitEx(s, px, py - s.h / 2f + up, 1, 1, flipAngle, flip, fa, flash);
            return;
        }
        int sx = Math.round(px - s.w / 2f), sy = Math.round(py) - s.h;
        if (dying) {
            g.blit(s, sx, sy, false);
            return;
        }
        boolean batBehind = hero.ability_ == Hero.BAT && actT == 0;
        if (batBehind) drawBat(g, px, py);
        boolean tailFront = hero.ability_ == Hero.TAIL && (actT > 3 && actT <= 12 || holding != null);
        if (hero.ability_ == Hero.TAIL && !tailFront) drawTail(g, px, py, flip ? -1 : 1);
        g.blit(s, sx, sy, flip, 255, 0);
        if (flash != 0) g.blit(s, sx, sy, flip, fa, flash);
        if (tailFront) drawTail(g, px, py, flip ? -1 : 1);
        if (hero.ability_ == Hero.BAT && !batBehind) drawBat(g, px, py);
        if (hero.ability_ == Hero.COIN && specialT > 0) g.blit(Art.crown, sx + 6 + (flip ? 0 : 1), sy - 2, flip);
    }

    public Sprite icon() {
        return superSaiyan() ? hero.ssjIcon(alt) : hero.icon(alt);
    }

    /** The face for the HUD with its top left corner at (x, y): the golden hair sticks out, the face stays put. */
    public void blitIcon(Gfx g, int x, int y, int alpha) {
        boolean gold = superSaiyan();
        g.blit(icon(), gold ? x - HeroArt.SSJ_ICON_DX : x, gold ? y - HeroArt.SSJ_ICON_DY : y, false, alpha, 0);
    }

    /** The aura of the transformation: tall flames behind him, sparks going up. */
    private void aura(Gfx g, float px, float py) {
        Sprite[] fr = Hero.aura();
        Sprite a = fr[(t / 3) % fr.length];
        int ax = Math.round(px - a.w / 2f), ay = Math.round(py) - a.h + 4;
        g.circle(Math.round(px), Math.round(py), 16, 0xFFFFE070, 70); // light on the ground
        g.blit(a, ax, ay, (t / 6) % 2 == 0, 255, 0);
        int n = 8, cx = Math.round(px), cy = Math.round(py) - 14;
        for (int k = 0; k < n; k++) {
            int fx = cx - 12 + (k * 7 + t * (k % 2 == 0 ? 1 : 2)) % 25, fy = cy + 12 - (t * 2 + k * 11) % 50;
            g.psetA(fx, fy, 0xFFFFFBD0, 230);
            g.psetA(fx, fy - 1, 0xFFFFD22E, 160);
        }
    }

    // ---------------------------------------------------------------- tail
    static final int TAIL_FUR = 0xFF5E4030, TAIL_TIP = 0xFF8A6448, TAIL_OUT = 0xFF1A0F10;
    private static final float[] TX = new float[24], TY = new float[24];

    /** Points of a cubic curve into TX / TY. */
    private static int curve(float x0, float y0, float x1, float y1, float x2, float y2, float x3, float y3) {
        int n = TX.length;
        for (int i = 0; i < n; i++) {
            float u = i / (float) (n - 1), v = 1 - u;
            TX[i] = v * v * v * x0 + 3 * v * v * u * x1 + 3 * v * u * u * x2 + u * u * u * x3;
            TY[i] = v * v * v * y0 + 3 * v * v * u * y1 + 3 * v * u * u * y2 + u * u * u * y3;
        }
        return n;
    }

    /** A furry tail along TX / TY: dark edge, brown fur, a lighter tip. */
    private static void strokeTail(Gfx g, int n) {
        for (int i = 0; i < n; i++) g.fill(Math.round(TX[i]) - 1, Math.round(TY[i]) - 1, 3, 3, TAIL_OUT);
        for (int i = 0; i < n; i++) {
            int c = i > n - 4 ? TAIL_TIP : TAIL_FUR;
            g.fill(Math.round(TX[i]) - (i < n / 3 ? 1 : 0), Math.round(TY[i]), i < n / 3 ? 2 : 1, 1, c);
            g.pset(Math.round(TX[i]), Math.round(TY[i]) - 1 + (i < n / 3 ? 0 : 1), c);
        }
    }

    /** The tail of the standing / running / jumping hero (screen position of his feet), or lashing forward. */
    private void drawTail(Gfx g, float px, float py, int f) {
        if (dying) return;
        float bx = px - f * 4, by = py - 9;
        float sway = (float) StrictMath.sin(t * 0.12) * 2;
        int n;
        if (holding != null) { // round the waist of the rival he holds
            float vx2 = holding.cx() - cx() + px, vy2 = holding.cy() - bottom() + py + 2;
            n = curve(bx, by, bx - f * 5, by - 16, vx2 - f * 6, vy2 - 16, vx2, vy2);
            strokeTail(g, n);
            int wx = Math.round(vx2) - 6, wy = Math.round(vy2) - 1;
            g.fill(wx - 1, wy - 1, 14, 4, TAIL_OUT);
            g.fill(wx, wy, 12, 2, TAIL_FUR);
            g.fill(wx + (f > 0 ? 9 : 0), wy, 3, 2, TAIL_TIP);
            return;
        }
        if (actT > 12) // wound up behind him
            n = curve(bx, by, bx - f * 6, by - 2, bx - f * 10, by - 12, bx - f * 4, by - 17);
        else if (actT > 3) { // lashing forward at his chest
            float k = Math.min(1f, (12 - actT) / 5f), len = 10 + k * (reach - 4);
            n = curve(bx, by, bx + f * 2, by - 8, px + f * len * 0.6f, by - 9, px + f * len, by - 6 + (1 - k) * 4);
        } else if (!onGround) // trailing
            n = curve(bx, by, bx - f * 6, by + 3, bx - f * 11, by + 4 + Math.min(4, vy), bx - f * 15, by + 1 + Math.min(6, vy * 1.5f));
        else // curled up behind
            n = curve(bx, by, bx - f * 8, by + 3, bx - f * 13 + sway, by - 7, bx - f * 7 + sway, by - 13);
        strokeTail(g, n);
    }

    /** The tail of the hero hanging upside down (body centre and tilt on screen) up to the hook or the bar. */
    private void drawTail(Gfx g, float camX, float camY, float bcx, float bcy, float ang, boolean flip) {
        float cs = (float) StrictMath.cos(ang), sn = (float) StrictMath.sin(ang);
        // the hips, in the body's frame (upside down: towards the hook), on his back
        float lx = flip ? 4 : -4, ly = -5;
        float hx = bcx + lx * cs - ly * sn, hy = bcy + lx * sn + ly * cs;
        float ax = ancX - camX, ay = ancY - camY + (hang == 1 ? 1 : 0);
        float mx = (hx + ax) / 2, my = (hy + ay) / 2;
        float side = flip ? 1 : -1;
        int n = curve(hx, hy, mx + side * 5, my + 3, mx + side * 4, my - 3, ax, ay);
        strokeTail(g, n);
        // a curl around the hook / the bar
        g.fill(Math.round(ax) - 2, Math.round(ay) - 2, 4, 1, TAIL_OUT);
        g.fill(Math.round(ax) - 1, Math.round(ay) - 3, 2, 1, TAIL_FUR);
    }

    /** Andrea's black totem bat, rotating around his hands. */
    private void drawBat(Gfx g, float px, float py) {
        float th; // 0 = pointing up, positive = towards the front
        if (actT == 0) th = -0.45f;
        else if (actT > 14) th = -0.8f;
        else th = -0.6f + (14 - Math.max(6, actT)) / 8f * 2.6f;
        int dir = facing;
        float hx = px + dir * (actT == 0 ? -2 : 3), hy = py - (actT == 0 ? 13 : 12);
        float len = 8;
        float cxp = hx + dir * (float) StrictMath.sin(th) * len, cyp = hy - (float) StrictMath.cos(th) * len;
        int fl = power == Combat.FIRE ? 0xFFFF7A2A : power == Combat.ICE ? 0xFF8AE0FF : 0;
        g.blitEx(Art.batTotem, cxp, cyp, 1, 1, th * dir, dir < 0, 255, 0);
        if (fl != 0) g.blitEx(Art.batTotem, cxp, cyp, 1, 1, th * dir, dir < 0, 90, fl);
        if (actT > 5 && actT <= 14) { // swoosh
            for (int k = 1; k <= 3; k++) {
                float tk = th - k * 0.35f;
                g.psetA((int) (hx + dir * StrictMath.sin(tk) * 14), (int) (hy - StrictMath.cos(tk) * 14), 0xFFFFFFFF, 160 - k * 40);
            }
        }
    }
}
