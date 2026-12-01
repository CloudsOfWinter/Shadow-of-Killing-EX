package com.clouds_of_winter.shadow_of_killing_ex.event;

import com.clouds_of_winter.shadow_of_killing_ex.init.ModEnchantments;
import com.clouds_of_winter.shadow_of_killing_ex.item.SoulShatteringWarhammer;
import com.clouds_of_winter.shadow_of_killing_ex.ShadowofKillingEX;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ShadowofKillingEX.MOD_ID)
public class BowSpeedHandler {

    @SubscribeEvent
    public static void onUseItemTick(LivingEntityUseItemEvent.Tick event) {
        LivingEntity entity = event.getEntity();
        if (!(entity instanceof Player)) return;

        ItemStack stack = event.getItem();

        if (stack.getItem() instanceof SoulShatteringWarhammer) {
            return;
        }

        int level = EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.SHORTEN.get(), stack);
        if (level <= 0) return;

        int remaining = event.getDuration();
        if (remaining > 0) {
            int newRemaining = Math.max(0, remaining - level);
            event.setDuration(newRemaining);
        }
    }
}