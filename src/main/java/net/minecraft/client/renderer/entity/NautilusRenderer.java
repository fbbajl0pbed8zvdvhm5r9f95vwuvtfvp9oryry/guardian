package net.minecraft.client.renderer.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.NautilusArmorModel;
import net.minecraft.client.model.NautilusModel;
import net.minecraft.client.model.NautilusSaddleModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.SimpleEquipmentLayer;
import net.minecraft.client.renderer.entity.state.NautilusRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;

@Environment(EnvType.CLIENT)
public class NautilusRenderer<T extends AbstractNautilus> extends AgeableMobRenderer<T, NautilusRenderState, NautilusModel> {
    private final ResourceLocation texture;
    private final ResourceLocation babyTexture;

    public NautilusRenderer(EntityRendererProvider.Context context, NautilusRenderer.Type type) {
        super(context, new NautilusModel(context.bakeLayer(type.model)), new NautilusModel(context.bakeLayer(type.babyModel)), 0.7F);
        this.addLayer(
            new SimpleEquipmentLayer<>(
                this,
                context.getEquipmentRenderer(),
                EquipmentClientInfo.LayerType.NAUTILUS_BODY,
                nautilusRenderState -> nautilusRenderState.bodyArmorItem,
                new NautilusArmorModel(context.bakeLayer(ModelLayers.NAUTILUS_ARMOR)),
                null
            )
        );
        this.addLayer(
            new SimpleEquipmentLayer<>(
                this,
                context.getEquipmentRenderer(),
                EquipmentClientInfo.LayerType.NAUTILUS_SADDLE,
                nautilusRenderState -> nautilusRenderState.saddle,
                new NautilusSaddleModel(context.bakeLayer(ModelLayers.NAUTILUS_SADDLE)),
                null
            )
        );
        this.texture = type.texture;
        this.babyTexture = type.babyTexture;
    }

    public ResourceLocation getTextureLocation(NautilusRenderState nautilusRenderState) {
        return nautilusRenderState.isBaby ? this.babyTexture : this.texture;
    }

    public NautilusRenderState createRenderState() {
        return new NautilusRenderState();
    }

    public void extractRenderState(T abstractNautilus, NautilusRenderState nautilusRenderState, float f) {
        super.extractRenderState(abstractNautilus, nautilusRenderState, f);
        nautilusRenderState.saddle = abstractNautilus.getItemBySlot(EquipmentSlot.SADDLE).copy();
        nautilusRenderState.bodyArmorItem = abstractNautilus.getBodyArmorItem().copy();
    }

    @Environment(EnvType.CLIENT)
    public enum Type {
        NAUTILUS(
            ResourceLocation.withDefaultNamespace("textures/entity/nautilus/nautilus.png"),
            ResourceLocation.withDefaultNamespace("textures/entity/nautilus/nautilus_baby.png"),
            ModelLayers.NAUTILUS,
            ModelLayers.NAUTILUS_BABY
        ),
        ZOMBIE_NAUTILUS(
            ResourceLocation.withDefaultNamespace("textures/entity/nautilus/zombie_nautilus.png"),
            ResourceLocation.withDefaultNamespace("textures/entity/nautilus/zombie_nautilus.png"),
            ModelLayers.ZOMBIE_NAUTILUS,
            ModelLayers.ZOMBIE_NAUTILUS
        );

        final ResourceLocation texture;
        final ResourceLocation babyTexture;
        final ModelLayerLocation model;
        final ModelLayerLocation babyModel;

        Type(
            final ResourceLocation resourceLocation,
            final ResourceLocation resourceLocation2,
            final ModelLayerLocation modelLayerLocation,
            final ModelLayerLocation modelLayerLocation2
        ) {
            this.texture = resourceLocation;
            this.babyTexture = resourceLocation2;
            this.model = modelLayerLocation;
            this.babyModel = modelLayerLocation2;
        }
    }
}

