package net.minecraft.client.render;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.pipeline.RenderTarget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.shaders.Uniform;
import net.minecraft.client.render.texture.Texture;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.resource.Resource;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.resource.Identifier;
import net.minecraft.server.ChainedJsonException;
import net.minecraft.util.JsonUtils;
import org.apache.commons.io.IOUtils;
import org.lwjgl.util.vector.Matrix4f;

@Environment(EnvType.CLIENT)
public class PostChain {
    private final RenderTarget screenTarget;
    private final ResourceManager resourceManager;
    private final String name;
    private final List<PostPass> passes = Lists.newArrayList();
    private final Map<String, RenderTarget> customRenderTargets = Maps.newHashMap();
    private final List<RenderTarget> fullSizedTargets = Lists.newArrayList();
    private Matrix4f shaderOrthoMatrix;
    private int screenWidth;
    private int screenHeight;
    private float time;
    private float lastStamp;

    public PostChain(TextureManager textureManager, ResourceManager resourceManager, RenderTarget renderTarget, Identifier identifier) throws IOException, JsonSyntaxException {
        this.resourceManager = resourceManager;
        this.screenTarget = renderTarget;
        this.time = 0.0F;
        this.lastStamp = 0.0F;
        this.screenWidth = renderTarget.viewWidth;
        this.screenHeight = renderTarget.viewHeight;
        this.name = identifier.toString();
        this.updateOrthoMatrix();
        this.load(textureManager, identifier);
    }

    public void load(TextureManager textureManager, Identifier identifier) throws IOException, JsonSyntaxException {
        JsonParser jsonParser = new JsonParser();
        Resource resource = null;

        try {
            resource = this.resourceManager.getResource(identifier);
            JsonObject jsonObject = jsonParser.parse(IOUtils.toString(resource.asStream(), StandardCharsets.UTF_8)).getAsJsonObject();
            if (JsonUtils.hasJsonArray(jsonObject, "targets")) {
                JsonArray jsonArray = jsonObject.getAsJsonArray("targets");
                int i = 0;

                for (JsonElement jsonElement : jsonArray) {
                    try {
                        this.parseTargetNode(jsonElement);
                    } catch (Exception exception) {
                        ChainedJsonException chainedJsonException = ChainedJsonException.forException(exception);
                        chainedJsonException.prependJsonKey("targets[" + i + "]");
                        throw chainedJsonException;
                    }

                    i++;
                }
            }

            if (JsonUtils.hasJsonArray(jsonObject, "passes")) {
                JsonArray jsonArray2 = jsonObject.getAsJsonArray("passes");
                int j = 0;

                for (JsonElement jsonElement2 : jsonArray2) {
                    try {
                        this.parsePassNode(textureManager, jsonElement2);
                    } catch (Exception exception2) {
                        ChainedJsonException chainedJsonException2 = ChainedJsonException.forException(exception2);
                        chainedJsonException2.prependJsonKey("passes[" + j + "]");
                        throw chainedJsonException2;
                    }

                    j++;
                }
            }
        } catch (Exception exception3) {
            ChainedJsonException chainedJsonException3 = ChainedJsonException.forException(exception3);
            chainedJsonException3.setFileNameAndFlush(identifier.getPath());
            throw chainedJsonException3;
        } finally {
            IOUtils.closeQuietly(resource);
        }
    }

