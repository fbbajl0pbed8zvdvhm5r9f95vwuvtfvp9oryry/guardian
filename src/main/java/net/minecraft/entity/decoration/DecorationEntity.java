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
import net.minecraft.util.math.Direction__Axis;
import net.minecraft.world.World;
import org.apache.commons.lang3.Validate;

public abstract class DecorationEntity extends Entity {
    private int ticksSinceValidation;
    protected BlockPos pos;
    public Direction dir;

    public DecorationEntity(World var1) {
        super(var1);
        this.setSize(0.5F, 0.5F);
    }

    public DecorationEntity(World var1, BlockPos var2) {
        this(var1);
        this.pos = var2;
    }

    @Override
    protected void registerSyncedData() {
    }

    protected void setDirection(Direction var1) {
        Validate.notNull(var1);
        Validate.isTrue(var1.getAxis().isHorizontal());
        this.dir = var1;
        this.lastYaw = this.yaw = this.dir.getIdHorizontal() * 90;
        this.updateShape();
    }

    private void updateShape() {
        if (this.dir != null) {
            double var1 = this.pos.getX() + 0.5;
            double var3 = this.pos.getY() + 0.5;
            double var5 = this.pos.getZ() + 0.5;
            double var7 = 0.46875;
            double var9 = this.getPositionOffset(this.getWidth());
            double var11 = this.getPositionOffset(this.getHeight());
            var1 -= this.dir.getOffsetX() * 0.46875;
            var5 -= this.dir.getOffsetZ() * 0.46875;
            var3 += var11;
            Direction var13 = this.dir.counterClockwiseY();
            var1 += var9 * var13.getOffsetX();
            var5 += var9 * var13.getOffsetZ();
            this.x = var1;
            this.y = var3;
            this.z = var5;
            double var14 = this.getWidth();
            double var16 = this.getHeight();
            double var18 = this.getWidth();
            if (this.dir.getAxis() == Direction__Axis.Z) {
                var18 = 1.0;
            } else {
                var14 = 1.0;
            }

            var14 /= 32.0;
            var16 /= 32.0;
            var18 /= 32.0;
            this.setShape(new Box(var1 - var14, var3 - var16, var5 - var18, var1 + var14, var3 + var16, var5 + var18));
        }
    }

    private double getPositionOffset(int var1) {
        return var1 % 32 == 0 ? 0.5 : 0.0;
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

        int var1 = Math.max(1, this.getWidth() / 16);
        int var2 = Math.max(1, this.getHeight() / 16);
        BlockPos var3 = this.pos.offset(this.dir.getOpposite());
        Direction var4 = this.dir.counterClockwiseY();

        for (int var5 = 0; var5 < var1; var5++) {
            for (int var6 = 0; var6 < var2; var6++) {
                BlockPos var7 = var3.offset(var4, var5).up(var6);
                Block var8 = this.world.getBlockState(var7).getBlock();
                if (!var8.getMaterial().isSolid() && !DiodeBlock.isDiode(var8)) {
                    return false;
                }
            }
        }

        for (Entity var11 : this.world.getEntities(this, this.getShape())) {
            if (var11 instanceof DecorationEntity) {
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
    public boolean onPunched(Entity var1) {
        return var1 instanceof PlayerEntity ? this.takeDamage(DamageSource.player((PlayerEntity)var1), 0.0F) : false;
    }

    @Override
    public Direction getHorizontalFacing() {
        return this.dir;
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.isInvulnerable(var1)) {
            return false;
        }

        if (!this.removed && !this.world.isClient) {
            this.remove();
            this.markDamaged();
            this.onAttack(var1.getAttacker());
        }

        return true;
    }

    @Override
    public void move(double var1, double var3, double var5) {
        if (!this.world.isClient && !this.removed && var1 * var1 + var3 * var3 + var5 * var5 > 0.0) {
            this.remove();
            this.onAttack(null);
        }
    }

    @Override
    public void addVelocity(double var1, double var3, double var5) {
        if (!this.world.isClient && !this.removed && var1 * var1 + var3 * var3 + var5 * var5 > 0.0) {
            this.remove();
            this.onAttack(null);
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        var1.putByte("Facing", (byte)this.dir.getIdHorizontal());
        var1.putInt("TileX", this.getBlockPos().getX());
        var1.putInt("TileY", this.getBlockPos().getY());
        var1.putInt("TileZ", this.getBlockPos().getZ());
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        this.pos = new BlockPos(var1.getInt("TileX"), var1.getInt("TileY"), var1.getInt("TileZ"));
        Direction var2;
        if (var1.contains("Direction", 99)) {
            var2 = Direction.byIdHorizontal(var1.getByte("Direction"));
            this.pos = this.pos.offset(var2);
        } else if (var1.contains("Facing", 99)) {
            var2 = Direction.byIdHorizontal(var1.getByte("Facing"));
        } else {
            var2 = Direction.byIdHorizontal(var1.getByte("Dir"));
        }

        this.setDirection(var2);
    }

    public abstract int getWidth();

    public abstract int getHeight();

    public abstract void onAttack(Entity entity);

    @Override
    protected boolean shouldSetPositionOnLoad() {
        return false;
    }

    @Override
    public void setPosition(double var1, double var3, double var5) {
        this.x = var1;
        this.y = var3;
        this.z = var5;
        BlockPos var7 = this.pos;
        this.pos = new BlockPos(var1, var3, var5);
        if (!this.pos.equals(var7)) {
            this.updateShape();
            this.velocityDirty = true;
        }
    }

    public BlockPos getBlockPos() {
        return this.pos;
    }
}

