package net.minecraft.client.render.platform;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.Utils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.Sys;
import org.lwjgl.opengl.ARBFramebufferObject;
import org.lwjgl.opengl.ARBMultitexture;
import org.lwjgl.opengl.ARBShaderObjects;
import org.lwjgl.opengl.ARBVertexBufferObject;
import org.lwjgl.opengl.ARBVertexShader;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.EXTBlendFuncSeparate;
import org.lwjgl.opengl.EXTFramebufferObject;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLContext;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;

@Environment(EnvType.CLIENT)
public class GLX {
    private static final Logger LOGGER = LogManager.getLogger();
    public static boolean isNvidia;
    public static boolean isAmd;
    public static int GL_FRAMEBUFFER;
    public static int GL_RENDERBUFFER;
    public static int GL_COLOR_ATTACHMENT0;
    public static int GL_DEPTH_ATTACHMENT;
    public static int GL_FRAMEBUFFER_COMPLETE;
    public static int GL_FRAMEBUFFER_INCOMPLETE_ATTACHMENT;
    public static int GL_FRAMEBUFFER_INCOMPLETE_MISSING_ATTACHMENT;
    public static int GL_FRAMEBUFFER_INCOMPLETE_DRAW_BUFFER;
    public static int GL_FRAMEBUFFER_INCOMPLETE_READ_BUFFER;
    private static GLX.FboMode fboMode;
    public static boolean useFramebufferObjects;
    private static boolean hasShaders;
    private static boolean useShaderArb;
    public static int GL_LINK_STATUS;
    public static int GL_COMPILE_STATUS;
    public static int GL_VERTEX_SHADER;
    public static int GL_FRAGMENT_SHADER;
    private static boolean useMultitextureArb;
    public static int GL_TEXTURE0;
    public static int GL_TEXTURE1;
    public static int GL_TEXTURE2;
    private static boolean useTextureEnvCombineArb;
    public static int GL_COMBINE;
    public static int GL_INTERPOLATE;
    public static int GL_PRIMARY_COLOR;
    public static int GL_CONSTANT;
    public static int GL_PREVIOUS;
    public static int GL_COMBINE_RGB;
    public static int GL_SOURCE0_RGB;
    public static int GL_SOURCE1_RGB;
    public static int GL_SOURCE2_RGB;
    public static int GL_OPERAND0_RGB;
    public static int GL_OPERAND1_RGB;
    public static int GL_OPERAND2_RGB;
    public static int GL_COMBINE_ALPHA;
    public static int GL_SOURCE0_ALPHA;
    public static int GL_SOURCE1_ALPHA;
    public static int GL_SOURCE2_ALPHA;
    public static int GL_OPERAND0_ALPHA;
    public static int GL_OPERAND1_ALPHA;
    public static int GL_OPERAND2_ALPHA;
    private static boolean separateBlend;
    public static boolean useSeparateBlendExt;
    public static boolean openGl21;
    public static boolean usePostProcess;
    private static String glCapsInfo = "";
    private static String cpuInfo;
    public static boolean useVbos;
    public static boolean useVbosAmd;
    private static boolean useVboArb;
    public static int GL_ARRAY_BUFFER;
    public static int GL_STATIC_DRAW;

