package com.clouds_of_winter.shadow_of_killing_ex.network;

import com.clouds_of_winter.shadow_of_killing_ex.item.BlackSword;
import com.clouds_of_winter.shadow_of_killing_ex.util.ShieldData;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import com.clouds_of_winter.shadow_of_killing_ex.client.AttackHandler;
import com.clouds_of_winter.shadow_of_killing_ex.client.ClientEvents;
import java.util.function.Supplier;

public class ClearBlockingPacket {
    public ClearBlockingPacket() {}
    public ClearBlockingPacket(FriendlyByteBuf buf) {}
    public void toBytes(FriendlyByteBuf buf) {}

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
                Player player = Minecraft.getInstance().player;
                if (player == null) return;
                for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                    ItemStack stack = player.getInventory().getItem(i);
                    if (stack.getItem() instanceof BlackSword) {
                        ShieldData.clearAllBlockingData(stack);
                    }
                }
                ItemStack main = player.getMainHandItem();
                if (main.getItem() instanceof BlackSword) ShieldData.clearAllBlockingData(main);
                ItemStack off = player.getOffhandItem();
                if (off.getItem() instanceof BlackSword) ShieldData.clearAllBlockingData(off);

                ClientEvents.resetBlockingState();
                AttackHandler.resetAttackState();

                player.getInventory().setChanged();
            });
        });
        ctx.get().setPacketHandled(true);
    }
}