package com.clouds_of_winter.shadow_of_killing_ex.network;

import com.clouds_of_winter.shadow_of_killing_ex.client.ClientEvents;
import com.clouds_of_winter.shadow_of_killing_ex.util.ShieldData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class PerfectBlockPacket {
    public PerfectBlockPacket() {}

    public PerfectBlockPacket(FriendlyByteBuf buf) {}

    public void toBytes(FriendlyByteBuf buf) {}

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null) {
                ItemStack stack = BlockHandler.getBlackSword(player);
                if (!stack.isEmpty()) {
                    if (!player.getCooldowns().isOnCooldown(stack.getItem())) {
                        BlockHandler.markPerfectBlock(player);
                    }
                }
            }

            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
                ClientEvents.onPerfectBlockCompleted();
            });
        });
        ctx.get().setPacketHandled(true);
    }
}