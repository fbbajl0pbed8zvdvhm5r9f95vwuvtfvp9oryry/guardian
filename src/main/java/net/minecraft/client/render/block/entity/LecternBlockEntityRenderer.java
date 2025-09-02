package net.minecraft.client.render.block.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11967;
import net.minecraft.block.LecternBlock;
import net.minecraft.block.entity.LecternBlockEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.model.BookModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.texture.SpriteHolder;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class LecternBlockEntityRenderer implements BlockEntityRenderer<LecternBlockEntity, class_11967> {
    private final SpriteHolder spriteHolder;
    private final BookModel book;
    private final BookModel.BookModelState bookModelState = new BookModel.BookModelState(0.0F, 0.1F, 0.9F, 1.2F);

    public LecternBlockEntityRenderer(BlockEntityRendererFactory.Context ctx) {
        this.spriteHolder = ctx.materials();
        this.book = new BookModel(ctx.getLayerModelPart(EntityModelLayers.BOOK));
    }

    public class_11967 method_74335() {
        return new class_11967();
    }

    public void method_74331(
        LecternBlockEntity lecternBlockEntity,
        class_11967 lvt2,
        float f,
        Vec3d vec3d,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        BlockEntityRenderer.super.method_74331(lecternBlockEntity, lvt2, f, vec3d, crumblingOverlayCommand);
        lvt2.field_62727 = lecternBlockEntity.getCachedState().get(LecternBlock.HAS_BOOK);
        lvt2.field_62728 = lecternBlockEntity.getCachedState().get(LecternBlock.FACING).rotateYClockwise().getPositiveHorizontalDegrees();
    }

    public void render(class_11967 lvt1, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue) {
        if (lvt1.field_62727) {
            matrixStack.push();
            matrixStack.translate(0.5F, 1.0625F, 0.5F);
            matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-lvt1.field_62728));
            matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(67.5F));
            matrixStack.translate(0.0F, -0.125F, 0.0F);
            orderedRenderCommandQueue.submitModel(
                this.book,
                this.bookModelState,
                matrixStack,
                EnchantingTableBlockEntityRenderer.BOOK_TEXTURE.getRenderLayer(RenderLayer::getEntitySolid),
                lvt1.field_62676,
                OverlayTexture.DEFAULT_UV,
                -1,
                this.spriteHolder.getSprite(EnchantingTableBlockEntityRenderer.BOOK_TEXTURE),
                0,
                lvt1.field_62677
            );
            matrixStack.pop();
        }
    }
}

