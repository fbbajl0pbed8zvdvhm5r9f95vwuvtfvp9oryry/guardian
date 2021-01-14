package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.TropicalFishModelA;
import net.minecraft.client.model.TropicalFishModelB;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.world.entity.animal.TropicalFish;

@Environment(EnvType.CLIENT)
public class TropicalFishPatternLayer extends RenderLayer<TropicalFish, EntityModel<TropicalFish>> {
    private final TropicalFishModelA<TropicalFish> modelA = new TropicalFishModelA<>(0.008F);
    private final TropicalFishModelB<TropicalFish> modelB = new TropicalFishModelB<>(0.008F);

    public TropicalFishPatternLayer(RenderLayerParent<TropicalFish, EntityModel<TropicalFish>> renderLayerParent) {
        super(renderLayerParent);
    }

    public void render(
        PoseStack matrixStack,
        MultiBufferSource buffer,
        int packedLight,
        TropicalFish livingEntity,
        float limbSwing,
        float limbSwingAmount,
        float partialTicks,
        float ageInTicks,
        float netHeadYaw,
        float headPitch
    ) {
        EntityModel<TropicalFish> entityModel = livingEntity.getBaseVariant() == 0 ? this.modelA : this.modelB;
        float[] fs = livingEntity.getPatternColor();
        coloredCutoutModelCopyLayerRender(
            this.getParentModel(),
            entityModel,
            livingEntity.getPatternTextureLocation(),
            matrixStack,
            buffer,
            packedLight,
            livingEntity,
            limbSwing,
            limbSwingAmount,
            ageInTicks,
            netHeadYaw,
            headPitch,
            partialTicks,
            fs[0],
            fs[1],
            fs[2]
        );
    }
}

