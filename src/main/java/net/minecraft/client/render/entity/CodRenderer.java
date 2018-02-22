package net.minecraft.client.render.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.water.CodEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_34112184;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class CodRenderer extends MobRenderer<CodEntity> {
    private static final Identifier TEXTURE = new Identifier("textures/entity/fish/cod_mob.png");
    private int f_93595146;

    public CodRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new C_34112184(), 0.1F);
    }

    @Nullable
    protected Identifier getTextureLocation(CodEntity codEntity) {
        return TEXTURE;
    }

    public void render(CodEntity codEntity, double d, double e, double f, float g, float h) {
        int i = ((C_34112184)this.model).m_26516369();
        if (i != this.f_93595146) {
            this.model = new C_34112184();
            this.f_93595146 = i;
        }

        super.render(codEntity, d, e, f, g, h);
    }

    protected void applyRotation(CodEntity codEntity, float f, float g, float h) {
        super.applyRotation(codEntity, f, g, h);
        float i = 4.3F * MathHelper.sin(0.6F * f);
        GlStateManager.rotatef(i, 0.0F, 1.0F, 0.0F);
        if (!codEntity.isInWater()) {
            GlStateManager.rotatef(90.0F, 0.0F, 0.0F, 1.0F);
        }
    }
}

