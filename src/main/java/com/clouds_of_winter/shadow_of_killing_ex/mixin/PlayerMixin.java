package com.clouds_of_winter.shadow_of_killing_ex.mixin;

import com.clouds_of_winter.shadow_of_killing_ex.item.BlackSword;
import com.clouds_of_winter.shadow_of_killing_ex.network.BlockHandler;
import com.clouds_of_winter.shadow_of_killing_ex.network.PerfectBlockPacket;
import com.clouds_of_winter.shadow_of_killing_ex.network.PacketHandler;
import com.clouds_of_winter.shadow_of_killing_ex.util.ShieldData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public class PlayerMixin {
    private ItemStack getBlackSword(Player player) {
        ItemStack mainHand = player.getMainHandItem();
        ItemStack offHand = player.getOffhandItem();

        if (mainHand.getItem() instanceof BlackSword) {
            return mainHand;
        } else if (offHand.getItem() instanceof BlackSword) {
            return offHand;
        }
        return ItemStack.EMPTY;
    }


    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    public void onHurt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        Player player = (Player) (Object) this;

        ItemStack stack = getBlackSword(player);
        if (stack.isEmpty()) return;

        if (!ShieldData.isBlocking(stack)) return;

        Entity attacker = source.getEntity();

        long elapsed = player.tickCount - ShieldData.getStartTime(stack);

        int perfectWindow = BlockHandler.getInsightSlashWindow(stack);

        cir.setReturnValue(false);
        cir.cancel();

        if (elapsed <= perfectWindow) {

            player.level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 1.0F, 1.2F);


            boolean isThornsDamage = source.getMsgId().equals("thorns");


            if (attacker != null && attacker instanceof LivingEntity livingAttacker && livingAttacker != player
                    && !isThornsDamage) {
                float attackDamage = ((BlackSword) stack.getItem()).getDamage();
                livingAttacker.hurt(DamageSource.playerAttack(player), attackDamage);


                player.invulnerableTime = 4;
            }

            if (player instanceof ServerPlayer serverPlayer) {
                BlockHandler.markPerfectBlock(serverPlayer);

                PacketHandler.CHANNEL.send(
                        PacketDistributor.PLAYER.with(() -> serverPlayer),
                        new PerfectBlockPacket()
                );
            }

            ShieldData.setStartTime(stack, player.tickCount);

        } else {
            player.level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.6F, 1.0F);

            ShieldData.setBlocking(stack, false);
            ShieldData.setParrying(stack, 0.0f);
            player.getInventory().setChanged();

            int cooldownTicks = BlockHandler.getCooldownTicks(stack);
            player.getCooldowns().addCooldown(stack.getItem(), cooldownTicks);

            BlockHandler.isPerfectBlocking = false;
            BlockHandler.blockStartTime = 0;
            BlockHandler.clearState();
        }
    }
}