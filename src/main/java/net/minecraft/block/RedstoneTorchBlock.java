package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.particle.ParticleType;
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
    public void onAdded(World var1, BlockPos var2, BlockState var3) {
        if (this.lit) {
            for (Direction var7 : Direction.values()) {
                var1.updateNeighbors(var2.offset(var7), this);
            }
        }
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, BlockState var3) {
        if (this.lit) {
            for (Direction var7 : Direction.values()) {
                var1.updateNeighbors(var2.offset(var7), this);
            }
        }
    }

    @Override
    public int getSignal(WorldView var1, BlockPos var2, BlockState var3, Direction var4) {
        return this.lit && var3.get(FACING) != var4 ? 15 : 0;
    }

    private boolean hasNeighborSignal(World var1, BlockPos var2, BlockState var3) {
        Direction var4 = ((Direction)var3.get(FACING)).getOpposite();
        return var1.hasSignal(var2.offset(var4), var4);
    }

    @Override
    public void randomTick(World var1, BlockPos var2, BlockState var3, Random var4) {
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        boolean var5 = this.hasNeighborSignal(var1, var2, var3);
        List var6 = (List)RECENT_TOGGLES.get(var1);

        while (var6 != null && !var6.isEmpty() && var1.getTime() - ((RedstoneTorchBlock__ToggleEntry)var6.get(0)).time > 60L) {
            var6.remove(0);
        }

        if (this.lit) {
            if (var5) {
                var1.setBlockState(var2, Blocks.UNLIT_REDSTONE_TORCH.defaultState().set(FACING, var3.get(FACING)), 3);
                if (this.shouldBurnOut(var1, var2, true)) {
                    var1.playSound(
                        var2.getX() + 0.5F,
                        var2.getY() + 0.5F,
                        var2.getZ() + 0.5F,
                        "random.fizz",
                        0.5F,
                        2.6F + (var1.random.nextFloat() - var1.random.nextFloat()) * 0.8F
                    );

                    for (int var7 = 0; var7 < 5; var7++) {
                        double var8 = var2.getX() + var4.nextDouble() * 0.6 + 0.2;
                        double var10 = var2.getY() + var4.nextDouble() * 0.6 + 0.2;
                        double var12 = var2.getZ() + var4.nextDouble() * 0.6 + 0.2;
                        var1.addParticle(ParticleType.SMOKE_NORMAL, var8, var10, var12, 0.0, 0.0, 0.0);
                    }

                    var1.scheduleTick(var2, var1.getBlockState(var2).getBlock(), 160);
                }
            }
        } else if (!var5 && !this.shouldBurnOut(var1, var2, false)) {
            var1.setBlockState(var2, Blocks.REDSTONE_TORCH.defaultState().set(FACING, var3.get(FACING)), 3);
        }
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!this.tryBreak(var1, var2, var3)) {
            boolean var5 = this.hasNeighborSignal(var1, var2, var3);
            if (this.lit && var5 || !this.lit && !var5) {
                var1.scheduleTick(var2, this, this.getTickRate(var1));
            }
        }
    }

    @Override
    public int getDirectSignal(WorldView var1, BlockPos var2, BlockState var3, Direction var4) {
        return var4 == Direction.DOWN ? this.getSignal(var1, var2, var3, var4) : 0;
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Item.byBlock(Blocks.REDSTONE_TORCH);
    }

    @Override
    public boolean isSignalSource() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (this.lit) {
            Direction var5 = (Direction)var3.get(FACING);
            double var6 = var2.getX() + 0.5F + (var4.nextFloat() - 0.5F) * 0.2;
            double var8 = var2.getY() + 0.7F + (var4.nextFloat() - 0.5F) * 0.2;
            double var10 = var2.getZ() + 0.5F + (var4.nextFloat() - 0.5F) * 0.2;
            double var12 = 0.22F;
            double var14 = 0.27F;
            if (var5.getAxis().isHorizontal()) {
                Direction var16 = var5.getOpposite();
                var1.addParticle(ParticleType.REDSTONE, var6 + var14 * var16.getOffsetX(), var8 + var12, var10 + var14 * var16.getOffsetZ(), 0.0, 0.0, 0.0);
            } else {
                var1.addParticle(ParticleType.REDSTONE, var6, var8, var10, 0.0, 0.0, 0.0);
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

