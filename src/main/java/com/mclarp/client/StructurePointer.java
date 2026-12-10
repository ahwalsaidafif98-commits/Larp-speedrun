package com.mclarp.client;

import com.mclarp.RaceManager;
import net.minecraft.client.Minecraft;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.structure.Structure;
import net.minecraft.world.server.ServerWorld;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Penunjuk struktur terdekat. Posisi dicari oleh server dunia itu sendiri
 * (jadi akurat), lalu HUD menampilkan jarak dan arah panah.
 * Overworld awal: desa + ruined portal. Nether: fortress + bastion.
 * Overworld setelah Nether: stronghold.
 */
public final class StructurePointer {
    private static final int REFRESH_TICKS = 100;
    private static final String[] ARROWS = {
        "↑", "↗", "→", "↘", "↓", "↙", "←", "↖"
    };

    private static volatile Map<String, BlockPos> current = Collections.emptyMap();
    private static int cooldown = 0;

    private StructurePointer() {
    }

    public static Map<String, BlockPos> getTargets() {
        return current;
    }

    public static void tick(Minecraft mc) {
        if (mc.level == null || mc.player == null || !RaceManager.isActive()) {
            current = Collections.emptyMap();
            cooldown = 0;
            return;
        }
        final IntegratedServer server = mc.getSingleplayerServer();
        if (server == null) {
            return;
        }
        if (cooldown-- > 0) {
            return;
        }
        cooldown = REFRESH_TICKS;

        final RegistryKey<World> dim = mc.level.dimension();
        final String path = dim.location().getPath();
        final BlockPos origin = mc.player.blockPosition();
        final boolean intoNether = RaceManager.isDone(RaceManager.Milestone.NETHER);

        server.execute(new Runnable() {
            @Override
            public void run() {
                ServerWorld sw = server.getLevel(dim);
                if (sw == null) {
                    return;
                }
                Map<String, BlockPos> out = new LinkedHashMap<String, BlockPos>();
                if (path.equals("the_nether")) {
                    query(sw, out, "Fortress", Structure.NETHER_BRIDGE, origin);
                    query(sw, out, "Bastion", Structure.BASTION_REMNANT, origin);
                } else if (path.equals("overworld")) {
                    if (intoNether) {
                        query(sw, out, "Stronghold", Structure.STRONGHOLD, origin);
                    } else {
                        query(sw, out, "Desa", Structure.VILLAGE, origin);
                        query(sw, out, "Ruined portal", Structure.RUINED_PORTAL, origin);
                    }
                }
                current = out;
            }
        });
    }

    private static void query(ServerWorld sw, Map<String, BlockPos> out, String label,
                              Structure<?> st, BlockPos origin) {
        try {
            BlockPos p = sw.findNearestMapFeature(st, origin, 50, false);
            if (p != null) {
                out.put(label, p);
            }
        } catch (RuntimeException e) {
            // abaikan; coba lagi pada siklus berikutnya
        }
    }

    /** Teks HUD: "Desa: 123 m  ->" dihitung dari posisi dan arah pandang pemain. */
    public static String describe(Minecraft mc, String label, BlockPos target) {
        double dx = target.getX() + 0.5 - mc.player.getX();
        double dz = target.getZ() + 0.5 - mc.player.getZ();
        double dist = Math.sqrt(dx * dx + dz * dz);
        double targetYaw = Math.toDegrees(Math.atan2(-dx, dz));
        double rel = targetYaw - mc.player.yRot;
        rel = ((rel % 360.0) + 540.0) % 360.0 - 180.0;
        int idx = (int) Math.round(rel / 45.0);
        idx = ((idx % 8) + 8) % 8;
        return label + ": " + (int) dist + " blok  " + ARROWS[idx]
                + "  (" + target.getX() + ", " + target.getZ() + ")";
    }
}
