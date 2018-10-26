package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.EnchantingTableBlockEntity;
import net.minecraft.client.render.model.block.entity.EnchantingTableBookModel;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class EnchantingTableRenderer extends BlockEntityRenderer<EnchantingTableBlockEntity> {
    private static final Identifier BOOK_LOCATION = new Identifier("textures/entity/enchanting_table_book.png");
    private final EnchantingTableBookModel bookModel = new EnchantingTableBookModel();

    public void render(EnchantingTableBlockEntity enchantingTableBlockEntity, double d, double e, double f, float g, int i) {
        GlStateManager.m_55305366();
        GlStateManager.m_36201038((float)d + 0.5F, (float)e + 0.75F, (float)f + 0.5F);
        float h = enchantingTableBlockEntity.ticks + g;
        GlStateManager.m_36201038(0.0F, 0.1F + MathHelper.sin(h * 0.1F) * 0.01F, 0.0F);
        float j = enchantingTableBlockEntity.pageRotation - enchantingTableBlockEntity.lastPageRotation;

        while (j >= (float) Math.PI) {
            j -= (float) (Math.PI * 2);
        }

        while (j < (float) -Math.PI) {
            j += (float) (Math.PI * 2);
        }

        float k = enchantingTableBlockEntity.lastPageRotation + j * g;
        GlStateManager.m_51248307(-k * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
        GlStateManager.m_51248307(80.0F, 0.0F, 0.0F, 1.0F);
        this.bindTexture(BOOK_LOCATION);
        float l = enchantingTableBlockEntity.lastPageAngle + (enchantingTableBlockEntity.pageAngle - enchantingTableBlockEntity.lastPageAngle) * g + 0.25F;
        float m = enchantingTableBlockEntity.lastPageAngle + (enchantingTableBlockEntity.pageAngle - enchantingTableBlockEntity.lastPageAngle) * g + 0.75F;
        l = (l - MathHelper.fastFloor(l)) * 1.6F - 0.3F;
        m = (m - MathHelper.fastFloor(m)) * 1.6F - 0.3F;
        if (l < 0.0F) {
            l = 0.0F;
        }

        if (m < 0.0F) {
            m = 0.0F;
        }

        if (l > 1.0F) {
            l = 1.0F;
        }

        if (m > 1.0F) {
            m = 1.0F;
        }

        float n = enchantingTableBlockEntity.lastPageTurningSpeed
            + (enchantingTableBlockEntity.pageTurningSpeed - enchantingTableBlockEntity.lastPageTurningSpeed) * g;
        GlStateManager.enableCull();
        this.bookModel.render(null, h, l, m, n, 0.0F, 0.0625F);
        GlStateManager.m_23590488();
    }
}

