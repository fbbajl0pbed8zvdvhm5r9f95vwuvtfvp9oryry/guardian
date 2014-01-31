package net.minecraft.entity.decoration;

import net.minecraft.block.Block;
import net.minecraft.block.DiodeBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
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
        this.eyeHeight = 0.0F;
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
        float var2 = this.pos.getX() + 0.5F;
        float var3 = this.pos.getY() + 0.5F;
        float var4 = this.pos.getZ() + 0.5F;
        float var5 = 0.4375F;
        float var6 = this.getPositionOffset(this.getWidth());
        float var7 = this.getPositionOffset(this.getHeight());
        var2 -= var1.getOffsetX() * 0.4375F;
        var4 -= var1.getOffsetZ() * 0.4375F;
        var3 += var7;
        Direction var8 = var1.counterClockwiseY();
        var2 += var6 * var8.getOffsetX();
        var4 += var6 * var8.getOffsetZ();
        this.setPosition(var2, var3, var4);
        float var9 = -0.03125F;
        float var10 = this.getWidth();
        float var11 = this.getHeight();
        float var12 = this.getWidth();
        if (var1.getAxis() == Direction__Axis.Z) {
            var12 = 0.5F;
        } else {
            var10 = 0.5F;
        }

        var10 /= 32.0F;
        var11 /= 32.0F;
        var12 /= 32.0F;
        this.shape = new Box(var2 - var10 - var9, var3 - var11 - var9, var4 - var12 - var9, var2 + var10 + var9, var3 + var11 + var9, var4 + var12 + var9);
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

        if (!this.world.isClient) {
            ((ServerWorld)this.world).addParticle("townaura", this.shape.minX, this.shape.minY, this.shape.minZ, 0, 0.0, 0.0, 0.0, 1.0);
            ((ServerWorld)this.world).addParticle("townaura", this.shape.maxX, this.shape.maxY, this.shape.maxZ, 0, 0.0, 0.0, 0.0, 1.0);
        }
    }

    public boolean canSurvive() {
        if (!this.world.getCollisions(this, this.shape).isEmpty()) {
            return false;
        }

        int var1 = Math.max(1, this.getWidth() / 16);
        int var2 = Math.max(1, this.getHeight() / 16);
        BlockPos var3 = this.pos.offset(this.dir.getOpposite());
        Direction var4 = this.dir.counterClockwiseY();

        for (int var5 = 0; var5 < var1; var5++) {
            for (int var6 = 0; var6 < var2; var6++) {
                BlockPos var7 = var3.offset(var4, var5).up(var6);
                Block var8 = this.world.getBlock(var7);
                if (!var8.getMaterial().isSolid() && !DiodeBlock.isDiode(var8)) {
                    return false;
                }
            }
        }

        for (Entity var11 : this.world.getEntities(this, this.shape)) {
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

    public BlockPos getBlockPos() {
        return this.pos;
    }
}

