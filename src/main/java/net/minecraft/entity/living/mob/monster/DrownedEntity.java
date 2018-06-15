package net.minecraft.entity.living.mob.monster;

import java.util.Random;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.ai.control.MovementControl;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.GoToBlockGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.goal.ZombieAttackGoal;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathBlockingType;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.entity.ai.pathing.WaterPathNavigation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.mob.passive.animal.TurtleEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class DrownedEntity extends ZombieEntity implements RangedAttackMob {
    private boolean targetingUnderwater;
    protected final WaterPathNavigation waterNavigation;
    protected final GroundPathNavigation landNavigation;
    private static final DataAttribute<Boolean> f_11474912 = SyncedData.registerSerializer(DrownedEntity.class, DataSerializers.BOOLEAN);

    public DrownedEntity(World world) {
        super(EntityType.DROWNED, world);
        this.stepHeight = 1.0F;
        this.movementControl = new DrownedEntity.DrownedMoveControl(this);
        this.setPathfindingPenalty(PathBlockingType.WATER, 0.0F);
        this.waterNavigation = new WaterPathNavigation(this, world);
        this.landNavigation = new GroundPathNavigation(this, world);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.getSyncedData().register(f_11474912, false);
    }

    @Override
    protected void initMoveGoals() {
        this.goalSelector.addGoal(1, new DrownedEntity.WanderAroundOnSurfaceGoal(this, 1.0));
        this.goalSelector.addGoal(2, new DrownedEntity.TridentAttackGoal(this, 1.0, 40, 10.0F));
        this.goalSelector.addGoal(2, new DrownedEntity.DrownedAttackGoal(this, 1.0, false));
        this.goalSelector.addGoal(5, new DrownedEntity.LeaveWaterGoal(this, 1.0));
        this.goalSelector.addGoal(6, new DrownedEntity.TargetAboveWaterGoal(this, 1.0, this.world.getSeaLevel()));
        this.goalSelector.addGoal(7, new WanderAroundGoal(this, 1.0));
        this.targetSelector.addGoal(1, new RevengeGoal(this, true, DrownedEntity.class));
        this.targetSelector.addGoal(2, new ActiveTargetGoal<>(this, PlayerEntity.class, 10, true, false, new DrownedEntity.DrownedAttackPlayerGoal(this)));
        this.targetSelector.addGoal(3, new ActiveTargetGoal<>(this, VillagerEntity.class, false));
        this.targetSelector.addGoal(3, new ActiveTargetGoal<>(this, IronGolemEntity.class, true));
        this.targetSelector.addGoal(5, new ActiveTargetGoal<>(this, TurtleEntity.class, 10, true, false, TurtleEntity.BABY_TURTLE_ON_LAND_FILTER));
    }

    @Override
    protected PathNavigation createNavigation(World world) {
        return super.createNavigation(world);
    }

    @Override
    public EntityData initialize(LocalDifficulty localDifficulty, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound) {
        entityData = super.initialize(localDifficulty, entityData, nbtCompound);
        if (this.getEquipment(EquipmentSlot.OFF_HAND).isEmpty() && this.random.nextFloat() < 0.03F) {
            this.setEquipment(EquipmentSlot.OFF_HAND, new ItemStack(Items.NAUTILUS_SHELL));
            this.handDropChances[EquipmentSlot.OFF_HAND.getId()] = 2.0F;
        }

        return entityData;
    }

    @Override
    public boolean m_73413713(WorldAccess worldAccess) {
        Biome biome = worldAccess.getBiome(new BlockPos(this.x, this.y, this.z));
        return biome != Biomes.RIVER && biome != Biomes.FROZEN_RIVER
            ? this.random.nextInt(40) == 0 && this.isValidSpawnDepth() && super.m_73413713(worldAccess)
            : this.random.nextInt(15) == 0 && super.m_73413713(worldAccess);
    }

    private boolean isValidSpawnDepth() {
        return this.getShape().minY < this.world.getSeaLevel() - 5;
    }

    @Override
    protected boolean shouldBreakDoors() {
        return false;
    }

    @Nullable
    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.DROWNED;
    }

    @Override
    public boolean isSwimming() {
        return this.getSyncedData().get(f_11474912);
    }

    @Override
    public void setSwimming(boolean bl) {
        this.getSyncedData().set(f_11474912, bl);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isInWater() ? SoundEvents.ENTITY_DROWNED_AMBIENT_WATER : SoundEvents.ENTITY_DROWNED_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return this.isInWater() ? SoundEvents.ENTITY_DROWNED_HURT_WATER : SoundEvents.ENTITY_DROWNED_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return this.isInWater() ? SoundEvents.ENTITY_DROWNED_DEATH_WATER : SoundEvents.ENTITY_DROWNED_DEATH;
    }

    @Override
    protected SoundEvent getWalkingSound() {
        return SoundEvents.ENTITY_DROWNED_STEP;
    }

    @Override
    protected SoundEvent getSwimSound() {
        return SoundEvents.ENTITY_DROWNED_SWIM;
    }

    @Override
    protected ItemStack getSkull() {
        return ItemStack.EMPTY;
    }

    @Override
    protected void addRandomEquipment(LocalDifficulty localDifficulty) {
        if (this.random.nextFloat() > 0.9) {
            int i = this.random.nextInt(16);
            if (i < 10) {
                this.setEquipment(EquipmentSlot.MAIN_HAND, new ItemStack(Items.TRIDENT));
            } else {
                this.setEquipment(EquipmentSlot.MAIN_HAND, new ItemStack(Items.FISHING_ROD));
            }
        }
    }

    @Override
    protected boolean prefersNewEquipment(ItemStack itemStack, ItemStack itemStack2, EquipmentSlot equipmentSlot) {
        if (itemStack2.getItem() == Items.NAUTILUS_SHELL) {
            return false;
        } else if (itemStack2.getItem() == Items.TRIDENT) {
            return itemStack.getItem() == Items.TRIDENT ? itemStack.getDamage() < itemStack2.getDamage() : false;
        } else {
            return itemStack.getItem() == Items.TRIDENT ? true : super.prefersNewEquipment(itemStack, itemStack2, equipmentSlot);
        }
    }

    @Override
    protected boolean canConvertInWater() {
        return false;
    }

    @Override
    public boolean isUnobstructed(WorldView worldView) {
        return worldView.isUnobstructed(this, this.getShape()) && worldView.hasNoCollisions(this, this.getShape());
    }

    public boolean canAttackTarget(@Nullable LivingEntity livingEntity) {
        return livingEntity != null ? !this.world.isSunny() || livingEntity.isInWater() : false;
    }

    @Override
    public boolean hasLiquidCollision() {
        return !this.isSwimming();
    }

    private boolean isTargetingUnderwater() {
        if (this.targetingUnderwater) {
            return true;
        }

        LivingEntity livingEntity = this.getAttackTarget();
        return livingEntity != null && livingEntity.isInWater();
    }

    @Override
    public void moveRelative(float f, float g, float h) {
        if (this.isLocallyControlled() && this.isInWater() && this.isTargetingUnderwater()) {
            this.updateVelocity(f, g, h, 0.01F);
            this.move(MoverType.SELF, this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX *= 0.9F;
            this.velocityY *= 0.9F;
            this.velocityZ *= 0.9F;
        } else {
            super.moveRelative(f, g, h);
        }
    }

    @Override
    public void updateSwimming() {
        if (!this.world.isClient) {
            if (this.isLocallyControlled() && this.isInWater() && this.isTargetingUnderwater()) {
                this.entityNavigation = this.waterNavigation;
                this.setSwimming(true);
            } else {
                this.entityNavigation = this.landNavigation;
                this.setSwimming(false);
            }
        }
    }

    protected boolean hasFinishedCurrentPath() {
        Path path = this.getNavigation().getPath();
        if (path != null) {
            PathNode pathNode = path.getDebugTarget();
            if (pathNode != null) {
                double d = this.squaredDistanceTo(pathNode.x, pathNode.y, pathNode.z);
                if (d < 4.0) {
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public void doRangedAttack(LivingEntity livingEntity, float f) {
        TridentEntity tridentEntity = new TridentEntity(this.world, this, new ItemStack(Items.TRIDENT));
        double d = livingEntity.x - this.x;
        double e = livingEntity.getShape().minY + livingEntity.height / 3.0F - tridentEntity.y;
        double g = livingEntity.z - this.z;
        double h = MathHelper.sqrt(d * d + g * g);
        tridentEntity.dispense(d, e + h * 0.2F, g, 1.6F, 14 - this.world.getDifficulty().getId() * 4);
        this.playSound(SoundEvents.ENTITY_DROWNED_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        this.world.addEntity(tridentEntity);
    }

    public void setTargetingUnderwater(boolean bl) {
        this.targetingUnderwater = bl;
    }

    static class DrownedAttackGoal extends ZombieAttackGoal {
        private final DrownedEntity drowned;

        public DrownedAttackGoal(DrownedEntity drownedEntity, double d, boolean bl) {
            super(drownedEntity, d, bl);
            this.drowned = drownedEntity;
        }

        @Override
        public boolean canStart() {
            return super.canStart() && this.drowned.canAttackTarget(this.drowned.getAttackTarget());
        }

        @Override
        public boolean shouldContinue() {
            return super.shouldContinue() && this.drowned.canAttackTarget(this.drowned.getAttackTarget());
        }
    }

    static class DrownedAttackPlayerGoal implements Predicate<PlayerEntity> {
        private final DrownedEntity drowned;

        public DrownedAttackPlayerGoal(DrownedEntity drownedEntity) {
            this.drowned = drownedEntity;
        }

        public boolean test(@Nullable PlayerEntity playerEntity) {
            return this.drowned.canAttackTarget(playerEntity);
        }
    }

    static class DrownedMoveControl extends MovementControl {
        private final DrownedEntity drowned;

        public DrownedMoveControl(DrownedEntity drownedEntity) {
            super(drownedEntity);
            this.drowned = drownedEntity;
        }

        @Override
        public void tick() {
            LivingEntity livingEntity = this.drowned.getAttackTarget();
            if (this.drowned.isTargetingUnderwater() && this.drowned.isInWater()) {
                if (livingEntity != null && livingEntity.y > this.drowned.y || this.drowned.targetingUnderwater) {
                    this.drowned.velocityY += 0.002;
                }

                if (this.operation != MovementControl.Operation.MOVE_TO || this.drowned.getNavigation().isDone()) {
                    this.drowned.setSpeed(0.0F);
                    return;
                }

                double d = this.x - this.drowned.x;
                double e = this.y - this.drowned.y;
                double f = this.z - this.drowned.z;
                double g = MathHelper.sqrt(d * d + e * e + f * f);
                e /= g;
                float h = (float)(MathHelper.fastAtan2(f, d) * 180.0F / (float)Math.PI) - 90.0F;
                this.drowned.yaw = this.clampAndWrapAngle(this.drowned.yaw, h, 90.0F);
                this.drowned.bodyYaw = this.drowned.yaw;
                float i = (float)(this.speed * this.drowned.getAttribute(EntityAttributes.MOVEMENT_SPEED).get());
                this.drowned.setSpeed(this.drowned.getSpeed() + (i - this.drowned.getSpeed()) * 0.125F);
                this.drowned.velocityY = this.drowned.velocityY + this.drowned.getSpeed() * e * 0.1;
                this.drowned.velocityX = this.drowned.velocityX + this.drowned.getSpeed() * d * 0.005;
                this.drowned.velocityZ = this.drowned.velocityZ + this.drowned.getSpeed() * f * 0.005;
            } else {
                if (!this.drowned.onGround) {
                    this.drowned.velocityY -= 0.008;
                }

                super.tick();
            }
        }
    }

    static class LeaveWaterGoal extends GoToBlockGoal {
        private final DrownedEntity downed;

        public LeaveWaterGoal(DrownedEntity drownedEntity, double d) {
            super(drownedEntity, d, 8, 2);
            this.downed = drownedEntity;
        }

        @Override
        public boolean canStart() {
            return super.canStart()
                && !this.downed.world.isSunny()
                && (this.downed.isInWater() || this.downed.checkWaterState())
                && this.downed.y >= this.downed.world.getSeaLevel() - 3;
        }

        @Override
        public boolean shouldContinue() {
            return super.shouldContinue();
        }

        @Override
        protected boolean isValidTarget(WorldView worldView, BlockPos blockPos) {
            BlockPos blockPos2 = blockPos.up();
            return worldView.isAir(blockPos2) && worldView.isAir(blockPos2.up()) ? worldView.getBlockState(blockPos).isFullBlock() : false;
        }

        @Override
        public void start() {
            this.downed.setTargetingUnderwater(false);
            this.downed.entityNavigation = this.downed.landNavigation;
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
        }
    }

    static class TargetAboveWaterGoal extends Goal {
        private final DrownedEntity drowned;
        private final double speed;
        private final int minY;
        private boolean foundTarget;

        public TargetAboveWaterGoal(DrownedEntity drownedEntity, double d, int i) {
            this.drowned = drownedEntity;
            this.speed = d;
            this.minY = i;
        }

        @Override
        public boolean canStart() {
            return !this.drowned.world.isSunny() && this.drowned.isInWater() && this.drowned.y < this.minY - 2;
        }

        @Override
        public boolean shouldContinue() {
            return this.canStart() && !this.foundTarget;
        }

        @Override
        public void tick() {
            if (this.drowned.y < this.minY - 1 && (this.drowned.getNavigation().isDone() || this.drowned.hasFinishedCurrentPath())) {
                Vec3d vec3d = TargetFinder.getTargetAwayFromPosition(this.drowned, 4, 8, new Vec3d(this.drowned.x, this.minY - 1, this.drowned.z));
                if (vec3d == null) {
                    this.foundTarget = true;
                    return;
                }

                this.drowned.getNavigation().moveTo(vec3d.x, vec3d.y, vec3d.z, this.speed);
            }
        }

        @Override
        public void start() {
            this.drowned.setTargetingUnderwater(true);
            this.foundTarget = false;
        }

        @Override
        public void stop() {
            this.drowned.setTargetingUnderwater(false);
        }
    }

    static class TridentAttackGoal extends ProjectileAttackGoal {
        private final DrownedEntity drowned;

        public TridentAttackGoal(RangedAttackMob rangedAttackMob, double d, int i, float f) {
            super(rangedAttackMob, d, i, f);
            this.drowned = (DrownedEntity)rangedAttackMob;
        }

        @Override
        public boolean canStart() {
            return super.canStart() && this.drowned.getItemInMainHand().getItem() == Items.TRIDENT;
        }

        @Override
        public void start() {
            super.start();
            this.drowned.setAggressive(true);
        }

        @Override
        public void stop() {
            super.stop();
            this.drowned.setAggressive(false);
        }
    }

    static class WanderAroundOnSurfaceGoal extends Goal {
        private final PathFinderMobEntity mob;
        private double x;
        private double y;
        private double z;
        private final double speed;
        private final World world;

        public WanderAroundOnSurfaceGoal(PathFinderMobEntity pathFinderMobEntity, double d) {
            this.mob = pathFinderMobEntity;
            this.speed = d;
            this.world = pathFinderMobEntity.world;
            this.setControls(1);
        }

        @Override
        public boolean canStart() {
            if (!this.world.isSunny()) {
                return false;
            }

            if (this.mob.isInWater()) {
                return false;
            }

            Vec3d vec3d = this.getWanderTarget();
            if (vec3d == null) {
                return false;
            }

            this.x = vec3d.x;
            this.y = vec3d.y;
            this.z = vec3d.z;
            return true;
        }

        @Override
        public boolean shouldContinue() {
            return !this.mob.getNavigation().isDone();
        }

        @Override
        public void start() {
            this.mob.getNavigation().moveTo(this.x, this.y, this.z, this.speed);
        }

        @Nullable
        private Vec3d getWanderTarget() {
            Random random = this.mob.getRandom();
            BlockPos blockPos = new BlockPos(this.mob.x, this.mob.getShape().minY, this.mob.z);

            for (int i = 0; i < 10; i++) {
                BlockPos blockPos2 = blockPos.add(random.nextInt(20) - 10, 2 - random.nextInt(8), random.nextInt(20) - 10);
                if (this.world.getBlockState(blockPos2).getBlock() == Blocks.WATER) {
                    return new Vec3d(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ());
                }
            }

            return null;
        }
    }
}

