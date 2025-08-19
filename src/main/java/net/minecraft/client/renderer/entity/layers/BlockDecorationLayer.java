package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.AbstractBannerBlock;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.CopperGolemStatueBlock;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public class BlockDecorationLayer<S extends EntityRenderState, M extends EntityModel<S>> extends RenderLayer<S, M> {
    private final Function<S, Optional<BlockState>> blockState;
    private final BiConsumer<BlockState, PoseStack> transform;

    public BlockDecorationLayer(
        RenderLayerParent<S, M> renderLayerParent, Function<S, Optional<BlockState>> function, BiConsumer<BlockState, PoseStack> biConsumer
    ) {
        super(renderLayerParent);
        this.blockState = function;
        this.transform = biConsumer;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int i, S entityRenderState, float f, float g) {
        Optional<BlockState> optional = this.blockState.apply(entityRenderState);
        if (!optional.isEmpty()) {
            BlockState blockState = optional.get();
            poseStack.pushPose();
            this.transform.accept(blockState, poseStack);
            if (blockState.getBlock() instanceof AbstractSkullBlock || blockState.getBlock() instanceof AbstractBannerBlock) {
                poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
            } else if (blockState.getBlock() instanceof CopperGolemStatueBlock) {
                poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            } else {
                poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
            }

            submitNodeCollector.submitBlock(poseStack, blockState, i, OverlayTexture.NO_OVERLAY, entityRenderState.outlineColor);
            poseStack.popPose();
        }
    }
}

