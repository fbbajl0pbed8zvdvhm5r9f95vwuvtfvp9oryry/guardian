package net.minecraft.entity.mob;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.block.CreakingHeartBlock;
import net.minecraft.block.entity.CreakingHeartBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityStatuses;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.ai.pathing.LandPathNodeMaker;
import net.minecraft.entity.ai.pathing.MobNavigation;
import net.minecraft.entity.ai.pathing.PathContext;
import net.minecraft.entity.ai.pathing.PathNodeNavigator;
import net.minecraft.entity.ai.pathing.PathNodeType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;

public class TransientCreakingEntity extends CreakingEntity {
    public static final int field_54587 = 8;
    public static final int field_55011 = 45;
    private static final int field_55012 = 4;
    private static final TrackedData<Boolean> CRUMBLING = DataTracker.registerData(TransientCreakingEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private int invulnerableAnimationTimer;
    private boolean field_55014;
    private int field_55015;
    @Nullable
    BlockPos heartPos;
    private int playerIntersectionTimer;

    public TransientCreakingEntity(EntityType<? extends CreakingEntity> entityType, World world) {
        super(entityType, world);
        this.setPathfindingPenalty(PathNodeType.DAMAGE_OTHER, 8.0F);
        this.setPathfindingPenalty(PathNodeType.POWDER_SNOW, 8.0F);
        this.setPathfindingPenalty(PathNodeType.LAVA, 8.0F);
        this.setPathfindingPenalty(PathNodeType.DAMAGE_FIRE, 0.0F);
        this.setPathfindingPenalty(PathNodeType.DANGER_FIRE, 0.0F);
    }

    public void setHeartPos(BlockPos heartPos) {
        this.heartPos = heartPos;
    }

    @Override
    public boolean damage(ServerWorld world, DamageSource source, float amount) {
        if (this.getWorld().isClient) {
            return super.damage(world, source, amount);
        }

        if (source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.damage(world, source, amount);
        }

        if (!this.isInvulnerableTo(world, source) && this.invulnerableAnimationTimer <= 0) {
            Entity entity = source.getSource();
            if (!(entity instanceof LivingEntity) && !(entity instanceof ProjectileEntity)) {
                return false;
            }

            this.invulnerableAnimationTimer = 8;
            this.getWorld().sendEntityStatus(this, EntityStatuses.INVULNERABLE_CREAKING_HIT);
            if (this.getWorld().getBlockEntity(this.heartPos) instanceof CreakingHeartBlockEntity creakingHeartBlockEntity
                && creakingHeartBlockEntity.isPuppet(this)) {
                if (source.getAttacker() instanceof PlayerEntity) {
                    creakingHeartBlockEntity.onPuppetDamage();
                }

                this.playHurtSound(source);
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(CRUMBLING, false);
    }

    @Override
    public void tickMovement() {
        if (this.invulnerableAnimationTimer > 0) {
            this.invulnerableAnimationTimer--;
        }

        super.tickMovement();
    }

    @Override
    public void tick() {
        if (!this.getWorld().isClient
            && (
                this.heartPos == null
                    || !(
                        this.getWorld().getBlockEntity(this.heartPos) instanceof CreakingHeartBlockEntity creakingHeartBlockEntity
                            && creakingHeartBlockEntity.isPuppet(this)
                    )
            )) {
            this.heartPos = null;
            this.setHealth(0.0F);
        }

        super.tick();
        if (this.getWorld().isClient) {
            this.tickAnimations();
            this.method_65123();
        }
    }

    @Override
    protected void updatePostDeath() {
        if (this.isCrumbling()) {
            this.deathTime++;
            if (this.deathTime > 45 && !this.getWorld().isClient() && !this.isRemoved()) {
                this.crumbleAndDie();
            }
        } else {
            super.updatePostDeath();
        }
    }

    @Override
    public void handleStatus(byte status) {
        if (status == EntityStatuses.INVULNERABLE_CREAKING_HIT) {
            this.invulnerableAnimationTimer = 8;
            this.playHurtSound(this.getDamageSources().generic());
        } else {
            super.handleStatus(status);
        }
    }

    private void tickAnimations() {
        this.invulnerableAnimationState.setRunning(this.invulnerableAnimationTimer > 0, this.age);
        this.crumblingAnimationState.setRunning(this.isCrumbling(), this.age);
    }

    public void crumbleAndDie() {
        if (this.getWorld() instanceof ServerWorld serverWorld) {
            Box box = this.getBoundingBox();
            Vec3d vec3d = box.getCenter();
            double d = box.getLengthX() * 0.3;
            double e = box.getLengthY() * 0.3;
            double f = box.getLengthZ() * 0.3;
            serverWorld.spawnParticles(
                new BlockStateParticleEffect(ParticleTypes.BLOCK_CRUMBLE, Blocks.PALE_OAK_WOOD.getDefaultState()), vec3d.x, vec3d.y, vec3d.z, 100, d, e, f, 0.0
            );
            serverWorld.spawnParticles(
                new BlockStateParticleEffect(ParticleTypes.BLOCK_CRUMBLE, Blocks.CREAKING_HEART.getDefaultState().with(CreakingHeartBlock.ACTIVE, true)),
                vec3d.x,
                vec3d.y,
                vec3d.z,
                10,
                d,
                e,
                f,
                0.0
            );
        }

        this.playSound(this.getDeathSound());
        this.emitGameEvent(GameEvent.ENTITY_DIE);
        this.remove(Entity.RemovalReason.DISCARDED);
    }

    public void onHeartBroken(@Nullable DamageSource damageSource) {
        if (this.scoreAmount >= 0 && damageSource != null && damageSource.getAttacker() instanceof LivingEntity livingEntity) {
            livingEntity.updateKilledAdvancementCriterion(this, this.scoreAmount, damageSource);
        }

        this.playSound(SoundEvents.ENTITY_CREAKING_TWITCH);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return false;
    }

    @Override
    protected boolean couldAcceptPassenger() {
        return false;
    }

    @Override
    protected void addPassenger(Entity passenger) {
        throw new IllegalStateException("Should never addPassenger without checking couldAcceptPassenger()");
    }

    @Override
    public boolean canUsePortals(boolean allowVehicles) {
        return false;
    }

    @Override
    protected EntityNavigation createNavigation(World world) {
        return new TransientCreakingEntity.CreakingNavigation(this, world);
    }

    public boolean checkPlayerIntersection() {
        List<PlayerEntity> list = this.brain.getOptionalRegisteredMemory(MemoryModuleType.NEAREST_PLAYERS).orElse(List.of());
        if (list.isEmpty()) {
            this.playerIntersectionTimer = 0;
            return false;
        }

        Box box = this.getBoundingBox();

        for (PlayerEntity playerEntity : list) {
            if (box.contains(playerEntity.getEyePos())) {
                this.playerIntersectionTimer++;
                return this.playerIntersectionTimer > 4;
            }
        }

        this.playerIntersectionTimer = 0;
        return false;
    }

    public void setCrumbling() {
        this.dataTracker.set(CRUMBLING, true);
    }

    public boolean isCrumbling() {
        return this.dataTracker.get(CRUMBLING);
    }

    public boolean method_65122() {
        return this.field_55014;
    }

    public void method_65123() {
        if (this.deathTime > this.field_55015) {
            this.field_55015 = this.deathTime
                + this.getRandom().nextBetween(this.field_55014 ? 2 : this.deathTime / 4, this.field_55014 ? 8 : this.deathTime / 2);
            this.field_55014 = !this.field_55014;
        }
    }

    class CreakingLandPathNodeMaker extends LandPathNodeMaker {
        private static final int field_54896 = 1024;

        @Override
        public PathNodeType getDefaultNodeType(PathContext context, int x, int y, int z) {
            BlockPos blockPos = TransientCreakingEntity.this.heartPos;
            if (blockPos == null) {
                return super.getDefaultNodeType(context, x, y, z);
            }

            double d = blockPos.getSquaredDistance(new Vec3i(x, y, z));
            return d > 1024.0 && d >= blockPos.getSquaredDistance(context.getEntityPos()) ? PathNodeType.BLOCKED : super.getDefaultNodeType(context, x, y, z);
        }
    }

    class CreakingNavigation extends MobNavigation {
        CreakingNavigation(final CreakingEntity creaking, final World world) {
            super(creaking, world);
        }

        @Override
        public void tick() {
            if (TransientCreakingEntity.this.isUnrooted()) {
                super.tick();
            }
        }

        @Override
        protected PathNodeNavigator createPathNodeNavigator(int range) {
            this.nodeMaker = TransientCreakingEntity.this.new CreakingLandPathNodeMaker();
            this.nodeMaker.setCanEnterOpenDoors(true);
            return new PathNodeNavigator(this.nodeMaker, range);
        }
    }
}

