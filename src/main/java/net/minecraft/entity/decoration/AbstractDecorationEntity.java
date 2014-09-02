package net.minecraft.entity.decoration;

import net.minecraft.class_2558;
import net.minecraft.block.AbstractRedstoneGateBlock;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.apache.commons.lang3.Validate;

public abstract class AbstractDecorationEntity extends Entity {
    private int obstructionCheckCounter;
    protected BlockPos pos;
    public Direction direction;

    public AbstractDecorationEntity(World var1) {
        super(var1);
        this.setBounds(0.5F, 0.5F);
    }

    public AbstractDecorationEntity(World var1, BlockPos var2) {
        this(var1);
        this.pos = var2;
    }

    @Override
    protected void initDataTracker() {
    }

    protected void setDirection(Direction var1) {
        Validate.notNull(var1);
        Validate.isTrue(var1.method_10538().method_10546());
        this.direction = var1;
        this.prevYaw = this.yaw = this.direction.getHorizontal() * 90;
        this.updateAttachmentPosition();
    }

    private void updateAttachmentPosition() {
        if (this.direction != null) {
            double var1 = this.pos.getX() + 0.5;
            double var3 = this.pos.getY() + 0.5;
            double var5 = this.pos.getZ() + 0.5;
            double var7 = 0.46875;
            double var9 = this.method_11146(this.getWidth());
            double var11 = this.method_11146(this.getHeight());
            var1 -= this.direction.getOffsetX() * 0.46875;
            var5 -= this.direction.getOffsetZ() * 0.46875;
            var3 += var11;
            Direction var13 = this.direction.rotateYCounterclockwise();
            var1 += var9 * var13.getOffsetX();
            var5 += var9 * var13.getOffsetZ();
            this.x = var1;
            this.y = var3;
            this.z = var5;
            double var14 = this.getWidth();
            double var16 = this.getHeight();
            double var18 = this.getWidth();
            if (this.direction.method_10538() == class_2558.Z) {
                var18 = 1.0;
            } else {
                var14 = 1.0;
            }

            var14 /= 32.0;
            var16 /= 32.0;
            var18 /= 32.0;
            this.setBoundingBox(new Box(var1 - var14, var3 - var16, var5 - var18, var1 + var14, var3 + var16, var5 + var18));
        }
    }

    private double method_11146(int var1) {
        return var1 % 32 == 0 ? 0.5 : 0.0;
    }

    @Override
    public void tick() {
        this.prevX = this.x;
        this.prevY = this.y;
        this.prevZ = this.z;
        if (this.obstructionCheckCounter++ == 100 && !this.world.isClient) {
            this.obstructionCheckCounter = 0;
            if (!this.removed && !this.isPosValid()) {
                this.remove();
                this.onBreak(null);
            }
        }
    }

    public boolean isPosValid() {
        if (!this.world.doesBoxCollide(this, this.getBoundingBox()).isEmpty()) {
            return false;
        }

        int var1 = Math.max(1, this.getWidth() / 16);
        int var2 = Math.max(1, this.getHeight() / 16);
        BlockPos var3 = this.pos.offset(this.direction.getOpposite());
        Direction var4 = this.direction.rotateYCounterclockwise();

        for (int var5 = 0; var5 < var1; var5++) {
            for (int var6 = 0; var6 < var2; var6++) {
                BlockPos var7 = var3.offset(var4, var5).up(var6);
                Block var8 = this.world.getBlockState(var7).getBlock();
                if (!var8.getMaterial().isSolid() && !AbstractRedstoneGateBlock.isRedstoneGate(var8)) {
                    return false;
                }
            }
        }

        for (Entity var11 : this.world.getEntitiesIn(this, this.getBoundingBox())) {
            if (var11 instanceof AbstractDecorationEntity) {
                return false;
            }
        }

        return true;
    }

    @Override
    public boolean collides() {
        return true;
    }

    @Override
    public boolean handleAttack(Entity var1) {
        return var1 instanceof PlayerEntity ? this.damage(DamageSource.player((PlayerEntity)var1), 0.0F) : false;
    }

    @Override
    public Direction getHorizontalDirection() {
        return this.direction;
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        if (this.isInvulnerableTo(var1)) {
            return false;
        }

        if (!this.removed && !this.world.isClient) {
            this.remove();
            this.scheduleVelocityUpdate();
            this.onBreak(var1.getAttacker());
        }

        return true;
    }

    @Override
    public void move(double var1, double var3, double var5) {
        if (!this.world.isClient && !this.removed && var1 * var1 + var3 * var3 + var5 * var5 > 0.0) {
            this.remove();
            this.onBreak(null);
        }
    }

    @Override
    public void addVelocity(double var1, double var3, double var5) {
        if (!this.world.isClient && !this.removed && var1 * var1 + var3 * var3 + var5 * var5 > 0.0) {
            this.remove();
            this.onBreak(null);
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        var1.putByte("Facing", (byte)this.direction.getHorizontal());
        var1.putInt("TileX", this.getTilePos().getX());
        var1.putInt("TileY", this.getTilePos().getY());
        var1.putInt("TileZ", this.getTilePos().getZ());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        this.pos = new BlockPos(var1.getInt("TileX"), var1.getInt("TileY"), var1.getInt("TileZ"));
        Direction var2;
        if (var1.contains("Direction", 99)) {
            var2 = Direction.fromHorizontal(var1.getByte("Direction"));
            this.pos = this.pos.offset(var2);
        } else if (var1.contains("Facing", 99)) {
            var2 = Direction.fromHorizontal(var1.getByte("Facing"));
        } else {
            var2 = Direction.fromHorizontal(var1.getByte("Dir"));
        }

        this.setDirection(var2);
    }

    public abstract int getWidth();

    public abstract int getHeight();

    public abstract void onBreak(Entity entity);

    @Override
    protected boolean shouldSetPositionOnLoad() {
        return false;
    }

    @Override
    public void updatePosition(double var1, double var3, double var5) {
        this.x = var1;
        this.y = var3;
        this.z = var5;
        BlockPos var7 = this.pos;
        this.pos = new BlockPos(var1, var3, var5);
        if (!this.pos.equals(var7)) {
            this.updateAttachmentPosition();
            this.velocityDirty = true;
        }
    }

    public BlockPos getTilePos() {
        return this.pos;
    }
}

