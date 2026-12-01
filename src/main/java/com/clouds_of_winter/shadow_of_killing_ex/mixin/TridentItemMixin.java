package com.clouds_of_winter.shadow_of_killing_ex.mixin;

import com.clouds_of_winter.shadow_of_killing_ex.init.ModEnchantments;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TridentItem.class)
public class TridentItemMixin {


    @Inject(method = "releaseUsing", at = @At("HEAD"), cancellable = true)
    private void onReleaseUsing(ItemStack stack, Level level, LivingEntity entity, int useTick, CallbackInfo ci) {
        if (!(entity instanceof Player player)) return;

        int i = stack.getUseDuration() - useTick;
        if (i < 10) return;

        int flameLevel = EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.FLAME_SURGE.get(), stack);
        int riptideLevel = EnchantmentHelper.getRiptide(stack);
        boolean inFire = player.isOnFire() || player.isInLava();
        boolean inWaterOrRain = player.isInWaterOrRain();

        if (riptideLevel > 0 && inWaterOrRain) {
            return;
        }

        if (flameLevel > 0 && inFire) {
            ci.cancel();

            if (!level.isClientSide) {
                stack.hurtAndBreak(1, player, (p) -> p.broadcastBreakEvent(player.getUsedItemHand()));
            }

            float yRot = player.getYRot();
            float xRot = player.getXRot();
            float f1 = -Mth.sin(yRot * ((float) Math.PI / 180F)) * Mth.cos(xRot * ((float) Math.PI / 180F));
            float f2 = -Mth.sin(xRot * ((float) Math.PI / 180F));
            float f3 = Mth.cos(yRot * ((float) Math.PI / 180F)) * Mth.cos(xRot * ((float) Math.PI / 180F));
            float f4 = Mth.sqrt(f1 * f1 + f2 * f2 + f3 * f3);
            float speed = 3.0F * ((1.0F + (float) flameLevel) / 4.0F); // 使用火焰冲刺等级
            f1 = (f1 / f4) * speed;
            f2 = (f2 / f4) * speed;
            f3 = (f3 / f4) * speed;
            player.push(f1, f2, f3);
            player.startAutoSpinAttack(20);
            if (player.isOnGround()) {
                player.move(MoverType.SELF, new Vec3(0.0D, 1.1999999D, 0.0D));
            }

            SoundEvent soundevent;
            if (flameLevel >= 3) soundevent = SoundEvents.TRIDENT_RIPTIDE_3;
            else if (flameLevel == 2) soundevent = SoundEvents.TRIDENT_RIPTIDE_2;
            else soundevent = SoundEvents.TRIDENT_RIPTIDE_1;
            level.playSound(null, player, soundevent, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
    }
}