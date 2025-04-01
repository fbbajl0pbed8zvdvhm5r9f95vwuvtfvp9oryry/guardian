package net.minecraft.client.renderer.item;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.TextureSlots;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class SpecialModelWrapper<T> implements ItemModel {
    private static final Vector3f[] EXTENTS = new Vector3f[]{
        new Vector3f(0.0F, 0.0F, 0.0F),
        new Vector3f(0.0F, 0.0F, 1.0F),
        new Vector3f(0.0F, 1.0F, 1.0F),
        new Vector3f(0.0F, 1.0F, 0.0F),
        new Vector3f(1.0F, 1.0F, 0.0F),
        new Vector3f(1.0F, 1.0F, 1.0F),
        new Vector3f(1.0F, 0.0F, 1.0F),
        new Vector3f(1.0F, 0.0F, 0.0F)
    };
    private final SpecialModelRenderer<T> specialRenderer;
    private final ModelRenderProperties properties;

    public SpecialModelWrapper(SpecialModelRenderer<T> specialModelRenderer, ModelRenderProperties modelRenderProperties) {
        this.specialRenderer = specialModelRenderer;
        this.properties = modelRenderProperties;
    }

    @Override
    public void update(
        ItemStackRenderState itemStackRenderState,
        ItemStack itemStack,
        ItemModelResolver itemModelResolver,
        ItemDisplayContext itemDisplayContext,
        @Nullable ClientLevel clientLevel,
        @Nullable LivingEntity livingEntity,
        int i
    ) {
        ItemStackRenderState.LayerRenderState layerRenderState = itemStackRenderState.newLayer();
        if (itemStack.hasFoil()) {
            layerRenderState.setFoilType(ItemStackRenderState.FoilType.STANDARD);
        }

        if (itemStack.has(DataComponents.MINE_COMPLETED)) {
            if (itemStack.get(DataComponents.MINE_COMPLETED)) {
                layerRenderState.setFoilType(ItemStackRenderState.FoilType.WON);
            } else {
                layerRenderState.setFoilType(ItemStackRenderState.FoilType.LOST);
            }
        }

        layerRenderState.setExtents(() -> EXTENTS);
        layerRenderState.setupSpecialModel(this.specialRenderer, this.specialRenderer.extractArgument(itemStack));
        this.properties.applyToLayer(layerRenderState, itemDisplayContext);
    }

    @Environment(EnvType.CLIENT)
    public record Unbaked(ResourceLocation base, SpecialModelRenderer.Unbaked specialModel) implements ItemModel.Unbaked {
        public static final MapCodec<SpecialModelWrapper.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    ResourceLocation.CODEC.fieldOf("base").forGetter(SpecialModelWrapper.Unbaked::base),
                    SpecialModelRenderers.CODEC.fieldOf("model").forGetter(SpecialModelWrapper.Unbaked::specialModel)
                )
                .apply(instance, SpecialModelWrapper.Unbaked::new)
        );

        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            resolver.markDependency(this.base);
        }

        @Override
        public ItemModel bake(ItemModel.BakingContext bakingContext) {
            SpecialModelRenderer<?> specialModelRenderer = this.specialModel.bake(bakingContext.entityModelSet());
            if (specialModelRenderer == null) {
                return bakingContext.missingItemModel();
            }

            ModelRenderProperties modelRenderProperties = this.getProperties(bakingContext);
            return new SpecialModelWrapper<>(specialModelRenderer, modelRenderProperties);
        }

        private ModelRenderProperties getProperties(ItemModel.BakingContext bakingContext) {
            ModelBaker modelBaker = bakingContext.blockModelBaker();
            ResolvedModel resolvedModel = modelBaker.getModel(this.base);
            TextureSlots textureSlots = resolvedModel.getTopTextureSlots();
            return ModelRenderProperties.fromResolvedModel(modelBaker, resolvedModel, textureSlots);
        }

        @Override
        public MapCodec<SpecialModelWrapper.Unbaked> type() {
            return MAP_CODEC;
        }
    }
}

