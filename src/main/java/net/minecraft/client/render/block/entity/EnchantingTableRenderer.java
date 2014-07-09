package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.EnchantingTableBlockEntity;
import net.minecraft.client.render.model.block.entity.EnchantingTableBookModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class EnchantingTableRenderer extends BlockEntityRenderer {
    private static final Identifier BOOK_LOCATION = new Identifier("textures/entity/enchanting_table_book.png");
    private EnchantingTableBookModel bookModel = new EnchantingTableBookModel();

    public void render(EnchantingTableBlockEntity var1, double var2, double var4, double var6, float var8) {
        GlStateManager.pushMatrix();
        GlStateManager.translatef((float)var2 + 0.5F, (float)var4 + 0.75F, (float)var6 + 0.5F);
        float var9 = var1.ticks + var8;
        GlStateManager.translatef(0.0F, 0.1F + MathHelper.sin(var9 * 0.1F) * 0.01F, 0.0F);
        float var10 = var1.pageRotation - var1.lastPageRotation;

        while (var10 >= (float) Math.PI) {
            var10 -= (float) (Math.PI * 2);
        }

        while (var10 < (float) -Math.PI) {
            var10 += (float) (Math.PI * 2);
        }

        float var11 = var1.lastPageRotation + var10 * var8;
        GlStateManager.rotatef(-var11 * 180.0F / (float) Math.PI, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(80.0F, 0.0F, 0.0F, 1.0F);
        this.bindTexture(BOOK_LOCATION);
        float var12 = var1.lastPageAngle + (var1.pageAngle - var1.lastPageAngle) * var8 + 0.25F;
        float var13 = var1.lastPageAngle + (var1.pageAngle - var1.lastPageAngle) * var8 + 0.75F;
        var12 = (var12 - MathHelper.fastFloor(var12)) * 1.6F - 0.3F;
        var13 = (var13 - MathHelper.fastFloor(var13)) * 1.6F - 0.3F;
        if (var12 < 0.0F) {
            var12 = 0.0F;
        }

        if (var13 < 0.0F) {
            var13 = 0.0F;
        }

        if (var12 > 1.0F) {
            var12 = 1.0F;
        }

        if (var13 > 1.0F) {
            var13 = 1.0F;
        }

        float var14 = var1.lastPageTurningSpeed + (var1.pageTurningSpeed - var1.lastPageTurningSpeed) * var8;
        GlStateManager.enableCull();
        this.bookModel.render(null, var9, var12, var13, var14, 0.0F, 0.0625F);
        GlStateManager.popMatrix();
    }
}

