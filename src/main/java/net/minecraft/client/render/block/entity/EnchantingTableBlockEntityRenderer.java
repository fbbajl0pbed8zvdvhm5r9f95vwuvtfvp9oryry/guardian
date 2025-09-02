package net.minecraft.client.render.block.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11964;
import net.minecraft.block.entity.EnchantingTableBlockEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.TexturedRenderLayers;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.model.BookModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.texture.SpriteHolder;
import net.minecraft.client.util.SpriteIdentifier;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class EnchantingTableBlockEntityRenderer implements BlockEntityRenderer<EnchantingTableBlockEntity, class_11964> {
    public static final SpriteIdentifier BOOK_TEXTURE = TexturedRenderLayers.ENTITY_SPRITE_MAPPER.mapVanilla("enchanting_table_book");
    private final SpriteHolder spriteHolder;
    private final BookModel book;

    public EnchantingTableBlockEntityRenderer(BlockEntityRendererFactory.Context ctx) {
        this.spriteHolder = ctx.materials();
        this.book = new BookModel(ctx.getLayerModelPart(EntityModelLayers.BOOK));
    }

    public class_11964 method_74335() {
        return new class_11964();
    }

    public void method_74331(
        EnchantingTableBlockEntity enchantingTableBlockEntity,
        class_11964 lvt2,
        float f,
        Vec3d vec3d,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        BlockEntityRenderer.super.method_74331(enchantingTableBlockEntity, lvt2, f, vec3d, crumblingOverlayCommand);
        lvt2.field_62720 = MathHelper.lerp(f, enchantingTableBlockEntity.pageAngle, enchantingTableBlockEntity.nextPageAngle);
        lvt2.field_62721 = MathHelper.lerp(f, enchantingTableBlockEntity.pageTurningSpeed, enchantingTableBlockEntity.nextPageTurningSpeed);
        lvt2.field_62718 = enchantingTableBlockEntity.ticks + f;
        float g = enchantingTableBlockEntity.bookRotation - enchantingTableBlockEntity.lastBookRotation;

        while (g >= (float) Math.PI) {
            g -= (float) (Math.PI * 2);
        }

        while (g < (float) -Math.PI) {
            g += (float) (Math.PI * 2);
        }

        lvt2.field_62719 = enchantingTableBlockEntity.lastBookRotation + g * f;
    }

    public void render(class_11964 lvt1, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue) {
        matrixStack.push();
        matrixStack.translate(0.5F, 0.75F, 0.5F);
        matrixStack.translate(0.0F, 0.1F + MathHelper.sin(lvt1.field_62718 * 0.1F) * 0.01F, 0.0F);
        float f = lvt1.field_62719;
        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotation(-f));
        matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(80.0F));
        float g = MathHelper.fractionalPart(lvt1.field_62720 + 0.25F) * 1.6F - 0.3F;
        float h = MathHelper.fractionalPart(lvt1.field_62720 + 0.75F) * 1.6F - 0.3F;
        BookModel.BookModelState bookModelState = new BookModel.BookModelState(
            lvt1.field_62718, MathHelper.clamp(g, 0.0F, 1.0F), MathHelper.clamp(h, 0.0F, 1.0F), lvt1.field_62721
        );
        orderedRenderCommandQueue.submitModel(
            this.book,
            bookModelState,
            matrixStack,
            BOOK_TEXTURE.getRenderLayer(RenderLayer::getEntitySolid),
            lvt1.field_62676,
            OverlayTexture.DEFAULT_UV,
            -1,
            this.spriteHolder.getSprite(BOOK_TEXTURE),
            0,
            lvt1.field_62677
        );
        matrixStack.pop();
    }
}

