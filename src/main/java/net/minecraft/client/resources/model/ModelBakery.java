package net.minecraft.client.resources.model;

import com.mojang.logging.LogUtils;
import com.mojang.math.Transformation;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.UnbakedBlockStateModel;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.MissingItemModel;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class ModelBakery {
    public static final Material FIRE_0 = new Material(TextureAtlas.LOCATION_BLOCKS, ResourceLocation.withDefaultNamespace("block/fire_0"));
    public static final Material FIRE_1 = new Material(TextureAtlas.LOCATION_BLOCKS, ResourceLocation.withDefaultNamespace("block/fire_1"));
    public static final Material LAVA_FLOW = new Material(TextureAtlas.LOCATION_BLOCKS, ResourceLocation.withDefaultNamespace("block/lava_flow"));
    public static final Material WATER_FLOW = new Material(TextureAtlas.LOCATION_BLOCKS, ResourceLocation.withDefaultNamespace("block/water_flow"));
    public static final Material WATER_OVERLAY = new Material(TextureAtlas.LOCATION_BLOCKS, ResourceLocation.withDefaultNamespace("block/water_overlay"));
    public static final Material BANNER_BASE = new Material(Sheets.BANNER_SHEET, ResourceLocation.withDefaultNamespace("entity/banner_base"));
    public static final Material SHIELD_BASE = new Material(Sheets.SHIELD_SHEET, ResourceLocation.withDefaultNamespace("entity/shield_base"));
    public static final Material NO_PATTERN_SHIELD = new Material(Sheets.SHIELD_SHEET, ResourceLocation.withDefaultNamespace("entity/shield_base_nopattern"));
    public static final int DESTROY_STAGE_COUNT = 10;
    public static final List<ResourceLocation> DESTROY_STAGES = IntStream.range(0, 10)
        .mapToObj(i -> ResourceLocation.withDefaultNamespace("block/destroy_stage_" + i))
        .collect(Collectors.toList());
    public static final List<ResourceLocation> BREAKING_LOCATIONS = DESTROY_STAGES.stream()
        .map(resourceLocation -> resourceLocation.withPath(string -> "textures/" + string + ".png"))
        .collect(Collectors.toList());
    public static final List<RenderType> DESTROY_TYPES = BREAKING_LOCATIONS.stream().map(RenderType::crumbling).collect(Collectors.toList());
    static final Logger LOGGER = LogUtils.getLogger();
    private final EntityModelSet entityModelSet;
    final Map<ModelBakery.BakedCacheKey, BakedModel> bakedCache = new HashMap<>();
    private final Map<ModelResourceLocation, UnbakedBlockStateModel> unbakedBlockStateModels;
    private final Map<ResourceLocation, ClientItem> clientInfos;
    final Map<ResourceLocation, UnbakedModel> unbakedPlainModels;
    final UnbakedModel missingModel;

    public ModelBakery(
        EntityModelSet entityModelSet,
        Map<ModelResourceLocation, UnbakedBlockStateModel> map,
        Map<ResourceLocation, ClientItem> map2,
        Map<ResourceLocation, UnbakedModel> map3,
        UnbakedModel unbakedModel
    ) {
        this.entityModelSet = entityModelSet;
        this.unbakedBlockStateModels = map;
        this.clientInfos = map2;
        this.unbakedPlainModels = map3;
        this.missingModel = unbakedModel;
    }

    public ModelBakery.BakingResult bakeModels(ModelBakery.TextureGetter textureGetter) {
        BakedModel bakedModel = UnbakedModel.bakeWithTopModelValues(
            this.missingModel, new ModelBakery.ModelBakerImpl(textureGetter, () -> "missing"), BlockModelRotation.X0_Y0
        );
        Map<ModelResourceLocation, BakedModel> map = new HashMap<>(this.unbakedBlockStateModels.size());
        this.unbakedBlockStateModels.forEach((modelResourceLocation, unbakedBlockStateModel) -> {
            try {
                BakedModel bakedModelx = unbakedBlockStateModel.bake(new ModelBakery.ModelBakerImpl(textureGetter, modelResourceLocation::toString));
                map.put(modelResourceLocation, bakedModelx);
            } catch (Exception exception) {
                LOGGER.warn("Unable to bake model: '{}': {}", modelResourceLocation, exception);
            }
        });
        ItemModel itemModel = new MissingItemModel(bakedModel);
        Map<ResourceLocation, ItemModel> map2 = new HashMap<>(this.clientInfos.size());
        Map<ResourceLocation, ClientItem.Properties> map3 = new HashMap<>(this.clientInfos.size());
        this.clientInfos.forEach((resourceLocation, clientItem) -> {
            ModelDebugName modelDebugName = () -> resourceLocation + "#inventory";
            ModelBakery.ModelBakerImpl modelBakerImpl = new ModelBakery.ModelBakerImpl(textureGetter, modelDebugName);
            ItemModel.BakingContext bakingContext = new ItemModel.BakingContext(modelBakerImpl, this.entityModelSet, itemModel, clientItem.registrySwapper());

            try {
                ItemModel itemModel2 = clientItem.model().bake(bakingContext);
                map2.put(resourceLocation, itemModel2);
                if (!clientItem.properties().equals(ClientItem.Properties.DEFAULT)) {
                    map3.put(resourceLocation, clientItem.properties());
                }
            } catch (Exception exception) {
                LOGGER.warn("Unable to bake item model: '{}'", resourceLocation, exception);
            }
        });
        return new ModelBakery.BakingResult(bakedModel, map, itemModel, map2, map3);
    }

    @Environment(EnvType.CLIENT)
    record BakedCacheKey(ResourceLocation id, Transformation transformation, boolean isUvLocked) {
    }

    @Environment(EnvType.CLIENT)
    public record BakingResult(
        BakedModel missingModel,
        Map<ModelResourceLocation, BakedModel> blockStateModels,
        ItemModel missingItemModel,
        Map<ResourceLocation, ItemModel> itemStackModels,
        Map<ResourceLocation, ClientItem.Properties> itemProperties
    ) {
    }

    @Environment(EnvType.CLIENT)
    class ModelBakerImpl implements ModelBaker {
        private final ModelDebugName rootName;
        private final SpriteGetter modelTextureGetter;

        ModelBakerImpl(final ModelBakery.TextureGetter textureGetter, final ModelDebugName modelDebugName) {
            this.modelTextureGetter = textureGetter.bind(modelDebugName);
            this.rootName = modelDebugName;
        }

        @Override
        public SpriteGetter sprites() {
            return this.modelTextureGetter;
        }

        private UnbakedModel getModel(ResourceLocation resourceLocation) {
            UnbakedModel unbakedModel = ModelBakery.this.unbakedPlainModels.get(resourceLocation);
            if (unbakedModel == null) {
                ModelBakery.LOGGER.warn("Requested a model that was not discovered previously: {}", resourceLocation);
                return ModelBakery.this.missingModel;
            } else {
                return unbakedModel;
            }
        }

        @Override
        public BakedModel bake(ResourceLocation resourceLocation, ModelState modelState) {
            ModelBakery.BakedCacheKey bakedCacheKey = new ModelBakery.BakedCacheKey(resourceLocation, modelState.getRotation(), modelState.isUvLocked());
            BakedModel bakedModel = ModelBakery.this.bakedCache.get(bakedCacheKey);
            if (bakedModel != null) {
                return bakedModel;
            }

            UnbakedModel unbakedModel = this.getModel(resourceLocation);
            BakedModel bakedModel2 = UnbakedModel.bakeWithTopModelValues(unbakedModel, this, modelState);
            ModelBakery.this.bakedCache.put(bakedCacheKey, bakedModel2);
            return bakedModel2;
        }

        @Override
        public ModelDebugName rootName() {
            return this.rootName;
        }
    }

    @Environment(EnvType.CLIENT)
    public interface TextureGetter {
        TextureAtlasSprite get(ModelDebugName modelDebugName, Material material);

        TextureAtlasSprite reportMissingReference(ModelDebugName modelDebugName, String string);

        default SpriteGetter bind(final ModelDebugName modelDebugName) {
            return new SpriteGetter() {
                @Override
                public TextureAtlasSprite get(Material material) {
                    return TextureGetter.this.get(modelDebugName, material);
                }

                @Override
                public TextureAtlasSprite reportMissingReference(String string) {
                    return TextureGetter.this.reportMissingReference(modelDebugName, string);
                }
            };
        }
    }
}

