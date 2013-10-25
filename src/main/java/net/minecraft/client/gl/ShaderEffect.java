package net.minecraft.client.gl;

import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import javax.vecmath.Matrix4f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import org.apache.commons.io.IOUtils;

@Environment(EnvType.CLIENT)
public class ShaderEffect {
    private final Framebuffer frameBuffer;
    private final ResourceManager resourceManager;
    private final String name;
    private final List passes = Lists.newArrayList();
    private final Map targetsByName = Maps.newHashMap();
    private final List defaultSizedTargets = Lists.newArrayList();
    private Matrix4f field_8044;
    private int width;
    private int height;
    private float time;
    private float lastTickDelta;

    public ShaderEffect(ResourceManager var1, Framebuffer var2, Identifier var3) {
        this.resourceManager = var1;
        this.frameBuffer = var2;
        this.time = 0.0F;
        this.lastTickDelta = 0.0F;
        this.width = var2.viewportWidth;
        this.height = var2.viewportHeight;
        this.name = var3.toString();
        this.setupProjectionMatrix();
        this.method_6947(var3);
    }

    public void method_6947(Identifier var1) {
        JsonParser var2 = new JsonParser();
        InputStream var3 = null;

        try {
            Resource var4 = this.resourceManager.getResource(var1);
            var3 = var4.getInputStream();
            JsonObject var21 = var2.parse(IOUtils.toString(var3, Charsets.UTF_8)).getAsJsonObject();
            if (JsonHelper.hasArray(var21, "targets")) {
                JsonArray var6 = var21.getAsJsonArray("targets");
                int var7 = 0;

                for (JsonElement var9 : var6) {
                    try {
                        this.parseTarget(var9);
                    } catch (Exception var18) {
                        ShaderParseException var11 = ShaderParseException.wrap(var18);
                        var11.addFaultyElement("targets[" + var7 + "]");
                        throw var11;
                    }

                    var7++;
                }
            }

            if (JsonHelper.hasArray(var21, "passes")) {
                JsonArray var22 = var21.getAsJsonArray("passes");
                int var23 = 0;

                for (JsonElement var25 : var22) {
                    try {
                        this.method_6948(var25);
                    } catch (Exception var17) {
                        ShaderParseException var26 = ShaderParseException.wrap(var17);
                        var26.addFaultyElement("passes[" + var23 + "]");
                        throw var26;
                    }

                    var23++;
                }
            }
        } catch (Exception var19) {
            ShaderParseException var5 = ShaderParseException.wrap(var19);
            var5.addFaultyFile(var1.getPath());
            throw var5;
        } finally {
            IOUtils.closeQuietly(var3);
        }
    }

    private void parseTarget(JsonElement var1) {
        if (JsonHelper.isString(var1)) {
            this.addTarget(var1.getAsString(), this.width, this.height);
        } else {
            JsonObject var2 = JsonHelper.asObject(var1, "target");
            String var3 = JsonHelper.getString(var2, "name");
            int var4 = JsonHelper.getInt(var2, "width", this.width);
            int var5 = JsonHelper.getInt(var2, "height", this.height);
            if (this.targetsByName.containsKey(var3)) {
                throw new ShaderParseException(var3 + " is already defined");
            }

            this.addTarget(var3, var4, var5);
        }
    }

    private void method_6948(JsonElement var1) {
        JsonObject var2 = JsonHelper.asObject(var1, "pass");
        String var3 = JsonHelper.getString(var2, "name");
        String var4 = JsonHelper.getString(var2, "intarget");
        String var5 = JsonHelper.getString(var2, "outtarget");
        Framebuffer var6 = this.getTarget(var4);
        Framebuffer var7 = this.getTarget(var5);
        if (var6 == null) {
            throw new ShaderParseException("Input target '" + var4 + "' does not exist");
        }

        if (var7 == null) {
            throw new ShaderParseException("Output target '" + var5 + "' does not exist");
        }

        PostProcessShader var8 = this.addPass(var3, var6, var7);
        JsonArray var9 = JsonHelper.getArray(var2, "auxtargets", null);
        if (var9 != null) {
            int var10 = 0;

            for (JsonElement var12 : var9) {
                try {
                    JsonObject var13 = JsonHelper.asObject(var12, "auxtarget");
                    String var23 = JsonHelper.getString(var13, "name");
                    String var15 = JsonHelper.getString(var13, "id");
                    Framebuffer var16 = this.getTarget(var15);
                    if (var16 == null) {
                        throw new ShaderParseException("Render target '" + var15 + "' does not exist");
                    }

                    var8.addAuxTarget(var23, var16, var16.textureWidth, var16.textureHeight);
                } catch (Exception var18) {
                    ShaderParseException var14 = ShaderParseException.wrap(var18);
                    var14.addFaultyElement("auxtargets[" + var10 + "]");
                    throw var14;
                }

                var10++;
            }
        }

        JsonArray var19 = JsonHelper.getArray(var2, "uniforms", null);
        if (var19 != null) {
            int var20 = 0;

            for (JsonElement var22 : var19) {
                try {
                    this.parseUniform(var22);
                } catch (Exception var17) {
                    ShaderParseException var24 = ShaderParseException.wrap(var17);
                    var24.addFaultyElement("uniforms[" + var20 + "]");
                    throw var24;
                }

                var20++;
            }
        }
    }

