package net.minecraft.client.render.block.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.block.LecternBlock;
import net.minecraft.block.entity.LecternBlockEntity;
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
public class LecternBlockEntityRenderer implements BlockEntityRenderer<LecternBlockEntity> {
    private final SpriteHolder spriteHolder;
    private final BookModel book;
    private final BookModel.BookModelState bookModelState = new BookModel.BookModelState();

    public LecternBlockEntityRenderer(BlockEntityRendererFactory.Context ctx) {
        this.spriteHolder = ctx.materials();
        this.book = new BookModel(ctx.getLayerModelPart(EntityModelLayers.BOOK));
        this.bookModelState.pageTurnAmount = 0.0F;
        this.bookModelState.leftFlipAmount = 0.1F;
        this.bookModelState.rightFlipAmount = 0.9F;
        this.bookModelState.pageTurnSpeed = 1.2F;
    }

    public void render(
        LecternBlockEntity lecternBlockEntity,
        float f,
        MatrixStack matrixStack,
        int i,
        int j,
        Vec3d vec3d,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand,
        OrderedRenderCommandQueue orderedRenderCommandQueue
    ) {
        BlockState blockState = lecternBlockEntity.getCachedState();
        if (blockState.get(LecternBlock.HAS_BOOK)) {
            matrixStack.push();
            matrixStack.translate(0.5F, 1.0625F, 0.5F);
            float g = blockState.get(LecternBlock.FACING).rotateYClockwise().getPositiveHorizontalDegrees();
            matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-g));
            matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(67.5F));
            matrixStack.translate(0.0F, -0.125F, 0.0F);
            orderedRenderCommandQueue.submitModel(
                this.book,
                this.bookModelState,
                matrixStack,
                EnchantingTableBlockEntityRenderer.BOOK_TEXTURE.getRenderLayer(RenderLayer::getEntitySolid),
                i,
                j,
                -1,
                this.spriteHolder.getSprite(EnchantingTableBlockEntityRenderer.BOOK_TEXTURE),
                0,
                crumblingOverlayCommand
            );
            matrixStack.pop();
        }
    }
}

