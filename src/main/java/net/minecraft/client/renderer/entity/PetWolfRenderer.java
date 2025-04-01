package net.minecraft.client.renderer.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.WolfModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.WolfArmorLayer;
import net.minecraft.client.renderer.entity.layers.WolfCollarLayer;
import net.minecraft.client.renderer.entity.layers.WolfHeldItemLayer;
import net.minecraft.client.renderer.entity.state.HoldingEntityRenderState;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.pets.PetWolf;

@Environment(EnvType.CLIENT)
public class PetWolfRenderer extends AgeableMobRenderer<PetWolf, WolfRenderState, WolfModel> {
    public PetWolfRenderer(EntityRendererProvider.Context context) {
        super(context, new WolfModel(context.bakeLayer(ModelLayers.WOLF)), new WolfModel(context.bakeLayer(ModelLayers.WOLF_BABY)), 0.5F);
        this.addLayer(new WolfArmorLayer(this, context.getModelSet(), context.getEquipmentRenderer()));
        this.addLayer(new WolfCollarLayer(this));
        this.addLayer(new WolfHeldItemLayer(this));
    }

    protected int getModelTint(WolfRenderState wolfRenderState) {
        float f = wolfRenderState.wetShade;
        return f == 1.0F ? -1 : ARGB.colorFromFloat(1.0F, f, f, f);
    }

    public ResourceLocation getTextureLocation(WolfRenderState wolfRenderState) {
        return wolfRenderState.texture;
    }

    public WolfRenderState createRenderState() {
        return new WolfRenderState();
    }

    public void extractRenderState(PetWolf petWolf, WolfRenderState wolfRenderState, float f) {
        super.extractRenderState(petWolf, wolfRenderState, f);
        HoldingEntityRenderState.extractHoldingEntityRenderState(petWolf, wolfRenderState, this.itemModelResolver);
        wolfRenderState.isAngry = petWolf.isAngry();
        wolfRenderState.isSitting = petWolf.isInSittingPose();
        wolfRenderState.headRollAngle = petWolf.getHeadRollAngle(f);
        wolfRenderState.shakeAnim = petWolf.getShakeAnim(f);
        wolfRenderState.texture = petWolf.getTexture();
        wolfRenderState.wetShade = petWolf.getWetShade(f);
        wolfRenderState.collarColor = petWolf.isTame() ? petWolf.getCollarColor() : null;
        wolfRenderState.bodyArmorItem = petWolf.getBodyArmorItem().copy();
    }
}

