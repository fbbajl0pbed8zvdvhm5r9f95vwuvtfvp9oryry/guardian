package net.minecraft.entity.living.mob.water;

import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.ai.control.MovementControl;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.SwimAroundGoal;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.ai.pathing.WaterPathNavigation;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.tag.FluidTags;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.unmapped.C_40419101;
import net.minecraft.unmapped.C_76709098;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public abstract class FishEntity extends WaterMobEntity {
    private static final DataAttribute<Boolean> FROM_BUCKET = SyncedData.registerSerializer(FishEntity.class, DataSerializers.BOOLEAN);

    public FishEntity(EntityType<? extends FishEntity> entityType, World world) {
        super(entityType, world);
        this.movementControl = new FishEntity.FishMovementControl(this);
    }

    @Override
    protected float m_86089714(C_76709098 c_76709098, C_40419101 c_40419101) {
        return c_40419101.f_84971353 * 0.65F;
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(3.0);
    }

    @Override
    public boolean m_86677722() {
        return this.getFromBucket();
    }

    @Override
    public boolean canSpawn(WorldAccess worldAccess, C_31453009 c_31453009) {
        BlockPos blockPos = new BlockPos(this);
        return worldAccess.getBlockState(blockPos).getBlock() == Blocks.WATER && worldAccess.getBlockState(blockPos.up()).getBlock() == Blocks.WATER
            ? super.canSpawn(worldAccess, c_31453009)
            : false;
    }

    @Override
    public boolean canDespawn(double d) {
        return !this.getFromBucket() && !this.m_60429993();
    }

    @Override
    public int getLimitPerChunk() {
        return 8;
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
        this.goalSelector.addGoal(2, new FleeEntityGoal<>(this, PlayerEntity.class, 8.0F, 1.6, 1.4, EntityFilter.NOT_SPECTATOR::test));
        this.goalSelector.addGoal(4, new FishEntity.RandomSwimGoal(this));
    }

    @Override
    protected PathNavigation createNavigation(World world) {
        return new WaterPathNavigation(this, world);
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
    protected boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (itemStack.getItem() == Items.WATER_BUCKET && this.isAlive()) {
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
        if (this.m_60429993()) {
            itemStack.setHoverName(this.getCustomName());
        }
    }

    protected abstract ItemStack getBucketItem();

    protected boolean canRandomSwim() {
        return true;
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
            if (this.fish.isSubmergedIn(FluidTags.WATER)) {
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
                this.fish.setSpeed(MathHelper.m_59757993(0.125F, this.fish.getSpeed(), i));
                this.fish.velocityY = this.fish.velocityY + this.fish.getSpeed() * e * 0.1;
            } else {
                this.fish.setSpeed(0.0F);
            }
        }
    }

    static class RandomSwimGoal extends SwimAroundGoal {
        private final FishEntity fish;

        public RandomSwimGoal(FishEntity fishEntity) {
            super(fishEntity, 1.0, 40);
            this.fish = fishEntity;
        }

        @Override
        public boolean canStart() {
            return this.fish.canRandomSwim() && super.canStart();
        }
    }
}