    public static void init() {
        ContextCapabilities contextCapabilities = GLContext.getCapabilities();
        useMultitextureArb = contextCapabilities.GL_ARB_multitexture && !contextCapabilities.OpenGL13;
        useTextureEnvCombineArb = contextCapabilities.GL_ARB_texture_env_combine && !contextCapabilities.OpenGL13;
        if (useMultitextureArb) {
            glCapsInfo = glCapsInfo + "Using ARB_multitexture.\n";
            GL_TEXTURE0 = 33984;
            GL_TEXTURE1 = 33985;
            GL_TEXTURE2 = 33986;
        } else {
            glCapsInfo = glCapsInfo + "Using GL 1.3 multitexturing.\n";
            GL_TEXTURE0 = 33984;
            GL_TEXTURE1 = 33985;
            GL_TEXTURE2 = 33986;
        }

        if (useTextureEnvCombineArb) {
            glCapsInfo = glCapsInfo + "Using ARB_texture_env_combine.\n";
            GL_COMBINE = 34160;
            GL_INTERPOLATE = 34165;
            GL_PRIMARY_COLOR = 34167;
            GL_CONSTANT = 34166;
            GL_PREVIOUS = 34168;
            GL_COMBINE_RGB = 34161;
            GL_SOURCE0_RGB = 34176;
            GL_SOURCE1_RGB = 34177;
            GL_SOURCE2_RGB = 34178;
            GL_OPERAND0_RGB = 34192;
            GL_OPERAND1_RGB = 34193;
            GL_OPERAND2_RGB = 34194;
            GL_COMBINE_ALPHA = 34162;
            GL_SOURCE0_ALPHA = 34184;
            GL_SOURCE1_ALPHA = 34185;
            GL_SOURCE2_ALPHA = 34186;
            GL_OPERAND0_ALPHA = 34200;
            GL_OPERAND1_ALPHA = 34201;
            GL_OPERAND2_ALPHA = 34202;
        } else {
            glCapsInfo = glCapsInfo + "Using GL 1.3 texture combiners.\n";
            GL_COMBINE = 34160;
            GL_INTERPOLATE = 34165;
            GL_PRIMARY_COLOR = 34167;
            GL_CONSTANT = 34166;
            GL_PREVIOUS = 34168;
            GL_COMBINE_RGB = 34161;
            GL_SOURCE0_RGB = 34176;
            GL_SOURCE1_RGB = 34177;
            GL_SOURCE2_RGB = 34178;
            GL_OPERAND0_RGB = 34192;
            GL_OPERAND1_RGB = 34193;
            GL_OPERAND2_RGB = 34194;
            GL_COMBINE_ALPHA = 34162;
            GL_SOURCE0_ALPHA = 34184;
            GL_SOURCE1_ALPHA = 34185;
            GL_SOURCE2_ALPHA = 34186;
            GL_OPERAND0_ALPHA = 34200;
            GL_OPERAND1_ALPHA = 34201;
            GL_OPERAND2_ALPHA = 34202;
        }

        useSeparateBlendExt = contextCapabilities.GL_EXT_blend_func_separate && !contextCapabilities.OpenGL14;
        separateBlend = contextCapabilities.OpenGL14 || contextCapabilities.GL_EXT_blend_func_separate;
        useFramebufferObjects = separateBlend
            && (contextCapabilities.GL_ARB_framebuffer_object || contextCapabilities.GL_EXT_framebuffer_object || contextCapabilities.OpenGL30);
        if (useFramebufferObjects) {
            glCapsInfo = glCapsInfo + "Using framebuffer objects because ";
            if (contextCapabilities.OpenGL30) {
                glCapsInfo = glCapsInfo + "OpenGL 3.0 is supported and separate blending is supported.\n";
                fboMode = GLX.FboMode.BASE;
                GL_FRAMEBUFFER = 36160;
                GL_RENDERBUFFER = 36161;
                GL_COLOR_ATTACHMENT0 = 36064;
                GL_DEPTH_ATTACHMENT = 36096;
                GL_FRAMEBUFFER_COMPLETE = 36053;
                GL_FRAMEBUFFER_INCOMPLETE_ATTACHMENT = 36054;
                GL_FRAMEBUFFER_INCOMPLETE_MISSING_ATTACHMENT = 36055;
                GL_FRAMEBUFFER_INCOMPLETE_DRAW_BUFFER = 36059;
                GL_FRAMEBUFFER_INCOMPLETE_READ_BUFFER = 36060;
            } else if (contextCapabilities.GL_ARB_framebuffer_object) {
                glCapsInfo = glCapsInfo + "ARB_framebuffer_object is supported and separate blending is supported.\n";
                fboMode = GLX.FboMode.ARB;
                GL_FRAMEBUFFER = 36160;
                GL_RENDERBUFFER = 36161;
                GL_COLOR_ATTACHMENT0 = 36064;
                GL_DEPTH_ATTACHMENT = 36096;
                GL_FRAMEBUFFER_COMPLETE = 36053;
                GL_FRAMEBUFFER_INCOMPLETE_MISSING_ATTACHMENT = 36055;
                GL_FRAMEBUFFER_INCOMPLETE_ATTACHMENT = 36054;
                GL_FRAMEBUFFER_INCOMPLETE_DRAW_BUFFER = 36059;
                GL_FRAMEBUFFER_INCOMPLETE_READ_BUFFER = 36060;
            } else if (contextCapabilities.GL_EXT_framebuffer_object) {
                glCapsInfo = glCapsInfo + "EXT_framebuffer_object is supported.\n";
                fboMode = GLX.FboMode.EXT;
                GL_FRAMEBUFFER = 36160;
                GL_RENDERBUFFER = 36161;
                GL_COLOR_ATTACHMENT0 = 36064;
                GL_DEPTH_ATTACHMENT = 36096;
                GL_FRAMEBUFFER_COMPLETE = 36053;
                GL_FRAMEBUFFER_INCOMPLETE_MISSING_ATTACHMENT = 36055;
                GL_FRAMEBUFFER_INCOMPLETE_ATTACHMENT = 36054;
                GL_FRAMEBUFFER_INCOMPLETE_DRAW_BUFFER = 36059;
                GL_FRAMEBUFFER_INCOMPLETE_READ_BUFFER = 36060;
            }
        } else {
            glCapsInfo = glCapsInfo + "Not using framebuffer objects because ";
            glCapsInfo = glCapsInfo + "OpenGL 1.4 is " + (contextCapabilities.OpenGL14 ? "" : "not ") + "supported, ";
            glCapsInfo = glCapsInfo + "EXT_blend_func_separate is " + (contextCapabilities.GL_EXT_blend_func_separate ? "" : "not ") + "supported, ";
            glCapsInfo = glCapsInfo + "OpenGL 3.0 is " + (contextCapabilities.OpenGL30 ? "" : "not ") + "supported, ";
            glCapsInfo = glCapsInfo + "ARB_framebuffer_object is " + (contextCapabilities.GL_ARB_framebuffer_object ? "" : "not ") + "supported, and ";
            glCapsInfo = glCapsInfo + "EXT_framebuffer_object is " + (contextCapabilities.GL_EXT_framebuffer_object ? "" : "not ") + "supported.\n";
        }

        openGl21 = contextCapabilities.OpenGL21;
        hasShaders = openGl21
            || contextCapabilities.GL_ARB_vertex_shader && contextCapabilities.GL_ARB_fragment_shader && contextCapabilities.GL_ARB_shader_objects;
        glCapsInfo = glCapsInfo + "Shaders are " + (hasShaders ? "" : "not ") + "available because ";
        if (hasShaders) {
            if (contextCapabilities.OpenGL21) {
                glCapsInfo = glCapsInfo + "OpenGL 2.1 is supported.\n";
                useShaderArb = false;
                GL_LINK_STATUS = 35714;
                GL_COMPILE_STATUS = 35713;
                GL_VERTEX_SHADER = 35633;
                GL_FRAGMENT_SHADER = 35632;
            } else {
                glCapsInfo = glCapsInfo + "ARB_shader_objects, ARB_vertex_shader, and ARB_fragment_shader are supported.\n";
                useShaderArb = true;
                GL_LINK_STATUS = 35714;
                GL_COMPILE_STATUS = 35713;
                GL_VERTEX_SHADER = 35633;
                GL_FRAGMENT_SHADER = 35632;
            }
        } else {
            glCapsInfo = glCapsInfo + "OpenGL 2.1 is " + (contextCapabilities.OpenGL21 ? "" : "not ") + "supported, ";
            glCapsInfo = glCapsInfo + "ARB_shader_objects is " + (contextCapabilities.GL_ARB_shader_objects ? "" : "not ") + "supported, ";
            glCapsInfo = glCapsInfo + "ARB_vertex_shader is " + (contextCapabilities.GL_ARB_vertex_shader ? "" : "not ") + "supported, and ";
            glCapsInfo = glCapsInfo + "ARB_fragment_shader is " + (contextCapabilities.GL_ARB_fragment_shader ? "" : "not ") + "supported.\n";
        }

        usePostProcess = useFramebufferObjects && hasShaders;
        String string = GL11.glGetString(7936).toLowerCase(Locale.ROOT);
        isNvidia = string.contains("nvidia");
        useVboArb = !contextCapabilities.OpenGL15 && contextCapabilities.GL_ARB_vertex_buffer_object;
        useVbos = contextCapabilities.OpenGL15 || useVboArb;
        glCapsInfo = glCapsInfo + "VBOs are " + (useVbos ? "" : "not ") + "available because ";
        if (useVbos) {
            if (useVboArb) {
                glCapsInfo = glCapsInfo + "ARB_vertex_buffer_object is supported.\n";
                GL_STATIC_DRAW = 35044;
                GL_ARRAY_BUFFER = 34962;
            } else {
                glCapsInfo = glCapsInfo + "OpenGL 1.5 is supported.\n";
                GL_STATIC_DRAW = 35044;
                GL_ARRAY_BUFFER = 34962;
            }
        }

        isAmd = string.contains("ati");
        if (isAmd) {
            if (useVbos) {
                useVbosAmd = true;
            } else {
                GameOptions.Option.RENDER_DISTANCE.setMax(16.0F);
            }
        }

        try {
            CentralProcessor centralProcessor = new SystemInfo().getHardware().getProcessor();
            cpuInfo = String.format("%dx %s", centralProcessor.getPhysicalProcessorCount(), centralProcessor).replaceAll("\\s+", " ");
        } catch (Throwable var3) {
        }
    }

