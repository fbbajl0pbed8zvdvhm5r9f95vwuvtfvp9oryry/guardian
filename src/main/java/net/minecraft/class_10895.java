package net.minecraft;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.BitSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.Baker;
import net.minecraft.client.render.model.ResolvableModel;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.math.random.Random;

@Environment(EnvType.CLIENT)
public class class_10895 implements BakedModel {
    private final class_10895.MultipartBakedModel field_57948;
    private final BlockState field_57949;
    @Nullable
    private List<BakedModel> field_57950;

    class_10895(class_10895.MultipartBakedModel multipartBakedModel, BlockState blockState) {
        this.field_57948 = multipartBakedModel;
        this.field_57949 = blockState;
    }

    @Override
    public Sprite particleSprite() {
        return this.field_57948.particleSprite;
    }

    @Override
    public void method_68513(Random random, List<class_10889> list) {
        if (this.field_57950 == null) {
            this.field_57950 = this.field_57948.method_68528(this.field_57949);
        }

        long l = random.nextLong();

        for (BakedModel bakedModel : this.field_57950) {
            random.setSeed(l);
            bakedModel.method_68513(random, list);
        }
    }

    @Environment(EnvType.CLIENT)
    static final class MultipartBakedModel {
        private final List<class_10895.Selector<BakedModel>> selectors;
        final Sprite particleSprite;
        private final Map<BitSet, List<BakedModel>> field_57951 = new ConcurrentHashMap<>();

        private static BakedModel getFirst(List<class_10895.Selector<BakedModel>> selectors) {
            if (selectors.isEmpty()) {
                throw new IllegalArgumentException("Model must have at least one selector");
            } else {
                return selectors.getFirst().model();
            }
        }

        public MultipartBakedModel(List<class_10895.Selector<BakedModel>> selectors) {
            this.selectors = selectors;
            BakedModel bakedModel = getFirst(selectors);
            this.particleSprite = bakedModel.particleSprite();
        }

        public List<BakedModel> method_68528(BlockState blockState) {
            BitSet bitSet = new BitSet();

            for (int i = 0; i < this.selectors.size(); i++) {
                if (this.selectors.get(i).condition.test(blockState)) {
                    bitSet.set(i);
                }
            }

            return this.field_57951.computeIfAbsent(bitSet, bitSetx -> {
                Builder<BakedModel> builder = ImmutableList.builder();

                for (int ix = 0; ix < this.selectors.size(); ix++) {
                    if (bitSetx.get(ix)) {
                        builder.add((BakedModel)this.selectors.get(ix).model);
                    }
                }

                return builder.build();
            });
        }
    }

    @Environment(EnvType.CLIENT)
    public static class MultipartUnbakedModel implements BakedModel.GroupableModel {
        final List<class_10895.Selector<class_1087$class_10892>> selectors;
        private final class_7775$class_10897<class_10895.MultipartBakedModel> field_57952 = new class_7775$class_10897<class_10895.MultipartBakedModel>() {
            public class_10895.MultipartBakedModel compute(Baker baker) {
                Builder<class_10895.Selector<BakedModel>> builder = ImmutableList.builderWithExpectedSize(MultipartUnbakedModel.this.selectors.size());

                for (class_10895.Selector<class_1087$class_10892> selector : MultipartUnbakedModel.this.selectors) {
                    builder.add(selector.method_68527(selector.model.method_68521(baker)));
                }

                return new class_10895.MultipartBakedModel(builder.build());
            }
        };

        public MultipartUnbakedModel(List<class_10895.Selector<class_1087$class_10892>> list) {
            this.selectors = list;
        }

        @Override
        public Object getEqualityGroup(BlockState state) {
            IntList intList = new IntArrayList();

            for (int i = 0; i < this.selectors.size(); i++) {
                if (this.selectors.get(i).condition.test(state)) {
                    intList.add(i);
                }
            }

            @Environment(EnvType.CLIENT)
            record EqualityGroup(class_10895.MultipartUnbakedModel model, IntList selectors) {
            }

            return new EqualityGroup(this, intList);
        }

        @Override
        public void resolve(ResolvableModel.Resolver resolver) {
            this.selectors.forEach(selector -> selector.model.resolve(resolver));
        }

        @Override
        public BakedModel bake(BlockState blockState, Baker baker) {
            class_10895.MultipartBakedModel multipartBakedModel = baker.method_68549(this.field_57952);
            return new class_10895(multipartBakedModel, blockState);
        }
    }

    @Environment(EnvType.CLIENT)
    public record Selector<T>(Predicate<BlockState> condition, T model) {
        public <S> class_10895.Selector<S> method_68527(S object) {
            return new class_10895.Selector<>(this.condition, object);
        }
    }
}

