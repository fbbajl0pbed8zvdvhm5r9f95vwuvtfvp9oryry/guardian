package net.minecraft.entity.decoration;

import com.google.common.base.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.BlockMirror;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.apache.commons.lang3.Validate;

public abstract class DecorationEntity extends Entity {
    private static final Predicate<Entity> HANGING_ENTITY = new Predicate<Entity>() {
        public boolean apply(@Nullable Entity entity) {
            return entity instanceof DecorationEntity;
        }
    };
    private int ticksSinceValidation;
    protected BlockPos pos;
    @Nullable
    public Direction dir;

    public DecorationEntity(World world) {
        super(world);
        this.setSize(0.5F, 0.5F);
    }

    public DecorationEntity(World world, BlockPos blockPos) {
        this(world);
        this.pos = blockPos;
    }

    @Override
    protected void registerSyncedData() {
    }

    protected void setDirection(Direction direction) {
        Validate.notNull(direction);
        Validate.isTrue(direction.getAxis().isHorizontal());
        this.dir = direction;
        this.yaw = this.dir.getIdHorizontal() * 90;
        this.lastYaw = this.yaw;
        this.updateShape();
    }

    protected void updateShape() {
        if (this.dir != null) {
            Direction direction = this.dir.getOpposite();
            Direction direction2 = this.dir.counterClockwiseY();
            this.x = this.pos.getX() + 0.5 + direction.getOffsetX() * 0.5 - direction2.getOffsetX() * 0.5;
            this.y = this.pos.getY();
            this.z = this.pos.getZ() + 0.5 + direction.getOffsetZ() * 0.5 - direction2.getOffsetZ() * 0.5;
            double d = 0.0625;
            double e = this.getHeight() / 16.0;
            double f = this.getWidth() / 16.0 * direction2.getOffsetX() + this.dir.getOffsetX() * 0.0625;
            double g = this.getWidth() / 16.0 * direction2.getOffsetZ() + this.dir.getOffsetZ() * 0.0625;
            this.setShape(new Box(this.x, this.y, this.z, this.x + f, this.y + e, this.z + g));
        }
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.ticksSinceValidation++ == 100 && !this.world.isClient) {
            this.ticksSinceValidation = 0;
            if (!this.removed && !this.canSurvive()) {
                this.remove();
                this.onAttack(null);
            }
        }
    }

    public boolean canSurvive() {
        if (!this.world.getCollisions(this, this.getShape()).isEmpty()) {
            return false;
        }

        int i = Math.max(1, this.getWidth() / 16);
        int j = Math.max(1, this.getHeight() / 16);
        BlockPos blockPos = this.pos.offset(this.dir.getOpposite());
        Direction direction = this.dir.counterClockwiseY();
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int k = 0; k < i; k++) {
            for (int l = 0; l < j; l++) {
                mutable.set(blockPos).move(direction, k).move(Direction.UP, l);
                BlockState blockState = this.world.getBlockState(mutable);
                if (!blockState.getMaterial().isSolid()) {
                    return false;
                }
            }
        }

        return this.world.getEntities(this, this.getShape(), HANGING_ENTITY).isEmpty();
    }

    @Override
    public boolean hasCollision() {
        return true;
    }

    @Override
    public boolean onPunched(Entity entity) {
        return entity instanceof PlayerEntity ? this.takeDamage(DamageSource.player((PlayerEntity)entity), 0.0F) : false;
    }

    @Override
    public Direction getHorizontalFacing() {
        return this.dir;
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.isInvulnerable(damageSource)) {
            return false;
        }

        if (!this.removed && !this.world.isClient) {
            this.remove();
            this.markDamaged();
            this.onAttack(damageSource.getAttacker());
        }

        return true;
    }

    @Override
    public void move(double d, double e, double f) {
        if (!this.world.isClient && !this.removed && d * d + e * e + f * f > 0.0) {
            this.remove();
            this.onAttack(null);
        }
    }

    @Override
    public void addVelocity(double d, double e, double f) {
        if (!this.world.isClient && !this.removed && d * d + e * e + f * f > 0.0) {
            this.remove();
            this.onAttack(null);
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        nbtCompound.putByte("Facing", (byte)this.dir.getIdHorizontal());
        BlockPos blockPos = this.getBlockPos();
        nbtCompound.putInt("TileX", blockPos.getX());
        nbtCompound.putInt("TileY", blockPos.getY());
        nbtCompound.putInt("TileZ", blockPos.getZ());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        this.pos = new BlockPos(nbtCompound.getInt("TileX"), nbtCompound.getInt("TileY"), nbtCompound.getInt("TileZ"));
        this.setDirection(Direction.byIdHorizontal(nbtCompound.getByte("Facing")));
    }

    public abstract int getWidth();

    public abstract int getHeight();

    public abstract void onAttack(@Nullable Entity entity);

    public abstract void playPlacementSound();

    @Override
    public ItemEntity dropItem(ItemStack itemStack, float f) {
        ItemEntity itemEntity = new ItemEntity(
            this.world, this.x + this.dir.getOffsetX() * 0.15F, this.y + f, this.z + this.dir.getOffsetZ() * 0.15F, itemStack
        );
        itemEntity.setDefaultPickUpDelay();
        this.world.addEntity(itemEntity);
        return itemEntity;
    }

    @Override
    protected boolean shouldSetPositionOnLoad() {
        return false;
    }

    @Override
    public void setPosition(double d, double e, double f) {
        this.pos = new BlockPos(d, e, f);
        this.updateShape();
        this.velocityDirty = true;
    }

    public BlockPos getBlockPos() {
        return this.pos;
    }

    @Override
    public float rotate(BlockRotation blockRotation) {
        if (this.dir != null && this.dir.getAxis() != Direction.Axis.Y) {
            switch (blockRotation) {
                case CLOCKWISE_180:
                    this.dir = this.dir.getOpposite();
                    break;
                case COUNTERCLOCKWISE_90:
                    this.dir = this.dir.counterClockwiseY();
                    break;
                case CLOCKWISE_90:
                    this.dir = this.dir.clockwiseY();
            }
        }

        float f = MathHelper.wrapDegrees(this.yaw);
        switch (blockRotation) {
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

    @Override
    public float mirror(BlockMirror blockMirror) {
        return this.rotate(blockMirror.rotation(this.dir));
    }

    @Override
    public void struckByLightning(LightningBoltEntity lightningBoltEntity) {
    }
}

