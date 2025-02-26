package net.minecraft.client.render.model;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1087$class_10892;
import net.minecraft.class_10889;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.collection.Pool;
import net.minecraft.util.math.random.Random;

@Environment(EnvType.CLIENT)
public class WeightedBakedModel implements BakedModel {
    private final Pool<BakedModel> models;
    private final Sprite particleSprite;

    public WeightedBakedModel(Pool<BakedModel> models) {
        this.models = models;
        BakedModel bakedModel = models.getEntries().getFirst().value();
        this.particleSprite = bakedModel.particleSprite();
    }

    @Override
    public Sprite particleSprite() {
        return this.particleSprite;
    }

    @Override
    public void method_68513(Random random, List<class_10889> list) {
        this.models.get(random).method_68513(random, list);
    }

    @Environment(EnvType.CLIENT)
    public record class_10898(Pool<class_1087$class_10892> entries) implements class_1087$class_10892 {
        @Override
        public BakedModel method_68521(Baker baker) {
            return new WeightedBakedModel(this.entries.method_68256(resolvableModel -> resolvableModel.method_68521(baker)));
        }

        @Override
        public void resolve(ResolvableModel.Resolver resolver) {
            this.entries.getEntries().forEach(weighted -> weighted.value().resolve(resolver));
        }
    }
}

