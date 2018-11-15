package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class EndIslandFeature extends Feature<FlowerConfiguration> {
    public EndIslandFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        FlowerConfiguration flowerConfiguration
    ) {
        float f = random.nextInt(3) + 4;

        for (int i = 0; f > 0.5F; i--) {
            for (int j = MathHelper.floor(-f); j <= MathHelper.ceil(f); j++) {
                for (int k = MathHelper.floor(-f); k <= MathHelper.ceil(f); k++) {
                    if (j * j + k * k <= (f + 1.0F) * (f + 1.0F)) {
                        this.setBlockState(worldAccess, blockPos.add(j, i, k), Blocks.END_STONE.defaultState());
                    }
                }
            }

            f = (float)(f - (random.nextInt(2) + 0.5));
        }

        return true;
    }
}

