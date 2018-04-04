package net.minecraft.entity.living.mob.water;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.SpawnableEntity;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.ai.control.MovementControl;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.ai.pathing.WaterPathNavigation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public abstract class FishEntity extends PathFinderMobEntity implements SpawnableEntity {
    private static final DataAttribute<Boolean> FROM_BUCKET = SyncedData.registerSerializer(FishEntity.class, DataSerializers.BOOLEAN);
    private boolean f_95949213;
    public int f_41039430;
    private boolean f_70052586;

    public FishEntity(EntityType<?> entityType, World world) {
        super(entityType, world);
        this.movementControl = new FishEntity.FishMovementControl(this);
        this.f_95949213 = false;
        this.f_41039430 = 0;
        this.f_70052586 = false;
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(3.0);
    }

    @Override
    public boolean canSpawn() {
        BlockPos blockPos = new BlockPos(this);
        return this.world.getBlockState(blockPos).getBlock() == Blocks.WATER && this.world.getBlockState(blockPos.up()).getBlock() == Blocks.WATER
            ? super.canSpawn()
            : false;
    }

    @Override
    protected boolean canDespawn() {
        return !this.getFromBucket();
    }

    public boolean m_28473684() {
        return this.f_95949213 && this.f_41039430 < this.m_08078421();
    }

    protected int m_08078421() {
        return 8;
    }

    @Override
    public int getLimitPerChunk() {
        return this.m_08078421();
    }

    public void m_12588829(boolean bl) {
        this.f_70052586 = bl;
    }

    public boolean m_87399932() {
        return this.f_70052586;
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(FROM_BUCKET, false);
    }

    private boolean getFromBucket() {
        return this.syncedData.get(FROM_BUCKET);
    }

    public void setFromBucket(boolean bl) {
        this.syncedData.set(FROM_BUCKET, bl);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putBoolean("FromBucket", this.getFromBucket());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.setFromBucket(nbtCompound.getBoolean("FromBucket"));
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.addGoal(0, new EscapeDangerGoal(this, 1.25));
        this.goalSelector.addGoal(2, new FleeEntityGoal<>(this, PlayerEntity.class, 8.0F, 1.6, 1.4, EntityFilter.NOT_SPECTATOR));
        this.goalSelector.addGoal(4, new FishEntity.RandomSwimGoal(this));
    }

    @Override
    protected PathNavigation createNavigation(World world) {
        return new WaterPathNavigation(this, world);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isUnobstructed() {
        return this.world.isUnobstructed(this, this.getShape()) && this.world.getCollisions(this, this.getShape());
    }

    @Override
    public void tick() {
        super.tick();
        if (this.f_95949213 && this.world.random.nextInt(200) == 1) {
            List<FishEntity> list = this.world.getEntitiesOfType((Class<? extends FishEntity>)this.getClass(), this.getShape().grown(8.0, 8.0, 8.0));
            if (list.size() <= 1) {
                this.m_96174273(false);
                this.f_41039430 = 0;
            }
        }
    }

    @Override
    public void baseTick() {
        int i = this.getBreath();
        super.baseTick();
        if (this.isAlive() && !this.isInWater()) {
            this.setBreath(--i);
            if (this.getBreath() == -20) {
                this.setBreath(0);
                this.takeDamage(DamageSource.DROWN, 2.0F);
            }
        } else {
            this.setBreath(300);
        }
    }

    @Override
    public boolean hasLiquidCollision() {
        return false;
    }

    @Override
    public void moveRelative(float f, float g, float h) {
        if (this.isLocallyControlled() && this.isInWater()) {
            this.updateVelocity(f, g, h, 0.01F);
            this.move(MoverType.SELF, this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX *= 0.9F;
            this.velocityY *= 0.9F;
            this.velocityZ *= 0.9F;
            if (this.getAttackTarget() == null) {
                this.velocityY -= 0.005;
            }
        } else {
            super.moveRelative(f, g, h);
        }
    }

    @Override
    public void mobTick() {
        if (!this.isInWater() && this.onGround && this.collidingVertically) {
            this.velocityY += 0.4F;
            this.velocityX = this.velocityX + (this.random.nextFloat() * 2.0F - 1.0F) * 0.05F;
            this.velocityZ = this.velocityZ + (this.random.nextFloat() * 2.0F - 1.0F) * 0.05F;
            this.onGround = false;
            this.velocityDirty = true;
            this.playSound(this.getFlopSOund(), this.getSoundVolume(), this.getSoundPitch());
        }

        super.mobTick();
    }

    @Override
    public boolean isTameable(PlayerEntity playerEntity) {
        return false;
    }

    @Override
    protected boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (itemStack.getItem() == Items.WATER_BUCKET) {
            this.playSound(SoundEvents.ITEM_BUCKET_FILL_FISH, 1.0F, 1.0F);
            itemStack.decrease(1);
            ItemStack itemStack2 = this.getBucketItem();
            this.m_67796538(itemStack2);
            if (!this.world.isClient) {
                CriterionTriggers.FILLED_BUCKET.run((ServerPlayerEntity)playerEntity, itemStack2);
            }

            if (itemStack.isEmpty()) {
                playerEntity.setItemInHand(interactionHand, itemStack2);
            } else if (!playerEntity.inventory.addItem(itemStack2)) {
                playerEntity.dropItem(itemStack2, false);
            }

            this.remove();
            return true;
        } else {
            return super.interactMob(playerEntity, interactionHand);
        }
    }

    protected void m_67796538(ItemStack itemStack) {
        if (this.hasCustomName()) {
            itemStack.setHoverName(this.getCustomName());
        }
    }

    protected abstract ItemStack getBucketItem();

    public void m_96174273(boolean bl) {
        this.f_95949213 = bl;
    }

    public boolean m_86205123() {
        return this.f_95949213;
    }

    protected abstract SoundEvent getFlopSOund();

    @Override
    protected SoundEvent getSwimSound() {
        return SoundEvents.ENTITY_FISH_SWIM;
    }

    static class FishMovementControl extends MovementControl {
        private final FishEntity fish;

        FishMovementControl(FishEntity fishEntity) {
            super(fishEntity);
            this.fish = fishEntity;
        }

        @Override
        public void tick() {
            if (this.fish.isInWater()) {
                this.fish.velocityY += 0.005;
            }

            if (this.operation == MovementControl.Operation.MOVE_TO && !this.fish.getNavigation().isDone()) {
                double d = this.x - this.fish.x;
                double e = this.y - this.fish.y;
                double f = this.z - this.fish.z;
                double g = MathHelper.sqrt(d * d + e * e + f * f);
                e /= g;
                float h = (float)(MathHelper.fastAtan2(f, d) * 180.0F / (float)Math.PI) - 90.0F;
                this.fish.yaw = this.clampAndWrapAngle(this.fish.yaw, h, 90.0F);
                this.fish.bodyYaw = this.fish.yaw;
                float i = (float)(this.speed * this.fish.getAttribute(EntityAttributes.MOVEMENT_SPEED).get());
                this.fish.setSpeed(this.fish.getSpeed() + (i - this.fish.getSpeed()) * 0.125F);
                this.fish.velocityY = this.fish.velocityY + this.fish.getSpeed() * e * 0.1;
            } else {
                this.fish.setSpeed(0.0F);
            }
        }
    }

    static class RandomSwimGoal extends WanderAroundGoal {
        private final FishEntity fish;

        public RandomSwimGoal(FishEntity fishEntity) {
            super(fishEntity, 1.0, 40);
            this.fish = fishEntity;
        }

        @Nullable
        @Override
        protected Vec3d getTarget() {
            return TargetFinder.getTarget(this.entity, 20, 5);
        }

        @Override
        public boolean shouldContinue() {
            return !this.entity.getNavigation().isDone();
        }

        @Override
        public boolean canStart() {
            return super.canStart() && !this.fish.m_87399932();
        }
    }
}

