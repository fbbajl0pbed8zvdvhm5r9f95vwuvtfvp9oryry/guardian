package net.minecraft.client.renderer.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.FrogModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.FrogRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.pets.PetFrog;

@Environment(EnvType.CLIENT)
public class PetFrogRenderer extends MobRenderer<PetFrog, FrogRenderState, FrogModel> {
    public PetFrogRenderer(EntityRendererProvider.Context context) {
        super(context, new FrogModel(context.bakeLayer(ModelLayers.FROG)), 0.3F);
    }

    public ResourceLocation getTextureLocation(FrogRenderState frogRenderState) {
        return frogRenderState.texture;
    }

    public FrogRenderState createRenderState() {
        return new FrogRenderState();
    }

    public void extractRenderState(PetFrog petFrog, FrogRenderState frogRenderState, float f) {
        super.extractRenderState(petFrog, frogRenderState, f);
        frogRenderState.isSwimming = petFrog.isInWater();
        frogRenderState.jumpAnimationState.copyFrom(petFrog.jumpAnimationState);
        frogRenderState.croakAnimationState.copyFrom(petFrog.croakAnimationState);
        frogRenderState.tongueAnimationState.copyFrom(petFrog.tongueAnimationState);
        frogRenderState.swimIdleAnimationState.copyFrom(petFrog.swimIdleAnimationState);
        frogRenderState.texture = petFrog.getVariant().value().assetInfo().texturePath();
    }
}

