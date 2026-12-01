package com.clouds_of_winter.shadow_of_killing_ex.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class ColdResistance  extends MobEffect {
    public ColdResistance() {
        super(MobEffectCategory.BENEFICIAL, 0x88C9FF);
    }


    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        entity.setTicksFrozen(0);
        entity.setIsInPowderSnow(false);
        super.applyEffectTick(entity,amplifier);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }
}
