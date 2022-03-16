package net.minecraft.block;

import java.util.Random;
import net.minecraft.class_7124;
import net.minecraft.class_7128;
import net.minecraft.fluid.Fluids;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.intprovider.ConstantIntProvider;
import net.minecraft.world.WorldAccess;

public class SculkBlock extends OreBlock implements class_7124 {
    public SculkBlock(AbstractBlock.Settings settings) {
        super(settings, ConstantIntProvider.create(1));
    }

    @Override
    public int method_41471(class_7128.class_7129 lvt1, WorldAccess worldAccess, BlockPos blockPos, Random random, class_7128 lvt5, boolean bl) {
        int i = lvt1.method_41508();
        if (i != 0 && random.nextInt(lvt5.method_41490()) == 0) {
            BlockPos blockPos2 = lvt1.method_41495();
            boolean bl2 = blockPos2.isWithinDistance(blockPos, lvt5.method_41489());
            if (!bl2 && method_41474(worldAccess, blockPos2)) {
                int j = lvt5.method_41488();
                if (random.nextInt(j) < i) {
                    BlockPos blockPos3 = blockPos2.up();
                    BlockState blockState = this.method_41475(worldAccess, blockPos3, random, lvt5.method_41492());
                    worldAccess.setBlockState(blockPos3, blockState, Block.NOTIFY_ALL);
                    worldAccess.playSound(null, blockPos2, blockState.getSoundGroup().getPlaceSound(), SoundCategory.BLOCKS, 1.0F, 1.0F);
                }

                return Math.max(0, i - j);
            } else {
                return random.nextInt(lvt5.method_41491()) != 0 ? i : i - (bl2 ? 1 : method_41476(lvt5, blockPos2, blockPos, i));
            }
        } else {
            return i;
        }
    }

    private static int method_41476(class_7128 lvt0, BlockPos blockPos, BlockPos blockPos2, int i) {
        int j = lvt0.method_41489();
        float f = MathHelper.square((float)Math.sqrt(blockPos.getSquaredDistance(blockPos2)) - j);
        int k = MathHelper.square(24 - j);
        float g = Math.min(1.0F, f / k);
        return Math.max(1, (int)(i * g * 0.5F));
    }

    private BlockState method_41475(WorldAccess worldAccess, BlockPos blockPos, Random random, boolean bl) {
        Block block;
        if (bl) {
            block = random.nextInt(11) == 0 ? Blocks.SCULK_SHRIEKER : Blocks.SCULK_SENSOR;
        } else {
            block = Blocks.SCULK_SENSOR;
        }

        BlockState blockState = block.getDefaultState();
        return !worldAccess.getFluidState(blockPos).isEmpty() && block instanceof Waterloggable ? blockState.with(Properties.WATERLOGGED, true) : blockState;
    }

    private static boolean method_41474(WorldAccess worldAccess, BlockPos blockPos) {
        BlockState blockState = worldAccess.getBlockState(blockPos.up());
        if (blockState.isAir() || blockState.isOf(Blocks.WATER) && blockState.getFluidState().isOf(Fluids.WATER)) {
            int i = 0;

            for (BlockPos blockPos2 : BlockPos.iterate(blockPos.add(-4, 0, -4), blockPos.add(4, 2, 4))) {
                BlockState blockState2 = worldAccess.getBlockState(blockPos2);
                if (blockState2.isOf(Blocks.SCULK_SENSOR) || blockState2.isOf(Blocks.SCULK_SHRIEKER)) {
                    i++;
                }

                if (i > 2) {
                    return false;
                }
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean method_41472() {
        return false;
    }
}

