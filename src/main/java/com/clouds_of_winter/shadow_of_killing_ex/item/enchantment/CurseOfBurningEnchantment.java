package com.clouds_of_winter.shadow_of_killing_ex.item.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

public class CurseOfBurningEnchantment extends Enchantment {

    public CurseOfBurningEnchantment(Rarity p_45270_, EquipmentSlot... p_45271_) {
        super(p_45270_, EnchantmentCategory.BREAKABLE, p_45271_);

    }

    public int getMinCost(int p_44616_) {
        return 25;
    }

    public int getMaxCost(int p_44619_) {
        return 50;
    }

    public int getMaxLevel() {
        return 1;
    }

    public boolean isTreasureOnly() {
        return true;
    }

    public boolean isCurse() {
        return true;
    }

    @Override
    public boolean isDiscoverable() {
        return false;
    }

    @Override
    public boolean isTradeable() {
        return false;
    }
}
