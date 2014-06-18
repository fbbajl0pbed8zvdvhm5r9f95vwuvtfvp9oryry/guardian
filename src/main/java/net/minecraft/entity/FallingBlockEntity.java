package net.minecraft.entity;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class FallingBlockEntity extends Entity {
    private Block block;
    public int metadata;
    public int fallingTicks;
    public boolean dropping = true;
    private boolean brokeAnvil;
    private boolean hurtingEntities;
    private int maxFallHurt = 40;
    private float fallHurtAmount = 2.0F;
    public NbtCompound nbt;

    public FallingBlockEntity(World var1) {
        super(var1);
    }

    public FallingBlockEntity(World var1, double var2, double var4, double var6, Block var8) {
        this(var1, var2, var4, var6, var8, 0);
    }

    public FallingBlockEntity(World var1, double var2, double var4, double var6, Block var8, int var9) {
        super(var1);
        this.block = var8;
        this.metadata = var9;
        this.blocksBuilding = true;
        this.setSize(0.98F, 0.98F);
        this.setPosition(var2, var4, var6);
        this.velocityX = 0.0;
        this.velocityY = 0.0;
        this.velocityZ = 0.0;
        this.lastX = var2;
        this.lastY = var4;
        this.lastZ = var6;
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    @Override
    protected void registerSyncedData() {
    }

    @Override
    public boolean hasCollision() {
        return !this.removed;
    }

    @Override
    public void tick() {
        if (this.block.getMaterial() == Material.AIR) {
            this.remove();
        } else {
            this.lastX = this.x;
            this.lastY = this.y;
            this.lastZ = this.z;
            if (this.fallingTicks++ == 0) {
                BlockPos var1 = new BlockPos(this);
                if (this.world.getBlock(var1) == this.block) {
                    this.world.removeBlock(var1);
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
                BlockPos var7 = new BlockPos(this);
                if (this.onGround) {
                    this.velocityX *= 0.7F;
                    this.velocityZ *= 0.7F;
                    this.velocityY *= -0.5;
                    if (this.world.getBlock(var7) != Blocks.MOVING_BLOCK) {
                        this.remove();
                        if (!this.brokeAnvil
                            && this.world.canPlace(this.block, var7, true, Direction.UP, null, null)
                            && !FallingBlock.canFallThrough(this.world, var7.down())
                            && this.world.setBlockWithMetadata(var7, this.block, this.metadata, 3)) {
                            if (this.block instanceof FallingBlock) {
                                ((FallingBlock)this.block).onTickFallingBlockEntity(this.world, var7, this.metadata);
                            }

                            if (this.nbt != null && this.block instanceof BlockEntityProvider) {
                                BlockEntity var2 = this.world.getBlockEntity(var7);
                                if (var2 != null) {
                                    NbtCompound var3 = new NbtCompound();
                                    var2.writeNbt(var3);

                                    for (String var5 : this.nbt.getKeys()) {
                                        NbtElement var6 = this.nbt.get(var5);
                                        if (!var5.equals("x") && !var5.equals("y") && !var5.equals("z")) {
                                            var3.put(var5, var6.copy());
                                        }
                                    }

                                    var2.readNbt(var3);
                                    var2.markDirty();
                                }
                            }
                        } else if (this.dropping && !this.brokeAnvil) {
                            this.dropItem(
                                new ItemStack(this.block, 1, this.block.getDropItemMetadata(this.block.getStateFromMetadata(this.world, var7, this.metadata))),
                                0.0F
                            );
                        }
                    }
                } else if (this.fallingTicks > 100 && !this.world.isClient && (var7.getY() < 1 || var7.getY() > 256) || this.fallingTicks > 600) {
                    if (this.dropping) {
                        this.dropItem(
                            new ItemStack(this.block, 1, this.block.getDropItemMetadata(this.block.getStateFromMetadata(this.world, var7, this.metadata))),
                            0.0F
                        );
                    }

                    this.remove();
                }
            }
        }
    }

    @Override
    public void takeFallDamage(float var1, float var2) {
        if (this.hurtingEntities) {
            int var3 = MathHelper.ceil(var1 - 1.0F);
            if (var3 > 0) {
                ArrayList var4 = Lists.newArrayList(this.world.getEntities(this, this.getShape()));
                boolean var5 = this.block == Blocks.ANVIL;
                DamageSource var6 = var5 ? DamageSource.ANVIL : DamageSource.FALLING_BLOCK;

                for (Entity var8 : var4) {
                    var8.takeDamage(var6, Math.min(MathHelper.floor(var3 * this.fallHurtAmount), this.maxFallHurt));
                }

                if (var5 && this.random.nextFloat() < 0.05F + var3 * 0.05) {
                    int var9 = this.metadata >> 2;
                    int var11 = this.metadata & 3;
                    if (++var9 > 2) {
                        this.brokeAnvil = true;
                    } else {
                        this.metadata = var11 | var9 << 2;
                    }
                }
            }
        }
    }

    @Override
    protected void writeCustomNbt(NbtCompound var1) {
        String var2 = Block.REGISTRY.getKey(this.block);
        var1.putString("Block", var2 == null ? "" : var2);
        var1.putByte("Data", (byte)this.metadata);
        var1.putByte("Time", (byte)this.fallingTicks);
        var1.putBoolean("DropItem", this.dropping);
        var1.putBoolean("HurtEntities", this.hurtingEntities);
        var1.putFloat("FallHurtAmount", this.fallHurtAmount);
        var1.putInt("FallHurtMax", this.maxFallHurt);
        if (this.nbt != null) {
            var1.put("TileEntityData", this.nbt);
        }
    }

    @Override
    protected void readCustomNbt(NbtCompound var1) {
        if (var1.contains("Block", 8)) {
            this.block = Block.byKey(var1.getString("Block"));
        } else if (var1.contains("TileID", 99)) {
            this.block = Block.byId(var1.getInt("TileID"));
        } else {
            this.block = Block.byId(var1.getByte("Tile") & 255);
        }

        this.metadata = var1.getByte("Data") & 255;
        this.fallingTicks = var1.getByte("Time") & 255;
        if (var1.contains("HurtEntities", 99)) {
            this.hurtingEntities = var1.getBoolean("HurtEntities");
            this.fallHurtAmount = var1.getFloat("FallHurtAmount");
            this.maxFallHurt = var1.getInt("FallHurtMax");
        } else if (this.block == Blocks.ANVIL) {
            this.hurtingEntities = true;
        }

        if (var1.contains("DropItem", 99)) {
            this.dropping = var1.getBoolean("DropItem");
        }

        if (var1.contains("TileEntityData", 10)) {
            this.nbt = var1.getCompound("TileEntityData");
        }

        if (this.block == null || this.block.getMaterial() == Material.AIR) {
            this.block = Blocks.SAND;
        }
    }

    @Environment(EnvType.CLIENT)
    public World getWorld() {
        return this.world;
    }

    public void setHurtingEntities(boolean var1) {
        this.hurtingEntities = var1;
    }

    @Override
    public void populateCrashReport(CrashReportCategory var1) {
        super.populateCrashReport(var1);
        var1.add("Immitating block ID", Block.getId(this.block));
        var1.add("Immitating block data", this.metadata);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderOnFire() {
        return false;
    }

    public Block getBlock() {
        return this.block;
    }
}

