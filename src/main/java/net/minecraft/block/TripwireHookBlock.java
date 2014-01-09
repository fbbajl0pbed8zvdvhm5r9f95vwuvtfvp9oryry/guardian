package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Facings;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class TripwireHookBlock extends Block {
    public TripwireHookBlock() {
        super(Material.DECORATION);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
        this.setTicksRandomly(true);
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2) {
        return null;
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
    public int getRenderType() {
        return 29;
    }

    @Override
    public int getTickRate(World var1) {
        return 10;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2, Direction var3) {
        if (var3 == Direction.NORTH && var1.getBlock(var2.south()).isSolid()) {
            return true;
        } else if (var3 == Direction.SOUTH && var1.getBlock(var2.north()).isSolid()) {
            return true;
        } else {
            return var3 == Direction.WEST && var1.getBlock(var2.east()).isSolid() ? true : var3 == Direction.EAST && var1.getBlock(var2.west()).isSolid();
        }
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        if (var1.getBlock(var2.west()).isSolid()) {
            return true;
        } else if (var1.getBlock(var2.east()).isSolid()) {
            return true;
        } else {
            return var1.getBlock(var2.north()).isSolid() ? true : var1.getBlock(var2.south()).isSolid();
        }
    }

    @Override
    public int getPlacementMetadata(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7) {
        byte var8 = 0;
        if (var3 == Direction.NORTH && var1.isSolidBlockingCube(var2.south(), true)) {
            var8 = 2;
        }

        if (var3 == Direction.SOUTH && var1.isSolidBlockingCube(var2.north(), true)) {
            var8 = 0;
        }

        if (var3 == Direction.WEST && var1.isSolidBlockingCube(var2.east(), true)) {
            var8 = 1;
        }

        if (var3 == Direction.EAST && var1.isSolidBlockingCube(var2.west(), true)) {
            var8 = 3;
        }

        return var8;
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, int var3) {
        this.updateState(var1, var2, false, var3, false, -1, 0);
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        if (var3 != this) {
            if (this.canSurviveOrBreak(var1, var2)) {
                int var4 = var1.getBlockMetadata(var2);
                int var5 = var4 & 3;
                boolean var6 = false;
                if (!var1.getBlock(var2.west()).isSolid() && var5 == 3) {
                    var6 = true;
                }

                if (!var1.getBlock(var2.east()).isSolid() && var5 == 1) {
                    var6 = true;
                }

                if (!var1.getBlock(var2.north()).isSolid() && var5 == 0) {
                    var6 = true;
                }

                if (!var1.getBlock(var2.south()).isSolid() && var5 == 2) {
                    var6 = true;
                }

                if (var6) {
                    this.dropItems(var1, var2, var4, 0);
                    var1.removeBlock(var2);
                }
            }
        }
    }

    public void updateState(World var1, BlockPos var2, boolean var3, int var4, boolean var5, int var6, int var7) {
        int var8 = var4 & 3;
        boolean var9 = (var4 & 4) == 4;
        boolean var10 = (var4 & 8) == 8;
        boolean var11 = !var3;
        boolean var12 = false;
        boolean var13 = !World.hasSolidTop(var1, var2.down());
        int var14 = Facings.X_OFFSET[var8];
        int var15 = Facings.Z_OFFSET[var8];
        int var16 = 0;
        int[] var17 = new int[42];

        for (int var18 = 1; var18 < 42; var18++) {
            BlockPos var19 = var2.add(var14 * var18, 0, var15 * var18);
            Block var20 = var1.getBlock(var19);
            if (var20 == Blocks.TRIPWIRE_HOOK) {
                int var33 = var1.getBlockMetadata(var19);
                if ((var33 & 3) == Facings.OPPOSITE[var8]) {
                    var16 = var18;
                }
                break;
            }

            if (var20 != Blocks.TRIPWIRE && var18 != var6) {
                var17[var18] = -1;
                var11 = false;
            } else {
                int var21 = var18 == var6 ? var7 : var1.getBlockMetadata(var19);
                boolean var22 = (var21 & 8) != 8;
                boolean var23 = (var21 & 1) == 1;
                boolean var24 = (var21 & 2) == 2;
                var11 &= var24 == var13;
                var12 |= var22 && var23;
                var17[var18] = var21;
                if (var18 == var6) {
                    var1.scheduleTick(var2, this, this.getTickRate(var1));
                    var11 &= var22;
                }
            }
        }

        var11 &= var16 > 1;
        var12 &= var11;
        int var28 = (var11 ? 4 : 0) | (var12 ? 8 : 0);
        var4 = var8 | var28;
        if (var16 > 0) {
            BlockPos var29 = var2.add(var14 * var16, 0, var15 * var16);
            int var31 = Facings.OPPOSITE[var8];
            var1.setBlockMetadata(var29, var31 | var28, 3);
            this.updateNeighbors(var1, var29, var31);
            this.playClickSound(var1, var29, var11, var12, var9, var10);
        }

        this.playClickSound(var1, var2, var11, var12, var9, var10);
        if (!var3) {
            var1.setBlockMetadata(var2, var4, 3);
            if (var5) {
                this.updateNeighbors(var1, var2, var8);
            }
        }

        if (var9 != var11) {
            for (int var30 = 1; var30 < var16; var30++) {
                BlockPos var32 = var2.add(var14 * var30, 0, var15 * var30);
                int var34 = var17[var30];
                if (var34 >= 0) {
                    if (var11) {
                        var34 |= 4;
                    } else {
                        var34 &= -5;
                    }

                    var1.setBlockMetadata(var32, var34, 3);
                }
            }
        }
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        this.updateState(var1, var2, false, var1.getBlockMetadata(var2), true, -1, 0);
    }

    private void playClickSound(World var1, BlockPos var2, boolean var3, boolean var4, boolean var5, boolean var6) {
        if (var4 && !var6) {
            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.1, var2.getZ() + 0.5, "random.click", 0.4F, 0.6F);
        } else if (!var4 && var6) {
            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.1, var2.getZ() + 0.5, "random.click", 0.4F, 0.5F);
        } else if (var3 && !var5) {
            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.1, var2.getZ() + 0.5, "random.click", 0.4F, 0.7F);
        } else if (!var3 && var5) {
            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.1, var2.getZ() + 0.5, "random.bowhit", 0.4F, 1.2F / (var1.random.nextFloat() * 0.2F + 0.9F));
        }
    }

    private void updateNeighbors(World var1, BlockPos var2, int var3) {
        var1.updateNeighbors(var2, this);
        if (var3 == 3) {
            var1.updateNeighbors(var2.west(), this);
        } else if (var3 == 1) {
            var1.updateNeighbors(var2.east(), this);
        } else if (var3 == 0) {
            var1.updateNeighbors(var2.north(), this);
        } else if (var3 == 2) {
            var1.updateNeighbors(var2.south(), this);
        }
    }

    private boolean canSurviveOrBreak(World var1, BlockPos var2) {
        if (!this.canBePlaced(var1, var2)) {
            this.dropItems(var1, var2, var1.getBlockMetadata(var2), 0);
            var1.removeBlock(var2);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2) & 3;
        float var4 = 0.1875F;
        if (var3 == 3) {
            this.setShape(0.0F, 0.2F, 0.5F - var4, var4 * 2.0F, 0.8F, 0.5F + var4);
        } else if (var3 == 1) {
            this.setShape(1.0F - var4 * 2.0F, 0.2F, 0.5F - var4, 1.0F, 0.8F, 0.5F + var4);
        } else if (var3 == 0) {
            this.setShape(0.5F - var4, 0.2F, 0.0F, 0.5F + var4, 0.8F, var4 * 2.0F);
        } else if (var3 == 2) {
            this.setShape(0.5F - var4, 0.2F, 1.0F - var4 * 2.0F, 0.5F + var4, 0.8F, 1.0F);
        }
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, Block var3, int var4) {
        boolean var5 = (var4 & 4) == 4;
        boolean var6 = (var4 & 8) == 8;
        if (var5 || var6) {
            this.updateState(var1, var2, true, var4, false, -1, 0);
        }

        if (var6) {
            var1.updateNeighbors(var2, this);
            int var7 = var4 & 3;
            if (var7 == 3) {
                var1.updateNeighbors(var2.west(), this);
            } else if (var7 == 1) {
                var1.updateNeighbors(var2.east(), this);
            } else if (var7 == 0) {
                var1.updateNeighbors(var2.north(), this);
            } else if (var7 == 2) {
                var1.updateNeighbors(var2.south(), this);
            }
        }

        super.onRemoved(var1, var2, var3, var4);
    }

    @Override
    public int getSignal(WorldView var1, BlockPos var2, Direction var3) {
        return (var1.getBlockMetadata(var2) & 8) == 8 ? 15 : 0;
    }

    @Override
    public int getDirectSignal(WorldView var1, BlockPos var2, Direction var3) {
        int var4 = var1.getBlockMetadata(var2);
        if ((var4 & 8) != 8) {
            return 0;
        } else {
            int var5 = var4 & 3;
            if (var5 == 2 && var3 == Direction.NORTH) {
                return 15;
            } else if (var5 == 0 && var3 == Direction.SOUTH) {
                return 15;
            } else if (var5 == 1 && var3 == Direction.WEST) {
                return 15;
            } else {
                return var5 == 3 && var3 == Direction.EAST ? 15 : 0;
            }
        }
    }

    @Override
    public boolean isSignalSource() {
        return true;
    }
}

