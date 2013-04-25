package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.world.color.FoliageColors;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Facings;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class VineBlock extends Block {
    public VineBlock(int var1) {
        super(var1, Material.REPLACEABLE_PLANT);
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public void resetShape() {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public int getRenderType() {
        return 20;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        float var5 = 0.0625F;
        int var6 = var1.getBlockMetadata(var2, var3, var4);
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

        if (!var13 && this.canGrowOn(var1.getBlock(var2, var3 + 1, var4))) {
            var8 = Math.min(var8, 0.9375F);
            var11 = 1.0F;
            var7 = 0.0F;
            var10 = 1.0F;
            var9 = 0.0F;
            var12 = 1.0F;
        }

        this.setShape(var7, var8, var9, var10, var11, var12);
    }

    @Override
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
        return null;
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4, int var5) {
        switch (var5) {
            case 1:
                return this.canGrowOn(var1.getBlock(var2, var3 + 1, var4));
            case 2:
                return this.canGrowOn(var1.getBlock(var2, var3, var4 + 1));
            case 3:
                return this.canGrowOn(var1.getBlock(var2, var3, var4 - 1));
            case 4:
                return this.canGrowOn(var1.getBlock(var2 + 1, var3, var4));
            case 5:
                return this.canGrowOn(var1.getBlock(var2 - 1, var3, var4));
            default:
                return false;
        }
    }

    private boolean canGrowOn(int var1) {
        if (var1 == 0) {
            return false;
        }

        Block var2 = Block.BY_ID[var1];
        return var2.isCube() && var2.material.blocksMovement();
    }

    private boolean hasConnections(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        int var6 = var5;
        if (var6 > 0) {
            for (int var7 = 0; var7 <= 3; var7++) {
                int var8 = 1 << var7;
                if ((var5 & var8) != 0
                    && !this.canGrowOn(var1.getBlock(var2 + Facings.X_OFFSET[var7], var3, var4 + Facings.Z_OFFSET[var7]))
                    && (var1.getBlock(var2, var3 + 1, var4) != this.id || (var1.getBlockMetadata(var2, var3 + 1, var4) & var8) == 0)) {
                    var6 &= ~var8;
                }
            }
        }

        if (var6 == 0 && !this.canGrowOn(var1.getBlock(var2, var3 + 1, var4))) {
            return false;
        }

        if (var6 != var5) {
            var1.setBlockMetadata(var2, var3, var4, var6, 2);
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
    public int getColor(int var1) {
        return FoliageColors.getDefaultColor();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, int var2, int var3, int var4) {
        return var1.getBiome(var2, var4).getFoliageColor();
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, int var5) {
        if (!var1.isMultiplayer && !this.hasConnections(var1, var2, var3, var4)) {
            this.dropItems(var1, var2, var3, var4, var1.getBlockMetadata(var2, var3, var4), 0);
            var1.removeBlock(var2, var3, var4);
        }
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isMultiplayer && var1.random.nextInt(4) == 0) {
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

            int var15 = var1.getBlockMetadata(var2, var3, var4);
            int var16 = var1.random.nextInt(6);
            int var17 = Facings.FROM_DIR[var16];
            if (var16 == 1 && var3 < 255 && var1.isAir(var2, var3 + 1, var4)) {
                if (var8) {
                    return;
                }

                int var19 = var1.random.nextInt(16) & var15;
                if (var19 > 0) {
                    for (int var22 = 0; var22 <= 3; var22++) {
                        if (!this.canGrowOn(var1.getBlock(var2 + Facings.X_OFFSET[var22], var3 + 1, var4 + Facings.Z_OFFSET[var22]))) {
                            var19 &= ~(1 << var22);
                        }
                    }

                    if (var19 > 0) {
                        var1.setBlockWithMetadata(var2, var3 + 1, var4, this.id, var19, 2);
                    }
                }
            } else if (var16 >= 2 && var16 <= 5 && (var15 & 1 << var17) == 0) {
                if (var8) {
                    return;
                }

                int var18 = var1.getBlock(var2 + Facings.X_OFFSET[var17], var3, var4 + Facings.Z_OFFSET[var17]);
                if (var18 == 0 || Block.BY_ID[var18] == null) {
                    int var21 = var17 + 1 & 3;
                    int var23 = var17 + 3 & 3;
                    if ((var15 & 1 << var21) != 0
                        && this.canGrowOn(
                            var1.getBlock(
                                var2 + Facings.X_OFFSET[var17] + Facings.X_OFFSET[var21], var3, var4 + Facings.Z_OFFSET[var17] + Facings.Z_OFFSET[var21]
                            )
                        )) {
                        var1.setBlockWithMetadata(var2 + Facings.X_OFFSET[var17], var3, var4 + Facings.Z_OFFSET[var17], this.id, 1 << var21, 2);
                    } else if ((var15 & 1 << var23) != 0
                        && this.canGrowOn(
                            var1.getBlock(
                                var2 + Facings.X_OFFSET[var17] + Facings.X_OFFSET[var23], var3, var4 + Facings.Z_OFFSET[var17] + Facings.Z_OFFSET[var23]
                            )
                        )) {
                        var1.setBlockWithMetadata(var2 + Facings.X_OFFSET[var17], var3, var4 + Facings.Z_OFFSET[var17], this.id, 1 << var23, 2);
                    } else if ((var15 & 1 << var21) != 0
                        && var1.isAir(var2 + Facings.X_OFFSET[var17] + Facings.X_OFFSET[var21], var3, var4 + Facings.Z_OFFSET[var17] + Facings.Z_OFFSET[var21])
                        && this.canGrowOn(var1.getBlock(var2 + Facings.X_OFFSET[var21], var3, var4 + Facings.Z_OFFSET[var21]))) {
                        var1.setBlockWithMetadata(
                            var2 + Facings.X_OFFSET[var17] + Facings.X_OFFSET[var21],
                            var3,
                            var4 + Facings.Z_OFFSET[var17] + Facings.Z_OFFSET[var21],
                            this.id,
                            1 << (var17 + 2 & 3),
                            2
                        );
                    } else if ((var15 & 1 << var23) != 0
                        && var1.isAir(var2 + Facings.X_OFFSET[var17] + Facings.X_OFFSET[var23], var3, var4 + Facings.Z_OFFSET[var17] + Facings.Z_OFFSET[var23])
                        && this.canGrowOn(var1.getBlock(var2 + Facings.X_OFFSET[var23], var3, var4 + Facings.Z_OFFSET[var23]))) {
                        var1.setBlockWithMetadata(
                            var2 + Facings.X_OFFSET[var17] + Facings.X_OFFSET[var23],
                            var3,
                            var4 + Facings.Z_OFFSET[var17] + Facings.Z_OFFSET[var23],
                            this.id,
                            1 << (var17 + 2 & 3),
                            2
                        );
                    } else if (this.canGrowOn(var1.getBlock(var2 + Facings.X_OFFSET[var17], var3 + 1, var4 + Facings.Z_OFFSET[var17]))) {
                        var1.setBlockWithMetadata(var2 + Facings.X_OFFSET[var17], var3, var4 + Facings.Z_OFFSET[var17], this.id, 0, 2);
                    }
                } else if (Block.BY_ID[var18].material.isSolidBlocking() && Block.BY_ID[var18].isCube()) {
                    var1.setBlockMetadata(var2, var3, var4, var15 | 1 << var17, 2);
                }
            } else if (var3 > 1) {
                int var12 = var1.getBlock(var2, var3 - 1, var4);
                if (var12 == 0) {
                    int var13 = var1.random.nextInt(16) & var15;
                    if (var13 > 0) {
                        var1.setBlockWithMetadata(var2, var3 - 1, var4, this.id, var13, 2);
                    }
                } else if (var12 == this.id) {
                    int var20 = var1.random.nextInt(16) & var15;
                    int var14 = var1.getBlockMetadata(var2, var3 - 1, var4);
                    if (var14 != (var14 | var20)) {
                        var1.setBlockMetadata(var2, var3 - 1, var4, var14 | var20, 2);
                    }
                }
            }
        }
    }

    @Override
    public int getPlacementMetadata(World var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8, int var9) {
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
    public int getDropItem(int var1, Random var2, int var3) {
        return 0;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Override
    public void afterMinedByPlayer(World var1, PlayerEntity var2, int var3, int var4, int var5, int var6) {
        if (!var1.isMultiplayer && var2.getItemInHand() != null && var2.getItemInHand().id == Item.SHEARS.id) {
            var2.incrementStat(Stats.BLOCKS_MINED[this.id], 1);
            this.dropItem(var1, var3, var4, var5, new ItemStack(Block.VINE, 1, 0));
        } else {
            super.afterMinedByPlayer(var1, var2, var3, var4, var5, var6);
        }
    }
}

