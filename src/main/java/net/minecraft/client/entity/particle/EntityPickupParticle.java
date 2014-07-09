package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class EntityPickupParticle extends Particle {
    private Entity entity;
    private Entity collector;
    private int age;
    private int lifetime;
    private float offsetY;
    private EntityRenderDispatcher entityRenderDispatcher = Minecraft.getInstance().getEntityRenderDispatcher();

    public EntityPickupParticle(World var1, Entity var2, Entity var3, float var4) {
        super(var1, var2.x, var2.y, var2.z, var2.velocityX, var2.velocityY, var2.velocityZ);
        this.entity = var2;
        this.collector = var3;
        this.lifetime = 3;
        this.offsetY = var4;
    }

    @Override
    public void render(BufferBuilder var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        float var9 = (this.age + var3) / this.lifetime;
        var9 *= var9;
        double var10 = this.entity.x;
        double var12 = this.entity.y;
        double var14 = this.entity.z;
        double var16 = this.collector.prevX + (this.collector.x - this.collector.prevX) * var3;
        double var18 = this.collector.prevY + (this.collector.y - this.collector.prevY) * var3 + this.offsetY;
        double var20 = this.collector.prevZ + (this.collector.z - this.collector.prevZ) * var3;
        double var22 = var10 + (var16 - var10) * var9;
        double var24 = var12 + (var18 - var12) * var9;
        double var26 = var14 + (var20 - var14) * var9;
        int var28 = this.getLightLevel(var3);
        int var29 = var28 % 65536;
        int var30 = var28 / 65536;
        GLX.multiTexCoord2f(GLX.GL_TEXTURE1, var29 / 1.0F, var30 / 1.0F);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        var22 -= lerpCameraX;
        var24 -= lerpCameraY;
        var26 -= lerpCameraZ;
        this.entityRenderDispatcher.render(this.entity, (float)var22, (float)var24, (float)var26, this.entity.yaw, var3);
    }

    @Override
    public void tick() {
        this.age++;
        if (this.age == this.lifetime) {
            this.remove();
        }
    }

    @Override
    public int getAtlasType() {
        return 3;
    }
}

