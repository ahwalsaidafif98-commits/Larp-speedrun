package com.mclarp.client;

import com.mclarp.RaceManager;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;

/** Target ESP (blok atau entitas) beserta warnanya, dan pemetaannya ke tahap speedrun. */
public enum EspTarget {
    IRON("Besi", 0xFF9A3C, Blocks.IRON_ORE),
    COAL("Batu bara", 0x9A9A9A, Blocks.COAL_ORE),
    GOLD("Emas", 0xFFD700, Blocks.GOLD_ORE, Blocks.NETHER_GOLD_ORE),
    DIAMOND("Diamond", 0x33E6FF, Blocks.DIAMOND_ORE),
    DEBRIS("Ancient debris", 0xB5651D, Blocks.ANCIENT_DEBRIS),
    OBSIDIAN("Obsidian", 0xA040FF, Blocks.OBSIDIAN),
    GRAVEL("Gravel (flint)", 0xDDDDDD, Blocks.GRAVEL),
    SPAWNER("Spawner", 0xFF3030, Blocks.SPAWNER),
    PORTAL_FRAME("Frame portal End", 0x40FF60, Blocks.END_PORTAL_FRAME),
    BLAZE("Blaze", 0xFF6A00, EntityType.BLAZE),
    ENDERMAN("Enderman", 0xC040FF, EntityType.ENDERMAN),
    PIGLIN("Piglin", 0xFFB6C1, EntityType.PIGLIN),
    CRYSTAL("End crystal", 0xFF55FF, EntityType.END_CRYSTAL);

    public final String label;
    public final float r;
    public final float g;
    public final float b;
    public final Block[] blocks;
    public final EntityType<?> entityType;

    EspTarget(String label, int rgb, Block... blocks) {
        this.label = label;
        this.r = ((rgb >> 16) & 0xFF) / 255.0F;
        this.g = ((rgb >> 8) & 0xFF) / 255.0F;
        this.b = (rgb & 0xFF) / 255.0F;
        this.blocks = blocks;
        this.entityType = null;
    }

    EspTarget(String label, int rgb, EntityType<?> type) {
        this.label = label;
        this.r = ((rgb >> 16) & 0xFF) / 255.0F;
        this.g = ((rgb >> 8) & 0xFF) / 255.0F;
        this.b = (rgb & 0xFF) / 255.0F;
        this.blocks = new Block[0];
        this.entityType = type;
    }

    public boolean matches(Block block) {
        for (Block x : blocks) {
            if (x == block) {
                return true;
            }
        }
        return false;
    }

    /** Target yang relevan untuk tahap speedrun tertentu (null = semua target). */
    public static EspTarget[] forStage(RaceManager.Milestone m) {
        if (m == null) {
            return values();
        }
        switch (m) {
            case IRON:
                return new EspTarget[] { IRON, COAL, GRAVEL };
            case NETHER:
                return new EspTarget[] { OBSIDIAN, GRAVEL };
            case BASTION:
                return new EspTarget[] { GOLD, PIGLIN };
            case FORTRESS:
                return new EspTarget[] { BLAZE, SPAWNER };
            case BLAZE:
                return new EspTarget[] { BLAZE, SPAWNER, GOLD };
            case EYE:
                return new EspTarget[] { ENDERMAN, PORTAL_FRAME };
            case END:
                return new EspTarget[] { PORTAL_FRAME, ENDERMAN };
            case DRAGON:
                return new EspTarget[] { CRYSTAL };
            default:
                return values();
        }
    }
}
