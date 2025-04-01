package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.CreeperPowerLayer;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.pets.PetCreeper;

@Environment(EnvType.CLIENT)
public class PetCreeperRenderer extends MobRenderer<PetCreeper, CreeperRenderState, CreeperModel> {
    private static final ResourceLocation CREEPER_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/creeper/creeper.png");

    public PetCreeperRenderer(EntityRendererProvider.Context context) {
        super(context, new CreeperModel(context.bakeLayer(ModelLayers.CREEPER)), 0.2F);
        this.addLayer(new CreeperPowerLayer(this, context.getModelSet()));
    }

    protected void scale(CreeperRenderState creeperRenderState, PoseStack poseStack) {
        poseStack.scale(0.5F, 0.5F, 0.5F);
    }

    public ResourceLocation getTextureLocation(CreeperRenderState creeperRenderState) {
        return CREEPER_LOCATION;
    }

    public CreeperRenderState createRenderState() {
        return new CreeperRenderState();
    }

    public void extractRenderState(PetCreeper petCreeper, CreeperRenderState creeperRenderState, float f) {
        super.extractRenderState(petCreeper, creeperRenderState, f);
    }
}

