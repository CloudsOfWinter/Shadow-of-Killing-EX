package com.clouds_of_winter.shadow_of_killing_ex.entity;

import com.google.common.collect.Multimap;
import com.clouds_of_winter.shadow_of_killing_ex.init.ModItems;
import com.clouds_of_winter.shadow_of_killing_ex.handlers.Faction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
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
import net.minecraft.world.entity.monster.Skeleton;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;

import javax.annotation.Nullable;

public class EliteSkeletonZombieArcher extends Skeleton {
    private final RangedBowAttackGoal<EliteSkeletonZombieArcher> bowGoal = new RangedBowAttackGoal<>(this, 1.0D, 20, 15.0F);
    private final MeleeAttackGoal meleeGoal = new MeleeAttackGoal(this, 1.2D, false) {
        public void stop() {
            super.stop();
            EliteSkeletonZombieArcher.this.setAggressive(false);
        }

        public void start() {
            super.start();
            EliteSkeletonZombieArcher.this.setAggressive(true);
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
                double maxY = 1.125628140703518 * mobHeight;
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
                double maxY = 1.125628140703518 * mobHeight;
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

    public void SkeletonZombiereassessWeaponGoal() {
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
    public void reassessWeaponGoal() {
    }

    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor p_34178_, DifficultyInstance p_34179_, MobSpawnType p_34180_, @Nullable SpawnGroupData p_34181_, @Nullable CompoundTag p_34182_) {
        SpawnGroupData spawngroupdata = super.finalizeSpawn(p_34178_, p_34179_, p_34180_, p_34181_, p_34182_);
        this.SkeletonZombiereassessWeaponGoal();
        return spawngroupdata;
    }

    public void setItemSlot(EquipmentSlot p_32138_, ItemStack p_32139_) {
        super.setItemSlot(p_32138_, p_32139_);
        if (!this.level.isClientSide) {
            this.SkeletonZombiereassessWeaponGoal();
        }

    }



    public void readAdditionalSaveData(CompoundTag p_32152_) {
        super.readAdditionalSaveData(p_32152_);

        this.SkeletonZombiereassessWeaponGoal();



        this.SkeletonZombiereadAdditionalSaveData(p_32152_);

    }





    public EliteSkeletonZombieArcher(EntityType<? extends EliteSkeletonZombieArcher> p_33570_, Level p_33571_) {
        super(p_33570_, p_33571_);
        this.xpReward = 80;

        this.SkeletonZombiereassessWeaponGoal();
    }

    protected void dropCustomDeathLoot(DamageSource p_32292_, int p_32293_, boolean p_32294_) {
        for(EquipmentSlot equipmentslot : EquipmentSlot.values()) {
            ItemStack itemstack = this.getItemBySlot(equipmentslot);
            float f = this.getEquipmentDropChance(equipmentslot);
            boolean flag = f > 1.0F;
            if (!itemstack.isEmpty() && !EnchantmentHelper.hasVanishingCurse(itemstack) && (p_32294_ || flag) && Math.max(this.random.nextFloat() - (float)p_32293_ * 0.01F, 0.0F) < f) {
                if (!flag && itemstack.isDamageableItem()) {
                    itemstack.setDamageValue(itemstack.getMaxDamage() - this.random.nextInt(1 + this.random.nextInt(Math.max(itemstack.getMaxDamage() - 3, 1))));
                }

                this.spawnAtLocation(itemstack);
                this.setItemSlot(equipmentslot, ItemStack.EMPTY);
            }
        }


    }

    public void addAdditionalSaveData(CompoundTag p_21484_) {
        super.addAdditionalSaveData(p_21484_);

        this.SkeletonZombieaddAdditionalSaveData(p_21484_);

    }

    public boolean doHurtTarget(Entity p_34169_) {
        boolean result = super.doHurtTarget(p_34169_);

        if (result && p_34169_ instanceof LivingEntity) {
            ItemStack mainHand = this.getMainHandItem();
            if (mainHand.getItem() instanceof TieredItem) {

                LivingEntity livingTarget = (LivingEntity) p_34169_;
                float attackDamage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
                if (attackDamage > 0) {
                    Direction facingDirection = this.getDirection();

                    Class<?> targetClass = livingTarget.getClass();
                    AABB range = this.getBoundingBox().inflate(this.getBbWidth() * 2.571428571428571, this.getBbHeight() * 0.5, this.getBbWidth() * 2.571428571428571);

                    for (Entity nearby : this.level.getEntities(this, range)) {
                        if (nearby != p_34169_ && nearby != this &&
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

        if (result && p_34169_ instanceof LivingEntity) {
            ItemStack mainHandItem = this.getMainHandItem();

            if (mainHandItem.getItem() instanceof TieredItem) {
                float attackDamage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);

                if (attackDamage > 0) {
                    Direction facingDirection = this.getDirection();

                    AABB area = this.getBoundingBox().inflate(this.getBbWidth() * 2.571428571428571, this.getBbHeight() * 0.5, this.getBbWidth() * 2.571428571428571);

                    for (LivingEntity entity : this.level.getEntitiesOfClass(
                            LivingEntity.class,
                            area,
                            e -> isValidSweepTarget(p_34169_, e)
                    ))
                        if (this.hasLineOfSight(entity)) {
                            if (!isBehind(facingDirection, entity)) {
                                this.doHurtTarget(entity);
                            }
                        }

                }
            }
        }
        return result;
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

        if (entity instanceof EliteSkeletonZombieArcher) {
            return shouldAttackSkeletonZombie((EliteSkeletonZombieArcher) entity);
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

    private boolean shouldAttackSkeletonZombie(EliteSkeletonZombieArcher entity) {
        return isFactionEnemy(entity) || hasCombatHistory(entity);
    }

    private boolean isMobHostile(Mob mob) {
        if (mob.getTarget() == this) return true;
        return mob.getLastHurtByMob() == this || mob.getLastHurtMob() == this;
    }

    private boolean hasCombatHistory(EliteSkeletonZombieArcher entity) {
        if (entity.getTarget() == this) return true;
        return entity.getLastHurtByMob() == this || entity.getLastHurtMob() == this;
    }

    private boolean isFactionEnemy(EliteSkeletonZombieArcher mob) {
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
        /*
        if (entity instanceof Enemy) return true;
        */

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


    public void aiStep() {

        this.HealthRegeneratesOverTime();

        boolean flag = this.Burningduringtheday();
        if (flag) {
            ItemStack itemstack = this.getItemBySlot(EquipmentSlot.HEAD);
            if (!itemstack.isEmpty()) {
                flag = false;
            }

            if (flag) {
                this.setSecondsOnFire(8);
            }
        }

        this.SkeletonZombieaiStep();

        super.aiStep();
    }

    protected boolean HealthRegeneratesOverTime() {
        if (this.isAlive()) {
            this.heal(0.15F);
        }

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

    public static AttributeSupplier.Builder createAttributes() {
        return AbstractSkeleton.createAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.MAX_HEALTH, 210.0D)
                .add(Attributes.ARMOR, 2.0D)
                .add(Attributes.ATTACK_DAMAGE, 21.0D)
                .add(Attributes.FOLLOW_RANGE, 40.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }

    protected void registerGoals() {
        super.registerGoals();
        this.targetSelector.getAvailableGoals().removeIf(goal -> {
            return goal.getGoal() instanceof HurtByTargetGoal;
        });
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, EliteSkeletonZombieArcher.class).setAlertOthers());
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Wolf.class, true));
        this.RemoveAvoidEntityGoals();
    }

    public boolean RemoveAvoidEntityGoals() {
        this.goalSelector.getAvailableGoals().removeIf(w -> w.getGoal() instanceof AvoidEntityGoal
        );
        return true;
    }

    protected void populateDefaultEquipmentSlots(RandomSource p_218949_, DifficultyInstance p_218950_) {
        this.meleeStack = new ItemStack(ModItems.SOUL_SHATTERING_WARHAMMER.get());
        this.setItemSlot(EquipmentSlot.MAINHAND, this.bowStack.copy());

        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
        this.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
        this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        this.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
        this.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS));
        this.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
    }

    protected AbstractArrow getArrow(ItemStack p_32156_, float p_32157_) {
        AbstractArrow abstractarrow = super.getArrow(p_32156_, p_32157_);
        abstractarrow.setEnchantmentEffectsFromEntity(this, 6.0F);
        if (abstractarrow instanceof Arrow) {
            ((Arrow)abstractarrow).addEffect(new MobEffectInstance(MobEffects.POISON, 60));
        }
        return abstractarrow;
    }

    protected SoundEvent getAmbientSound() {
        return SoundEvents.ZOMBIE_AMBIENT;
    }

    protected SoundEvent getHurtSound(DamageSource p_33579_) {
        return SoundEvents.ZOMBIE_HURT;
    }

    protected SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_DEATH;
    }

    protected SoundEvent getStepSound() {
        return SoundEvents.ZOMBIE_STEP;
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

    public void SkeletonZombieaiStep() {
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

    public void die(DamageSource source){
        super.die(source);
        this.SkeletonZombiedie(source);
    }

    public void SkeletonZombiedie(DamageSource source) {
        if (this.level instanceof ServerLevel) {
            if (this.shouldDropLoot() && this.level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
                Entity killer = source.getEntity();
                if (killer instanceof Player) {
                    this.handleExtraDrops(source);
                }
            }
        }

    }


    public void SkeletonZombieaddAdditionalSaveData(CompoundTag tag) {

        if (!this.bowStack.isEmpty()) {
            tag.put("BowStack", this.bowStack.save(new CompoundTag()));
        }
        if (!this.meleeStack.isEmpty()) {
            tag.put("MeleeStack", this.meleeStack.save(new CompoundTag()));
        }
        tag.putBoolean("IsMeleeMode", this.isMeleeMode);
    }

    public void SkeletonZombiereadAdditionalSaveData(CompoundTag tag) {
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
