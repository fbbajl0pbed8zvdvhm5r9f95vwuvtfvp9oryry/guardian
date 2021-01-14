package net.minecraft.world.entity.monster;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.ShulkerSharedHelper;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class Shulker extends AbstractGolem implements Enemy {
    private static final UUID COVERED_ARMOR_MODIFIER_UUID = UUID.fromString("7E0292F2-9434-48D5-A29F-9583AF7DF27F");
    private static final AttributeModifier COVERED_ARMOR_MODIFIER = new AttributeModifier(
        COVERED_ARMOR_MODIFIER_UUID, "Covered armor bonus", 20.0, AttributeModifier.Operation.ADDITION
    );
    protected static final EntityDataAccessor<Direction> DATA_ATTACH_FACE_ID = SynchedEntityData.defineId(Shulker.class, EntityDataSerializers.DIRECTION);
    protected static final EntityDataAccessor<Optional<BlockPos>> DATA_ATTACH_POS_ID = SynchedEntityData.defineId(
        Shulker.class, EntityDataSerializers.OPTIONAL_BLOCK_POS
    );
    protected static final EntityDataAccessor<Byte> DATA_PEEK_ID = SynchedEntityData.defineId(Shulker.class, EntityDataSerializers.BYTE);
    protected static final EntityDataAccessor<Byte> DATA_COLOR_ID = SynchedEntityData.defineId(Shulker.class, EntityDataSerializers.BYTE);
    private float currentPeekAmountO;
    private float currentPeekAmount;
    private BlockPos oldAttachPosition = null;
    private int clientSideTeleportInterpolation;

    public Shulker(EntityType<? extends Shulker> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 5;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(4, new Shulker.ShulkerAttackGoal());
        this.goalSelector.addGoal(7, new Shulker.ShulkerPeekGoal());
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new Shulker.ShulkerNearestAttackGoal(this));
        this.targetSelector.addGoal(3, new Shulker.ShulkerDefenseAttackGoal(this));
    }

    @Override
    protected boolean isMovementNoisy() {
        return false;
    }

    @Override
    public SoundSource getSoundSource() {
        return SoundSource.HOSTILE;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SHULKER_AMBIENT;
    }

    /**
     * Plays living's sound at its position
     */
    @Override
    public void playAmbientSound() {
        if (!this.isClosed()) {
            super.playAmbientSound();
        }
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SHULKER_DEATH;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return this.isClosed() ? SoundEvents.SHULKER_HURT_CLOSED : SoundEvents.SHULKER_HURT;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_ATTACH_FACE_ID, Direction.DOWN);
        this.entityData.define(DATA_ATTACH_POS_ID, Optional.empty());
        this.entityData.define(DATA_PEEK_ID, (byte)0);
        this.entityData.define(DATA_COLOR_ID, (byte)16);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 30.0);
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return new Shulker.ShulkerBodyRotationControl(this);
    }

    /**
     * (abstract) Protected helper method to read subclass entity data from NBT.
     */
    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.entityData.set(DATA_ATTACH_FACE_ID, Direction.from3DDataValue(compound.getByte("AttachFace")));
        this.entityData.set(DATA_PEEK_ID, compound.getByte("Peek"));
        this.entityData.set(DATA_COLOR_ID, compound.getByte("Color"));
        if (compound.contains("APX")) {
            int i = compound.getInt("APX");
            int j = compound.getInt("APY");
            int k = compound.getInt("APZ");
            this.entityData.set(DATA_ATTACH_POS_ID, Optional.of(new BlockPos(i, j, k)));
        } else {
            this.entityData.set(DATA_ATTACH_POS_ID, Optional.empty());
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putByte("AttachFace", (byte)this.entityData.get(DATA_ATTACH_FACE_ID).get3DDataValue());
        compound.putByte("Peek", this.entityData.get(DATA_PEEK_ID));
        compound.putByte("Color", this.entityData.get(DATA_COLOR_ID));
        BlockPos blockPos = this.getAttachPosition();
        if (blockPos != null) {
            compound.putInt("APX", blockPos.getX());
            compound.putInt("APY", blockPos.getY());
            compound.putInt("APZ", blockPos.getZ());
        }
    }

    /**
     * Called to update the entity's position/logic.
     */
    @Override
    public void tick() {
        super.tick();
        BlockPos blockPos = this.entityData.get(DATA_ATTACH_POS_ID).orElse(null);
        if (blockPos == null && !this.level.isClientSide) {
            blockPos = this.blockPosition();
            this.entityData.set(DATA_ATTACH_POS_ID, Optional.of(blockPos));
        }

        if (this.isPassenger()) {
            blockPos = null;
            float f = this.getVehicle().yRot;
            this.yRot = f;
            this.yBodyRot = f;
            this.yBodyRotO = f;
            this.clientSideTeleportInterpolation = 0;
        } else if (!this.level.isClientSide) {
            BlockState blockState = this.level.getBlockState(blockPos);
            if (!blockState.isAir()) {
                if (blockState.is(Blocks.MOVING_PISTON)) {
                    Direction direction = blockState.getValue(PistonBaseBlock.FACING);
                    if (this.level.isEmptyBlock(blockPos.relative(direction))) {
                        blockPos = blockPos.relative(direction);
                        this.entityData.set(DATA_ATTACH_POS_ID, Optional.of(blockPos));
                    } else {
                        this.teleportSomewhere();
                    }
                } else if (blockState.is(Blocks.PISTON_HEAD)) {
                    Direction direction2 = blockState.getValue(PistonHeadBlock.FACING);
                    if (this.level.isEmptyBlock(blockPos.relative(direction2))) {
                        blockPos = blockPos.relative(direction2);
                        this.entityData.set(DATA_ATTACH_POS_ID, Optional.of(blockPos));
                    } else {
                        this.teleportSomewhere();
                    }
                } else {
                    this.teleportSomewhere();
                }
            }

            Direction direction3 = this.getAttachFace();
            if (!this.canAttachOnBlockFace(blockPos, direction3)) {
                Direction direction4 = this.findAttachableFace(blockPos);
                if (direction4 != null) {
                    this.entityData.set(DATA_ATTACH_FACE_ID, direction4);
                } else {
                    this.teleportSomewhere();
                }
            }
        }

        float g = this.getRawPeekAmount() * 0.01F;
        this.currentPeekAmountO = this.currentPeekAmount;
        if (this.currentPeekAmount > g) {
            this.currentPeekAmount = Mth.clamp(this.currentPeekAmount - 0.05F, g, 1.0F);
        } else if (this.currentPeekAmount < g) {
            this.currentPeekAmount = Mth.clamp(this.currentPeekAmount + 0.05F, 0.0F, g);
        }

        if (blockPos != null) {
            if (this.level.isClientSide) {
                if (this.clientSideTeleportInterpolation > 0 && this.oldAttachPosition != null) {
                    this.clientSideTeleportInterpolation--;
                } else {
                    this.oldAttachPosition = blockPos;
                }
            }

            this.setPosAndOldPos(blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ() + 0.5);
            double d = 0.5 - Mth.sin((0.5F + this.currentPeekAmount) * (float) Math.PI) * 0.5;
            double e = 0.5 - Mth.sin((0.5F + this.currentPeekAmountO) * (float) Math.PI) * 0.5;
            Direction direction5 = this.getAttachFace().getOpposite();
            this.setBoundingBox(
                new AABB(this.getX() - 0.5, this.getY(), this.getZ() - 0.5, this.getX() + 0.5, this.getY() + 1.0, this.getZ() + 0.5)
                    .expandTowards(direction5.getStepX() * d, direction5.getStepY() * d, direction5.getStepZ() * d)
            );
            double h = d - e;
            if (h > 0.0) {
                List<Entity> list = this.level.getEntities(this, this.getBoundingBox());
                if (!list.isEmpty()) {
                    for (Entity entity : list) {
                        if (!(entity instanceof Shulker) && !entity.noPhysics) {
                            entity.move(MoverType.SHULKER, new Vec3(h * direction5.getStepX(), h * direction5.getStepY(), h * direction5.getStepZ()));
                        }
                    }
                }
            }
        }
    }

    @Override
    public void move(MoverType type, Vec3 pos) {
        if (type == MoverType.SHULKER_BOX) {
            this.teleportSomewhere();
        } else {
            super.move(type, pos);
        }
    }

    /**
     * Sets the x,y,z of the entity from the given parameters. Also seems to set up a bounding box.
     */
    @Override
    public void setPos(double x, double y, double z) {
        super.setPos(x, y, z);
        if (this.entityData != null && this.tickCount != 0) {
            Optional<BlockPos> optional = this.entityData.get(DATA_ATTACH_POS_ID);
            Optional<BlockPos> optional2 = Optional.of(new BlockPos(x, y, z));
            if (!optional2.equals(optional)) {
                this.entityData.set(DATA_ATTACH_POS_ID, optional2);
                this.entityData.set(DATA_PEEK_ID, (byte)0);
                this.hasImpulse = true;
            }
        }
    }

    @Nullable
    protected Direction findAttachableFace(BlockPos pos) {
        for (Direction direction : Direction.values()) {
            if (this.canAttachOnBlockFace(pos, direction)) {
                return direction;
            }
        }

        return null;
    }

    private boolean canAttachOnBlockFace(BlockPos pos, Direction direction) {
        return this.level.loadedAndEntityCanStandOnFace(pos.relative(direction), this, direction.getOpposite())
            && this.level.noCollision(this, ShulkerSharedHelper.openBoundingBox(pos, direction.getOpposite()));
    }

    protected boolean teleportSomewhere() {
        if (!this.isNoAi() && this.isAlive()) {
            BlockPos blockPos = this.blockPosition();

            for (int i = 0; i < 5; i++) {
                BlockPos blockPos2 = blockPos.offset(8 - this.random.nextInt(17), 8 - this.random.nextInt(17), 8 - this.random.nextInt(17));
                if (blockPos2.getY() > 0
                    && this.level.isEmptyBlock(blockPos2)
                    && this.level.getWorldBorder().isWithinBounds(blockPos2)
                    && this.level.noCollision(this, new AABB(blockPos2))) {
                    Direction direction = this.findAttachableFace(blockPos2);
                    if (direction != null) {
                        this.entityData.set(DATA_ATTACH_FACE_ID, direction);
                        this.playSound(SoundEvents.SHULKER_TELEPORT, 1.0F, 1.0F);
                        this.entityData.set(DATA_ATTACH_POS_ID, Optional.of(blockPos2));
                        this.entityData.set(DATA_PEEK_ID, (byte)0);
                        this.setTarget(null);
                        return true;
                    }
                }
            }

            return false;
        } else {
            return true;
        }
    }

    /**
     * Called every tick so the entity can update its state as required. For example, zombies and skeletons use this to react to sunlight and start to burn.
     */
    @Override
    public void aiStep() {
        super.aiStep();
        this.setDeltaMovement(Vec3.ZERO);
        if (!this.isNoAi()) {
            this.yBodyRotO = 0.0F;
            this.yBodyRot = 0.0F;
        }
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        if (DATA_ATTACH_POS_ID.equals(key) && this.level.isClientSide && !this.isPassenger()) {
            BlockPos blockPos = this.getAttachPosition();
            if (blockPos != null) {
                if (this.oldAttachPosition == null) {
                    this.oldAttachPosition = blockPos;
                } else {
                    this.clientSideTeleportInterpolation = 6;
                }

                this.setPosAndOldPos(blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ() + 0.5);
            }
        }

        super.onSyncedDataUpdated(key);
    }

    /**
     * Sets a target for the client to interpolate towards over the next few ticks
     */
    @Environment(EnvType.CLIENT)
    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int posRotationIncrements, boolean teleport) {
        this.lerpSteps = 0;
    }

    /**
     * Called when the entity is attacked.
     */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isClosed()) {
            Entity entity = source.getDirectEntity();
            if (entity instanceof AbstractArrow) {
                return false;
            }
        }

        if (super.hurt(source, amount)) {
            if (this.getHealth() < this.getMaxHealth() * 0.5 && this.random.nextInt(4) == 0) {
                this.teleportSomewhere();
            }

            return true;
        } else {
            return false;
        }
    }

    private boolean isClosed() {
        return this.getRawPeekAmount() == 0;
    }

    @Override
    public boolean canBeCollidedWith() {
        return this.isAlive();
    }

    public Direction getAttachFace() {
        return this.entityData.get(DATA_ATTACH_FACE_ID);
    }

    @Nullable
    public BlockPos getAttachPosition() {
        return this.entityData.get(DATA_ATTACH_POS_ID).orElse(null);
    }

    public void setAttachPosition(@Nullable BlockPos pos) {
        this.entityData.set(DATA_ATTACH_POS_ID, Optional.ofNullable(pos));
    }

    public int getRawPeekAmount() {
        return this.entityData.get(DATA_PEEK_ID);
    }

    /**
     * Applies or removes armor modifier
     */
    public void setRawPeekAmount(int peekAmount) {
        if (!this.level.isClientSide) {
            this.getAttribute(Attributes.ARMOR).removeModifier(COVERED_ARMOR_MODIFIER);
            if (peekAmount == 0) {
                this.getAttribute(Attributes.ARMOR).addPermanentModifier(COVERED_ARMOR_MODIFIER);
                this.playSound(SoundEvents.SHULKER_CLOSE, 1.0F, 1.0F);
            } else {
                this.playSound(SoundEvents.SHULKER_OPEN, 1.0F, 1.0F);
            }
        }

        this.entityData.set(DATA_PEEK_ID, (byte)peekAmount);
    }

    @Environment(EnvType.CLIENT)
    public float getClientPeekAmount(float partialTick) {
        return Mth.lerp(partialTick, this.currentPeekAmountO, this.currentPeekAmount);
    }

    @Environment(EnvType.CLIENT)
    public int getClientSideTeleportInterpolation() {
        return this.clientSideTeleportInterpolation;
    }

    @Environment(EnvType.CLIENT)
    public BlockPos getOldAttachPosition() {
        return this.oldAttachPosition;
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions size) {
        return 0.5F;
    }

    /**
     * The speed it takes to move the entityliving's rotationPitch through the faceEntity method. This is only currently use in wolves.
     */
    @Override
    public int getMaxHeadXRot() {
        return 180;
    }

    @Override
    public int getMaxHeadYRot() {
        return 180;
    }

    /**
     * Applies a velocity to the entities, to push them away from eachother.
     */
    @Override
    public void push(Entity entity) {
    }

    @Override
    public float getPickRadius() {
        return 0.0F;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasValidInterpolationPositions() {
        return this.oldAttachPosition != null && this.getAttachPosition() != null;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public DyeColor getColor() {
        Byte byte_ = this.entityData.get(DATA_COLOR_ID);
        return byte_ != 16 && byte_ <= 15 ? DyeColor.byId(byte_) : null;
    }

    class ShulkerAttackGoal extends Goal {
        private int attackTime;

        public ShulkerAttackGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        /**
         * Returns whether execution should begin. You can also read and cache any state necessary for execution in this method as well.
         */
        @Override
        public boolean canUse() {
            LivingEntity livingEntity = Shulker.this.getTarget();
            return livingEntity != null && livingEntity.isAlive() ? Shulker.this.level.getDifficulty() != Difficulty.PEACEFUL : false;
        }

        /**
         * Execute a one shot task or start executing a continuous task
         */
        @Override
        public void start() {
            this.attackTime = 20;
            Shulker.this.setRawPeekAmount(100);
        }

        /**
         * Reset the task's internal state. Called when this task is interrupted by another one
         */
        @Override
        public void stop() {
            Shulker.this.setRawPeekAmount(0);
        }

        /**
         * Keep ticking a continuous task that has already been started
         */
        @Override
        public void tick() {
            if (Shulker.this.level.getDifficulty() != Difficulty.PEACEFUL) {
                this.attackTime--;
                LivingEntity livingEntity = Shulker.this.getTarget();
                Shulker.this.getLookControl().setLookAt(livingEntity, 180.0F, 180.0F);
                double d = Shulker.this.distanceToSqr(livingEntity);
                if (d < 400.0) {
                    if (this.attackTime <= 0) {
                        this.attackTime = 20 + Shulker.this.random.nextInt(10) * 20 / 2;
                        Shulker.this.level
                            .addFreshEntity(new ShulkerBullet(Shulker.this.level, Shulker.this, livingEntity, Shulker.this.getAttachFace().getAxis()));
                        Shulker.this.playSound(
                            SoundEvents.SHULKER_SHOOT, 2.0F, (Shulker.this.random.nextFloat() - Shulker.this.random.nextFloat()) * 0.2F + 1.0F
                        );
                    }
                } else {
                    Shulker.this.setTarget(null);
                }

                super.tick();
            }
        }
    }

    class ShulkerBodyRotationControl extends BodyRotationControl {
        public ShulkerBodyRotationControl(Mob mob) {
            super(mob);
        }

        /**
         * Update the Head and Body rendenring angles
         */
        @Override
        public void clientTick() {
        }
    }

    static class ShulkerDefenseAttackGoal extends NearestAttackableTargetGoal<LivingEntity> {
        public ShulkerDefenseAttackGoal(Shulker shulker) {
            super(shulker, LivingEntity.class, 10, true, false, entity -> entity instanceof Enemy);
        }

        /**
         * Returns whether execution should begin. You can also read and cache any state necessary for execution in this method as well.
         */
        @Override
        public boolean canUse() {
            return this.mob.getTeam() == null ? false : super.canUse();
        }

        @Override
        protected AABB getTargetSearchArea(double targetDistance) {
            Direction direction = ((Shulker)this.mob).getAttachFace();
            if (direction.getAxis() == Direction.Axis.X) {
                return this.mob.getBoundingBox().inflate(4.0, targetDistance, targetDistance);
            } else {
                return direction.getAxis() == Direction.Axis.Z
                    ? this.mob.getBoundingBox().inflate(targetDistance, targetDistance, 4.0)
                    : this.mob.getBoundingBox().inflate(targetDistance, 4.0, targetDistance);
            }
        }
    }

    class ShulkerNearestAttackGoal extends NearestAttackableTargetGoal<Player> {
        public ShulkerNearestAttackGoal(Shulker shulker) {
            super(shulker, Player.class, true);
        }

        /**
         * Returns whether execution should begin. You can also read and cache any state necessary for execution in this method as well.
         */
        @Override
        public boolean canUse() {
            return Shulker.this.level.getDifficulty() == Difficulty.PEACEFUL ? false : super.canUse();
        }

        @Override
        protected AABB getTargetSearchArea(double targetDistance) {
            Direction direction = ((Shulker)this.mob).getAttachFace();
            if (direction.getAxis() == Direction.Axis.X) {
                return this.mob.getBoundingBox().inflate(4.0, targetDistance, targetDistance);
            } else {
                return direction.getAxis() == Direction.Axis.Z
                    ? this.mob.getBoundingBox().inflate(targetDistance, targetDistance, 4.0)
                    : this.mob.getBoundingBox().inflate(targetDistance, 4.0, targetDistance);
            }
        }
    }

    class ShulkerPeekGoal extends Goal {
        private int peekTime;

        private ShulkerPeekGoal() {
        }

        /**
         * Returns whether execution should begin. You can also read and cache any state necessary for execution in this method as well.
         */
        @Override
        public boolean canUse() {
            return Shulker.this.getTarget() == null && Shulker.this.random.nextInt(40) == 0;
        }

        /**
         * Returns whether an in-progress EntityAIBase should continue executing
         */
        @Override
        public boolean canContinueToUse() {
            return Shulker.this.getTarget() == null && this.peekTime > 0;
        }

        /**
         * Execute a one shot task or start executing a continuous task
         */
        @Override
        public void start() {
            this.peekTime = 20 * (1 + Shulker.this.random.nextInt(3));
            Shulker.this.setRawPeekAmount(30);
        }

        /**
         * Reset the task's internal state. Called when this task is interrupted by another one
         */
        @Override
        public void stop() {
            if (Shulker.this.getTarget() == null) {
                Shulker.this.setRawPeekAmount(0);
            }
        }

        /**
         * Keep ticking a continuous task that has already been started
         */
        @Override
        public void tick() {
            this.peekTime--;
        }
    }
}

