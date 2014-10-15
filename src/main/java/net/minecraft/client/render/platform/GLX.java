package net.minecraft.client.render.platform;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.options.GameOptions__Option;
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

@Environment(EnvType.CLIENT)
public class GLX {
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
    private static int fboMode;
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
    public static boolean useVbos;
    public static boolean useVbosAmd;
    private static boolean useVboArb;
    public static int GL_ARRAY_BUFFER;
    public static int GL_STATIC_DRAW;

    public static void init() {
        ContextCapabilities var0 = GLContext.getCapabilities();
        useMultitextureArb = var0.GL_ARB_multitexture && !var0.OpenGL13;
        useTextureEnvCombineArb = var0.GL_ARB_texture_env_combine && !var0.OpenGL13;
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

        useSeparateBlendExt = var0.GL_EXT_blend_func_separate && !var0.OpenGL14;
        separateBlend = var0.OpenGL14 || var0.GL_EXT_blend_func_separate;
        useFramebufferObjects = separateBlend && (var0.GL_ARB_framebuffer_object || var0.GL_EXT_framebuffer_object || var0.OpenGL30);
        if (useFramebufferObjects) {
            glCapsInfo = glCapsInfo + "Using framebuffer objects because ";
            if (var0.OpenGL30) {
                glCapsInfo = glCapsInfo + "OpenGL 3.0 is supported and separate blending is supported.\n";
                fboMode = 0;
                GL_FRAMEBUFFER = 36160;
                GL_RENDERBUFFER = 36161;
                GL_COLOR_ATTACHMENT0 = 36064;
                GL_DEPTH_ATTACHMENT = 36096;
                GL_FRAMEBUFFER_COMPLETE = 36053;
                GL_FRAMEBUFFER_INCOMPLETE_ATTACHMENT = 36054;
                GL_FRAMEBUFFER_INCOMPLETE_MISSING_ATTACHMENT = 36055;
                GL_FRAMEBUFFER_INCOMPLETE_DRAW_BUFFER = 36059;
                GL_FRAMEBUFFER_INCOMPLETE_READ_BUFFER = 36060;
            } else if (var0.GL_ARB_framebuffer_object) {
                glCapsInfo = glCapsInfo + "ARB_framebuffer_object is supported and separate blending is supported.\n";
                fboMode = 1;
                GL_FRAMEBUFFER = 36160;
                GL_RENDERBUFFER = 36161;
                GL_COLOR_ATTACHMENT0 = 36064;
                GL_DEPTH_ATTACHMENT = 36096;
                GL_FRAMEBUFFER_COMPLETE = 36053;
                GL_FRAMEBUFFER_INCOMPLETE_MISSING_ATTACHMENT = 36055;
                GL_FRAMEBUFFER_INCOMPLETE_ATTACHMENT = 36054;
                GL_FRAMEBUFFER_INCOMPLETE_DRAW_BUFFER = 36059;
                GL_FRAMEBUFFER_INCOMPLETE_READ_BUFFER = 36060;
            } else if (var0.GL_EXT_framebuffer_object) {
                glCapsInfo = glCapsInfo + "EXT_framebuffer_object is supported.\n";
                fboMode = 2;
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
            glCapsInfo = glCapsInfo + "OpenGL 1.4 is " + (var0.OpenGL14 ? "" : "not ") + "supported, ";
            glCapsInfo = glCapsInfo + "EXT_blend_func_separate is " + (var0.GL_EXT_blend_func_separate ? "" : "not ") + "supported, ";
            glCapsInfo = glCapsInfo + "OpenGL 3.0 is " + (var0.OpenGL30 ? "" : "not ") + "supported, ";
            glCapsInfo = glCapsInfo + "ARB_framebuffer_object is " + (var0.GL_ARB_framebuffer_object ? "" : "not ") + "supported, and ";
            glCapsInfo = glCapsInfo + "EXT_framebuffer_object is " + (var0.GL_EXT_framebuffer_object ? "" : "not ") + "supported.\n";
        }

        openGl21 = var0.OpenGL21;
        hasShaders = openGl21 || var0.GL_ARB_vertex_shader && var0.GL_ARB_fragment_shader && var0.GL_ARB_shader_objects;
        glCapsInfo = glCapsInfo + "Shaders are " + (hasShaders ? "" : "not ") + "available because ";
        if (hasShaders) {
            if (var0.OpenGL21) {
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
            glCapsInfo = glCapsInfo + "OpenGL 2.1 is " + (var0.OpenGL21 ? "" : "not ") + "supported, ";
            glCapsInfo = glCapsInfo + "ARB_shader_objects is " + (var0.GL_ARB_shader_objects ? "" : "not ") + "supported, ";
            glCapsInfo = glCapsInfo + "ARB_vertex_shader is " + (var0.GL_ARB_vertex_shader ? "" : "not ") + "supported, and ";
            glCapsInfo = glCapsInfo + "ARB_fragment_shader is " + (var0.GL_ARB_fragment_shader ? "" : "not ") + "supported.\n";
        }

        usePostProcess = useFramebufferObjects && hasShaders;
        String var1 = GL11.glGetString(7936).toLowerCase();
        isNvidia = var1.contains("nvidia");
        useVboArb = !var0.OpenGL15 && var0.GL_ARB_vertex_buffer_object;
        useVbos = var0.OpenGL15 || useVboArb;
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

        isAmd = var1.contains("ati");
        if (isAmd) {
            if (useVbos) {
                useVbosAmd = true;
            } else {
                GameOptions__Option.RENDER_DISTANCE.setMax(16.0F);
            }
        }
    }

    public static boolean isNextGen() {
        return usePostProcess;
    }

    public static String getGlCapsInfo() {
        return glCapsInfo;
    }

    public static int getProgram(int var0, int var1) {
        return useShaderArb ? ARBShaderObjects.glGetObjectParameteriARB(var0, var1) : GL20.glGetProgrami(var0, var1);
    }

    public static void attachShader(int var0, int var1) {
        if (useShaderArb) {
            ARBShaderObjects.glAttachObjectARB(var0, var1);
        } else {
            GL20.glAttachShader(var0, var1);
        }
    }

    public static void deleteShader(int var0) {
        if (useShaderArb) {
            ARBShaderObjects.glDeleteObjectARB(var0);
        } else {
            GL20.glDeleteShader(var0);
        }
    }

    public static int createShader(int var0) {
        return useShaderArb ? ARBShaderObjects.glCreateShaderObjectARB(var0) : GL20.glCreateShader(var0);
    }

    public static void shaderSource(int var0, ByteBuffer var1) {
        if (useShaderArb) {
            ARBShaderObjects.glShaderSourceARB(var0, var1);
        } else {
            GL20.glShaderSource(var0, var1);
        }
    }

    public static void compileShader(int var0) {
        if (useShaderArb) {
            ARBShaderObjects.glCompileShaderARB(var0);
        } else {
            GL20.glCompileShader(var0);
        }
    }

    public static int getShader(int var0, int var1) {
        return useShaderArb ? ARBShaderObjects.glGetObjectParameteriARB(var0, var1) : GL20.glGetShaderi(var0, var1);
    }

    public static String getShaderInfoLog(int var0, int var1) {
        return useShaderArb ? ARBShaderObjects.glGetInfoLogARB(var0, var1) : GL20.glGetShaderInfoLog(var0, var1);
    }

    public static String getProgramInfoLog(int var0, int var1) {
        return useShaderArb ? ARBShaderObjects.glGetInfoLogARB(var0, var1) : GL20.glGetProgramInfoLog(var0, var1);
    }

    public static void useProgram(int var0) {
        if (useShaderArb) {
            ARBShaderObjects.glUseProgramObjectARB(var0);
        } else {
            GL20.glUseProgram(var0);
        }
    }

    public static int createProgram() {
        return useShaderArb ? ARBShaderObjects.glCreateProgramObjectARB() : GL20.glCreateProgram();
    }

    public static void deleteProgram(int var0) {
        if (useShaderArb) {
            ARBShaderObjects.glDeleteObjectARB(var0);
        } else {
            GL20.glDeleteProgram(var0);
        }
    }

    public static void linkProgram(int var0) {
        if (useShaderArb) {
            ARBShaderObjects.glLinkProgramARB(var0);
        } else {
            GL20.glLinkProgram(var0);
        }
    }

    public static int getUniformLocation(int var0, CharSequence var1) {
        return useShaderArb ? ARBShaderObjects.glGetUniformLocationARB(var0, var1) : GL20.glGetUniformLocation(var0, var1);
    }

    public static void uniform1(int var0, IntBuffer var1) {
        if (useShaderArb) {
            ARBShaderObjects.glUniform1ARB(var0, var1);
        } else {
            GL20.glUniform1(var0, var1);
        }
    }

    public static void uniform1i(int var0, int var1) {
        if (useShaderArb) {
            ARBShaderObjects.glUniform1iARB(var0, var1);
        } else {
            GL20.glUniform1i(var0, var1);
        }
    }

    public static void uniform1(int var0, FloatBuffer var1) {
        if (useShaderArb) {
            ARBShaderObjects.glUniform1ARB(var0, var1);
        } else {
            GL20.glUniform1(var0, var1);
        }
    }

    public static void uniform2(int var0, IntBuffer var1) {
        if (useShaderArb) {
            ARBShaderObjects.glUniform2ARB(var0, var1);
        } else {
            GL20.glUniform2(var0, var1);
        }
    }

    public static void uniform2(int var0, FloatBuffer var1) {
        if (useShaderArb) {
            ARBShaderObjects.glUniform2ARB(var0, var1);
        } else {
            GL20.glUniform2(var0, var1);
        }
    }

    public static void uniform3(int var0, IntBuffer var1) {
        if (useShaderArb) {
            ARBShaderObjects.glUniform3ARB(var0, var1);
        } else {
            GL20.glUniform3(var0, var1);
        }
    }

    public static void uniform3(int var0, FloatBuffer var1) {
        if (useShaderArb) {
            ARBShaderObjects.glUniform3ARB(var0, var1);
        } else {
            GL20.glUniform3(var0, var1);
        }
    }

    public static void uniform4(int var0, IntBuffer var1) {
        if (useShaderArb) {
            ARBShaderObjects.glUniform4ARB(var0, var1);
        } else {
            GL20.glUniform4(var0, var1);
        }
    }

    public static void uniform4(int var0, FloatBuffer var1) {
        if (useShaderArb) {
            ARBShaderObjects.glUniform4ARB(var0, var1);
        } else {
            GL20.glUniform4(var0, var1);
        }
    }

    public static void uniformMatrix2(int var0, boolean var1, FloatBuffer var2) {
        if (useShaderArb) {
            ARBShaderObjects.glUniformMatrix2ARB(var0, var1, var2);
        } else {
            GL20.glUniformMatrix2(var0, var1, var2);
        }
    }

    public static void uniformMatrix3(int var0, boolean var1, FloatBuffer var2) {
        if (useShaderArb) {
            ARBShaderObjects.glUniformMatrix3ARB(var0, var1, var2);
        } else {
            GL20.glUniformMatrix3(var0, var1, var2);
        }
    }

    public static void uniformMatrix4(int var0, boolean var1, FloatBuffer var2) {
        if (useShaderArb) {
            ARBShaderObjects.glUniformMatrix4ARB(var0, var1, var2);
        } else {
            GL20.glUniformMatrix4(var0, var1, var2);
        }
    }

    public static int getAttribLocation(int var0, CharSequence var1) {
        return useShaderArb ? ARBVertexShader.glGetAttribLocationARB(var0, var1) : GL20.glGetAttribLocation(var0, var1);
    }

    public static int genBuffers() {
        return useVboArb ? ARBVertexBufferObject.glGenBuffersARB() : GL15.glGenBuffers();
    }

    public static void bindBuffer(int var0, int var1) {
        if (useVboArb) {
            ARBVertexBufferObject.glBindBufferARB(var0, var1);
        } else {
            GL15.glBindBuffer(var0, var1);
        }
    }

    public static void bufferData(int var0, ByteBuffer var1, int var2) {
        if (useVboArb) {
            ARBVertexBufferObject.glBufferDataARB(var0, var1, var2);
        } else {
            GL15.glBufferData(var0, var1, var2);
        }
    }

    public static void deleteBuffers(int var0) {
        if (useVboArb) {
            ARBVertexBufferObject.glDeleteBuffersARB(var0);
        } else {
            GL15.glDeleteBuffers(var0);
        }
    }

    public static boolean useVbo() {
        return useVbos && Minecraft.getInstance().options.useVbo;
    }

    public static void bindFramebuffer(int var0, int var1) {
        if (useFramebufferObjects) {
            switch (fboMode) {
                case 0:
                    GL30.glBindFramebuffer(var0, var1);
                    break;
                case 1:
                    ARBFramebufferObject.glBindFramebuffer(var0, var1);
                    break;
                case 2:
                    EXTFramebufferObject.glBindFramebufferEXT(var0, var1);
            }
        }
    }

    public static void bindRenderbuffer(int var0, int var1) {
        if (useFramebufferObjects) {
            switch (fboMode) {
                case 0:
                    GL30.glBindRenderbuffer(var0, var1);
                    break;
                case 1:
                    ARBFramebufferObject.glBindRenderbuffer(var0, var1);
                    break;
                case 2:
                    EXTFramebufferObject.glBindRenderbufferEXT(var0, var1);
            }
        }
    }

    public static void deleteRenderbuffers(int var0) {
        if (useFramebufferObjects) {
            switch (fboMode) {
                case 0:
                    GL30.glDeleteRenderbuffers(var0);
                    break;
                case 1:
                    ARBFramebufferObject.glDeleteRenderbuffers(var0);
                    break;
                case 2:
                    EXTFramebufferObject.glDeleteRenderbuffersEXT(var0);
            }
        }
    }

    public static void deleteFramebuffers(int var0) {
        if (useFramebufferObjects) {
            switch (fboMode) {
                case 0:
                    GL30.glDeleteFramebuffers(var0);
                    break;
                case 1:
                    ARBFramebufferObject.glDeleteFramebuffers(var0);
                    break;
                case 2:
                    EXTFramebufferObject.glDeleteFramebuffersEXT(var0);
            }
        }
    }

    public static int genFramebuffers() {
        if (!useFramebufferObjects) {
            return -1;
        }

        switch (fboMode) {
            case 0:
                return GL30.glGenFramebuffers();
            case 1:
                return ARBFramebufferObject.glGenFramebuffers();
            case 2:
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
            case 0:
                return GL30.glGenRenderbuffers();
            case 1:
                return ARBFramebufferObject.glGenRenderbuffers();
            case 2:
                return EXTFramebufferObject.glGenRenderbuffersEXT();
            default:
                return -1;
        }
    }

    public static void renderbufferStorage(int var0, int var1, int var2, int var3) {
        if (useFramebufferObjects) {
            switch (fboMode) {
                case 0:
                    GL30.glRenderbufferStorage(var0, var1, var2, var3);
                    break;
                case 1:
                    ARBFramebufferObject.glRenderbufferStorage(var0, var1, var2, var3);
                    break;
                case 2:
                    EXTFramebufferObject.glRenderbufferStorageEXT(var0, var1, var2, var3);
            }
        }
    }

    public static void framebufferRenderbuffer(int var0, int var1, int var2, int var3) {
        if (useFramebufferObjects) {
            switch (fboMode) {
                case 0:
                    GL30.glFramebufferRenderbuffer(var0, var1, var2, var3);
                    break;
                case 1:
                    ARBFramebufferObject.glFramebufferRenderbuffer(var0, var1, var2, var3);
                    break;
                case 2:
                    EXTFramebufferObject.glFramebufferRenderbufferEXT(var0, var1, var2, var3);
            }
        }
    }

    public static int checkFramebufferStatus(int var0) {
        if (!useFramebufferObjects) {
            return -1;
        }

        switch (fboMode) {
            case 0:
                return GL30.glCheckFramebufferStatus(var0);
            case 1:
                return ARBFramebufferObject.glCheckFramebufferStatus(var0);
            case 2:
                return EXTFramebufferObject.glCheckFramebufferStatusEXT(var0);
            default:
                return -1;
        }
    }

    public static void framebufferTexture2D(int var0, int var1, int var2, int var3, int var4) {
        if (useFramebufferObjects) {
            switch (fboMode) {
                case 0:
                    GL30.glFramebufferTexture2D(var0, var1, var2, var3, var4);
                    break;
                case 1:
                    ARBFramebufferObject.glFramebufferTexture2D(var0, var1, var2, var3, var4);
                    break;
                case 2:
                    EXTFramebufferObject.glFramebufferTexture2DEXT(var0, var1, var2, var3, var4);
            }
        }
    }

    public static void activeTexture(int var0) {
        if (useMultitextureArb) {
            ARBMultitexture.glActiveTextureARB(var0);
        } else {
            GL13.glActiveTexture(var0);
        }
    }

    public static void clientActiveTexture(int var0) {
        if (useMultitextureArb) {
            ARBMultitexture.glClientActiveTextureARB(var0);
        } else {
            GL13.glClientActiveTexture(var0);
        }
    }

    public static void multiTexCoord2f(int var0, float var1, float var2) {
        if (useMultitextureArb) {
            ARBMultitexture.glMultiTexCoord2fARB(var0, var1, var2);
        } else {
            GL13.glMultiTexCoord2f(var0, var1, var2);
        }
    }

    public static void blendFuncSeparate(int var0, int var1, int var2, int var3) {
        if (separateBlend) {
            if (useSeparateBlendExt) {
                EXTBlendFuncSeparate.glBlendFuncSeparateEXT(var0, var1, var2, var3);
            } else {
                GL14.glBlendFuncSeparate(var0, var1, var2, var3);
            }
        } else {
            GL11.glBlendFunc(var0, var1);
        }
    }

    public static boolean useFbo() {
        return useFramebufferObjects && Minecraft.getInstance().options.fboEnable;
    }
}

