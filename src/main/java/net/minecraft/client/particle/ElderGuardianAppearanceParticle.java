package net.minecraft.client.particle;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.GuardianEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class ElderGuardianAppearanceParticle extends Particle {
    private LivingEntity entity;

    protected ElderGuardianAppearanceParticle(World var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
        this.red = this.green = this.blue = 1.0F;
        this.velocityX = this.velocityY = this.velocityZ = 0.0;
        this.gravityStrength = 0.0F;
        this.maxAge = 30;
    }

    @Override
    public int getLayer() {
        return 3;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.entity == null) {
            GuardianEntity var1 = new GuardianEntity(this.world);
            var1.method_11201();
            this.entity = var1;
        }
    }

    @Override
    public void draw(BufferBuilder var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        if (this.entity != null) {
            EntityRenderDispatcher var9 = MinecraftClient.getInstance().getEntityRenderManager();
            var9.updateCamera(Particle.field_1722, Particle.field_1723, Particle.field_1724);
            float var10 = 0.42553192F;
            float var11 = (this.age + var3) / this.maxAge;
            GlStateManager.depthMask(true);
            GlStateManager.enableBlend();
            GlStateManager.enableDepthTest();
            GlStateManager.blendFunc(770, 771);
            float var12 = 240.0F;
            GLX.gl13MultiTexCoord2f(GLX.lightmapTextureUnit, var12, var12);
            GlStateManager.pushMatrix();
            float var13 = 0.05F + 0.5F * MathHelper.sin(var11 * (float) Math.PI);
            GlStateManager.color(1.0F, 1.0F, 1.0F, var13);
            GlStateManager.translate(0.0F, 1.8F, 0.0F);
            GlStateManager.rotate(180.0F - var2.yaw, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(60.0F - 150.0F * var11 - var2.pitch, 1.0F, 0.0F, 0.0F);
            GlStateManager.translate(0.0F, -0.4F, -1.5F);
            GlStateManager.scale(var10, var10, var10);
            this.entity.yaw = this.entity.prevYaw = 0.0F;
            this.entity.headYaw = this.entity.prevHeadYaw = 0.0F;
            var9.render(this.entity, 0.0, 0.0, 0.0, 0.0F, var3);
            GlStateManager.popMatrix();
            GlStateManager.enableDepthTest();
        }
    }
}

