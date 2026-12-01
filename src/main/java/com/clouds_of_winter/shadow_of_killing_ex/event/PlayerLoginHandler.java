package com.clouds_of_winter.shadow_of_killing_ex.event;

import com.clouds_of_winter.shadow_of_killing_ex.item.BlackSword;
import com.clouds_of_winter.shadow_of_killing_ex.util.ShieldData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class PlayerLoginHandler {

    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();
        if (player == null) return;

        clearBlackSwordState(player.getMainHandItem());
        clearBlackSwordState(player.getOffhandItem());

        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            clearBlackSwordState(player.getInventory().getItem(i));
        }

        player.getInventory().setChanged();
    }

    private void clearBlackSwordState(ItemStack stack) {
        if (stack.getItem() instanceof BlackSword) {
            ShieldData.clearAllBlockingData(stack);
        }
    }
}