    public static boolean isNextGen() {
        return usePostProcess;
    }

    public static String getGlCapsInfo() {
        return glCapsInfo;
    }

    public static int getProgram(int i, int j) {
        return useShaderArb ? ARBShaderObjects.glGetObjectParameteriARB(i, j) : GL20.glGetProgrami(i, j);
    }

    public static void attachShader(int i, int j) {
        if (useShaderArb) {
            ARBShaderObjects.glAttachObjectARB(i, j);
        } else {
            GL20.glAttachShader(i, j);
        }
    }

    public static void deleteShader(int i) {
        if (useShaderArb) {
            ARBShaderObjects.glDeleteObjectARB(i);
        } else {
            GL20.glDeleteShader(i);
        }
    }

    public static int createShader(int i) {
        return useShaderArb ? ARBShaderObjects.glCreateShaderObjectARB(i) : GL20.glCreateShader(i);
    }

    public static void shaderSource(int i, ByteBuffer byteBuffer) {
        if (useShaderArb) {
            ARBShaderObjects.glShaderSourceARB(i, byteBuffer);
        } else {
            GL20.glShaderSource(i, byteBuffer);
        }
    }

    public static void compileShader(int i) {
        if (useShaderArb) {
            ARBShaderObjects.glCompileShaderARB(i);
        } else {
            GL20.glCompileShader(i);
        }
    }

