package net.minecraft.client.render.model;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.model.json.MultipartModelComponent;
import net.minecraft.client.render.model.json.WeightedUnbakedModel;
import net.minecraft.state.StateManager;
import net.minecraft.util.dynamic.Codecs;

@Environment(EnvType.CLIENT)
public class MultipartUnbakedModel implements BakedModel.GroupableModel {
    private final List<MultipartUnbakedModel.Selector> selectors;

    MultipartUnbakedModel(List<MultipartUnbakedModel.Selector> selectors) {
        this.selectors = selectors;
    }

    @Override
    public Object getEqualityGroup(BlockState state) {
        IntList intList = new IntArrayList();

        for (int i = 0; i < this.selectors.size(); i++) {
            if (this.selectors.get(i).predicate.test(state)) {
                intList.add(i);
            }
        }

        @Environment(EnvType.CLIENT)
        record EqualityGroup(MultipartUnbakedModel model, IntList selectors) {
        }

        return new EqualityGroup(this, intList);
    }

    @Override
    public void resolve(ResolvableModel.Resolver resolver) {
        this.selectors.forEach(selector -> selector.variant.resolve(resolver));
    }

    @Override
    public BakedModel bake(Baker baker) {
        List<MultipartBakedModel.Selector> list = new ArrayList<>(this.selectors.size());

        for (MultipartUnbakedModel.Selector selector : this.selectors) {
            BakedModel bakedModel = selector.variant.bake(baker);
            list.add(new MultipartBakedModel.Selector(selector.predicate, bakedModel));
        }

        return new MultipartBakedModel(list);
    }

    @Environment(EnvType.CLIENT)
    record Selector(Predicate<BlockState> predicate, WeightedUnbakedModel variant) {
    }

    @Environment(EnvType.CLIENT)
    public record Serialized(List<MultipartModelComponent> selectors) {
        public static final Codec<MultipartUnbakedModel.Serialized> CODEC = Codecs.nonEmptyList(MultipartModelComponent.CODEC.listOf())
            .xmap(MultipartUnbakedModel.Serialized::new, MultipartUnbakedModel.Serialized::selectors);

        public MultipartUnbakedModel toModel(StateManager<Block, BlockState> stateManager) {
            List<MultipartUnbakedModel.Selector> list = new ArrayList<>(this.selectors.size());

            for (MultipartModelComponent multipartModelComponent : this.selectors) {
                list.add(new MultipartUnbakedModel.Selector(multipartModelComponent.init(stateManager), multipartModelComponent.model()));
            }

            return new MultipartUnbakedModel(list);
        }
    }
}

