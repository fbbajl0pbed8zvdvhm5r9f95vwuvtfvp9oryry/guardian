package net.minecraft.client.gl;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.resource.ResourceManager;
import org.lwjgl.util.vector.Matrix4f;

@Environment(EnvType.CLIENT)
public class PostProcessShader {
    private final JsonGlProgram program;
    public final Framebuffer input;
    public final Framebuffer output;
    private final List samplerValues = Lists.newArrayList();
    private final List samplerNames = Lists.newArrayList();
    private final List samplerWidths = Lists.newArrayList();
    private final List samplerHeights = Lists.newArrayList();
    private Matrix4f projectionMatrix;

    public PostProcessShader(ResourceManager var1, String var2, Framebuffer var3, Framebuffer var4) {
        this.program = new JsonGlProgram(var1, var2);
        this.input = var3;
        this.output = var4;
    }

    public void close() {
        this.program.close();
    }

    public void addAuxTarget(String var1, Object var2, int var3, int var4) {
        this.samplerNames.add(this.samplerNames.size(), var1);
        this.samplerValues.add(this.samplerValues.size(), var2);
        this.samplerWidths.add(this.samplerWidths.size(), var3);
        this.samplerHeights.add(this.samplerHeights.size(), var4);
    }

    private void preRender() {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
        GlStateManager.disableDepthTest();
        GlStateManager.disableAlphaTest();
        GlStateManager.disableFog();
        GlStateManager.disableLighting();
        GlStateManager.disableColorMaterial();
        GlStateManager.enableTexture();
        GlStateManager.bindTexture(0);
    }

    public void setProjectionMatrix(Matrix4f var1) {
        this.projectionMatrix = var1;
    }

    public void render(float var1) {
        this.preRender();
        this.input.unbind();
        float var2 = this.output.textureWidth;
        float var3 = this.output.textureHeight;
        GlStateManager.viewport(0, 0, (int)var2, (int)var3);
        this.program.bindSampler("DiffuseSampler", this.input);

        for (int var4 = 0; var4 < this.samplerValues.size(); var4++) {
            this.program.bindSampler((String)this.samplerNames.get(var4), this.samplerValues.get(var4));
            this.program
                .getUniformByNameOrDummy("AuxSize" + var4)
                .set(((Integer)this.samplerWidths.get(var4)).intValue(), ((Integer)this.samplerHeights.get(var4)).intValue());
        }

        this.program.getUniformByNameOrDummy("ProjMat").set(this.projectionMatrix);
        this.program.getUniformByNameOrDummy("InSize").set(this.input.textureWidth, this.input.textureHeight);
        this.program.getUniformByNameOrDummy("OutSize").set(var2, var3);
        this.program.getUniformByNameOrDummy("Time").set(var1);
        MinecraftClient var9 = MinecraftClient.getInstance();
        this.program.getUniformByNameOrDummy("ScreenSize").set(var9.width, var9.height);
        this.program.enable();
        this.output.clear();
        this.output.bind(false);
        GlStateManager.depthMask(false);
        GlStateManager.colorMask(true, true, true, true);
        Tessellator var5 = Tessellator.getInstance();
        BufferBuilder var6 = var5.getBuffer();
        var6.method_21806();
        var6.method_21807(-1);
        var6.method_9742(0.0, var3, 500.0);
        var6.method_9742(var2, var3, 500.0);
        var6.method_9742(var2, 0.0, 500.0);
        var6.method_9742(0.0, 0.0, 500.0);
        var5.method_9927();
        GlStateManager.depthMask(true);
        GlStateManager.colorMask(true, true, true, true);
        this.program.disable();
        this.output.unbind();
        this.input.endRead();

        for (Object var8 : this.samplerValues) {
            if (var8 instanceof Framebuffer) {
                ((Framebuffer)var8).endRead();
            }
        }
    }

    public JsonGlProgram getProgram() {
        return this.program;
    }
}

