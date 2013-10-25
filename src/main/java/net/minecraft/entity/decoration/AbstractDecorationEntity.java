package net.minecraft.entity.decoration;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Axis;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public abstract class AbstractDecorationEntity extends Entity {
    private int obstructionCheckCounter;
    public int field_5328;
    public int field_5329;
    public int field_5330;
    public int field_5331;

    public AbstractDecorationEntity(World var1) {
        super(var1);
        this.heightOffset = 0.0F;
        this.setBounds(0.5F, 0.5F);
    }

    public AbstractDecorationEntity(World var1, int var2, int var3, int var4, int var5) {
        this(var1);
        this.field_5329 = var2;
        this.field_5330 = var3;
        this.field_5331 = var4;
    }

    @Override
    protected void initDataTracker() {
    }

    public void method_4460(int var1) {
        this.field_5328 = var1;
        this.prevYaw = this.yaw = var1 * 90;
        float var2 = this.getWidth();
        float var3 = this.getHeight();
        float var4 = this.getWidth();
        if (var1 != 2 && var1 != 0) {
            var2 = 0.5F;
        } else {
            var4 = 0.5F;
            this.yaw = this.prevYaw = Axis.OPPOSITE[var1] * 90;
        }

        var2 /= 32.0F;
        var3 /= 32.0F;
        var4 /= 32.0F;
        float var5 = this.field_5329 + 0.5F;
        float var6 = this.field_5330 + 0.5F;
        float var7 = this.field_5331 + 0.5F;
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
            var5 -= this.method_4464(this.getWidth());
        }

        if (var1 == 1) {
            var7 += this.method_4464(this.getWidth());
        }

        if (var1 == 0) {
            var5 += this.method_4464(this.getWidth());
        }

        if (var1 == 3) {
            var7 -= this.method_4464(this.getWidth());
        }

        var6 += this.method_4464(this.getHeight());
        this.updatePosition(var5, var6, var7);
        float var9 = -0.03125F;
        this.boundingBox.set(var5 - var2 - var9, var6 - var3 - var9, var7 - var4 - var9, var5 + var2 + var9, var6 + var3 + var9, var7 + var4 + var9);
    }

    private float method_4464(int var1) {
        if (var1 == 32) {
            return 0.5F;
        } else {
            return var1 == 64 ? 0.5F : 0.0F;
        }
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
        if (!this.world.doesBoxCollide(this, this.boundingBox).isEmpty()) {
            return false;
        }

        int var1 = Math.max(1, this.getWidth() / 16);
        int var2 = Math.max(1, this.getHeight() / 16);
        int var3 = this.field_5329;
        int var4 = this.field_5330;
        int var5 = this.field_5331;
        if (this.field_5328 == 2) {
            var3 = MathHelper.floor(this.x - this.getWidth() / 32.0F);
        }

        if (this.field_5328 == 1) {
            var5 = MathHelper.floor(this.z - this.getWidth() / 32.0F);
        }

        if (this.field_5328 == 0) {
            var3 = MathHelper.floor(this.x - this.getWidth() / 32.0F);
        }

        if (this.field_5328 == 3) {
            var5 = MathHelper.floor(this.z - this.getWidth() / 32.0F);
        }

        var4 = MathHelper.floor(this.y - this.getHeight() / 32.0F);

        for (int var6 = 0; var6 < var1; var6++) {
            for (int var7 = 0; var7 < var2; var7++) {
                Material var8;
                if (this.field_5328 != 2 && this.field_5328 != 0) {
                    var8 = this.world.getBlock(this.field_5329, var4 + var7, var5 + var6).getMaterial();
                } else {
                    var8 = this.world.getBlock(var3 + var6, var4 + var7, this.field_5331).getMaterial();
                }

                if (!var8.isSolid()) {
                    return false;
                }
            }
        }

        for (Entity var12 : this.world.getEntitiesIn(this, this.boundingBox)) {
            if (var12 instanceof AbstractDecorationEntity) {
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
    public void method_8364(int var1) {
        this.world.method_6406();
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        if (this.method_4447()) {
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
        var1.putByte("Direction", (byte)this.field_5328);
        var1.putInt("TileX", this.field_5329);
        var1.putInt("TileY", this.field_5330);
        var1.putInt("TileZ", this.field_5331);
        switch (this.field_5328) {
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
    public void readCustomDataFromNbt(NbtCompound var1) {
        if (var1.contains("Direction", 99)) {
            this.field_5328 = var1.getByte("Direction");
        } else {
            switch (var1.getByte("Dir")) {
                case 0:
                    this.field_5328 = 2;
                    break;
                case 1:
                    this.field_5328 = 1;
                    break;
                case 2:
                    this.field_5328 = 0;
                    break;
                case 3:
                    this.field_5328 = 3;
            }
        }

        this.field_5329 = var1.getInt("TileX");
        this.field_5330 = var1.getInt("TileY");
        this.field_5331 = var1.getInt("TileZ");
        this.method_4460(this.field_5328);
    }

    public abstract int getWidth();

    public abstract int getHeight();

    public abstract void onBreak(Entity entity);

    @Override
    protected boolean shouldSetPositionOnLoad() {
        return false;
    }
}

