package net.minecraft.entity.decoration;

import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class PaintingEntity extends Entity {
    private int ticksSinceValidation = 0;
    public int dir = 0;
    public int blockX;
    public int blockY;
    public int blockZ;
    public PaintingEntity__Motive motive;

    public PaintingEntity(World var1) {
        super(var1);
        this.eyeHeight = 0.0F;
        this.setSize(0.5F, 0.5F);
    }

    public PaintingEntity(World var1, int var2, int var3, int var4, int var5) {
        this(var1);
        this.blockX = var2;
        this.blockY = var3;
        this.blockZ = var4;
        ArrayList var6 = new ArrayList();

        for (PaintingEntity__Motive var10 : PaintingEntity__Motive.values()) {
            this.motive = var10;
            this.setDirection(var5);
            if (this.canSurvive()) {
                var6.add(var10);
            }
        }

        if (!var6.isEmpty()) {
            this.motive = (PaintingEntity__Motive)var6.get(this.random.nextInt(var6.size()));
        }

        this.setDirection(var5);
    }

    @Environment(EnvType.CLIENT)
    public PaintingEntity(World var1, int var2, int var3, int var4, int var5, String var6) {
        this(var1);
        this.blockX = var2;
        this.blockY = var3;
        this.blockZ = var4;

        for (PaintingEntity__Motive var10 : PaintingEntity__Motive.values()) {
            if (var10.name.equals(var6)) {
                this.motive = var10;
                break;
            }
        }

        this.setDirection(var5);
    }

    @Override
    protected void registerSyncedData() {
    }

    public void setDirection(int var1) {
        this.dir = var1;
        this.lastYaw = this.yaw = var1 * 90;
        float var2 = this.motive.width;
        float var3 = this.motive.height;
        float var4 = this.motive.width;
        if (var1 != 0 && var1 != 2) {
            var2 = 0.5F;
        } else {
            var4 = 0.5F;
        }

        var2 /= 32.0F;
        var3 /= 32.0F;
        var4 /= 32.0F;
        float var5 = this.blockX + 0.5F;
        float var6 = this.blockY + 0.5F;
        float var7 = this.blockZ + 0.5F;
        float var8 = 0.5625F;
        if (var1 == 0) {
            var7 -= var8;
        }

        if (var1 == 1) {
            var5 -= var8;
        }

        if (var1 == 2) {
            var7 += var8;
        }

        if (var1 == 3) {
            var5 += var8;
        }

        if (var1 == 0) {
            var5 -= this.getPositionOffset(this.motive.width);
        }

        if (var1 == 1) {
            var7 += this.getPositionOffset(this.motive.width);
        }

        if (var1 == 2) {
            var5 += this.getPositionOffset(this.motive.width);
        }

        if (var1 == 3) {
            var7 -= this.getPositionOffset(this.motive.width);
        }

        var6 += this.getPositionOffset(this.motive.height);
        this.setPosition(var5, var6, var7);
        float var9 = -0.00625F;
        this.shape.set(var5 - var2 - var9, var6 - var3 - var9, var7 - var4 - var9, var5 + var2 + var9, var6 + var3 + var9, var7 + var4 + var9);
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
        if (this.ticksSinceValidation++ == 100 && !this.world.isMultiplayer) {
            this.ticksSinceValidation = 0;
            if (!this.removed && !this.canSurvive()) {
                this.remove();
                this.world.addEntity(new ItemEntity(this.world, this.x, this.y, this.z, new ItemStack(Item.PAINTING)));
            }
        }
    }

    public boolean canSurvive() {
        if (!this.world.getCollisions(this, this.shape).isEmpty()) {
            return false;
        }

        int var1 = this.motive.width / 16;
        int var2 = this.motive.height / 16;
        int var3 = this.blockX;
        int var4 = this.blockY;
        int var5 = this.blockZ;
        if (this.dir == 0) {
            var3 = MathHelper.floor(this.x - this.motive.width / 32.0F);
        }

        if (this.dir == 1) {
            var5 = MathHelper.floor(this.z - this.motive.width / 32.0F);
        }

        if (this.dir == 2) {
            var3 = MathHelper.floor(this.x - this.motive.width / 32.0F);
        }

        if (this.dir == 3) {
            var5 = MathHelper.floor(this.z - this.motive.width / 32.0F);
        }

        var4 = MathHelper.floor(this.y - this.motive.height / 32.0F);

        for (int var6 = 0; var6 < var1; var6++) {
            for (int var7 = 0; var7 < var2; var7++) {
                Material var8;
                if (this.dir != 0 && this.dir != 2) {
                    var8 = this.world.getMaterial(this.blockX, var4 + var7, var5 + var6);
                } else {
                    var8 = this.world.getMaterial(var3 + var6, var4 + var7, this.blockZ);
                }

                if (!var8.isSolid()) {
                    return false;
                }
            }
        }

        for (Entity var12 : this.world.getEntities(this, this.shape)) {
            if (var12 instanceof PaintingEntity) {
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
    public boolean takeDamage(DamageSource var1, int var2) {
        if (!this.removed && !this.world.isMultiplayer) {
            this.remove();
            this.markDamaged();
            PlayerEntity var3 = null;
            if (var1.getAttacker() instanceof PlayerEntity) {
                var3 = (PlayerEntity)var1.getAttacker();
            }

            if (var3 != null && var3.abilities.creativeMode) {
                return true;
            }

            this.world.addEntity(new ItemEntity(this.world, this.x, this.y, this.z, new ItemStack(Item.PAINTING)));
        }

        return true;
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        var1.putByte("Dir", (byte)this.dir);
        var1.putString("Motive", this.motive.name);
        var1.putInt("TileX", this.blockX);
        var1.putInt("TileY", this.blockY);
        var1.putInt("TileZ", this.blockZ);
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        this.dir = var1.getByte("Dir");
        this.blockX = var1.getInt("TileX");
        this.blockY = var1.getInt("TileY");
        this.blockZ = var1.getInt("TileZ");
        String var2 = var1.getString("Motive");

        for (PaintingEntity__Motive var6 : PaintingEntity__Motive.values()) {
            if (var6.name.equals(var2)) {
                this.motive = var6;
            }
        }

        if (this.motive == null) {
            this.motive = PaintingEntity__Motive.KEBAB;
        }

        this.setDirection(this.dir);
    }

    @Override
    public void move(double var1, double var3, double var5) {
        if (!this.world.isMultiplayer && !this.removed && var1 * var1 + var3 * var3 + var5 * var5 > 0.0) {
            this.remove();
            this.world.addEntity(new ItemEntity(this.world, this.x, this.y, this.z, new ItemStack(Item.PAINTING)));
        }
    }

    @Override
    public void addVelocity(double var1, double var3, double var5) {
        if (!this.world.isMultiplayer && !this.removed && var1 * var1 + var3 * var3 + var5 * var5 > 0.0) {
            this.remove();
            this.world.addEntity(new ItemEntity(this.world, this.x, this.y, this.z, new ItemStack(Item.PAINTING)));
        }
    }
}

