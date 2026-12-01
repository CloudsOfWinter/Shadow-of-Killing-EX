package com.clouds_of_winter.shadow_of_killing_ex.item;

import com.clouds_of_winter.shadow_of_killing_ex.entity.projectile.ThrownStardemonBattleaxe;
import com.clouds_of_winter.shadow_of_killing_ex.init.ModEnchantments;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class StardemonBattleaxe  extends AxeItem {
    private final Multimap<Attribute, AttributeModifier> defaultModifiers;


    public StardemonBattleaxe(Tier p_40521_, float p_40522_, float p_40523_, Properties p_40524_) {
        super(p_40521_, p_40522_, p_40523_, p_40524_);

        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
        this.defaultModifiers = builder.build();

    }

    public UseAnim getUseAnimation(ItemStack p_43417_) {
        return UseAnim.SPEAR;
    }

    public int getUseDuration(ItemStack p_43419_) {
        return 72000;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int useTick) {
        if (entity instanceof Player player) {
            int i = this.getUseDuration(stack) - useTick;
            if (i >= 10) {
                int riptideLevel = EnchantmentHelper.getRiptide(stack);
                int fireDashLevel = EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.FLAME_SURGE.get(), stack);
                boolean inWaterOrRain = player.isInWaterOrRain();
                boolean inFire = player.isOnFire() || player.isInLava();
                boolean riptideDash = riptideLevel > 0 && inWaterOrRain;
                boolean fireDash = fireDashLevel > 0 && inFire;

                if (!level.isClientSide) {
                    stack.hurtAndBreak(1, player, (p) -> p.broadcastBreakEvent(player.getUsedItemHand()));
                }

                if (riptideDash || fireDash) {
                    int effectiveLevel = riptideDash ? riptideLevel : fireDashLevel;
                    float yRot = player.getYRot();
                    float xRot = player.getXRot();
                    float f1 = -Mth.sin(yRot * ((float) Math.PI / 180F)) * Mth.cos(xRot * ((float) Math.PI / 180F));
                    float f2 = -Mth.sin(xRot * ((float) Math.PI / 180F));
                    float f3 = Mth.cos(yRot * ((float) Math.PI / 180F)) * Mth.cos(xRot * ((float) Math.PI / 180F));
                    float f4 = Mth.sqrt(f1 * f1 + f2 * f2 + f3 * f3);
                    float speed = 3.0F * ((1.0F + (float) effectiveLevel) / 4.0F);
                    f1 = (f1 / f4) * speed;
                    f2 = (f2 / f4) * speed;
                    f3 = (f3 / f4) * speed;
                    player.push(f1, f2, f3);
                    player.startAutoSpinAttack(20);
                    if (player.isOnGround()) {
                        player.move(MoverType.SELF, new Vec3(0.0D, 1.1999999D, 0.0D));
                    }

                    SoundEvent soundevent;
                    if (effectiveLevel >= 3) soundevent = SoundEvents.TRIDENT_RIPTIDE_3;
                    else if (effectiveLevel == 2) soundevent = SoundEvents.TRIDENT_RIPTIDE_2;
                    else soundevent = SoundEvents.TRIDENT_RIPTIDE_1;
                    level.playSound(null, player, soundevent, SoundSource.PLAYERS, 1.0F, 1.0F);
                } else {
                    if (!level.isClientSide) {
                        ThrownStardemonBattleaxe projectile = new ThrownStardemonBattleaxe(level, player, stack);
                        projectile.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 2.5F, 1.0F);
                        if (player.getAbilities().instabuild) {
                            projectile.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
                        }
                        level.addFreshEntity(projectile);
                        level.playSound(null, projectile, SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 1.0F, 1.0F);

                        if (!player.getAbilities().instabuild) {
                            stack.shrink(1);
                        }
                    }
                    player.awardStat(Stats.ITEM_USED.get(this));
                }
            }
        }
    }



    public InteractionResultHolder<ItemStack> use(Level p_43405_, Player p_43406_, InteractionHand p_43407_) {
        ItemStack itemstack = p_43406_.getItemInHand(p_43407_);
        if (itemstack.getDamageValue() >= itemstack.getMaxDamage() - 1) {
            return InteractionResultHolder.fail(itemstack);
        } else if (EnchantmentHelper.getRiptide(itemstack) > 0 && !p_43406_.isInWaterOrRain()) {
            return InteractionResultHolder.fail(itemstack);
        } else {
            p_43406_.startUsingItem(p_43407_);
            return InteractionResultHolder.consume(itemstack);
        }
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        super.hurtEnemy(stack, target, attacker);
        stack.hurtAndBreak(1, attacker, (p) -> p.broadcastBreakEvent(EquipmentSlot.MAINHAND));
        return true;
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        super.mineBlock(stack, level, state, pos, miner);
        if (state.getDestroySpeed(level, pos) != 0.0D) {
            stack.hurtAndBreak(2, miner, (p) -> p.broadcastBreakEvent(EquipmentSlot.MAINHAND));
        }
        return true;
    }


    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        if (enchantment.category == EnchantmentCategory.TRIDENT) {
            return true;
        }
        return super.canApplyAtEnchantingTable(stack, enchantment);
    }

}
