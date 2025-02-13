package net.minecraft.client.resources.model;

import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public class MultiPartBakedModel implements BlockStateModel {
    private final List<MultiPartBakedModel.Selector> selectors;
    private final boolean useAmbientOcclusion;
    private final TextureAtlasSprite particleIcon;
    private final Map<BlockState, BitSet> selectorCache = new Reference2ObjectOpenHashMap<>();

    private static BlockStateModel getFirstModel(List<MultiPartBakedModel.Selector> list) {
        if (list.isEmpty()) {
            throw new IllegalArgumentException("Model must have at least one selector");
        } else {
            return list.getFirst().model();
        }
    }

    public MultiPartBakedModel(List<MultiPartBakedModel.Selector> list) {
        this.selectors = list;
        BlockStateModel blockStateModel = getFirstModel(list);
        this.useAmbientOcclusion = blockStateModel.useAmbientOcclusion();
        this.particleIcon = blockStateModel.particleIcon();
    }

    @Override
    public boolean useAmbientOcclusion() {
        return this.useAmbientOcclusion;
    }

    @Override
    public TextureAtlasSprite particleIcon() {
        return this.particleIcon;
    }

    @Override
    public List<BakedQuad> getQuads(BlockState blockState, @Nullable Direction direction, RandomSource randomSource) {
        BitSet bitSet = this.selectorCache.get(blockState);
        if (bitSet == null) {
            bitSet = new BitSet();

            for (int i = 0; i < this.selectors.size(); i++) {
                if (this.selectors.get(i).condition.test(blockState)) {
                    bitSet.set(i);
                }
            }

            this.selectorCache.put(blockState, bitSet);
        }

        List<BakedQuad> list = new ArrayList<>();
        long l = randomSource.nextLong();

        for (int j = 0; j < bitSet.length(); j++) {
            if (bitSet.get(j)) {
                randomSource.setSeed(l);
                list.addAll(this.selectors.get(j).model.getQuads(blockState, direction, randomSource));
            }
        }

        return list;
    }

    @Environment(EnvType.CLIENT)
    public record Selector(Predicate<BlockState> condition, BlockStateModel model) {
    }
}

