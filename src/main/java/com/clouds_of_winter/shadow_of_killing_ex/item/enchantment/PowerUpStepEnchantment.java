package com.clouds_of_winter.shadow_of_killing_ex.item.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Wearable;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

public class PowerUpStepEnchantment extends Enchantment {
    public PowerUpStepEnchantment() {
        super(Rarity.UNCOMMON, EnchantmentCategory.BREAKABLE, new EquipmentSlot[]{EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND});
    }

    @Override
    public int getMinCost(int level) {
        return 10 + level * 5;
    }

    @Override
    public int getMaxCost(int level) {
        return getMinCost(level) + 20;
    }

    @Override
    public int getMaxLevel() {
        return 1;
    }


    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack) {
        return isAllowed(stack);
    }

    @Override
    public boolean canEnchant(ItemStack stack) {
        return isAllowed(stack);
    }

    private boolean isAllowed(ItemStack stack) {
        if (stack.getMaxStackSize() > 1) {
            return false;
        }
        if (stack.getItem() instanceof Wearable) {
            return false;
        }
        return true;
    }
}
