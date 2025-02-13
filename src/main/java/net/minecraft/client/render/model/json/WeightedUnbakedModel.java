package net.minecraft.client.render.model.json;

import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.Baker;
import net.minecraft.client.render.model.GeometryBakedModel;
import net.minecraft.client.render.model.ResolvableModel;
import net.minecraft.client.render.model.WeightedBakedModel;
import net.minecraft.util.collection.Pool;
import net.minecraft.util.dynamic.Codecs;

@Environment(EnvType.CLIENT)
public record WeightedUnbakedModel(List<ModelVariant> variants) implements BakedModel.GroupableModel {
    public static final Codec<WeightedUnbakedModel> CODEC = Codecs.nonEmptyList(Codecs.listOrSingle(ModelVariant.CODEC))
        .xmap(WeightedUnbakedModel::new, WeightedUnbakedModel::variants);

    public WeightedUnbakedModel {
        if (variants.isEmpty()) {
            throw new IllegalArgumentException("Variant list must contain at least one element");
        }
    }

    @Override
    public Object getEqualityGroup(BlockState state) {
        return this;
    }

    @Override
    public void resolve(ResolvableModel.Resolver resolver) {
        this.variants.forEach(variant -> resolver.markDependency(variant.modelId()));
    }

    private static BakedModel bake(Baker baker, ModelVariant variant) {
        return GeometryBakedModel.create(baker, variant.modelId(), variant.modelState().asModelBakeSettings());
    }

    @Override
    public BakedModel bake(Baker baker) {
        if (this.variants.size() == 1) {
            ModelVariant modelVariant = this.variants.getFirst();
            return bake(baker, modelVariant);
        }

        Pool.Builder<BakedModel> builder = Pool.builder();

        for (ModelVariant modelVariant2 : this.variants) {
            builder.add(bake(baker, modelVariant2), modelVariant2.weight());
        }

        return new WeightedBakedModel(builder.build());
    }

    public WeightedUnbakedModel apply(ModelVariantOperator operator) {
        List<ModelVariant> list;
        if (this.variants.size() == 1) {
            list = List.of(operator.apply(this.variants.getFirst()));
        } else {
            list = List.copyOf(Lists.transform(this.variants, operator::apply));
        }

        return new WeightedUnbakedModel(list);
    }
}

