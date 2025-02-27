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
import net.minecraft.client.render.model.Baker;
import net.minecraft.client.render.model.BlockModelPart;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.client.render.model.ResolvableModel;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.math.random.Random;

@Environment(EnvType.CLIENT)
public class class_10895 implements BlockStateModel {
    private final class_10895.MultipartBakedModel field_57948;
    private final BlockState field_57949;
    @Nullable
    private List<BlockStateModel> field_57950;

    class_10895(class_10895.MultipartBakedModel multipartBakedModel, BlockState blockState) {
        this.field_57948 = multipartBakedModel;
        this.field_57949 = blockState;
    }

    @Override
    public Sprite particleSprite() {
        return this.field_57948.particleSprite;
    }

    @Override
    public void addParts(Random random, List<BlockModelPart> parts) {
        if (this.field_57950 == null) {
            this.field_57950 = this.field_57948.method_68528(this.field_57949);
        }

        long l = random.nextLong();

        for (BlockStateModel blockStateModel : this.field_57950) {
            random.setSeed(l);
            blockStateModel.addParts(random, parts);
        }
    }

    @Environment(EnvType.CLIENT)
    static final class MultipartBakedModel {
        private final List<class_10895.Selector<BlockStateModel>> selectors;
        final Sprite particleSprite;
        private final Map<BitSet, List<BlockStateModel>> field_57951 = new ConcurrentHashMap<>();

        private static BlockStateModel getFirst(List<class_10895.Selector<BlockStateModel>> selectors) {
            if (selectors.isEmpty()) {
                throw new IllegalArgumentException("Model must have at least one selector");
            } else {
                return selectors.getFirst().model();
            }
        }

        public MultipartBakedModel(List<class_10895.Selector<BlockStateModel>> selectors) {
            this.selectors = selectors;
            BlockStateModel blockStateModel = getFirst(selectors);
            this.particleSprite = blockStateModel.particleSprite();
        }

        public List<BlockStateModel> method_68528(BlockState blockState) {
            BitSet bitSet = new BitSet();

            for (int i = 0; i < this.selectors.size(); i++) {
                if (this.selectors.get(i).condition.test(blockState)) {
                    bitSet.set(i);
                }
            }

            return this.field_57951.computeIfAbsent(bitSet, bitSetx -> {
                Builder<BlockStateModel> builder = ImmutableList.builder();

                for (int ix = 0; ix < this.selectors.size(); ix++) {
                    if (bitSetx.get(ix)) {
                        builder.add((BlockStateModel)this.selectors.get(ix).model);
                    }
                }

                return builder.build();
            });
        }
    }

    @Environment(EnvType.CLIENT)
    public static class MultipartUnbakedModel implements BlockStateModel.UnbakedGrouped {
        final List<class_10895.Selector<BlockStateModel.Unbaked>> selectors;
        private final Baker.ResolvableCacheKey<class_10895.MultipartBakedModel> field_57952 = new Baker.ResolvableCacheKey<class_10895.MultipartBakedModel>() {
            public class_10895.MultipartBakedModel compute(Baker baker) {
                Builder<class_10895.Selector<BlockStateModel>> builder = ImmutableList.builderWithExpectedSize(MultipartUnbakedModel.this.selectors.size());

                for (class_10895.Selector<BlockStateModel.Unbaked> selector : MultipartUnbakedModel.this.selectors) {
                    builder.add(selector.method_68527(selector.model.getModel(baker)));
                }

                return new class_10895.MultipartBakedModel(builder.build());
            }
        };

        public MultipartUnbakedModel(List<class_10895.Selector<BlockStateModel.Unbaked>> list) {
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
        public BlockStateModel getModel(BlockState state, Baker baker) {
            class_10895.MultipartBakedModel multipartBakedModel = baker.compute(this.field_57952);
            return new class_10895(multipartBakedModel, state);
        }
    }

    @Environment(EnvType.CLIENT)
    public record Selector<T>(Predicate<BlockState> condition, T model) {
        public <S> class_10895.Selector<S> method_68527(S object) {
            return new class_10895.Selector<>(this.condition, object);
        }
    }
}

