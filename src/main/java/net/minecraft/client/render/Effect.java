package net.minecraft.client.render;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.shaders.BlendMode;
import com.mojang.blaze3d.shaders.DummyUniform;
import com.mojang.blaze3d.shaders.Program;
import com.mojang.blaze3d.shaders.ProgramManager;
import com.mojang.blaze3d.shaders.Uniform;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.Texture;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.server.ChainedJsonException;
import net.minecraft.unmapped.C_2551831;
import net.minecraft.util.JsonUtils;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class Effect implements C_2551831, AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final DummyUniform DUMMY_UNIFORM = new DummyUniform();
    private static Effect lastAppliedEffect;
    private static int lastProgramId = -1;
    private final Map<String, Object> samplerMap = Maps.newHashMap();
    private final List<String> samplerNames = Lists.newArrayList();
    private final List<Integer> samplerLocations = Lists.newArrayList();
    private final List<Uniform> uniforms = Lists.newArrayList();
    private final List<Integer> uniformLocations = Lists.newArrayList();
    private final Map<String, Uniform> uniformMap = Maps.newHashMap();
    private final int programId;
    private final String name;
    private final boolean cull;
    private boolean dirty;
    private final BlendMode blend;
    private final List<Integer> attributes;
    private final List<String> attributeNames;
    private final Program vertexProgram;
    private final Program fragmentProgram;

    public Effect(ResourceManager resourceManager, String string) throws IOException {
        Identifier identifier = new Identifier("shaders/program/" + string + ".json");
        this.name = string;
        Resource resource = null;

        try {
            resource = resourceManager.getResource(identifier);
            JsonObject jsonObject = JsonUtils.getJsonObject(new InputStreamReader(resource.asStream(), StandardCharsets.UTF_8));
            String string2 = JsonUtils.getString(jsonObject, "vertex");
            String string3 = JsonUtils.getString(jsonObject, "fragment");
            JsonArray jsonArray = JsonUtils.getJsonArrayOrDefault(jsonObject, "samplers", null);
            if (jsonArray != null) {
                int i = 0;

                for (JsonElement jsonElement : jsonArray) {
                    try {
                        this.parseSamplerNode(jsonElement);
                    } catch (Exception exception) {
                        ChainedJsonException chainedJsonException = ChainedJsonException.forException(exception);
                        chainedJsonException.prependJsonKey("samplers[" + i + "]");
                        throw chainedJsonException;
                    }

                    i++;
                }
            }

            JsonArray jsonArray2 = JsonUtils.getJsonArrayOrDefault(jsonObject, "attributes", null);
            if (jsonArray2 != null) {
                int j = 0;
                this.attributes = Lists.newArrayListWithCapacity(jsonArray2.size());
                this.attributeNames = Lists.newArrayListWithCapacity(jsonArray2.size());

                for (JsonElement jsonElement2 : jsonArray2) {
                    try {
                        this.attributeNames.add(JsonUtils.asString(jsonElement2, "attribute"));
                    } catch (Exception exception2) {
                        ChainedJsonException chainedJsonException2 = ChainedJsonException.forException(exception2);
                        chainedJsonException2.prependJsonKey("attributes[" + j + "]");
                        throw chainedJsonException2;
                    }

                    j++;
                }
            } else {
                this.attributes = null;
                this.attributeNames = null;
            }

            JsonArray jsonArray3 = JsonUtils.getJsonArrayOrDefault(jsonObject, "uniforms", null);
            if (jsonArray3 != null) {
                int k = 0;

                for (JsonElement jsonElement3 : jsonArray3) {
                    try {
                        this.parseUniformNode(jsonElement3);
                    } catch (Exception exception3) {
                        ChainedJsonException chainedJsonException3 = ChainedJsonException.forException(exception3);
                        chainedJsonException3.prependJsonKey("uniforms[" + k + "]");
                        throw chainedJsonException3;
                    }

                    k++;
                }
            }

            this.blend = m_4795005(JsonUtils.getJsonObjectOrDefault(jsonObject, "blend", null));
            this.cull = JsonUtils.getBooleanOrDefault(jsonObject, "cull", true);
            this.vertexProgram = m_3854399(resourceManager, Program.Type.VERTEX, string2);
            this.fragmentProgram = m_3854399(resourceManager, Program.Type.FRAGMENT, string3);
            this.programId = ProgramManager.getInstance().createProgram();
            ProgramManager.getInstance().linkProgram(this);
            this.updateLocations();
            if (this.attributeNames != null) {
                for (String string4 : this.attributeNames) {
                    int l = GLX.glGetAttribLocation(this.programId, string4);
                    this.attributes.add(l);
                }
            }
        } catch (Exception exception4) {
            ChainedJsonException chainedJsonException4 = ChainedJsonException.forException(exception4);
            chainedJsonException4.setFileNameAndFlush(identifier.getPath());
            throw chainedJsonException4;
        } finally {
            IOUtils.closeQuietly(resource);
        }

        this.markDirty();
    }

    public static Program m_3854399(ResourceManager resourceManager, Program.Type type, String string) throws IOException {
        Program program = type.getPrograms().get(string);
        if (program == null) {
            Identifier identifier = new Identifier("shaders/program/" + string + type.getExtension());
            Resource resource = resourceManager.getResource(identifier);

            try {
                program = Program.compileShader(type, string, resource.asStream());
            } finally {
                IOUtils.closeQuietly(resource);
            }
        }

        return program;
    }

    public static BlendMode m_4795005(JsonObject jsonObject) {
        if (jsonObject == null) {
            return new BlendMode();
        }

        int i = 32774;
        int j = 1;
        int k = 0;
        int l = 1;
        int m = 0;
        boolean bl = true;
        boolean bl2 = false;
        if (JsonUtils.hasString(jsonObject, "func")) {
            i = BlendMode.stringToBlendFunc(jsonObject.get("func").getAsString());
            if (i != 32774) {
                bl = false;
            }
        }

        if (JsonUtils.hasString(jsonObject, "srcrgb")) {
            j = BlendMode.stringToBlendFactor(jsonObject.get("srcrgb").getAsString());
            if (j != 1) {
                bl = false;
            }
        }

        if (JsonUtils.hasString(jsonObject, "dstrgb")) {
            k = BlendMode.stringToBlendFactor(jsonObject.get("dstrgb").getAsString());
            if (k != 0) {
                bl = false;
            }
        }

        if (JsonUtils.hasString(jsonObject, "srcalpha")) {
            l = BlendMode.stringToBlendFactor(jsonObject.get("srcalpha").getAsString());
            if (l != 1) {
                bl = false;
            }

            bl2 = true;
        }

        if (JsonUtils.hasString(jsonObject, "dstalpha")) {
            m = BlendMode.stringToBlendFactor(jsonObject.get("dstalpha").getAsString());
            if (m != 0) {
                bl = false;
            }

            bl2 = true;
        }

        if (bl) {
            return new BlendMode();
        } else {
            return bl2 ? new BlendMode(j, k, l, m, i) : new BlendMode(j, k, i);
        }
    }

    @Override
    public void close() {
        for (Uniform uniform : this.uniforms) {
            uniform.close();
        }

        ProgramManager.getInstance().releaseProgram(this);
    }

    public void clear() {
        GLX.glUseProgram(0);
        lastProgramId = -1;
        lastAppliedEffect = null;

        for (int i = 0; i < this.samplerLocations.size(); i++) {
            if (this.samplerMap.get(this.samplerNames.get(i)) != null) {
                GlStateManager.activeTexture(GLX.GL_TEXTURE0 + i);
                GlStateManager.bindTexture(0);
            }
        }
    }

    public void apply() {
        this.dirty = false;
        lastAppliedEffect = this;
        this.blend.apply();
        if (this.programId != lastProgramId) {
            GLX.glUseProgram(this.programId);
            lastProgramId = this.programId;
        }

        if (this.cull) {
            GlStateManager.enableCull();
        } else {
            GlStateManager.disableCull();
        }

        for (int i = 0; i < this.samplerLocations.size(); i++) {
            if (this.samplerMap.get(this.samplerNames.get(i)) != null) {
                GlStateManager.activeTexture(GLX.GL_TEXTURE0 + i);
                GlStateManager.enableTexture();
                Object object = this.samplerMap.get(this.samplerNames.get(i));
                int j = -1;
                if (object instanceof RenderTarget) {
                    j = ((RenderTarget)object).colorTextureId;
                } else if (object instanceof Texture) {
                    j = ((Texture)object).getGlId();
                } else if (object instanceof Integer) {
                    j = (Integer)object;
                }

                if (j != -1) {
                    GlStateManager.bindTexture(j);
                    GLX.glUniform1i(GLX.glGetUniformLocation(this.programId, this.samplerNames.get(i)), i);
                }
            }
        }

        for (Uniform uniform : this.uniforms) {
            uniform.upload();
        }
    }

    @Override
    public void markDirty() {
        this.dirty = true;
    }

    @Nullable
    public Uniform getUniform(String string) {
        return this.uniformMap.get(string);
    }

    public DummyUniform safeGetUniform(String string) {
        Uniform uniform = this.getUniform(string);
        return uniform == null ? DUMMY_UNIFORM : uniform;
    }

    private void updateLocations() {
        int i = 0;

        for (int j = 0; i < this.samplerNames.size(); j++) {
            String string = this.samplerNames.get(i);
            int k = GLX.glGetUniformLocation(this.programId, string);
            if (k == -1) {
                LOGGER.warn("Shader {}could not find sampler named {} in the specified shader program.", this.name, string);
                this.samplerMap.remove(string);
                this.samplerNames.remove(j);
                j--;
            } else {
                this.samplerLocations.add(k);
            }

            i++;
        }

        for (Uniform uniform : this.uniforms) {
            String string2 = uniform.getName();
            int l = GLX.glGetUniformLocation(this.programId, string2);
            if (l == -1) {
                LOGGER.warn("Could not find uniform named {} in the specified shader program.", string2);
            } else {
                this.uniformLocations.add(l);
                uniform.setLocation(l);
                this.uniformMap.put(string2, uniform);
            }
        }
    }

    private void parseSamplerNode(JsonElement jsonElement) {
        JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "sampler");
        String string = JsonUtils.getString(jsonObject, "name");
        if (!JsonUtils.hasString(jsonObject, "file")) {
            this.samplerMap.put(string, null);
            this.samplerNames.add(string);
        } else {
            this.samplerNames.add(string);
        }
    }

    public void setSampler(String string, Object object) {
        if (this.samplerMap.containsKey(string)) {
            this.samplerMap.remove(string);
        }

        this.samplerMap.put(string, object);
        this.markDirty();
    }

    private void parseUniformNode(JsonElement jsonElement) throws ChainedJsonException {
        JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "uniform");
        String string = JsonUtils.getString(jsonObject, "name");
        int i = Uniform.getTypeFromString(JsonUtils.getString(jsonObject, "type"));
        int j = JsonUtils.getInteger(jsonObject, "count");
        float[] fs = new float[Math.max(j, 16)];
        JsonArray jsonArray = JsonUtils.getJsonArray(jsonObject, "values");
        if (jsonArray.size() != j && jsonArray.size() > 1) {
            throw new ChainedJsonException("Invalid amount of values specified (expected " + j + ", found " + jsonArray.size() + ")");
        }

        int k = 0;

        for (JsonElement jsonElement2 : jsonArray) {
            try {
                fs[k] = JsonUtils.asFloat(jsonElement2, "value");
            } catch (Exception exception) {
                ChainedJsonException chainedJsonException = ChainedJsonException.forException(exception);
                chainedJsonException.prependJsonKey("values[" + k + "]");
                throw chainedJsonException;
            }

            k++;
        }

        if (j > 1 && jsonArray.size() == 1) {
            while (k < j) {
                fs[k] = fs[0];
                k++;
            }
        }

        int l = j > 1 && j <= 4 && i < 8 ? j - 1 : 0;
        Uniform uniform = new Uniform(string, i + l, j, this);
        if (i <= 3) {
            uniform.m_5949164((int)fs[0], (int)fs[1], (int)fs[2], (int)fs[3]);
        } else if (i <= 7) {
            uniform.m_6691390(fs[0], fs[1], fs[2], fs[3]);
        } else {
            uniform.m_1907254(fs);
        }

        this.uniforms.add(uniform);
    }

    @Override
    public Program getVertexProgram() {
        return this.vertexProgram;
    }

    @Override
    public Program getFragmentProgram() {
        return this.fragmentProgram;
    }

    @Override
    public int getId() {
        return this.programId;
    }
}

