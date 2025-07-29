package net.minecraft.client.renderer.entity;

import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.CopperGolemModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.LivingEntityEmissiveLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.CopperGolemRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.coppergolem.CopperGolem;
import net.minecraft.world.entity.animal.coppergolem.CopperGolemOxidationLevels;

@Environment(EnvType.CLIENT)
public class CopperGolemRenderer extends MobRenderer<CopperGolem, CopperGolemRenderState, CopperGolemModel> {
    public CopperGolemRenderer(EntityRendererProvider.Context context) {
        super(context, new CopperGolemModel(context.bakeLayer(ModelLayers.COPPER_GOLEM)), 0.5F);
        this.addLayer(
            new LivingEntityEmissiveLayer<>(
                this,
                getEyeTextureLocationProvider(),
                (copperGolemRenderState, f) -> 1.0F,
                new CopperGolemModel(context.bakeLayer(ModelLayers.COPPER_GOLEM)),
                RenderType::eyes,
                true
            )
        );
        this.addLayer(new ItemInHandLayer<>(this));
    }

    public ResourceLocation getTextureLocation(CopperGolemRenderState copperGolemRenderState) {
        return CopperGolemOxidationLevels.getOxidationLevel(copperGolemRenderState.weathering).texture();
    }

    private static Function<CopperGolemRenderState, ResourceLocation> getEyeTextureLocationProvider() {
        return copperGolemRenderState -> CopperGolemOxidationLevels.getOxidationLevel(copperGolemRenderState.weathering).eyeTexture();
    }

    public CopperGolemRenderState createRenderState() {
        return new CopperGolemRenderState();
    }

    public void extractRenderState(CopperGolem copperGolem, CopperGolemRenderState copperGolemRenderState, float f) {
        super.extractRenderState(copperGolem, copperGolemRenderState, f);
        ArmedEntityRenderState.extractArmedEntityRenderState(copperGolem, copperGolemRenderState, this.itemModelResolver);
        copperGolemRenderState.weathering = copperGolem.getWeatherState();
        copperGolemRenderState.copperGolemState = copperGolem.getState();
        copperGolemRenderState.walkAnimationState.copyFrom(copperGolem.getWalkAnimationState());
        copperGolemRenderState.walkWithItemAnimationState.copyFrom(copperGolem.getWalkWithItemAnimationState());
        copperGolemRenderState.idleAnimationState.copyFrom(copperGolem.getIdleAnimationState());
        copperGolemRenderState.interactionGetItem.copyFrom(copperGolem.getInteractionGetItemAnimationState());
        copperGolemRenderState.interactionGetNoItem.copyFrom(copperGolem.getInteractionGetNoItemAnimationState());
        copperGolemRenderState.interactionDropItem.copyFrom(copperGolem.getInteractionDropItemAnimationState());
        copperGolemRenderState.interactionDropNoItem.copyFrom(copperGolem.getInteractionDropNoItemAnimationState());
    }
}

