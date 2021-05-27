package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.CowModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public class MushroomCowMushroomLayer<T extends MushroomCow> extends RenderLayer<T, CowModel<T>> {
    public MushroomCowMushroomLayer(RenderLayerParent<T, CowModel<T>> renderLayerParent) {
        super(renderLayerParent);
    }

    public void render(PoseStack poseStack, MultiBufferSource multiBufferSource, int i, T mushroomCow, float f, float g, float h, float j, float k, float l) {
        if (!mushroomCow.isBaby()) {
            Minecraft minecraft = Minecraft.getInstance();
            boolean bl = minecraft.shouldEntityAppearGlowing(mushroomCow) && mushroomCow.isInvisible();
            if (!mushroomCow.isInvisible() || bl) {
                BlockRenderDispatcher blockRenderDispatcher = minecraft.getBlockRenderer();
                BlockState blockState = mushroomCow.getMushroomType().getBlockState();
                int m = LivingEntityRenderer.getOverlayCoords(mushroomCow, 0.0F);
                BakedModel bakedModel = blockRenderDispatcher.getBlockModel(blockState);
                poseStack.pushPose();
                poseStack.translate(0.20000000298023224, -0.3499999940395355, 0.5);
                poseStack.mulPose(Vector3f.YP.rotationDegrees(-48.0F));
                poseStack.scale(-1.0F, -1.0F, 1.0F);
                poseStack.translate(-0.5, -0.5, -0.5);
                this.renderMushroomBlock(poseStack, multiBufferSource, i, bl, blockRenderDispatcher, blockState, m, bakedModel);
                poseStack.popPose();
                poseStack.pushPose();
                poseStack.translate(0.20000000298023224, -0.3499999940395355, 0.5);
                poseStack.mulPose(Vector3f.YP.rotationDegrees(42.0F));
                poseStack.translate(0.10000000149011612, 0.0, -0.6000000238418579);
                poseStack.mulPose(Vector3f.YP.rotationDegrees(-48.0F));
                poseStack.scale(-1.0F, -1.0F, 1.0F);
                poseStack.translate(-0.5, -0.5, -0.5);
                this.renderMushroomBlock(poseStack, multiBufferSource, i, bl, blockRenderDispatcher, blockState, m, bakedModel);
                poseStack.popPose();
                poseStack.pushPose();
                ((CowModel)this.getParentModel()).getHead().translateAndRotate(poseStack);
                poseStack.translate(0.0, -0.699999988079071, -0.20000000298023224);
                poseStack.mulPose(Vector3f.YP.rotationDegrees(-78.0F));
                poseStack.scale(-1.0F, -1.0F, 1.0F);
                poseStack.translate(-0.5, -0.5, -0.5);
                this.renderMushroomBlock(poseStack, multiBufferSource, i, bl, blockRenderDispatcher, blockState, m, bakedModel);
                poseStack.popPose();
            }
        }
    }

    private void renderMushroomBlock(PoseStack poseStack, MultiBufferSource multiBufferSource, int i, boolean bl, BlockRenderDispatcher blockRenderDispatcher, BlockState blockState, int j, BakedModel bakedModel) {
        if (bl) {
            blockRenderDispatcher.getModelRenderer().renderModel(poseStack.last(), multiBufferSource.getBuffer(RenderType.outline(TextureAtlas.LOCATION_BLOCKS)), blockState, bakedModel, 0.0F, 0.0F, 0.0F, i, j);
        } else {
            blockRenderDispatcher.renderSingleBlock(blockState, poseStack, multiBufferSource, i, j);
        }

    }
}

