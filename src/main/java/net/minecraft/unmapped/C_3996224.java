package net.minecraft.unmapped;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;

public class C_3996224 extends Feature<C_4041168> {
    public C_3996224(Function<Dynamic<?>, ? extends C_4041168> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        C_4041168 c_4041168
    ) {
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int i = 0; i < 16; i++) {
            for (int j = 0; j < 16; j++) {
                int k = blockPos.getX() + i;
                int l = blockPos.getZ() + j;
                int m = c_4041168.f_3986048;
                mutable.set(k, m, l);
                if (worldAccess.getBlockState(mutable).isAir()) {
                    worldAccess.setBlockState(mutable, c_4041168.f_5203533, 2);
                }
            }
        }

        return true;
    }
}

