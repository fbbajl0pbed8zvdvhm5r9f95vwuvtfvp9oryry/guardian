package net.minecraft.client.render.model.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class EnderCrystalModel extends Model {
    private final ModelPart cube;
    private final ModelPart glass = new ModelPart(this, "glass");
    private final ModelPart base;

    public EnderCrystalModel(float f, boolean bl) {
        this.glass.setTextureCoords(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8, 8, 8);
        this.cube = new ModelPart(this, "cube");
        this.cube.setTextureCoords(32, 0).addBox(-4.0F, -4.0F, -4.0F, 8, 8, 8);
        if (bl) {
            this.base = new ModelPart(this, "base");
            this.base.setTextureCoords(0, 16).addBox(-6.0F, 0.0F, -6.0F, 12, 4, 12);
        } else {
            this.base = null;
        }
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        GlStateManager.m_55305366();
        GlStateManager.m_77345436(2.0F, 2.0F, 2.0F);
        GlStateManager.m_36201038(0.0F, -0.5F, 0.0F);
        if (this.base != null) {
            this.base.render(k);
        }

        GlStateManager.m_51248307(g, 0.0F, 1.0F, 0.0F);
        GlStateManager.m_36201038(0.0F, 0.8F + h, 0.0F);
        GlStateManager.m_51248307(60.0F, 0.7071F, 0.0F, 0.7071F);
        this.glass.render(k);
        float l = 0.875F;
        GlStateManager.m_77345436(0.875F, 0.875F, 0.875F);
        GlStateManager.m_51248307(60.0F, 0.7071F, 0.0F, 0.7071F);
        GlStateManager.m_51248307(g, 0.0F, 1.0F, 0.0F);
        this.glass.render(k);
        GlStateManager.m_77345436(0.875F, 0.875F, 0.875F);
        GlStateManager.m_51248307(60.0F, 0.7071F, 0.0F, 0.7071F);
        GlStateManager.m_51248307(g, 0.0F, 1.0F, 0.0F);
        this.cube.render(k);
        GlStateManager.m_23590488();
    }
}

