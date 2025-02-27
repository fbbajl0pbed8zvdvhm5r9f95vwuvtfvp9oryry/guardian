package net.minecraft.client.render.model.json;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.client.render.model.SimpleBlockStateModel;
import net.minecraft.client.render.model.WeightedBlockStateModel;
import net.minecraft.util.collection.Pool;
import net.minecraft.util.collection.Weighted;

@Environment(EnvType.CLIENT)
public record WeightedUnbakedModel(Pool<ModelVariant> variants) {
    public WeightedUnbakedModel {
        if (variants.isEmpty()) {
            throw new IllegalArgumentException("Variant list must contain at least one element");
        }
    }

    public WeightedUnbakedModel apply(ModelVariantOperator modelVariantOperator) {
        return new WeightedUnbakedModel(this.variants.transform(modelVariantOperator));
    }

    public BlockStateModel.Unbaked method_68471() {
        List<Weighted<ModelVariant>> list = this.variants.getEntries();
        return list.size() == 1
            ? new SimpleBlockStateModel.Unbaked(list.getFirst().value())
            : new WeightedBlockStateModel.Unbaked(this.variants.transform(SimpleBlockStateModel.Unbaked::new));
    }
}

