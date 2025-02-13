package net.minecraft.client.renderer.block.model.multipart;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.block.model.MultiVariant;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.MultiPartBakedModel;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

@Environment(EnvType.CLIENT)
public class MultiPart implements BlockStateModel.Unbaked {
    private final List<MultiPart.InstantiatedSelector> selectors;

    MultiPart(List<MultiPart.InstantiatedSelector> list) {
        this.selectors = list;
    }

    @Override
    public Object visualEqualityGroup(BlockState blockState) {
        IntList intList = new IntArrayList();

        for (int i = 0; i < this.selectors.size(); i++) {
            if (this.selectors.get(i).predicate.test(blockState)) {
                intList.add(i);
            }
        }

        @Environment(EnvType.CLIENT)
        record Key(MultiPart model, IntList selectors) {
        }

        return new Key(this, intList);
    }

    @Override
    public void resolveDependencies(ResolvableModel.Resolver resolver) {
        this.selectors.forEach(instantiatedSelector -> instantiatedSelector.variant.resolveDependencies(resolver));
    }

    @Override
    public BlockStateModel bake(ModelBaker modelBaker) {
        List<MultiPartBakedModel.Selector> list = new ArrayList<>(this.selectors.size());

        for (MultiPart.InstantiatedSelector instantiatedSelector : this.selectors) {
            BlockStateModel blockStateModel = instantiatedSelector.variant.bake(modelBaker);
            list.add(new MultiPartBakedModel.Selector(instantiatedSelector.predicate, blockStateModel));
        }

        return new MultiPartBakedModel(list);
    }

    @Environment(EnvType.CLIENT)
    public record Definition(List<Selector> selectors) {
        public static final Codec<MultiPart.Definition> CODEC = ExtraCodecs.nonEmptyList(Selector.CODEC.listOf())
            .xmap(MultiPart.Definition::new, MultiPart.Definition::selectors);

        public MultiPart instantiate(StateDefinition<Block, BlockState> stateDefinition) {
            List<MultiPart.InstantiatedSelector> list = new ArrayList<>(this.selectors.size());

            for (Selector selector : this.selectors) {
                list.add(new MultiPart.InstantiatedSelector(selector.instantiate(stateDefinition), selector.variant()));
            }

            return new MultiPart(list);
        }
    }

    @Environment(EnvType.CLIENT)
    record InstantiatedSelector(Predicate<BlockState> predicate, MultiVariant variant) {
    }
}

