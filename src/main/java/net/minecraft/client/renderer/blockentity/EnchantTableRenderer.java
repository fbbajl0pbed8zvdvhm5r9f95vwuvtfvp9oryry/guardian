package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.BookModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.EnchantmentTableBlockEntity;

@Environment(EnvType.CLIENT)
public class EnchantTableRenderer implements BlockEntityRenderer<EnchantmentTableBlockEntity> {
    /**
     * The texture for the book above the enchantment table.
     */
    public static final Material BOOK_LOCATION = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("entity/enchanting_table_book"));
    private final BookModel bookModel;

    public EnchantTableRenderer(BlockEntityRendererProvider.Context context) {
        this.bookModel = new BookModel(context.bakeLayer(ModelLayers.BOOK));
    }

    public void render(
        EnchantmentTableBlockEntity blockEntity, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer, int combinedLight, int combinedOverlay
    ) {
        matrixStack.pushPose();
        matrixStack.translate(0.5, 0.75, 0.5);
        float f = blockEntity.time + partialTicks;
        matrixStack.translate(0.0, 0.1F + Mth.sin(f * 0.1F) * 0.01F, 0.0);
        float g = blockEntity.rot - blockEntity.oRot;

        while (g >= (float) Math.PI) {
            g -= (float) (Math.PI * 2);
        }

        while (g < (float) -Math.PI) {
            g += (float) (Math.PI * 2);
        }

        float h = blockEntity.oRot + g * partialTicks;
        matrixStack.mulPose(Vector3f.YP.rotation(-h));
        matrixStack.mulPose(Vector3f.ZP.rotationDegrees(80.0F));
        float i = Mth.lerp(partialTicks, blockEntity.oFlip, blockEntity.flip);
        float j = Mth.frac(i + 0.25F) * 1.6F - 0.3F;
        float k = Mth.frac(i + 0.75F) * 1.6F - 0.3F;
        float l = Mth.lerp(partialTicks, blockEntity.oOpen, blockEntity.open);
        this.bookModel.setupAnim(f, Mth.clamp(j, 0.0F, 1.0F), Mth.clamp(k, 0.0F, 1.0F), l);
        VertexConsumer vertexConsumer = BOOK_LOCATION.buffer(buffer, RenderType::entitySolid);
        this.bookModel.render(matrixStack, vertexConsumer, combinedLight, combinedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
        matrixStack.popPose();
    }
}

