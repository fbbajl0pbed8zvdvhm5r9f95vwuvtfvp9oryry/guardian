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
public class C_71834696 extends BlockEntityRenderer<LecternBlockEntity> {
    private static final Identifier f_00469603 = new Identifier("textures/entity/enchanting_table_book.png");
    private final EnchantingTableBookModel f_13830205 = new EnchantingTableBookModel();

    public void m_26496906(LecternBlockEntity lecternBlockEntity, double d, double e, double f, float g, int i) {
        BlockState blockState = lecternBlockEntity.getBlockState();
        if (blockState.get(LecternBlock.HAS_BOOK)) {
            GlStateManager.pushMatrix();
            GlStateManager.translate((float)d + 0.5F, (float)e + 1.0F + 0.0625F, (float)f + 0.5F);
            float h = blockState.get(LecternBlock.FACING).clockwiseY().getRotation();
            GlStateManager.rotate(-h, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(67.5F, 0.0F, 0.0F, 1.0F);
            GlStateManager.translate(0.0F, -0.125F, 0.0F);
            this.bindTexture(f_00469603);
            GlStateManager.enableCull();
            this.f_13830205.m_14592399(0.0F, 0.1F, 0.9F, 1.2F, 0.0F, 0.0625F);
            GlStateManager.popMatrix();
        }
    }
}

