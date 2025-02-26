package net.minecraft;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.intprovider.IntProvider;
import net.minecraft.world.gen.feature.FeatureConfig;
import net.minecraft.world.gen.stateprovider.BlockStateProvider;
import net.minecraft.world.gen.treedecorator.TreeDecorator;

public class class_10854 implements FeatureConfig {
    public static final Codec<class_10854> field_57815 = RecordCodecBuilder.create(
        instance -> instance.group(
                BlockStateProvider.TYPE_CODEC.fieldOf("trunk_provider").forGetter(featureConfig -> featureConfig.field_57816),
                IntProvider.createValidatingCodec(0, 16).fieldOf("log_length").forGetter(featureConfig -> featureConfig.field_57817),
                TreeDecorator.TYPE_CODEC.listOf().fieldOf("stump_decorators").forGetter(featureConfig -> featureConfig.field_57818),
                TreeDecorator.TYPE_CODEC.listOf().fieldOf("log_decorators").forGetter(featureConfig -> featureConfig.field_57819)
            )
            .apply(instance, class_10854::new)
    );
    public final BlockStateProvider field_57816;
    public final IntProvider field_57817;
    public final List<TreeDecorator> field_57818;
    public final List<TreeDecorator> field_57819;

    protected class_10854(BlockStateProvider blockStateProvider, IntProvider intProvider, List<TreeDecorator> list, List<TreeDecorator> list2) {
        this.field_57816 = blockStateProvider;
        this.field_57817 = intProvider;
        this.field_57818 = list;
        this.field_57819 = list2;
    }

    public static class class_10855 {
        private final BlockStateProvider field_57820;
        private final IntProvider field_57821;
        private List<TreeDecorator> field_57822 = new ArrayList<>();
        private List<TreeDecorator> field_57823 = new ArrayList<>();

        public class_10855(BlockStateProvider blockStateProvider, IntProvider intProvider) {
            this.field_57820 = blockStateProvider;
            this.field_57821 = intProvider;
        }

        public class_10854.class_10855 method_68320(List<TreeDecorator> list) {
            this.field_57822 = list;
            return this;
        }

        public class_10854.class_10855 method_68321(List<TreeDecorator> list) {
            this.field_57823 = list;
            return this;
        }

        public class_10854 method_68319() {
            return new class_10854(this.field_57820, this.field_57821, this.field_57822, this.field_57823);
        }
    }
}

