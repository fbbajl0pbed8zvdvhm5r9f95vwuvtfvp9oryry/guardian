package net.minecraft.client.renderer.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.GhastModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.GhastRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.AngryGhast;

@Environment(EnvType.CLIENT)
public class AngryGhastRenderer extends MobRenderer<AngryGhast, GhastRenderState, GhastModel> {
    private static final ResourceLocation GHAST_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/angry_ghast/ghast.png");
    private static final ResourceLocation GHAST_SHOOTING_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/angry_ghast/ghast_shooting.png");

    public AngryGhastRenderer(EntityRendererProvider.Context context) {
        super(context, new GhastModel(context.bakeLayer(ModelLayers.GHAST)), 1.5F);
    }

    public ResourceLocation getTextureLocation(GhastRenderState ghastRenderState) {
        return ghastRenderState.isCharging ? GHAST_SHOOTING_LOCATION : GHAST_LOCATION;
    }

    public GhastRenderState createRenderState() {
        return new GhastRenderState();
    }

    public void extractRenderState(AngryGhast angryGhast, GhastRenderState ghastRenderState, float f) {
        super.extractRenderState(angryGhast, ghastRenderState, f);
        ghastRenderState.isCharging = angryGhast.isCharging();
    }
}

