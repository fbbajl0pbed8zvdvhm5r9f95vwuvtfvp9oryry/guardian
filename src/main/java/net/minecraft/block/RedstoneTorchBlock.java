package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.util.class_166;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class RedstoneTorchBlock extends TorchBlock {
    private static Map turnOffEntries = Maps.newHashMap();
    private final boolean lit;

    private boolean isBurnedOut(World var1, BlockPos var2, boolean var3) {
        if (!turnOffEntries.containsKey(var1)) {
            turnOffEntries.put(var1, Lists.newArrayList());
        }

        List var4 = (List)turnOffEntries.get(var1);
        if (var3) {
            var4.add(new class_166(var2, var1.getLastUpdateTime()));
        }

        int var5 = 0;

        for (int var6 = 0; var6 < var4.size(); var6++) {
            class_166 var7 = (class_166)var4.get(var6);
            if (var7.field_9637.equals(var2) && ++var5 >= 8) {
                return true;
            }
        }

        return false;
    }

    protected RedstoneTorchBlock(boolean var1) {
        this.lit = var1;
        this.setTickRandomly(true);
        this.setItemGroup(null);
    }

    @Override
    public int getTickRate(World var1) {
        return 2;
    }

    @Override
    public void onCreation(World var1, BlockPos var2, BlockState var3) {
        if (this.lit) {
            for (Direction var7 : Direction.values()) {
                var1.updateNeighborsAlways(var2.offset(var7), this);
            }
        }
    }

    @Override
    public void onBreaking(World var1, BlockPos var2, BlockState var3) {
        if (this.lit) {
            for (Direction var7 : Direction.values()) {
                var1.updateNeighborsAlways(var2.offset(var7), this);
            }
        }
    }

    @Override
    public int getWeakRedstonePower(BlockView var1, BlockPos var2, BlockState var3, Direction var4) {
        return this.lit && var3.get(FACING) != var4 ? 15 : 0;
    }

    private boolean shouldNotBeLit(World var1, BlockPos var2, BlockState var3) {
        Direction var4 = ((Direction)var3.get(FACING)).getOpposite();
        return var1.isEmittingRedstonePower(var2.offset(var4), var4);
    }

    @Override
    public void onRandomTick(World var1, BlockPos var2, BlockState var3, Random var4) {
    }

    @Override
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        boolean var5 = this.shouldNotBeLit(var1, var2, var3);
        List var6 = (List)turnOffEntries.get(var1);

        while (var6 != null && !var6.isEmpty() && var1.getLastUpdateTime() - ((class_166)var6.get(0)).field_297 > 60L) {
            var6.remove(0);
        }

        if (this.lit) {
            if (var5) {
                var1.setBlockState(var2, Blocks.UNLIT_REDSTONE_TORCH.getDefaultState().with(FACING, var3.get(FACING)), 3);
                if (this.isBurnedOut(var1, var2, true)) {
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
                        var1.addParticle(ParticleType.SMOKE, var8, var10, var12, 0.0, 0.0, 0.0);
                    }

                    var1.createAndScheduleBlockTick(var2, var1.getBlockState(var2).getBlock(), 160);
                }
            }
        } else if (!var5 && !this.isBurnedOut(var1, var2, false)) {
            var1.setBlockState(var2, Blocks.REDSTONE_TORCH.getDefaultState().with(FACING, var3.get(FACING)), 3);
        }
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!this.neighborUpdate(var1, var2, var3)) {
            if (this.lit == this.shouldNotBeLit(var1, var2, var3)) {
                var1.createAndScheduleBlockTick(var2, this, this.getTickRate(var1));
            }
        }
    }

    @Override
    public int getStrongRedstonePower(BlockView var1, BlockPos var2, BlockState var3, Direction var4) {
        return var4 == Direction.DOWN ? this.getWeakRedstonePower(var1, var2, var3, var4) : 0;
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Item.fromBlock(Blocks.REDSTONE_TORCH);
    }

    @Override
    public boolean emitsRedstonePower() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (this.lit) {
            double var5 = var2.getX() + 0.5F + (var4.nextFloat() - 0.5F) * 0.2;
            double var7 = var2.getY() + 0.7F + (var4.nextFloat() - 0.5F) * 0.2;
            double var9 = var2.getZ() + 0.5F + (var4.nextFloat() - 0.5F) * 0.2;
            Direction var11 = (Direction)var3.get(FACING);
            if (var11.method_10538().method_10546()) {
                Direction var12 = var11.getOpposite();
                double var13 = 0.27F;
                var5 += 0.27F * var12.getOffsetX();
                var7 += 0.22F;
                var9 += 0.27F * var12.getOffsetZ();
            }

            var1.addParticle(ParticleType.REDSTONE, var5, var7, var9, 0.0, 0.0, 0.0);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Item.fromBlock(Blocks.REDSTONE_TORCH);
    }

    @Override
    public boolean isEqualTo(Block var1) {
        return var1 == Blocks.UNLIT_REDSTONE_TORCH || var1 == Blocks.REDSTONE_TORCH;
    }
}

