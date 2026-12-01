package com.clouds_of_winter.shadow_of_killing_ex.mixin;

import com.clouds_of_winter.shadow_of_killing_ex.init.ModEnchantments;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Mixin(Player.class)
public class SpeedEnchantmentMixin {












    @ModifyVariable(method = "travel", at = @At("HEAD"), argsOnly = true)
    private Vec3 modifyTravelVector(Vec3 travelVector) {
        Player player = (Player) (Object) this;
        if ( player.isUsingItem() && !player.isPassenger()) {
            ItemStack item = player.getUseItem();
            if (!item.isEmpty() && EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.POWER_UP_STEP.get(), item) > 0) {
                return new Vec3(travelVector.x * 5.0, travelVector.y, travelVector.z * 5.0);
            }
        }
        return travelVector;
    }
}