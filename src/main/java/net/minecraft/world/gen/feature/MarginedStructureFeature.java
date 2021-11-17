package net.minecraft.world.gen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.class_6834;
import net.minecraft.structure.PostPlacementProcessor;
import net.minecraft.util.math.BlockBox;

public abstract class MarginedStructureFeature<C extends FeatureConfig> extends StructureFeature<C> {
    public MarginedStructureFeature(Codec<C> codec, class_6834<C> lvt2) {
        super(codec, lvt2);
    }

    public MarginedStructureFeature(Codec<C> codec, class_6834<C> lvt2, PostPlacementProcessor postPlacementProcessor) {
        super(codec, lvt2, postPlacementProcessor);
    }

    @Override
    public BlockBox calculateBoundingBox(BlockBox box) {
        return super.calculateBoundingBox(box).expand(12);
    }
}

