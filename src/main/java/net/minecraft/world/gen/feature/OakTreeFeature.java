package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.class_4626;
import net.minecraft.class_4640;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ModifiableTestableWorld;

public class OakTreeFeature extends class_4626<class_4640> {
    public OakTreeFeature(Function<Dynamic<?>, ? extends class_4640> function) {
        super(function);
    }

    public boolean method_23402(
        ModifiableTestableWorld modifiableTestableWorld,
        Random random,
        BlockPos blockPos,
        Set<BlockPos> set,
        Set<BlockPos> set2,
        BlockBox blockBox,
        class_4640 featureConfig
    ) {
        int i = featureConfig.field_21291 + random.nextInt(featureConfig.field_21260 + 1) + random.nextInt(featureConfig.field_21261 + 1);
        int j = featureConfig.field_21262 >= 0
            ? featureConfig.field_21262 + random.nextInt(featureConfig.field_21263 + 1)
            : i - (featureConfig.field_21266 + random.nextInt(featureConfig.field_21267 + 1));
        int k = featureConfig.field_21259.method_23452(random, j, i, featureConfig);
        Optional<BlockPos> optional = this.method_23378(modifiableTestableWorld, i, j, k, blockPos, featureConfig);
        if (!optional.isPresent()) {
            return false;
        }

        BlockPos blockPos2 = optional.get();
        this.setToDirt(modifiableTestableWorld, blockPos2.method_10074());
        featureConfig.field_21259.method_23448(modifiableTestableWorld, random, featureConfig, i, j, k, blockPos2, set2);
        this.method_23379(
            modifiableTestableWorld,
            random,
            i,
            blockPos2,
            featureConfig.field_21264 + random.nextInt(featureConfig.field_21265 + 1),
            set,
            blockBox,
            featureConfig
        );
        return true;
    }
}

