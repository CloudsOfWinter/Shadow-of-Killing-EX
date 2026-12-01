package com.clouds_of_winter.shadow_of_killing_ex.handlers;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ShieldDisableManager {
    private static final Map<UUID, Long> disabledEntities = new HashMap<>();
    private static long globalDisableEndTime = 0;

    public static void disableAllShields(ServerLevel level) {
        globalDisableEndTime = level.getGameTime() + 100;
        MinecraftForge.EVENT_BUS.register(new ShieldDisableHandler());
    }

    public static boolean isShieldDisabled(Entity entity) {
        if (entity.level.getGameTime() < globalDisableEndTime) {
            return true;
        }
        Long endTime = disabledEntities.get(entity.getUUID());
        return endTime != null && entity.level.getGameTime() < endTime;
    }

    public static class ShieldDisableHandler {
        @SubscribeEvent
        public void onWorldTick(TickEvent.LevelTickEvent event) {
            if (event.level.getGameTime() >= globalDisableEndTime) {
                MinecraftForge.EVENT_BUS.unregister(this);
            }
        }
    }
}
