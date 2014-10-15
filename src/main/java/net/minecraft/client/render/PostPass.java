package net.minecraft.client.render;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.pipeline.RenderTarget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.manager.ResourceManager;
import org.lwjgl.util.vector.Matrix4f;

@Environment(EnvType.CLIENT)
public class PostPass {
    private final Effect effect;
    public final RenderTarget inTarget;
    public final RenderTarget outTarget;
    private final List auxAssets = Lists.newArrayList();
    private final List auxNames = Lists.newArrayList();
    private final List auxWidths = Lists.newArrayList();
    private final List auxHeights = Lists.newArrayList();
    private Matrix4f shaderOrthoMatrix;

    public PostPass(ResourceManager var1, String var2, RenderTarget var3, RenderTarget var4) {
        this.effect = new Effect(var1, var2);
        this.inTarget = var3;
        this.outTarget = var4;
    }

    public void close() {
        this.effect.close();
    }

    public void addAuxAsset(String var1, Object var2, int var3, int var4) {
        this.auxNames.add(this.auxNames.size(), var1);
        this.auxAssets.add(this.auxAssets.size(), var2);
        this.auxWidths.add(this.auxWidths.size(), var3);
        this.auxHeights.add(this.auxHeights.size(), var4);
    }

    private void prepareState() {
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
        GlStateManager.disableDepthTest();
        GlStateManager.disableAlphaTest();
        GlStateManager.disableFog();
        GlStateManager.disableLighting();
        GlStateManager.disableColorMaterial();
        GlStateManager.enableTexture();
        GlStateManager.bindTexture(0);
    }

    public void setOrthoMatrix(Matrix4f var1) {
        this.shaderOrthoMatrix = var1;
    }

    public void process(float var1) {
        this.prepareState();
        this.inTarget.unbindWrite();
        float var2 = this.outTarget.width;
        float var3 = this.outTarget.height;
        GlStateManager.viewport(0, 0, (int)var2, (int)var3);
        this.effect.setSampler("DiffuseSampler", this.inTarget);

        for (int var4 = 0; var4 < this.auxAssets.size(); var4++) {
            this.effect.setSampler((String)this.auxNames.get(var4), this.auxAssets.get(var4));
            this.effect.safeGetUniform("AuxSize" + var4).set(((Integer)this.auxWidths.get(var4)).intValue(), ((Integer)this.auxHeights.get(var4)).intValue());
        }

        this.effect.safeGetUniform("ProjMat").set(this.shaderOrthoMatrix);
        this.effect.safeGetUniform("InSize").set(this.inTarget.width, this.inTarget.height);
        this.effect.safeGetUniform("OutSize").set(var2, var3);
        this.effect.safeGetUniform("Time").set(var1);
        Minecraft var9 = Minecraft.getInstance();
        this.effect.safeGetUniform("ScreenSize").set(var9.width, var9.height);
        this.effect.apply();
        this.outTarget.clear();
        this.outTarget.bindWrite(false);
        GlStateManager.depthMask(false);
        GlStateManager.colorMask(true, true, true, true);
        Tesselator var5 = Tesselator.getInstance();
        BufferBuilder var6 = var5.getBuffer();
        var6.begin();
        var6.color(-1);
        var6.vertex(0.0, var3, 500.0);
        var6.vertex(var2, var3, 500.0);
        var6.vertex(var2, 0.0, 500.0);
        var6.vertex(0.0, 0.0, 500.0);
        var5.end();
        GlStateManager.depthMask(true);
        GlStateManager.colorMask(true, true, true, true);
        this.effect.clear();
        this.outTarget.unbindWrite();
        this.inTarget.unbindRead();

        for (Object var8 : this.auxAssets) {
            if (var8 instanceof RenderTarget) {
                ((RenderTarget)var8).unbindRead();
            }
        }
    }

    public Effect getEffect() {
        return this.effect;
    }
}

