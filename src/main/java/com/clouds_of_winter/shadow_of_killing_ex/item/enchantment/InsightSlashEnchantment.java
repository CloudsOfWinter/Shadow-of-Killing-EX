package com.clouds_of_winter.shadow_of_killing_ex.item.enchantment;

import com.clouds_of_winter.shadow_of_killing_ex.item.BlackSword;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

public class InsightSlashEnchantment extends Enchantment {

    private static final int MAX_LEVEL = 5;

    public InsightSlashEnchantment() {
        super(Rarity.UNCOMMON, EnchantmentCategory.WEAPON, new EquipmentSlot[]{EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND});
    }

    @Override
    public int getMaxLevel() {
        return MAX_LEVEL;
    }

    @Override
    public int getMinCost(int level) {
        return 5 + (level - 1) * 8;
    }

    @Override
    public int getMaxCost(int level) {
        return getMinCost(level) + 20;
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack) {
        return stack.getItem() instanceof BlackSword;
    }

    @Override
    public boolean canEnchant(ItemStack stack) {
        return stack.getItem() instanceof BlackSword;
    }

    public static float getExtraTime(int level) {
        return Math.min(level * 0.1f, 1.0f);
    }

    public static int getReducedCooldown(int level) {
        int reduction = (int)(level * 0.6f * 20);
        return Math.max(0, 60 - reduction);
    }


    @Override
    public boolean isDiscoverable() {
        return false;
    }
}