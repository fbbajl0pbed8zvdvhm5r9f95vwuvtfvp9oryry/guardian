package net.minecraft.client.renderer.item;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.color.item.ItemTintSources;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

@Environment(EnvType.CLIENT)
public class BlockModelWrapper implements ItemModel {
    private final BakedModel model;
    private final List<ItemTintSource> tints;

    BlockModelWrapper(BakedModel bakedModel, List<ItemTintSource> list) {
        this.model = bakedModel;
        this.tints = list;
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
            layerRenderState.setFoilType(hasSpecialAnimatedTexture(itemStack) ? ItemStackRenderState.FoilType.SPECIAL : ItemStackRenderState.FoilType.STANDARD);
        }

        int j = this.tints.size();
        int[] is = layerRenderState.prepareTintLayers(j);

        for (int k = 0; k < j; k++) {
            is[k] = this.tints.get(k).calculate(itemStack, clientLevel, livingEntity);
        }

        RenderType renderType = ItemBlockRenderTypes.getRenderType(itemStack);
        layerRenderState.setupBlockModel(this.model, renderType);
    }

    private static boolean hasSpecialAnimatedTexture(ItemStack itemStack) {
        return itemStack.is(ItemTags.COMPASSES) || itemStack.is(Items.CLOCK);
    }

    @Environment(EnvType.CLIENT)
    public record Unbaked(ResourceLocation model, List<ItemTintSource> tints) implements ItemModel.Unbaked {
        public static final MapCodec<BlockModelWrapper.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    ResourceLocation.CODEC.fieldOf("model").forGetter(BlockModelWrapper.Unbaked::model),
                    ItemTintSources.CODEC.listOf().optionalFieldOf("tints", List.of()).forGetter(BlockModelWrapper.Unbaked::tints)
                )
                .apply(instance, BlockModelWrapper.Unbaked::new)
        );

        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            resolver.resolve(this.model);
        }

        @Override
        public ItemModel bake(ItemModel.BakingContext bakingContext) {
            BakedModel bakedModel = bakingContext.bake(this.model);
            return new BlockModelWrapper(bakedModel, this.tints);
        }

        @Override
        public MapCodec<BlockModelWrapper.Unbaked> type() {
            return MAP_CODEC;
        }
    }
}

