package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.CreeperChargeLayer;
import net.minecraft.client.render.model.entity.CreeperModel;
import net.minecraft.entity.living.mob.monster.CreeperEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class CreeperRenderer extends MobRenderer<CreeperEntity, CreeperModel<CreeperEntity>> {
    private static final Identifier CREEPER_LOCATION = new Identifier("textures/entity/creeper/creeper.png");

    public CreeperRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new CreeperModel<>(), 0.5F);
        this.addLayer(new CreeperChargeLayer(this));
    }

    protected void applyScale(CreeperEntity creeperEntity, float f) {
        float g = creeperEntity.getFuse(f);
        float h = 1.0F + MathHelper.sin(g * 100.0F) * g * 0.01F;
        g = MathHelper.clamp(g, 0.0F, 1.0F);
        g *= g;
        g *= g;
        float i = (1.0F + g * 0.4F) * h;
        float j = (1.0F + g * 0.1F) / h;
        GlStateManager.scalef(i, j, i);
    }

    protected int getOverlayColor(CreeperEntity creeperEntity, float f, float g) {
        float h = creeperEntity.getFuse(g);
        if ((int)(h * 10.0F) % 2 == 0) {
            return 0;
        }

        int i = (int)(h * 0.2F * 255.0F);
        i = MathHelper.clamp(i, 0, 255);
        return i << 24 | 822083583;
    }

    protected Identifier getTextureLocation(CreeperEntity creeperEntity) {
        return CREEPER_LOCATION;
    }
}

