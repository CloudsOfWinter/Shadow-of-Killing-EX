package com.clouds_of_winter.shadow_of_killing_ex.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class HoldBlockingPacket {
    public HoldBlockingPacket() {}

    public HoldBlockingPacket(FriendlyByteBuf buf) {}

    public void toBytes(FriendlyByteBuf buf) {}

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null) {
                BlockHandler.tickBlocking(player);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}