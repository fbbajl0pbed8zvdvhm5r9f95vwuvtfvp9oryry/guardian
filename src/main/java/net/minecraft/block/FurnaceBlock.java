package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class FurnaceBlock extends BlockWithBlockEntity {
    private Random random = new Random();
    private final boolean lit;
    private static boolean ignoreBlockRemoval = false;

    protected FurnaceBlock(int var1, boolean var2) {
        super(var1, Material.STONE);
        this.lit = var2;
        this.sprite = 45;
    }

    @Override
    public int getDropItem(int var1, Random var2, int var3) {
        return Block.FURNACE.id;
    }

    @Override
    public void onAdded(World var1, int var2, int var3, int var4) {
        super.onAdded(var1, var2, var3, var4);
        this.updateFacing(var1, var2, var3, var4);
    }

    private void updateFacing(World var1, int var2, int var3, int var4) {
        if (!var1.isMultiplayer) {
            int var5 = var1.getBlock(var2, var3, var4 - 1);
            int var6 = var1.getBlock(var2, var3, var4 + 1);
            int var7 = var1.getBlock(var2 - 1, var3, var4);
            int var8 = var1.getBlock(var2 + 1, var3, var4);
            byte var9 = 3;
            if (Block.IS_SOLID_RENDER[var5] && !Block.IS_SOLID_RENDER[var6]) {
                var9 = 3;
            }

            if (Block.IS_SOLID_RENDER[var6] && !Block.IS_SOLID_RENDER[var5]) {
                var9 = 2;
            }

            if (Block.IS_SOLID_RENDER[var7] && !Block.IS_SOLID_RENDER[var8]) {
                var9 = 5;
            }

            if (Block.IS_SOLID_RENDER[var8] && !Block.IS_SOLID_RENDER[var7]) {
                var9 = 4;
            }

            var1.setBlockMetadata(var2, var3, var4, var9);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getSprite(WorldView var1, int var2, int var3, int var4, int var5) {
        if (var5 == 1) {
            return this.sprite + 17;
        } else if (var5 == 0) {
            return this.sprite + 17;
        } else {
            int var6 = var1.getBlockMetadata(var2, var3, var4);
            if (var5 != var6) {
                return this.sprite;
            } else {
                return this.lit ? this.sprite + 16 : this.sprite - 1;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, int var2, int var3, int var4, Random var5) {
        if (this.lit) {
            int var6 = var1.getBlockMetadata(var2, var3, var4);
            float var7 = var2 + 0.5F;
            float var8 = var3 + 0.0F + var5.nextFloat() * 6.0F / 16.0F;
            float var9 = var4 + 0.5F;
            float var10 = 0.52F;
            float var11 = var5.nextFloat() * 0.6F - 0.3F;
            if (var6 == 4) {
                var1.addParticle("smoke", var7 - var10, var8, var9 + var11, 0.0, 0.0, 0.0);
                var1.addParticle("flame", var7 - var10, var8, var9 + var11, 0.0, 0.0, 0.0);
            } else if (var6 == 5) {
                var1.addParticle("smoke", var7 + var10, var8, var9 + var11, 0.0, 0.0, 0.0);
                var1.addParticle("flame", var7 + var10, var8, var9 + var11, 0.0, 0.0, 0.0);
            } else if (var6 == 2) {
                var1.addParticle("smoke", var7 + var11, var8, var9 - var10, 0.0, 0.0, 0.0);
                var1.addParticle("flame", var7 + var11, var8, var9 - var10, 0.0, 0.0, 0.0);
            } else if (var6 == 3) {
                var1.addParticle("smoke", var7 + var11, var8, var9 + var10, 0.0, 0.0, 0.0);
                var1.addParticle("flame", var7 + var11, var8, var9 + var10, 0.0, 0.0, 0.0);
            }
        }
    }

    @Override
    public int getSprite(int var1) {
        if (var1 == 1) {
            return this.sprite + 17;
        } else if (var1 == 0) {
            return this.sprite + 17;
        } else {
            return var1 == 3 ? this.sprite - 1 : this.sprite;
        }
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isMultiplayer) {
            return true;
        }

        FurnaceBlockEntity var10 = (FurnaceBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var10 != null) {
            var5.openFurnaceMenu(var10);
        }

        return true;
    }

    public static void updateLitState(boolean var0, World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        BlockEntity var6 = var1.getBlockEntity(var2, var3, var4);
        ignoreBlockRemoval = true;
        if (var0) {
            var1.setBlock(var2, var3, var4, Block.LIT_FURNACE.id);
        } else {
            var1.setBlock(var2, var3, var4, Block.FURNACE.id);
        }

        ignoreBlockRemoval = false;
        var1.setBlockMetadata(var2, var3, var4, var5);
        if (var6 != null) {
            var6.cancelRemoval();
            var1.setBlockEntity(var2, var3, var4, var6);
        }
    }

    @Override
    public BlockEntity createBlockEntity(World var1) {
        return new FurnaceBlockEntity();
    }

    @Override
    public void onPlaced(World var1, int var2, int var3, int var4, MobEntity var5) {
        int var6 = MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 3;
        if (var6 == 0) {
            var1.setBlockMetadata(var2, var3, var4, 2);
        }

        if (var6 == 1) {
            var1.setBlockMetadata(var2, var3, var4, 5);
        }

        if (var6 == 2) {
            var1.setBlockMetadata(var2, var3, var4, 3);
        }

        if (var6 == 3) {
            var1.setBlockMetadata(var2, var3, var4, 4);
        }
    }

    @Override
    public void onRemoved(World var1, int var2, int var3, int var4, int var5, int var6) {
        if (!ignoreBlockRemoval) {
            FurnaceBlockEntity var7 = (FurnaceBlockEntity)var1.getBlockEntity(var2, var3, var4);
            if (var7 != null) {
                for (int var8 = 0; var8 < var7.getSize(); var8++) {
                    ItemStack var9 = var7.getItem(var8);
                    if (var9 != null) {
                        float var10 = this.random.nextFloat() * 0.8F + 0.1F;
                        float var11 = this.random.nextFloat() * 0.8F + 0.1F;
                        float var12 = this.random.nextFloat() * 0.8F + 0.1F;

                        while (var9.size > 0) {
                            int var13 = this.random.nextInt(21) + 10;
                            if (var13 > var9.size) {
                                var13 = var9.size;
                            }

                            var9.size -= var13;
                            ItemEntity var14 = new ItemEntity(var1, var2 + var10, var3 + var11, var4 + var12, new ItemStack(var9.id, var13, var9.getMetadata()));
                            if (var9.hasNbt()) {
                                var14.item.setNbt((NbtCompound)var9.getNbt().copy());
                            }

                            float var15 = 0.05F;
                            var14.velocityX = (float)this.random.nextGaussian() * var15;
                            var14.velocityY = (float)this.random.nextGaussian() * var15 + 0.2F;
                            var14.velocityZ = (float)this.random.nextGaussian() * var15;
                            var1.addEntity(var14);
                        }
                    }
                }
            }
        }

        super.onRemoved(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public boolean isDirectionallyOpaque(int var1, int var2, int var3) {
        return true;
    }

    @Override
    public int getOpacity(int var1, int var2, int var3, int var4, int var5, boolean var6) {
        if (!this.lit) {
            return Block.LIT_FURNACE.getOpacity(var1, var2, var3, var4, var5, var6);
        } else {
            return var5 == var4 ? 1 : 15;
        }
    }
}