    public static int getShader(int i, int j) {
        return useShaderArb ? ARBShaderObjects.glGetObjectParameteriARB(i, j) : GL20.glGetShaderi(i, j);
    }

    public static String getShaderInfoLog(int i, int j) {
        return useShaderArb ? ARBShaderObjects.glGetInfoLogARB(i, j) : GL20.glGetShaderInfoLog(i, j);
    }

    public static String getProgramInfoLog(int i, int j) {
        return useShaderArb ? ARBShaderObjects.glGetInfoLogARB(i, j) : GL20.glGetProgramInfoLog(i, j);
    }

    public static void useProgram(int i) {
        if (useShaderArb) {
            ARBShaderObjects.glUseProgramObjectARB(i);
        } else {
            GL20.glUseProgram(i);
        }
    }

    public static int createProgram() {
        return useShaderArb ? ARBShaderObjects.glCreateProgramObjectARB() : GL20.glCreateProgram();
    }

    public static void deleteProgram(int i) {
        if (useShaderArb) {
            ARBShaderObjects.glDeleteObjectARB(i);
        } else {
            GL20.glDeleteProgram(i);
        }
    }

    public static void linkProgram(int i) {
        if (useShaderArb) {
            ARBShaderObjects.glLinkProgramARB(i);
        } else {
            GL20.glLinkProgram(i);
        }
    }

    public static int getUniformLocation(int i, CharSequence charSequence) {
        return useShaderArb ? ARBShaderObjects.glGetUniformLocationARB(i, charSequence) : GL20.glGetUniformLocation(i, charSequence);
    }

    public static void uniform1(int i, IntBuffer intBuffer) {
        if (useShaderArb) {
            ARBShaderObjects.glUniform1ARB(i, intBuffer);
        } else {
            GL20.glUniform1(i, intBuffer);
        }
    }

    public static void uniform1i(int i, int j) {
        if (useShaderArb) {
            ARBShaderObjects.glUniform1iARB(i, j);
        } else {
            GL20.glUniform1i(i, j);
        }
    }

