package net.minecraft.client.render.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.SalmonModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.water.SalmonEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class SalmonRenderer extends MobRenderer<SalmonEntity> {
    private static final Identifier TEXTURE_LOCATION = new Identifier("textures/entity/fish/salmon_mob.png");
    private int f_60648199;

    public SalmonRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new SalmonModel(), 0.1F);
    }

    @Nullable
    protected Identifier getTextureLocation(SalmonEntity salmonEntity) {
        return TEXTURE_LOCATION;
    }

    public void render(SalmonEntity salmonEntity, double d, double e, double f, float g, float h) {
        int i = ((SalmonModel)this.model).m_30288593();
        if (i != this.f_60648199) {
            this.model = new SalmonModel();
            this.f_60648199 = i;
        }

        super.render(salmonEntity, d, e, f, g, h);
    }

    protected void applyRotation(SalmonEntity salmonEntity, float f, float g, float h) {
        super.applyRotation(salmonEntity, f, g, h);
        float i = 1.0F;
        float j = 1.0F;
        if (!salmonEntity.isInWater()) {
            i = 1.3F;
            j = 1.7F;
        }

        float k = i * 4.3F * MathHelper.sin(j * 0.6F * f);
        GlStateManager.rotatef(k, 0.0F, 1.0F, 0.0F);
        if (!salmonEntity.isInWater()) {
            GlStateManager.rotatef(90.0F, 0.0F, 0.0F, 1.0F);
        }
    }
}

