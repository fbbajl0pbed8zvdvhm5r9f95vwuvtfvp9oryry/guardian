package net.minecraft.client.render.entity;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.BossBar;
import net.minecraft.client.render.model.entity.EnderDragonModel;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class EnderDragonRenderer extends MobRenderer {
    private static final Identifier DRAGON_EXPLODING_LOCATION = new Identifier("textures/entity/enderdragon/dragon_exploding.png");
    private static final Identifier ENDER_CRYSTAL_BEAM_LOCATION = new Identifier("textures/entity/endercrystal/endercrystal_beam.png");
    private static final Identifier DRAGON_EYES_LOCATION = new Identifier("textures/entity/enderdragon/dragon_eyes.png");
    private static final Identifier DRAGON_LOCATION = new Identifier("textures/entity/enderdragon/dragon.png");
    protected EnderDragonModel model = (EnderDragonModel)this.model;

    public EnderDragonRenderer() {
        super(new EnderDragonModel(0.0F), 0.5F);
        this.setDecorationModel(this.model);
    }

    protected void applyRotation(EnderDragonEntity var1, float var2, float var3, float var4) {
        float var5 = (float)var1.getSegmentProperties(7, var4)[0];
        float var6 = (float)(var1.getSegmentProperties(5, var4)[1] - var1.getSegmentProperties(10, var4)[1]);
        GL11.glRotatef(-var5, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(var6 * 10.0F, 1.0F, 0.0F, 0.0F);
        GL11.glTranslatef(0.0F, 0.0F, 1.0F);
        if (var1.deathTicks > 0) {
            float var7 = (var1.deathTicks + var4 - 1.0F) / 20.0F * 1.6F;
            var7 = MathHelper.sqrt(var7);
            if (var7 > 1.0F) {
                var7 = 1.0F;
            }

            GL11.glRotatef(var7 * this.getDeathYaw(var1), 0.0F, 0.0F, 1.0F);
        }
    }

    protected void renderModel(EnderDragonEntity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        if (var1.ticksSinceDeath > 0) {
            float var8 = var1.ticksSinceDeath / 200.0F;
            GL11.glDepthFunc(515);
            GL11.glEnable(3008);
            GL11.glAlphaFunc(516, var8);
            this.bindTexture(DRAGON_EXPLODING_LOCATION);
            this.model.render(var1, var2, var3, var4, var5, var6, var7);
            GL11.glAlphaFunc(516, 0.1F);
            GL11.glDepthFunc(514);
        }

        this.bindTexture(var1);
        this.model.render(var1, var2, var3, var4, var5, var6, var7);
        if (var1.damagedTimer > 0) {
            GL11.glDepthFunc(514);
            GL11.glDisable(3553);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            GL11.glColor4f(1.0F, 0.0F, 0.0F, 0.5F);
            this.model.render(var1, var2, var3, var4, var5, var6, var7);
            GL11.glEnable(3553);
            GL11.glDisable(3042);
            GL11.glDepthFunc(515);
        }
    }

    public void render(EnderDragonEntity var1, double var2, double var4, double var6, float var8, float var9) {
        BossBar.update(var1, false);
        super.render(var1, var2, var4, var6, var8, var9);
        if (var1.connectedCrystal != null) {
            float var10 = var1.connectedCrystal.renderTicks + var9;
            float var11 = MathHelper.sin(var10 * 0.2F) / 2.0F + 0.5F;
            var11 = (var11 * var11 + var11) * 0.2F;
            float var12 = (float)(var1.connectedCrystal.x - var1.x - (var1.lastX - var1.x) * (1.0F - var9));
            float var13 = (float)(var11 + var1.connectedCrystal.y - 1.0 - var1.y - (var1.lastY - var1.y) * (1.0F - var9));
            float var14 = (float)(var1.connectedCrystal.z - var1.z - (var1.lastZ - var1.z) * (1.0F - var9));
            float var15 = MathHelper.sqrt(var12 * var12 + var14 * var14);
            float var16 = MathHelper.sqrt(var12 * var12 + var13 * var13 + var14 * var14);
            GL11.glPushMatrix();
            GL11.glTranslatef((float)var2, (float)var4 + 2.0F, (float)var6);
            GL11.glRotatef((float)(-Math.atan2(var14, var12)) * 180.0F / (float) Math.PI - 90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef((float)(-Math.atan2(var15, var13)) * 180.0F / (float) Math.PI - 90.0F, 1.0F, 0.0F, 0.0F);
            Tesselator var17 = Tesselator.INSTANCE;
            Lighting.turnOff();
            GL11.glDisable(2884);
            this.bindTexture(ENDER_CRYSTAL_BEAM_LOCATION);
            GL11.glShadeModel(7425);
            float var18 = 0.0F - (var1.ticks + var9) * 0.01F;
            float var19 = MathHelper.sqrt(var12 * var12 + var13 * var13 + var14 * var14) / 32.0F - (var1.ticks + var9) * 0.01F;
            var17.begin(5);
            byte var20 = 8;

            for (int var21 = 0; var21 <= var20; var21++) {
                float var22 = MathHelper.sin(var21 % var20 * (float) Math.PI * 2.0F / var20) * 0.75F;
                float var23 = MathHelper.cos(var21 % var20 * (float) Math.PI * 2.0F / var20) * 0.75F;
                float var24 = var21 % var20 * 1.0F / var20;
                var17.color(0);
                var17.vertex(var22 * 0.2F, var23 * 0.2F, 0.0, var24, var19);
                var17.color(16777215);
                var17.vertex(var22, var23, var16, var24, var18);
            }

            var17.end();
            GL11.glEnable(2884);
            GL11.glShadeModel(7424);
            Lighting.turnOn();
            GL11.glPopMatrix();
        }
    }

    protected Identifier getTextureLocation(EnderDragonEntity var1) {
        return DRAGON_LOCATION;
    }

    protected void renderMore(EnderDragonEntity var1, float var2) {
        super.renderMore(var1, var2);
        Tesselator var3 = Tesselator.INSTANCE;
        if (var1.ticksSinceDeath > 0) {
            Lighting.turnOff();
            float var4 = (var1.ticksSinceDeath + var2) / 200.0F;
            float var5 = 0.0F;
            if (var4 > 0.8F) {
                var5 = (var4 - 0.8F) / 0.2F;
            }

            Random var6 = new Random(432L);
            GL11.glDisable(3553);
            GL11.glShadeModel(7425);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 1);
            GL11.glDisable(3008);
            GL11.glEnable(2884);
            GL11.glDepthMask(false);
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, -1.0F, -2.0F);

            for (int var7 = 0; var7 < (var4 + var4 * var4) / 2.0F * 60.0F; var7++) {
                GL11.glRotatef(var6.nextFloat() * 360.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(var6.nextFloat() * 360.0F, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(var6.nextFloat() * 360.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(var6.nextFloat() * 360.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(var6.nextFloat() * 360.0F, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(var6.nextFloat() * 360.0F + var4 * 90.0F, 0.0F, 0.0F, 1.0F);
                var3.begin(6);
                float var8 = var6.nextFloat() * 20.0F + 5.0F + var5 * 10.0F;
                float var9 = var6.nextFloat() * 2.0F + 1.0F + var5 * 2.0F;
                var3.color(16777215, (int)(255.0F * (1.0F - var5)));
                var3.vertex(0.0, 0.0, 0.0);
                var3.color(16711935, 0);
                var3.vertex(-0.866 * var9, var8, -0.5F * var9);
                var3.vertex(0.866 * var9, var8, -0.5F * var9);
                var3.vertex(0.0, var8, 1.0F * var9);
                var3.vertex(-0.866 * var9, var8, -0.5F * var9);
                var3.end();
            }

            GL11.glPopMatrix();
            GL11.glDepthMask(true);
            GL11.glDisable(2884);
            GL11.glDisable(3042);
            GL11.glShadeModel(7424);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glEnable(3553);
            GL11.glEnable(3008);
            Lighting.turnOn();
        }
    }

    protected int bindTexture(EnderDragonEntity var1, int var2, float var3) {
        if (var2 == 1) {
            GL11.glDepthFunc(515);
        }

        if (var2 != 0) {
            return -1;
        }

        this.bindTexture(DRAGON_EYES_LOCATION);
        float var4 = 1.0F;
        GL11.glEnable(3042);
        GL11.glDisable(3008);
        GL11.glBlendFunc(1, 1);
        GL11.glDisable(2896);
        GL11.glDepthFunc(514);
        char var5 = '\uf0f0';
        int var6 = var5 % 65536;
        int var7 = var5 / 65536;
        GLX.multiTexCoord2f(GLX.GL_TEXTURE1, var6 / 1.0F, var7 / 1.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glEnable(2896);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, var4);
        return 1;
    }
}