    public static void uniform1(int i, FloatBuffer floatBuffer) {
        if (useShaderArb) {
            ARBShaderObjects.glUniform1ARB(i, floatBuffer);
        } else {
            GL20.glUniform1(i, floatBuffer);
        }
    }

    public static void uniform2(int i, IntBuffer intBuffer) {
        if (useShaderArb) {
            ARBShaderObjects.glUniform2ARB(i, intBuffer);
        } else {
            GL20.glUniform2(i, intBuffer);
        }
    }

    public static void uniform2(int i, FloatBuffer floatBuffer) {
        if (useShaderArb) {
            ARBShaderObjects.glUniform2ARB(i, floatBuffer);
        } else {
            GL20.glUniform2(i, floatBuffer);
        }
    }

    public static void uniform3(int i, IntBuffer intBuffer) {
        if (useShaderArb) {
            ARBShaderObjects.glUniform3ARB(i, intBuffer);
        } else {
            GL20.glUniform3(i, intBuffer);
        }
    }

    public static void uniform3(int i, FloatBuffer floatBuffer) {
        if (useShaderArb) {
            ARBShaderObjects.glUniform3ARB(i, floatBuffer);
        } else {
            GL20.glUniform3(i, floatBuffer);
        }
    }

    public static void uniform4(int i, IntBuffer intBuffer) {
        if (useShaderArb) {
            ARBShaderObjects.glUniform4ARB(i, intBuffer);
        } else {
            GL20.glUniform4(i, intBuffer);
        }
    }

    public static void uniform4(int i, FloatBuffer floatBuffer) {
        if (useShaderArb) {
            ARBShaderObjects.glUniform4ARB(i, floatBuffer);
        } else {
            GL20.glUniform4(i, floatBuffer);
        }
    }

    public static void uniformMatrix2(int i, boolean bl, FloatBuffer floatBuffer) {
        if (useShaderArb) {
            ARBShaderObjects.glUniformMatrix2ARB(i, bl, floatBuffer);
        } else {
            GL20.glUniformMatrix2(i, bl, floatBuffer);
        }
    }

    public static void uniformMatrix3(int i, boolean bl, FloatBuffer floatBuffer) {
        if (useShaderArb) {
            ARBShaderObjects.glUniformMatrix3ARB(i, bl, floatBuffer);
        } else {
            GL20.glUniformMatrix3(i, bl, floatBuffer);
        }
    }

    public static void uniformMatrix4(int i, boolean bl, FloatBuffer floatBuffer) {
        if (useShaderArb) {
            ARBShaderObjects.glUniformMatrix4ARB(i, bl, floatBuffer);
        } else {
            GL20.glUniformMatrix4(i, bl, floatBuffer);
        }
    }

    public static int getAttribLocation(int i, CharSequence charSequence) {
        return useShaderArb ? ARBVertexShader.glGetAttribLocationARB(i, charSequence) : GL20.glGetAttribLocation(i, charSequence);
    }

    public static int genBuffers() {
        return useVboArb ? ARBVertexBufferObject.glGenBuffersARB() : GL15.glGenBuffers();
    }

    public static void bindBuffer(int i, int j) {
        if (useVboArb) {
            ARBVertexBufferObject.glBindBufferARB(i, j);
        } else {
            GL15.glBindBuffer(i, j);
        }
    }

    public static void bufferData(int i, ByteBuffer byteBuffer, int j) {
        if (useVboArb) {
            ARBVertexBufferObject.glBufferDataARB(i, byteBuffer, j);
        } else {
            GL15.glBufferData(i, byteBuffer, j);
        }
    }

    public static void deleteBuffers(int i) {
        if (useVboArb) {
            ARBVertexBufferObject.glDeleteBuffersARB(i);
        } else {
            GL15.glDeleteBuffers(i);
        }
    }

    public static boolean useVbo() {
        return useVbos && Minecraft.getInstance().options.useVbo;
    }

    public static void bindFramebuffer(int i, int j) {
        if (useFramebufferObjects) {
            switch (fboMode) {
                case BASE:
                    GL30.glBindFramebuffer(i, j);
                    break;
                case ARB:
                    ARBFramebufferObject.glBindFramebuffer(i, j);
                    break;
                case EXT:
                    EXTFramebufferObject.glBindFramebufferEXT(i, j);
            }
        }
    }

