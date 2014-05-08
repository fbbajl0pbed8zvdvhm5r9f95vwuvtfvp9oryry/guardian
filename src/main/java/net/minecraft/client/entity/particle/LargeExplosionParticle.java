package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.Identifier;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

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
    public void render(Tesselator var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        int var8 = (int)((this.age + var2) * 15.0F / this.maxAge);
        if (var8 <= 15) {
            this.textureManager.bind(EXPLOSION_LOCATION);
            float var9 = var8 % 4 / 4.0F;
            float var10 = var9 + 0.24975F;
            float var11 = var8 / 4 / 4.0F;
            float var12 = var11 + 0.24975F;
            float var13 = 2.0F * this.scaleFactor;
            float var14 = (float)(this.lastX + (this.x - this.lastX) * var2 - lerpCameraX);
            float var15 = (float)(this.lastY + (this.y - this.lastY) * var2 - lerpCameraY);
            float var16 = (float)(this.lastZ + (this.z - this.lastZ) * var2 - lerpCameraZ);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glDisable(2896);
            Lighting.turnOff();
            var1.begin();
            var1.color(this.red, this.green, this.blue, 1.0F);
            var1.normal(0.0F, 1.0F, 0.0F);
            var1.brightness(240);
            var1.vertex(var14 - var3 * var13 - var6 * var13, var15 - var4 * var13, var16 - var5 * var13 - var7 * var13, var10, var12);
            var1.vertex(var14 - var3 * var13 + var6 * var13, var15 + var4 * var13, var16 - var5 * var13 + var7 * var13, var10, var11);
            var1.vertex(var14 + var3 * var13 + var6 * var13, var15 + var4 * var13, var16 + var5 * var13 + var7 * var13, var9, var11);
            var1.vertex(var14 + var3 * var13 - var6 * var13, var15 - var4 * var13, var16 + var5 * var13 - var7 * var13, var9, var12);
            var1.end();
            GL11.glPolygonOffset(0.0F, 0.0F);
            GL11.glEnable(2896);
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

