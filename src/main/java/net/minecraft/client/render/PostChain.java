package net.minecraft.client.render;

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
import net.minecraft.client.render.pipeline.RenderTarget;
import net.minecraft.client.render.shaders.Uniform;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.Resource;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.server.ChainedJsonException;
import net.minecraft.util.JsonUtils;
import org.apache.commons.io.IOUtils;

@Environment(EnvType.CLIENT)
public class PostChain {
    private final RenderTarget screenTarget;
    private final ResourceManager resourceManager;
    private final String name;
    private final List passes = Lists.newArrayList();
    private final Map customRenderTargets = Maps.newHashMap();
    private final List fullSizedTargets = Lists.newArrayList();
    private Matrix4f shaderOrthoMatrix;
    private int screenWidth;
    private int screenHeight;
    private float time;
    private float lastStamp;

    public PostChain(ResourceManager var1, RenderTarget var2, Identifier var3) {
        this.resourceManager = var1;
        this.screenTarget = var2;
        this.time = 0.0F;
        this.lastStamp = 0.0F;
        this.screenWidth = var2.viewWidth;
        this.screenHeight = var2.viewHeight;
        this.name = var3.toString();
        this.updateOrthoMatrix();
        this.load(var3);
    }

    public void load(Identifier var1) {
        JsonParser var2 = new JsonParser();
        InputStream var3 = null;

        try {
            Resource var4 = this.resourceManager.getResource(var1);
            var3 = var4.asStream();
            JsonObject var21 = var2.parse(IOUtils.toString(var3, Charsets.UTF_8)).getAsJsonObject();
            if (JsonUtils.hasJsonArray(var21, "targets")) {
                JsonArray var6 = var21.getAsJsonArray("targets");
                int var7 = 0;

                for (JsonElement var9 : var6) {
                    try {
                        this.parseTargetNode(var9);
                    } catch (Exception var18) {
                        ChainedJsonException var11 = ChainedJsonException.forException(var18);
                        var11.prependJsonKey("targets[" + var7 + "]");
                        throw var11;
                    }

                    var7++;
                }
            }

            if (JsonUtils.hasJsonArray(var21, "passes")) {
                JsonArray var22 = var21.getAsJsonArray("passes");
                int var23 = 0;

                for (JsonElement var25 : var22) {
                    try {
                        this.parsePassNode(var25);
                    } catch (Exception var17) {
                        ChainedJsonException var26 = ChainedJsonException.forException(var17);
                        var26.prependJsonKey("passes[" + var23 + "]");
                        throw var26;
                    }

                    var23++;
                }
            }
        } catch (Exception var19) {
            ChainedJsonException var5 = ChainedJsonException.forException(var19);
            var5.setFileNameAndFlush(var1.getPath());
            throw var5;
        } finally {
            IOUtils.closeQuietly(var3);
        }
    }

    private void parseTargetNode(JsonElement var1) {
        if (JsonUtils.isString(var1)) {
            this.addTempTarget(var1.getAsString(), this.screenWidth, this.screenHeight);
        } else {
            JsonObject var2 = JsonUtils.asJsonObject(var1, "target");
            String var3 = JsonUtils.getString(var2, "name");
            int var4 = JsonUtils.getIntegerOrDefault(var2, "width", this.screenWidth);
            int var5 = JsonUtils.getIntegerOrDefault(var2, "height", this.screenHeight);
            if (this.customRenderTargets.containsKey(var3)) {
                throw new ChainedJsonException(var3 + " is already defined");
            }

            this.addTempTarget(var3, var4, var5);
        }
    }

