package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.GhastModel;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.monster.GhastEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class GhastRenderer extends MobRenderer {
    private static final Identifier GHAST_LOCATION = new Identifier("textures/entity/ghast/ghast.png");
    private static final Identifier GHAST_SHOOTING_LOCATION = new Identifier("textures/entity/ghast/ghast_shooting.png");

    public GhastRenderer() {
        super(new GhastModel(), 0.5F);
    }

    protected Identifier getTextureLocation(GhastEntity var1) {
        return var1.isCharging() ? GHAST_SHOOTING_LOCATION : GHAST_LOCATION;
    }

    protected void applyScale(GhastEntity var1, float var2) {
        GhastEntity var3 = var1;
        float var4 = (var3.lastChargeTicks + (var3.chargeTicks - var3.lastChargeTicks) * var2) / 20.0F;
        if (var4 < 0.0F) {
            var4 = 0.0F;
        }

        var4 = 1.0F / (var4 * var4 * var4 * var4 * var4 * 2.0F + 1.0F);
        float var5 = (8.0F + var4) / 2.0F;
        float var6 = (8.0F + 1.0F / var4) / 2.0F;
        GL11.glScalef(var6, var5, var6);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }
}

