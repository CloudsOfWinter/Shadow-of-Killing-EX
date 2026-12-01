package com.clouds_of_winter.shadow_of_killing_ex.entity;

import com.google.common.collect.Multimap;
import com.clouds_of_winter.shadow_of_killing_ex.init.ModItems;
import com.clouds_of_winter.shadow_of_killing_ex.handlers.Faction;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;

import javax.annotation.Nullable;

public class EliteWitherZombieArcher extends AbstractSkeleton {
    private final RangedBowAttackGoal<EliteWitherZombieArcher> bowGoal = new RangedBowAttackGoal<>(this, 1.0F, 20, 15.0F);

    private final MeleeAttackGoal meleeGoal = new MeleeAttackGoal(this, 1.2D, false) {
        public void stop() {
            super.stop();
            EliteWitherZombieArcher.this.setAggressive(false);
        }

        public void start() {
            super.start();
            EliteWitherZombieArcher.this.setAggressive(true);
        }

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
            }else{
                double mobHeight = this.mob.getBbHeight();
                double minY = 0.5 * mobHeight;
                double maxY = 1.125 * mobHeight;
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
            } else{
                double mobHeight = this.mob.getBbHeight();
                double minY = 0.5 * mobHeight;
                double maxY = 1.125 * mobHeight;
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
    };

    public void WitherZombiereassessWeaponGoal() {
        if (this.level != null && !this.level.isClientSide) {
            this.goalSelector.removeGoal(this.meleeGoal);
            this.goalSelector.removeGoal(this.bowGoal);
            ItemStack itemstack = this.getItemInHand(ProjectileUtil.getWeaponHoldingHand(this, item -> item instanceof net.minecraft.world.item.BowItem));
            if (itemstack.is(Items.BOW)) {
                int i = 20;
                if (this.level.getDifficulty() != Difficulty.HARD) {
                    i = 40;
                }

                this.bowGoal.setMinAttackInterval(i);
                this.goalSelector.addGoal(4, this.bowGoal);
            } else {
                this.goalSelector.addGoal(4, this.meleeGoal);
            }
        }
    }

