package net.minecraft.client.renderer.block.dispatch;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;

@Environment(EnvType.CLIENT)
public class WeightedVariants implements BlockStateModel {
    private final WeightedList<BlockStateModel> list;
    private final Material.Baked particleMaterial;
    private final boolean hasTranslucency;

    public WeightedVariants(final WeightedList<BlockStateModel> list) {
        this.list = list;
        BlockStateModel firstModel = list.unwrap().getFirst().value();
        this.particleMaterial = firstModel.particleMaterial();
        this.hasTranslucency = hasTranslucency(list);
    }

    private static boolean hasTranslucency(final WeightedList<BlockStateModel> list) {
        for (Weighted<BlockStateModel> entry : list.unwrap()) {
            if (entry.value().hasTranslucency()) {
                return true;
            }
        }

        return false;
    }

    @Override
    public Material.Baked particleMaterial() {
        return this.particleMaterial;
    }

    @Override
    public boolean hasTranslucency() {
        return this.hasTranslucency;
    }

    @Override
    public void collectParts(final RandomSource random, final List<BlockStateModelPart> output) {
        this.list.getRandomOrThrow(random).collectParts(random, output);
    }

    @Environment(EnvType.CLIENT)
    public record Unbaked(WeightedList<BlockStateModel.Unbaked> entries) implements BlockStateModel.Unbaked {
        @Override
        public BlockStateModel bake(final ModelBaker modelBakery) {
            return new WeightedVariants(this.entries.map(m -> m.bake(modelBakery)));
        }

        @Override
        public void resolveDependencies(final ResolvableModel.Resolver resolver) {
            this.entries.unwrap().forEach(v -> v.value().resolveDependencies(resolver));
        }
    }
}

