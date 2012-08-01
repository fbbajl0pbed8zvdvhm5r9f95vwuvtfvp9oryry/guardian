package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class EntityPickupParticle extends Particle {
    private Entity entity;
    private Entity collector;
    private int age = 0;
    private int lifetime = 0;
    private float offsetY;

    public EntityPickupParticle(World var1, Entity var2, Entity var3, float var4) {
        super(var1, var2.x, var2.y, var2.z, var2.velocityX, var2.velocityY, var2.velocityZ);
        this.entity = var2;
        this.collector = var3;
        this.lifetime = 3;
        this.offsetY = var4;
    }

    @Override
    public void render(Tesselator var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        float var8 = (this.age + var2) / this.lifetime;
        var8 *= var8;
        double var9 = this.entity.x;
        double var11 = this.entity.y;
        double var13 = this.entity.z;
        double var15 = this.collector.prevX + (this.collector.x - this.collector.prevX) * var2;
        double var17 = this.collector.prevY + (this.collector.y - this.collector.prevY) * var2 + this.offsetY;
        double var19 = this.collector.prevZ + (this.collector.z - this.collector.prevZ) * var2;
        double var21 = var9 + (var15 - var9) * var8;
        double var23 = var11 + (var17 - var11) * var8;
        double var25 = var13 + (var19 - var13) * var8;
        int var27 = MathHelper.floor(var21);
        int var28 = MathHelper.floor(var23 + this.eyeHeight / 2.0F);
        int var29 = MathHelper.floor(var25);
        int var30 = this.getLightLevel(var2);
        int var31 = var30 % 65536;
        int var32 = var30 / 65536;
        GLX.multiTexCoord2f(GLX.GL_TEXTURE1, var31 / 1.0F, var32 / 1.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        var21 -= lerpCameraX;
        var23 -= lerpCameraY;
        var25 -= lerpCameraZ;
        EntityRenderDispatcher.INSTANCE.render(this.entity, (float)var21, (float)var23, (float)var25, this.entity.yaw, var2);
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

