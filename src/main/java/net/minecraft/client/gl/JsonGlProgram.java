package net.minecraft.client.gl;

import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.GLX;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1875;
import net.minecraft.client.texture.Texture;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

@Environment(EnvType.CLIENT)
public class JsonGlProgram {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final DummyGlUniform dummyUniform = new DummyGlUniform();
    private static JsonGlProgram activeProgram = null;
    private static int activeProgramRef = -1;
    private static boolean active = true;
    private final Map samplerBinds = Maps.newHashMap();
    private final List samplerNames = Lists.newArrayList();
    private final List samplerShaderLocs = Lists.newArrayList();
    private final List uniformData = Lists.newArrayList();
    private final List uniformLocs = Lists.newArrayList();
    private final Map uniformByName = Maps.newHashMap();
    private final int programRef;
    private final String name;
    private final boolean useCullFace;
    private boolean uniformStateDirty;
    private final GlBlendState blendState;
    private final List attribLocs;
    private final List attribNames;
    private final GlShader vertex;
    private final GlShader fragment;

    public JsonGlProgram(ResourceManager var1, String var2) {
        JsonParser var3 = new JsonParser();
        Identifier var4 = new Identifier("shaders/program/" + var2 + ".json");
        this.name = var2;
        InputStream var5 = null;

        try {
            var5 = var1.getResource(var4).getInputStream();
            JsonObject var6 = var3.parse(IOUtils.toString(var5, Charsets.UTF_8)).getAsJsonObject();
            String var7 = JsonHelper.getString(var6, "vertex");
            String var28 = JsonHelper.getString(var6, "fragment");
            JsonArray var9 = JsonHelper.getArray(var6, "samplers", null);
            if (var9 != null) {
                int var10 = 0;

                for (JsonElement var12 : var9) {
                    try {
                        this.addSampler(var12);
                    } catch (Exception var25) {
                        ShaderParseException var14 = ShaderParseException.wrap(var25);
                        var14.addFaultyElement("samplers[" + var10 + "]");
                        throw var14;
                    }

                    var10++;
                }
            }

            JsonArray var29 = JsonHelper.getArray(var6, "attributes", null);
            if (var29 != null) {
                int var30 = 0;
                this.attribLocs = Lists.newArrayListWithCapacity(var29.size());
                this.attribNames = Lists.newArrayListWithCapacity(var29.size());

                for (JsonElement var13 : var29) {
                    try {
                        this.attribNames.add(JsonHelper.asString(var13, "attribute"));
                    } catch (Exception var24) {
                        ShaderParseException var15 = ShaderParseException.wrap(var24);
                        var15.addFaultyElement("attributes[" + var30 + "]");
                        throw var15;
                    }

                    var30++;
                }
            } else {
                this.attribLocs = null;
                this.attribNames = null;
            }

            JsonArray var31 = JsonHelper.getArray(var6, "uniforms", null);
            if (var31 != null) {
                int var33 = 0;

                for (JsonElement var37 : var31) {
                    try {
                        this.addUniform(var37);
                    } catch (Exception var23) {
                        ShaderParseException var16 = ShaderParseException.wrap(var23);
                        var16.addFaultyElement("uniforms[" + var33 + "]");
                        throw var16;
                    }

                    var33++;
                }
            }

            this.blendState = GlBlendState.deserializeBlendState(JsonHelper.getObject(var6, "blend", null));
            this.useCullFace = JsonHelper.getBoolean(var6, "cull", true);
            this.vertex = GlShader.method_6964(var1, class_1875.VERTEX, var7);
            this.fragment = GlShader.method_6964(var1, class_1875.FRAGMENT, var28);
            this.programRef = GlProgramManager.getInstance().createProgram();
            GlProgramManager.getInstance().attachProgram(this);
            this.finalizeUniformsAndSamplers();
            if (this.attribNames != null) {
                for (String var36 : this.attribNames) {
                    int var38 = GLX.gl20GetAttribLocation(this.programRef, var36);
                    this.attribLocs.add(var38);
                }
            }
        } catch (Exception var26) {
            ShaderParseException var8 = ShaderParseException.wrap(var26);
            var8.addFaultyFile(var4.getPath());
            throw var8;
        } finally {
            IOUtils.closeQuietly(var5);
        }

        this.markUniformsDirty();
    }

    public void close() {
        GlProgramManager.getInstance().destroyProgram(this);
    }

    public void disable() {
        GLX.gl20UseProgram(0);
        activeProgramRef = -1;
        activeProgram = null;
        active = true;

        for (int var1 = 0; var1 < this.samplerShaderLocs.size(); var1++) {
            if (this.samplerBinds.get(this.samplerNames.get(var1)) != null) {
                GL13.glActiveTexture(33984 + var1);
                GL11.glBindTexture(3553, 0);
            }
        }
    }

