package net.minecraft.client.render.block.entity;

import com.google.common.collect.ImmutableMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5599;
import net.minecraft.class_5603;
import net.minecraft.class_5606;
import net.minecraft.class_5607;
import net.minecraft.class_5609;
import net.minecraft.class_5610;
import net.minecraft.block.AbstractSignBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.SignBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.TexturedRenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.util.SpriteIdentifier;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.Vector3f;
import net.minecraft.text.OrderedText;
import net.minecraft.util.SignType;

@Environment(EnvType.CLIENT)
public class SignBlockEntityRenderer implements BlockEntityRenderer<SignBlockEntity> {
    private final Map<SignType, SignBlockEntityRenderer.SignModel> field_27754;
    private final TextRenderer field_27755;

    public SignBlockEntityRenderer(BlockEntityRendererFactory.Context context) {
        this.field_27754 = SignType.stream()
            .collect(
                ImmutableMap.toImmutableMap(
                    signType -> (SignType)signType,
                    signType -> new SignBlockEntityRenderer.SignModel(context.getLayerModelPart(EntityModelLayers.createSign(signType)))
                )
            );
        this.field_27755 = context.getTextRenderer();
    }

    public void render(SignBlockEntity signBlockEntity, float f, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i, int j) {
        BlockState blockState = signBlockEntity.getCachedState();
        matrixStack.push();
        float g = 0.6666667F;
        SignType signType = method_32155(blockState.getBlock());
        SignBlockEntityRenderer.SignModel signModel = this.field_27754.get(signType);
        if (blockState.getBlock() instanceof SignBlock) {
            matrixStack.translate(0.5, 0.5, 0.5);
            float h = -(blockState.get(SignBlock.ROTATION) * 360 / 16.0F);
            matrixStack.multiply(Vector3f.POSITIVE_Y.getDegreesQuaternion(h));
            signModel.foot.visible = true;
        } else {
            matrixStack.translate(0.5, 0.5, 0.5);
            float k = -blockState.get(WallSignBlock.FACING).asRotation();
            matrixStack.multiply(Vector3f.POSITIVE_Y.getDegreesQuaternion(k));
            matrixStack.translate(0.0, -0.3125, -0.4375);
            signModel.foot.visible = false;
        }

        matrixStack.push();
        matrixStack.scale(0.6666667F, -0.6666667F, -0.6666667F);
        SpriteIdentifier spriteIdentifier = TexturedRenderLayers.getSignTextureId(signType);
        VertexConsumer vertexConsumer = spriteIdentifier.getVertexConsumer(vertexConsumerProvider, signModel::getLayer);
        signModel.field_27756.render(matrixStack, vertexConsumer, i, j);
        matrixStack.pop();
        float l = 0.010416667F;
        matrixStack.translate(0.0, 0.33333334F, 0.046666667F);
        matrixStack.scale(0.010416667F, -0.010416667F, 0.010416667F);
        int m = signBlockEntity.getTextColor().getSignColor();
        double d = 0.4;
        int n = (int)(NativeImage.getRed(m) * 0.4);
        int o = (int)(NativeImage.getGreen(m) * 0.4);
        int p = (int)(NativeImage.getBlue(m) * 0.4);
        int q = NativeImage.getAbgrColor(0, p, o, n);
        int r = 20;

        for (int s = 0; s < 4; s++) {
            OrderedText orderedText = signBlockEntity.getTextBeingEditedOnRow(s, text -> {
                List<OrderedText> list = this.field_27755.wrapLines(text, 90);
                return list.isEmpty() ? OrderedText.EMPTY : list.get(0);
            });
            if (orderedText != null) {
                float t = -this.field_27755.getWidth(orderedText) / 2;
                this.field_27755.draw(orderedText, t, s * 10 - 20, q, false, matrixStack.peek().getModel(), vertexConsumerProvider, false, 0, i);
            }
        }

        matrixStack.pop();
    }

    public static SignType method_32155(Block block) {
        SignType signType;
        if (block instanceof AbstractSignBlock) {
            signType = ((AbstractSignBlock)block).getSignType();
        } else {
            signType = SignType.OAK;
        }

        return signType;
    }

    public static SignBlockEntityRenderer.SignModel method_32157(class_5599 synchronousResourceReloadListener, SignType signType) {
        return new SignBlockEntityRenderer.SignModel(synchronousResourceReloadListener.method_32072(EntityModelLayers.createSign(signType)));
    }

    public static class_5607 method_32154() {
        class_5609 lvt0 = new class_5609();
        class_5610 lvt1 = lvt0.method_32111();
        lvt1.method_32117("sign", class_5606.method_32108().method_32101(0, 0).method_32097(-12.0F, -14.0F, -1.0F, 24.0F, 12.0F, 2.0F), class_5603.field_27701);
        lvt1.method_32117("stick", class_5606.method_32108().method_32101(0, 14).method_32097(-1.0F, -2.0F, -1.0F, 2.0F, 14.0F, 2.0F), class_5603.field_27701);
        return class_5607.method_32110(lvt0, 64, 32);
    }

    @Environment(EnvType.CLIENT)
    public static final class SignModel extends Model {
        public final ModelPart field_27756;
        public final ModelPart foot;

        public SignModel(ModelPart modelPart) {
            super(RenderLayer::getEntityCutoutNoCull);
            this.field_27756 = modelPart;
            this.foot = modelPart.method_32086("stick");
        }

        @Override
        public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
            this.field_27756.render(matrices, vertices, light, overlay, red, green, blue, alpha);
        }
    }
}

