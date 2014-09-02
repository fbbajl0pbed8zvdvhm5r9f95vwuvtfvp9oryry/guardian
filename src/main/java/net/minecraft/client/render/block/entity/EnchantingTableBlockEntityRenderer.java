package net.minecraft.client.render.block.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.EnchantingTableBlockEntity;
import net.minecraft.client.render.entity.model.BookModel;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class EnchantingTableBlockEntityRenderer extends BlockEntityRenderer {
    private static final Identifier BOOK_TEXTURE = new Identifier("textures/entity/enchanting_table_book.png");
    private BookModel bookModel = new BookModel();

    public void render(EnchantingTableBlockEntity var1, double var2, double var4, double var6, float var8, int var9) {
        GlStateManager.pushMatrix();
        GlStateManager.translate((float)var2 + 0.5F, (float)var4 + 0.75F, (float)var6 + 0.5F);
        float var10 = var1.ticks + var8;
        GlStateManager.translate(0.0F, 0.1F + MathHelper.sin(var10 * 0.1F) * 0.01F, 0.0F);
        float var11 = var1.openBookAngle - var1.openBookAnglePrev;

        while (var11 >= (float) Math.PI) {
            var11 -= (float) (Math.PI * 2);
        }

        while (var11 < (float) -Math.PI) {
            var11 += (float) (Math.PI * 2);
        }

        float var12 = var1.openBookAnglePrev + var11 * var8;
        GlStateManager.rotate(-var12 * 180.0F / (float) Math.PI, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(80.0F, 0.0F, 0.0F, 1.0F);
        this.bindTexture(BOOK_TEXTURE);
        float var13 = var1.pageAngle + (var1.nextPageAngle - var1.pageAngle) * var8 + 0.25F;
        float var14 = var1.pageAngle + (var1.nextPageAngle - var1.pageAngle) * var8 + 0.75F;
        var13 = (var13 - MathHelper.fastFloor(var13)) * 1.6F - 0.3F;
        var14 = (var14 - MathHelper.fastFloor(var14)) * 1.6F - 0.3F;
        if (var13 < 0.0F) {
            var13 = 0.0F;
        }

        if (var14 < 0.0F) {
            var14 = 0.0F;
        }

        if (var13 > 1.0F) {
            var13 = 1.0F;
        }

        if (var14 > 1.0F) {
            var14 = 1.0F;
        }

        float var15 = var1.pageTurningSpeed + (var1.nextPageTurningSpeed - var1.pageTurningSpeed) * var8;
        GlStateManager.enableCull();
        this.bookModel.render(null, var10, var13, var14, var15, 0.0F, 0.0625F);
        GlStateManager.popMatrix();
    }
}

