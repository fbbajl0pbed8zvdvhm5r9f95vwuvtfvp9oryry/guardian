package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class FootstepParticle extends Particle {
    private static final Identifier FOOTPRINT = new Identifier("textures/particle/footprint.png");
    private int footstepAge;
    private int footstepMaxAge;
    private TextureManager manager;

    public FootstepParticle(TextureManager var1, World var2, double var3, double var5, double var7) {
        super(var2, var3, var5, var7, 0.0, 0.0, 0.0);
        this.manager = var1;
        this.velocityX = this.velocityY = this.velocityZ = 0.0;
        this.footstepMaxAge = 200;
    }

    @Override
    public void method_1283(Tessellator var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        float var8 = (this.footstepAge + var2) / this.footstepMaxAge;
        var8 *= var8;
        float var9 = 2.0F - var8 * 2.0F;
        if (var9 > 1.0F) {
            var9 = 1.0F;
        }

        var9 *= 0.2F;
        GL11.glDisable(2896);
        float var10 = 0.125F;
        float var11 = (float)(this.x - field_1722);
        float var12 = (float)(this.y - field_1723);
        float var13 = (float)(this.z - field_1724);
        float var14 = this.world.getBrightness(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z));
        this.manager.bindTexture(FOOTPRINT);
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
        this.footstepAge++;
        if (this.footstepAge == this.footstepMaxAge) {
            this.remove();
        }
    }

    @Override
    public int getLayer() {
        return 3;
    }
}

