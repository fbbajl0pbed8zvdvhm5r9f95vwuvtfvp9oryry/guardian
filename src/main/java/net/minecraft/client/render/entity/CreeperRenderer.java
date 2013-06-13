package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.entity.CreeperModel;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.monster.CreeperEntity;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class CreeperRenderer extends MobRenderer {
    private static final Identifier CREEPER_CHARGE_LOCATION = new Identifier("textures/entity/creeper/creeper_armor.png");
    private static final Identifier CREEPER_LOCATION = new Identifier("textures/entity/creeper/creeper.png");
    private Model model = new CreeperModel(2.0F);

    public CreeperRenderer() {
        super(new CreeperModel(), 0.5F);
    }

    protected void applyScale(CreeperEntity var1, float var2) {
        float var3 = var1.getFuse(var2);
        float var4 = 1.0F + MathHelper.sin(var3 * 100.0F) * var3 * 0.01F;
        if (var3 < 0.0F) {
            var3 = 0.0F;
        }

        if (var3 > 1.0F) {
            var3 = 1.0F;
        }

        var3 *= var3;
        var3 *= var3;
        float var5 = (1.0F + var3 * 0.4F) * var4;
        float var6 = (1.0F + var3 * 0.1F) / var4;
        GL11.glScalef(var5, var6, var5);
    }

    protected int getOverlayColor(CreeperEntity var1, float var2, float var3) {
        float var4 = var1.getFuse(var3);
        if ((int)(var4 * 10.0F) % 2 == 0) {
            return 0;
        }

        int var5 = (int)(var4 * 0.2F * 255.0F);
        if (var5 < 0) {
            var5 = 0;
        }

        if (var5 > 255) {
            var5 = 255;
        }

        short var6 = 255;
        short var7 = 255;
        short var8 = 255;
        return var5 << 24 | var6 << 16 | var7 << 8 | var8;
    }

    protected int bindTexture(CreeperEntity var1, int var2, float var3) {
        if (var1.isCharged()) {
            if (var1.isInvisible()) {
                GL11.glDepthMask(false);
            } else {
                GL11.glDepthMask(true);
            }

            if (var2 == 1) {
                float var4 = var1.ticks + var3;
                this.bindTexture(CREEPER_CHARGE_LOCATION);
                GL11.glMatrixMode(5890);
                GL11.glLoadIdentity();
                float var5 = var4 * 0.01F;
                float var6 = var4 * 0.01F;
                GL11.glTranslatef(var5, var6, 0.0F);
                this.setDecorationModel(this.model);
                GL11.glMatrixMode(5888);
                GL11.glEnable(3042);
                float var7 = 0.5F;
                GL11.glColor4f(var7, var7, var7, 1.0F);
                GL11.glDisable(2896);
                GL11.glBlendFunc(1, 1);
                return 1;
            }

            if (var2 == 2) {
                GL11.glMatrixMode(5890);
                GL11.glLoadIdentity();
                GL11.glMatrixMode(5888);
                GL11.glEnable(2896);
                GL11.glDisable(3042);
            }
        }

        return -1;
    }

    protected int bindDecorationTexture(CreeperEntity var1, int var2, float var3) {
        return -1;
    }

    protected Identifier getTextureLocation(CreeperEntity var1) {
        return CREEPER_LOCATION;
    }
}

