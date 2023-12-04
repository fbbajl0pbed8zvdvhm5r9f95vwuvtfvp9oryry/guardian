package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.BreezeModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.breeze.Breeze;

@Environment(EnvType.CLIENT)
public class BreezeEyesLayer extends RenderLayer<Breeze, BreezeModel<Breeze>> {
    private final ResourceLocation textureLoc;
    private final BreezeModel<Breeze> model;

    public BreezeEyesLayer(RenderLayerParent<Breeze, BreezeModel<Breeze>> renderer, EntityModelSet models, ResourceLocation textureLoc) {
        super(renderer);
        this.model = new BreezeModel<>(models.bakeLayer(ModelLayers.BREEZE_EYES));
        this.textureLoc = textureLoc;
    }

    public void render(
        PoseStack poseStack,
        MultiBufferSource buffer,
        int packedLight,
        Breeze livingEntity,
        float limbSwing,
        float limbSwingAmount,
        float partialTick,
        float ageInTicks,
        float netHeadYaw,
        float headPitch
    ) {
        this.model.prepareMobModel(livingEntity, limbSwing, limbSwingAmount, partialTick);
        this.getParentModel().copyPropertiesTo(this.model);
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.breezeEyes(this.textureLoc));
        this.model.setupAnim(livingEntity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        this.model.root().render(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
    }

    protected ResourceLocation getTextureLocation(Breeze entity) {
        return this.textureLoc;
    }
}

