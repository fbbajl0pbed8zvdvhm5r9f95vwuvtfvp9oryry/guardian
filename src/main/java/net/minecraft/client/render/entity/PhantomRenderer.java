package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.mob.monster.PhantomEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_15553557;
import net.minecraft.unmapped.C_58555521;

@Environment(EnvType.CLIENT)
public class PhantomRenderer extends MobRenderer<PhantomEntity> {
    private static final Identifier TEXTURE_LOCATION = new Identifier("textures/entity/phantom.png");

    public PhantomRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new C_58555521(), 0.75F);
        this.addLayer(new C_15553557(this));
    }

    protected Identifier getTextureLocation(PhantomEntity phantomEntity) {
        return TEXTURE_LOCATION;
    }

    protected void applyScale(PhantomEntity phantomEntity, float f) {
        int i = phantomEntity.getPhantomSize();
        float g = 1.0F + 0.15F * i;
        GlStateManager.m_77345436(g, g, g);
        GlStateManager.m_36201038(0.0F, 1.3125F, 0.1875F);
    }

    protected void applyRotation(PhantomEntity phantomEntity, float f, float g, float h) {
        super.applyRotation(phantomEntity, f, g, h);
        GlStateManager.m_51248307(phantomEntity.pitch, 1.0F, 0.0F, 0.0F);
    }
}

