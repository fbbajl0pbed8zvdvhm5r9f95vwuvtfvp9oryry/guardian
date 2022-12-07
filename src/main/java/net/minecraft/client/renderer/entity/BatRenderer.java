package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.BatModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ambient.Bat;

@Environment(EnvType.CLIENT)
public class BatRenderer extends MobRenderer<Bat, BatModel> {
    private static final ResourceLocation BAT_LOCATION = new ResourceLocation("textures/entity/bat.png");

    public BatRenderer(EntityRendererProvider.Context context) {
        super(context, new BatModel(context.bakeLayer(ModelLayers.BAT)), 0.25F);
    }

    /**
     * Returns the location of an entity's texture.
     */
    public ResourceLocation getTextureLocation(Bat entity) {
        return BAT_LOCATION;
    }

    protected void scale(Bat livingEntity, PoseStack matrixStack, float partialTickTime) {
        matrixStack.scale(0.35F, 0.35F, 0.35F);
    }

    protected void setupRotations(Bat entityLiving, PoseStack matrixStack, float ageInTicks, float rotationYaw, float partialTicks) {
        if (entityLiving.isResting()) {
            matrixStack.translate(0.0F, -0.1F, 0.0F);
        } else {
            matrixStack.translate(0.0F, Mth.cos(ageInTicks * 0.3F) * 0.1F, 0.0F);
        }

        super.setupRotations(entityLiving, matrixStack, ageInTicks, rotationYaw, partialTicks);
    }
}

