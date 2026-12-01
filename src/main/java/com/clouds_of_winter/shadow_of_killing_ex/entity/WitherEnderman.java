package com.clouds_of_winter.shadow_of_killing_ex.entity;

import com.clouds_of_winter.shadow_of_killing_ex.entity.projectile.GhostAttack;
import com.clouds_of_winter.shadow_of_killing_ex.handlers.Faction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class WitherEnderman extends EnderMan {

    public WitherEnderman(EntityType<? extends WitherEnderman> p_32485_, Level p_32486_) {
        super(p_32485_, p_32486_);
        this.setPathfindingMalus(BlockPathTypes.LAVA, 8.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return EnderMan.createAttributes()
                .add(Attributes.MAX_HEALTH, 90.0D)
                .add(Attributes.ATTACK_DAMAGE, 16.0D);
    }



    public boolean canBeAffected(MobEffectInstance p_34192_) {
        return p_34192_.getEffect() != MobEffects.WITHER && super.canBeAffected(p_34192_);
    }

    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.getAvailableGoals().removeIf(goal ->
                goal.getGoal() instanceof MeleeAttackGoal
        );
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, false) {
            protected double getAttackReachSqr(LivingEntity target) {
                double baseReach = super.getAttackReachSqr(target);

                ItemStack mainHandItem = this.mob.getMainHandItem();
                if (mainHandItem.getItem() instanceof TieredItem) {
                    double mobHeight = this.mob.getBbHeight();
                    double minY = 0.3333333333333333 * mobHeight;
                    double maxY = 1.4 * mobHeight;
                    double yDiff = target.getY() - this.mob.getY();

                    if (yDiff >= minY && yDiff <= maxY) {
                        return baseReach;
                    }
                }else{
                    double mobHeight = this.mob.getBbHeight();
                    double minY = 0.3333333333333333 * mobHeight;
                    double maxY = 1.120689655172414 * mobHeight;
                    double yDiff = target.getY() - this.mob.getY();

                    if (yDiff >= minY && yDiff <= maxY) {
                        return baseReach;
                    }
                }






                return baseReach;
            }

            protected void checkAndPerformAttack(LivingEntity target, double distanceSqr) {
                ItemStack mainHandItem = this.mob.getMainHandItem();
                if (mainHandItem.getItem() instanceof TieredItem) {
                    double mobHeight = this.mob.getBbHeight();
                    double minY = 0.3333333333333333 * mobHeight;
                    double maxY = 1.4 * mobHeight;
                    double yDiff = target.getY() - this.mob.getY();
                    if (yDiff >= minY && yDiff <= maxY) {
                        double attackReachSqr = this.getAttackReachSqr(target);
                        double dx = target.getX() - this.mob.getX();
                        double dz = target.getZ() - this.mob.getZ();
                        double horizontalDistanceSqr = dx * dx + dz * dz;
                        if (horizontalDistanceSqr <= attackReachSqr && this.getTicksUntilNextAttack() <= 0) {
                            this.resetAttackCooldown();
                            this.mob.swing(InteractionHand.MAIN_HAND);
                            this.mob.doHurtTarget(target);
                        }
                    }
                } else{
                    double mobHeight = this.mob.getBbHeight();
                    double minY = 0.3333333333333333 * mobHeight;
                    double maxY = 1.120689655172414 * mobHeight;
                    double yDiff = target.getY() - this.mob.getY();
                    if (yDiff >= minY && yDiff <= maxY) {
                        double attackReachSqr = this.getAttackReachSqr(target);
                        double dx = target.getX() - this.mob.getX();
                        double dz = target.getZ() - this.mob.getZ();
                        double horizontalDistanceSqr = dx * dx + dz * dz;
                        if (horizontalDistanceSqr <= attackReachSqr && this.getTicksUntilNextAttack() <= 0) {
                            this.resetAttackCooldown();
                            this.mob.swing(InteractionHand.MAIN_HAND);
                            this.mob.doHurtTarget(target);
                        }
                    }
                }


                super.checkAndPerformAttack(target, distanceSqr);
            }
        });

        this.targetSelector.getAvailableGoals().removeIf(goal -> {
            return goal.getGoal() instanceof HurtByTargetGoal;
        });
        this.targetSelector.addGoal(2, new HurtByTargetGoal(this).setAlertOthers());
    }

    public boolean doHurtTarget(Entity target) {
        boolean flag = super.doHurtTarget(target);
        if (target instanceof LivingEntity) {
            ((LivingEntity)target).addEffect(new MobEffectInstance(MobEffects.WITHER, 200,1), this);
        }

        if (flag && target instanceof LivingEntity) {
            ItemStack mainHand = this.getMainHandItem();
            if (mainHand.getItem() instanceof TieredItem) {

                LivingEntity livingTarget = (LivingEntity) target;
                float attackDamage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
                if (attackDamage > 0) {
                    Direction facingDirection = this.getDirection();

                    Class<?> targetClass = livingTarget.getClass();
                    AABB range = this.getBoundingBox().inflate(this.getBbWidth() * 2.571428571428571, this.getBbHeight() * 0.5, this.getBbWidth() * 2.571428571428571);

                    for (Entity nearby : this.level.getEntities(this, range)) {
                        if (nearby != target && nearby != this &&
                                nearby.getClass() == targetClass && nearby instanceof LivingEntity) {
                            LivingEntity nearbyLiving = (LivingEntity) nearby;
                            if (this.hasLineOfSight(nearbyLiving)) {
                                if (!isBehind(facingDirection, nearbyLiving) && !isSameTeam(nearbyLiving)) {
                                    this.doHurtTarget(nearbyLiving);
                                }
                            }
                        }
                    }
                }
            }
        }

        if (flag && target instanceof LivingEntity) {
            ItemStack mainHandItem = this.getMainHandItem();

            if (mainHandItem.getItem() instanceof TieredItem) {
                float attackDamage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);

                if (attackDamage > 0) {
                    Direction facingDirection = this.getDirection();

                    AABB area = this.getBoundingBox().inflate(this.getBbWidth() * 2.571428571428571, this.getBbHeight() * 0.5, this.getBbWidth() * 2.571428571428571);


                    for (LivingEntity entity : this.level.getEntitiesOfClass(
                            LivingEntity.class,
                            area,
                            e -> isValidSweepTarget(target, e)
                    ))

                        if (this.hasLineOfSight(entity)) {
                            if (!isBehind(facingDirection, entity)) {
                                this.doHurtTarget(entity);
                            }
                        }

                }
            }
        }
        return flag;
    }

    private boolean isBehind(Direction facingDirection, Entity target) {
        Vec3 mobPos = this.position();
        Vec3 targetPos = target.position();
        Vec3 relativeDir = targetPos.subtract(mobPos).normalize();
        Vec3 forwardVec = Vec3.atLowerCornerOf(facingDirection.getNormal());

        return relativeDir.dot(forwardVec) < 0;
    }


    private boolean isValidSweepTarget(Entity mainTarget, LivingEntity entity) {
        if (entity == this || entity == mainTarget) return false;

        if (isSameTeam(entity)) {
            return false;
        }

        if (entity instanceof WitherEnderman) {
            return shouldAttackWitherEnderman((WitherEnderman) entity);
        }

        if (entity instanceof Mob) {
            return isMobHostile((Mob) entity);
        }

        return isEnemy(entity);
    }

    private boolean shouldAttackWitherEnderman(WitherEnderman entity) {
        return isFactionEnemy(entity) || hasCombatHistory(entity);
    }

    private boolean isMobHostile(Mob mob) {
        if (mob.getTarget() == this) return true;

        return mob.getLastHurtByMob() == this || mob.getLastHurtMob() == this;
    }

    private boolean hasCombatHistory(WitherEnderman entity) {
        if (entity.getTarget() == this) return true;

        return entity.getLastHurtByMob() == this || entity.getLastHurtMob() == this;
    }

    private boolean isFactionEnemy(WitherEnderman mob) {
        Faction our = this.getFaction();
        Faction their = mob.getFaction();

        if (isSameTeam(mob)) {
            return false;
        }

        if (our == null || their == null) {
            return false;
        }

        return our.isEnemy(their);
    }

    public boolean isEnemy(Entity entity) {
        if (entity instanceof LivingEntity living) {
            return !isSameTeam(living);
        }
        return false;
    }

    private boolean isSameTeam(LivingEntity entity) {
        return this.isAlliedTo(entity) || entity.isAlliedTo(this);
    }

    public Faction faction;

    public Faction getFaction() {
        return faction;
    }


    private int teleportCooldown = 0;
    private static final int TELEPORT_INTERVAL = 300;
    private static final String TELEPORT_COOLDOWN_TAG = "TeleportCooldown";

    private void attemptTeleportToTarget(LivingEntity target) {
        double targetX = target.getX();
        double targetY = target.getY();
        double targetZ = target.getZ();

        Vec3 teleportPos = findSafeTeleportPosition(targetX, targetY, targetZ);

        if (teleportPos != null) {
            boolean teleportSuccess = this.randomTeleport(
                    teleportPos.x,
                    teleportPos.y,
                    teleportPos.z,
                    true
            );

            if (teleportSuccess) {
                this.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F);
            }
        }
    }

    private Vec3 findSafeTeleportPosition(double x, double y, double z) {
        for (int i = 0; i < 10; i++) {
            double offsetX = x + (this.random.nextDouble() - 0.5) * 10;
            double offsetZ = z + (this.random.nextDouble() - 0.5) * 10;
            double offsetY = y + this.random.nextInt(3) - 1;

            if (isSafePosition(offsetX, offsetY, offsetZ)) {
                return new Vec3(offsetX, offsetY, offsetZ);
            }
        }
        return null;
    }

    private boolean isSafePosition(double x, double y, double z) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockPos belowPos = pos.below();

        return this.level.getBlockState(belowPos).isSolidRender(this.level, belowPos) &&
                !this.level.getBlockState(pos).isSuffocating(this.level, pos) &&
                !this.level.getBlockState(pos.above()).isSuffocating(this.level, pos.above()) &&
                !this.level.containsAnyLiquid(new AABB(x - 0.3, y, z - 0.3, x + 0.3, y + 2, z + 0.3));
    }


    @Override
    public boolean randomTeleport(double x, double y, double z, boolean particleEffects) {
        boolean teleportSuccess = super.randomTeleport(x, y, z, particleEffects);

        if (teleportSuccess && this.getTarget() != null && witherSkullCooldown <= 0) {
            createWitherCloudAtCurrentPosition();
        }

        if (teleportSuccess && this.getTarget() != null && witherSkullCooldown <= 0) {
            shootWitherSkull(this.getTarget());
            witherSkullCooldown = WITHER_SKULL_COOLDOWN;
        }

        return teleportSuccess;
    }

    private void createWitherCloudAtCurrentPosition() {
        AreaEffectCloud areaeffectcloud = new AreaEffectCloud(this.level, this.getX(), this.getY(), this.getZ());
        areaeffectcloud.setRadius(3);
        areaeffectcloud.setRadiusOnUse(-0.5F);
        areaeffectcloud.setWaitTime(10);
        areaeffectcloud.setDuration(areaeffectcloud.getDuration() / 2);
        areaeffectcloud.setRadiusPerTick(-areaeffectcloud.getRadius() / (float)areaeffectcloud.getDuration());
        areaeffectcloud.addEffect(new MobEffectInstance(MobEffects.WITHER, 160,1));
        this.level.addFreshEntity(areaeffectcloud);
    }


    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getDirectEntity() instanceof GhostAttack) {
            GhostAttack skull = (GhostAttack) source.getDirectEntity();
            if (skull.getOwner() == this) {
                return false;
            }
        }


        return super.hurt(source, amount);
    }

    private static final int WITHER_SKULL_COOLDOWN = 300;
    private int witherSkullCooldown = 0;

    @Override
    public void tick() {
        super.tick();

        if (witherSkullCooldown > 0) {
            witherSkullCooldown--;
        }




        if (!this.level.isClientSide) {
            if (teleportCooldown > 0) {
                teleportCooldown--;
            }

            if (teleportCooldown <= 0) {
                LivingEntity target = this.getTarget();
                if (target != null && this.canAttack(target)) {
                    attemptTeleportToTarget(target);
                    teleportCooldown = TELEPORT_INTERVAL;
                }
            }
        }



    }

    private void shootWitherSkull(LivingEntity target) {
        Vec3 lookVec = this.getViewVector(1.0F);
        double dX = target.getX() - (this.getX() + lookVec.x * 2.0D);
        double dY = target.getY(0.5D) - (this.getY(0.5D));
        double dZ = target.getZ() - (this.getZ() + lookVec.z * 2.0D);

        GhostAttack witherSkull = new GhostAttack(this.level, this, dX, dY, dZ);

        witherSkull.setPos(this.getX() + lookVec.x * 2.0D, this.getY(0.5D), this.getZ() + lookVec.z * 2.0D);

        this.level.addFreshEntity(witherSkull);

        this.level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.WITHER_SHOOT, SoundSource.HOSTILE, 1.0F, 1.0F);
    }
    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("WitherSkullCooldown", witherSkullCooldown);


        compound.putInt(TELEPORT_COOLDOWN_TAG, teleportCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("WitherSkullCooldown")) {
            witherSkullCooldown = compound.getInt("WitherSkullCooldown");
        }


        if (compound.contains(TELEPORT_COOLDOWN_TAG, Tag.TAG_INT)) {
            teleportCooldown = compound.getInt(TELEPORT_COOLDOWN_TAG);
        }
        if (teleportCooldown < 0) {
            teleportCooldown = 0;
        }
    }
}
