package com.clouds_of_winter.shadow_of_killing_ex.level;

import com.clouds_of_winter.shadow_of_killing_ex.entity.WitherEnderman;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GhostAttackExplosion {
    private final Level level;
    private final double x, y, z;
    private final float radius;
    private final Entity source;
    private final DamageSource damageSource;
    private final List<BlockPos> affectedBlocks = new ArrayList<>();
    private final Map<Player, Vec3> hitPlayers = new HashMap<>();

    public GhostAttackExplosion(Level level, Entity source, double x, double y, double z, float radius) {
        this.level = level;
        this.source = source;
        this.x = x;
        this.y = y;
        this.z = z;
        this.radius = radius;
        this.damageSource = DamageSource.explosion((LivingEntity) source);
    }

    public void explode() {
        AABB affectedArea = new AABB(x - radius, y - radius, z - radius, x + radius, y + radius, z + radius);

        List<Entity> entities = level.getEntities(source, affectedArea);

        for (Entity entity : entities) {
            if (shouldIgnoreEntity(entity)) {
                continue;
            }

            applyExplosionToEntity(entity);
        }

        spawnParticles();
    }

    private boolean shouldIgnoreEntity(Entity entity) {
        if (entity instanceof WitherEnderman) {
            return true;
        }

        if (entity.ignoreExplosion()) {
            return true;
        }
        return false;
    }

    private void applyExplosionToEntity(Entity entity) {
        double distanceToExplosion = entity.distanceToSqr(x, y, z);

        if (distanceToExplosion > radius * radius) {
            return;
        }

        double distance = Math.sqrt(distanceToExplosion);
        double exposure = getExposure(entity);

        float damage = calculateDamage(distance, exposure);

        if (damage > 0) {
            entity.hurt(damageSource, damage);

            applyKnockback(entity, distance, exposure);

            if (entity instanceof LivingEntity livingEntity) {
                livingEntity.addEffect(new MobEffectInstance(MobEffects.WITHER, 200,1));
                livingEntity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40));
            }
        }
    }

    private float calculateDamage(double distance, double exposure) {
        float damageRatio = 1.0F - (float)(distance / radius);
        float baseDamage = radius * 14.78260869565217F;
        return baseDamage * damageRatio * (float)exposure;
    }

    private void applyKnockback(Entity entity, double distance, double exposure) {
        float knockbackRatio = calculateKnockbackRatio(distance);
        float baseKnockbackForce = knockbackRatio * (float)exposure;

        float environmentFactor = getEnvironmentFactor(entity);

        Vec3 direction = new Vec3(entity.getX() - x, entity.getY() - y, entity.getZ() - z).normalize();

        Vec3 knockback = calculateAxisKnockback(direction, baseKnockbackForce, distance);

        knockback = knockback.multiply(environmentFactor, environmentFactor, environmentFactor);

        entity.setDeltaMovement(entity.getDeltaMovement().add(knockback));

    }

    private float getEnvironmentFactor(Entity entity) {
        if (entity.isInWater()) {
            return 0.5F;
        } else if (entity.isInLava()) {
            return 0.3F;
        } else if (entity.isOnGround()) {
            return 0.9F;
        }
        return 1.0F;
    }

    private float calculateKnockbackRatio(double distance) {
        float normalizedDistance = (float)(distance / radius);

        return 1.0F - normalizedDistance * normalizedDistance;
    }

    private Vec3 calculateAxisKnockback(Vec3 direction, float baseForce, double distance) {
        float horizontalMultiplier = 0.5F;
        float verticalMultiplier = 0.5F;
        float upwardBoost = 0.2F;

        float horizontalForce = baseForce * horizontalMultiplier;
        float xForce = (float)direction.x * horizontalForce;
        float zForce = (float)direction.z * horizontalForce;

        float yForce = calculateVerticalKnockback(direction, baseForce, distance, verticalMultiplier, upwardBoost);

        return new Vec3(xForce, yForce, zForce);
    }

    private float calculateVerticalKnockback(Vec3 direction, float baseForce, double distance, float verticalMultiplier, float upwardBoost) {
        float verticalForce;

        float baseVertical = baseForce * verticalMultiplier;

        if (direction.y > 0) {
            verticalForce = -baseVertical * (1.0F + (float)direction.y);
        } else {
            verticalForce = baseVertical * (1.0F - (float)direction.y);

            float distanceFactor = 1.0F - (float)(distance / radius);
            verticalForce += upwardBoost * distanceFactor;
        }

        return verticalForce;
    }

    private double getExposure(Entity entity) {
        AABB entityBoundingBox = entity.getBoundingBox();
        int sampleCount = 8;
        int exposedCount = 0;

        for (int i = 0; i < sampleCount; ++i) {
            double sampleX = entityBoundingBox.minX + (entityBoundingBox.maxX - entityBoundingBox.minX) * (i % 2) * 0.5;
            double sampleY = entityBoundingBox.minY + (entityBoundingBox.maxY - entityBoundingBox.minY) * (i / 2 % 2) * 0.5;
            double sampleZ = entityBoundingBox.minZ + (entityBoundingBox.maxZ - entityBoundingBox.minZ) * (i / 4) * 0.5;

            Vec3 samplePos = new Vec3(sampleX, sampleY, sampleZ);
            if (level.clip(new ClipContext(samplePos, new Vec3(x, y, z),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity)).getType() == HitResult.Type.MISS) {
                exposedCount++;
            }
        }

        return (double) exposedCount / sampleCount;
    }

    private void spawnParticles() {

        if (level instanceof ServerLevel serverLevel) {

            if (!(radius < 2.0F)) {
                serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, x, y, z, 5, 0.5, 0.5, 0.5, 0.1);
            } else {
                serverLevel.sendParticles(ParticleTypes.EXPLOSION, x, y, z, 5, 0.5, 0.5, 0.5, 0.1);
            }
        }

        level.playSound(null, x, y, z, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.0F, (1.0F + (level.random.nextFloat() - level.random.nextFloat()) * 0.2F) * 0.7F);

        level.playSound(null, x, y, z, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 1.0F, (1.0F + (level.random.nextFloat() - level.random.nextFloat()) * 0.2F) * 0.5F);
    }
}