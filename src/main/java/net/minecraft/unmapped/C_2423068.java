package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.LecternBlock;
import net.minecraft.block.entity.LecternBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.model.block.entity.EnchantingTableBookModel;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class C_2423068 extends BlockEntityRenderer<LecternBlockEntity> {
    private static final Identifier f_6914363 = new Identifier("textures/entity/enchanting_table_book.png");
    private final EnchantingTableBookModel f_8900901 = new EnchantingTableBookModel();

    public void render(LecternBlockEntity lecternBlockEntity, double d, double e, double f, float g, int i) {
        BlockState blockState = lecternBlockEntity.getBlockState();
        if (blockState.get(LecternBlock.HAS_BOOK)) {
            GlStateManager.pushMatrix();
            GlStateManager.translatef((float)d + 0.5F, (float)e + 1.0F + 0.0625F, (float)f + 0.5F);
            float h = blockState.get(LecternBlock.FACING).clockwiseY().getRotation();
            GlStateManager.rotatef(-h, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotatef(67.5F, 0.0F, 0.0F, 1.0F);
            GlStateManager.translatef(0.0F, -0.125F, 0.0F);
            this.bindTexture(f_6914363);
            GlStateManager.enableCull();
            this.f_8900901.m_2081661(0.0F, 0.1F, 0.9F, 1.2F, 0.0F, 0.0625F);
            GlStateManager.popMatrix();
        }
    }
}

