package net.minecraft.client.render.entity.feature;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.command.EntityRenderCommandQueue;
import net.minecraft.client.render.entity.model.BreezeEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.LoadedEntityModels;
import net.minecraft.client.render.entity.state.BreezeEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class BreezeEyesFeatureRenderer extends FeatureRenderer<BreezeEntityRenderState, BreezeEntityModel> {
    private static final RenderLayer TEXTURE = RenderLayer.getEntityTranslucentEmissiveNoOutline(Identifier.ofVanilla("textures/entity/breeze/breeze_eyes.png"));
    private final BreezeEntityModel field_61803;

    public BreezeEyesFeatureRenderer(
        FeatureRendererContext<BreezeEntityRenderState, BreezeEntityModel> featureRendererContext, LoadedEntityModels loadedEntityModels
    ) {
        super(featureRendererContext);
        this.field_61803 = new BreezeEntityModel(loadedEntityModels.getModelPart(EntityModelLayers.BREEZE_EYES));
    }

    public void render(
        MatrixStack matrixStack, EntityRenderCommandQueue entityRenderCommandQueue, int i, BreezeEntityRenderState breezeEntityRenderState, float f, float g
    ) {
        entityRenderCommandQueue.method_73529(1)
            .method_73490(
                this.field_61803,
                breezeEntityRenderState,
                matrixStack,
                TEXTURE,
                i,
                OverlayTexture.DEFAULT_UV,
                -1,
                null,
                breezeEntityRenderState.outlineColor,
                null
            );
    }
}