    private void parseTargetNode(JsonElement jsonElement) throws ChainedJsonException {
        if (JsonUtils.isString(jsonElement)) {
            this.addTempTarget(jsonElement.getAsString(), this.screenWidth, this.screenHeight);
        } else {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "target");
            String string = JsonUtils.getString(jsonObject, "name");
            int i = JsonUtils.getIntegerOrDefault(jsonObject, "width", this.screenWidth);
            int j = JsonUtils.getIntegerOrDefault(jsonObject, "height", this.screenHeight);
            if (this.customRenderTargets.containsKey(string)) {
                throw new ChainedJsonException(string + " is already defined");
            }

            this.addTempTarget(string, i, j);
        }
    }

    private void parsePassNode(TextureManager textureManager, JsonElement jsonElement) throws IOException {
        JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "pass");
        String string = JsonUtils.getString(jsonObject, "name");
        String string2 = JsonUtils.getString(jsonObject, "intarget");
        String string3 = JsonUtils.getString(jsonObject, "outtarget");
        RenderTarget renderTarget = this.getRenderTarget(string2);
        RenderTarget renderTarget2 = this.getRenderTarget(string3);
        if (renderTarget == null) {
            throw new ChainedJsonException("Input target '" + string2 + "' does not exist");
        }

        if (renderTarget2 == null) {
            throw new ChainedJsonException("Output target '" + string3 + "' does not exist");
        }

        PostPass postPass = this.addPass(string, renderTarget, renderTarget2);
        JsonArray jsonArray = JsonUtils.getJsonArrayOrDefault(jsonObject, "auxtargets", null);
        if (jsonArray != null) {
            int i = 0;

            for (JsonElement jsonElement2 : jsonArray) {
                try {
                    JsonObject jsonObject2 = JsonUtils.asJsonObject(jsonElement2, "auxtarget");
                    String string4 = JsonUtils.getString(jsonObject2, "name");
                    String string5 = JsonUtils.getString(jsonObject2, "id");
                    RenderTarget renderTarget3 = this.getRenderTarget(string5);
                    if (renderTarget3 == null) {
                        Identifier identifier = new Identifier("textures/effect/" + string5 + ".png");
                        Resource resource = null;

                        try {
                            resource = this.resourceManager.getResource(identifier);
                        } catch (FileNotFoundException fileNotFoundException) {
                            throw new ChainedJsonException("Render target or texture '" + string5 + "' does not exist");
                        } finally {
                            IOUtils.closeQuietly(resource);
                        }

                        textureManager.bind(identifier);
                        Texture texture = textureManager.get(identifier);
                        int j = JsonUtils.getInteger(jsonObject2, "width");
                        int k = JsonUtils.getInteger(jsonObject2, "height");
                        boolean bl = JsonUtils.getBoolean(jsonObject2, "bilinear");
                        if (bl) {
                            GlStateManager.texParameter(3553, 10241, 9729);
                            GlStateManager.texParameter(3553, 10240, 9729);
                        } else {
                            GlStateManager.texParameter(3553, 10241, 9728);
                            GlStateManager.texParameter(3553, 10240, 9728);
                        }

                        postPass.addAuxAsset(string4, texture.getGlId(), j, k);
                    } else {
                        postPass.addAuxAsset(string4, renderTarget3, renderTarget3.width, renderTarget3.height);
                    }
                } catch (Exception exception) {
                    ChainedJsonException chainedJsonException = ChainedJsonException.forException(exception);
                    chainedJsonException.prependJsonKey("auxtargets[" + i + "]");
                    throw chainedJsonException;
                }

                i++;
            }
        }

        JsonArray jsonArray2 = JsonUtils.getJsonArrayOrDefault(jsonObject, "uniforms", null);
        if (jsonArray2 != null) {
            int l = 0;

            for (JsonElement jsonElement3 : jsonArray2) {
                try {
                    this.parseUniformNode(jsonElement3);
                } catch (Exception exception2) {
                    ChainedJsonException chainedJsonException2 = ChainedJsonException.forException(exception2);
                    chainedJsonException2.prependJsonKey("uniforms[" + l + "]");
                    throw chainedJsonException2;
                }

                l++;
            }
        }
    }

    private void parseUniformNode(JsonElement jsonElement) throws ChainedJsonException {
        JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "uniform");
        String string = JsonUtils.getString(jsonObject, "name");
        Uniform uniform = this.passes.get(this.passes.size() - 1).getEffect().getUniform(string);
        if (uniform == null) {
            throw new ChainedJsonException("Uniform '" + string + "' does not exist");
        }

        float[] fs = new float[4];
        int i = 0;

        for (JsonElement jsonElement2 : JsonUtils.getJsonArray(jsonObject, "values")) {
            try {
                fs[i] = JsonUtils.asFloat(jsonElement2, "value");
            } catch (Exception exception) {
                ChainedJsonException chainedJsonException = ChainedJsonException.forException(exception);
                chainedJsonException.prependJsonKey("values[" + i + "]");
                throw chainedJsonException;
            }

            i++;
        }

        switch (i) {
            case 0:
            default:
                break;
            case 1:
                uniform.set(fs[0]);
                break;
            case 2:
                uniform.set(fs[0], fs[1]);
                break;
            case 3:
                uniform.set(fs[0], fs[1], fs[2]);
                break;
            case 4:
                uniform.set(fs[0], fs[1], fs[2], fs[3]);
        }
    }

    public RenderTarget getTempTarget(String string) {
        return this.customRenderTargets.get(string);
    }

    public void addTempTarget(String string, int i, int j) {
        RenderTarget renderTarget = new RenderTarget(i, j, true);
        renderTarget.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
        this.customRenderTargets.put(string, renderTarget);
        if (i == this.screenWidth && j == this.screenHeight) {
            this.fullSizedTargets.add(renderTarget);
        }
    }

    public void close() {
        for (RenderTarget renderTarget : this.customRenderTargets.values()) {
            renderTarget.destroyBuffers();
        }

        for (PostPass postPass : this.passes) {
            postPass.close();
        }

        this.passes.clear();
    }

    public PostPass addPass(String string, RenderTarget renderTarget, RenderTarget renderTarget2) throws IOException {
        PostPass postPass = new PostPass(this.resourceManager, string, renderTarget, renderTarget2);
        this.passes.add(this.passes.size(), postPass);
        return postPass;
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

    public void resize(int i, int j) {
        this.screenWidth = this.screenTarget.width;
        this.screenHeight = this.screenTarget.height;
        this.updateOrthoMatrix();

        for (PostPass postPass : this.passes) {
            postPass.setOrthoMatrix(this.shaderOrthoMatrix);
        }

        for (RenderTarget renderTarget : this.fullSizedTargets) {
            renderTarget.resize(i, j);
        }
    }

    public void process(float f) {
        if (f < this.lastStamp) {
            this.time = this.time + (1.0F - this.lastStamp);
            this.time += f;
        } else {
            this.time = this.time + (f - this.lastStamp);
        }

        this.lastStamp = f;

        while (this.time > 20.0F) {
            this.time -= 20.0F;
        }

        for (PostPass postPass : this.passes) {
            postPass.process(this.time / 20.0F);
        }
    }

    public final String getName() {
        return this.name;
    }

    private RenderTarget getRenderTarget(String string) {
        if (string == null) {
            return null;
        } else {
            return string.equals("minecraft:main") ? this.screenTarget : this.customRenderTargets.get(string);
        }
    }
}

