package com.clouds_of_winter.shadow_of_killing_ex.entity;

import com.clouds_of_winter.shadow_of_killing_ex.init.ModItems;
import com.clouds_of_winter.shadow_of_killing_ex.handlers.Faction;
import com.clouds_of_winter.shadow_of_killing_ex.handlers.ShieldDisableManager;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import javax.annotation.Nullable;
import java.time.LocalDate;
import java.time.temporal.ChronoField;
import java.util.*;

public class BlackSwordRaider extends Zombie {
    protected ItemStack getSkull() {
        return ItemStack.EMPTY;
    }

    public void aiStep() {
        super.aiStep();
        this.BlackSwordRaiderGradualHealthRegeneration();
        this.BlackSwordRaiderLifeRestored();
    }

    public BlackSwordRaider(EntityType<? extends BlackSwordRaider> p_34271_, Level p_34272_) {
        super(p_34271_, p_34272_);
        this.xpReward = 80;
    }

    public boolean doHurtTarget(Entity p_34169_) {
        boolean result = super.doHurtTarget(p_34169_);
        if (result) {
            this.BlackSwordRaiderImmediateHealthRecovery();
        }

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

        ItemStack heldItem = this.getMainHandItem();
        boolean isHoldingSword = heldItem.is(ModItems.BLACK_SWORD.get());

        if (isHoldingSword && p_34169_ instanceof LivingEntity livingTarget) {
            if (isTargetBlockingWithShield(livingTarget)) {
                breakShield(livingTarget);

                if (!level.isClientSide) {
                    ShieldDisableManager.disableAllShields((ServerLevel)level);
                }
            }
        }

        this.killShield(p_34169_);
        return result;
    }

    private boolean isTargetBlockingWithShield(LivingEntity target) {
        ItemStack activeItem = target.getUseItem();
        return target.isBlocking() &&
                activeItem.getItem() instanceof ShieldItem;
    }

    private void breakShield(LivingEntity target) {
        target.stopUsingItem();

        if (target instanceof Player player) {
            player.getCooldowns().addCooldown(Items.SHIELD, 100);
            this.level.broadcastEntityEvent(player, (byte)30);
        }

        target.broadcastBreakEvent(target.getUsedItemHand());
    }

    public boolean isBehind(Direction facingDirection, Entity target) {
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

        if (entity instanceof BlackSwordRaider) {
            return shouldAttackRaider((BlackSwordRaider) entity);
        }

        if (entity instanceof Mob) {
            return isMobHostile((Mob) entity);
        }


        return isEnemy(entity);
    }

    private boolean isZombieVillagerHostile(ZombieVillager zombie_villager) {
        if (zombie_villager.getTarget() == this) return true;

        return zombie_villager.getLastHurtByMob() == this ||
                zombie_villager.getLastHurtMob() == this;
    }

    private boolean shouldAttackRaider(BlackSwordRaider entity) {
        return isFactionEnemy(entity) || hasCombatHistory(entity);
    }

    private boolean isMobHostile(Mob mob) {
        if (mob.getTarget() == this) return true;

        return mob.getLastHurtByMob() == this || mob.getLastHurtMob() == this;
    }

    private boolean hasCombatHistory(BlackSwordRaider entity) {
        if (entity.getTarget() == this) return true;

        return entity.getLastHurtByMob() == this || entity.getLastHurtMob() == this;
    }

