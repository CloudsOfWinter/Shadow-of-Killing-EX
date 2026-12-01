package com.clouds_of_winter.shadow_of_killing_ex.init;


import com.clouds_of_winter.shadow_of_killing_ex.ShadowofKillingEX;
import com.clouds_of_winter.shadow_of_killing_ex.item.enchantment.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;


public class ModEnchantments {
    public static final DeferredRegister<Enchantment> ENCHANTMENTS = DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, ShadowofKillingEX.MOD_ID);

    public static final RegistryObject<Enchantment> INSIGHT_SLASH  = ENCHANTMENTS.register("insight_slash", InsightSlashEnchantment::new);




    public static final RegistryObject<Enchantment> FLAME_SURGE =
            ENCHANTMENTS.register("flame_surge",
                    () -> new FlameSurgeEnchantment(Enchantment.Rarity.RARE,
                            EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND));



    public static final RegistryObject<Enchantment> CURSE_OF_BURNING =
            ENCHANTMENTS.register("curse_of_burning",
                    () -> new CurseOfBurningEnchantment(Enchantment.Rarity.VERY_RARE, EquipmentSlot.values()));



    public static final RegistryObject<Enchantment> SHORTEN = ENCHANTMENTS.register("shorten", ShortenEnchantment::new);




    public static final RegistryObject<Enchantment> POWER_UP_STEP =
            ENCHANTMENTS.register("power_up_step", PowerUpStepEnchantment::new);
}