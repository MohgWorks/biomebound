package com.mohgworks.biomebound.entity;

import com.mohgworks.biomebound.BiomeboundConfig;
import java.util.Collection;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

/**
 * A creeper with a biome theme. Everything a vanilla creeper does still works (cats, charging,
 * music discs, flint and steel); each kind adds one trick on top.
 */
public class BiomeCreeper extends Creeper {
    private static final EntityDataAccessor<Byte> DATA_FLAGS = SynchedEntityData.defineId(BiomeCreeper.class, EntityDataSerializers.BYTE);
    private static final int FLAG_CLIMBING = 1;
    private static final int FLAG_BURIED = 2;
    private static final int FLAG_WATCHED = 4;

    private final Kind kind;
    private int buryCooldown = 100;

    public BiomeCreeper(EntityType<? extends Creeper> type, Level level, Kind kind) {
        super(type, level);
        this.kind = kind;
        if (kind == Kind.TIDE || kind == Kind.MIRE) {
            this.setPathfindingMalus(PathType.WATER, 0.0F);
        }
        if (kind == Kind.VINE) {
            // Like a spider: keep chasing after the path runs out at a wall, so the climb can start.
            this.goalSelector.removeAllGoals(goal -> goal instanceof MeleeAttackGoal);
            this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0, true));
        }
        if (kind == Kind.EMBER) {
            this.setPathfindingMalus(PathType.LAVA, 8.0F);
            this.setPathfindingMalus(PathType.DANGER_FIRE, 0.0F);
            this.setPathfindingMalus(PathType.DAMAGE_FIRE, 0.0F);
        }
    }

    public Kind kind() {
        return kind;
    }

    private boolean special() {
        return !BiomeboundConfig.cosmeticOnly();
    }

    // ---- synced flags

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(DATA_FLAGS, (byte) 0);
    }

    private boolean flag(int bit) {
        return (this.entityData.get(DATA_FLAGS) & bit) != 0;
    }

    private void setFlag(int bit, boolean value) {
        byte flags = this.entityData.get(DATA_FLAGS);
        this.entityData.set(DATA_FLAGS, (byte) (value ? flags | bit : flags & ~bit));
    }

    public boolean isClimbing() {
        return flag(FLAG_CLIMBING);
    }

    public boolean isBuried() {
        return flag(FLAG_BURIED);
    }

    public boolean isWatched() {
        return flag(FLAG_WATCHED);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("biomebound_buried", isBuried());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag input) {
        super.readAdditionalSaveData(input);
        setFlag(FLAG_BURIED, input.getBoolean("biomebound_buried"));
    }

    // ---- movement tricks

    @Override
    protected PathNavigation createNavigation(Level level) {
        // Runs inside the super constructor, before the kind field is set, so look the kind up by type.
        return ModEntities.kindOf(this.getType()) == Kind.VINE ? new WallClimberNavigation(this, level) : super.createNavigation(level);
    }

    @Override
    public boolean onClimbable() {
        return (kind == Kind.VINE && isClimbing()) || super.onClimbable();
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || isBuried() || isWatched();
    }

    // Tide Creepers breathe underwater through the minecraft:can_breathe_under_water entity tag.

    @Override
    protected float getWaterSlowDown() {
        return kind == Kind.TIDE && special() ? 0.96F : super.getWaterSlowDown();
    }

    @Override
    public void playSound(SoundEvent sound, float volume, float pitch) {
        // The Pale Creeper lights its fuse without a sound.
        if (kind == Kind.PALE && special() && sound == SoundEvents.CREEPER_PRIMED) return;
        super.playSound(sound, volume, pitch);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel level) || !this.isAlive()) return;
        // An immobile mob skips its AI step, which is also what counts toward random despawning.
        if (isBuried() || isWatched()) this.noActionTime++;
        if (kind == Kind.VINE) {
            setFlag(FLAG_CLIMBING, special() && this.horizontalCollision);
        }
        if (kind == Kind.PALE) {
            setFlag(FLAG_WATCHED, special() && isStaredAt(level));
        }
        if (kind == Kind.DUNE) {
            tickBurrow(level);
        }
    }

    private boolean isStaredAt(ServerLevel level) {
        for (Player player : level.players()) {
            if (player.distanceToSqr(this) > 32 * 32 || !EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(player)) continue;
            Vec3 look = player.getViewVector(1.0F).normalize();
            for (double gazeY : new double[] {this.getEyeY(), this.getY() + 0.5 * this.getScale(), (this.getEyeY() + this.getY()) / 2.0}) {
                Vec3 dir = new Vec3(this.getX() - player.getX(), gazeY - player.getEyeY(), this.getZ() - player.getZ()).normalize();
                if (look.dot(dir) > 0.5 && player.hasLineOfSight(this)) return true;
            }
        }
        return false;
    }

    private void tickBurrow(ServerLevel level) {
        if (!special()) {
            if (isBuried()) setFlag(FLAG_BURIED, false);
            return;
        }
        if (isBuried()) {
            if (this.tickCount % 5 == 0) {
                Player near = level.getNearestPlayer(this.getX(), this.getY(), this.getZ(), 5.0, EntitySelector.NO_CREATIVE_OR_SPECTATOR);
                if (near != null) {
                    emerge(level);
                    this.setTarget(near);
                }
            }
            return;
        }
        if (buryCooldown > 0) {
            buryCooldown--;
            return;
        }
        BlockState below = level.getBlockState(this.getBlockPosBelowThatAffectsMyMovement());
        if (this.getTarget() == null && this.onGround() && below.is(BlockTags.SAND) && this.random.nextInt(60) == 0) {
            setFlag(FLAG_BURIED, true);
            this.getNavigation().stop();
            sandBurst(level, below);
        }
    }

    private void emerge(ServerLevel level) {
        setFlag(FLAG_BURIED, false);
        buryCooldown = 400;
        sandBurst(level, level.getBlockState(this.getBlockPosBelowThatAffectsMyMovement()));
        this.playSound(SoundEvents.BRUSH_SAND, 1.0F, 0.8F);
    }

    private void sandBurst(ServerLevel level, BlockState state) {
        BlockState particle = state.isAir() ? Blocks.SAND.defaultBlockState() : state;
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, particle), this.getX(), this.getY() + 0.2, this.getZ(), 30, 0.4, 0.2, 0.4, 0.1);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isBuried() && this.level() instanceof ServerLevel level) emerge(level);
        return super.hurt(source, amount);
    }

    // ---- the blast, called instead of Creeper.explodeCreeper (see CreeperMixin)

    public void explode(ServerLevel level) {
        float multiplier = this.isPowered() ? 2.0F : 1.0F;
        boolean special = special();
        float power = (special ? kind.power : 3.0F) * multiplier;
        this.dead = true;
        level.explode(this, this.getX(), this.getY(), this.getZ(), power, kind == Kind.EMBER && special, Level.ExplosionInteraction.MOB);
        if (special) afterBlast(level, multiplier);
        spawnLingeringCloud();
        this.triggerOnDeathMobEffects(Entity.RemovalReason.KILLED);
        this.discard();
    }

    private List<LivingEntity> around(ServerLevel level, double radius) {
        return level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(radius), e -> e != this && e.isAlive()
                && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(e) && e.distanceToSqr(this) <= radius * radius);
    }

    private void afterBlast(ServerLevel level, float m) {
        boolean griefing = level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
        double x = this.getX(), y = this.getY() + 0.5, z = this.getZ();
        switch (kind) {
            case DAPPLED -> {
                for (LivingEntity e : around(level, 5 * m)) e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60), this);
                particles(level, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BIRCH_LEAVES.defaultBlockState()), 80, 2.0);
                this.spawnAtLocation(new ItemStack(Items.BIRCH_LEAVES, 1 + this.random.nextInt(2)));
            }
            case SULFUR -> {
                AreaEffectCloud cloud = new AreaEffectCloud(level, x, this.getY(), z);
                cloud.setRadius(3.5F * m);
                cloud.setRadiusOnUse(0.0F);
                cloud.setWaitTime(0);
                cloud.setDuration(160);
                cloud.setRadiusPerTick(-cloud.getRadius() / 320.0F);
                cloud.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100));
                cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 80));
                level.addFreshEntity(cloud);
            }
            case GLACIAL -> {
                // 1.21.1 has no Freezing effect: fill the powder snow freeze meter instead (leather still protects).
                for (LivingEntity e : around(level, 5 * m)) e.setTicksFrozen(Math.max(e.getTicksFrozen(), e.getTicksRequiredToFreeze() + 160));
                particles(level, ParticleTypes.SNOWFLAKE, 120, 2.5);
                if (griefing) freezeWater(level, (int) (4 * m));
            }
            case MIRE -> {
                for (LivingEntity e : around(level, 6 * m)) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1), this);
                particles(level, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MUD.defaultBlockState()), 80, 2.0);
            }
            case BLOOM -> {
                particles(level, ParticleTypes.SPORE_BLOSSOM_AIR, 60, 2.5);
                if (griefing) bloom(level, (int) (4 * m));
            }
            case TIDE -> {
                knockback(level, 6 * m, 1.6);
                particles(level, ParticleTypes.BUBBLE, 120, 2.5);
                particles(level, ParticleTypes.SPLASH, 120, 2.5);
            }
            case BLOSSOM -> {
                knockback(level, 6 * m, 2.2);
                particles(level, ParticleTypes.CHERRY_LEAVES, 150, 2.5);
                this.spawnAtLocation(new ItemStack(Items.PINK_PETALS, 1 + this.random.nextInt(3)));
            }
            default -> {
            }
        }
    }

    private void particles(ServerLevel level, ParticleOptions particle, int count, double spread) {
        level.sendParticles(particle, this.getX(), this.getY() + 0.8, this.getZ(), count, spread, spread * 0.5, spread, 0.05);
    }

    private void knockback(ServerLevel level, double radius, double strength) {
        for (LivingEntity e : around(level, radius)) {
            Vec3 away = e.position().subtract(this.position());
            double dist = Math.max(0.5, away.length());
            Vec3 push = away.normalize().scale(strength * (1.0 - dist / (radius + 1.0)) + 0.4);
            e.push(push.x, 0.45 + push.y * 0.2, push.z);
            e.hurtMarked = true;
        }
    }

    private void freezeWater(ServerLevel level, int r) {
        BlockPos center = this.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-r, -2, -r), center.offset(r, 1, r))) {
            if (pos.distSqr(center) > r * r) continue;
            if (level.getFluidState(pos).is(Fluids.WATER) && level.getBlockState(pos).is(Blocks.WATER)
                    && level.getBlockState(pos.above()).isAir()) {
                level.setBlockAndUpdate(pos, Blocks.ICE.defaultBlockState());
            }
        }
    }

    private void bloom(ServerLevel level, int r) {
        BlockPos center = this.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-r, -3, -r), center.offset(r, 2, r))) {
            if (pos.distSqr(center) > r * r || this.random.nextFloat() > 0.55F) continue;
            BlockState state = level.getBlockState(pos);
            if (!state.is(BlockTags.MOSS_REPLACEABLE) || !level.getBlockState(pos.above()).isAir()) continue;
            if (level.getFluidState(pos.above()).is(FluidTags.WATER)) continue;
            level.setBlockAndUpdate(pos, Blocks.MOSS_BLOCK.defaultBlockState());
            float roll = this.random.nextFloat();
            BlockPos up = pos.above().immutable();
            if (roll < 0.35F) level.setBlockAndUpdate(up, Blocks.MOSS_CARPET.defaultBlockState());
            else if (roll < 0.45F) level.setBlockAndUpdate(up, Blocks.FLOWERING_AZALEA.defaultBlockState());
            else if (roll < 0.55F) level.setBlockAndUpdate(up, Blocks.AZALEA.defaultBlockState());
        }
    }

    /** Same as the vanilla creeper: leftover potion effects become a cloud. */
    private void spawnLingeringCloud() {
        Collection<MobEffectInstance> activeEffects = this.getActiveEffects();
        if (activeEffects.isEmpty()) return;
        AreaEffectCloud cloud = new AreaEffectCloud(this.level(), this.getX(), this.getY(), this.getZ());
        cloud.setRadius(2.5F);
        cloud.setRadiusOnUse(-0.5F);
        cloud.setWaitTime(10);
        cloud.setDuration(cloud.getDuration() / 2);
        cloud.setRadiusPerTick(-cloud.getRadius() / cloud.getDuration());
        for (MobEffectInstance effect : activeEffects) {
            cloud.addEffect(new MobEffectInstance(effect));
        }
        this.level().addFreshEntity(cloud);
    }
}
