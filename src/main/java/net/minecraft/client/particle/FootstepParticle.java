package net.minecraft.client.particle;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class FootstepParticle extends Particle {
    private static final Identifier FOOTPRINT = new Identifier("textures/particle/footprint.png");
    private int footstepAge;
    private int footstepMaxAge;
    private TextureManager manager;

    protected FootstepParticle(TextureManager var1, World var2, double var3, double var5, double var7) {
        super(var2, var3, var5, var7, 0.0, 0.0, 0.0);
        this.manager = var1;
        this.velocityX = this.velocityY = this.velocityZ = 0.0;
        this.footstepMaxAge = 200;
    }

    @Override
    public void draw(BufferBuilder var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        float var9 = (this.footstepAge + var3) / this.footstepMaxAge;
        var9 *= var9;
        float var10 = 2.0F - var9 * 2.0F;
        if (var10 > 1.0F) {
            var10 = 1.0F;
        }

        var10 *= 0.2F;
        GlStateManager.disableLighting();
        float var11 = 0.125F;
        float var12 = (float)(this.x - field_1722);
        float var13 = (float)(this.y - field_1723);
        float var14 = (float)(this.z - field_1724);
        float var15 = this.world.getBrightness(new BlockPos(this));
        this.manager.bindTexture(FOOTPRINT);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        var1.method_21806();
        var1.method_9731(var15, var15, var15, var10);
        var1.method_9728(var12 - var11, var13, var14 + var11, 0.0, 1.0);
        var1.method_9728(var12 + var11, var13, var14 + var11, 1.0, 1.0);
        var1.method_9728(var12 + var11, var13, var14 - var11, 1.0, 0.0);
        var1.method_9728(var12 - var11, var13, var14 - var11, 0.0, 0.0);
        Tessellator.getInstance().method_9927();
        GlStateManager.disableBlend();
        GlStateManager.enableLighting();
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