    public static void bindRenderbuffer(int i, int j) {
        if (useFramebufferObjects) {
            switch (fboMode) {
                case BASE:
                    GL30.glBindRenderbuffer(i, j);
                    break;
                case ARB:
                    ARBFramebufferObject.glBindRenderbuffer(i, j);
                    break;
                case EXT:
                    EXTFramebufferObject.glBindRenderbufferEXT(i, j);
            }
        }
    }

    public static void deleteRenderbuffers(int i) {
        if (useFramebufferObjects) {
            switch (fboMode) {
                case BASE:
                    GL30.glDeleteRenderbuffers(i);
                    break;
                case ARB:
                    ARBFramebufferObject.glDeleteRenderbuffers(i);
                    break;
                case EXT:
                    EXTFramebufferObject.glDeleteRenderbuffersEXT(i);
            }
        }
    }

    public static void deleteFramebuffers(int i) {
        if (useFramebufferObjects) {
            switch (fboMode) {
                case BASE:
                    GL30.glDeleteFramebuffers(i);
                    break;
                case ARB:
                    ARBFramebufferObject.glDeleteFramebuffers(i);
                    break;
                case EXT:
                    EXTFramebufferObject.glDeleteFramebuffersEXT(i);
            }
        }
    }

    public static int genFramebuffers() {
        if (!useFramebufferObjects) {
            return -1;
        }

        switch (fboMode) {
            case BASE:
                return GL30.glGenFramebuffers();
            case ARB:
                return ARBFramebufferObject.glGenFramebuffers();
            case EXT:
                return EXTFramebufferObject.glGenFramebuffersEXT();
            default:
                return -1;
        }
    }

    public static int genRenderbuffers() {
        if (!useFramebufferObjects) {
            return -1;
        }

        switch (fboMode) {
            case BASE:
                return GL30.glGenRenderbuffers();
            case ARB:
                return ARBFramebufferObject.glGenRenderbuffers();
            case EXT:
                return EXTFramebufferObject.glGenRenderbuffersEXT();
            default:
                return -1;
        }
    }

    public static void renderbufferStorage(int i, int j, int k, int l) {
        if (useFramebufferObjects) {
            switch (fboMode) {
                case BASE:
                    GL30.glRenderbufferStorage(i, j, k, l);
                    break;
                case ARB:
                    ARBFramebufferObject.glRenderbufferStorage(i, j, k, l);
                    break;
                case EXT:
                    EXTFramebufferObject.glRenderbufferStorageEXT(i, j, k, l);
            }
        }
    }

    public static void framebufferRenderbuffer(int i, int j, int k, int l) {
        if (useFramebufferObjects) {
            switch (fboMode) {
                case BASE:
                    GL30.glFramebufferRenderbuffer(i, j, k, l);
                    break;
                case ARB:
                    ARBFramebufferObject.glFramebufferRenderbuffer(i, j, k, l);
                    break;
                case EXT:
                    EXTFramebufferObject.glFramebufferRenderbufferEXT(i, j, k, l);
            }
        }
    }

    public static int checkFramebufferStatus(int i) {
        if (!useFramebufferObjects) {
            return -1;
        }

        switch (fboMode) {
            case BASE:
                return GL30.glCheckFramebufferStatus(i);
            case ARB:
                return ARBFramebufferObject.glCheckFramebufferStatus(i);
            case EXT:
                return EXTFramebufferObject.glCheckFramebufferStatusEXT(i);
            default:
                return -1;
        }
    }

    public static void framebufferTexture2D(int i, int j, int k, int l, int m) {
        if (useFramebufferObjects) {
            switch (fboMode) {
                case BASE:
                    GL30.glFramebufferTexture2D(i, j, k, l, m);
                    break;
                case ARB:
                    ARBFramebufferObject.glFramebufferTexture2D(i, j, k, l, m);
                    break;
                case EXT:
                    EXTFramebufferObject.glFramebufferTexture2DEXT(i, j, k, l, m);
            }
        }
    }

    public static void activeTexture(int i) {
        if (useMultitextureArb) {
            ARBMultitexture.glActiveTextureARB(i);
        } else {
            GL13.glActiveTexture(i);
        }
    }

