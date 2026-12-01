package com.clouds_of_winter.shadow_of_killing_ex.mixin;


import com.clouds_of_winter.shadow_of_killing_ex.init.ModEnchantments;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.Map;

@Mixin(AnvilMenu.class)
public class AnvilMenuMixin {

    @ModifyVariable(method = "createResult", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;setEnchantments(Ljava/util/Map;Lnet/minecraft/world/item/ItemStack;)V"),ordinal = 0)
    private Map<Enchantment, Integer> modifyEnchantmentLevels(Map<Enchantment, Integer> map) {
        AnvilMenu menu = (AnvilMenu) (Object) this;
        ItemStack leftItem = menu.getSlot(0).getItem();
        ItemStack rightItem = menu.getSlot(1).getItem();

        if (leftItem.isEmpty() || rightItem.isEmpty()) {
            return map;
        }

        Map<Enchantment, Integer> leftEnchants = EnchantmentHelper.getEnchantments(leftItem);
        Map<Enchantment, Integer> rightEnchants = EnchantmentHelper.getEnchantments(rightItem);

        Enchantment fallen = ModEnchantments.INSIGHT_SLASH.get();
        Enchantment melee = ModEnchantments.SHORTEN.get();

        if (fallen == null && melee == null) {
            return map;
        }

        for (Map.Entry<Enchantment, Integer> entry : map.entrySet()) {
            Enchantment ench = entry.getKey();
            if (ench == fallen || ench == melee) {
                int leftLevel = leftEnchants.getOrDefault(ench, 0);
                int rightLevel = rightEnchants.getOrDefault(ench, 0);
                int combined = leftLevel + rightLevel;
                int maxLevel = ench.getMaxLevel();
                if (combined > maxLevel) combined = maxLevel;
                map.put(ench, combined);
            }
        }
        return map;
    }
}
