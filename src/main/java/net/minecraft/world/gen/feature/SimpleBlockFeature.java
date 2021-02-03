package net.minecraft.world.gen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.class_5821;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.StructureWorldAccess;

public class SimpleBlockFeature extends Feature<SimpleBlockFeatureConfig> {
    public SimpleBlockFeature(Codec<SimpleBlockFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean generate(class_5821<SimpleBlockFeatureConfig> lvt1) {
        SimpleBlockFeatureConfig simpleBlockFeatureConfig = lvt1.method_33656();
        StructureWorldAccess structureWorldAccess = lvt1.method_33652();
        BlockPos blockPos = lvt1.method_33655();
        if (simpleBlockFeatureConfig.placeOn.contains(structureWorldAccess.getBlockState(blockPos.down()))
            && simpleBlockFeatureConfig.placeIn.contains(structureWorldAccess.getBlockState(blockPos))
            && simpleBlockFeatureConfig.placeUnder.contains(structureWorldAccess.getBlockState(blockPos.up()))) {
            structureWorldAccess.setBlockState(blockPos, simpleBlockFeatureConfig.toPlace, 2);
            return true;
        } else {
            return false;
        }
    }
}