    public static void clientActiveTexture(int i) {
        if (useMultitextureArb) {
            ARBMultitexture.glClientActiveTextureARB(i);
        } else {
            GL13.glClientActiveTexture(i);
        }
    }

    public static void multiTexCoord2f(int i, float f, float g) {
        if (useMultitextureArb) {
            ARBMultitexture.glMultiTexCoord2fARB(i, f, g);
        } else {
            GL13.glMultiTexCoord2f(i, f, g);
        }
    }

    public static void blendFuncSeparate(int i, int j, int k, int l) {
        if (separateBlend) {
            if (useSeparateBlendExt) {
                EXTBlendFuncSeparate.glBlendFuncSeparateEXT(i, j, k, l);
            } else {
                GL14.glBlendFuncSeparate(i, j, k, l);
            }
        } else {
            GL11.glBlendFunc(i, j);
        }
    }

    public static boolean useFbo() {
        return useFramebufferObjects && Minecraft.getInstance().options.fboEnable;
    }

    public static String getCpuInfo() {
        return cpuInfo == null ? "<unknown>" : cpuInfo;
    }

    public static void renderCrosshair(int i) {
        GlStateManager.disableTexture();
        GlStateManager.depthMask(false);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        GL11.glLineWidth(4.0F);
        bufferBuilder.begin(1, DefaultVertexFormat.POSITION_COLOR);
        bufferBuilder.vertex(0.0, 0.0, 0.0).color(0, 0, 0, 255).nextVertex();
        bufferBuilder.vertex(i, 0.0, 0.0).color(0, 0, 0, 255).nextVertex();
        bufferBuilder.vertex(0.0, 0.0, 0.0).color(0, 0, 0, 255).nextVertex();
        bufferBuilder.vertex(0.0, i, 0.0).color(0, 0, 0, 255).nextVertex();
        bufferBuilder.vertex(0.0, 0.0, 0.0).color(0, 0, 0, 255).nextVertex();
        bufferBuilder.vertex(0.0, 0.0, i).color(0, 0, 0, 255).nextVertex();
        tesselator.end();
        GL11.glLineWidth(2.0F);
        bufferBuilder.begin(1, DefaultVertexFormat.POSITION_COLOR);
        bufferBuilder.vertex(0.0, 0.0, 0.0).color(255, 0, 0, 255).nextVertex();
        bufferBuilder.vertex(i, 0.0, 0.0).color(255, 0, 0, 255).nextVertex();
        bufferBuilder.vertex(0.0, 0.0, 0.0).color(0, 255, 0, 255).nextVertex();
        bufferBuilder.vertex(0.0, i, 0.0).color(0, 255, 0, 255).nextVertex();
        bufferBuilder.vertex(0.0, 0.0, 0.0).color(127, 127, 255, 255).nextVertex();
        bufferBuilder.vertex(0.0, 0.0, i).color(127, 127, 255, 255).nextVertex();
        tesselator.end();
        GL11.glLineWidth(1.0F);
        GlStateManager.depthMask(true);
        GlStateManager.enableTexture();
    }

    public static void openFolder(File file) {
        String string = file.getAbsolutePath();
        if (Utils.getOS() == Utils.OS.MACOS) {
            try {
                LOGGER.info(string);
                Runtime.getRuntime().exec(new String[]{"/usr/bin/open", string});
                return;
            } catch (IOException iOException) {
                LOGGER.error("Couldn't open file", iOException);
            }
        } else if (Utils.getOS() == Utils.OS.WINDOWS) {
            String string2 = String.format("cmd.exe /C start \"Open file\" \"%s\"", string);

            try {
                Runtime.getRuntime().exec(string2);
                return;
            } catch (IOException iOException2) {
                LOGGER.error("Couldn't open file", iOException2);
            }
        }

        boolean bl = false;

        try {
            Class<?> class_ = Class.forName("java.awt.Desktop");
            Object object = class_.getMethod("getDesktop").invoke(null);
            class_.getMethod("browse", URI.class).invoke(object, file.toURI());
        } catch (Throwable throwable) {
            LOGGER.error("Couldn't open link", throwable);
            bl = true;
        }

        if (bl) {
            LOGGER.info("Opening via system class!");
            Sys.openURL("file://" + string);
        }
    }

    @Environment(EnvType.CLIENT)
    enum FboMode {
        BASE,
        ARB,
        EXT;
    }
}

