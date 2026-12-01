package com.clouds_of_winter.shadow_of_killing_ex.init;

import com.clouds_of_winter.shadow_of_killing_ex.ShadowofKillingEX;
import com.clouds_of_winter.shadow_of_killing_ex.effect.ColdResistance;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, ShadowofKillingEX.MOD_ID);

    public static final RegistryObject<MobEffect> COLD_RESISTANT = EFFECTS.register("cold_resistant", ColdResistance::new);

}
