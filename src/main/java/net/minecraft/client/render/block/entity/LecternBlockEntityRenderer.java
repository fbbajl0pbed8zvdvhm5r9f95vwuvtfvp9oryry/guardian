package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_557$class_11650;
import net.minecraft.block.BlockState;
import net.minecraft.block.LecternBlock;
import net.minecraft.block.entity.LecternBlockEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.BookModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.texture.SpriteHolder;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class LecternBlockEntityRenderer implements BlockEntityRenderer<LecternBlockEntity> {
    private final SpriteHolder field_61790;
    private final BookModel book;
    private final class_557$class_11650 field_61791 = new class_557$class_11650();

    public LecternBlockEntityRenderer(BlockEntityRendererFactory.Context ctx) {
        this.field_61790 = ctx.materials();
        this.book = new BookModel(ctx.getLayerModelPart(EntityModelLayers.BOOK));
        this.field_61791.field_61664 = 0.0F;
        this.field_61791.field_61665 = 0.1F;
        this.field_61791.field_61666 = 0.9F;
        this.field_61791.field_61667 = 1.2F;
    }

    public void render(
        LecternBlockEntity lecternBlockEntity, float f, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i, int j, Vec3d vec3d
    ) {
        BlockState blockState = lecternBlockEntity.getCachedState();
        if (blockState.get(LecternBlock.HAS_BOOK)) {
            matrixStack.push();
            matrixStack.translate(0.5F, 1.0625F, 0.5F);
            float g = blockState.get(LecternBlock.FACING).rotateYClockwise().getPositiveHorizontalDegrees();
            matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-g));
            matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(67.5F));
            matrixStack.translate(0.0F, -0.125F, 0.0F);
            this.book.setAngles(this.field_61791);
            VertexConsumer vertexConsumer = EnchantingTableBlockEntityRenderer.BOOK_TEXTURE
                .getVertexConsumer(this.field_61790, vertexConsumerProvider, RenderLayer::getEntitySolid);
            this.book.render(matrixStack, vertexConsumer, i, j);
            matrixStack.pop();
        }
    }
}

