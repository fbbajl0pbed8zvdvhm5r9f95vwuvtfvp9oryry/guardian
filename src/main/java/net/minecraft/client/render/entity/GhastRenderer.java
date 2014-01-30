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

    public GhastRenderer(EntityRenderDispatcher var1) {
        super(var1, new GhastModel(), 0.5F);
    }

    protected Identifier getTextureLocation(GhastEntity var1) {
        return var1.isCharging() ? GHAST_SHOOTING_LOCATION : GHAST_LOCATION;
    }

    protected void applyScale(GhastEntity var1, float var2) {
        float var3 = (var1.lastChargeTicks + (var1.chargeTicks - var1.lastChargeTicks) * var2) / 20.0F;
        if (var3 < 0.0F) {
            var3 = 0.0F;
        }

        var3 = 1.0F / (var3 * var3 * var3 * var3 * var3 * 2.0F + 1.0F);
        float var4 = (8.0F + var3) / 2.0F;
        float var5 = (8.0F + 1.0F / var3) / 2.0F;
        GL11.glScalef(var5, var4, var5);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }
}

