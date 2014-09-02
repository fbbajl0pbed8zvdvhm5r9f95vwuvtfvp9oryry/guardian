package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.SkullEntityModel;
import net.minecraft.entity.projectile.WitherSkullEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class WitherSkullEntityRenderer extends EntityRenderer {
    private static final Identifier field_6535 = new Identifier("textures/entity/wither/wither_invulnerable.png");
    private static final Identifier field_6536 = new Identifier("textures/entity/wither/wither.png");
    private final SkullEntityModel field_5214 = new SkullEntityModel();

    public WitherSkullEntityRenderer(EntityRenderDispatcher var1) {
        super(var1);
    }

    private float method_4353(float var1, float var2, float var3) {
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
        GlStateManager.pushMatrix();
        GlStateManager.disableCull();
        float var10 = this.method_4353(var1.prevYaw, var1.yaw, var9);
        float var11 = var1.prevPitch + (var1.pitch - var1.prevPitch) * var9;
        GlStateManager.translate((float)var2, (float)var4, (float)var6);
        float var12 = 0.0625F;
        GlStateManager.enableRescaleNormal();
        GlStateManager.scale(-1.0F, -1.0F, 1.0F);
        GlStateManager.enableAlphaTest();
        this.bindTexture(var1);
        this.field_5214.render(var1, 0.0F, 0.0F, 0.0F, var10, var11, var12);
        GlStateManager.popMatrix();
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTexture(WitherSkullEntity var1) {
        return var1.isCharged() ? field_6535 : field_6536;
    }
}

