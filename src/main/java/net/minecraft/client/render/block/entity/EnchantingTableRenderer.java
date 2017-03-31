package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.EnchantingTableBlockEntity;
import net.minecraft.client.render.model.block.entity.EnchantingTableBookModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class EnchantingTableRenderer extends BlockEntityRenderer<EnchantingTableBlockEntity> {
    private static final Identifier BOOK_LOCATION = new Identifier("textures/entity/enchanting_table_book.png");
    private final EnchantingTableBookModel bookModel = new EnchantingTableBookModel();

    public void render(EnchantingTableBlockEntity enchantingTableBlockEntity, double d, double e, double f, float g, int i, float h) {
        GlStateManager.pushMatrix();
        GlStateManager.translatef((float)d + 0.5F, (float)e + 0.75F, (float)f + 0.5F);
        float j = enchantingTableBlockEntity.ticks + g;
        GlStateManager.translatef(0.0F, 0.1F + MathHelper.sin(j * 0.1F) * 0.01F, 0.0F);
        float k = enchantingTableBlockEntity.pageRotation - enchantingTableBlockEntity.lastPageRotation;

        while (k >= (float) Math.PI) {
            k -= (float) (Math.PI * 2);
        }

        while (k < (float) -Math.PI) {
            k += (float) (Math.PI * 2);
        }

        float l = enchantingTableBlockEntity.lastPageRotation + k * g;
        GlStateManager.rotatef(-l * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(80.0F, 0.0F, 0.0F, 1.0F);
        this.bindTexture(BOOK_LOCATION);
        float m = enchantingTableBlockEntity.lastPageAngle + (enchantingTableBlockEntity.pageAngle - enchantingTableBlockEntity.lastPageAngle) * g + 0.25F;
        float n = enchantingTableBlockEntity.lastPageAngle + (enchantingTableBlockEntity.pageAngle - enchantingTableBlockEntity.lastPageAngle) * g + 0.75F;
        m = (m - MathHelper.fastFloor(m)) * 1.6F - 0.3F;
        n = (n - MathHelper.fastFloor(n)) * 1.6F - 0.3F;
        if (m < 0.0F) {
            m = 0.0F;
        }

        if (n < 0.0F) {
            n = 0.0F;
        }

        if (m > 1.0F) {
            m = 1.0F;
        }

        if (n > 1.0F) {
            n = 1.0F;
        }

        float o = enchantingTableBlockEntity.lastPageTurningSpeed
            + (enchantingTableBlockEntity.pageTurningSpeed - enchantingTableBlockEntity.lastPageTurningSpeed) * g;
        GlStateManager.enableCull();
        this.bookModel.render(null, j, m, n, o, 0.0F, 0.0625F);
        GlStateManager.popMatrix();
    }
}

