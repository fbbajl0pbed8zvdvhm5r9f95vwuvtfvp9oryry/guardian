package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.Entity;
import net.minecraft.resource.Identifier;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class LargeExplosionParticle extends Particle {
    private static final Identifier EXPLOSION_LOCATION = new Identifier("textures/entity/explosion.png");
    private int age;
    private int maxAge;
    private TextureManager textureManager;
    private float scaleFactor;

    protected LargeExplosionParticle(TextureManager var1, World var2, double var3, double var5, double var7, double var9, double var11, double var13) {
        super(var2, var3, var5, var7, 0.0, 0.0, 0.0);
        this.textureManager = var1;
        this.maxAge = 6 + this.random.nextInt(4);
        this.red = this.green = this.blue = this.random.nextFloat() * 0.6F + 0.4F;
        this.scaleFactor = 1.0F - (float)var9 * 0.5F;
    }

    @Override
    public void render(BufferBuilder var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        int var9 = (int)((this.age + var3) * 15.0F / this.maxAge);
        if (var9 <= 15) {
            this.textureManager.bind(EXPLOSION_LOCATION);
            float var10 = var9 % 4 / 4.0F;
            float var11 = var10 + 0.24975F;
            float var12 = var9 / 4 / 4.0F;
            float var13 = var12 + 0.24975F;
            float var14 = 2.0F * this.scaleFactor;
            float var15 = (float)(this.lastX + (this.x - this.lastX) * var3 - lerpCameraX);
            float var16 = (float)(this.lastY + (this.y - this.lastY) * var3 - lerpCameraY);
            float var17 = (float)(this.lastZ + (this.z - this.lastZ) * var3 - lerpCameraZ);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.disableLighting();
            Lighting.turnOff();
            var1.begin();
            var1.color(this.red, this.green, this.blue, 1.0F);
            var1.normal(0.0F, 1.0F, 0.0F);
            var1.brightness(240);
            var1.vertex(var15 - var4 * var14 - var7 * var14, var16 - var5 * var14, var17 - var6 * var14 - var8 * var14, var11, var13);
            var1.vertex(var15 - var4 * var14 + var7 * var14, var16 + var5 * var14, var17 - var6 * var14 + var8 * var14, var11, var12);
            var1.vertex(var15 + var4 * var14 + var7 * var14, var16 + var5 * var14, var17 + var6 * var14 + var8 * var14, var10, var12);
            var1.vertex(var15 + var4 * var14 - var7 * var14, var16 - var5 * var14, var17 + var6 * var14 - var8 * var14, var10, var13);
            Tesselator.getInstance().end();
            GlStateManager.polygonOffset(0.0F, 0.0F);
            GlStateManager.enableLighting();
        }
    }

    @Override
    public int getLightLevel(float var1) {
        return 61680;
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        this.age++;
        if (this.age == this.maxAge) {
            this.remove();
        }
    }

    @Override
    public int getAtlasType() {
        return 3;
    }
}

