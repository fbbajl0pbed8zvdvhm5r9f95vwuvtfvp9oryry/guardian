package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.monster.PhantomEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_2384242;
import net.minecraft.unmapped.C_3470630;

@Environment(EnvType.CLIENT)
public class PhantomRenderer extends MobRenderer<PhantomEntity> {
    private static final Identifier TEXTURE_LOCATION = new Identifier("textures/entity/phantom.png");
    int f_7990037 = ((C_3470630)this.getModel()).m_2825010();

    public PhantomRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new C_3470630(), 0.75F);
        this.addLayer(new C_2384242(this));
    }

    public void render(PhantomEntity phantomEntity, double d, double e, double f, float g, float h) {
        if (this.f_7990037 != ((C_3470630)this.getModel()).m_2825010()) {
            this.model = new C_3470630();
            this.f_7990037 = ((C_3470630)this.getModel()).m_2825010();
        }

        super.render(phantomEntity, d, e, f, g, h);
    }

    protected Identifier getTextureLocation(PhantomEntity phantomEntity) {
        return TEXTURE_LOCATION;
    }

    protected void applyScale(PhantomEntity phantomEntity, float f) {
        int i = phantomEntity.getPhantomSize();
        float g = 1.0F + 0.15F * i;
        GlStateManager.scalef(g, g, g);
        GlStateManager.translatef(0.0F, 1.3125F, 0.1875F);
    }

    protected void applyRotation(PhantomEntity phantomEntity, float f, float g, float h) {
        super.applyRotation(phantomEntity, f, g, h);
        GlStateManager.rotatef(phantomEntity.pitch, 1.0F, 0.0F, 0.0F);
    }
}

