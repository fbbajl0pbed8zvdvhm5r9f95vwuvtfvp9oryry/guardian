package net.minecraft.client.particle;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class ItemPickupParticle extends Particle {
    private Entity itemEntity;
    private Entity interactingEntity;
    private int pickupAge;
    private int pickupMaxAge;
    private float field_1751;
    private EntityRenderDispatcher entityRenderManager = MinecraftClient.getInstance().getEntityRenderManager();

    public ItemPickupParticle(World var1, Entity var2, Entity var3, float var4) {
        super(var1, var2.x, var2.y, var2.z, var2.velocityX, var2.velocityY, var2.velocityZ);
        this.itemEntity = var2;
        this.interactingEntity = var3;
        this.pickupMaxAge = 3;
        this.field_1751 = var4;
    }

    @Override
    public void draw(BufferBuilder var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        float var9 = (this.pickupAge + var3) / this.pickupMaxAge;
        var9 *= var9;
        double var10 = this.itemEntity.x;
        double var12 = this.itemEntity.y;
        double var14 = this.itemEntity.z;
        double var16 = this.interactingEntity.prevTickX + (this.interactingEntity.x - this.interactingEntity.prevTickX) * var3;
        double var18 = this.interactingEntity.prevTickY + (this.interactingEntity.y - this.interactingEntity.prevTickY) * var3 + this.field_1751;
        double var20 = this.interactingEntity.prevTickZ + (this.interactingEntity.z - this.interactingEntity.prevTickZ) * var3;
        double var22 = var10 + (var16 - var10) * var9;
        double var24 = var12 + (var18 - var12) * var9;
        double var26 = var14 + (var20 - var14) * var9;
        int var28 = this.getLightmapCoordinates(var3);
        int var29 = var28 % 65536;
        int var30 = var28 / 65536;
        GLX.gl13MultiTexCoord2f(GLX.lightmapTextureUnit, var29 / 1.0F, var30 / 1.0F);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        var22 -= field_1722;
        var24 -= field_1723;
        var26 -= field_1724;
        this.entityRenderManager.render(this.itemEntity, (float)var22, (float)var24, (float)var26, this.itemEntity.yaw, var3);
    }

    @Override
    public void tick() {
        this.pickupAge++;
        if (this.pickupAge == this.pickupMaxAge) {
            this.remove();
        }
    }

    @Override
    public int getLayer() {
        return 3;
    }
}

