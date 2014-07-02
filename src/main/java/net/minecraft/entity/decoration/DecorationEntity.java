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
            float var1 = this.pos.getX() + 0.5F;
            float var2 = this.pos.getY() + 0.5F;
            float var3 = this.pos.getZ() + 0.5F;
            float var4 = 0.46875F;
            float var5 = this.getPositionOffset(this.getWidth());
            float var6 = this.getPositionOffset(this.getHeight());
            var1 -= this.dir.getOffsetX() * 0.46875F;
            var3 -= this.dir.getOffsetZ() * 0.46875F;
            var2 += var6;
            Direction var7 = this.dir.counterClockwiseY();
            var1 += var5 * var7.getOffsetX();
            var3 += var5 * var7.getOffsetZ();
            this.x = var1;
            this.y = var2;
            this.z = var3;
            float var8 = this.getWidth();
            float var9 = this.getHeight();
            float var10 = this.getWidth();
            if (this.dir.getAxis() == Direction__Axis.Z) {
                var10 = 1.0F;
            } else {
                var8 = 1.0F;
            }

            var8 /= 32.0F;
            var9 /= 32.0F;
            var10 /= 32.0F;
            this.setShape(new Box(var1 - var8, var2 - var9, var3 - var10, var1 + var8, var2 + var9, var3 + var10));
        }
    }

    private float getPositionOffset(int var1) {
        return var1 % 32 == 0 ? 0.5F : 0.0F;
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
    public void onDataValueChanged(int var1) {
        this.world.onEntityChanged();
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
        Direction var2 = null;
        this.pos = new BlockPos(var1.getInt("TileX"), var1.getInt("TileY"), var1.getInt("TileZ"));
        if (var1.contains("Direction", 99)) {
            var2 = Direction.byIdHorizontal(var1.getByte("Direction"));
            this.pos = this.pos.offset(var2);
        } else if (var1.contains("Facing", 99)) {
            var2 = Direction.byIdHorizontal(var1.getByte("Facing"));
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

