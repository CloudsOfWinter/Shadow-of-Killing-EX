package com.clouds_of_winter.shadow_of_killing_ex.network;


import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class StartBlockingPacket {
    public StartBlockingPacket() {}

    public StartBlockingPacket(FriendlyByteBuf buf) {}

    public void toBytes(FriendlyByteBuf buf) {}

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null) {
                BlockHandler.tryStartBlocking(player);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}