    private void parseUniform(JsonElement var1) {
        JsonObject var2 = JsonHelper.asObject(var1, "uniform");
        String var3 = JsonHelper.getString(var2, "name");
        GlUniform var4 = ((PostProcessShader)this.passes.get(this.passes.size() - 1)).getProgram().getUniformByName(var3);
        if (var4 == null) {
            throw new ShaderParseException("Uniform '" + var3 + "' does not exist");
        }

        float[] var5 = new float[4];
        int var6 = 0;

        for (JsonElement var9 : JsonHelper.getArray(var2, "values")) {
            try {
                var5[var6] = JsonHelper.asFloat(var9, "value");
            } catch (Exception var12) {
                ShaderParseException var11 = ShaderParseException.wrap(var12);
                var11.addFaultyElement("values[" + var6 + "]");
                throw var11;
            }

            var6++;
        }

        switch (var6) {
            case 0:
            default:
                break;
            case 1:
                var4.set(var5[0]);
                break;
            case 2:
                var4.set(var5[0], var5[1]);
                break;
            case 3:
                var4.set(var5[0], var5[1], var5[2]);
                break;
            case 4:
                var4.set(var5[0], var5[1], var5[2], var5[3]);
        }
    }

    public void addTarget(String var1, int var2, int var3) {
        Framebuffer var4 = new Framebuffer(var2, var3, true);
        var4.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
        this.targetsByName.put(var1, var4);
        if (var2 == this.width && var3 == this.height) {
            this.defaultSizedTargets.add(var4);
        }
    }

    public void disable() {
        for (Framebuffer var2 : this.targetsByName.values()) {
            var2.delete();
        }

        for (PostProcessShader var4 : this.passes) {
            var4.close();
        }

        this.passes.clear();
    }

    public PostProcessShader addPass(String var1, Framebuffer var2, Framebuffer var3) {
        PostProcessShader var4 = new PostProcessShader(this.resourceManager, var1, var2, var3);
        this.passes.add(this.passes.size(), var4);
        return var4;
    }

    private void setupProjectionMatrix() {
        this.field_8044 = new Matrix4f();
        this.field_8044.setIdentity();
        this.field_8044.m00 = 2.0F / this.frameBuffer.textureWidth;
        this.field_8044.m11 = 2.0F / -this.frameBuffer.textureHeight;
        this.field_8044.m22 = -0.0020001999F;
        this.field_8044.m33 = 1.0F;
        this.field_8044.m03 = -1.0F;
        this.field_8044.m13 = 1.0F;
        this.field_8044.m23 = -1.0001999F;
    }

    public void setupDimensions(int var1, int var2) {
        this.width = this.frameBuffer.textureWidth;
        this.height = this.frameBuffer.textureHeight;
        this.setupProjectionMatrix();

        for (PostProcessShader var4 : this.passes) {
            var4.method_6958(this.field_8044);
        }

        for (Framebuffer var6 : this.defaultSizedTargets) {
            var6.resize(var1, var2);
        }
    }

    public void render(float var1) {
        if (var1 < this.lastTickDelta) {
            this.time = this.time + (1.0F - this.lastTickDelta);
            this.time += var1;
        } else {
            this.time = this.time + (var1 - this.lastTickDelta);
        }

        this.lastTickDelta = var1;

        while (this.time > 20.0F) {
            this.time -= 20.0F;
        }

        for (PostProcessShader var3 : this.passes) {
            var3.render(this.time / 20.0F);
        }
    }

    public final String getName() {
        return this.name;
    }

    private Framebuffer getTarget(String var1) {
        if (var1 == null) {
            return null;
        } else {
            return var1.equals("minecraft:main") ? this.frameBuffer : (Framebuffer)this.targetsByName.get(var1);
        }
    }
}

