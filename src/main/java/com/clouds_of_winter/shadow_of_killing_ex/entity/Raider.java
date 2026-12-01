package com.clouds_of_winter.shadow_of_killing_ex.entity;

import com.clouds_of_winter.shadow_of_killing_ex.init.ModItems;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.*;

public class Raider extends BlackSwordRaider {
    public Raider(EntityType<? extends Raider> p_34271_, Level p_34272_) {
        super(p_34271_, p_34272_);
        this.xpReward = 5;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return BlackSwordRaider.createAttributes()
                .add(Attributes.FOLLOW_RANGE, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, (double)0.38F)
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.3D);
    }

    protected void populateDefaultEquipmentSlots(RandomSource p_219165_, DifficultyInstance p_219166_) {
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.DARK_IRON_SWORD.get()));
    }


    protected boolean BlackSwordRaiderGradualHealthRegeneration() {
        return false;
    }

    protected boolean BlackSwordRaiderImmediateHealthRecovery(){
        return false;
    }

    protected boolean BlackSwordRaiderLifeRestored() {
        return false;
    }




    private long lastAttackTime2 = -1;
    protected boolean RaiderGradualHealthRegeneration() {
        long currentTime = level.getGameTime();
        if (lastAttackTime2 != -1 && currentTime > lastAttackTime2 && currentTime - lastAttackTime2 <= 40) {
            if (this.isAlive() && this.tickCount % 2 == 0) {
                this.heal(0.15F);
            }
        }

        return true;
    }

    protected boolean RaiderImmediateHealthRecovery(){
        if (this.isAlive()) {
            this.heal(5.0F);
        }
        lastAttackTime2 = level.getGameTime();

        return true;
    }

    protected boolean RaiderLifeRestored() {

        if (this.isAlive() && this.tickCount % 8 == 0) {
            if (!this.isAggressive()){
                this.heal(0.1F);
            }
        }

        return true;
    }

    public void tick() {

        this.RaiderDodgeProjectile();
        this.RaiderDodgeImmuneTimer();

        RaiderupdateSkillState();
        super.tick();
    }

    public void aiStep() {
        this.RaiderGradualHealthRegeneration();
        this.RaiderLifeRestored();
        super.aiStep();
    }
    public boolean doHurtTarget(Entity p_34169_) {
        boolean result = super.doHurtTarget(p_34169_);
        if (result) {
            this.RaiderImmediateHealthRecovery();
        }
        return result;
    }

    public boolean killShield(Entity p_34169_){

        return false;
    }


    protected void registerGoals() {
        super.registerGoals();
        this.RaiderDodgeProjectileGoal();
        this.RaiderSkillActivationGoal();
    }

    public boolean BlackSwordRaiderSkillActivationGoal() {
        return false;
    }

    public boolean BlackSwordRaiderupdateSkillState() {
        return false;
    }

    public boolean RaiderupdateSkillState() {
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

    private static final int COOLDOWN_TICKS = 360;
    private static final int TARGETING_DURATION = 6;
    private static final double MAX_DASH_DISTANCE = 7.0;
    private static final double DASH_SPEED_PER_TICK = 1.5;
    private static final double COLLISION_CHECK_DISTANCE = 1.0;
    private static final double TRIGGER_RANGE = 6.0;
    private static final float DAMAGE_AMOUNT = 8.0f;

    private int skillCooldown = 0;
    private SkillState skillState = SkillState.READY;
    private Vec3 dashTarget;
    private int targetingTicks;

    private Class<?> originalTargetClass;

    private final Set<UUID> hitEntities = new HashSet<>();

    private double dashDistanceRemaining = 0.0;
    private Vec3 dashDirection;

    private void handleTargetingPhase() {
        this.getNavigation().stop();
        this.setDeltaMovement(Vec3.ZERO);

        this.getMoveControl().setWantedPosition(this.getX(), this.getY(), this.getZ(), 0.0);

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
        AABB groundCheckBox = new AABB(newPosition.x - 0.3, newPosition.y - groundCheckDistance, newPosition.z - 0.3, newPosition.x + 0.3, newPosition.y, newPosition.z + 0.3);

        return this.level.getBlockStates(groundCheckBox).allMatch(state -> state.isAir() || state.getMaterial().isLiquid());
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

    private boolean isSameTeam(LivingEntity entity) {
        return this.isAlliedTo(entity) || entity.isAlliedTo(this);
    }

    private void startDashing() {
        skillState = SkillState.DASHING;
        hitEntities.clear();

        Vec3 currentPos = this.position();
        dashDirection = new Vec3(dashTarget.x - currentPos.x, 0, dashTarget.z - currentPos.z).normalize();

        BlockHitResult hitResult = calculateDashEndpoint(currentPos, dashDirection);
        dashTarget = hitResult.getLocation();
        dashDistanceRemaining = currentPos.distanceTo(dashTarget);


    }


    private BlockHitResult calculateDashEndpoint(Vec3 startPos, Vec3 direction) {
        Vec3 endPos = startPos.add(direction.scale(MAX_DASH_DISTANCE));

        ClipContext context = new ClipContext(startPos.add(0, 0.5, 0), endPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this);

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

    public boolean RaiderSkillActivationGoal() {
        this.goalSelector.addGoal(1, new RaiderSkillActivationGoal(this));
        return true;
    }

    static class RaiderSkillActivationGoal extends Goal {
        private final Raider mob;
        private LivingEntity target;

        public RaiderSkillActivationGoal(Raider mob) {
            this.mob = mob;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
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


    public boolean BlackSwordRaiderDodgeProjectileGoal() {
        return false;
    }

    public boolean BlackSwordRaiderDodgeProjectile() {
        return false;
    }

    public boolean BlackSwordRaiderDodgeImmuneTimer() {
        return false;
    }

    private static final double DODGE_DISTANCE = 1;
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

    public class RaiderDodgeProjectileGoal extends Goal {
        private final Raider entity;

        public RaiderDodgeProjectileGoal(Raider entity) {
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
                        if (entity.getRandom().nextFloat() < 0.15f) {
                            entity.performDodgeWithImmunity(projectile);
                            return;
                        }
                    } else if (!isBehind(entity.getDirection(), owner)) {
                        if (entity.getRandom().nextFloat() < 0.25f) {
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



    public boolean RaiderDodgeProjectileGoal() {
        this.goalSelector.addGoal(1, new RaiderDodgeProjectileGoal(this));
        return true;
    }

    public boolean RaiderDodgeProjectile() {
        if (dodgeCooldown > 0) {
            dodgeCooldown--;
        }

        return true;
    }

    public boolean RaiderDodgeImmuneTimer() {
        if (dodgeImmuneTimer > 0) {
            dodgeImmuneTimer--;
        }

        return true;
    }



    public boolean hurt(DamageSource source, float amount) {
        if (dodgeImmuneTimer > 0) {
            return false;
        }
        return super.hurt(source, amount);
    }

    public boolean BlackSwordRaideraddAdditionalSaveData(CompoundTag tag){
        return false;
    }

    public boolean BlackSwordRaiderreadAdditionalSaveData(CompoundTag tag){
        return false;
    }

    public void addAdditionalSaveData(CompoundTag p_21484_) {
        super.addAdditionalSaveData(p_21484_);
        this.RaideraddAdditionalSaveData(p_21484_);
    }

    public void readAdditionalSaveData(CompoundTag p_21450_) {
        super.readAdditionalSaveData(p_21450_);
        this.RaiderreadAdditionalSaveData(p_21450_);
    }

    public boolean RaideraddAdditionalSaveData(CompoundTag tag){
        tag.putInt("SkillCooldown", skillCooldown);
        tag.putString("SkillState", skillState.name());



        tag.putInt("DodgeCooldown", dodgeCooldown);
        tag.putInt("DodgeImmuneTimer", dodgeImmuneTimer);
        return true;
    }

    public boolean RaiderreadAdditionalSaveData(CompoundTag tag){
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
