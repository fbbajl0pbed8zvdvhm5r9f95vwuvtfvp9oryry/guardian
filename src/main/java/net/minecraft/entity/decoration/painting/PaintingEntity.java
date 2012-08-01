package net.minecraft.entity.decoration.painting;

import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class PaintingEntity extends Entity {
    private int field_3381 = 0;
    public int rotation = 0;
    public int tileX;
    public int tileY;
    public int tileZ;
    public Painting field_3380;

    public PaintingEntity(World var1) {
        super(var1);
        this.heightOffset = 0.0F;
        this.setBounds(0.5F, 0.5F);
    }

    public PaintingEntity(World var1, int var2, int var3, int var4, int var5) {
        this(var1);
        this.tileX = var2;
        this.tileY = var3;
        this.tileZ = var4;
        ArrayList var6 = new ArrayList();

        for (Painting var10 : Painting.values()) {
            this.field_3380 = var10;
            this.setRotation(var5);
            if (this.isNotObstructed()) {
                var6.add(var10);
            }
        }

        if (!var6.isEmpty()) {
            this.field_3380 = (Painting)var6.get(this.random.nextInt(var6.size()));
        }

        this.setRotation(var5);
    }

    @Environment(EnvType.CLIENT)
    public PaintingEntity(World var1, int var2, int var3, int var4, int var5, String var6) {
        this(var1);
        this.tileX = var2;
        this.tileY = var3;
        this.tileZ = var4;

        for (Painting var10 : Painting.values()) {
            if (var10.motive.equals(var6)) {
                this.field_3380 = var10;
                break;
            }
        }

        this.setRotation(var5);
    }

    @Override
    protected void initDataTracker() {
    }

    public void setRotation(int var1) {
        this.rotation = var1;
        this.prevYaw = this.yaw = var1 * 90;
        float var2 = this.field_3380.offsetX;
        float var3 = this.field_3380.offsetY;
        float var4 = this.field_3380.offsetX;
        if (var1 != 0 && var1 != 2) {
            var2 = 0.5F;
        } else {
            var4 = 0.5F;
        }

        var2 /= 32.0F;
        var3 /= 32.0F;
        var4 /= 32.0F;
        float var5 = this.tileX + 0.5F;
        float var6 = this.tileY + 0.5F;
        float var7 = this.tileZ + 0.5F;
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
            var5 -= this.method_2680(this.field_3380.offsetX);
        }

        if (var1 == 1) {
            var7 += this.method_2680(this.field_3380.offsetX);
        }

        if (var1 == 2) {
            var5 += this.method_2680(this.field_3380.offsetX);
        }

        if (var1 == 3) {
            var7 -= this.method_2680(this.field_3380.offsetX);
        }

        var6 += this.method_2680(this.field_3380.offsetY);
        this.updatePosition(var5, var6, var7);
        float var9 = -0.00625F;
        this.boundingBox.set(var5 - var2 - var9, var6 - var3 - var9, var7 - var4 - var9, var5 + var2 + var9, var6 + var3 + var9, var7 + var4 + var9);
    }

    private float method_2680(int var1) {
        if (var1 == 32) {
            return 0.5F;
        } else {
            return var1 == 64 ? 0.5F : 0.0F;
        }
    }

    @Override
    public void tick() {
        if (this.field_3381++ == 100 && !this.world.isClient) {
            this.field_3381 = 0;
            if (!this.removed && !this.isNotObstructed()) {
                this.remove();
                this.world.spawnEntity(new ItemEntity(this.world, this.x, this.y, this.z, new ItemStack(Item.PAINTING)));
            }
        }
    }

    public boolean isNotObstructed() {
        if (!this.world.doesBoxCollide(this, this.boundingBox).isEmpty()) {
            return false;
        }

        int var1 = this.field_3380.offsetX / 16;
        int var2 = this.field_3380.offsetY / 16;
        int var3 = this.tileX;
        int var4 = this.tileY;
        int var5 = this.tileZ;
        if (this.rotation == 0) {
            var3 = MathHelper.floor(this.x - this.field_3380.offsetX / 32.0F);
        }

        if (this.rotation == 1) {
            var5 = MathHelper.floor(this.z - this.field_3380.offsetX / 32.0F);
        }

        if (this.rotation == 2) {
            var3 = MathHelper.floor(this.x - this.field_3380.offsetX / 32.0F);
        }

        if (this.rotation == 3) {
            var5 = MathHelper.floor(this.z - this.field_3380.offsetX / 32.0F);
        }

        var4 = MathHelper.floor(this.y - this.field_3380.offsetY / 32.0F);

        for (int var6 = 0; var6 < var1; var6++) {
            for (int var7 = 0; var7 < var2; var7++) {
                Material var8;
                if (this.rotation != 0 && this.rotation != 2) {
                    var8 = this.world.getMaterial(this.tileX, var4 + var7, var5 + var6);
                } else {
                    var8 = this.world.getMaterial(var3 + var6, var4 + var7, this.tileZ);
                }

                if (!var8.isSolid()) {
                    return false;
                }
            }
        }

        for (Entity var12 : this.world.getEntitiesIn(this, this.boundingBox)) {
            if (var12 instanceof PaintingEntity) {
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
    public boolean damage(DamageSource var1, int var2) {
        if (!this.removed && !this.world.isClient) {
            this.remove();
            this.scheduleVelocityUpdate();
            PlayerEntity var3 = null;
            if (var1.getAttacker() instanceof PlayerEntity) {
                var3 = (PlayerEntity)var1.getAttacker();
            }

            if (var3 != null && var3.abilities.creativeMode) {
                return true;
            }

            this.world.spawnEntity(new ItemEntity(this.world, this.x, this.y, this.z, new ItemStack(Item.PAINTING)));
        }

        return true;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        var1.putByte("Dir", (byte)this.rotation);
        var1.putString("Motive", this.field_3380.motive);
        var1.putInt("TileX", this.tileX);
        var1.putInt("TileY", this.tileY);
        var1.putInt("TileZ", this.tileZ);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        this.rotation = var1.getByte("Dir");
        this.tileX = var1.getInt("TileX");
        this.tileY = var1.getInt("TileY");
        this.tileZ = var1.getInt("TileZ");
        String var2 = var1.getString("Motive");

        for (Painting var6 : Painting.values()) {
            if (var6.motive.equals(var2)) {
                this.field_3380 = var6;
            }
        }

        if (this.field_3380 == null) {
            this.field_3380 = Painting.KEBAB;
        }

        this.setRotation(this.rotation);
    }

    @Override
    public void move(double var1, double var3, double var5) {
        if (!this.world.isClient && !this.removed && var1 * var1 + var3 * var3 + var5 * var5 > 0.0) {
            this.remove();
            this.world.spawnEntity(new ItemEntity(this.world, this.x, this.y, this.z, new ItemStack(Item.PAINTING)));
        }
    }

    @Override
    public void addVelocity(double var1, double var3, double var5) {
        if (!this.world.isClient && !this.removed && var1 * var1 + var3 * var3 + var5 * var5 > 0.0) {
            this.remove();
            this.world.spawnEntity(new ItemEntity(this.world, this.x, this.y, this.z, new ItemStack(Item.PAINTING)));
        }
    }
}

