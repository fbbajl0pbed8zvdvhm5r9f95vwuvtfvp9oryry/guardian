package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.entity.mob.IronGolemEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.SnowGolemEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class PumpkinBlock extends HorizontalFacingBlock {
    private boolean lit;

    protected PumpkinBlock(int var1, int var2, boolean var3) {
        super(var1, Material.PUMPKIN);
        this.sprite = var2;
        this.setTicksRandomly(true);
        this.lit = var3;
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public int getSprite(int var1, int var2) {
        if (var1 == 1) {
            return this.sprite;
        }

        if (var1 == 0) {
            return this.sprite;
        }

        int var3 = this.sprite + 1 + 16;
        if (this.lit) {
            var3++;
        }

        if (var2 == 2 && var1 == 2) {
            return var3;
        } else if (var2 == 3 && var1 == 5) {
            return var3;
        } else if (var2 == 0 && var1 == 3) {
            return var3;
        } else {
            return var2 == 1 && var1 == 4 ? var3 : this.sprite + 16;
        }
    }

    @Override
    public int getSprite(int var1) {
        if (var1 == 1) {
            return this.sprite;
        } else if (var1 == 0) {
            return this.sprite;
        } else {
            return var1 == 3 ? this.sprite + 1 + 16 : this.sprite + 16;
        }
    }

    @Override
    public void onAdded(World var1, int var2, int var3, int var4) {
        super.onAdded(var1, var2, var3, var4);
        if (var1.getBlock(var2, var3 - 1, var4) == Block.SNOW.id && var1.getBlock(var2, var3 - 2, var4) == Block.SNOW.id) {
            if (!var1.isMultiplayer) {
                var1.setBlockQuietly(var2, var3, var4, 0);
                var1.setBlockQuietly(var2, var3 - 1, var4, 0);
                var1.setBlockQuietly(var2, var3 - 2, var4, 0);
                SnowGolemEntity var9 = new SnowGolemEntity(var1);
                var9.setPositionAndAngles(var2 + 0.5, var3 - 1.95, var4 + 0.5, 0.0F, 0.0F);
                var1.addEntity(var9);
                var1.onBlockChanged(var2, var3, var4, 0);
                var1.onBlockChanged(var2, var3 - 1, var4, 0);
                var1.onBlockChanged(var2, var3 - 2, var4, 0);
            }

            for (int var10 = 0; var10 < 120; var10++) {
                var1.addParticle(
                    "snowshovel", var2 + var1.random.nextDouble(), var3 - 2 + var1.random.nextDouble() * 2.5, var4 + var1.random.nextDouble(), 0.0, 0.0, 0.0
                );
            }
        } else if (var1.getBlock(var2, var3 - 1, var4) == Block.IRON_BLOCK.id && var1.getBlock(var2, var3 - 2, var4) == Block.IRON_BLOCK.id) {
            boolean var5 = var1.getBlock(var2 - 1, var3 - 1, var4) == Block.IRON_BLOCK.id && var1.getBlock(var2 + 1, var3 - 1, var4) == Block.IRON_BLOCK.id;
            boolean var6 = var1.getBlock(var2, var3 - 1, var4 - 1) == Block.IRON_BLOCK.id && var1.getBlock(var2, var3 - 1, var4 + 1) == Block.IRON_BLOCK.id;
            if (var5 || var6) {
                var1.setBlockQuietly(var2, var3, var4, 0);
                var1.setBlockQuietly(var2, var3 - 1, var4, 0);
                var1.setBlockQuietly(var2, var3 - 2, var4, 0);
                if (var5) {
                    var1.setBlockQuietly(var2 - 1, var3 - 1, var4, 0);
                    var1.setBlockQuietly(var2 + 1, var3 - 1, var4, 0);
                } else {
                    var1.setBlockQuietly(var2, var3 - 1, var4 - 1, 0);
                    var1.setBlockQuietly(var2, var3 - 1, var4 + 1, 0);
                }

                IronGolemEntity var7 = new IronGolemEntity(var1);
                var7.setPlayerCreated(true);
                var7.setPositionAndAngles(var2 + 0.5, var3 - 1.95, var4 + 0.5, 0.0F, 0.0F);
                var1.addEntity(var7);

                for (int var8 = 0; var8 < 120; var8++) {
                    var1.addParticle(
                        "snowballpoof",
                        var2 + var1.random.nextDouble(),
                        var3 - 2 + var1.random.nextDouble() * 3.9,
                        var4 + var1.random.nextDouble(),
                        0.0,
                        0.0,
                        0.0
                    );
                }

                var1.onBlockChanged(var2, var3, var4, 0);
                var1.onBlockChanged(var2, var3 - 1, var4, 0);
                var1.onBlockChanged(var2, var3 - 2, var4, 0);
                if (var5) {
                    var1.onBlockChanged(var2 - 1, var3 - 1, var4, 0);
                    var1.onBlockChanged(var2 + 1, var3 - 1, var4, 0);
                } else {
                    var1.onBlockChanged(var2, var3 - 1, var4 - 1, 0);
                    var1.onBlockChanged(var2, var3 - 1, var4 + 1, 0);
                }
            }
        }
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlock(var2, var3, var4);
        return (var5 == 0 || Block.BY_ID[var5].material.isReplaceable()) && var1.hasSolidTop(var2, var3 - 1, var4);
    }

    @Override
    public void onPlaced(World var1, int var2, int var3, int var4, MobEntity var5) {
        int var6 = MathHelper.floor(var5.yaw * 4.0F / 360.0F + 2.5) & 3;
        var1.setBlockMetadata(var2, var3, var4, var6);
    }

    @Override
    public boolean isDirectionallyOpaque(int var1, int var2, int var3) {
        return true;
    }

    @Override
    public int getOpacity(int var1, int var2, int var3, int var4, int var5, boolean var6) {
        if (!this.lit) {
            return Block.LIT_PUMPKIN.getOpacity(var1, var2, var3, var4, var5, var6);
        }

        if (var6) {
            if (var4 == 1) {
                return 3;
            } else {
                return (var4 != 2 || var5 != 2) && (var4 != 5 || var5 != 3) && (var4 != 4 || var5 != 1) && (var4 != 3 || var5 != 0) ? 4 : 0;
            }
        } else {
            return super.getOpacity(var1, var2, var3, var4, var5, var6);
        }
    }
}

