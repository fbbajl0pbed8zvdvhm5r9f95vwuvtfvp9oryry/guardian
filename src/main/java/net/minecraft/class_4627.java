package net.minecraft;

import com.mojang.datafixers.Dynamic;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.ModifiableTestableWorld;
import net.minecraft.world.gen.feature.NormalTreeFeatureConfig;

public class class_4627 extends class_4626<NormalTreeFeatureConfig> {
    public class_4627(Function<Dynamic<?>, ? extends NormalTreeFeatureConfig> function) {
        super(function);
    }

    public boolean method_23386(
        ModifiableTestableWorld modifiableTestableWorld,
        Random random,
        BlockPos blockPos,
        Set<BlockPos> set,
        Set<BlockPos> set2,
        BlockBox blockBox,
        NormalTreeFeatureConfig normalTreeFeatureConfig
    ) {
        int i = normalTreeFeatureConfig.baseHeight
            + random.nextInt(normalTreeFeatureConfig.heightRandA + 1)
            + random.nextInt(normalTreeFeatureConfig.heightRandB + 1);
        int j = normalTreeFeatureConfig.trunkHeight >= 0
            ? normalTreeFeatureConfig.trunkHeight + random.nextInt(normalTreeFeatureConfig.trunkHeightRandom + 1)
            : i - (normalTreeFeatureConfig.field_21266 + random.nextInt(normalTreeFeatureConfig.field_21267 + 1));
        int k = normalTreeFeatureConfig.foliagePlacer.method_23452(random, j, i, normalTreeFeatureConfig);
        Optional<BlockPos> optional = this.method_23378(modifiableTestableWorld, i, j, k, blockPos, normalTreeFeatureConfig);
        if (!optional.isPresent()) {
            return false;
        }

        BlockPos blockPos2 = optional.get();
        this.setToDirt(modifiableTestableWorld, blockPos2.method_10074());
        Direction direction = Direction.Type.HORIZONTAL.random(random);
        int l = i - random.nextInt(4) - 1;
        int m = 3 - random.nextInt(3);
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        int n = blockPos2.getX();
        int o = blockPos2.getZ();
        int p = 0;

        for (int q = 0; q < i; q++) {
            int r = blockPos2.getY() + q;
            if (q >= l && m > 0) {
                n += direction.getOffsetX();
                o += direction.getOffsetZ();
                m--;
            }

            if (this.method_23382(modifiableTestableWorld, random, mutable.set(n, r, o), set, blockBox, normalTreeFeatureConfig)) {
                p = r;
            }
        }

        BlockPos blockPos3 = new BlockPos(n, p, o);
        normalTreeFeatureConfig.foliagePlacer.method_23448(modifiableTestableWorld, random, normalTreeFeatureConfig, i, j, k + 1, blockPos3, set2);
        n = blockPos2.getX();
        o = blockPos2.getZ();
        Direction direction2 = Direction.Type.HORIZONTAL.random(random);
        if (direction2 != direction) {
            int s = l - random.nextInt(2) - 1;
            int t = 1 + random.nextInt(3);
            p = 0;

            for (int u = s; u < i && t > 0; t--) {
                if (u >= 1) {
                    int v = blockPos2.getY() + u;
                    n += direction2.getOffsetX();
                    o += direction2.getOffsetZ();
                    if (this.method_23382(modifiableTestableWorld, random, mutable.set(n, v, o), set, blockBox, normalTreeFeatureConfig)) {
                        p = v;
                    }
                }

                u++;
            }

            if (p > 0) {
                BlockPos blockPos4 = new BlockPos(n, p, o);
                normalTreeFeatureConfig.foliagePlacer.method_23448(modifiableTestableWorld, random, normalTreeFeatureConfig, i, j, k, blockPos4, set2);
            }
        }

        return true;
    }
}

