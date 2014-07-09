package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.Entity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class FootstepParticle extends Particle {
    private static final Identifier FOOTPRINT_LOCATION = new Identifier("textures/particle/footprint.png");
    private int age;
    private int maxAge;
    private TextureManager textureManager;

    protected FootstepParticle(TextureManager var1, World var2, double var3, double var5, double var7) {
        super(var2, var3, var5, var7, 0.0, 0.0, 0.0);
        this.textureManager = var1;
        this.velocityX = this.velocityY = this.velocityZ = 0.0;
        this.maxAge = 200;
    }

    @Override
    public void render(BufferBuilder var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        float var9 = (this.age + var3) / this.maxAge;
        var9 *= var9;
        float var10 = 2.0F - var9 * 2.0F;
        if (var10 > 1.0F) {
            var10 = 1.0F;
        }

        var10 *= 0.2F;
        GlStateManager.disableLighting();
        float var11 = 0.125F;
        float var12 = (float)(this.x - lerpCameraX);
        float var13 = (float)(this.y - lerpCameraY);
        float var14 = (float)(this.z - lerpCameraZ);
        float var15 = this.world.getBrightness(new BlockPos(this));
        this.textureManager.bind(FOOTPRINT_LOCATION);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        var1.begin();
        var1.color(var15, var15, var15, var10);
        var1.vertex(var12 - var11, var13, var14 + var11, 0.0, 1.0);
        var1.vertex(var12 + var11, var13, var14 + var11, 1.0, 1.0);
        var1.vertex(var12 + var11, var13, var14 - var11, 1.0, 0.0);
        var1.vertex(var12 - var11, var13, var14 - var11, 0.0, 0.0);
        Tesselator.getInstance().end();
        GlStateManager.disableBlend();
        GlStateManager.enableLighting();
    }

    @Override
    public void tick() {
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