    @Override
    public void reassessWeaponGoal() {}

    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor p_32146_, DifficultyInstance p_32147_, MobSpawnType p_32148_, @Nullable SpawnGroupData p_32149_, @Nullable CompoundTag p_32150_) {
        p_32149_ = super.finalizeSpawn(p_32146_, p_32147_, p_32148_, p_32149_, p_32150_);
        this.WitherZombiereassessWeaponGoal();
        return p_32149_;
    }


    public void readAdditionalSaveData(CompoundTag p_32152_) {
        super.readAdditionalSaveData(p_32152_);
        this.WitherZombiereassessWeaponGoal();
        this.WitherZombiereadAdditionalSaveData(p_32152_);
    }


    public void addAdditionalSaveData(CompoundTag p_21484_) {
        super.addAdditionalSaveData(p_21484_);
        this.WitherZombieaddAdditionalSaveData(p_21484_);
    }

    public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
        super.setItemSlot(slot, stack);

        if (!this.level.isClientSide) {
            this.WitherZombiereassessWeaponGoal();
        }

    }










    public EliteWitherZombieArcher(EntityType<? extends EliteWitherZombieArcher> p_32278_, Level p_32279_) {
        super(p_32278_, p_32279_);
        this.xpReward = 85;
        this.setPathfindingMalus(BlockPathTypes.LAVA, 8.0F);
        this.WitherZombiereassessWeaponGoal();
    }



    private long lastAttackedTime = 0;
    private boolean isHealing2 = false;
    private long lastAttackTime = 0;
    private boolean isHealing = false;

    protected boolean EliteWitherZombiedoHurtTarget() {
        long currentTime = level.getGameTime();
        if (isHealing && currentTime - lastAttackTime < 41) {
            if ((currentTime - lastAttackTime) % 2 == 0) {
                if (this.isAlive()){
                    this.heal(0.45F);
                }
            }
        } else {
            isHealing = false;
        }

        return true;
    }

    protected boolean EliteWitherZombiehurt() {
        long currentTime2 = level.getGameTime();
        if (isHealing2 && currentTime2 - lastAttackedTime < 41) {
            if (this.isAlive()){
                this.heal(0.15F);
            }

        } else {
            isHealing2 = false;
        }
        return true;
    }


    protected boolean EliteWitherZombieLifeRestored() {
        if (this.isAlive() && this.tickCount % 5 == 0) {
            if (!this.isAggressive()){
                this.heal(0.1F);
            }

        }
        return true;
    }

    public void tick() {
        super.tick();
    }



    public void aiStep() {
        this.EliteWitherZombiedoHurtTarget();
        this.EliteWitherZombiehurt();
        this.EliteWitherZombieLifeRestored();


        this.WitherZombieaiStep();

        super.aiStep();
    }



    public boolean doHurtTarget(Entity p_32281_) {
        boolean flag = super.doHurtTarget(p_32281_);
        if (p_32281_ instanceof LivingEntity) {
            ((LivingEntity)p_32281_).addEffect(new MobEffectInstance(MobEffects.WITHER, 200), this);
        }
        if (flag) {
            lastAttackTime = level.getGameTime();
            isHealing = true;
        }

        if (flag && p_32281_ instanceof LivingEntity) {
            ItemStack mainHand = this.getMainHandItem();
            if (mainHand.getItem() instanceof TieredItem) {

                LivingEntity livingTarget = (LivingEntity) p_32281_;
                float attackDamage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
                if (attackDamage > 0) {
                    Direction facingDirection = this.getDirection();

                    Class<?> targetClass = livingTarget.getClass();
                    AABB range = this.getBoundingBox().inflate(this.getBbWidth() * 2.571428571428571, this.getBbHeight() * 0.5, this.getBbWidth() * 2.571428571428571);

                    for (Entity nearby : this.level.getEntities(this, range)) {
                        if (nearby != p_32281_ && nearby != this &&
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

        if (flag && p_32281_ instanceof LivingEntity) {
            ItemStack mainHandItem = this.getMainHandItem();

            if (mainHandItem.getItem() instanceof TieredItem) {
                float attackDamage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);

                if (attackDamage > 0) {
                    Direction facingDirection = this.getDirection();

                    AABB area = this.getBoundingBox().inflate(this.getBbWidth() * 2.571428571428571, this.getBbHeight() * 0.5, this.getBbWidth() * 2.571428571428571);

                    for (LivingEntity entity : this.level.getEntitiesOfClass(
                            LivingEntity.class,
                            area,
                            e -> isValidSweepTarget(p_32281_, e)
                    )) {
                        if (this.hasLineOfSight(entity)) {
                            if (!isBehind(facingDirection, entity)) {
                                this.doHurtTarget(entity);
                            }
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


        if (entity instanceof EliteWitherZombieArcher livingentity) {
            return shouldAttackWitherZombie(livingentity);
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

    private boolean shouldAttackWitherZombie(EliteWitherZombieArcher entity) {
        return isFactionEnemy(entity) || hasCombatHistory(entity);
    }

    private boolean isMobHostile(Mob mob) {
        if (mob.getTarget() == this) return true;
        return mob.getLastHurtByMob() == this || mob.getLastHurtMob() == this;
    }

    private boolean hasCombatHistory(EliteWitherZombieArcher entity) {
        if (entity.getTarget() == this) return true;
        return entity.getLastHurtByMob() == this || entity.getLastHurtMob() == this;
    }


    private boolean isFactionEnemy(EliteWitherZombieArcher mob) {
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


    public boolean hurt(DamageSource source, float amount) {
        boolean wasHurt = super.hurt(source, amount);
        if (source == DamageSource.WITHER)
            return false;



        if (wasHurt) {
            if (!source.isFire()) {
                this.spawnLingeringCloudup();
                this.spawnLingeringCloudmiddle();
                this.spawnLingeringClouddown();
            }
        }




        if (wasHurt) {
            if (!source.isFire()) {
                lastAttackedTime = level.getGameTime();
                isHealing2 = true;
            }
        }
        return wasHurt;
    }

    protected boolean isSunBurnTick() {
        return false;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return AbstractSkeleton.createAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.MAX_HEALTH, 230.0D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.ATTACK_DAMAGE, 22.0D)
                .add(Attributes.FOLLOW_RANGE, 40.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }


    public boolean canBeAffected(MobEffectInstance mobeffectinstance) {
        return mobeffectinstance.getEffect() != MobEffects.WITHER && super.canBeAffected(mobeffectinstance);
    }

    protected void registerGoals() {
        super.registerGoals();
        this.targetSelector.getAvailableGoals().removeIf(goal -> {
            return goal.getGoal() instanceof HurtByTargetGoal;
        });
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, EliteWitherZombieArcher.class).setAlertOthers());
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Wolf.class, true));
        this.RemoveRestrictSunGoal();
        this.RemoveFleeSunGoal();
        this.RemoveAvoidEntityGoals();
    }

    public boolean RemoveRestrictSunGoal() {
        this.goalSelector.getAvailableGoals().removeIf(w -> w.getGoal() instanceof RestrictSunGoal);
        return true;
    }

    public boolean RemoveFleeSunGoal() {
        this.goalSelector.getAvailableGoals().removeIf(w -> w.getGoal() instanceof FleeSunGoal);
        return true;
    }

    public boolean RemoveAvoidEntityGoals() {
        this.goalSelector.getAvailableGoals().removeIf(w -> w.getGoal() instanceof AvoidEntityGoal
        );
        return true;
    }


    protected void populateDefaultEquipmentSlots(RandomSource p_218949_, DifficultyInstance p_218950_) {
        this.meleeStack = new ItemStack(ModItems.STARDEMON_BATTLEAXE.get());
        this.setItemSlot(EquipmentSlot.MAINHAND, this.bowStack.copy());

        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
        this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.GOLDEN_HELMET));
        this.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.GOLDEN_LEGGINGS));
        this.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.GOLDEN_BOOTS));
    }

    protected AbstractArrow getArrow(ItemStack p_32156_, float p_32157_) {
        AbstractArrow abstractarrow = super.getArrow(p_32156_, p_32157_);
        abstractarrow.setSecondsOnFire(100);
        abstractarrow.setEnchantmentEffectsFromEntity(this, 6.0F);
        if (abstractarrow instanceof Arrow) {
            ((Arrow)abstractarrow).addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60));
            ((Arrow)abstractarrow).addEffect(new MobEffectInstance(MobEffects.WITHER, 140));
        }
        if (abstractarrow instanceof Arrow) {
            lastAttackTime = level.getGameTime();
            isHealing = true;
        }
        return abstractarrow;
    }

    protected SoundEvent getAmbientSound() {
        return SoundEvents.ZOMBIE_AMBIENT;
    }

    protected SoundEvent getHurtSound(DamageSource p_32309_) {
        return SoundEvents.ZOMBIE_HURT;
    }

    protected SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_DEATH;
    }

    protected SoundEvent getStepSound() {
        return SoundEvents.ZOMBIE_STEP;
    }

    public void die(DamageSource source) {
        super.die(source);
        this.spawnLingeringCloudup();
        this.spawnLingeringCloudmiddle();
        this.spawnLingeringClouddown();




        this.WitherZombiedie(source);
    }

    private void spawnLingeringCloudup() {
        double mobHeight = this.getBbHeight();
        double yOffset = mobHeight * 1;
        AreaEffectCloud areaeffectcloud = new AreaEffectCloud(this.level, this.getX(), this.getY() + yOffset, this.getZ());
        areaeffectcloud.setRadius(3);
        areaeffectcloud.setRadiusOnUse(-0.5F);
        areaeffectcloud.setWaitTime(10);
        areaeffectcloud.setDuration(areaeffectcloud.getDuration() / 2);
        areaeffectcloud.setRadiusPerTick(-areaeffectcloud.getRadius() / (float)areaeffectcloud.getDuration());
        areaeffectcloud.addEffect(new MobEffectInstance(MobEffects.WITHER, 160));
        this.level.addFreshEntity(areaeffectcloud);
    }

    private void spawnLingeringCloudmiddle() {
        double mobHeight = this.getBbHeight();
        double yOffset = mobHeight * 0.5;
        AreaEffectCloud areaeffectcloud = new AreaEffectCloud(this.level, this.getX(), this.getY() + yOffset, this.getZ());
        areaeffectcloud.setRadius(3);
        areaeffectcloud.setRadiusOnUse(-0.5F);
        areaeffectcloud.setWaitTime(10);
        areaeffectcloud.setDuration(areaeffectcloud.getDuration() / 2);
        areaeffectcloud.setRadiusPerTick(-areaeffectcloud.getRadius() / (float)areaeffectcloud.getDuration());
        areaeffectcloud.addEffect(new MobEffectInstance(MobEffects.WITHER, 160));
        this.level.addFreshEntity(areaeffectcloud);
    }

    private void spawnLingeringClouddown() {
        AreaEffectCloud areaeffectcloud = new AreaEffectCloud(this.level, this.getX(), this.getY(), this.getZ());
        areaeffectcloud.setRadius(3);
        areaeffectcloud.setRadiusOnUse(-0.5F);
        areaeffectcloud.setWaitTime(10);
        areaeffectcloud.setDuration(areaeffectcloud.getDuration() / 2);
        areaeffectcloud.setRadiusPerTick(-areaeffectcloud.getRadius() / (float)areaeffectcloud.getDuration());
        areaeffectcloud.addEffect(new MobEffectInstance(MobEffects.WITHER, 160));
        this.level.addFreshEntity(areaeffectcloud);
    }

    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        return dimensions.height * 0.875F;
    }

    protected void pickUpItem(ItemEntity itemEntity) {
        ItemStack stack = itemEntity.getItem();
        EquipmentSlot slot = Mob.getEquipmentSlotForItem(stack);

        if (slot == EquipmentSlot.MAINHAND){
            ItemStack mainHand = this.getMainHandItem();
            if (!mainHand.isEmpty()) {
                double currentDamage = calculateAttackDamage(mainHand);
                double newDamage = calculateAttackDamage(stack);
                if (currentDamage > newDamage) {
                    return;
                }
            }
        }

        if (slot == EquipmentSlot.MAINHAND) {
            ItemStack mainHand = getMainHandItem();
            if (mainHand.getItem() == Items.BOW && stack.getItem() != Items.BOW) {
                return;
            }
        }

        super.pickUpItem(itemEntity);
    }

    private double calculateAttackDamage(ItemStack stack) {
        Multimap<Attribute, AttributeModifier> modifiers = stack.getAttributeModifiers(EquipmentSlot.MAINHAND);
        return modifiers.get(Attributes.ATTACK_DAMAGE).stream()
                .mapToDouble(AttributeModifier::getAmount)
                .sum();
    }

    public ItemStack bowStack = ItemStack.EMPTY;
    public ItemStack meleeStack = ItemStack.EMPTY;
    private boolean isMeleeMode = false;

    private void switchToMelee() {
        if (!this.isMeleeMode) {
            this.bowStack = this.getMainHandItem().copy();
            this.setItemSlot(EquipmentSlot.MAINHAND, this.meleeStack.copy());
            this.isMeleeMode = true;
        }
    }

    private void switchToRanged() {
        if (this.isMeleeMode) {
            this.meleeStack = this.getMainHandItem().copy();
            this.setItemSlot(EquipmentSlot.MAINHAND, this.bowStack.copy());
            this.isMeleeMode = false;
        }
    }

    public void WitherZombieaiStep() {
        if (this.isAlive()) {
            LivingEntity target = this.getTarget();
            if (target != null) {
                double distSq = this.distanceToSqr(target);
                if (distSq <= this.getBbWidth() * 32) {
                    if (!this.isMeleeMode && this.getMainHandItem().getItem() == Items.BOW) {
                        this.switchToMelee();
                    }
                } else {
                    if (this.isMeleeMode) {
                        this.switchToRanged();
                    }
                }
            } else {
                if (this.isMeleeMode) {
                    this.switchToRanged();
                }
            }
        }
    }

    public void WitherZombiedie(DamageSource source) {
        if (this.level instanceof ServerLevel) {
            if (this.shouldDropLoot() && this.level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
                Entity killer = source.getEntity();
                if (killer instanceof Player) {
                    this.handleExtraDrops(source);
                }
            }
        }
    }

    public void WitherZombieaddAdditionalSaveData(CompoundTag tag) {

        if (!this.bowStack.isEmpty()) {
            tag.put("BowStack", this.bowStack.save(new CompoundTag()));
        }
        if (!this.meleeStack.isEmpty()) {
            tag.put("MeleeStack", this.meleeStack.save(new CompoundTag()));
        }
        tag.putBoolean("IsMeleeMode", this.isMeleeMode);
    }

    public void WitherZombiereadAdditionalSaveData(CompoundTag tag) {
        this.bowStack = tag.contains("BowStack") ? ItemStack.of(tag.getCompound("BowStack")) : ItemStack.EMPTY;
        this.meleeStack = tag.contains("MeleeStack") ? ItemStack.of(tag.getCompound("MeleeStack")) : ItemStack.EMPTY;
        this.isMeleeMode = tag.getBoolean("IsMeleeMode");
    }

    private void handleExtraDrops(DamageSource source) {
        int looting = ForgeHooks.getLootingLevel(this, source.getEntity(), source);

        ItemStack otherWeapon = isMeleeMode ? this.bowStack.copy() : this.meleeStack.copy();

        boolean dropOther = shouldDrop(looting, 0.085f) && !otherWeapon.isEmpty() && !EnchantmentHelper.hasVanishingCurse(otherWeapon);

        if (dropOther) {
            this.applyRandomDamage(otherWeapon);
            this.spawnAtLocation(otherWeapon, 0.0f);
        }
    }

    private boolean shouldDrop(int looting, float baseChance) {
        float chance = Math.min(baseChance + looting * 0.01f, 1.0f);
        return this.random.nextFloat() < chance;
    }

    private void applyRandomDamage(ItemStack stack) {
        if (!stack.isDamageableItem()) return;
        int maxDamage = stack.getMaxDamage();
        int remainingDurability = 1 + random.nextInt(Math.max(maxDamage - 1, 1));
        stack.setDamageValue(maxDamage - remainingDurability);
    }
}
