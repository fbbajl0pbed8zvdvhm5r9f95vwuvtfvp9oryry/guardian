package net.minecraft.client.gl;

import com.google.common.collect.Lists;
import java.util.List;
import javax.vecmath.Matrix4f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Tessellator;
import net.minecraft.resource.ResourceManager;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class PostProcessShader {
    private final JsonGlProgram program;
    public final Framebuffer input;
    public final Framebuffer output;
    private final List samplerValues = Lists.newArrayList();
    private final List samplerNames = Lists.newArrayList();
    private final List samplerWidths = Lists.newArrayList();
    private final List samplerHeights = Lists.newArrayList();
    private Matrix4f field_8056;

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
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(3042);
        GL11.glDisable(2929);
        GL11.glDisable(3008);
        GL11.glDisable(2912);
        GL11.glDisable(2896);
        GL11.glDisable(2903);
        GL11.glEnable(3553);
        GL11.glBindTexture(3553, 0);
    }

    public void method_6958(Matrix4f var1) {
        this.field_8056 = var1;
    }

    public void render(float var1) {
        this.preRender();
        this.input.unbind();
        float var2 = this.output.textureWidth;
        float var3 = this.output.textureHeight;
        GL11.glViewport(0, 0, (int)var2, (int)var3);
        this.program.bindSampler("DiffuseSampler", this.input);

        for (int var4 = 0; var4 < this.samplerValues.size(); var4++) {
            this.program.bindSampler((String)this.samplerNames.get(var4), this.samplerValues.get(var4));
            this.program
                .getUniformByNameOrDummy("AuxSize" + var4)
                .set(((Integer)this.samplerWidths.get(var4)).intValue(), ((Integer)this.samplerHeights.get(var4)).intValue());
        }

        this.program.getUniformByNameOrDummy("ProjMat").method_6983(this.field_8056);
        this.program.getUniformByNameOrDummy("InSize").set(this.input.textureWidth, this.input.textureHeight);
        this.program.getUniformByNameOrDummy("OutSize").set(var2, var3);
        this.program.getUniformByNameOrDummy("Time").set(var1);
        MinecraftClient var8 = MinecraftClient.getInstance();
        this.program.getUniformByNameOrDummy("ScreenSize").set(var8.width, var8.height);
        this.program.enable();
        this.output.clear();
        this.output.bind(false);
        GL11.glDepthMask(false);
        GL11.glColorMask(true, true, true, false);
        Tessellator var5 = Tessellator.INSTANCE;
        var5.begin();
        var5.color(-1);
        var5.vertex(0.0, var3, 500.0);
        var5.vertex(var2, var3, 500.0);
        var5.vertex(var2, 0.0, 500.0);
        var5.vertex(0.0, 0.0, 500.0);
        var5.end();
        GL11.glDepthMask(true);
        GL11.glColorMask(true, true, true, true);
        this.program.disable();
        this.output.unbind();
        this.input.endRead();

        for (Object var7 : this.samplerValues) {
            if (var7 instanceof Framebuffer) {
                ((Framebuffer)var7).endRead();
            }
        }
    }

    public JsonGlProgram getProgram() {
        return this.program;
    }
}

