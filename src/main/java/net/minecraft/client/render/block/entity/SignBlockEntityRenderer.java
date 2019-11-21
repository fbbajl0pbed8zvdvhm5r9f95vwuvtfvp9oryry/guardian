package net.minecraft.client.render.block.entity;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4722;
import net.minecraft.class_4730;
import net.minecraft.class_837$class_4702;
import net.minecraft.block.AbstractSignBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.SignBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.Texts;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.Vector3f;
import net.minecraft.text.Text;
import net.minecraft.util.WoodType;

@Environment(EnvType.CLIENT)
public class SignBlockEntityRenderer extends BlockEntityRenderer<SignBlockEntity> {
    private final class_837$class_4702 field_21529 = new class_837$class_4702();

    public SignBlockEntityRenderer(BlockEntityRenderDispatcher blockEntityRenderDispatcher) {
        super(blockEntityRenderDispatcher);
    }

    public void render(SignBlockEntity signBlockEntity, float f, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i, int j) {
        BlockState blockState = signBlockEntity.getCachedState();
        matrixStack.push();
        float g = 0.6666667F;
        if (blockState.getBlock() instanceof SignBlock) {
            matrixStack.translate(0.5, 0.5, 0.5);
            float h = -(blockState.get(SignBlock.ROTATION) * 360 / 16.0F);
            matrixStack.multiply(Vector3f.POSITIVE_Y.getDegreesQuaternion(h));
            this.field_21529.field_21531.visible = true;
        } else {
            matrixStack.translate(0.5, 0.5, 0.5);
            float k = -blockState.get(WallSignBlock.FACING).asRotation();
            matrixStack.multiply(Vector3f.POSITIVE_Y.getDegreesQuaternion(k));
            matrixStack.translate(0.0, -0.3125, -0.4375);
            this.field_21529.field_21531.visible = false;
        }

        matrixStack.push();
        matrixStack.scale(0.6666667F, -0.6666667F, -0.6666667F);
        class_4730 lvt9 = getModelTexture(blockState.getBlock());
        VertexConsumer vertexConsumer = lvt9.method_24145(vertexConsumerProvider, this.field_21529::getLayer);
        this.field_21529.field_21530.render(matrixStack, vertexConsumer, i, j);
        this.field_21529.field_21531.render(matrixStack, vertexConsumer, i, j);
        matrixStack.pop();
        TextRenderer textRenderer = this.blockEntityRenderDispatcher.getTextRenderer();
        float l = 0.010416667F;
        matrixStack.translate(0.0, 0.33333334F, 0.046666667F);
        matrixStack.scale(0.010416667F, -0.010416667F, 0.010416667F);
        int m = signBlockEntity.getTextColor().getSignColor();

        for (int n = 0; n < 4; n++) {
            String string = signBlockEntity.getTextBeingEditedOnRow(n, text -> {
                List<Text> list = Texts.wrapLines(text, 90, textRenderer, false, true);
                return list.isEmpty() ? "" : list.get(0).asFormattedString();
            });
            if (string != null) {
                float o = -textRenderer.getStringWidth(string) / 2;
                textRenderer.draw(
                    string, o, n * 10 - signBlockEntity.text.length * 5, m, false, matrixStack.peek().getModel(), vertexConsumerProvider, false, 0, i
                );
            }
        }

        matrixStack.pop();
    }

    public static class_4730 getModelTexture(Block block) {
        WoodType woodType;
        if (block instanceof AbstractSignBlock) {
            woodType = ((AbstractSignBlock)block).method_24025();
        } else {
            woodType = WoodType.OAK;
        }

        return class_4722.method_24064(woodType);
    }
}

