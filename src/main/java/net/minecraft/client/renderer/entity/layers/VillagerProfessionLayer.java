package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.io.IOException;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.VillagerLikeModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.VillagerDataHolderRenderState;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.resources.metadata.animation.VillagerMetadataSection;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerType;

@Environment(EnvType.CLIENT)
public class VillagerProfessionLayer<S extends LivingEntityRenderState & VillagerDataHolderRenderState, M extends EntityModel<S> & VillagerLikeModel>
    extends RenderLayer<S, M> {
    private static final Int2ObjectMap<ResourceLocation> LEVEL_LOCATIONS = Util.make(new Int2ObjectOpenHashMap<>(), map -> {
        map.put(1, ResourceLocation.withDefaultNamespace("stone"));
        map.put(2, ResourceLocation.withDefaultNamespace("iron"));
        map.put(3, ResourceLocation.withDefaultNamespace("gold"));
        map.put(4, ResourceLocation.withDefaultNamespace("emerald"));
        map.put(5, ResourceLocation.withDefaultNamespace("diamond"));
    });
    private final Object2ObjectMap<ResourceKey<VillagerType>, VillagerMetadataSection.Hat> typeHatCache = new Object2ObjectOpenHashMap<>();
    private final Object2ObjectMap<ResourceKey<VillagerProfession>, VillagerMetadataSection.Hat> professionHatCache = new Object2ObjectOpenHashMap<>();
    private final ResourceManager resourceManager;
    private final String path;
    private final M noHatModel;
    private final M noHatBabyModel;

    public VillagerProfessionLayer(RenderLayerParent<S, M> renderer, ResourceManager resourceManager, String path, M noHatModel, M noHatBabyModel) {
        super(renderer);
        this.resourceManager = resourceManager;
        this.path = path;
        this.noHatModel = noHatModel;
        this.noHatBabyModel = noHatBabyModel;
    }

    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int i, S livingEntityRenderState, float f, float g) {
        if (!livingEntityRenderState.isInvisible) {
            VillagerData villagerData = livingEntityRenderState.getVillagerData();
            if (villagerData != null) {
                Holder<VillagerType> holder = villagerData.type();
                Holder<VillagerProfession> holder2 = villagerData.profession();
                VillagerMetadataSection.Hat hat = this.getHatData(this.typeHatCache, "type", holder);
                VillagerMetadataSection.Hat hat2 = this.getHatData(this.professionHatCache, "profession", holder2);
                M entityModel = this.getParentModel();
                ResourceLocation resourceLocation = this.getResourceLocation("type", holder);
                boolean bl = hat2 == VillagerMetadataSection.Hat.NONE || hat2 == VillagerMetadataSection.Hat.PARTIAL && hat != VillagerMetadataSection.Hat.FULL;
                M entityModel2 = livingEntityRenderState.isBaby ? this.noHatBabyModel : this.noHatModel;
                renderColoredCutoutModel(bl ? entityModel : entityModel2, resourceLocation, poseStack, submitNodeCollector, i, livingEntityRenderState, -1, 1);
                if (!holder2.is(VillagerProfession.NONE) && !livingEntityRenderState.isBaby) {
                    ResourceLocation resourceLocation2 = this.getResourceLocation("profession", holder2);
                    renderColoredCutoutModel(entityModel, resourceLocation2, poseStack, submitNodeCollector, i, livingEntityRenderState, -1, 2);
                    if (!holder2.is(VillagerProfession.NITWIT)) {
                        ResourceLocation resourceLocation3 = this.getResourceLocation(
                            "profession_level", LEVEL_LOCATIONS.get(Mth.clamp(villagerData.level(), 1, LEVEL_LOCATIONS.size()))
                        );
                        renderColoredCutoutModel(entityModel, resourceLocation3, poseStack, submitNodeCollector, i, livingEntityRenderState, -1, 3);
                    }
                }
            }
        }
    }

    private ResourceLocation getResourceLocation(String folder, ResourceLocation location) {
        return location.withPath(name -> "textures/entity/" + this.path + "/" + folder + "/" + name + ".png");
    }

    private ResourceLocation getResourceLocation(String folder, Holder<?> holder) {
        return holder.unwrapKey().map(key -> this.getResourceLocation(folder, key.location())).orElse(MissingTextureAtlasSprite.getLocation());
    }

    public <K> VillagerMetadataSection.Hat getHatData(Object2ObjectMap<ResourceKey<K>, VillagerMetadataSection.Hat> cache, String folder, Holder<K> key) {
        ResourceKey<K> resourceKey = key.unwrapKey().orElse(null);
        return resourceKey == null
            ? VillagerMetadataSection.Hat.NONE
            : cache.computeIfAbsent(
                resourceKey, object -> this.resourceManager.getResource(this.getResourceLocation(folder, resourceKey.location())).flatMap(resource -> {
                    try {
                        return resource.metadata().getSection(VillagerMetadataSection.TYPE).map(VillagerMetadataSection::hat);
                    } catch (IOException iOException) {
                        return Optional.empty();
                    }
                }).orElse(VillagerMetadataSection.Hat.NONE)
            );
    }
}

