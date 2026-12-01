package com.clouds_of_winter.shadow_of_killing_ex.item;


import com.clouds_of_winter.shadow_of_killing_ex.init.ModEnchantments;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;

import java.util.List;

public class SoulShatteringWarhammer extends AxeItem {

    private final float extraAttackDamage;
    private static final float AOE2_RADIUS = 0.75f;

    public SoulShatteringWarhammer(Tier tier, float attackDamage, float attackSpeed, Properties properties) {
        super(tier, attackDamage, attackSpeed, properties);
        this.extraAttackDamage = attackDamage;
    }

    private float getTotalBaseDamage() {
        return getTier().getAttackDamageBonus() + extraAttackDamage;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player, net.minecraft.world.InteractionHand hand) {
        player.startUsingItem(hand);
        return net.minecraft.world.InteractionResultHolder.consume(player.getItemInHand(hand));
    }
    private int[] getChargeThresholds(Player player) {
        ItemStack stack = player.getMainHandItem();
        int lvl = EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.SHORTEN.get(), stack);
        if (lvl <= 0) {
            return new int[]{20, 40, 60};
        } else if (lvl == 1) {
            return new int[]{12, 24, 36};
        } else if (lvl == 2) {
            return new int[]{8, 16, 24};
        } else if (lvl == 3) {
            return new int[]{4, 8, 12};
        } else { // lvl >= 4
            return new int[]{0, 0, 0};
        }
    }

    @Override
    public void onUseTick(Level level, LivingEntity livingEntity, ItemStack stack, int remainingTicks) {
        if (!(livingEntity instanceof Player player)) return;
        if (level.isClientSide) {
            int useTime = getUseDuration(stack) - remainingTicks;
            int[] thresholds = getChargeThresholds(player);

            if (useTime == thresholds[2]) {
                player.playSound(SoundEvents.IRON_GOLEM_DEATH, 1.0f, 1.0f);
            } else if (useTime == thresholds[1] && thresholds[1] != thresholds[2]) {
                player.playSound(SoundEvents.RESPAWN_ANCHOR_CHARGE, 1.0f, 1.2f);
            } else if (useTime == thresholds[0] && thresholds[0] != thresholds[1] && thresholds[0] != thresholds[2]) {
                player.playSound(SoundEvents.RESPAWN_ANCHOR_CHARGE, 1.0f, 1.0f);
            }
        }
        super.onUseTick(level, livingEntity, stack, remainingTicks);
    }

    private Entity getTargetEntity(Player player, double maxDistance) {
        Vec3 eyePos = player.getEyePosition(1.0F);
        Vec3 lookVec = player.getViewVector(1.0F);
        Vec3 endPos = eyePos.add(lookVec.scale(maxDistance));
        AABB searchBox = player.getBoundingBox().inflate(maxDistance);
        List<Entity> entities = player.level.getEntities(player, searchBox,
                e -> e instanceof LivingEntity && e != player && e.isAlive());

        Entity closest = null;
        double closestDistance = Double.MAX_VALUE;
        for (Entity entity : entities) {
            Vec3 hitVec = entity.getBoundingBox().clip(eyePos, endPos).orElse(null);
            if (hitVec != null) {
                double dist = eyePos.distanceTo(hitVec);
                if (dist < closestDistance) {
                    closestDistance = dist;
                    closest = entity;
                }
            }
        }
        return closest;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int timeCharged) {
        if (!(livingEntity instanceof Player player)) return;
        if (level.isClientSide) return;

        int[] thresholds = getChargeThresholds(player);
        int useTicks = player.getTicksUsingItem();
        int chargeLevel = 0;
        if (useTicks >= thresholds[2]) chargeLevel = 3;
        else if (useTicks >= thresholds[1]) chargeLevel = 2;
        else if (useTicks >= thresholds[0]) chargeLevel = 1;

        float baseDamage = getTotalBaseDamage();
        float damageMultiplier;
        if (chargeLevel == 0) {
            damageMultiplier = 0.5F;
        } else {
            damageMultiplier = 1.0F + 0.5F * chargeLevel;
        }
        float totalDamage = baseDamage * damageMultiplier;

        double reachDistance = player.getAttribute(ForgeMod.REACH_DISTANCE.get()).getValue();

        Entity targetEntity = getTargetEntity(player, reachDistance);

        HitResult hitResult = player.pick(reachDistance, 0.0F, false);
        Vec3 hitPos = null;
        if (hitResult.getType() == HitResult.Type.ENTITY) {
            hitPos = ((EntityHitResult) hitResult).getEntity().position();
        } else if (hitResult.getType() == HitResult.Type.BLOCK) {
            BlockHitResult blockHit = (BlockHitResult) hitResult;
            hitPos = Vec3.atCenterOf(blockHit.getBlockPos());
        }
        if (hitPos == null && targetEntity != null) {
            hitPos = targetEntity.position();
        }

        if (chargeLevel == 0) {
            if (targetEntity instanceof LivingEntity) {
                doDamage(player, (LivingEntity) targetEntity, totalDamage, level);
                stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
            }
            return;
        }

        if (chargeLevel == 1) {
            if (targetEntity instanceof LivingEntity) {
                doDamage(player, (LivingEntity) targetEntity, totalDamage, level);
                stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
            }
            level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.0f, 1.0f);
            return;
        }

        if (hitPos == null) return;

        float radius = (chargeLevel == 2) ? AOE2_RADIUS : 1.5f;
        AABB area = new AABB(
                hitPos.x - radius, hitPos.y - radius, hitPos.z - radius,
                hitPos.x + radius, hitPos.y + radius, hitPos.z + radius
        );

        List<Entity> entities = level.getEntities(player, area,
                e -> e != player && e.isAlive() && e instanceof LivingEntity);
        if (targetEntity instanceof LivingEntity && !entities.contains(targetEntity)) {
            entities.add(targetEntity);
        }

        for (Entity e : entities) {
            doDamage(player, (LivingEntity) e, totalDamage, level);
        }

        if (!entities.isEmpty()) {
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
        }

        level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.0f, 1.0f);
    }

    private void doDamage(Player player, LivingEntity target, float damage, Level level) {
        if (target instanceof net.minecraft.world.entity.OwnableEntity) {
            Entity owner = ((net.minecraft.world.entity.OwnableEntity) target).getOwner();
            if (owner == player) {
                return;
            }
        }
        if (target instanceof net.minecraft.world.entity.animal.horse.AbstractHorse) {
            net.minecraft.world.entity.animal.horse.AbstractHorse horse = (net.minecraft.world.entity.animal.horse.AbstractHorse) target;
            java.util.UUID ownerUUID = horse.getOwnerUUID();
            if (ownerUUID != null && ownerUUID.equals(player.getUUID())) {
                return;
            }
        }


        ItemStack stack = player.getMainHandItem();

        int knockbackLevel = EnchantmentHelper.getKnockbackBonus(player);
        if (knockbackLevel > 0) {
            double dx = player.getX() - target.getX();
            double dz = player.getZ() - target.getZ();
            float strength = 0.6f + 0.2f * knockbackLevel;
            target.knockback(strength, dx, dz);
        }

        int fireAspectLevel = EnchantmentHelper.getFireAspect(player);
        if (fireAspectLevel > 0) {
            target.setSecondsOnFire(fireAspectLevel * 4);
        }

        target.hurt(DamageSource.playerAttack(player), damage);

        if (target instanceof Player) {
            Player targetPlayer = (Player) target;
            ItemStack attackItem = stack;
            ItemStack targetUseItem = targetPlayer.isUsingItem() ? targetPlayer.getUseItem() : ItemStack.EMPTY;
            if (!attackItem.isEmpty() && !targetUseItem.isEmpty() && attackItem.getItem() instanceof AxeItem && targetUseItem.is(net.minecraft.world.item.Items.SHIELD)) {
                float chance = 0.25F + (float) EnchantmentHelper.getBlockEfficiency(player) * 0.05F;
                if (player.getRandom().nextFloat() < chance) {
                    targetPlayer.getCooldowns().addCooldown(net.minecraft.world.item.Items.SHIELD, 100);
                    level.broadcastEntityEvent(targetPlayer, (byte) 30);
                }
            }
        }
    }
}