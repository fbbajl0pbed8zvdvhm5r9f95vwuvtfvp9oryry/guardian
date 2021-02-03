package net.minecraft.world.gen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.class_5821;
import net.minecraft.tag.FluidTags;

public class UnderwaterDiskFeature extends DiskFeature {
    public UnderwaterDiskFeature(Codec<DiskFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean generate(class_5821<DiskFeatureConfig> lvt1) {
        return !lvt1.method_33652().getFluidState(lvt1.method_33655()).isIn(FluidTags.WATER) ? false : super.generate(lvt1);
    }
}

