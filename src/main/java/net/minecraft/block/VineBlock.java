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
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Facings;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class VineBlock extends Block {
    public VineBlock() {
        super(Material.REPLACEABLE_PLANT);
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
    public void updateShape(WorldView var1, BlockPos var2) {
        float var3 = 0.0625F;
        int var4 = var1.getBlockMetadata(var2);
        float var5 = 1.0F;
        float var6 = 1.0F;
        float var7 = 1.0F;
        float var8 = 0.0F;
        float var9 = 0.0F;
        float var10 = 0.0F;
        boolean var11 = var4 > 0;
        if ((var4 & 2) != 0) {
            var8 = Math.max(var8, 0.0625F);
            var5 = 0.0F;
            var6 = 0.0F;
            var9 = 1.0F;
            var7 = 0.0F;
            var10 = 1.0F;
            var11 = true;
        }

        if ((var4 & 8) != 0) {
            var5 = Math.min(var5, 0.9375F);
            var8 = 1.0F;
            var6 = 0.0F;
            var9 = 1.0F;
            var7 = 0.0F;
            var10 = 1.0F;
            var11 = true;
        }

        if ((var4 & 4) != 0) {
            var10 = Math.max(var10, 0.0625F);
            var7 = 0.0F;
            var5 = 0.0F;
            var8 = 1.0F;
            var6 = 0.0F;
            var9 = 1.0F;
            var11 = true;
        }

        if ((var4 & 1) != 0) {
            var7 = Math.min(var7, 0.9375F);
            var10 = 1.0F;
            var5 = 0.0F;
            var8 = 1.0F;
            var6 = 0.0F;
            var9 = 1.0F;
            var11 = true;
        }

        if (!var11 && this.canGrowOn(var1.getBlock(var2.up()))) {
            var6 = Math.min(var6, 0.9375F);
            var9 = 1.0F;
            var5 = 0.0F;
            var8 = 1.0F;
            var7 = 0.0F;
            var10 = 1.0F;
        }

        this.setShape(var5, var6, var7, var8, var9, var10);
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2) {
        return null;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2, Direction var3) {
        switch (var3) {
            case UP:
                return this.canGrowOn(var1.getBlock(var2.up()));
            case NORTH:
                return this.canGrowOn(var1.getBlock(var2.south()));
            case SOUTH:
                return this.canGrowOn(var1.getBlock(var2.north()));
            case EAST:
                return this.canGrowOn(var1.getBlock(var2.west()));
            case WEST:
                return this.canGrowOn(var1.getBlock(var2.east()));
            default:
                return false;
        }
    }

    private boolean canGrowOn(Block var1) {
        return var1.isCube() && var1.material.blocksMovement();
    }

    private boolean hasConnections(World var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        int var4 = var3;
        if (var4 > 0) {
            for (int var5 = 0; var5 <= 3; var5++) {
                int var6 = 1 << var5;
                if ((var3 & var6) != 0
                    && !this.canGrowOn(var1.getBlock(var2.add(Facings.X_OFFSET[var5], 0, Facings.Z_OFFSET[var5])))
                    && (var1.getBlock(var2.up()) != this || (var1.getBlockMetadata(var2.up()) & var6) == 0)) {
                    var4 &= ~var6;
                }
            }
        }

        if (var4 == 0 && !this.canGrowOn(var1.getBlock(var2.up()))) {
            return false;
        }

        if (var4 != var3) {
            var1.setBlockMetadata(var2, var4, 2);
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
    public int getColor(WorldView var1, BlockPos var2) {
        return var1.getBiome(var2).getFoliageColor(var2);
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        if (!var1.isClient && !this.hasConnections(var1, var2)) {
            this.dropItems(var1, var2, var1.getBlockMetadata(var2), 0);
            var1.removeBlock(var2);
        }
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        if (!var1.isClient && var1.random.nextInt(4) == 0) {
            byte var4 = 4;
            int var5 = 5;
            boolean var6 = false;

            label135:
            for (int var7 = -var4; var7 <= var4; var7++) {
                for (int var8 = -var4; var8 <= var4; var8++) {
                    for (int var9 = -1; var9 <= 1; var9++) {
                        if (var1.getBlock(var2.add(var7, var9, var8)) == this && --var5 <= 0) {
                            var6 = true;
                            break label135;
                        }
                    }
                }
            }

            int var14 = var1.getBlockMetadata(var2);
            Direction var15 = Direction.pick(var3);
            int var16 = Facings.FROM_DIR[var15.getId()];
            if (var15 == Direction.UP && var2.getY() < 255 && var1.isAir(var2.up())) {
                if (var6) {
                    return;
                }

                int var18 = var1.random.nextInt(16) & var14;
                if (var18 > 0) {
                    for (int var21 = 0; var21 <= 3; var21++) {
                        if (!this.canGrowOn(var1.getBlock(var2.add(Facings.X_OFFSET[var21], 1, Facings.Z_OFFSET[var21])))) {
                            var18 &= ~(1 << var21);
                        }
                    }

                    if (var18 > 0) {
                        var1.setBlockWithMetadata(var2.up(), this, var18, 2);
                    }
                }
            } else if (var15.getAxis().isHorizontal() && (var14 & 1 << var16) == 0) {
                if (var6) {
                    return;
                }

                BlockPos var17 = var2.add(Facings.X_OFFSET[var16], 0, Facings.Z_OFFSET[var16]);
                Block var20 = var1.getBlock(var17);
                if (var20.material == Material.AIR) {
                    int var22 = var16 + 1 & 3;
                    int var13 = var16 + 3 & 3;
                    if ((var14 & 1 << var22) != 0 && this.canGrowOn(var1.getBlock(var17.add(Facings.X_OFFSET[var22], 0, Facings.Z_OFFSET[var22])))) {
                        var1.setBlockWithMetadata(var17, this, 1 << var22, 2);
                    } else if ((var14 & 1 << var13) != 0 && this.canGrowOn(var1.getBlock(var17.add(Facings.X_OFFSET[var13], 0, Facings.Z_OFFSET[var13])))) {
                        var1.setBlockWithMetadata(var17, this, 1 << var13, 2);
                    } else if ((var14 & 1 << var22) != 0
                        && var1.isAir(var17.add(Facings.X_OFFSET[var22], 0, Facings.Z_OFFSET[var22]))
                        && this.canGrowOn(var1.getBlock(var2.add(Facings.X_OFFSET[var22], 0, Facings.Z_OFFSET[var22])))) {
                        var1.setBlockWithMetadata(var17.add(Facings.X_OFFSET[var22], 0, Facings.Z_OFFSET[var22]), this, 1 << (var16 + 2 & 3), 2);
                    } else if ((var14 & 1 << var13) != 0
                        && var1.isAir(var17.add(Facings.X_OFFSET[var13], 0, Facings.Z_OFFSET[var13]))
                        && this.canGrowOn(var1.getBlock(var2.add(Facings.X_OFFSET[var13], 0, Facings.Z_OFFSET[var13])))) {
                        var1.setBlockWithMetadata(var17.add(Facings.X_OFFSET[var13], 0, Facings.Z_OFFSET[var13]), this, 1 << (var16 + 2 & 3), 2);
                    } else if (this.canGrowOn(var1.getBlock(var17.up()))) {
                        var1.setBlockWithMetadata(var17, this, 0, 2);
                    }
                } else if (var20.material.isSolidBlocking() && var20.isCube()) {
                    var1.setBlockMetadata(var2, var14 | 1 << var16, 2);
                }
            } else if (var2.getY() > 1) {
                Block var10 = var1.getBlock(var2.down());
                if (var10.material == Material.AIR) {
                    int var11 = var1.random.nextInt(16) & var14;
                    if (var11 > 0) {
                        var1.setBlockWithMetadata(var2.down(), this, var11, 2);
                    }
                } else if (var10 == this) {
                    int var19 = var1.random.nextInt(16) & var14;
                    int var12 = var1.getBlockMetadata(var2.down());
                    if (var12 != (var12 | var19)) {
                        var1.setBlockMetadata(var2.down(), var12 | var19, 2);
                    }
                }
            }
        }
    }

    @Override
    public int getPlacementMetadata(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7) {
        byte var8 = 0;
        switch (var3) {
            case NORTH:
                var8 = 1;
                break;
            case SOUTH:
                var8 = 4;
                break;
            case EAST:
                var8 = 2;
                break;
            case WEST:
                var8 = 8;
        }

        return var8 != 0 ? var8 : var7;
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return null;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Override
    public void afterMinedByPlayer(World var1, PlayerEntity var2, BlockPos var3, int var4) {
        if (!var1.isClient && var2.getItemInHand() != null && var2.getItemInHand().getItem() == Items.SHEARS) {
            var2.incrementStat(Stats.BLOCKS_MINED[Block.getId(this)], 1);
            this.dropItem(var1, var3, new ItemStack(Blocks.VINE, 1, 0));
        } else {
            super.afterMinedByPlayer(var1, var2, var3, var4);
        }
    }
}

