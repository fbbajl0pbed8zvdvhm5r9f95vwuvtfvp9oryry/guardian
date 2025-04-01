package net.minecraft.client.renderer.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.ArmadilloModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.ArmadilloRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.pets.PetArmadillo;

@Environment(EnvType.CLIENT)
public class PetArmadilloRenderer extends AgeableMobRenderer<PetArmadillo, ArmadilloRenderState, ArmadilloModel> {
    private static final ResourceLocation ARMADILLO_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/armadillo.png");

    public PetArmadilloRenderer(EntityRendererProvider.Context context) {
        super(context, new ArmadilloModel(context.bakeLayer(ModelLayers.ARMADILLO)), new ArmadilloModel(context.bakeLayer(ModelLayers.ARMADILLO_BABY)), 0.4F);
    }

    public ResourceLocation getTextureLocation(ArmadilloRenderState armadilloRenderState) {
        return ARMADILLO_LOCATION;
    }

    public ArmadilloRenderState createRenderState() {
        return new ArmadilloRenderState();
    }

    public void extractRenderState(PetArmadillo petArmadillo, ArmadilloRenderState armadilloRenderState, float f) {
        super.extractRenderState(petArmadillo, armadilloRenderState, f);
        armadilloRenderState.isHidingInShell = petArmadillo.shouldHideInShell();
        armadilloRenderState.peekAnimationState.copyFrom(petArmadillo.peekAnimationState);
        armadilloRenderState.rollOutAnimationState.copyFrom(petArmadillo.rollOutAnimationState);
        armadilloRenderState.rollUpAnimationState.copyFrom(petArmadillo.rollUpAnimationState);
    }
}

