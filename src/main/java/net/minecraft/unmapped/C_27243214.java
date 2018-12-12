package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.EntityRenderLayer;
import net.minecraft.client.render.entity.layer.EntityRenderLayerParent;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class C_27243214 extends EntityRenderLayer<OcelotEntity, C_92856905<OcelotEntity>> {
    private static final Identifier f_43217035 = new Identifier("textures/entity/cat/cat_collar.png");
    private final C_92856905<OcelotEntity> f_18801159 = new C_92856905<>(0.01F);

    public C_27243214(EntityRenderLayerParent<OcelotEntity, C_92856905<OcelotEntity>> entityRenderLayerParent) {
        super(entityRenderLayerParent);
    }

    public void m_24391124(OcelotEntity ocelotEntity, float f, float g, float h, float i, float j, float k, float l) {
        if (ocelotEntity.isTamed() && !ocelotEntity.isInvisible()) {
            this.bindTexture(f_43217035);
            float[] fs = ocelotEntity.m_21864498().getTextureDiffuseColors();
            GlStateManager.color(fs[0], fs[1], fs[2]);
            this.getModel().m_95427286(this.f_18801159);
            this.f_18801159.m_19609334(ocelotEntity, f, g, h);
            this.f_18801159.render(ocelotEntity, f, g, i, j, k, l);
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return true;
    }
}

