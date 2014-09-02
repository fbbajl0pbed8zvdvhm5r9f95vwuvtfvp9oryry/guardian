package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.CameraView;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.entity.model.GuardianEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.GuardianEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class GuardianEntityRenderer extends MobEntityRenderer {
    private static final Identifier GUARDIAN_TEX = new Identifier("textures/entity/guardian.png");
    private static final Identifier ELDER_GUARDIAN_TEX = new Identifier("textures/entity/guardian_elder.png");
    private static final Identifier GUARDIAN_BEAM = new Identifier("textures/entity/guardian_beam.png");
    int field_11104 = ((GuardianEntityModel)this.model).method_9635();

    public GuardianEntityRenderer(EntityRenderDispatcher var1) {
        super(var1, new GuardianEntityModel(), 0.5F);
    }

    public boolean shouldRender(GuardianEntity var1, CameraView var2, double var3, double var5, double var7) {
        if (super.shouldRender(var1, var2, var3, var5, var7)) {
            return true;
        }

        if (var1.hasBeamTarget()) {
            LivingEntity var9 = var1.getBeamTarget();
            if (var9 != null) {
                Vec3d var10 = this.method_10214(var9, var9.height * 0.5, 1.0F);
                Vec3d var11 = this.method_10214(var1, var1.getEyeHeight(), 1.0F);
                if (var2.isBoxInFrustum(Box.createNewBox(var11.x, var11.y, var11.z, var10.x, var10.y, var10.z))) {
                    return true;
                }
            }
        }

        return false;
    }

    private Vec3d method_10214(LivingEntity var1, double var2, float var4) {
        double var5 = var1.prevTickX + (var1.x - var1.prevTickX) * var4;
        double var7 = var2 + var1.prevTickY + (var1.y - var1.prevTickY) * var4;
        double var9 = var1.prevTickZ + (var1.z - var1.prevTickZ) * var4;
        return new Vec3d(var5, var7, var9);
    }

    public void render(GuardianEntity var1, double var2, double var4, double var6, float var8, float var9) {
        if (this.field_11104 != ((GuardianEntityModel)this.model).method_9635()) {
            this.model = new GuardianEntityModel();
            this.field_11104 = ((GuardianEntityModel)this.model).method_9635();
        }

        super.render(var1, var2, var4, var6, var8, var9);
        LivingEntity var10 = var1.getBeamTarget();
        if (var10 != null) {
            float var11 = var1.getBeamProgress(var9);
            Tessellator var12 = Tessellator.getInstance();
            BufferBuilder var13 = var12.getBuffer();
            this.bindTexture(GUARDIAN_BEAM);
            GL11.glTexParameterf(3553, 10242, 10497.0F);
            GL11.glTexParameterf(3553, 10243, 10497.0F);
            GlStateManager.disableLighting();
            GlStateManager.disableCull();
            GlStateManager.disableBlend();
            GlStateManager.depthMask(true);
            float var14 = 240.0F;
            GLX.gl13MultiTexCoord2f(GLX.lightmapTextureUnit, var14, var14);
            GlStateManager.blendFuncSeparate(770, 1, 1, 0);
            float var15 = (float)var1.world.getLastUpdateTime() + var9;
            float var16 = var15 * 0.5F % 1.0F;
            float var17 = var1.getEyeHeight();
            GlStateManager.pushMatrix();
            GlStateManager.translate((float)var2, (float)var4 + var17, (float)var6);
            Vec3d var18 = this.method_10214(var10, var10.height * 0.5, var9);
            Vec3d var19 = this.method_10214(var1, var17, var9);
            Vec3d var20 = var18.subtract(var19);
            double var21 = var20.length() + 1.0;
            var20 = var20.normalize();
            float var23 = (float)Math.acos(var20.y);
            float var24 = (float)Math.atan2(var20.z, var20.x);
            GlStateManager.rotate(((float) (Math.PI / 2) + -var24) * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(var23 * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
            byte var25 = 1;
            double var26 = var15 * 0.05 * (1.0 - (var25 & 1) * 2.5);
            var13.method_21806();
            float var28 = var11 * var11;
            var13.method_21805(64 + (int)(var28 * 240.0F), 32 + (int)(var28 * 192.0F), 128 - (int)(var28 * 64.0F), 255);
            double var29 = var25 * 0.2;
            double var31 = var29 * 1.41;
            double var33 = 0.0 + Math.cos(var26 + (Math.PI * 3.0 / 4.0)) * var31;
            double var35 = 0.0 + Math.sin(var26 + (Math.PI * 3.0 / 4.0)) * var31;
            double var37 = 0.0 + Math.cos(var26 + (Math.PI / 4)) * var31;
            double var39 = 0.0 + Math.sin(var26 + (Math.PI / 4)) * var31;
            double var41 = 0.0 + Math.cos(var26 + (Math.PI * 5.0 / 4.0)) * var31;
            double var43 = 0.0 + Math.sin(var26 + (Math.PI * 5.0 / 4.0)) * var31;
            double var45 = 0.0 + Math.cos(var26 + (Math.PI * 7.0 / 4.0)) * var31;
            double var47 = 0.0 + Math.sin(var26 + (Math.PI * 7.0 / 4.0)) * var31;
            double var49 = 0.0 + Math.cos(var26 + Math.PI) * var29;
            double var51 = 0.0 + Math.sin(var26 + Math.PI) * var29;
            double var53 = 0.0 + Math.cos(var26 + 0.0) * var29;
            double var55 = 0.0 + Math.sin(var26 + 0.0) * var29;
            double var57 = 0.0 + Math.cos(var26 + (Math.PI / 2)) * var29;
            double var59 = 0.0 + Math.sin(var26 + (Math.PI / 2)) * var29;
            double var61 = 0.0 + Math.cos(var26 + (Math.PI * 3.0 / 2.0)) * var29;
            double var63 = 0.0 + Math.sin(var26 + (Math.PI * 3.0 / 2.0)) * var29;
            double var65 = var21;
            double var67 = 0.0;
            double var69 = 0.4999;
            double var71 = -1.0F + var16;
            double var73 = var21 * (0.5 / var29) + var71;
            var13.method_9728(var49, var65, var51, var69, var73);
            var13.method_9728(var49, 0.0, var51, var69, var71);
            var13.method_9728(var53, 0.0, var55, var67, var71);
            var13.method_9728(var53, var65, var55, var67, var73);
            var13.method_9728(var57, var65, var59, var69, var73);
            var13.method_9728(var57, 0.0, var59, var69, var71);
            var13.method_9728(var61, 0.0, var63, var67, var71);
            var13.method_9728(var61, var65, var63, var67, var73);
            double var75 = 0.0;
            if (var1.ticksAlive % 2 == 0) {
                var75 = 0.5;
            }

            var13.method_9728(var33, var65, var35, 0.5, var75 + 0.5);
            var13.method_9728(var37, var65, var39, 1.0, var75 + 0.5);
            var13.method_9728(var45, var65, var47, 1.0, var75);
            var13.method_9728(var41, var65, var43, 0.5, var75);
            var12.method_9927();
            GlStateManager.popMatrix();
        }
    }

    protected void scale(GuardianEntity var1, float var2) {
        if (var1.isElder()) {
            GlStateManager.scale(2.35F, 2.35F, 2.35F);
        }
    }

    protected Identifier getTexture(GuardianEntity var1) {
        return var1.isElder() ? ELDER_GUARDIAN_TEX : GUARDIAN_TEX;
    }
}

