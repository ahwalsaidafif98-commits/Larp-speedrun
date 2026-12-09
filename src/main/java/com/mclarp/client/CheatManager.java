package com.mclarp.client;

import com.mclarp.RaceManager;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Night vision (gamma) dan ESP/x-ray (kotak penanda tembus dinding).
 * Hanya client-side. Memakai salah satunya saat balapan menandai hasil sebagai cheat.
 */
public final class CheatManager {

    public static final int RADIUS = 20;
    private static final int SCAN_INTERVAL = 20;

    private static boolean nightVision = false;
    private static boolean esp = false;
    private static boolean onlyStage = true;
    private static double savedGamma = 1.0;
    private static int tickCounter = 0;

    public static final class Hit {
        public final AxisAlignedBB box;
        public final EspTarget target;

        Hit(AxisAlignedBB box, EspTarget target) {
            this.box = box;
            this.target = target;
        }
    }

    private static List<Hit> blockHits = Collections.emptyList();

    private CheatManager() {
    }

    public static boolean isNightVision() {
        return nightVision;
    }

    public static boolean isEsp() {
        return esp;
    }

    public static boolean isOnlyStage() {
        return onlyStage;
    }

    public static void toggleNightVision() {
        Minecraft mc = Minecraft.getInstance();
        nightVision = !nightVision;
        if (nightVision) {
            savedGamma = mc.options.gamma;
            mc.options.gamma = 15.0D;
            RaceManager.markCheat();
        } else {
            mc.options.gamma = savedGamma;
        }
        say("Night vision: " + (nightVision ? "ON" : "OFF"));
    }

    public static void toggleEsp() {
        esp = !esp;
        tickCounter = SCAN_INTERVAL;
        if (esp) {
            RaceManager.markCheat();
        } else {
            blockHits = Collections.emptyList();
        }
        say("ESP/X-ray: " + (esp ? "ON (" + modeText() + ")" : "OFF"));
    }

    public static void toggleMode() {
        onlyStage = !onlyStage;
        tickCounter = SCAN_INTERVAL;
        say("Mode ESP: " + modeText());
    }

    public static String modeText() {
        return onlyStage ? "sesuai tahap" : "semua target";
    }

    /** Dipanggil tiap tick client. */
    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            if (esp || nightVision) {
                esp = false;
                if (nightVision) {
                    mc.options.gamma = savedGamma;
                    nightVision = false;
                }
                blockHits = Collections.emptyList();
            }
            return;
        }
        if (nightVision) {
            mc.options.gamma = 15.0D;
        }
        if (!esp) {
            return;
        }
        tickCounter++;
        if (tickCounter < SCAN_INTERVAL) {
            return;
        }
        tickCounter = 0;
        scanBlocks(mc);
    }

    private static EspTarget[] activeTargets() {
        return onlyStage ? EspTarget.forStage(RaceManager.nextMilestone()) : EspTarget.values();
    }

    private static void scanBlocks(Minecraft mc) {
        EspTarget[] targets = activeTargets();
        List<Hit> out = new ArrayList<Hit>();
        BlockPos center = mc.player.blockPosition();
        BlockPos.Mutable p = new BlockPos.Mutable();
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dy = -RADIUS; dy <= RADIUS; dy++) {
                for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                    p.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (p.getY() < 0 || p.getY() > 255) {
                        continue;
                    }
                    Block block = mc.level.getBlockState(p).getBlock();
                    for (EspTarget t : targets) {
                        if (t.entityType == null && t.matches(block)) {
                            out.add(new Hit(new AxisAlignedBB(p), t));
                            break;
                        }
                    }
                }
            }
        }
        blockHits = out;
    }

    /** Semua kotak yang harus digambar frame ini (blok hasil scan + entitas langsung). */
    public static List<Hit> currentHits() {
        List<Hit> all = new ArrayList<Hit>(blockHits);
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return all;
        }
        EspTarget[] targets = activeTargets();
        double maxDistSq = 64.0D * 64.0D;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (e == mc.player || e.distanceToSqr(mc.player) > maxDistSq) {
                continue;
            }
            for (EspTarget t : targets) {
                if (t.entityType != null && e.getType() == t.entityType) {
                    all.add(new Hit(e.getBoundingBox(), t));
                    break;
                }
            }
        }
        return all;
    }

    private static void say(String text) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.displayClientMessage(new net.minecraft.util.text.StringTextComponent("[mclarp] " + text), true);
        }
    }
}
