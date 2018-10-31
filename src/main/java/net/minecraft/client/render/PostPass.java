package net.minecraft.client.render;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import com.mojang.math.Matrix4f;
import java.io.IOException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.resource.manager.ResourceManager;

@Environment(EnvType.CLIENT)
public class PostPass implements AutoCloseable {
    private final Effect effect;
    public final RenderTarget inTarget;
    public final RenderTarget outTarget;
    private final List<Object> auxAssets = Lists.newArrayList();
    private final List<String> auxNames = Lists.newArrayList();
    private final List<Integer> auxWidths = Lists.newArrayList();
    private final List<Integer> auxHeights = Lists.newArrayList();
    private Matrix4f shaderOrthoMatrix;

    public PostPass(ResourceManager resourceManager, String string, RenderTarget renderTarget, RenderTarget renderTarget2) throws IOException {
        this.effect = new Effect(resourceManager, string);
        this.inTarget = renderTarget;
        this.outTarget = renderTarget2;
    }

    @Override
    public void close() {
        this.effect.close();
    }

    public void addAuxAsset(String string, Object object, int i, int j) {
        this.auxNames.add(this.auxNames.size(), string);
        this.auxAssets.add(this.auxAssets.size(), object);
        this.auxWidths.add(this.auxWidths.size(), i);
        this.auxHeights.add(this.auxHeights.size(), j);
    }

    private void prepareState() {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
        GlStateManager.disableDepth();
        GlStateManager.disableAlphaFunc();
        GlStateManager.disableFog();
        GlStateManager.disableLighting();
        GlStateManager.diableColorMaterial();
        GlStateManager.enableBoundTexture();
        GlStateManager.bindTexture(0);
    }

    public void setOrthoMatrix(Matrix4f matrix4f) {
        this.shaderOrthoMatrix = matrix4f;
    }

    public void process(float f) {
        this.prepareState();
        this.inTarget.unbindWrite();
        float g = this.outTarget.width;
        float h = this.outTarget.height;
        GlStateManager.viewport(0, 0, (int)g, (int)h);
        this.effect.setSampler("DiffuseSampler", this.inTarget);

        for (int i = 0; i < this.auxAssets.size(); i++) {
            this.effect.setSampler(this.auxNames.get(i), this.auxAssets.get(i));
            this.effect.safeGetUniform("AuxSize" + i).m_66454486(this.auxWidths.get(i).intValue(), this.auxHeights.get(i).intValue());
        }

        this.effect.safeGetUniform("ProjMat").m_86780331(this.shaderOrthoMatrix);
        this.effect.safeGetUniform("InSize").m_66454486(this.inTarget.width, this.inTarget.height);
        this.effect.safeGetUniform("OutSize").m_66454486(g, h);
        this.effect.safeGetUniform("Time").m_96286765(f);
        Minecraft minecraft = Minecraft.getInstance();
        this.effect.safeGetUniform("ScreenSize").m_66454486(minecraft.window.getWidth(), minecraft.window.getHeight());
        this.effect.apply();
        this.outTarget.clear(Minecraft.IS_MAC);
        this.outTarget.bindWrite(false);
        GlStateManager.depthMask(false);
        GlStateManager.colorMask(true, true, true, true);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_COLOR);
        bufferBuilder.vertex(0.0, 0.0, 500.0).color(255, 255, 255, 255).nextVertex();
        bufferBuilder.vertex(g, 0.0, 500.0).color(255, 255, 255, 255).nextVertex();
        bufferBuilder.vertex(g, h, 500.0).color(255, 255, 255, 255).nextVertex();
        bufferBuilder.vertex(0.0, h, 500.0).color(255, 255, 255, 255).nextVertex();
        tessellator.end();
        GlStateManager.depthMask(true);
        GlStateManager.colorMask(true, true, true, true);
        this.effect.clear();
        this.outTarget.unbindWrite();
        this.inTarget.unbindRead();

        for (Object object : this.auxAssets) {
            if (object instanceof RenderTarget) {
                ((RenderTarget)object).unbindRead();
            }
        }
    }

    public Effect getEffect() {
        return this.effect;
    }
}

