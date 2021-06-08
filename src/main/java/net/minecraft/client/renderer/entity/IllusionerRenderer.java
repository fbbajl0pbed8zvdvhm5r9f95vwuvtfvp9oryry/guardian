package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Illusioner;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class IllusionerRenderer extends IllagerRenderer<Illusioner> {
    private static final ResourceLocation ILLUSIONER = new ResourceLocation("textures/entity/illager/illusioner.png");

    public IllusionerRenderer(EntityRendererProvider.Context context) {
        super(context, new IllagerModel<>(context.bakeLayer(ModelLayers.ILLUSIONER)), 0.5F);
        this.addLayer(
            new ItemInHandLayer<Illusioner, IllagerModel<Illusioner>>(this) {
                public void render(
                    PoseStack matrixStack,
                    MultiBufferSource buffer,
                    int packedLight,
                    Illusioner livingEntity,
                    float limbSwing,
                    float limbSwingAmount,
                    float partialTicks,
                    float ageInTicks,
                    float netHeadYaw,
                    float headPitch
                ) {
                    if (livingEntity.isCastingSpell() || livingEntity.isAggressive()) {
                        super.render(
                            matrixStack, buffer, packedLight, livingEntity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch
                        );
                    }
                }
            }
        );
        this.model.getHat().visible = true;
    }

    /**
     * Returns the location of an entity's texture.
     */
    public ResourceLocation getTextureLocation(Illusioner entity) {
        return ILLUSIONER;
    }

    public void render(Illusioner entity, float entityYaw, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer, int packedLight) {
        if (entity.isInvisible()) {
            Vec3[] vec3s = entity.getIllusionOffsets(partialTicks);
            float f = this.getBob(entity, partialTicks);

            for (int i = 0; i < vec3s.length; i++) {
                matrixStack.pushPose();
                matrixStack.translate(
                    vec3s[i].x + Mth.cos(i + f * 0.5F) * 0.025, vec3s[i].y + Mth.cos(i + f * 0.75F) * 0.0125, vec3s[i].z + Mth.cos(i + f * 0.7F) * 0.025
                );
                super.render(entity, entityYaw, partialTicks, matrixStack, buffer, packedLight);
                matrixStack.popPose();
            }
        } else {
            super.render(entity, entityYaw, partialTicks, matrixStack, buffer, packedLight);
        }
    }

    protected boolean isBodyVisible(Illusioner livingEntity) {
        return true;
    }
}

