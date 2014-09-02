package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.feature.WitherArmorFeatureRenderer;
import net.minecraft.client.render.entity.model.WitherEntityModel;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class WitherEntityRenderer extends MobEntityRenderer {
    private static final Identifier WITHER_INVULNERABLE_TEX = new Identifier("textures/entity/wither/wither_invulnerable.png");
    private static final Identifier WITHER_TEX = new Identifier("textures/entity/wither/wither.png");

    public WitherEntityRenderer(EntityRenderDispatcher var1) {
        super(var1, new WitherEntityModel(0.0F), 1.0F);
        this.addFeature(new WitherArmorFeatureRenderer(this));
    }

    public void render(WitherEntity var1, double var2, double var4, double var6, float var8, float var9) {
        BossBar.update(var1, true);
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTexture(WitherEntity var1) {
        int var2 = var1.getInvulnerabilityTime();
        return var2 > 0 && (var2 > 80 || var2 / 5 % 2 != 1) ? WITHER_INVULNERABLE_TEX : WITHER_TEX;
    }

    protected void scale(WitherEntity var1, float var2) {
        float var3 = 2.0F;
        int var4 = var1.getInvulnerabilityTime();
        if (var4 > 0) {
            var3 -= (var4 - var2) / 220.0F * 0.5F;
        }

        GlStateManager.scale(var3, var3, var3);
    }
}

