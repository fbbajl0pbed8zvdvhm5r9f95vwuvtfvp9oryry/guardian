package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.GuardianEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class MobAppearanceParticle extends Particle {
    private LivingEntity mob;

    protected MobAppearanceParticle(World var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
        this.red = this.green = this.blue = 1.0F;
        this.velocityX = this.velocityY = this.velocityZ = 0.0;
        this.gravity = 0.0F;
        this.lifetime = 30;
    }

    @Override
    public int getAtlasType() {
        return 3;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.mob == null) {
            GuardianEntity var1 = new GuardianEntity(this.world);
            var1.setGhost();
            this.mob = var1;
        }
    }

    @Override
    public void render(BufferBuilder var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        if (this.mob != null) {
            EntityRenderDispatcher var9 = Minecraft.getInstance().getEntityRenderDispatcher();
            var9.setCameraPos(Particle.lerpCameraX, Particle.lerpCameraY, Particle.lerpCameraZ);
            float var10 = 0.42553192F;
            float var11 = (this.age + var3) / this.lifetime;
            GlStateManager.depthMask(true);
            GlStateManager.enableBlend();
            GlStateManager.enableDepthTest();
            GlStateManager.blendFunc(770, 771);
            float var12 = 240.0F;
            GLX.multiTexCoord2f(GLX.GL_TEXTURE1, var12, var12);
            GlStateManager.pushMatrix();
            float var13 = 0.05F + 0.5F * MathHelper.sin(var11 * (float) Math.PI);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, var13);
            GlStateManager.translatef(0.0F, 1.8F, 0.0F);
            GlStateManager.rotatef(180.0F - var2.yaw, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotatef(60.0F - 150.0F * var11 - var2.pitch, 1.0F, 0.0F, 0.0F);
            GlStateManager.translatef(0.0F, -0.4F, -1.5F);
            GlStateManager.scalef(var10, var10, var10);
            this.mob.yaw = this.mob.lastYaw = 0.0F;
            this.mob.headYaw = this.mob.lastHeadYaw = 0.0F;
            var9.render(this.mob, 0.0, 0.0, 0.0, 0.0F, var3);
            GlStateManager.popMatrix();
            GlStateManager.enableDepthTest();
        }
    }
}

