package net.minecraft.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.SandBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class FallingBlockEntity extends Entity {
    public int field_3888;
    public int field_3889;
    public int timeFalling = 0;
    public boolean dropping = true;

    public FallingBlockEntity(World var1) {
        super(var1);
    }

    public FallingBlockEntity(World var1, double var2, double var4, double var6, int var8) {
        this(var1, var2, var4, var6, var8, 0);
    }

    public FallingBlockEntity(World var1, double var2, double var4, double var6, int var8, int var9) {
        super(var1);
        this.field_3888 = var8;
        this.field_3889 = var9;
        this.inanimate = true;
        this.setBounds(0.98F, 0.98F);
        this.heightOffset = this.height / 2.0F;
        this.updatePosition(var2, var4, var6);
        this.velocityX = 0.0;
        this.velocityY = 0.0;
        this.velocityZ = 0.0;
        this.prevX = var2;
        this.prevY = var4;
        this.prevZ = var6;
    }

    @Override
    protected boolean canClimb() {
        return false;
    }

    @Override
    protected void initDataTracker() {
    }

    @Override
    public boolean collides() {
        return !this.removed;
    }

    @Override
    public void tick() {
        if (this.field_3888 == 0) {
            this.remove();
        } else {
            this.prevX = this.x;
            this.prevY = this.y;
            this.prevZ = this.z;
            this.timeFalling++;
            this.velocityY -= 0.04F;
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX *= 0.98F;
            this.velocityY *= 0.98F;
            this.velocityZ *= 0.98F;
            if (!this.world.isClient) {
                int var1 = MathHelper.floor(this.x);
                int var2 = MathHelper.floor(this.y);
                int var3 = MathHelper.floor(this.z);
                if (this.timeFalling == 1) {
                    if (this.timeFalling == 1 && this.world.getBlock(var1, var2, var3) == this.field_3888) {
                        this.world.method_3690(var1, var2, var3, 0);
                    } else {
                        this.remove();
                    }
                }

                if (this.onGround) {
                    this.velocityX *= 0.7F;
                    this.velocityZ *= 0.7F;
                    this.velocityY *= -0.5;
                    if (this.world.getBlock(var1, var2, var3) != Block.PISTON_EXTENSION.id) {
                        this.remove();
                        if ((
                                !this.world.method_3602(this.field_3888, var1, var2, var3, true, 1, null)
                                    || SandBlock.method_380(this.world, var1, var2 - 1, var3)
                                    || !this.world.method_3683(var1, var2, var3, this.field_3888, this.field_3889)
                            )
                            && !this.world.isClient
                            && this.dropping) {
                            this.dropItem(new ItemStack(this.field_3888, 1, this.field_3889), 0.0F);
                        }
                    }
                } else if (this.timeFalling > 100 && !this.world.isClient && (var2 < 1 || var2 > 256) || this.timeFalling > 600) {
                    if (this.dropping) {
                        this.method_2526(this.field_3888, 1);
                    }

                    this.remove();
                }
            }
        }
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound var1) {
        var1.putByte("Tile", (byte)this.field_3888);
        var1.putByte("Data", (byte)this.field_3889);
        var1.putByte("Time", (byte)this.timeFalling);
        var1.putBoolean("DropItem", this.dropping);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound var1) {
        this.field_3888 = var1.getByte("Tile") & 255;
        this.field_3889 = var1.getByte("Data") & 255;
        this.timeFalling = var1.getByte("Time") & 255;
        if (var1.contains("DropItem")) {
            this.dropping = var1.getBoolean("DropItem");
        }

        if (this.field_3888 == 0) {
            this.field_3888 = Block.SAND_BLOCK.id;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float method_2475() {
        return 0.0F;
    }

    @Environment(EnvType.CLIENT)
    public World method_3056() {
        return this.world;
    }
}

