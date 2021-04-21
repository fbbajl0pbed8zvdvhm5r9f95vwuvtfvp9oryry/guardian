package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.ReplaceBlockConfiguration;

public class ReplaceBlockFeature extends Feature<ReplaceBlockConfiguration> {
    public ReplaceBlockFeature(Codec<ReplaceBlockConfiguration> codec) {
        super(codec);
    }

    public boolean place(FeaturePlaceContext<ReplaceBlockConfiguration> featurePlaceContext) {
        WorldGenLevel worldGenLevel = featurePlaceContext.level();
        BlockPos blockPos = featurePlaceContext.origin();
        ReplaceBlockConfiguration replaceBlockConfiguration = (ReplaceBlockConfiguration)featurePlaceContext.config();
        Iterator var5 = replaceBlockConfiguration.targetStates.iterator();

        while(var5.hasNext()) {
            OreConfiguration.TargetBlockState targetBlockState = (OreConfiguration.TargetBlockState)var5.next();
            if (targetBlockState.target.test(worldGenLevel.getBlockState(blockPos), featurePlaceContext.random())) {
                worldGenLevel.setBlock(blockPos, targetBlockState.state, 2);
                break;
            }
        }

        return true;
    }
}

