package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.color.world.FoliageColors;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.Axis;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class VineBlock extends Block {
    public VineBlock(int var1) {
        super(var1, Material.REPLACEABLE_PLANT);
        this.setTickRandomly(true);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public void setBlockItemBounds() {
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public int getBlockType() {
        return 20;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        float var5 = 0.0625F;
        int var6 = var1.getBlockData(var2, var3, var4);
        float var7 = 1.0F;
        float var8 = 1.0F;
        float var9 = 1.0F;
        float var10 = 0.0F;
        float var11 = 0.0F;
        float var12 = 0.0F;
        boolean var13 = var6 > 0;
        if ((var6 & 2) != 0) {
            var10 = Math.max(var10, 0.0625F);
            var7 = 0.0F;
            var8 = 0.0F;
            var11 = 1.0F;
            var9 = 0.0F;
            var12 = 1.0F;
            var13 = true;
        }

        if ((var6 & 8) != 0) {
            var7 = Math.min(var7, 0.9375F);
            var10 = 1.0F;
            var8 = 0.0F;
            var11 = 1.0F;
            var9 = 0.0F;
            var12 = 1.0F;
            var13 = true;
        }

        if ((var6 & 4) != 0) {
            var12 = Math.max(var12, 0.0625F);
            var9 = 0.0F;
            var7 = 0.0F;
            var10 = 1.0F;
            var8 = 0.0F;
            var11 = 1.0F;
            var13 = true;
        }

        if ((var6 & 1) != 0) {
            var9 = Math.min(var9, 0.9375F);
            var12 = 1.0F;
            var7 = 0.0F;
            var10 = 1.0F;
            var8 = 0.0F;
            var11 = 1.0F;
            var13 = true;
        }

        if (!var13 && this.method_503(var1.getBlock(var2, var3 + 1, var4))) {
            var8 = Math.min(var8, 0.9375F);
            var11 = 1.0F;
            var7 = 0.0F;
            var10 = 1.0F;
            var9 = 0.0F;
            var12 = 1.0F;
        }

        this.setBoundingBox(var7, var8, var9, var10, var11, var12);
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        return null;
    }

    @Override
    public boolean method_428(World var1, int var2, int var3, int var4, int var5) {
        switch (var5) {
            case 1:
                return this.method_503(var1.getBlock(var2, var3 + 1, var4));
            case 2:
                return this.method_503(var1.getBlock(var2, var3, var4 + 1));
            case 3:
                return this.method_503(var1.getBlock(var2, var3, var4 - 1));
            case 4:
                return this.method_503(var1.getBlock(var2 + 1, var3, var4));
            case 5:
                return this.method_503(var1.getBlock(var2 - 1, var3, var4));
            default:
                return false;
        }
    }

    private boolean method_503(int var1) {
        if (var1 == 0) {
            return false;
        }

        Block var2 = Block.BLOCKS[var1];
        return var2.renderAsNormalBlock() && var2.material.blocksMovement();
    }

    private boolean method_504(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        int var6 = var5;
        if (var6 > 0) {
            for (int var7 = 0; var7 <= 3; var7++) {
                int var8 = 1 << var7;
                if ((var5 & var8) != 0
                    && !this.method_503(var1.getBlock(var2 + Axis.OFFSET_X[var7], var3, var4 + Axis.OFFSET_Z[var7]))
                    && (var1.getBlock(var2, var3 + 1, var4) != this.id || (var1.getBlockData(var2, var3 + 1, var4) & var8) == 0)) {
                    var6 &= ~var8;
                }
            }
        }

        if (var6 == 0 && !this.method_503(var1.getBlock(var2, var3 + 1, var4))) {
            return false;
        }

        if (var6 != var5) {
            var1.method_4718(var2, var3, var4, var6, 2);
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor() {
        return FoliageColors.getDefaultColor();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_459(int var1) {
        return FoliageColors.getDefaultColor();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getTint(BlockView var1, int var2, int var3, int var4) {
        return var1.getBiome(var2, var4).getFoliageColor();
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        if (!var1.isClient && !this.method_504(var1, var2, var3, var4)) {
            this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
            var1.method_4722(var2, var3, var4);
        }
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isClient && var1.random.nextInt(4) == 0) {
            byte var6 = 4;
            int var7 = 5;
            boolean var8 = false;

            label141:
            for (int var9 = var2 - var6; var9 <= var2 + var6; var9++) {
                for (int var10 = var4 - var6; var10 <= var4 + var6; var10++) {
                    for (int var11 = var3 - 1; var11 <= var3 + 1; var11++) {
                        if (var1.getBlock(var9, var11, var10) == this.id && --var7 <= 0) {
                            var8 = true;
                            break label141;
                        }
                    }
                }
            }

            int var15 = var1.getBlockData(var2, var3, var4);
            int var16 = var1.random.nextInt(6);
            int var17 = Axis.DIRECTION_TO_AXIS[var16];
            if (var16 == 1 && var3 < 255 && var1.isAir(var2, var3 + 1, var4)) {
                if (var8) {
                    return;
                }

                int var19 = var1.random.nextInt(16) & var15;
                if (var19 > 0) {
                    for (int var22 = 0; var22 <= 3; var22++) {
                        if (!this.method_503(var1.getBlock(var2 + Axis.OFFSET_X[var22], var3 + 1, var4 + Axis.OFFSET_Z[var22]))) {
                            var19 &= ~(1 << var22);
                        }
                    }

                    if (var19 > 0) {
                        var1.method_4721(var2, var3 + 1, var4, this.id, var19, 2);
                    }
                }
            } else if (var16 >= 2 && var16 <= 5 && (var15 & 1 << var17) == 0) {
                if (var8) {
                    return;
                }

                int var18 = var1.getBlock(var2 + Axis.OFFSET_X[var17], var3, var4 + Axis.OFFSET_Z[var17]);
                if (var18 == 0 || Block.BLOCKS[var18] == null) {
                    int var21 = var17 + 1 & 3;
                    int var23 = var17 + 3 & 3;
                    if ((var15 & 1 << var21) != 0
                        && this.method_503(
                            var1.getBlock(var2 + Axis.OFFSET_X[var17] + Axis.OFFSET_X[var21], var3, var4 + Axis.OFFSET_Z[var17] + Axis.OFFSET_Z[var21])
                        )) {
                        var1.method_4721(var2 + Axis.OFFSET_X[var17], var3, var4 + Axis.OFFSET_Z[var17], this.id, 1 << var21, 2);
                    } else if ((var15 & 1 << var23) != 0
                        && this.method_503(
                            var1.getBlock(var2 + Axis.OFFSET_X[var17] + Axis.OFFSET_X[var23], var3, var4 + Axis.OFFSET_Z[var17] + Axis.OFFSET_Z[var23])
                        )) {
                        var1.method_4721(var2 + Axis.OFFSET_X[var17], var3, var4 + Axis.OFFSET_Z[var17], this.id, 1 << var23, 2);
                    } else if ((var15 & 1 << var21) != 0
                        && var1.isAir(var2 + Axis.OFFSET_X[var17] + Axis.OFFSET_X[var21], var3, var4 + Axis.OFFSET_Z[var17] + Axis.OFFSET_Z[var21])
                        && this.method_503(var1.getBlock(var2 + Axis.OFFSET_X[var21], var3, var4 + Axis.OFFSET_Z[var21]))) {
                        var1.method_4721(
                            var2 + Axis.OFFSET_X[var17] + Axis.OFFSET_X[var21],
                            var3,
                            var4 + Axis.OFFSET_Z[var17] + Axis.OFFSET_Z[var21],
                            this.id,
                            1 << (var17 + 2 & 3),
                            2
                        );
                    } else if ((var15 & 1 << var23) != 0
                        && var1.isAir(var2 + Axis.OFFSET_X[var17] + Axis.OFFSET_X[var23], var3, var4 + Axis.OFFSET_Z[var17] + Axis.OFFSET_Z[var23])
                        && this.method_503(var1.getBlock(var2 + Axis.OFFSET_X[var23], var3, var4 + Axis.OFFSET_Z[var23]))) {
                        var1.method_4721(
                            var2 + Axis.OFFSET_X[var17] + Axis.OFFSET_X[var23],
                            var3,
                            var4 + Axis.OFFSET_Z[var17] + Axis.OFFSET_Z[var23],
                            this.id,
                            1 << (var17 + 2 & 3),
                            2
                        );
                    } else if (this.method_503(var1.getBlock(var2 + Axis.OFFSET_X[var17], var3 + 1, var4 + Axis.OFFSET_Z[var17]))) {
                        var1.method_4721(var2 + Axis.OFFSET_X[var17], var3, var4 + Axis.OFFSET_Z[var17], this.id, 0, 2);
                    }
                } else if (Block.BLOCKS[var18].material.isOpaque() && Block.BLOCKS[var18].renderAsNormalBlock()) {
                    var1.method_4718(var2, var3, var4, var15 | 1 << var17, 2);
                }
            } else if (var3 > 1) {
                int var12 = var1.getBlock(var2, var3 - 1, var4);
                if (var12 == 0) {
                    int var13 = var1.random.nextInt(16) & var15;
                    if (var13 > 0) {
                        var1.method_4721(var2, var3 - 1, var4, this.id, var13, 2);
                    }
                } else if (var12 == this.id) {
                    int var20 = var1.random.nextInt(16) & var15;
                    int var14 = var1.getBlockData(var2, var3 - 1, var4);
                    if (var14 != (var14 | var20)) {
                        var1.method_4718(var2, var3 - 1, var4, var14 | var20, 2);
                    }
                }
            }
        }
    }

    @Override
    public int method_4185(World var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8, int var9) {
        byte var10 = 0;
        switch (var5) {
            case 2:
                var10 = 1;
                break;
            case 3:
                var10 = 4;
                break;
            case 4:
                var10 = 8;
                break;
            case 5:
                var10 = 2;
        }

        return var10 != 0 ? var10 : var9;
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return 0;
    }

    @Override
    public int getDropCount(Random var1) {
        return 0;
    }

    @Override
    public void method_424(World var1, PlayerEntity var2, int var3, int var4, int var5, int var6) {
        if (!var1.isClient && var2.getMainHandStack() != null && var2.getMainHandStack().id == Item.SHEARS.id) {
            var2.incrementStat(Stats.BLOCK_STATS[this.id], 1);
            this.method_422(var1, var3, var4, var5, new ItemStack(Block.VINE, 1, 0));
        } else {
            super.method_424(var1, var2, var3, var4, var5, var6);
        }
    }
}

