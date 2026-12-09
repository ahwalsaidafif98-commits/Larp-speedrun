package com.mclarp;

import net.minecraftforge.event.entity.player.AdvancementEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Event umum (jalan di server terintegrasi saat singleplayer). */
@Mod.EventBusSubscriber(modid = Mclarp.MODID)
public class RaceEvents {

    @SubscribeEvent
    public static void onAdvancement(AdvancementEvent event) {
        RaceManager.onAdvancement(event.getAdvancement().getId().toString());
    }
}
