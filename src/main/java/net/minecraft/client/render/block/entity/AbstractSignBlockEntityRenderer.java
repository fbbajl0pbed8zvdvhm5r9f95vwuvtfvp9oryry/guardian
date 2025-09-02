package net.minecraft.client.render.block.entity;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11971;
import net.minecraft.block.AbstractSignBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.WoodType;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SignText;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.model.Model;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.texture.SpriteHolder;
import net.minecraft.client.util.SpriteIdentifier;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.text.OrderedText;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Unit;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public abstract class AbstractSignBlockEntityRenderer implements BlockEntityRenderer<SignBlockEntity, class_11971> {
    private static final int GLOWING_BLACK_TEXT_COLOR = -988212;
    private static final int MAX_COLORED_TEXT_OUTLINE_RENDER_DISTANCE = MathHelper.square(16);
    private final TextRenderer textRenderer;
    private final SpriteHolder field_61778;

    public AbstractSignBlockEntityRenderer(BlockEntityRendererFactory.Context context) {
        this.textRenderer = context.textRenderer();
        this.field_61778 = context.materials();
    }

    protected abstract Model.SinglePartModel getModel(BlockState state, WoodType woodType);

    protected abstract SpriteIdentifier getTextureId(WoodType woodType);

    protected abstract float getSignScale();

    protected abstract float getTextScale();

    protected abstract Vec3d getTextOffset();

    protected abstract void applyTransforms(MatrixStack matrices, float blockRotationDegrees, BlockState state);

    public void render(class_11971 lvt1, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue) {
        BlockState blockState = lvt1.field_62674;
        AbstractSignBlock abstractSignBlock = (AbstractSignBlock)blockState.getBlock();
        Model.SinglePartModel singlePartModel = this.getModel(blockState, abstractSignBlock.getWoodType());
        this.render(
            lvt1, matrixStack, blockState, abstractSignBlock, abstractSignBlock.getWoodType(), singlePartModel, lvt1.field_62677, orderedRenderCommandQueue
        );
    }

    private void render(
        class_11971 lvt1,
        MatrixStack matrices,
        BlockState blockState,
        AbstractSignBlock abstractSignBlock,
        WoodType woodType,
        Model.SinglePartModel singlePartModel,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand,
        OrderedRenderCommandQueue orderedRenderCommandQueue
    ) {
        matrices.push();
        this.applyTransforms(matrices, -abstractSignBlock.getRotationDegrees(blockState), blockState);
        this.renderSign(matrices, lvt1.field_62676, woodType, singlePartModel, crumblingOverlayCommand, orderedRenderCommandQueue);
        this.renderText(lvt1, matrices, orderedRenderCommandQueue, true);
        this.renderText(lvt1, matrices, orderedRenderCommandQueue, false);
        matrices.pop();
    }

    protected void renderSign(
        MatrixStack matrices,
        int i,
        WoodType woodType,
        Model.SinglePartModel singlePartModel,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand,
        OrderedRenderCommandQueue orderedRenderCommandQueue
    ) {
        matrices.push();
        float f = this.getSignScale();
        matrices.scale(f, -f, -f);
        SpriteIdentifier spriteIdentifier = this.getTextureId(woodType);
        RenderLayer renderLayer = spriteIdentifier.getRenderLayer(singlePartModel::getLayer);
        orderedRenderCommandQueue.submitModel(
            singlePartModel,
            Unit.INSTANCE,
            matrices,
            renderLayer,
            i,
            OverlayTexture.DEFAULT_UV,
            -1,
            this.field_61778.getSprite(spriteIdentifier),
            0,
            crumblingOverlayCommand
        );
        matrices.pop();
    }

    private void renderText(class_11971 lvt1, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, boolean bl) {
        SignText signText = bl ? lvt1.field_62739 : lvt1.field_62740;
        if (signText != null) {
            matrixStack.push();
            this.applyTextTransforms(matrixStack, bl, this.getTextOffset());
            int i = getTextColor(signText);
            int j = 4 * lvt1.field_62741 / 2;
            OrderedText[] orderedTexts = signText.getOrderedMessages(lvt1.field_62743, textx -> {
                List<OrderedText> list = this.textRenderer.wrapLines(textx, lvt1.field_62742);
                return list.isEmpty() ? OrderedText.EMPTY : list.get(0);
            });
            int k;
            boolean bl2;
            int l;
            if (signText.isGlowing()) {
                k = signText.getColor().getSignColor();
                bl2 = k == DyeColor.BLACK.getSignColor() || lvt1.field_62744;
                l = 15728880;
            } else {
                k = i;
                bl2 = false;
                l = lvt1.field_62676;
            }

            for (int o = 0; o < 4; o++) {
                OrderedText orderedText = orderedTexts[o];
                float f = -this.textRenderer.getWidth(orderedText) / 2;
                orderedRenderCommandQueue.submitText(
                    matrixStack, f, o * lvt1.field_62741 - j, orderedText, false, TextRenderer.TextLayerType.POLYGON_OFFSET, l, k, 0, bl2 ? i : 0
                );
            }

            matrixStack.pop();
        }
    }

    private void applyTextTransforms(MatrixStack matrices, boolean front, Vec3d textOffset) {
        if (!front) {
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
        }

        float f = 0.015625F * this.getTextScale();
        matrices.translate(textOffset);
        matrices.scale(f, -f, f);
    }

    private static boolean shouldRenderTextOutline(BlockPos pos) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        ClientPlayerEntity clientPlayerEntity = minecraftClient.player;
        if (clientPlayerEntity != null && minecraftClient.options.getPerspective().isFirstPerson() && clientPlayerEntity.isUsingSpyglass()) {
            return true;
        }

        Entity entity = minecraftClient.getCameraEntity();
        return entity != null && entity.squaredDistanceTo(Vec3d.ofCenter(pos)) < MAX_COLORED_TEXT_OUTLINE_RENDER_DISTANCE;
    }

    public static int getTextColor(SignText text) {
        int i = text.getColor().getSignColor();
        return i == DyeColor.BLACK.getSignColor() && text.isGlowing() ? -988212 : ColorHelper.scaleRgb(i, 0.4F);
    }

    public class_11971 method_74335() {
        return new class_11971();
    }

    public void method_74331(
        SignBlockEntity signBlockEntity, class_11971 lvt2, float f, Vec3d vec3d, @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        BlockEntityRenderer.super.method_74331(signBlockEntity, lvt2, f, vec3d, crumblingOverlayCommand);
        lvt2.field_62742 = signBlockEntity.getMaxTextWidth();
        lvt2.field_62741 = signBlockEntity.getTextLineHeight();
        lvt2.field_62739 = signBlockEntity.getFrontText();
        lvt2.field_62740 = signBlockEntity.getBackText();
        lvt2.field_62743 = MinecraftClient.getInstance().shouldFilterText();
        lvt2.field_62744 = shouldRenderTextOutline(signBlockEntity.getPos());
    }
}

