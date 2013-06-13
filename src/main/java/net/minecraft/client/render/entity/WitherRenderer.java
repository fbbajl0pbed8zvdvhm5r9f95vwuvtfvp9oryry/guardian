package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.BossBar;
import net.minecraft.client.render.model.entity.WitherModel;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.monster.boss.WitherEntity;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class WitherRenderer extends MobRenderer {
    private static final Identifier WITHER_INVULNERABLE_LOCATION = new Identifier("textures/entity/wither/wither_invulnerable.png");
    private static final Identifier WITHER_LOCATION = new Identifier("textures/entity/wither/wither.png");
    private int handModel = ((WitherModel)this.model).maxHands();

    public WitherRenderer() {
        super(new WitherModel(), 1.0F);
    }

    public void render(WitherEntity var1, double var2, double var4, double var6, float var8, float var9) {
        BossBar.update(var1, true);
        int var10 = ((WitherModel)this.model).maxHands();
        if (var10 != this.handModel) {
            this.handModel = var10;
            this.model = new WitherModel();
        }

        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTextureLocation(WitherEntity var1) {
        int var2 = var1.getInvulnerabilityTimer();
        return var2 > 0 && (var2 > 80 || var2 / 5 % 2 != 1) ? WITHER_INVULNERABLE_LOCATION : WITHER_LOCATION;
    }

    protected void applyScale(WitherEntity var1, float var2) {
        int var3 = var1.getInvulnerabilityTimer();
        if (var3 > 0) {
            float var4 = 2.0F - (var3 - var2) / 220.0F * 0.5F;
            GL11.glScalef(var4, var4, var4);
        } else {
            GL11.glScalef(2.0F, 2.0F, 2.0F);
        }
    }

    protected int bindTexture(WitherEntity var1, int var2, float var3) {
        if (var1.isAtHalfHealth()) {
            if (var1.isInvisible()) {
                GL11.glDepthMask(false);
            } else {
                GL11.glDepthMask(true);
            }

            if (var2 == 1) {
                float var4 = var1.ticks + var3;
                this.bindTexture(WITHER_INVULNERABLE_LOCATION);
                GL11.glMatrixMode(5890);
                GL11.glLoadIdentity();
                float var5 = MathHelper.cos(var4 * 0.02F) * 3.0F;
                float var6 = var4 * 0.01F;
                GL11.glTranslatef(var5, var6, 0.0F);
                this.setDecorationModel(this.model);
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

    protected int bindDecorationTexture(WitherEntity var1, int var2, float var3) {
        return -1;
    }
}