    public void enable() {
        this.uniformStateDirty = false;
        activeProgram = this;
        this.blendState.enable();
        if (this.programRef != activeProgramRef) {
            GLX.gl20UseProgram(this.programRef);
            activeProgramRef = this.programRef;
        }

        if (active != this.useCullFace) {
            active = this.useCullFace;
            if (this.useCullFace) {
                GL11.glEnable(2884);
            } else {
                GL11.glDisable(2884);
            }
        }

        for (int var1 = 0; var1 < this.samplerShaderLocs.size(); var1++) {
            if (this.samplerBinds.get(this.samplerNames.get(var1)) != null) {
                GL13.glActiveTexture(33984 + var1);
                GL11.glEnable(3553);
                Object var2 = this.samplerBinds.get(this.samplerNames.get(var1));
                int var3 = -1;
                if (var2 instanceof Framebuffer) {
                    var3 = ((Framebuffer)var2).colorAttachment;
                } else if (var2 instanceof Texture) {
                    var3 = ((Texture)var2).getGlId();
                } else if (var2 instanceof Integer) {
                    var3 = (Integer)var2;
                }

                if (var3 != -1) {
                    GL11.glBindTexture(3553, var3);
                    GLX.gl20Uniform1(GLX.gl20GetUniformLocation(this.programRef, (CharSequence)this.samplerNames.get(var1)), var1);
                }
            }
        }

        for (GlUniform var5 : this.uniformData) {
            var5.upload();
        }
    }

    public void markUniformsDirty() {
        this.uniformStateDirty = true;
    }

    public GlUniform getUniformByName(String var1) {
        return this.uniformByName.containsKey(var1) ? (GlUniform)this.uniformByName.get(var1) : null;
    }

    public GlUniform getUniformByNameOrDummy(String var1) {
        return this.uniformByName.containsKey(var1) ? (GlUniform)this.uniformByName.get(var1) : dummyUniform;
    }

    private void finalizeUniformsAndSamplers() {
        int var1 = 0;

        for (int var2 = 0; var1 < this.samplerNames.size(); var2++) {
            String var3 = (String)this.samplerNames.get(var1);
            int var4 = GLX.gl20GetUniformLocation(this.programRef, var3);
            if (var4 == -1) {
                LOGGER.warn("Shader " + this.name + "could not find sampler named " + var3 + " in the specified shader program.");
                this.samplerBinds.remove(var3);
                this.samplerNames.remove(var2);
                var2--;
            } else {
                this.samplerShaderLocs.add(var4);
            }

            var1++;
        }

        for (GlUniform var6 : this.uniformData) {
            String var7 = var6.getName();
            int var8 = GLX.gl20GetUniformLocation(this.programRef, var7);
            if (var8 == -1) {
                LOGGER.warn("Could not find uniform named " + var7 + " in the specified" + " shader program.");
            } else {
                this.uniformLocs.add(var8);
                var6.setLoc(var8);
                this.uniformByName.put(var7, var6);
            }
        }
    }

    private void addSampler(JsonElement var1) {
        JsonObject var2 = JsonHelper.asObject(var1, "sampler");
        String var3 = JsonHelper.getString(var2, "name");
        if (!JsonHelper.hasString(var2, "file")) {
            this.samplerBinds.put(var3, null);
            this.samplerNames.add(var3);
        } else {
            this.samplerNames.add(var3);
        }
    }

    public void bindSampler(String var1, Object var2) {
        if (this.samplerBinds.containsKey(var1)) {
            this.samplerBinds.remove(var1);
        }

        this.samplerBinds.put(var1, var2);
        this.markUniformsDirty();
    }

    private void addUniform(JsonElement var1) {
        JsonObject var2 = JsonHelper.asObject(var1, "uniform");
        String var3 = JsonHelper.getString(var2, "name");
        int var4 = GlUniform.getTypeIndex(JsonHelper.getString(var2, "type"));
        int var5 = JsonHelper.getInt(var2, "count");
        float[] var6 = new float[Math.max(var5, 16)];
        JsonArray var7 = JsonHelper.getArray(var2, "values");
        if (var7.size() != var5 && var7.size() > 1) {
            throw new ShaderParseException("Invalid amount of values specified (expected " + var5 + ", found " + var7.size() + ")");
        }

        int var8 = 0;

        for (JsonElement var10 : var7) {
            try {
                var6[var8] = JsonHelper.asFloat(var10, "value");
            } catch (Exception var13) {
                ShaderParseException var12 = ShaderParseException.wrap(var13);
                var12.addFaultyElement("values[" + var8 + "]");
                throw var12;
            }

            var8++;
        }

        if (var5 > 1 && var7.size() == 1) {
            while (var8 < var5) {
                var6[var8] = var6[0];
                var8++;
            }
        }

        int var14 = var5 > 1 && var5 <= 4 && var4 < 8 ? var5 - 1 : 0;
        GlUniform var15 = new GlUniform(var3, var4 + var14, var5, this);
        if (var4 <= 3) {
            var15.set((int)var6[0], (int)var6[1], (int)var6[2], (int)var6[3]);
        } else if (var4 <= 7) {
            var15.setForDataType(var6[0], var6[1], var6[2], var6[3]);
        } else {
            var15.set(var6);
        }

        this.uniformData.add(var15);
    }

    public GlShader getVsh() {
        return this.vertex;
    }

    public GlShader getFsh() {
        return this.fragment;
    }

    public int getProgramRef() {
        return this.programRef;
    }
}

