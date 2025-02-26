package net.minecraft.client.render.model;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1087$class_10892;
import net.minecraft.class_10889;
import net.minecraft.class_7775$class_10897;
import net.minecraft.block.BlockState;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.math.random.Random;

@Environment(EnvType.CLIENT)
public interface BakedModel {
    void method_68513(Random random, List<class_10889> list);

    default List<class_10889> method_68512(Random random) {
        List<class_10889> list = new ObjectArrayList<>();
        this.method_68513(random, list);
        return list;
    }

    /**
     * {@return a texture that represents the model}
     * 
     * <p>This is primarily used in particles. For example, block break particles use this sprite.
     */
    Sprite particleSprite();

    @Environment(EnvType.CLIENT)
    interface GroupableModel extends ResolvableModel {
        BakedModel bake(BlockState blockState, Baker baker);

        Object getEqualityGroup(BlockState state);
    }

    @Environment(EnvType.CLIENT)
    class class_10891 implements BakedModel.GroupableModel {
        final class_1087$class_10892 field_57939;
        private final class_7775$class_10897<BakedModel> field_57940 = new class_7775$class_10897<BakedModel>() {
            public BakedModel compute(Baker baker) {
                return class_10891.this.field_57939.method_68521(baker);
            }
        };

        public class_10891(class_1087$class_10892 resolvableModel) {
            this.field_57939 = resolvableModel;
        }

        @Override
        public void resolve(ResolvableModel.Resolver resolver) {
            this.field_57939.resolve(resolver);
        }

        @Override
        public BakedModel bake(BlockState blockState, Baker baker) {
            return baker.method_68549(this.field_57940);
        }

        @Override
        public Object getEqualityGroup(BlockState state) {
            return this;
        }
    }
}

