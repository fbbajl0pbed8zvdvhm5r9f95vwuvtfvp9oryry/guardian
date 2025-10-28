package net.minecraft.client.renderer.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Parched;

@Environment(EnvType.CLIENT)
public class ParchedRenderer extends AbstractSkeletonRenderer<Parched, SkeletonRenderState> {
    private static final ResourceLocation PARCHED_SKELETON_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/skeleton/parched.png");

    public ParchedRenderer(EntityRendererProvider.Context context) {
        super(context, ModelLayers.PARCHED, ModelLayers.PARCHED_ARMOR);
    }

    public ResourceLocation getTextureLocation(SkeletonRenderState skeletonRenderState) {
        return PARCHED_SKELETON_LOCATION;
    }

    public SkeletonRenderState createRenderState() {
        return new SkeletonRenderState();
    }
}

