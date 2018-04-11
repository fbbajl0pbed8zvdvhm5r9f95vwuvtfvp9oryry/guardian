package net.minecraft.entity.decoration;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.BlockMirror;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.DiodeBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.MoverType;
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
    protected static final Predicate<Entity> HANGING_ENTITY = new Predicate<Entity>() {
        public boolean test(@Nullable Entity entity) {
            return entity instanceof DecorationEntity;
        }
    };
    private int ticksSinceValidation;
    protected BlockPos pos;
    @Nullable
    public Direction dir;

    protected DecorationEntity(EntityType<?> entityType, World world) {
        super(entityType, world);
        this.setSize(0.5F, 0.5F);
    }

    protected DecorationEntity(EntityType<?> entityType, World world, BlockPos blockPos) {
        this(entityType, world);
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
            double d = this.pos.getX() + 0.5;
            double e = this.pos.getY() + 0.5;
            double f = this.pos.getZ() + 0.5;
            double g = 0.46875;
            double h = this.m_04281700(this.getWidth());
            double i = this.m_04281700(this.getHeight());
            d -= this.dir.getOffsetX() * 0.46875;
            f -= this.dir.getOffsetZ() * 0.46875;
            e += i;
            Direction direction = this.dir.counterClockwiseY();
            d += h * direction.getOffsetX();
            f += h * direction.getOffsetZ();
            this.x = d;
            this.y = e;
            this.z = f;
            double j = this.getWidth();
            double k = this.getHeight();
            double l = this.getWidth();
            if (this.dir.getAxis() == Direction.Axis.Z) {
                l = 1.0;
            } else {
                j = 1.0;
            }

            j /= 32.0;
            k /= 32.0;
            l /= 32.0;
            this.setShape(new Box(d - j, e - k, f - l, d + j, e + k, f + l));
        }
    }

    private double m_04281700(int i) {
        return i % 32 == 0 ? 0.5 : 0.0;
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
        if (!this.world.hasNoCollisions(this, this.getShape())) {
            return false;
        }

        int i = Math.max(1, this.getWidth() / 16);
        int j = Math.max(1, this.getHeight() / 16);
        BlockPos blockPos = this.pos.offset(this.dir.getOpposite());
        Direction direction = this.dir.counterClockwiseY();
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int k = 0; k < i; k++) {
            for (int l = 0; l < j; l++) {
                int m = (i - 1) / -2;
                int n = (j - 1) / -2;
                mutable.set(blockPos).move(direction, k + m).move(Direction.UP, l + n);
                BlockState blockState = this.world.getBlockState(mutable);
                if (!blockState.getMaterial().isSolid() && !DiodeBlock.isDiode(blockState)) {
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
    public void move(MoverType moverType, double d, double e, double f) {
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

