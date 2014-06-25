package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Culler;
import net.minecraft.client.render.model.entity.GuardianModel;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.GuardianEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class GuardianRenderer extends MobRenderer {
    private static final Identifier GUARDIAN_LOCATION = new Identifier("textures/entity/guardian.png");
    private static final Identifier ELDER_GUARDIAN_TEXTURE = new Identifier("textures/entity/guardian_elder.png");
    private static final Identifier GUARDIAN_BEAM_LOCATION = new Identifier("textures/entity/guardian_beam.png");
    int version = ((GuardianModel)this.model).getVersion();

    public GuardianRenderer(EntityRenderDispatcher var1) {
        super(var1, new GuardianModel(), 0.5F);
    }

    public boolean shouldRender(GuardianEntity var1, Culler var2, double var3, double var5, double var7) {
        if (super.shouldRender(var1, var2, var3, var5, var7)) {
            return true;
        }

        if (var1.hasBeamTarget()) {
            LivingEntity var9 = var1.getLaserTarget();
            if (var9 != null) {
                Vec3d var10 = this.getLerpedPos(var9, var9.height * 0.5, 1.0F);
                Vec3d var11 = this.getLerpedPos(var1, var1.getEyeHeight(), 1.0F);
                if (var2.isVisible(Box.of(var11.x, var11.y, var11.z, var10.x, var10.y, var10.z))) {
                    return true;
                }
            }
        }

        return false;
    }

    private Vec3d getLerpedPos(LivingEntity var1, double var2, float var4) {
        double var5 = var1.prevX + (var1.x - var1.prevX) * var4;
        double var7 = var2 + var1.prevY + (var1.y - var1.prevY) * var4;
        double var9 = var1.prevZ + (var1.z - var1.prevZ) * var4;
        return new Vec3d(var5, var7, var9);
    }

    public void render(GuardianEntity var1, double var2, double var4, double var6, float var8, float var9) {
        if (this.version != ((GuardianModel)this.model).getVersion()) {
            this.model = new GuardianModel();
            this.version = ((GuardianModel)this.model).getVersion();
        }

        super.render(var1, var2, var4, var6, var8, var9);
        LivingEntity var10 = var1.getLaserTarget();
        if (var10 != null) {
            float var11 = var1.getBeamProgress(var9);
            Tesselator var12 = Tesselator.INSTANCE;
            this.bindTexture(GUARDIAN_BEAM_LOCATION);
            GL11.glTexParameterf(3553, 10242, 10497.0F);
            GL11.glTexParameterf(3553, 10243, 10497.0F);
            GlStateManager.disableLighting();
            GlStateManager.disableCull();
            GlStateManager.disableBlend();
            GlStateManager.depthMask(true);
            float var13 = 240.0F;
            GLX.multiTexCoord2f(GLX.GL_TEXTURE1, var13, var13);
            GlStateManager.blendFuncSeparate(770, 1, 1, 0);
            float var14 = (float)var1.world.getTime() + var9;
            float var15 = var14 * 0.5F % 1.0F;
            float var16 = var1.getEyeHeight();
            GL11.glPushMatrix();
            GL11.glTranslatef((float)var2, (float)var4 + var16, (float)var6);
            Vec3d var17 = this.getLerpedPos(var10, var10.height * 0.5, var9);
            Vec3d var18 = this.getLerpedPos(var1, var16, var9);
            Vec3d var19 = var17.subtract(var18);
            double var20 = var19.length() + 1.0;
            var19 = var19.normalize();
            float var22 = (float)Math.acos(var19.y);
            float var23 = (float)Math.atan2(var19.z, var19.x);
            GL11.glRotatef(((float) (Math.PI / 2) + -var23) * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(var22 * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
            byte var24 = 1;
            double var25 = var14 * 0.05 * (1.0 - (var24 & 1) * 2.5);
            var12.begin();
            float var27 = var11 * var11;
            var12.color(64 + (int)(var27 * 240.0F), 32 + (int)(var27 * 192.0F), 128 - (int)(var27 * 64.0F), 255);
            double var28 = var24 * 0.2;
            double var30 = var28 * 1.41;
            double var32 = 0.0 + Math.cos(var25 + (Math.PI * 3.0 / 4.0)) * var30;
            double var34 = 0.0 + Math.sin(var25 + (Math.PI * 3.0 / 4.0)) * var30;
            double var36 = 0.0 + Math.cos(var25 + (Math.PI / 4)) * var30;
            double var38 = 0.0 + Math.sin(var25 + (Math.PI / 4)) * var30;
            double var40 = 0.0 + Math.cos(var25 + (Math.PI * 5.0 / 4.0)) * var30;
            double var42 = 0.0 + Math.sin(var25 + (Math.PI * 5.0 / 4.0)) * var30;
            double var44 = 0.0 + Math.cos(var25 + (Math.PI * 7.0 / 4.0)) * var30;
            double var46 = 0.0 + Math.sin(var25 + (Math.PI * 7.0 / 4.0)) * var30;
            double var48 = 0.0 + Math.cos(var25 + Math.PI) * var28;
            double var50 = 0.0 + Math.sin(var25 + Math.PI) * var28;
            double var52 = 0.0 + Math.cos(var25 + 0.0) * var28;
            double var54 = 0.0 + Math.sin(var25 + 0.0) * var28;
            double var56 = 0.0 + Math.cos(var25 + (Math.PI / 2)) * var28;
            double var58 = 0.0 + Math.sin(var25 + (Math.PI / 2)) * var28;
            double var60 = 0.0 + Math.cos(var25 + (Math.PI * 3.0 / 2.0)) * var28;
            double var62 = 0.0 + Math.sin(var25 + (Math.PI * 3.0 / 2.0)) * var28;
            double var64 = var20;
            double var66 = 0.0;
            double var68 = 0.4999;
            double var70 = -1.0F + var15;
            double var72 = var20 * (0.5 / var28) + var70;
            var12.vertex(var48, var64, var50, var68, var72);
            var12.vertex(var48, 0.0, var50, var68, var70);
            var12.vertex(var52, 0.0, var54, var66, var70);
            var12.vertex(var52, var64, var54, var66, var72);
            var12.vertex(var56, var64, var58, var68, var72);
            var12.vertex(var56, 0.0, var58, var68, var70);
            var12.vertex(var60, 0.0, var62, var66, var70);
            var12.vertex(var60, var64, var62, var66, var72);
            double var74 = 0.0;
            if (var1.ticks % 2 == 0) {
                var74 = 0.5;
            }

            var12.vertex(var32, var64, var34, 0.5, var74 + 0.5);
            var12.vertex(var36, var64, var38, 1.0, var74 + 0.5);
            var12.vertex(var44, var64, var46, 1.0, var74);
            var12.vertex(var40, var64, var42, 0.5, var74);
            var12.end();
            GL11.glPopMatrix();
        }
    }

    protected void applyScale(GuardianEntity var1, float var2) {
        if (var1.isElder()) {
            GL11.glScalef(2.35F, 2.35F, 2.35F);
        }
    }

    protected Identifier getTextureLocation(GuardianEntity var1) {
        return var1.isElder() ? ELDER_GUARDIAN_TEXTURE : GUARDIAN_LOCATION;
    }
}

