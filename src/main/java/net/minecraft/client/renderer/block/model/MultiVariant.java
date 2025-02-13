package net.minecraft.client.renderer.block.model;

import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.WeightedBakedModel;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public record MultiVariant(List<Variant> variants) implements BlockStateModel.Unbaked {
    public static final Codec<MultiVariant> CODEC = ExtraCodecs.nonEmptyList(ExtraCodecs.compactListCodec(Variant.CODEC))
        .xmap(MultiVariant::new, MultiVariant::variants);

    public MultiVariant {
        if (variants.isEmpty()) {
            throw new IllegalArgumentException("Variant list must contain at least one element");
        }
    }

    @Override
    public Object visualEqualityGroup(BlockState blockState) {
        return this;
    }

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        this.variants.forEach(variant -> resolver.markDependency(variant.modelLocation()));
    }

    private static BlockStateModel bakeModel(ModelBaker modelBaker, Variant variant) {
        return SimpleModelWrapper.bake(modelBaker, variant.modelLocation(), variant.modelState().asModelState());
    }

    @Override
    public BlockStateModel bake(ModelBaker modelBaker) {
        if (this.variants.size() == 1) {
            Variant variant = this.variants.getFirst();
            return bakeModel(modelBaker, variant);
        }

        WeightedList.Builder<BlockStateModel> builder = WeightedList.builder();

        for (Variant variant2 : this.variants) {
            builder.add(bakeModel(modelBaker, variant2), variant2.weight());
        }

        return new WeightedBakedModel(builder.build());
    }

    public MultiVariant with(VariantMutator variantMutator) {
        List<Variant> list;
        if (this.variants.size() == 1) {
            list = List.of(variantMutator.apply(this.variants.getFirst()));
        } else {
            list = List.copyOf(Lists.transform(this.variants, variantMutator::apply));
        }

        return new MultiVariant(list);
    }
}

