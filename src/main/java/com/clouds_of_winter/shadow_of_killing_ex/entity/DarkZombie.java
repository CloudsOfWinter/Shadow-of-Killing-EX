package com.clouds_of_winter.shadow_of_killing_ex.entity;

import com.clouds_of_winter.shadow_of_killing_ex.handlers.Faction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.ZombieAttackGoal;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class DarkZombie extends Zombie {
    protected ItemStack getSkull() {
        return ItemStack.EMPTY;
    }

    public void tick() {
        super.tick();
        if (this.level!= null) {
            double entitySize = this.getBbWidth() + this.getBbHeight();

            double detectionRange = 19.6078 * entitySize;

            for (Entity entity : this.level.getEntities(this, this.getBoundingBox().inflate(detectionRange))) {
                ResourceLocation entityTypeKey = EntityType.getKey(entity.getType());
                if (entityTypeKey!= null && entityTypeKey.toString().equals("rottencreatures:immortal") || entityTypeKey.toString().equals("rottencreatures:zap")) {
                    if (this.hasLineOfSight(entity)) {
                        entity.kill();
                    }
                }
            }
        }

        if (this.level!= null) {
            double entitySize = this.getBbWidth() + this.getBbHeight();

            double detectionRange = 0.392156862745098 * entitySize;

            for (Entity entity : this.level.getEntities(this, this.getBoundingBox().inflate(detectionRange))) {
                ResourceLocation entityTypeKey = EntityType.getKey(entity.getType());
                if (entityTypeKey!= null && entityTypeKey.toString().equals("rottencreatures:immortal") || entityTypeKey.toString().equals("rottencreatures:zap")) {
                    entity.kill();
                }
            }
        }
    }

    public void aiStep() {
        super.aiStep();

        if (this.isAlive()) {
            boolean flag = this.Sensitiveduringtheday() && this.Burningduringtheday();
            if (flag) {
                ItemStack itemstack = this.getItemBySlot(EquipmentSlot.HEAD);
                if (!itemstack.isEmpty()) {
                    flag = false;
                }

                if (flag) {
                    this.setSecondsOnFire(8);
                }
            }
        }

    }


    protected boolean Sensitiveduringtheday() {
        return true;
    }

    protected boolean Burningduringtheday() {
        if (this.level.isDay() && !this.level.isClientSide) {
            float f = this.getLightLevelDependentMagicValue();
            BlockPos blockpos = new BlockPos(this.getX(), this.getEyeY(), this.getZ());
            boolean flag = this.isInWaterRainOrBubble() || this.isInPowderSnow || this.wasInPowderSnow;
            if (f > 0.5F && this.random.nextFloat() * 30.0F < (f - 0.4F) * 2.0F && !flag && this.level.canSeeSky(blockpos)) {
                return true;
            }
        }

        return false;
    }

    protected boolean isSunBurnTick() {
        return false;
    }

    protected boolean isSunSensitive() {
        return false;
    }

    public DarkZombie(EntityType<? extends DarkZombie> p_34271_, Level p_34272_) {
        super(p_34271_, p_34272_);
    }


    public static AttributeSupplier.Builder createAttributes() {
        return Zombie.createAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.ATTACK_DAMAGE, 14.0D)
                .add(Attributes.ARMOR, 10.0D);
    }

    protected void registerGoals() {
        super.registerGoals();
    }

    protected void addBehaviourGoals() {
        super.addBehaviourGoals();
        this.goalSelector.getAvailableGoals().removeIf(goal ->
                goal.getGoal() instanceof ZombieAttackGoal
        );
        this.goalSelector.addGoal(2, new ZombieAttackGoal(this, 1.0D, false){
            protected double getAttackReachSqr(LivingEntity target) {
                double baseReach = super.getAttackReachSqr(target);

                ItemStack mainHandItem = this.mob.getMainHandItem();
                if (mainHandItem.getItem() instanceof TieredItem) {
                    double mobHeight = this.mob.getBbHeight();
                    double minY = 0.5 * mobHeight;
                    double maxY = 1.4 * mobHeight;
                    double yDiff = target.getY() - this.mob.getY();

                    if (yDiff >= minY && yDiff <= maxY) {
                        return baseReach;
                    }
                }else {
                    double mobHeight = this.mob.getBbHeight();
                    double minY = 0.5 * mobHeight;
                    double maxY = 1.107692307692308 * mobHeight;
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
                    double minY = 0.5 * mobHeight;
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
                } else {
                    double mobHeight = this.mob.getBbHeight();
                    double minY = 0.5 * mobHeight;
                    double maxY = 1.107692307692308 * mobHeight;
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
    }

    public boolean doHurtTarget(Entity target) {
        boolean flag = super.doHurtTarget(target);
        if (target instanceof LivingEntity) {
            ((LivingEntity)target).addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 80), this);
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

        if (entity.getType() == EntityType.ZOMBIE_VILLAGER) {
            return isZombieVillagerHostile((ZombieVillager) entity);
        }

        if (entity instanceof DarkZombie) {
            return shouldAttackDarkZombie((DarkZombie) entity);
        }

        if (entity instanceof Mob) {
            return isMobHostile((Mob) entity);
        }

        return isEnemy(entity);
    }

    private boolean isZombieVillagerHostile(ZombieVillager zombie_villager) {
        if (zombie_villager.getTarget() == this) return true;

        return zombie_villager.getLastHurtByMob() == this || zombie_villager.getLastHurtMob() == this;
    }

    private boolean shouldAttackDarkZombie(DarkZombie entity) {
        return isFactionEnemy(entity) || hasCombatHistory(entity);
    }

    private boolean isMobHostile(Mob mob) {
        if (mob.getTarget() == this) return true;

        return mob.getLastHurtByMob() == this || mob.getLastHurtMob() == this;
    }

    private boolean hasCombatHistory(DarkZombie entity) {
        if (entity.getTarget() == this) return true;
        return entity.getLastHurtByMob() == this || entity.getLastHurtMob() == this;
    }

    private boolean isFactionEnemy(DarkZombie mob) {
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
}
