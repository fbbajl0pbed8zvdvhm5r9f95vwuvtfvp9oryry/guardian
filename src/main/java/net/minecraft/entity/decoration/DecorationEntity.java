package net.minecraft.entity.decoration;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Facings;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public abstract class DecorationEntity extends Entity {
    private int ticksSinceValidation;
    public int dir;
    public int blockX;
    public int blockY;
    public int blockZ;

    public DecorationEntity(World var1) {
        super(var1);
        this.eyeHeight = 0.0F;
        this.setSize(0.5F, 0.5F);
    }

    public DecorationEntity(World var1, int var2, int var3, int var4, int var5) {
        this(var1);
        this.blockX = var2;
        this.blockY = var3;
        this.blockZ = var4;
    }

    @Override
    protected void registerSyncedData() {
    }

    public void setDirection(int var1) {
        this.dir = var1;
        this.lastYaw = this.yaw = var1 * 90;
        float var2 = this.getWidth();
        float var3 = this.getHeight();
        float var4 = this.getWidth();
        if (var1 != 2 && var1 != 0) {
            var2 = 0.5F;
        } else {
            var4 = 0.5F;
            this.yaw = this.lastYaw = Facings.OPPOSITE[var1] * 90;
        }

        var2 /= 32.0F;
        var3 /= 32.0F;
        var4 /= 32.0F;
        float var5 = this.blockX + 0.5F;
        float var6 = this.blockY + 0.5F;
        float var7 = this.blockZ + 0.5F;
        float var8 = 0.5625F;
        if (var1 == 2) {
            var7 -= var8;
        }

        if (var1 == 1) {
            var5 -= var8;
        }

        if (var1 == 0) {
            var7 += var8;
        }

        if (var1 == 3) {
            var5 += var8;
        }

        if (var1 == 2) {
            var5 -= this.getPositionOffset(this.getWidth());
        }

        if (var1 == 1) {
            var7 += this.getPositionOffset(this.getWidth());
        }

        if (var1 == 0) {
            var5 += this.getPositionOffset(this.getWidth());
        }

        if (var1 == 3) {
            var7 -= this.getPositionOffset(this.getWidth());
        }

        var6 += this.getPositionOffset(this.getHeight());
        this.setPosition(var5, var6, var7);
        float var9 = -0.03125F;
        this.shape = new Box(var5 - var2 - var9, var6 - var3 - var9, var7 - var4 - var9, var5 + var2 + var9, var6 + var3 + var9, var7 + var4 + var9);
    }

    private float getPositionOffset(int var1) {
        if (var1 == 32) {
            return 0.5F;
        } else {
            return var1 == 64 ? 0.5F : 0.0F;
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
        if (!this.world.getCollisions(this, this.shape).isEmpty()) {
            return false;
        }

        int var1 = Math.max(1, this.getWidth() / 16);
        int var2 = Math.max(1, this.getHeight() / 16);
        int var3 = this.blockX;
        int var4 = this.blockY;
        int var5 = this.blockZ;
        if (this.dir == 2) {
            var3 = MathHelper.floor(this.x - this.getWidth() / 32.0F);
        }

        if (this.dir == 1) {
            var5 = MathHelper.floor(this.z - this.getWidth() / 32.0F);
        }

        if (this.dir == 0) {
            var3 = MathHelper.floor(this.x - this.getWidth() / 32.0F);
        }

        if (this.dir == 3) {
            var5 = MathHelper.floor(this.z - this.getWidth() / 32.0F);
        }

        var4 = MathHelper.floor(this.y - this.getHeight() / 32.0F);

        for (int var6 = 0; var6 < var1; var6++) {
            for (int var7 = 0; var7 < var2; var7++) {
                Material var8;
                if (this.dir != 2 && this.dir != 0) {
                    var8 = this.world.getBlock(new BlockPos(this.blockX, var4 + var7, var5 + var6)).getMaterial();
                } else {
                    var8 = this.world.getBlock(new BlockPos(var3 + var6, var4 + var7, this.blockZ)).getMaterial();
                }

                if (!var8.isSolid()) {
                    return false;
                }
            }
        }

        for (Entity var12 : this.world.getEntities(this, this.shape)) {
            if (var12 instanceof DecorationEntity) {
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
    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.isInvulnerable()) {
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
        var1.putByte("Direction", (byte)this.dir);
        var1.putInt("TileX", this.blockX);
        var1.putInt("TileY", this.blockY);
        var1.putInt("TileZ", this.blockZ);
        switch (this.dir) {
            case 0:
                var1.putByte("Dir", (byte)2);
                break;
            case 1:
                var1.putByte("Dir", (byte)1);
                break;
            case 2:
                var1.putByte("Dir", (byte)0);
                break;
            case 3:
                var1.putByte("Dir", (byte)3);
        }
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        if (var1.contains("Direction", 99)) {
            this.dir = var1.getByte("Direction");
        } else {
            switch (var1.getByte("Dir")) {
                case 0:
                    this.dir = 2;
                    break;
                case 1:
                    this.dir = 1;
                    break;
                case 2:
                    this.dir = 0;
                    break;
                case 3:
                    this.dir = 3;
            }
        }

        this.blockX = var1.getInt("TileX");
        this.blockY = var1.getInt("TileY");
        this.blockZ = var1.getInt("TileZ");
        this.setDirection(this.dir);
    }

    public abstract int getWidth();

    public abstract int getHeight();

    public abstract void onAttack(Entity entity);

    @Override
    protected boolean shouldSetPositionOnLoad() {
        return false;
    }
}

