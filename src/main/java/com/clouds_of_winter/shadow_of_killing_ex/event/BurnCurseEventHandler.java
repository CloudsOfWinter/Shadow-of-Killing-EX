package com.clouds_of_winter.shadow_of_killing_ex.event;

import com.clouds_of_winter.shadow_of_killing_ex.init.ModEnchantments;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class BurnCurseEventHandler {

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) {
            return;
        }

        ItemStack weapon = attacker.getMainHandItem();
        if (weapon.isEmpty() || weapon.getEnchantmentLevel(ModEnchantments.CURSE_OF_BURNING.get()) <= 0) {
            return;
        }

        LivingEntity target = event.getEntity();
        target.setSecondsOnFire(4);
    }
}