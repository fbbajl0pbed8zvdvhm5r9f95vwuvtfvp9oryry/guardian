package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Vector3f;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.Material;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;

@Environment(EnvType.CLIENT)
public class SignRenderer extends BlockEntityRenderer<SignBlockEntity> {
    private final SignRenderer.SignModel signModel = new SignRenderer.SignModel();

    public SignRenderer(BlockEntityRenderDispatcher blockEntityRenderDispatcher) {
        super(blockEntityRenderDispatcher);
    }

    public void render(SignBlockEntity blockEntity, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer, int combinedLight, int combinedOverlay) {
        BlockState blockState = blockEntity.getBlockState();
        matrixStack.pushPose();
        float f = 0.6666667F;
        if (blockState.getBlock() instanceof StandingSignBlock) {
            matrixStack.translate(0.5, 0.5, 0.5);
            float g = -(blockState.getValue(StandingSignBlock.ROTATION) * 360 / 16.0F);
            matrixStack.mulPose(Vector3f.YP.rotationDegrees(g));
            this.signModel.stick.visible = true;
        } else {
            matrixStack.translate(0.5, 0.5, 0.5);
            float h = -blockState.getValue(WallSignBlock.FACING).toYRot();
            matrixStack.mulPose(Vector3f.YP.rotationDegrees(h));
            matrixStack.translate(0.0, -0.3125, -0.4375);
            this.signModel.stick.visible = false;
        }

        matrixStack.pushPose();
        matrixStack.scale(0.6666667F, -0.6666667F, -0.6666667F);
        Material material = getMaterial(blockState.getBlock());
        VertexConsumer vertexConsumer = material.buffer(buffer, this.signModel::renderType);
        this.signModel.sign.render(matrixStack, vertexConsumer, combinedLight, combinedOverlay);
        this.signModel.stick.render(matrixStack, vertexConsumer, combinedLight, combinedOverlay);
        matrixStack.popPose();
        Font font = this.renderer.getFont();
        float i = 0.010416667F;
        matrixStack.translate(0.0, 0.33333334F, 0.046666667F);
        matrixStack.scale(0.010416667F, -0.010416667F, 0.010416667F);
        int j = blockEntity.getColor().getTextColor();
        double d = 0.4;
        int k = (int)(NativeImage.getR(j) * 0.4);
        int l = (int)(NativeImage.getG(j) * 0.4);
        int m = (int)(NativeImage.getB(j) * 0.4);
        int n = NativeImage.combine(0, m, l, k);
        int o = 20;

        for (int p = 0; p < 4; p++) {
            FormattedCharSequence formattedCharSequence = blockEntity.getRenderMessage(p, component -> {
                List<FormattedCharSequence> list = font.split(component, 90);
                return list.isEmpty() ? FormattedCharSequence.EMPTY : list.get(0);
            });
            if (formattedCharSequence != null) {
                float q = -font.width(formattedCharSequence) / 2;
                font.drawInBatch(formattedCharSequence, q, p * 10 - 20, n, false, matrixStack.last().pose(), buffer, false, 0, combinedLight);
            }
        }

        matrixStack.popPose();
    }

    public static Material getMaterial(Block block) {
        WoodType woodType;
        if (block instanceof SignBlock) {
            woodType = ((SignBlock)block).type();
        } else {
            woodType = WoodType.OAK;
        }

        return Sheets.signTexture(woodType);
    }

    @Environment(EnvType.CLIENT)
    public static final class SignModel extends Model {
        public final ModelPart sign = new ModelPart(64, 32, 0, 0);
        public final ModelPart stick;

        public SignModel() {
            super(RenderType::entityCutoutNoCull);
            this.sign.addBox(-12.0F, -14.0F, -1.0F, 24.0F, 12.0F, 2.0F, 0.0F);
            this.stick = new ModelPart(64, 32, 0, 14);
            this.stick.addBox(-1.0F, -2.0F, -1.0F, 2.0F, 14.0F, 2.0F, 0.0F);
        }

        @Override
        public void renderToBuffer(
            PoseStack matrixStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha
        ) {
            this.sign.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
            this.stick.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        }
    }
}

