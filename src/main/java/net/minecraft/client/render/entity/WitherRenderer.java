package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.BossBar;
import net.minecraft.client.render.entity.layer.WitherChargeLayer;
import net.minecraft.client.render.model.entity.WitherModel;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.monster.boss.WitherEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class WitherRenderer extends MobRenderer {
    private static final Identifier WITHER_INVULNERABLE_LOCATION = new Identifier("textures/entity/wither/wither_invulnerable.png");
    private static final Identifier WITHER_LOCATION = new Identifier("textures/entity/wither/wither.png");
    private final WitherChargeLayer f_36236647 = new WitherChargeLayer(this);

    public WitherRenderer(EntityRenderDispatcher var1) {
        super(var1, new WitherModel(0.0F), 1.0F);
    }

    public void render(WitherEntity var1, double var2, double var4, double var6, float var8, float var9) {
        BossBar.update(var1, true);
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTextureLocation(WitherEntity var1) {
        int var2 = var1.getInvulnerabilityTimer();
        return var2 > 0 && (var2 > 80 || var2 / 5 % 2 != 1) ? WITHER_INVULNERABLE_LOCATION : WITHER_LOCATION;
    }

    protected void renderLayers(WitherEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        super.renderLayers(var1, var2, var3, var4, var5, var6, var7, var8);
        this.f_36236647.render(var1, var2, var3, var4, var5, var6, var7, var8);
    }

    protected void applyScale(WitherEntity var1, float var2) {
        float var3 = 2.0F;
        int var4 = var1.getInvulnerabilityTimer();
        if (var4 > 0) {
            var3 -= (var4 - var2) / 220.0F * 0.5F;
        }

        GL11.glScalef(var3, var3, var3);
    }
}

