package net.minecraft;

import com.mojang.serialization.Codec;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.Baker;
import net.minecraft.client.render.model.ResolvableModel;
import net.minecraft.client.render.model.json.ModelVariant;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.math.random.Random;

@Environment(EnvType.CLIENT)
public class class_10893 implements BakedModel {
    private final class_10889 field_57945;

    public class_10893(class_10889 lvt1) {
        this.field_57945 = lvt1;
    }

    @Override
    public void method_68513(Random random, List<class_10889> list) {
        list.add(this.field_57945);
    }

    @Override
    public Sprite particleSprite() {
        return this.field_57945.particleSprite();
    }

    @Environment(EnvType.CLIENT)
    public record class_10894(ModelVariant variant) implements class_1087$class_10892 {
        public static final Codec<class_10893.class_10894> field_57946 = ModelVariant.CODEC
            .xmap(class_10893.class_10894::new, class_10893.class_10894::variant);

        @Override
        public BakedModel method_68521(Baker baker) {
            return new class_10893(this.variant.method_68510(baker));
        }

        @Override
        public void resolve(ResolvableModel.Resolver resolver) {
            this.variant.resolve(resolver);
        }
    }
}

