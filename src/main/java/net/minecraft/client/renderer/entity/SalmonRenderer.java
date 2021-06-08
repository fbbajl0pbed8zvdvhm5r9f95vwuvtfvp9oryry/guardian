package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.SalmonModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Salmon;

@Environment(EnvType.CLIENT)
public class SalmonRenderer extends MobRenderer<Salmon, SalmonModel<Salmon>> {
    private static final ResourceLocation SALMON_LOCATION = new ResourceLocation("textures/entity/fish/salmon.png");

    public SalmonRenderer(EntityRendererProvider.Context context) {
        super(context, new SalmonModel<>(context.bakeLayer(ModelLayers.SALMON)), 0.4F);
    }

    /**
     * Returns the location of an entity's texture.
     */
    public ResourceLocation getTextureLocation(Salmon entity) {
        return SALMON_LOCATION;
    }

    protected void setupRotations(Salmon entityLiving, PoseStack matrixStack, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStack, ageInTicks, rotationYaw, partialTicks);
        float f = 1.0F;
        float g = 1.0F;
        if (!entityLiving.isInWater()) {
            f = 1.3F;
            g = 1.7F;
        }

        float h = f * 4.3F * Mth.sin(g * 0.6F * ageInTicks);
        matrixStack.mulPose(Vector3f.YP.rotationDegrees(h));
        matrixStack.translate(0.0, 0.0, -0.4F);
        if (!entityLiving.isInWater()) {
            matrixStack.translate(0.2F, 0.1F, 0.0);
            matrixStack.mulPose(Vector3f.ZP.rotationDegrees(90.0F));
        }
    }
}