    private boolean isFactionEnemy(BlackSwordRaider mob) {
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


    public boolean killShield(Entity p_34169_){
        if (p_34169_ instanceof Player player) {
            this.BlackSwordRaidermaybeDisableShield(player, this.getMainHandItem(), player.isUsingItem() ? player.getUseItem() : ItemStack.EMPTY);
        }
        return true;
    }

    private void BlackSwordRaidermaybeDisableShield(Player p_21425_, ItemStack p_21426_, ItemStack p_21427_) {
        if (!p_21426_.isEmpty() && !p_21427_.isEmpty() && p_21426_.is(ModItems.BLACK_SWORD.get()) && p_21427_.is(Items.SHIELD)) {
            float f = 0.25F + (float) EnchantmentHelper.getBlockEfficiency(this) * 0.05F;
            if (this.random.nextFloat() < f) {
                p_21425_.getCooldowns().addCooldown(Items.SHIELD, 100);
                this.level.broadcastEntityEvent(p_21425_, (byte)30);
            }
        }

    }


    private long lastAttackTime = -1;

    protected boolean BlackSwordRaiderGradualHealthRegeneration() {
        long currentTime = level.getGameTime();
        if (lastAttackTime != -1 && currentTime > lastAttackTime && currentTime - lastAttackTime <= 40) {
            if (this.isAlive() && this.tickCount % 2 == 0) {
                this.heal(0.25F);
            }
        }


        return true;
    }

    protected boolean BlackSwordRaiderImmediateHealthRecovery(){
        if (this.isAlive()) {
            this.heal(10.0F);
        }
        lastAttackTime = level.getGameTime();

        return true;
    }

    protected boolean BlackSwordRaiderLifeRestored() {

        if (this.isAlive() && this.tickCount % 7 == 0) {
            if (!this.isAggressive()){
                this.heal(0.1F); // 恢复0.1点生命值
            }
        }


        return true;
    }



    public static AttributeSupplier.Builder createAttributes() {
        return Zombie.createAttributes()
                .add(Attributes.FOLLOW_RANGE, 50.0D)
                .add(Attributes.MOVEMENT_SPEED, (double)0.43F)
                .add(Attributes.MAX_HEALTH, 200.0D)
                .add(Attributes.ATTACK_DAMAGE, 20.0D)
                .add(Attributes.ARMOR, 18.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }



    protected void populateDefaultEquipmentSlots(RandomSource p_219165_, DifficultyInstance p_219166_) {
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.BLACK_SWORD.get()));
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.BlackSwordRaiderDodgeProjectileGoal();
        this.BlackSwordRaiderSkillActivationGoal();
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.addBehaviourGoals();
    }

