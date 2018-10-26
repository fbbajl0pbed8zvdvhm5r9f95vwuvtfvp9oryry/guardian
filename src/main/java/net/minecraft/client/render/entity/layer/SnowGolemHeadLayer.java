package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.SnowGolemRenderer;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.mob.SnowGolemEntity;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public class SnowGolemHeadLayer implements EntityRenderLayer<SnowGolemEntity> {
    private final SnowGolemRenderer parent;

    public SnowGolemHeadLayer(SnowGolemRenderer snowGolemRenderer) {
        this.parent = snowGolemRenderer;
    }

    public void render(SnowGolemEntity snowGolemEntity, float f, float g, float h, float i, float j, float k, float l) {
        if (!snowGolemEntity.isInvisible() && snowGolemEntity.isSheared()) {
            GlStateManager.m_55305366();
            this.parent.getModel().getHead().transform(0.0625F);
            float m = 0.625F;
            GlStateManager.m_36201038(0.0F, -0.34375F, 0.0F);
            GlStateManager.m_51248307(180.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.m_77345436(0.625F, -0.625F, -0.625F);
            Minecraft.getInstance().getItemInHandRenderer().render(snowGolemEntity, new ItemStack(Blocks.CARVED_PUMPKIN), ModelTransformations.Type.HEAD);
            GlStateManager.m_23590488();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return true;
    }
}

