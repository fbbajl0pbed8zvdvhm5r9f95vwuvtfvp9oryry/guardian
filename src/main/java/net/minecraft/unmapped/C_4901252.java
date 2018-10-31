package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.OcelotRenderer;
import net.minecraft.client.render.entity.layer.EntityRenderLayer;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class C_4901252 implements EntityRenderLayer<OcelotEntity> {
    private static final Identifier f_8659474 = new Identifier("textures/entity/cat/cat_collar.png");
    private final OcelotRenderer f_4274199;
    private final C_9881543 f_7072525 = new C_9881543(0.01F);

    public C_4901252(OcelotRenderer ocelotRenderer) {
        this.f_4274199 = ocelotRenderer;
    }

    public void render(OcelotEntity ocelotEntity, float f, float g, float h, float i, float j, float k, float l) {
        if (ocelotEntity.isTamed() && !ocelotEntity.isInvisible()) {
            this.f_4274199.bindTexture(f_8659474);
            float[] fs = ocelotEntity.m_8261523().getTextureDiffuseColors();
            GlStateManager.color3f(fs[0], fs[1], fs[2]);
            this.f_7072525.copyPropertiesFrom(this.f_4274199.getModel());
            this.f_7072525.prepare(ocelotEntity, f, g, h);
            this.f_7072525.render(ocelotEntity, f, g, i, j, k, l);
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return true;
    }
}

