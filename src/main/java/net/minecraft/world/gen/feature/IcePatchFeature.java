package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class IcePatchFeature extends Feature<IcePatchConfiguration> {
    private final Block ice = Blocks.PACKED_ICE;

    public IcePatchFeature(Function<Dynamic<?>, ? extends IcePatchConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        IcePatchConfiguration icePatchConfiguration
    ) {
        while (worldAccess.isAir(blockPos) && blockPos.getY() > 2) {
            blockPos = blockPos.down();
        }

        if (worldAccess.getBlockState(blockPos).getBlock() != Blocks.SNOW) {
            return false;
        }

        int i = random.nextInt(icePatchConfiguration.radius) + 2;
        int j = 1;

        for (int k = blockPos.getX() - i; k <= blockPos.getX() + i; k++) {
            for (int l = blockPos.getZ() - i; l <= blockPos.getZ() + i; l++) {
                int m = k - blockPos.getX();
                int n = l - blockPos.getZ();
                if (m * m + n * n <= i * i) {
                    for (int o = blockPos.getY() - 1; o <= blockPos.getY() + 1; o++) {
                        BlockPos blockPos2 = new BlockPos(k, o, l);
                        Block block = worldAccess.getBlockState(blockPos2).getBlock();
                        if (Block.isDirt(block) || block == Blocks.SNOW || block == Blocks.ICE) {
                            worldAccess.setBlockState(blockPos2, this.ice.defaultState(), 2);
                        }
                    }
                }
            }
        }

        return true;
    }
}

