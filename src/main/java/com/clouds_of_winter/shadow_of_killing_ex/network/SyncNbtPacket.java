package com.clouds_of_winter.shadow_of_killing_ex.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncNbtPacket {
    private final float parrying;
    private final float blocking;

    public SyncNbtPacket(float parrying, float blocking) {
        this.parrying = parrying;
        this.blocking = blocking;
    }

    public SyncNbtPacket(FriendlyByteBuf buf) {
        this.parrying = buf.readFloat();
        this.blocking = buf.readFloat();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeFloat(parrying);
        buf.writeFloat(blocking);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null) {
                ItemStack stack = player.getMainHandItem();
                if (!stack.isEmpty()) {
                    stack.getOrCreateTag().putFloat("parrying", parrying);
                    stack.getOrCreateTag().putFloat("blocking", blocking);
                    player.getInventory().setChanged();
                }
            }
        });
        ctx.get().setPacketHandled(true);
    }



}