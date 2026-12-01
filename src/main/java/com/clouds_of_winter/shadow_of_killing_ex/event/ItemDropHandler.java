package com.clouds_of_winter.shadow_of_killing_ex.event;

import com.clouds_of_winter.shadow_of_killing_ex.item.BlackSword;
import com.clouds_of_winter.shadow_of_killing_ex.network.BlockHandler;
import com.clouds_of_winter.shadow_of_killing_ex.network.ClearBlockingPacket;
import com.clouds_of_winter.shadow_of_killing_ex.network.PacketHandler;
import com.clouds_of_winter.shadow_of_killing_ex.util.ShieldData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.PacketDistributor;

public class ItemDropHandler {


    @SubscribeEvent
    public void onItemToss(ItemTossEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;

        ItemEntity itemEntity = event.getEntity();
        if (itemEntity == null) return;
        ItemStack dropped = itemEntity.getItem();

        if (!(dropped.getItem() instanceof BlackSword)) return;

        if (ShieldData.isBlocking(dropped) || ShieldData.getParrying(dropped) > 0) {
            ShieldData.clearAllBlockingData(dropped);
        }

        BlockHandler.handleWeaponSwitch(player);

        PacketHandler.CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> player),
                new ClearBlockingPacket()
        );
    }
}