    protected void addBehaviourGoals() {
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1D, false){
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


        this.goalSelector.addGoal(5, new MoveThroughVillageGoal(this, 1.0F, true, 4, this::canBreakDoors));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0F));
        this.targetSelector.addGoal(1, (new HurtByTargetGoal(this)).setAlertOthers(ZombifiedPiglin.class));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
    }

    public boolean BlackSwordRaiderDodgeProjectileGoal() {
        this.goalSelector.addGoal(1, new BlackSwordRaiderDodgeProjectileGoal(this));
        return true;
    }

    public boolean BlackSwordRaiderSkillActivationGoal() {
        this.goalSelector.addGoal(1, new BlackSwordRaiderSkillActivationGoal(this));
        return true;
    }


    private static final int COOLDOWN_TICKS = 360;
    private static final int TARGETING_DURATION = 6;
    private static final double MAX_DASH_DISTANCE = 15.0;
    private static final double DASH_SPEED_PER_TICK = 1.5;
    private static final double COLLISION_CHECK_DISTANCE = 1.0;
    private static final double TRIGGER_RANGE = 12.0;
    private static final float DAMAGE_AMOUNT = 8.0f;

    private int skillCooldown = 0;
    private SkillState skillState = SkillState.READY;
    private Vec3 dashTarget;
    private int targetingTicks;

    private Class<?> originalTargetClass;

    private final Set<UUID> hitEntities = new HashSet<>();

    private double dashDistanceRemaining = 0.0;
    private Vec3 dashDirection;


    public enum SkillState {
        READY,
        TARGETING,
        DASHING,
        COOLDOWN
    }

    public boolean BlackSwordRaiderupdateSkillState() {
        switch (skillState) {
            case TARGETING:
                handleTargetingPhase();
                break;

            case DASHING:
                handleDashingPhase();
                break;

            case COOLDOWN:
                updateCooldown();
                break;
        }

        return true;
    }




    private void handleTargetingPhase() {
        this.getNavigation().stop();
        this.setDeltaMovement(Vec3.ZERO);

        this.getMoveControl().setWantedPosition(
                this.getX(),
                this.getY(),
                this.getZ(),
                0.0
        );

        if (dashTarget != null) {
            this.lookAt(EntityAnchorArgument.Anchor.EYES, dashTarget);
        }

        targetingTicks--;

        if (targetingTicks <= 0) {
            startDashing();
        }
    }


    private void handleDashingPhase() {
        double moveDistance = Math.min(dashDistanceRemaining, DASH_SPEED_PER_TICK);

        Vec3 moveVector = dashDirection.scale(moveDistance);
        Vec3 newPosition = this.position().add(moveVector);

        if (isPathBlocked(newPosition)) {
            endSkill();
            return;
        }

        this.setPos(newPosition.x, newPosition.y, newPosition.z);
        dashDistanceRemaining -= moveDistance;

        checkCollisionDamage();

        if (dashDistanceRemaining <= 0.001) {
            endSkill();
        }
    }

    private boolean isPathBlocked(Vec3 newPosition) {
        AABB newBoundingBox = this.getBoundingBox().move(newPosition.subtract(this.position()));
        if (!this.level.noCollision(this, newBoundingBox)) {
            return true;
        }

        double groundCheckDistance = 0.5;
        AABB groundCheckBox = new AABB(
                newPosition.x - 0.3,
                newPosition.y - groundCheckDistance,
                newPosition.z - 0.3,
                newPosition.x + 0.3,
                newPosition.y,
                newPosition.z + 0.3
        );

        return this.level.getBlockStates(groundCheckBox)
                .allMatch(state -> state.isAir() || state.getMaterial().isLiquid());
    }


    private void checkCollisionDamage() {
        Vec3 start = this.position();
        Vec3 end = start.add(dashDirection.scale(DASH_SPEED_PER_TICK));
        AABB collisionBox = new AABB(
                Math.min(start.x, end.x) - this.getBbWidth() * 1.5,
                Math.min(start.y, end.y) - this.getBbHeight() * 0.5,
                Math.min(start.z, end.z) - this.getBbWidth() * 1.5,
                Math.max(start.x, end.x) + this.getBbWidth() * 1.5,
                Math.max(start.y, end.y) + this.getBbHeight() * 1.25,
                Math.max(start.z, end.z) + this.getBbWidth() * 1.5
        );

        Direction facingDirection = this.getDirection();

        List<Entity> entities = this.level.getEntities(this, collisionBox);
        for (Entity entity : entities) {
            if (entity instanceof LivingEntity && !hitEntities.contains(entity.getUUID())) {

                if (isValidSweepTargetSkill((LivingEntity) entity)) {
                    if (this.hasLineOfSight(entity)) {
                        if (!isBehind(facingDirection, entity)) {
                            this.doHurtTarget(entity);
                        }
                    }

                }
                if (!isSameTeam((LivingEntity) entity) && (originalTargetClass == null || originalTargetClass.equals(entity.getClass()))) {
                    if (this.hasLineOfSight(entity)) {
                        if (!isBehind(facingDirection, entity)) {
                            this.doHurtTarget(entity);
                        }
                    }
                }

                hitEntities.add(entity.getUUID());
            }
        }
    }




    private void startDashing() {
        skillState = SkillState.DASHING;
        hitEntities.clear();

        Vec3 currentPos = this.position();
        dashDirection = new Vec3(
                dashTarget.x - currentPos.x,
                0,
                dashTarget.z - currentPos.z
        ).normalize();

        BlockHitResult hitResult = calculateDashEndpoint(currentPos, dashDirection);
        dashTarget = hitResult.getLocation();
        dashDistanceRemaining = currentPos.distanceTo(dashTarget);

    }


    private BlockHitResult calculateDashEndpoint(Vec3 startPos, Vec3 direction) {
        Vec3 endPos = startPos.add(direction.scale(MAX_DASH_DISTANCE));

        ClipContext context = new ClipContext(
                startPos.add(0, 0.5, 0),
                endPos,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                this
        );

        return this.level.clip(context);
    }

    private void endSkill() {
        skillState = SkillState.COOLDOWN;
        skillCooldown = COOLDOWN_TICKS;
        this.setDeltaMovement(Vec3.ZERO);
        hitEntities.clear();
        dashDistanceRemaining = 0;

        originalTargetClass = null;

        this.level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.0F, 1.0F);
    }

    private void updateCooldown() {
        if (skillCooldown > 0) {
            skillCooldown--;
        } else {
            skillState = SkillState.READY;
        }
    }

    public void activateSkill(LivingEntity target) {
        if (skillState != SkillState.READY) return;

        skillState = SkillState.TARGETING;
        targetingTicks = TARGETING_DURATION;
        dashTarget = target.position();
        this.originalTargetClass = target.getClass();

        this.getNavigation().stop();
        this.setTarget(target);

        this.level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 1.0F, 0.8F);
    }

    static class BlackSwordRaiderSkillActivationGoal extends Goal {
        private final BlackSwordRaider mob;
        private LivingEntity target;

        public BlackSwordRaiderSkillActivationGoal(BlackSwordRaider mob) {
            this.mob = mob;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK)); // 覆盖移动和视角控制
        }

        @Override
        public boolean canUse() {
            if (mob.skillState != SkillState.READY) return false;

            target = mob.getTarget();
            return target != null && mob.distanceTo(target) <= TRIGGER_RANGE;
        }

        @Override
        public void start() {
            mob.activateSkill(target);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }
    }







    public boolean isValidSweepTargetSkill(LivingEntity entity) {
        if (entity == this) return false;

        if (isSameTeamSkill(entity)) return false;


        if (entity instanceof BlackSwordRaider) {
            return shouldAttackRaiderSkill((BlackSwordRaider) entity);
        }

        if (entity instanceof Mob) {
            return isMobHostileSkill((Mob) entity);
        }

        return isEnemySkill(entity);
    }

    private boolean shouldAttackRaiderSkill(BlackSwordRaider entity) {
        return isFactionEnemySkill(entity) || hasCombatHistorySkill(entity);
    }

    private boolean isMobHostileSkill(Mob mob) {
        if (mob.getTarget() == this) return true;
        return mob.getLastHurtByMob() == this || mob.getLastHurtMob() == this;
    }

    private boolean hasCombatHistorySkill(BlackSwordRaider entity) {
        if (entity.getTarget() == this) return true;
        return entity.getLastHurtByMob() == this || entity.getLastHurtMob() == this;
    }

    private boolean isFactionEnemySkill(BlackSwordRaider other) {
        if (isSameTeamSkill(other)) return false;

        if (this.faction == null || other.faction == null) {
            return false;
        }
        return this.faction.isEnemy(other.faction);
    }

    public boolean isEnemySkill(Entity entity) {

        if (entity instanceof LivingEntity) {
            return !isSameTeamSkill((LivingEntity) entity);
        }
        return false;
    }

    private boolean isSameTeamSkill(LivingEntity entity) {
        return this.isAlliedTo(entity) || entity.isAlliedTo(this);
    }

    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor p_34297_, DifficultyInstance p_34298_, MobSpawnType p_34299_, @Nullable SpawnGroupData p_34300_, @Nullable CompoundTag p_34301_) {
        RandomSource randomsource = p_34297_.getRandom();
        this.getAttribute(Attributes.FOLLOW_RANGE).addPermanentModifier(new AttributeModifier("Random spawn bonus", randomsource.triangle(0.0D, 0.11485000000000001D), AttributeModifier.Operation.MULTIPLY_BASE));
        if (randomsource.nextFloat() < 0.05F) {
            this.setLeftHanded(true);
        } else {
            this.setLeftHanded(false);
        }
        this.spawnType = p_34299_;

        float f = p_34298_.getSpecialMultiplier();
        this.setCanPickUpLoot(randomsource.nextFloat() < 0.55F * f);
        if (p_34300_ == null) {
            p_34300_ = new BlackSwordRaider.RaiderGroupData(getSpawnAsBabyOdds(randomsource), true);
        }

        if (p_34300_ instanceof BlackSwordRaider.RaiderGroupData) {

            this.setCanBreakDoors(this.supportsBreakDoorGoal() && randomsource.nextFloat() < f * 0.1F);
            this.populateDefaultEquipmentSlots(randomsource, p_34298_);
            this.populateDefaultEquipmentEnchantments(randomsource, p_34298_);
        }

        if (this.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
            LocalDate localdate = LocalDate.now();
            int i = localdate.get(ChronoField.DAY_OF_MONTH);
            int j = localdate.get(ChronoField.MONTH_OF_YEAR);
            if (j == 10 && i == 31 && randomsource.nextFloat() < 0.25F) {
                this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(randomsource.nextFloat() < 0.1F ? Blocks.JACK_O_LANTERN : Blocks.CARVED_PUMPKIN));
                this.armorDropChances[EquipmentSlot.HEAD.getIndex()] = 0.0F;
            }
        }

        this.handleAttributes(f);

        return p_34300_;
    }

    public static class RaiderGroupData implements SpawnGroupData {
        public final boolean isBaby;
        public final boolean canSpawnJockey;

        public RaiderGroupData(boolean p_34357_, boolean p_34358_) {
            this.isBaby = p_34357_;
            this.canSpawnJockey = p_34358_;
        }
    }



    protected SoundEvent getAmbientSound() {
        return SoundEvents.PILLAGER_AMBIENT;
    }

    protected SoundEvent getHurtSound(DamageSource p_34327_) {
        return SoundEvents.PLAYER_HURT;
    }

    protected SoundEvent getDeathSound() {
        return SoundEvents.PLAYER_DEATH;
    }

    protected boolean isSunBurnTick() {
        return false;
    }

    protected boolean isSunSensitive() {
        return false;
    }

    public MobType getMobType() {
        return MobType.UNDEFINED;
    }

    public boolean isBaby() {
        return false;
    }

    public boolean canBreakDoors() {
        return false;
    }

    protected boolean convertsInWater() {
        return false;
    }

    public void tick() {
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

        this.BlackSwordRaiderDodgeProjectile();
        this.BlackSwordRaiderDodgeImmuneTimer();

        this.BlackSwordRaiderupdateSkillState();
        super.tick();
    }

    public boolean hurt(DamageSource source, float amount) {
        if (dodgeImmuneTimer > 0) {
            return false;
        }
        return super.hurt(source, amount);
    }



    private static final double DODGE_DISTANCE = 2;
    private int dodgeCooldown = 0;
    private int dodgeImmuneTimer = 0;

    private void performDodgeWithImmunity(Projectile projectile) {
        Vec3 toProjectile = projectile.position().subtract(this.position()).normalize();
        Vec3 dodgeDir = new Vec3(-toProjectile.z, 0, toProjectile.x);

        if (this.getRandom().nextBoolean()) {
            dodgeDir = dodgeDir.scale(-1);
        }

        this.setDeltaMovement(this.getDeltaMovement().add(dodgeDir.scale(DODGE_DISTANCE)));
        this.hurtMarked = true;

        this.dodgeCooldown = 20;

        this.dodgeImmuneTimer = 10;
    }

    private boolean isDodgeImmuneActive() {
        return dodgeImmuneTimer > 0;
    }

    public class BlackSwordRaiderDodgeProjectileGoal extends Goal {
        private final BlackSwordRaider entity;

        public BlackSwordRaiderDodgeProjectileGoal(BlackSwordRaider entity) {
            this.entity = entity;
        }

        @Override
        public boolean canUse() {
            return entity.dodgeCooldown <= 0 && !entity.isDodgeImmuneActive();
        }

        @Override
        public void tick() {
            Level level = entity.level;

            for (Projectile projectile : level.getEntitiesOfClass(
                    Projectile.class,
                    entity.getBoundingBox().inflate(entity.getBbWidth() * 58.33333333333333)
            )) {
                if (projectile.isInWall() || projectile.horizontalCollision) continue;

                double distance = entity.distanceTo(projectile);
                if (distance > entity.getBbWidth() * 58.33333333333333) continue;

                LivingEntity owner = projectile.getOwner() instanceof LivingEntity ?
                        (LivingEntity) projectile.getOwner() : null;

                if (owner != null && isProjectileTargeting(projectile, entity)) {
                    if (isBehind(entity.getDirection(), owner)) {
                        if (entity.getRandom().nextFloat() < 0.2f) {
                            entity.performDodgeWithImmunity(projectile);
                            return;
                        }
                    } else if (!isBehind(entity.getDirection(), owner)) {
                        if (entity.getRandom().nextFloat() < 0.35f) {
                            entity.performDodgeWithImmunity(projectile);
                            return;
                        }
                    }
                }
            }
        }

        private boolean isProjectileTargeting(Projectile projectile, LivingEntity target) {
            Vec3 toTarget = target.position().subtract(projectile.position());
            Vec3 projectileDir = projectile.getDeltaMovement();

            if (projectileDir.lengthSqr() < 0.001) return false;

            double dot = toTarget.normalize().dot(projectileDir.normalize());
            return dot > 0.95;
        }

        private boolean isBehind(Direction facingDirection, Entity target) {
            Vec3 mobPos = entity.position();
            Vec3 targetPos = target.position();
            Vec3 relativeDir = targetPos.subtract(mobPos).normalize();
            Vec3 forwardVec = Vec3.atLowerCornerOf(facingDirection.getNormal());

            return relativeDir.dot(forwardVec) < 0;
        }
    }



    public boolean BlackSwordRaiderDodgeProjectile() {
        if (dodgeCooldown > 0) {
            dodgeCooldown--;
        }

        return true;
    }

    public boolean BlackSwordRaiderDodgeImmuneTimer() {
        if (dodgeImmuneTimer > 0) {
            dodgeImmuneTimer--;
        }

        return true;
    }
    @Nullable
    private MobSpawnType spawnType;

    public void addAdditionalSaveData(CompoundTag p_21484_) {
        super.addAdditionalSaveData(p_21484_);
        if (this.spawnType != null) {
            p_21484_.putString("forge:spawn_type", this.spawnType.name());
        }




        this.BlackSwordRaideraddAdditionalSaveData(p_21484_);
    }

    public boolean BlackSwordRaideraddAdditionalSaveData(CompoundTag tag){
        tag.putInt("SkillCooldown", skillCooldown);
        tag.putString("SkillState", skillState.name());



        tag.putInt("DodgeCooldown", dodgeCooldown);
        tag.putInt("DodgeImmuneTimer", dodgeImmuneTimer);
        return true;
    }

    public void readAdditionalSaveData(CompoundTag p_21450_) {
        super.readAdditionalSaveData(p_21450_);
        if (p_21450_.contains("forge:spawn_type")) {
            try {
                this.spawnType = MobSpawnType.valueOf(p_21450_.getString("forge:spawn_type"));
            } catch (Exception var4) {
                p_21450_.remove("forge:spawn_type");
            }
        }



        this.BlackSwordRaiderreadAdditionalSaveData(p_21450_);
    }

    public boolean BlackSwordRaiderreadAdditionalSaveData(CompoundTag tag){
        skillCooldown = tag.getInt("SkillCooldown");
        skillState = SkillState.valueOf(tag.getString("SkillState"));
        if (tag.contains("DodgeCooldown")) {
            dodgeCooldown = tag.getInt("DodgeCooldown");
        }

        if (tag.contains("DodgeImmuneTimer")) {
            dodgeImmuneTimer = tag.getInt("DodgeImmuneTimer");
        }
        return true;
    }
}


