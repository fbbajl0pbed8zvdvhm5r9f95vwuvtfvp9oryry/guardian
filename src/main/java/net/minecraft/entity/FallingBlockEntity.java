package net.minecraft.entity;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AnvilBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.util.Identifier;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class FallingBlockEntity extends Entity {
    private BlockState block;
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

    public FallingBlockEntity(World var1, double var2, double var4, double var6, BlockState var8) {
        super(var1);
        this.block = var8;
        this.inanimate = true;
        this.setBounds(0.98F, 0.98F);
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
        Block var1 = this.block.getBlock();
        if (var1.getMaterial() == Material.AIR) {
            this.remove();
        } else {
            this.prevX = this.x;
            this.prevY = this.y;
            this.prevZ = this.z;
            if (this.timeFalling++ == 0) {
                BlockPos var2 = new BlockPos(this);
                if (this.world.getBlockState(var2).getBlock() == var1) {
                    this.world.setAir(var2);
                } else if (!this.world.isClient) {
                    this.remove();
                    return;
                }
            }

            this.velocityY -= 0.04F;
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX *= 0.98F;
            this.velocityY *= 0.98F;
            this.velocityZ *= 0.98F;
            if (!this.world.isClient) {
                BlockPos var8 = new BlockPos(this);
                if (this.onGround) {
                    this.velocityX *= 0.7F;
                    this.velocityZ *= 0.7F;
                    this.velocityY *= -0.5;
                    if (this.world.getBlockState(var8).getBlock() != Blocks.PISTON_EXTENSION) {
                        this.remove();
                        if (!this.destroyedOnLanding
                            && this.world.canBlockBePlaced(var1, var8, true, Direction.UP, null, null)
                            && !FallingBlock.canFallThrough(this.world, var8.down())
                            && this.world.setBlockState(var8, this.block, 3)) {
                            if (var1 instanceof FallingBlock) {
                                ((FallingBlock)var1).onDestroyedOnLanding(this.world, var8);
                            }

                            if (this.tileEntityData != null && var1 instanceof BlockEntityProvider) {
                                BlockEntity var3 = this.world.getBlockEntity(var8);
                                if (var3 != null) {
                                    NbtCompound var4 = new NbtCompound();
                                    var3.toNbt(var4);

                                    for (String var6 : this.tileEntityData.getKeys()) {
                                        NbtElement var7 = this.tileEntityData.get(var6);
                                        if (!var6.equals("x") && !var6.equals("y") && !var6.equals("z")) {
                                            var4.put(var6, var7.copy());
                                        }
                                    }

                                    var3.fromNbt(var4);
                                    var3.markDirty();
                                }
                            }
                        } else if (this.dropping && !this.destroyedOnLanding && this.world.getGameRules().getBoolean("doEntityDrops")) {
                            this.dropItem(new ItemStack(var1, 1, var1.getMeta(this.block)), 0.0F);
                        }
                    }
                } else if (this.timeFalling > 100 && !this.world.isClient && (var8.getY() < 1 || var8.getY() > 256) || this.timeFalling > 600) {
                    if (this.dropping && this.world.getGameRules().getBoolean("doEntityDrops")) {
                        this.dropItem(new ItemStack(var1, 1, var1.getMeta(this.block)), 0.0F);
                    }

                    this.remove();
                }
            }
        }
    }

    @Override
    public void handleFallDamage(float var1, float var2) {
        Block var3 = this.block.getBlock();
        if (this.hurtEntities) {
            int var4 = MathHelper.ceil(var1 - 1.0F);
            if (var4 > 0) {
                ArrayList var5 = Lists.newArrayList(this.world.getEntitiesIn(this, this.getBoundingBox()));
                boolean var6 = var3 == Blocks.ANVIL;
                DamageSource var7 = var6 ? DamageSource.ANVIL : DamageSource.FALLING_BLOCK;

                for (Entity var9 : var5) {
                    var9.damage(var7, Math.min(MathHelper.floor(var4 * this.fallHurtAmount), this.fallHurtMax));
                }

                if (var6 && this.random.nextFloat() < 0.05F + var4 * 0.05) {
                    int var10 = (Integer)this.block.get(AnvilBlock.DAMAGE);
                    if (++var10 > 2) {
                        this.destroyedOnLanding = true;
                    } else {
                        this.block = this.block.with(AnvilBlock.DAMAGE, var10);
                    }
                }
            }
        }
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound var1) {
        Block var2 = this.block != null ? this.block.getBlock() : Blocks.AIR;
        Identifier var3 = (Identifier)Block.REGISTRY.getIdentifier(var2);
        var1.putString("Block", var3 == null ? "" : var3.toString());
        var1.putByte("Data", (byte)var2.getData(this.block));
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
        int var2 = var1.getByte("Data") & 255;
        if (var1.contains("Block", 8)) {
            this.block = Block.get(var1.getString("Block")).stateFromData(var2);
        } else if (var1.contains("TileID", 99)) {
            this.block = Block.getById(var1.getInt("TileID")).stateFromData(var2);
        } else {
            this.block = Block.getById(var1.getByte("Tile") & 255).stateFromData(var2);
        }

        this.timeFalling = var1.getByte("Time") & 255;
        Block var3 = this.block.getBlock();
        if (var1.contains("HurtEntities", 99)) {
            this.hurtEntities = var1.getBoolean("HurtEntities");
            this.fallHurtAmount = var1.getFloat("FallHurtAmount");
            this.fallHurtMax = var1.getInt("FallHurtMax");
        } else if (var3 == Blocks.ANVIL) {
            this.hurtEntities = true;
        }

        if (var1.contains("DropItem", 99)) {
            this.dropping = var1.getBoolean("DropItem");
        }

        if (var1.contains("TileEntityData", 10)) {
            this.tileEntityData = var1.getCompound("TileEntityData");
        }

        if (var3 == null || var3.getMaterial() == Material.AIR) {
            this.block = Blocks.SAND.getDefaultState();
        }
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
        if (this.block != null) {
            Block var2 = this.block.getBlock();
            var1.add("Immitating block ID", Block.getIdByBlock(var2));
            var1.add("Immitating block data", var2.getData(this.block));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean doesRenderOnFire() {
        return false;
    }

    public BlockState getBlockState() {
        return this.block;
    }
}

