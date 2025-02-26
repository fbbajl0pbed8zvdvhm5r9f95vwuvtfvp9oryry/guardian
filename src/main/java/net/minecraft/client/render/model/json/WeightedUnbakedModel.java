package net.minecraft.client.render.model.json;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1087$class_10892;
import net.minecraft.class_10893;
import net.minecraft.client.render.model.WeightedBakedModel;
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
        return new WeightedUnbakedModel(this.variants.method_68256(modelVariantOperator));
    }

    public class_1087$class_10892 method_68471() {
        List<Weighted<ModelVariant>> list = this.variants.getEntries();
        return list.size() == 1
            ? new class_10893.class_10894(list.getFirst().value())
            : new WeightedBakedModel.class_10898(this.variants.method_68256(class_10893.class_10894::new));
    }
}

