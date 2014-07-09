package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.BossBar;
import net.minecraft.client.render.entity.layer.EnderDragonDeathLayer;
import net.minecraft.client.render.entity.layer.EnderDragonEyesLayer;
import net.minecraft.client.render.model.entity.EnderDragonModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class EnderDragonRenderer extends MobRenderer {
    private static final Identifier ENDER_CRYSTAL_BEAM_LOCATION = new Identifier("textures/entity/endercrystal/endercrystal_beam.png");
    private static final Identifier DRAGON_EXPLODING_LOCATION = new Identifier("textures/entity/enderdragon/dragon_exploding.png");
    private static final Identifier DRAGON_LOCATION = new Identifier("textures/entity/enderdragon/dragon.png");
    protected EnderDragonModel model = (EnderDragonModel)this.model;

    public EnderDragonRenderer(EntityRenderDispatcher var1) {
        super(var1, new EnderDragonModel(0.0F), 0.5F);
        this.addLayer(new EnderDragonEyesLayer(this));
        this.addLayer(new EnderDragonDeathLayer());
    }

    protected void applyRotation(EnderDragonEntity var1, float var2, float var3, float var4) {
        float var5 = (float)var1.getSegmentProperties(7, var4)[0];
        float var6 = (float)(var1.getSegmentProperties(5, var4)[1] - var1.getSegmentProperties(10, var4)[1]);
        GlStateManager.rotatef(-var5, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(var6 * 10.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.translatef(0.0F, 0.0F, 1.0F);
        if (var1.deathTicks > 0) {
            float var7 = (var1.deathTicks + var4 - 1.0F) / 20.0F * 1.6F;
            var7 = MathHelper.sqrt(var7);
            if (var7 > 1.0F) {
                var7 = 1.0F;
            }

            GlStateManager.rotatef(var7 * this.getDeathYaw(var1), 0.0F, 0.0F, 1.0F);
        }
    }

    protected void renderModel(EnderDragonEntity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        if (var1.ticksSinceDeath > 0) {
            float var8 = var1.ticksSinceDeath / 200.0F;
            GlStateManager.depthFunc(515);
            GlStateManager.enableAlphaTest();
            GlStateManager.alphaFunc(516, var8);
            this.bindTexture(DRAGON_EXPLODING_LOCATION);
            this.model.render(var1, var2, var3, var4, var5, var6, var7);
            GlStateManager.alphaFunc(516, 0.1F);
            GlStateManager.depthFunc(514);
        }

        this.bindTexture(var1);
        this.model.render(var1, var2, var3, var4, var5, var6, var7);
        if (var1.damagedTimer > 0) {
            GlStateManager.depthFunc(514);
            GlStateManager.disableTexture();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            GlStateManager.color4f(1.0F, 0.0F, 0.0F, 0.5F);
            this.model.render(var1, var2, var3, var4, var5, var6, var7);
            GlStateManager.enableTexture();
            GlStateManager.disableBlend();
            GlStateManager.depthFunc(515);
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
        GlStateManager.pushMatrix();
        GlStateManager.translatef((float)var2, (float)var4 + 2.0F, (float)var6);
        GlStateManager.rotatef((float)(-Math.atan2(var13, var11)) * 180.0F / (float) Math.PI - 90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef((float)(-Math.atan2(var14, var12)) * 180.0F / (float) Math.PI - 90.0F, 1.0F, 0.0F, 0.0F);
        Tesselator var16 = Tesselator.getInstance();
        BufferBuilder var17 = var16.getBuffer();
        Lighting.turnOff();
        GlStateManager.disableCull();
        this.bindTexture(ENDER_CRYSTAL_BEAM_LOCATION);
        GlStateManager.shadeModel(7425);
        float var18 = 0.0F - (var1.ticks + var8) * 0.01F;
        float var19 = MathHelper.sqrt(var11 * var11 + var12 * var12 + var13 * var13) / 32.0F - (var1.ticks + var8) * 0.01F;
        var17.begin(5);
        byte var20 = 8;

        for (int var21 = 0; var21 <= var20; var21++) {
            float var22 = MathHelper.sin(var21 % var20 * (float) Math.PI * 2.0F / var20) * 0.75F;
            float var23 = MathHelper.cos(var21 % var20 * (float) Math.PI * 2.0F / var20) * 0.75F;
            float var24 = var21 % var20 * 1.0F / var20;
            var17.color(0);
            var17.vertex(var22 * 0.2F, var23 * 0.2F, 0.0, var24, var19);
            var17.color(16777215);
            var17.vertex(var22, var23, var15, var24, var18);
        }

        var16.end();
        GlStateManager.enableCull();
        GlStateManager.shadeModel(7424);
        Lighting.turnOn();
        GlStateManager.popMatrix();
    }

    protected Identifier getTextureLocation(EnderDragonEntity var1) {
        return DRAGON_LOCATION;
    }
}