    private void parsePassNode(JsonElement var1) {
        JsonObject var2 = JsonUtils.asJsonObject(var1, "pass");
        String var3 = JsonUtils.getString(var2, "name");
        String var4 = JsonUtils.getString(var2, "intarget");
        String var5 = JsonUtils.getString(var2, "outtarget");
        RenderTarget var6 = this.getRenderTarget(var4);
        RenderTarget var7 = this.getRenderTarget(var5);
        if (var6 == null) {
            throw new ChainedJsonException("Input target '" + var4 + "' does not exist");
        }

        if (var7 == null) {
            throw new ChainedJsonException("Output target '" + var5 + "' does not exist");
        }

        PostPass var8 = this.addPass(var3, var6, var7);
        JsonArray var9 = JsonUtils.getJsonArrayOrDefault(var2, "auxtargets", null);
        if (var9 != null) {
            int var10 = 0;

            for (JsonElement var12 : var9) {
                try {
                    JsonObject var13 = JsonUtils.asJsonObject(var12, "auxtarget");
                    String var23 = JsonUtils.getString(var13, "name");
                    String var15 = JsonUtils.getString(var13, "id");
                    RenderTarget var16 = this.getRenderTarget(var15);
                    if (var16 == null) {
                        throw new ChainedJsonException("Render target '" + var15 + "' does not exist");
                    }

                    var8.addAuxAsset(var23, var16, var16.width, var16.height);
                } catch (Exception var18) {
                    ChainedJsonException var14 = ChainedJsonException.forException(var18);
                    var14.prependJsonKey("auxtargets[" + var10 + "]");
                    throw var14;
                }

                var10++;
            }
        }

        JsonArray var19 = JsonUtils.getJsonArrayOrDefault(var2, "uniforms", null);
        if (var19 != null) {
            int var20 = 0;

            for (JsonElement var22 : var19) {
                try {
                    this.parseUniformNode(var22);
                } catch (Exception var17) {
                    ChainedJsonException var24 = ChainedJsonException.forException(var17);
                    var24.prependJsonKey("uniforms[" + var20 + "]");
                    throw var24;
                }

                var20++;
            }
        }
    }

    private void parseUniformNode(JsonElement var1) {
        JsonObject var2 = JsonUtils.asJsonObject(var1, "uniform");
        String var3 = JsonUtils.getString(var2, "name");
        Uniform var4 = ((PostPass)this.passes.get(this.passes.size() - 1)).getEffect().getUniform(var3);
        if (var4 == null) {
            throw new ChainedJsonException("Uniform '" + var3 + "' does not exist");
        }

        float[] var5 = new float[4];
        int var6 = 0;

        for (JsonElement var9 : JsonUtils.getJsonArray(var2, "values")) {
            try {
                var5[var6] = JsonUtils.asFloat(var9, "value");
            } catch (Exception var12) {
                ChainedJsonException var11 = ChainedJsonException.forException(var12);
                var11.prependJsonKey("values[" + var6 + "]");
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

    public void addTempTarget(String var1, int var2, int var3) {
        RenderTarget var4 = new RenderTarget(var2, var3, true);
        var4.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
        this.customRenderTargets.put(var1, var4);
        if (var2 == this.screenWidth && var3 == this.screenHeight) {
            this.fullSizedTargets.add(var4);
        }
    }

    public void close() {
        for (RenderTarget var2 : this.customRenderTargets.values()) {
            var2.destroyBuffers();
        }

        for (PostPass var4 : this.passes) {
            var4.close();
        }

        this.passes.clear();
    }

    public PostPass addPass(String var1, RenderTarget var2, RenderTarget var3) {
        PostPass var4 = new PostPass(this.resourceManager, var1, var2, var3);
        this.passes.add(this.passes.size(), var4);
        return var4;
    }

    private void updateOrthoMatrix() {
        this.shaderOrthoMatrix = new Matrix4f();
        this.shaderOrthoMatrix.setIdentity();
        this.shaderOrthoMatrix.m00 = 2.0F / this.screenTarget.width;
        this.shaderOrthoMatrix.m11 = 2.0F / -this.screenTarget.height;
        this.shaderOrthoMatrix.m22 = -0.0020001999F;
        this.shaderOrthoMatrix.m33 = 1.0F;
        this.shaderOrthoMatrix.m03 = -1.0F;
        this.shaderOrthoMatrix.m13 = 1.0F;
        this.shaderOrthoMatrix.m23 = -1.0001999F;
    }

    public void resize(int var1, int var2) {
        this.screenWidth = this.screenTarget.width;
        this.screenHeight = this.screenTarget.height;
        this.updateOrthoMatrix();

        for (PostPass var4 : this.passes) {
            var4.setOrthoMatrix(this.shaderOrthoMatrix);
        }

        for (RenderTarget var6 : this.fullSizedTargets) {
            var6.resize(var1, var2);
        }
    }

    public void process(float var1) {
        if (var1 < this.lastStamp) {
            this.time = this.time + (1.0F - this.lastStamp);
            this.time += var1;
        } else {
            this.time = this.time + (var1 - this.lastStamp);
        }

        this.lastStamp = var1;

        while (this.time > 20.0F) {
            this.time -= 20.0F;
        }

        for (PostPass var3 : this.passes) {
            var3.process(this.time / 20.0F);
        }
    }

    public final String getName() {
        return this.name;
    }

    private RenderTarget getRenderTarget(String var1) {
        if (var1 == null) {
            return null;
        } else {
            return var1.equals("minecraft:main") ? this.screenTarget : (RenderTarget)this.customRenderTargets.get(var1);
        }
    }
}

