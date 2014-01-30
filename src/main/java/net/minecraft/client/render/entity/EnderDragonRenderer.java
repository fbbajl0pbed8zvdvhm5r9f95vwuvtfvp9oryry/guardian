package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.BossBar;
import net.minecraft.client.render.entity.layer.EnderDragonDeathLayer;
import net.minecraft.client.render.entity.layer.EnderDragonEyesLayer;
import net.minecraft.client.render.model.entity.EnderDragonModel;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class EnderDragonRenderer extends MobRenderer {
    private static final Identifier ENDER_CRYSTAL_BEAM_LOCATION = new Identifier("textures/entity/endercrystal/endercrystal_beam.png");
    private static final Identifier DRAGON_EXPLODING_LOCATION = new Identifier("textures/entity/enderdragon/dragon_exploding.png");
    private static final Identifier DRAGON_LOCATION = new Identifier("textures/entity/enderdragon/dragon.png");
    private final EnderDragonEyesLayer f_02916251 = new EnderDragonEyesLayer(this);
    private final EnderDragonDeathLayer f_27517050 = new EnderDragonDeathLayer();
    protected EnderDragonModel model = (EnderDragonModel)this.model;

    public EnderDragonRenderer(EntityRenderDispatcher var1) {
        super(var1, new EnderDragonModel(0.0F), 0.5F);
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
            this.renderCrystalBeam(var1, var2, var4, var6, var9);
        }
    }

    protected void renderCrystalBeam(EnderDragonEntity var1, double var2, double var4, double var6, float var8) {
        float var9 = var1.connectedCrystal.renderTicks + var8;
        float var10 = MathHelper.sin(var9 * 0.2F) / 2.0F + 0.5F;
        var10 = (var10 * var10 + var10) * 0.2F;
        float var11 = (float)(var1.connectedCrystal.x - var1.x - (var1.lastX - var1.x) * (1.0F - var8));
        float var12 = (float)(var10 + var1.connectedCrystal.y - 1.0 - var1.y - (var1.lastY - var1.y) * (1.0F - var8));
        float var13 = (float)(var1.connectedCrystal.z - var1.z - (var1.lastZ - var1.z) * (1.0F - var8));
        float var14 = MathHelper.sqrt(var11 * var11 + var13 * var13);
        float var15 = MathHelper.sqrt(var11 * var11 + var12 * var12 + var13 * var13);
        GL11.glPushMatrix();
        GL11.glTranslatef((float)var2, (float)var4 + 2.0F, (float)var6);
        GL11.glRotatef((float)(-Math.atan2(var13, var11)) * 180.0F / (float) Math.PI - 90.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef((float)(-Math.atan2(var14, var12)) * 180.0F / (float) Math.PI - 90.0F, 1.0F, 0.0F, 0.0F);
        Tesselator var16 = Tesselator.INSTANCE;
        Lighting.turnOff();
        GL11.glDisable(2884);
        this.bindTexture(ENDER_CRYSTAL_BEAM_LOCATION);
        GL11.glShadeModel(7425);
        float var17 = 0.0F - (var1.ticks + var8) * 0.01F;
        float var18 = MathHelper.sqrt(var11 * var11 + var12 * var12 + var13 * var13) / 32.0F - (var1.ticks + var8) * 0.01F;
        var16.begin(5);
        byte var19 = 8;

        for (int var20 = 0; var20 <= var19; var20++) {
            float var21 = MathHelper.sin(var20 % var19 * (float) Math.PI * 2.0F / var19) * 0.75F;
            float var22 = MathHelper.cos(var20 % var19 * (float) Math.PI * 2.0F / var19) * 0.75F;
            float var23 = var20 % var19 * 1.0F / var19;
            var16.color(0);
            var16.vertex(var21 * 0.2F, var22 * 0.2F, 0.0, var23, var18);
            var16.color(16777215);
            var16.vertex(var21, var22, var15, var23, var17);
        }

        var16.end();
        GL11.glEnable(2884);
        GL11.glShadeModel(7424);
        Lighting.turnOn();
        GL11.glPopMatrix();
    }

    protected Identifier getTextureLocation(EnderDragonEntity var1) {
        return DRAGON_LOCATION;
    }

    protected void renderLayers(EnderDragonEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        super.renderLayers(var1, var2, var3, var4, var5, var6, var7, var8);
        this.f_02916251.render(var1, var2, var3, var4, var5, var6, var7, var8);
        this.f_27517050.render(var1, var2, var3, var4, var5, var6, var7, var8);
    }
}

