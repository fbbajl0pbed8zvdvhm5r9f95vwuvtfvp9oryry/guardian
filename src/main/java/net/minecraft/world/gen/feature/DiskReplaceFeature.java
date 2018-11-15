package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.state.BlockState;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class DiskReplaceFeature extends Feature<DiskConfiguration> {
    public DiskReplaceFeature(Function<Dynamic<?>, ? extends DiskConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        DiskConfiguration diskConfiguration
    ) {
        if (!worldAccess.getFluidState(blockPos).is(FluidTags.WATER)) {
            return false;
        }

        int i = 0;
        int j = random.nextInt(diskConfiguration.radius - 2) + 2;

        for (int k = blockPos.getX() - j; k <= blockPos.getX() + j; k++) {
            for (int l = blockPos.getZ() - j; l <= blockPos.getZ() + j; l++) {
                int m = k - blockPos.getX();
                int n = l - blockPos.getZ();
                if (m * m + n * n <= j * j) {
                    for (int o = blockPos.getY() - diskConfiguration.height; o <= blockPos.getY() + diskConfiguration.height; o++) {
                        BlockPos blockPos2 = new BlockPos(k, o, l);
                        BlockState blockState = worldAccess.getBlockState(blockPos2);

                        for (BlockState blockState2 : diskConfiguration.targets) {
                            if (blockState2.getBlock() == blockState.getBlock()) {
                                worldAccess.setBlockState(blockPos2, diskConfiguration.block, 2);
                                i++;
                                break;
                            }
                        }
                    }
                }
            }
        }

        return i > 0;
    }
}

