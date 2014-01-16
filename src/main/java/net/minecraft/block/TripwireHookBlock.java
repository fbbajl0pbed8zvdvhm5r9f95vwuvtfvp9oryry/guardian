package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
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
        int var8 = 0;
        if (var3 == Direction.NORTH && var1.isSolidBlockingCube(var2.south(), true)) {
            var8 = Direction.NORTH.getIdHorizontal();
        }

        if (var3 == Direction.SOUTH && var1.isSolidBlockingCube(var2.north(), true)) {
            var8 = Direction.SOUTH.getIdHorizontal();
        }

        if (var3 == Direction.WEST && var1.isSolidBlockingCube(var2.east(), true)) {
            var8 = Direction.WEST.getIdHorizontal();
        }

        if (var3 == Direction.EAST && var1.isSolidBlockingCube(var2.west(), true)) {
            var8 = Direction.EAST.getIdHorizontal();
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
                if (!var1.getBlock(var2.west()).isSolid() && Direction.byIdHorizontal(var5) == Direction.EAST) {
                    var6 = true;
                }

                if (!var1.getBlock(var2.east()).isSolid() && Direction.byIdHorizontal(var5) == Direction.WEST) {
                    var6 = true;
                }

                if (!var1.getBlock(var2.north()).isSolid() && Direction.byIdHorizontal(var5) == Direction.SOUTH) {
                    var6 = true;
                }

                if (!var1.getBlock(var2.south()).isSolid() && Direction.byIdHorizontal(var5) == Direction.NORTH) {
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
        Direction var8 = Direction.byIdHorizontal(var4 & 3);
        boolean var9 = (var4 & 4) == 4;
        boolean var10 = (var4 & 8) == 8;
        boolean var11 = !var3;
        boolean var12 = false;
        boolean var13 = !World.hasSolidTop(var1, var2.down());
        int var14 = 0;
        int[] var15 = new int[42];

        for (int var16 = 1; var16 < 42; var16++) {
            BlockPos var17 = var2.offset(var8, var16);
            Block var18 = var1.getBlock(var17);
            if (var18 == Blocks.TRIPWIRE_HOOK) {
                int var31 = var1.getBlockMetadata(var17);
                if ((var31 & 3) == var8.getOpposite().getIdHorizontal()) {
                    var14 = var16;
                }
                break;
            }

            if (var18 != Blocks.TRIPWIRE && var16 != var6) {
                var15[var16] = -1;
                var11 = false;
            } else {
                int var19 = var16 == var6 ? var7 : var1.getBlockMetadata(var17);
                boolean var20 = (var19 & 8) != 8;
                boolean var21 = (var19 & 1) == 1;
                boolean var22 = (var19 & 2) == 2;
                var11 &= var22 == var13;
                var12 |= var20 && var21;
                var15[var16] = var19;
                if (var16 == var6) {
                    var1.scheduleTick(var2, this, this.getTickRate(var1));
                    var11 &= var20;
                }
            }
        }

        var11 &= var14 > 1;
        var12 &= var11;
        int var26 = (var11 ? 4 : 0) | (var12 ? 8 : 0);
        var4 = var8.getIdHorizontal() | var26;
        if (var14 > 0) {
            BlockPos var27 = var2.offset(var8, var14);
            int var29 = var8.getOpposite().getIdHorizontal();
            var1.setBlockMetadata(var27, var29 | var26, 3);
            this.updateNeighbors(var1, var27, var29);
            this.playClickSound(var1, var27, var11, var12, var9, var10);
        }

        this.playClickSound(var1, var2, var11, var12, var9, var10);
        if (!var3) {
            var1.setBlockMetadata(var2, var4, 3);
            if (var5) {
                this.updateNeighbors(var1, var2, var8.getIdHorizontal());
            }
        }

        if (var9 != var11) {
            for (int var28 = 1; var28 < var14; var28++) {
                BlockPos var30 = var2.offset(var8, var28);
                int var32 = var15[var28];
                if (var32 >= 0) {
                    if (var11) {
                        var32 |= 4;
                    } else {
                        var32 &= -5;
                    }

                    var1.setBlockMetadata(var30, var32, 3);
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
        if (Direction.byIdHorizontal(var3) == Direction.EAST) {
            var1.updateNeighbors(var2.west(), this);
        } else if (Direction.byIdHorizontal(var3) == Direction.WEST) {
            var1.updateNeighbors(var2.east(), this);
        } else if (Direction.byIdHorizontal(var3) == Direction.SOUTH) {
            var1.updateNeighbors(var2.north(), this);
        } else if (Direction.byIdHorizontal(var3) == Direction.NORTH) {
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
        if (Direction.byIdHorizontal(var3) == Direction.EAST) {
            this.setShape(0.0F, 0.2F, 0.5F - var4, var4 * 2.0F, 0.8F, 0.5F + var4);
        } else if (Direction.byIdHorizontal(var3) == Direction.WEST) {
            this.setShape(1.0F - var4 * 2.0F, 0.2F, 0.5F - var4, 1.0F, 0.8F, 0.5F + var4);
        } else if (Direction.byIdHorizontal(var3) == Direction.SOUTH) {
            this.setShape(0.5F - var4, 0.2F, 0.0F, 0.5F + var4, 0.8F, var4 * 2.0F);
        } else if (Direction.byIdHorizontal(var3) == Direction.NORTH) {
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
            if (Direction.byIdHorizontal(var7) == Direction.EAST) {
                var1.updateNeighbors(var2.west(), this);
            } else if (Direction.byIdHorizontal(var7) == Direction.WEST) {
                var1.updateNeighbors(var2.east(), this);
            } else if (Direction.byIdHorizontal(var7) == Direction.SOUTH) {
                var1.updateNeighbors(var2.north(), this);
            } else if (Direction.byIdHorizontal(var7) == Direction.NORTH) {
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
            if (Direction.byIdHorizontal(var5) == Direction.NORTH && var3 == Direction.NORTH) {
                return 15;
            } else if (Direction.byIdHorizontal(var5) == Direction.SOUTH && var3 == Direction.SOUTH) {
                return 15;
            } else if (Direction.byIdHorizontal(var5) == Direction.WEST && var3 == Direction.WEST) {
                return 15;
            } else {
                return Direction.byIdHorizontal(var5) == Direction.EAST && var3 == Direction.EAST ? 15 : 0;
            }
        }
    }

    @Override
    public boolean isSignalSource() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT_MIPPED;
    }
}

