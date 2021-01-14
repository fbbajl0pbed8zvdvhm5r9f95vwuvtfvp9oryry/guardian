package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.SquidModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Squid;

@Environment(EnvType.CLIENT)
public class SquidRenderer extends MobRenderer<Squid, SquidModel<Squid>> {
    private static final ResourceLocation SQUID_LOCATION = new ResourceLocation("textures/entity/squid.png");

    public SquidRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new SquidModel<>(), 0.7F);
    }

    /**
     * Returns the location of an entity's texture.
     */
    public ResourceLocation getTextureLocation(Squid entity) {
        return SQUID_LOCATION;
    }

    protected void setupRotations(Squid entityLiving, PoseStack matrixStack, float ageInTicks, float rotationYaw, float partialTicks) {
        float f = Mth.lerp(partialTicks, entityLiving.xBodyRotO, entityLiving.xBodyRot);
        float g = Mth.lerp(partialTicks, entityLiving.zBodyRotO, entityLiving.zBodyRot);
        matrixStack.translate(0.0, 0.5, 0.0);
        matrixStack.mulPose(Vector3f.YP.rotationDegrees(180.0F - rotationYaw));
        matrixStack.mulPose(Vector3f.XP.rotationDegrees(f));
        matrixStack.mulPose(Vector3f.YP.rotationDegrees(g));
        matrixStack.translate(0.0, -1.2F, 0.0);
    }

    /**
     * Defines what float the third param in setRotationAngles of ModelBase is
     */
    protected float getBob(Squid livingBase, float partialTicks) {
        return Mth.lerp(partialTicks, livingBase.oldTentacleAngle, livingBase.tentacleAngle);
    }
}

