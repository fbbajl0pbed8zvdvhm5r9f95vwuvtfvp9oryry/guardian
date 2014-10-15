package net.minecraft.client.gl;

import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.Texture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import org.apache.commons.io.IOUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.vector.Matrix4f;

@Environment(EnvType.CLIENT)
public class ShaderEffect {
    private Framebuffer frameBuffer;
    private ResourceManager resourceManager;
    private String name;
    private final List passes = Lists.newArrayList();
    private final Map targetsByName = Maps.newHashMap();
    private final List defaultSizedTargets = Lists.newArrayList();
    private Matrix4f projectionMatrix;
    private int width;
    private int height;
    private float time;
    private float lastTickDelta;

    public ShaderEffect(TextureManager var1, ResourceManager var2, Framebuffer var3, Identifier var4) {
        this.resourceManager = var2;
        this.frameBuffer = var3;
        this.time = 0.0F;
        this.lastTickDelta = 0.0F;
        this.width = var3.viewportWidth;
        this.height = var3.viewportHeight;
        this.name = var4.toString();
        this.setupProjectionMatrix();
        this.parseEffect(var1, var4);
    }

    public void parseEffect(TextureManager var1, Identifier var2) {
        JsonParser var3 = new JsonParser();
        InputStream var4 = null;

        try {
            Resource var5 = this.resourceManager.getResource(var2);
            var4 = var5.getInputStream();
            JsonObject var22 = var3.parse(IOUtils.toString(var4, Charsets.UTF_8)).getAsJsonObject();
            if (JsonHelper.hasArray(var22, "targets")) {
                JsonArray var7 = var22.getAsJsonArray("targets");
                int var8 = 0;

                for (JsonElement var10 : var7) {
                    try {
                        this.parseTarget(var10);
                    } catch (Exception var19) {
                        ShaderParseException var12 = ShaderParseException.wrap(var19);
                        var12.addFaultyElement("targets[" + var8 + "]");
                        throw var12;
                    }

                    var8++;
                }
            }

            if (JsonHelper.hasArray(var22, "passes")) {
                JsonArray var23 = var22.getAsJsonArray("passes");
                int var24 = 0;

                for (JsonElement var26 : var23) {
                    try {
                        this.parsePass(var1, var26);
                    } catch (Exception var18) {
                        ShaderParseException var27 = ShaderParseException.wrap(var18);
                        var27.addFaultyElement("passes[" + var24 + "]");
                        throw var27;
                    }

                    var24++;
                }
            }
        } catch (Exception var20) {
            ShaderParseException var6 = ShaderParseException.wrap(var20);
            var6.addFaultyFile(var2.getPath());
            throw var6;
        } finally {
            IOUtils.closeQuietly(var4);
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

    private void parsePass(TextureManager var1, JsonElement var2) {
        JsonObject var3 = JsonHelper.asObject(var2, "pass");
        String var4 = JsonHelper.getString(var3, "name");
        String var5 = JsonHelper.getString(var3, "intarget");
        String var6 = JsonHelper.getString(var3, "outtarget");
        Framebuffer var7 = this.getTarget(var5);
        Framebuffer var8 = this.getTarget(var6);
        if (var7 == null) {
            throw new ShaderParseException("Input target '" + var5 + "' does not exist");
        }

        if (var8 == null) {
            throw new ShaderParseException("Output target '" + var6 + "' does not exist");
        }

        PostProcessShader var9 = this.addPass(var4, var7, var8);
        JsonArray var10 = JsonHelper.getArray(var3, "auxtargets", null);
        if (var10 != null) {
            int var11 = 0;

            for (JsonElement var13 : var10) {
                try {
                    JsonObject var14 = JsonHelper.asObject(var13, "auxtarget");
                    String var30 = JsonHelper.getString(var14, "name");
                    String var16 = JsonHelper.getString(var14, "id");
                    Framebuffer var17 = this.getTarget(var16);
                    if (var17 == null) {
                        Identifier var18 = new Identifier("textures/effect/" + var16 + ".png");

                        try {
                            this.resourceManager.getResource(var18);
                        } catch (FileNotFoundException var24) {
                            throw new ShaderParseException("Render target or texture '" + var16 + "' does not exist");
                        }

                        var1.bindTexture(var18);
                        Texture var19 = var1.getTexture(var18);
                        int var20 = JsonHelper.getInt(var14, "width");
                        int var21 = JsonHelper.getInt(var14, "height");
                        boolean var22 = JsonHelper.getBoolean(var14, "bilinear");
                        if (var22) {
                            GL11.glTexParameteri(3553, 10241, 9729);
                            GL11.glTexParameteri(3553, 10240, 9729);
                        } else {
                            GL11.glTexParameteri(3553, 10241, 9728);
                            GL11.glTexParameteri(3553, 10240, 9728);
                        }

                        var9.addAuxTarget(var30, var19.getGlId(), var20, var21);
                    } else {
                        var9.addAuxTarget(var30, var17, var17.textureWidth, var17.textureHeight);
                    }
                } catch (Exception var25) {
                    ShaderParseException var15 = ShaderParseException.wrap(var25);
                    var15.addFaultyElement("auxtargets[" + var11 + "]");
                    throw var15;
                }

                var11++;
            }
        }

        JsonArray var26 = JsonHelper.getArray(var3, "uniforms", null);
        if (var26 != null) {
            int var27 = 0;

            for (JsonElement var29 : var26) {
                try {
                    this.parseUniform(var29);
                } catch (Exception var23) {
                    ShaderParseException var31 = ShaderParseException.wrap(var23);
                    var31.addFaultyElement("uniforms[" + var27 + "]");
                    throw var31;
                }

                var27++;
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

    public Framebuffer getSecondaryTarget(String var1) {
        return (Framebuffer)this.targetsByName.get(var1);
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
        this.projectionMatrix = new Matrix4f();
        this.projectionMatrix.setIdentity();
        this.projectionMatrix.m00 = 2.0F / this.frameBuffer.textureWidth;
        this.projectionMatrix.m11 = 2.0F / -this.frameBuffer.textureHeight;
        this.projectionMatrix.m22 = -0.0020001999F;
        this.projectionMatrix.m33 = 1.0F;
        this.projectionMatrix.m03 = -1.0F;
        this.projectionMatrix.m13 = 1.0F;
        this.projectionMatrix.m23 = -1.0001999F;
    }

    public void setupDimensions(int var1, int var2) {
        this.width = this.frameBuffer.textureWidth;
        this.height = this.frameBuffer.textureHeight;
        this.setupProjectionMatrix();

        for (PostProcessShader var4 : this.passes) {
            var4.setProjectionMatrix(this.projectionMatrix);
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

