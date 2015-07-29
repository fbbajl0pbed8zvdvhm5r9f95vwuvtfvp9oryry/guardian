package net.minecraft.entity.decoration;

import net.minecraft.block.Block;
import net.minecraft.block.DiodeBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.apache.commons.lang3.Validate;

public abstract class DecorationEntity extends Entity {
    private int ticksSinceValidation;
    protected BlockPos pos;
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
        this.lastYaw = this.yaw = this.dir.getIdHorizontal() * 90;
        this.updateShape();
    }

    private void updateShape() {
        if (this.dir != null) {
            double d = this.pos.getX() + 0.5;
            double e = this.pos.getY() + 0.5;
            double f = this.pos.getZ() + 0.5;
            double g = 0.46875;
            double h = this.getPositionOffset(this.getWidth());
            double i = this.getPositionOffset(this.getHeight());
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

    private double getPositionOffset(int i) {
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
        if (!this.world.getCollisions(this, this.getShape()).isEmpty()) {
            return false;
        }

        int i = Math.max(1, this.getWidth() / 16);
        int j = Math.max(1, this.getHeight() / 16);
        BlockPos blockPos = this.pos.offset(this.dir.getOpposite());
        Direction direction = this.dir.counterClockwiseY();

        for (int k = 0; k < i; k++) {
            for (int l = 0; l < j; l++) {
                BlockPos blockPos2 = blockPos.offset(direction, k).up(l);
                Block block = this.world.getBlockState(blockPos2).getBlock();
                if (!block.getMaterial().isSolid() && !DiodeBlock.isDiode(block)) {
                    return false;
                }
            }
        }

        for (Entity entity : this.world.getEntities(this, this.getShape())) {
            if (entity instanceof DecorationEntity) {
                return false;
            }
        }

        return true;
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
        nbtCompound.putInt("TileX", this.getBlockPos().getX());
        nbtCompound.putInt("TileY", this.getBlockPos().getY());
        nbtCompound.putInt("TileZ", this.getBlockPos().getZ());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        this.pos = new BlockPos(nbtCompound.getInt("TileX"), nbtCompound.getInt("TileY"), nbtCompound.getInt("TileZ"));
        Direction direction;
        if (nbtCompound.contains("Direction", 99)) {
            direction = Direction.byIdHorizontal(nbtCompound.getByte("Direction"));
            this.pos = this.pos.offset(direction);
        } else if (nbtCompound.contains("Facing", 99)) {
            direction = Direction.byIdHorizontal(nbtCompound.getByte("Facing"));
        } else {
            direction = Direction.byIdHorizontal(nbtCompound.getByte("Dir"));
        }

        this.setDirection(direction);
    }

    public abstract int getWidth();

    public abstract int getHeight();

    public abstract void onAttack(Entity entity);

    @Override
    protected boolean shouldSetPositionOnLoad() {
        return false;
    }

    @Override
    public void setPosition(double d, double e, double f) {
        this.x = d;
        this.y = e;
        this.z = f;
        BlockPos blockPos = this.pos;
        this.pos = new BlockPos(d, e, f);
        if (!this.pos.equals(blockPos)) {
            this.updateShape();
            this.velocityDirty = true;
        }
    }

    public BlockPos getBlockPos() {
        return this.pos;
    }

    @Override
    public float rotate(Block.Rotation rotation) {
        if (this.dir.getAxis() != Direction.Axis.Y) {
            switch (rotation) {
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

        return super.rotate(rotation);
    }

    @Override
    public float mirror(Block.Mirror mirror) {
        return this.rotate(mirror.rotation(this.dir));
    }
}

