package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class RedstoneTorchBlock extends TorchBlock {
    private boolean lit;
    private static Map RECENT_TOGGLES = Maps.newHashMap();

    private boolean shouldBurnOut(World var1, BlockPos var2, boolean var3) {
        if (!RECENT_TOGGLES.containsKey(var1)) {
            RECENT_TOGGLES.put(var1, Lists.newArrayList());
        }

        List var4 = (List)RECENT_TOGGLES.get(var1);
        if (var3) {
            var4.add(new RedstoneTorchBlock__ToggleEntry(var2, var1.getTime()));
        }

        int var5 = 0;

        for (int var6 = 0; var6 < var4.size(); var6++) {
            RedstoneTorchBlock__ToggleEntry var7 = (RedstoneTorchBlock__ToggleEntry)var4.get(var6);
            if (var7.pos.equals(var2) && ++var5 >= 8) {
                return true;
            }
        }

        return false;
    }

    protected RedstoneTorchBlock(boolean var1) {
        this.lit = var1;
        this.setTicksRandomly(true);
        this.setCreativeModeTab(null);
    }

    @Override
    public int getTickRate(World var1) {
        return 2;
    }

    @Override
    public void onAdded(World var1, BlockPos var2) {
        if (var1.getBlockMetadata(var2) == 0) {
            super.onAdded(var1, var2);
        }

        if (this.lit) {
            var1.updateNeighbors(var2.down(), this);
            var1.updateNeighbors(var2.up(), this);
            var1.updateNeighbors(var2.west(), this);
            var1.updateNeighbors(var2.east(), this);
            var1.updateNeighbors(var2.north(), this);
            var1.updateNeighbors(var2.south(), this);
        }
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, Block var3, int var4) {
        if (this.lit) {
            var1.updateNeighbors(var2.down(), this);
            var1.updateNeighbors(var2.up(), this);
            var1.updateNeighbors(var2.west(), this);
            var1.updateNeighbors(var2.east(), this);
            var1.updateNeighbors(var2.north(), this);
            var1.updateNeighbors(var2.south(), this);
        }
    }

    @Override
    public int getSignal(WorldView var1, BlockPos var2, Direction var3) {
        if (!this.lit) {
            return 0;
        } else {
            int var4 = var1.getBlockMetadata(var2);
            if (var4 == 5 && var3 == Direction.UP) {
                return 0;
            } else if (var4 == 3 && var3 == Direction.SOUTH) {
                return 0;
            } else if (var4 == 4 && var3 == Direction.NORTH) {
                return 0;
            } else if (var4 == 1 && var3 == Direction.EAST) {
                return 0;
            } else {
                return var4 == 2 && var3 == Direction.WEST ? 0 : 15;
            }
        }
    }

    private boolean hasNeighborSignal(World var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        if (var3 == 5 && var1.hasSignal(var2.down(), Direction.DOWN)) {
            return true;
        } else if (var3 == 3 && var1.hasSignal(var2.north(), Direction.NORTH)) {
            return true;
        } else if (var3 == 4 && var1.hasSignal(var2.south(), Direction.SOUTH)) {
            return true;
        } else {
            return var3 == 1 && var1.hasSignal(var2.west(), Direction.WEST) ? true : var3 == 2 && var1.hasSignal(var2.east(), Direction.EAST);
        }
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        boolean var4 = this.hasNeighborSignal(var1, var2);
        List var5 = (List)RECENT_TOGGLES.get(var1);

        while (var5 != null && !var5.isEmpty() && var1.getTime() - ((RedstoneTorchBlock__ToggleEntry)var5.get(0)).time > 60L) {
            var5.remove(0);
        }

        if (this.lit) {
            if (var4) {
                var1.setBlockWithMetadata(var2, Blocks.UNLIT_REDSTONE_TORCH, var1.getBlockMetadata(var2), 3);
                if (this.shouldBurnOut(var1, var2, true)) {
                    var1.playSound(
                        var2.getX() + 0.5F,
                        var2.getY() + 0.5F,
                        var2.getZ() + 0.5F,
                        "random.fizz",
                        0.5F,
                        2.6F + (var1.random.nextFloat() - var1.random.nextFloat()) * 0.8F
                    );

                    for (int var6 = 0; var6 < 5; var6++) {
                        double var7 = var2.getX() + var3.nextDouble() * 0.6 + 0.2;
                        double var9 = var2.getY() + var3.nextDouble() * 0.6 + 0.2;
                        double var11 = var2.getZ() + var3.nextDouble() * 0.6 + 0.2;
                        var1.addParticle("smoke", var7, var9, var11, 0.0, 0.0, 0.0);
                    }
                }
            }
        } else if (!var4 && !this.shouldBurnOut(var1, var2, false)) {
            var1.setBlockWithMetadata(var2, Blocks.REDSTONE_TORCH, var1.getBlockMetadata(var2), 3);
        }
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        if (!this.tryBreak(var1, var2, var3)) {
            boolean var4 = this.hasNeighborSignal(var1, var2);
            if (this.lit && var4 || !this.lit && !var4) {
                var1.scheduleTick(var2, this, this.getTickRate(var1));
            }
        }
    }

    @Override
    public int getDirectSignal(WorldView var1, BlockPos var2, Direction var3) {
        return var3 == Direction.DOWN ? this.getSignal(var1, var2, var3) : 0;
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Item.byBlock(Blocks.REDSTONE_TORCH);
    }

    @Override
    public boolean isSignalSource() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, Random var3) {
        if (this.lit) {
            int var4 = var1.getBlockMetadata(var2);
            double var5 = var2.getX() + 0.5F + (var3.nextFloat() - 0.5F) * 0.2;
            double var7 = var2.getY() + 0.7F + (var3.nextFloat() - 0.5F) * 0.2;
            double var9 = var2.getZ() + 0.5F + (var3.nextFloat() - 0.5F) * 0.2;
            double var11 = 0.22F;
            double var13 = 0.27F;
            if (var4 == 1) {
                var1.addParticle("reddust", var5 - var13, var7 + var11, var9, 0.0, 0.0, 0.0);
            } else if (var4 == 2) {
                var1.addParticle("reddust", var5 + var13, var7 + var11, var9, 0.0, 0.0, 0.0);
            } else if (var4 == 3) {
                var1.addParticle("reddust", var5, var7 + var11, var9 - var13, 0.0, 0.0, 0.0);
            } else if (var4 == 4) {
                var1.addParticle("reddust", var5, var7 + var11, var9 + var13, 0.0, 0.0, 0.0);
            } else {
                var1.addParticle("reddust", var5, var7, var9, 0.0, 0.0, 0.0);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Item.byBlock(Blocks.REDSTONE_TORCH);
    }

    @Override
    public boolean is(Block var1) {
        return var1 == Blocks.UNLIT_REDSTONE_TORCH || var1 == Blocks.REDSTONE_TORCH;
    }
}

