package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class FootstepParticle extends Particle {
    private static final Identifier FOOTPRINT_LOCATION = new Identifier("textures/particle/footprint.png");
    private int age = 0;
    private int maxAge = 0;
    private TextureManager textureManager;

    public FootstepParticle(TextureManager var1, World var2, double var3, double var5, double var7) {
        super(var2, var3, var5, var7, 0.0, 0.0, 0.0);
        this.textureManager = var1;
        this.velocityX = this.velocityY = this.velocityZ = 0.0;
        this.maxAge = 200;
    }

    @Override
    public void render(Tesselator var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        float var8 = (this.age + var2) / this.maxAge;
        var8 *= var8;
        float var9 = 2.0F - var8 * 2.0F;
        if (var9 > 1.0F) {
            var9 = 1.0F;
        }

        var9 *= 0.2F;
        GL11.glDisable(2896);
        float var10 = 0.125F;
        float var11 = (float)(this.x - lerpCameraX);
        float var12 = (float)(this.y - lerpCameraY);
        float var13 = (float)(this.z - lerpCameraZ);
        float var14 = this.world.getBrightness(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z));
        this.textureManager.bind(FOOTPRINT_LOCATION);
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
        var1.begin();
        var1.color(var14, var14, var14, var9);
        var1.vertex(var11 - var10, var12, var13 + var10, 0.0, 1.0);
        var1.vertex(var11 + var10, var12, var13 + var10, 1.0, 1.0);
        var1.vertex(var11 + var10, var12, var13 - var10, 1.0, 0.0);
        var1.vertex(var11 - var10, var12, var13 - var10, 0.0, 0.0);
        var1.end();
        GL11.glDisable(3042);
        GL11.glEnable(2896);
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

