package net.minecraft.world.entity.decoration;

import com.mojang.logging.LogUtils;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.Validate;
import org.slf4j.Logger;

public abstract class HangingEntity extends Entity {
    private static final Logger LOGGER = LogUtils.getLogger();
    protected static final Predicate<Entity> HANGING_ENTITY = entity -> entity instanceof HangingEntity;
    private int checkInterval;
    protected BlockPos pos;
    /**
     * The direction the entity is facing
     */
    protected Direction direction = Direction.SOUTH;

    protected HangingEntity(EntityType<? extends HangingEntity> entityType, Level level) {
        super(entityType, level);
    }

    protected HangingEntity(EntityType<? extends HangingEntity> entityType, Level level, BlockPos pos) {
        this(entityType, level);
        this.pos = pos;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    /**
     * Updates facing and bounding box based on it
     */
    protected void setDirection(Direction facingDirection) {
        Validate.notNull(facingDirection);
        Validate.isTrue(facingDirection.getAxis().isHorizontal());
        this.direction = facingDirection;
        this.setYRot(this.direction.get2DDataValue() * 90);
        this.yRotO = this.getYRot();
        this.recalculateBoundingBox();
    }

    /**
     * Updates the entity bounding box based on current facing
     */
    protected void recalculateBoundingBox() {
        if (this.direction != null) {
            double d = this.pos.getX() + 0.5;
            double e = this.pos.getY() + 0.5;
            double f = this.pos.getZ() + 0.5;
            double g = 0.46875;
            double h = this.offs(this.getWidth());
            double i = this.offs(this.getHeight());
            d -= this.direction.getStepX() * 0.46875;
            f -= this.direction.getStepZ() * 0.46875;
            e += i;
            Direction direction = this.direction.getCounterClockWise();
            d += h * direction.getStepX();
            f += h * direction.getStepZ();
            this.setPosRaw(d, e, f);
            double j = this.getWidth();
            double k = this.getHeight();
            double l = this.getWidth();
            if (this.direction.getAxis() == Direction.Axis.Z) {
                l = 1.0;
            } else {
                j = 1.0;
            }

            j /= 32.0;
            k /= 32.0;
            l /= 32.0;
            this.setBoundingBox(new AABB(d - j, e - k, f - l, d + j, e + k, f + l));
        }
    }

    private double offs(int offset) {
        return offset % 32 == 0 ? 0.5 : 0.0;
    }

    /**
     * Called to update the entity's position/logic.
     */
    @Override
    public void tick() {
        if (!this.level().isClientSide) {
            this.checkBelowWorld();
            if (this.checkInterval++ == 100) {
                this.checkInterval = 0;
                if (!this.isRemoved() && !this.survives()) {
                    this.discard();
                    this.dropItem(null);
                }
            }
        }
    }

    /**
     * Checks to make sure the {@code HangingEntity} can be placed there.
     */
    public boolean survives() {
        if (!this.level().noCollision(this)) {
            return false;
        }

        int i = Math.max(1, this.getWidth() / 16);
        int j = Math.max(1, this.getHeight() / 16);
        BlockPos blockPos = this.pos.relative(this.direction.getOpposite());
        Direction direction = this.direction.getCounterClockWise();
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (int k = 0; k < i; k++) {
            for (int l = 0; l < j; l++) {
                int m = (i - 1) / -2;
                int n = (j - 1) / -2;
                mutableBlockPos.set(blockPos).move(direction, k + m).move(Direction.UP, l + n);
                BlockState blockState = this.level().getBlockState(mutableBlockPos);
                if (!blockState.isSolid() && !DiodeBlock.isDiode(blockState)) {
                    return false;
                }
            }
        }

        return this.level().getEntities(this, this.getBoundingBox(), HANGING_ENTITY).isEmpty();
    }

    /**
     * Returns {@code true} if other Entities should be prevented from moving through this Entity.
     */
    @Override
    public boolean isPickable() {
        return true;
    }

    /**
     * Called when a player attacks an entity. If this returns true the attack will not happen.
     */
    @Override
    public boolean skipAttackInteraction(Entity entity) {
        if (entity instanceof Player player) {
            return !this.level().mayInteract(player, this.pos) ? true : this.hurt(this.damageSources().playerAttack(player), 0.0F);
        } else {
            return false;
        }
    }

    /**
     * Gets the horizontal facing direction of this Entity.
     */
    @Override
    public Direction getDirection() {
        return this.direction;
    }

    /**
     * Called when the entity is attacked.
     */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source)) {
            return false;
        }

        if (!this.isRemoved() && !this.level().isClientSide) {
            this.kill();
            this.markHurt();
            this.dropItem(source.getEntity());
        }

        return true;
    }

    @Override
    public void move(MoverType type, Vec3 pos) {
        if (!this.level().isClientSide && !this.isRemoved() && pos.lengthSqr() > 0.0) {
            this.kill();
            this.dropItem(null);
        }
    }

    /**
     * Adds to the current velocity of the entity, and sets {@link #isAirBorne} to true.
     */
    @Override
    public void push(double x, double y, double z) {
        if (!this.level().isClientSide && !this.isRemoved() && x * x + y * y + z * z > 0.0) {
            this.kill();
            this.dropItem(null);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        BlockPos blockPos = this.getPos();
        compound.putInt("TileX", blockPos.getX());
        compound.putInt("TileY", blockPos.getY());
        compound.putInt("TileZ", blockPos.getZ());
    }

    /**
     * (abstract) Protected helper method to read subclass entity data from NBT.
     */
    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        BlockPos blockPos = new BlockPos(compound.getInt("TileX"), compound.getInt("TileY"), compound.getInt("TileZ"));
        if (!blockPos.closerThan(this.blockPosition(), 16.0)) {
            LOGGER.error("Hanging entity at invalid position: {}", blockPos);
        } else {
            this.pos = blockPos;
        }
    }

    public abstract int getWidth();

    public abstract int getHeight();

    /**
     * Called when this entity is broken. Entity parameter may be null.
     */
    public abstract void dropItem(@Nullable Entity brokenEntity);

    public abstract void playPlacementSound();

    /**
     * Drops an item at the position of the entity.
     */
    @Override
    public ItemEntity spawnAtLocation(ItemStack stack, float offsetY) {
        ItemEntity itemEntity = new ItemEntity(
            this.level(), this.getX() + this.direction.getStepX() * 0.15F, this.getY() + offsetY, this.getZ() + this.direction.getStepZ() * 0.15F, stack
        );
        itemEntity.setDefaultPickUpDelay();
        this.level().addFreshEntity(itemEntity);
        return itemEntity;
    }

    @Override
    protected boolean repositionEntityAfterLoad() {
        return false;
    }

    /**
     * Sets the x,y,z of the entity from the given parameters. Also seems to set up a bounding box.
     */
    @Override
    public void setPos(double x, double y, double z) {
        this.pos = BlockPos.containing(x, y, z);
        this.recalculateBoundingBox();
        this.hasImpulse = true;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    /**
     * Transforms the entity's current yaw with the given Rotation and returns it. This does not have a side-effect.
     */
    @Override
    public float rotate(Rotation transformRotation) {
        if (this.direction.getAxis() != Direction.Axis.Y) {
            switch (transformRotation) {
                case CLOCKWISE_180:
                    this.direction = this.direction.getOpposite();
                    break;
                case COUNTERCLOCKWISE_90:
                    this.direction = this.direction.getCounterClockWise();
                    break;
                case CLOCKWISE_90:
                    this.direction = this.direction.getClockWise();
            }
        }

        float f = Mth.wrapDegrees(this.getYRot());
        switch (transformRotation) {
            case CLOCKWISE_180:
                return f + 180.0F;
            case COUNTERCLOCKWISE_90:
                return f + 90.0F;
            case CLOCKWISE_90:
                return f + 270.0F;
            default:
                return f;
        }
    }

    /**
     * Transforms the entity's current yaw with the given Mirror and returns it. This does not have a side-effect.
     */
    @Override
    public float mirror(Mirror transformMirror) {
        return this.rotate(transformMirror.getRotation(this.direction));
    }

    @Override
    public void thunderHit(ServerLevel level, LightningBolt lightning) {
    }

    @Override
    public void refreshDimensions() {
    }
}

