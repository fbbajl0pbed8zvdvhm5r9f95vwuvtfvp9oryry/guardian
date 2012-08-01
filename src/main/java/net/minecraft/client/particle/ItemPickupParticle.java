package net.minecraft.client.particle;

import com.mojang.blaze3d.platform.GLX;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ItemPickupParticle extends Particle {
    private Entity itemEntity;
    private Entity interactingEntity;
    private int pickupAge = 0;
    private int pickupMaxAge = 0;
    private float field_1751;

    public ItemPickupParticle(World var1, Entity var2, Entity var3, float var4) {
        super(var1, var2.x, var2.y, var2.z, var2.velocityX, var2.velocityY, var2.velocityZ);
        this.itemEntity = var2;
        this.interactingEntity = var3;
        this.pickupMaxAge = 3;
        this.field_1751 = var4;
    }

    @Override
    public void method_1283(Tessellator var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        float var8 = (this.pickupAge + var2) / this.pickupMaxAge;
        var8 *= var8;
        double var9 = this.itemEntity.x;
        double var11 = this.itemEntity.y;
        double var13 = this.itemEntity.z;
        double var15 = this.interactingEntity.prevTickX + (this.interactingEntity.x - this.interactingEntity.prevTickX) * var2;
        double var17 = this.interactingEntity.prevTickY + (this.interactingEntity.y - this.interactingEntity.prevTickY) * var2 + this.field_1751;
        double var19 = this.interactingEntity.prevTickZ + (this.interactingEntity.z - this.interactingEntity.prevTickZ) * var2;
        double var21 = var9 + (var15 - var9) * var8;
        double var23 = var11 + (var17 - var11) * var8;
        double var25 = var13 + (var19 - var13) * var8;
        int var27 = MathHelper.floor(var21);
        int var28 = MathHelper.floor(var23 + this.heightOffset / 2.0F);
        int var29 = MathHelper.floor(var25);
        int var30 = this.getLightmapCoordinates(var2);
        int var31 = var30 % 65536;
        int var32 = var30 / 65536;
        GLX.gl13MultiTexCoord2f(GLX.lightmapTextureUnit, var31 / 1.0F, var32 / 1.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        var21 -= field_1722;
        var23 -= field_1723;
        var25 -= field_1724;
        EntityRenderDispatcher.INSTANCE.render(this.itemEntity, (float)var21, (float)var23, (float)var25, this.itemEntity.yaw, var2);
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

