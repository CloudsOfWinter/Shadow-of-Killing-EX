package com.clouds_of_winter.shadow_of_killing_ex.item.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.TridentRiptideEnchantment;

public class FlameSurgeEnchantment extends Enchantment {
    public FlameSurgeEnchantment(Rarity rarity, EquipmentSlot... slots) {
        super(rarity, EnchantmentCategory.TRIDENT, slots);
    }


    public int getMinCost(int p_45254_) {
        return 10 + p_45254_ * 7;
    }

    public int getMaxCost(int p_45258_) {
        return 50;
    }

    public int getMaxLevel() {
        return 3;
    }
    public boolean checkCompatibility(Enchantment p_44590_) {
        return !(p_44590_ instanceof TridentRiptideEnchantment) && super.checkCompatibility(p_44590_);
    }
}