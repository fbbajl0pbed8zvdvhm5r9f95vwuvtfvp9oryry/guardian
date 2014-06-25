package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.block.entity.SkullModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.projectile.WitherSkullEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class WitherSkullRenderer extends EntityRenderer {
    private static final Identifier WITHER_INVULNERABLE_LOCATION = new Identifier("textures/entity/wither/wither_invulnerable.png");
    private static final Identifier WITHER_LOCATION = new Identifier("textures/entity/wither/wither.png");
    private final SkullModel model = new SkullModel();

    public WitherSkullRenderer(EntityRenderDispatcher var1) {
        super(var1);
    }

    private float getYaw(float var1, float var2, float var3) {
        float var4 = var2 - var1;

        while (var4 < -180.0F) {
            var4 += 360.0F;
        }

        while (var4 >= 180.0F) {
            var4 -= 360.0F;
        }

        return var1 + var3 * var4;
    }

    public void render(WitherSkullEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        GlStateManager.disableCull();
        float var10 = this.getYaw(var1.lastYaw, var1.yaw, var9);
        float var11 = var1.lastPitch + (var1.pitch - var1.lastPitch) * var9;
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        float var12 = 0.0625F;
        GlStateManager.enableRescaleNormal();
        GL11.glScalef(-1.0F, -1.0F, 1.0F);
        GlStateManager.enableAlphaTest();
        this.bindTexture(var1);
        this.model.render(var1, 0.0F, 0.0F, 0.0F, var10, var11, var12);
        GL11.glPopMatrix();
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTextureLocation(WitherSkullEntity var1) {
        return var1.isCharged() ? WITHER_INVULNERABLE_LOCATION : WITHER_LOCATION;
    }
}

