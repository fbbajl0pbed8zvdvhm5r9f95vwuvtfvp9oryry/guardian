package net.minecraft.client.gui.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.render.state.special.BannerResultGuiElementRenderState;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BannerBlockEntityRenderer;
import net.minecraft.client.render.entity.command.BatchingEntityRenderCommandQueue;
import net.minecraft.client.render.entity.command.EntityRenderDispatcher;
import net.minecraft.client.render.model.ModelBaker;
import net.minecraft.client.texture.SpriteHolder;
import net.minecraft.client.util.math.MatrixStack;

@Environment(EnvType.CLIENT)
public class BannerResultGuiElementRenderer extends SpecialGuiElementRenderer<BannerResultGuiElementRenderState> {
    private final SpriteHolder field_61624;

    public BannerResultGuiElementRenderer(VertexConsumerProvider.Immediate immediate, SpriteHolder spriteHolder) {
        super(immediate);
        this.field_61624 = spriteHolder;
    }

    @Override
    public Class<BannerResultGuiElementRenderState> getElementClass() {
        return BannerResultGuiElementRenderState.class;
    }

    protected void render(BannerResultGuiElementRenderState bannerResultGuiElementRenderState, MatrixStack matrixStack) {
        MinecraftClient.getInstance().gameRenderer.getDiffuseLighting().setShaderLights(DiffuseLighting.Type.ITEMS_FLAT);
        matrixStack.translate(0.0F, 0.25F, 0.0F);
        EntityRenderDispatcher entityRenderDispatcher = MinecraftClient.getInstance().gameRenderer.getEntityRenderDispatcher();
        BatchingEntityRenderCommandQueue batchingEntityRenderCommandQueue = entityRenderDispatcher.getQueue();
        BannerBlockEntityRenderer.renderCanvas(
            this.field_61624,
            matrixStack,
            batchingEntityRenderCommandQueue,
            15728880,
            OverlayTexture.DEFAULT_UV,
            bannerResultGuiElementRenderState.flag(),
            ModelBaker.BANNER_BASE,
            true,
            bannerResultGuiElementRenderState.baseColor(),
            bannerResultGuiElementRenderState.resultBannerPatterns()
        );
        entityRenderDispatcher.render();
    }

    @Override
    protected String getName() {
        return "banner result";
    }
}

