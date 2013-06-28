package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.WitherEntityModel;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class WitherEntityRenderer extends MobEntityRenderer {
    private static final Identifier WITHER_INVULNERABLE_TEX = new Identifier("textures/entity/wither/wither_invulnerable.png");
    private static final Identifier WITHER_TEX = new Identifier("textures/entity/wither/wither.png");
    private int field_5213 = ((WitherEntityModel)this.model).method_4276();

    public WitherEntityRenderer() {
        super(new WitherEntityModel(), 1.0F);
    }

    public void render(WitherEntity var1, double var2, double var4, double var6, float var8, float var9) {
        BossBar.update(var1, true);
        int var10 = ((WitherEntityModel)this.model).method_4276();
        if (var10 != this.field_5213) {
            this.field_5213 = var10;
            this.model = new WitherEntityModel();
        }

        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTexture(WitherEntity var1) {
        int var2 = var1.getInvulnerabilityTime();
        return var2 > 0 && (var2 > 80 || var2 / 5 % 2 != 1) ? WITHER_INVULNERABLE_TEX : WITHER_TEX;
    }

    protected void scale(WitherEntity var1, float var2) {
        int var3 = var1.getInvulnerabilityTime();
        if (var3 > 0) {
            float var4 = 2.0F - (var3 - var2) / 220.0F * 0.5F;
            GL11.glScalef(var4, var4, var4);
        } else {
            GL11.glScalef(2.0F, 2.0F, 2.0F);
        }
    }

    protected int method_4351(WitherEntity var1, int var2, float var3) {
        if (var1.shouldRenderOverlay()) {
            if (var1.isInvisible()) {
                GL11.glDepthMask(false);
            } else {
                GL11.glDepthMask(true);
            }

            if (var2 == 1) {
                float var4 = var1.ticksAlive + var3;
                this.bindTexture(WITHER_INVULNERABLE_TEX);
                GL11.glMatrixMode(5890);
                GL11.glLoadIdentity();
                float var5 = MathHelper.cos(var4 * 0.02F) * 3.0F;
                float var6 = var4 * 0.01F;
                GL11.glTranslatef(var5, var6, 0.0F);
                this.method_5770(this.model);
                GL11.glMatrixMode(5888);
                GL11.glEnable(3042);
                float var7 = 0.5F;
                GL11.glColor4f(var7, var7, var7, 1.0F);
                GL11.glDisable(2896);
                GL11.glBlendFunc(1, 1);
                GL11.glTranslatef(0.0F, -0.01F, 0.0F);
                GL11.glScalef(1.1F, 1.1F, 1.1F);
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

    protected int method_4352(WitherEntity var1, int var2, float var3) {
        return -1;
    }
}

