package net.minecraft.unmapped;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;

public class C_98130961 extends Feature<C_76000158> {
    public C_98130961(Function<Dynamic<?>, ? extends C_76000158> function) {
        super(function);
    }

    public boolean m_42016037(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        C_76000158 c_76000158
    ) {
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int i = 0; i < 16; i++) {
            for (int j = 0; j < 16; j++) {
                int k = blockPos.getX() + i;
                int l = blockPos.getZ() + j;
                int m = c_76000158.f_37959943;
                mutable.set(k, m, l);
                if (worldAccess.getBlockState(mutable).isAir()) {
                    worldAccess.setBlockState(mutable, c_76000158.f_97139339, 2);
                }
            }
        }

        return true;
    }
}

