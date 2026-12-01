package com.clouds_of_winter.shadow_of_killing_ex.mixin;

import com.clouds_of_winter.shadow_of_killing_ex.init.ModEnchantments;
import com.clouds_of_winter.shadow_of_killing_ex.item.StardemonBattleaxe;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void onHurt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        ItemStack mainHand = self.getMainHandItem();
        ItemStack offHand = self.getOffhandItem();
        boolean hasAxe = mainHand.getItem() instanceof StardemonBattleaxe || offHand.getItem() instanceof StardemonBattleaxe;
        if (hasAxe) {
            if (source.isFire()) {
                cir.setReturnValue(false);
            }
        }
    }












































    @Inject(method = "aiStep", at = @At("TAIL"))
    private void onAiStep(CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;

        // 仅服务端执行，避免双端不一致
        if (entity.level.isClientSide()) {
            return;
        }

        // ★ 关键：如果实体在水中、雨中或气泡柱中，燃烧诅咒失效，并强制熄灭火焰
        if (entity.isInWaterRainOrBubble()) {
            if (entity.getRemainingFireTicks() > 0) {
                entity.setRemainingFireTicks(0);   // 立即灭火
            }
            return; // 跳过后续所有检查，不再触发燃烧
        }

        // ------- 以下为原有附魔检查逻辑 -------
        boolean hasBurnCurse = false;

        // 检查所有盔甲槽位
        for (ItemStack stack : entity.getArmorSlots()) {
            if (!stack.isEmpty() && stack.getEnchantmentLevel(ModEnchantments.CURSE_OF_BURNING.get()) > 0) {
                hasBurnCurse = true;
                break;
            }
        }

        // 检查主手
        if (!hasBurnCurse) {
            ItemStack mainHand = entity.getMainHandItem();
            if (!mainHand.isEmpty() && mainHand.getEnchantmentLevel(ModEnchantments.CURSE_OF_BURNING.get()) > 0) {
                hasBurnCurse = true;
            }
        }

        // 检查副手
        if (!hasBurnCurse) {
            ItemStack offHand = entity.getOffhandItem();
            if (!offHand.isEmpty() && offHand.getEnchantmentLevel(ModEnchantments.CURSE_OF_BURNING.get()) > 0) {
                hasBurnCurse = true;
            }
        }

        // 如果检测到附魔，且实体不在水中/雨/气泡，则让实体着火
        if (hasBurnCurse) {
            // 避免每 tick 重置计时器导致无法熄灭，仅当剩余时间不足 2 秒时才设置
            if (entity.getRemainingFireTicks() < 2) {
                entity.setSecondsOnFire(1);
            }
        }
    }
}