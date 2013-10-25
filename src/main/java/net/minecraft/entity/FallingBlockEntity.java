package net.minecraft.entity;

import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class FallingBlockEntity extends Entity {
    private Block field_9119;
    public int field_3889;
    public int timeFalling;
    public boolean dropping = true;
    private boolean destroyedOnLanding;
    private boolean hurtEntities;
    private int fallHurtMax = 40;
    private float fallHurtAmount = 2.0F;
    public NbtCompound tileEntityData;

    public FallingBlockEntity(World var1) {
        super(var1);
    }

    public FallingBlockEntity(World var1, double var2, double var4, double var6, Block var8) {
        this(var1, var2, var4, var6, var8, 0);
    }

    public FallingBlockEntity(World var1, double var2, double var4, double var6, Block var8, int var9) {
        super(var1);
        this.field_9119 = var8;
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
        if (this.field_9119.getMaterial() == Material.AIR) {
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
                    if (this.world.getBlock(var1, var2, var3) != this.field_9119) {
                        this.remove();
                        return;
                    }

                    this.world.method_4722(var1, var2, var3);
                }

                if (this.onGround) {
                    this.velocityX *= 0.7F;
                    this.velocityZ *= 0.7F;
                    this.velocityY *= -0.5;
                    if (this.world.getBlock(var1, var2, var3) != Blocks.PISTON_EXTENSION) {
                        this.remove();
                        if (!this.destroyedOnLanding
                            && this.world.method_3602(this.field_9119, var1, var2, var3, true, 1, null, null)
                            && !FallingBlock.method_6482(this.world, var1, var2 - 1, var3)
                            && this.world.setBlock(var1, var2, var3, this.field_9119, this.field_3889, 3)) {
                            if (this.field_9119 instanceof FallingBlock) {
                                ((FallingBlock)this.field_9119).method_6480(this.world, var1, var2, var3, this.field_3889);
                            }

                            if (this.tileEntityData != null && this.field_9119 instanceof BlockEntityProvider) {
                                BlockEntity var4 = this.world.getBlockEntity(var1, var2, var3);
                                if (var4 != null) {
                                    NbtCompound var5 = new NbtCompound();
                                    var4.toNbt(var5);

                                    for (String var7 : this.tileEntityData.getKeys()) {
                                        NbtElement var8 = this.tileEntityData.get(var7);
                                        if (!var7.equals("x") && !var7.equals("y") && !var7.equals("z")) {
                                            var5.put(var7, var8.copy());
                                        }
                                    }

                                    var4.fromNbt(var5);
                                    var4.markDirty();
                                }
                            }
                        } else if (this.dropping && !this.destroyedOnLanding) {
                            this.dropItem(new ItemStack(this.field_9119, 1, this.field_9119.method_431(this.field_3889)), 0.0F);
                        }
                    }
                } else if (this.timeFalling > 100 && !this.world.isClient && (var2 < 1 || var2 > 256) || this.timeFalling > 600) {
                    if (this.dropping) {
                        this.dropItem(new ItemStack(this.field_9119, 1, this.field_9119.method_431(this.field_3889)), 0.0F);
                    }

                    this.remove();
                }
            }
        }
    }

    @Override
    protected void method_2490(float var1) {
        if (this.hurtEntities) {
            int var2 = MathHelper.ceil(var1 - 1.0F);
            if (var2 > 0) {
                ArrayList var3 = new ArrayList(this.world.getEntitiesIn(this, this.boundingBox));
                boolean var4 = this.field_9119 == Blocks.ANVIL;
                DamageSource var5 = var4 ? DamageSource.ANVIL : DamageSource.FALLING_BLOCK;

                for (Entity var7 : var3) {
                    var7.damage(var5, Math.min(MathHelper.floor(var2 * this.fallHurtAmount), this.fallHurtMax));
                }

                if (var4 && this.random.nextFloat() < 0.05F + var2 * 0.05) {
                    int var8 = this.field_3889 >> 2;
                    int var10 = this.field_3889 & 3;
                    if (++var8 > 2) {
                        this.destroyedOnLanding = true;
                    } else {
                        this.field_3889 = var10 | var8 << 2;
                    }
                }
            }
        }
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound var1) {
        var1.putByte("Tile", (byte)Block.getIdByBlock(this.field_9119));
        var1.putInt("TileID", Block.getIdByBlock(this.field_9119));
        var1.putByte("Data", (byte)this.field_3889);
        var1.putByte("Time", (byte)this.timeFalling);
        var1.putBoolean("DropItem", this.dropping);
        var1.putBoolean("HurtEntities", this.hurtEntities);
        var1.putFloat("FallHurtAmount", this.fallHurtAmount);
        var1.putInt("FallHurtMax", this.fallHurtMax);
        if (this.tileEntityData != null) {
            var1.put("TileEntityData", this.tileEntityData);
        }
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound var1) {
        if (var1.contains("TileID", 99)) {
            this.field_9119 = Block.getById(var1.getInt("TileID"));
        } else {
            this.field_9119 = Block.getById(var1.getByte("Tile") & 255);
        }

        this.field_3889 = var1.getByte("Data") & 255;
        this.timeFalling = var1.getByte("Time") & 255;
        if (var1.contains("HurtEntities", 99)) {
            this.hurtEntities = var1.getBoolean("HurtEntities");
            this.fallHurtAmount = var1.getFloat("FallHurtAmount");
            this.fallHurtMax = var1.getInt("FallHurtMax");
        } else if (this.field_9119 == Blocks.ANVIL) {
            this.hurtEntities = true;
        }

        if (var1.contains("DropItem", 99)) {
            this.dropping = var1.getBoolean("DropItem");
        }

        if (var1.contains("TileEntityData", 10)) {
            this.tileEntityData = var1.getCompound("TileEntityData");
        }

        if (this.field_9119.getMaterial() == Material.AIR) {
            this.field_9119 = Blocks.field_7431;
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

    public void setHurtingEntities(boolean var1) {
        this.hurtEntities = var1;
    }

    @Override
    public void populateCrashReport(CrashReportSection var1) {
        super.populateCrashReport(var1);
        var1.add("Immitating block ID", Block.getIdByBlock(this.field_9119));
        var1.add("Immitating block data", this.field_3889);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean doesRenderOnFire() {
        return false;
    }

    public Block method_8396() {
        return this.field_9119;
    }
}

