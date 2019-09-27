package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.CowModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public class MushroomCowMushroomLayer<T extends MushroomCow> extends RenderLayer<T, CowModel<T>> {
    public MushroomCowMushroomLayer(RenderLayerParent<T, CowModel<T>> renderLayerParent) {
        super(renderLayerParent);
    }

    public void render(PoseStack poseStack, MultiBufferSource multiBufferSource, int i, T mushroomCow, float f, float g, float h, float j, float k, float l, float m) {
        if (!mushroomCow.isBaby() && !mushroomCow.isInvisible()) {
            BlockRenderDispatcher blockRenderDispatcher = Minecraft.getInstance().getBlockRenderer();
            BlockState blockState = mushroomCow.getMushroomType().getBlockState();
            poseStack.pushPose();
            poseStack.scale(-1.0F, -1.0F, 1.0F);
            poseStack.translate(-0.20000000298023224, 0.3499999940395355, 0.5);
            poseStack.mulPose(Vector3f.YP.rotation(-42.0F, true));
            int n = OverlayTexture.v(mushroomCow.hurtTime > 0 || mushroomCow.deathTime > 0);
            poseStack.pushPose();
            poseStack.translate(-0.5, -0.5, 0.5);
            blockRenderDispatcher.renderSingleBlock(blockState, poseStack, multiBufferSource, i, 0, n);
            poseStack.popPose();
            poseStack.pushPose();
            poseStack.translate(-0.10000000149011612, 0.0, -0.6000000238418579);
            poseStack.mulPose(Vector3f.YP.rotation(-42.0F, true));
            poseStack.translate(-0.5, -0.5, 0.5);
            blockRenderDispatcher.renderSingleBlock(blockState, poseStack, multiBufferSource, i, 0, n);
            poseStack.popPose();
            poseStack.popPose();
            poseStack.pushPose();
            ((CowModel)this.getParentModel()).getHead().translateAndRotate(poseStack, 0.0625F);
            poseStack.scale(-1.0F, -1.0F, 1.0F);
            poseStack.translate(0.0, 0.699999988079071, -0.20000000298023224);
            poseStack.mulPose(Vector3f.YP.rotation(-12.0F, true));
            poseStack.translate(-0.5, -0.5, 0.5);
            blockRenderDispatcher.renderSingleBlock(blockState, poseStack, multiBufferSource, i, 0, n);
            poseStack.popPose();
        }
    }
}

