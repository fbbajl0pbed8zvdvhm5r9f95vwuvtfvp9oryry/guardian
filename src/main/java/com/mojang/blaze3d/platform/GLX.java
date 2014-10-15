package com.mojang.blaze3d.platform;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOption;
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
    public static boolean nvidia;
    public static boolean amd;
    public static int framebuffer;
    public static int renderbuffer;
    public static int colorAttachment;
    public static int depthAttachment;
    public static int completeFramebuffer;
    public static int incompleteFramebufferAttachment;
    public static int incompleteFramebufferAttachmentMiss;
    public static int incompleteFramebufferAttachmentDraw;
    public static int incompleteFramebufferAttachmentRead;
    private static int type;
    public static boolean advanced;
    private static boolean shaders;
    private static boolean arbShaderObjects;
    public static int linkStatus;
    public static int compileStatus;
    public static int vertexShader;
    public static int fragmentShader;
    private static boolean arbMultitexture;
    public static int textureUnit;
    public static int lightmapTextureUnit;
    public static int texture;
    private static boolean arbTextureEnvCombine;
    public static int combine;
    public static int interpolate;
    public static int primary;
    public static int constant;
    public static int previous;
    public static int combineRgb;
    public static int source0Rgb;
    public static int source1Rgb;
    public static int source2Rgb;
    public static int operand0Rgb;
    public static int operand1Rgb;
    public static int operand2Rgb;
    public static int combineAlpha;
    public static int source0Alpha;
    public static int source1Alpha;
    public static int source2Alpha;
    public static int operand0Alpha;
    public static int operand1Alpha;
    public static int operand2Alpha;
    private static boolean gl14Supported;
    public static boolean blendFuncSeparateSupported;
    public static boolean gl21Supported;
    public static boolean shadersSupported;
    private static String contextDescription = "";
    public static boolean vboSupported;
    public static boolean vboSupportedAmd;
    private static boolean vboShadersSupported;
    public static int arrayBuffer;
    public static int staticDraw;

    public static void createContext() {
        ContextCapabilities var0 = GLContext.getCapabilities();
        arbMultitexture = var0.GL_ARB_multitexture && !var0.OpenGL13;
        arbTextureEnvCombine = var0.GL_ARB_texture_env_combine && !var0.OpenGL13;
        if (arbMultitexture) {
            contextDescription = contextDescription + "Using ARB_multitexture.\n";
            textureUnit = 33984;
            lightmapTextureUnit = 33985;
            texture = 33986;
        } else {
            contextDescription = contextDescription + "Using GL 1.3 multitexturing.\n";
            textureUnit = 33984;
            lightmapTextureUnit = 33985;
            texture = 33986;
        }

        if (arbTextureEnvCombine) {
            contextDescription = contextDescription + "Using ARB_texture_env_combine.\n";
            combine = 34160;
            interpolate = 34165;
            primary = 34167;
            constant = 34166;
            previous = 34168;
            combineRgb = 34161;
            source0Rgb = 34176;
            source1Rgb = 34177;
            source2Rgb = 34178;
            operand0Rgb = 34192;
            operand1Rgb = 34193;
            operand2Rgb = 34194;
            combineAlpha = 34162;
            source0Alpha = 34184;
            source1Alpha = 34185;
            source2Alpha = 34186;
            operand0Alpha = 34200;
            operand1Alpha = 34201;
            operand2Alpha = 34202;
        } else {
            contextDescription = contextDescription + "Using GL 1.3 texture combiners.\n";
            combine = 34160;
            interpolate = 34165;
            primary = 34167;
            constant = 34166;
            previous = 34168;
            combineRgb = 34161;
            source0Rgb = 34176;
            source1Rgb = 34177;
            source2Rgb = 34178;
            operand0Rgb = 34192;
            operand1Rgb = 34193;
            operand2Rgb = 34194;
            combineAlpha = 34162;
            source0Alpha = 34184;
            source1Alpha = 34185;
            source2Alpha = 34186;
            operand0Alpha = 34200;
            operand1Alpha = 34201;
            operand2Alpha = 34202;
        }

        blendFuncSeparateSupported = var0.GL_EXT_blend_func_separate && !var0.OpenGL14;
        gl14Supported = var0.OpenGL14 || var0.GL_EXT_blend_func_separate;
        advanced = gl14Supported && (var0.GL_ARB_framebuffer_object || var0.GL_EXT_framebuffer_object || var0.OpenGL30);
        if (advanced) {
            contextDescription = contextDescription + "Using framebuffer objects because ";
            if (var0.OpenGL30) {
                contextDescription = contextDescription + "OpenGL 3.0 is supported and separate blending is supported.\n";
                type = 0;
                framebuffer = 36160;
                renderbuffer = 36161;
                colorAttachment = 36064;
                depthAttachment = 36096;
                completeFramebuffer = 36053;
                incompleteFramebufferAttachment = 36054;
                incompleteFramebufferAttachmentMiss = 36055;
                incompleteFramebufferAttachmentDraw = 36059;
                incompleteFramebufferAttachmentRead = 36060;
            } else if (var0.GL_ARB_framebuffer_object) {
                contextDescription = contextDescription + "ARB_framebuffer_object is supported and separate blending is supported.\n";
                type = 1;
                framebuffer = 36160;
                renderbuffer = 36161;
                colorAttachment = 36064;
                depthAttachment = 36096;
                completeFramebuffer = 36053;
                incompleteFramebufferAttachmentMiss = 36055;
                incompleteFramebufferAttachment = 36054;
                incompleteFramebufferAttachmentDraw = 36059;
                incompleteFramebufferAttachmentRead = 36060;
            } else if (var0.GL_EXT_framebuffer_object) {
                contextDescription = contextDescription + "EXT_framebuffer_object is supported.\n";
                type = 2;
                framebuffer = 36160;
                renderbuffer = 36161;
                colorAttachment = 36064;
                depthAttachment = 36096;
                completeFramebuffer = 36053;
                incompleteFramebufferAttachmentMiss = 36055;
                incompleteFramebufferAttachment = 36054;
                incompleteFramebufferAttachmentDraw = 36059;
                incompleteFramebufferAttachmentRead = 36060;
            }
        } else {
            contextDescription = contextDescription + "Not using framebuffer objects because ";
            contextDescription = contextDescription + "OpenGL 1.4 is " + (var0.OpenGL14 ? "" : "not ") + "supported, ";
            contextDescription = contextDescription + "EXT_blend_func_separate is " + (var0.GL_EXT_blend_func_separate ? "" : "not ") + "supported, ";
            contextDescription = contextDescription + "OpenGL 3.0 is " + (var0.OpenGL30 ? "" : "not ") + "supported, ";
            contextDescription = contextDescription + "ARB_framebuffer_object is " + (var0.GL_ARB_framebuffer_object ? "" : "not ") + "supported, and ";
            contextDescription = contextDescription + "EXT_framebuffer_object is " + (var0.GL_EXT_framebuffer_object ? "" : "not ") + "supported.\n";
        }

        gl21Supported = var0.OpenGL21;
        shaders = gl21Supported || var0.GL_ARB_vertex_shader && var0.GL_ARB_fragment_shader && var0.GL_ARB_shader_objects;
        contextDescription = contextDescription + "Shaders are " + (shaders ? "" : "not ") + "available because ";
        if (shaders) {
            if (var0.OpenGL21) {
                contextDescription = contextDescription + "OpenGL 2.1 is supported.\n";
                arbShaderObjects = false;
                linkStatus = 35714;
                compileStatus = 35713;
                vertexShader = 35633;
                fragmentShader = 35632;
            } else {
                contextDescription = contextDescription + "ARB_shader_objects, ARB_vertex_shader, and ARB_fragment_shader are supported.\n";
                arbShaderObjects = true;
                linkStatus = 35714;
                compileStatus = 35713;
                vertexShader = 35633;
                fragmentShader = 35632;
            }
        } else {
            contextDescription = contextDescription + "OpenGL 2.1 is " + (var0.OpenGL21 ? "" : "not ") + "supported, ";
            contextDescription = contextDescription + "ARB_shader_objects is " + (var0.GL_ARB_shader_objects ? "" : "not ") + "supported, ";
            contextDescription = contextDescription + "ARB_vertex_shader is " + (var0.GL_ARB_vertex_shader ? "" : "not ") + "supported, and ";
            contextDescription = contextDescription + "ARB_fragment_shader is " + (var0.GL_ARB_fragment_shader ? "" : "not ") + "supported.\n";
        }

        shadersSupported = advanced && shaders;
        String var1 = GL11.glGetString(7936).toLowerCase();
        nvidia = var1.contains("nvidia");
        vboShadersSupported = !var0.OpenGL15 && var0.GL_ARB_vertex_buffer_object;
        vboSupported = var0.OpenGL15 || vboShadersSupported;
        contextDescription = contextDescription + "VBOs are " + (vboSupported ? "" : "not ") + "available because ";
        if (vboSupported) {
            if (vboShadersSupported) {
                contextDescription = contextDescription + "ARB_vertex_buffer_object is supported.\n";
                staticDraw = 35044;
                arrayBuffer = 34962;
            } else {
                contextDescription = contextDescription + "OpenGL 1.5 is supported.\n";
                staticDraw = 35044;
                arrayBuffer = 34962;
            }
        }

        amd = var1.contains("ati");
        if (amd) {
            if (vboSupported) {
                vboSupportedAmd = true;
            } else {
                GameOption.RENDER_DISTANCE.method_6658(16.0F);
            }
        }
    }

    public static boolean areShadersSupported() {
        return shadersSupported;
    }

    public static String getContextDescription() {
        return contextDescription;
    }

    /**
     * Returns a parameter from a program object
     */
    public static int gl20GetProgrami(int var0, int var1) {
        return arbShaderObjects ? ARBShaderObjects.glGetObjectParameteriARB(var0, var1) : GL20.glGetProgrami(var0, var1);
    }

    /**
     * Attaches a shader object to a program object
     */
    public static void gl20GetAttachShader(int var0, int var1) {
        if (arbShaderObjects) {
            ARBShaderObjects.glAttachObjectARB(var0, var1);
        } else {
            GL20.glAttachShader(var0, var1);
        }
    }

    /**
     * Deletes a shader object
     */
    public static void gl20DeleteShader(int var0) {
        if (arbShaderObjects) {
            ARBShaderObjects.glDeleteObjectARB(var0);
        } else {
            GL20.glDeleteShader(var0);
        }
    }

    /**
     * Creates a shader object
     */
    public static int gl20CreateShader(int var0) {
        return arbShaderObjects ? ARBShaderObjects.glCreateShaderObjectARB(var0) : GL20.glCreateShader(var0);
    }

    /**
     * Replaces the source code in a shader object
     */
    public static void gl20ShaderSource(int var0, ByteBuffer var1) {
        if (arbShaderObjects) {
            ARBShaderObjects.glShaderSourceARB(var0, var1);
        } else {
            GL20.glShaderSource(var0, var1);
        }
    }

    /**
     * Compiles a shader object
     */
    public static void gl20CompileShader(int var0) {
        if (arbShaderObjects) {
            ARBShaderObjects.glCompileShaderARB(var0);
        } else {
            GL20.glCompileShader(var0);
        }
    }

    /**
     * Returns a parameter from a shader object
     */
    public static int gl20GetShaderi(int var0, int var1) {
        return arbShaderObjects ? ARBShaderObjects.glGetObjectParameteriARB(var0, var1) : GL20.glGetShaderi(var0, var1);
    }

    /**
     * Returns the information log for a shader object
     */
    public static String gl20GetShaderInfoLog(int var0, int var1) {
        return arbShaderObjects ? ARBShaderObjects.glGetInfoLogARB(var0, var1) : GL20.glGetShaderInfoLog(var0, var1);
    }

    /**
     * Returns the information log for a program object
     */
    public static String gl20GetProgramInfoLog(int var0, int var1) {
        return arbShaderObjects ? ARBShaderObjects.glGetInfoLogARB(var0, var1) : GL20.glGetProgramInfoLog(var0, var1);
    }

    /**
     * Installs a program object as part of current rendering state
     */
    public static void gl20UseProgram(int var0) {
        if (arbShaderObjects) {
            ARBShaderObjects.glUseProgramObjectARB(var0);
        } else {
            GL20.glUseProgram(var0);
        }
    }

    /**
     * Creates a program object
     */
    public static int gl20CreateProgram() {
        return arbShaderObjects ? ARBShaderObjects.glCreateProgramObjectARB() : GL20.glCreateProgram();
    }

    /**
     * Deletes a program object
     */
    public static void gl20DeleteProgram(int var0) {
        if (arbShaderObjects) {
            ARBShaderObjects.glDeleteObjectARB(var0);
        } else {
            GL20.glDeleteProgram(var0);
        }
    }

    /**
     * Links a program object
     */
    public static void gl20LinkProgram(int var0) {
        if (arbShaderObjects) {
            ARBShaderObjects.glLinkProgramARB(var0);
        } else {
            GL20.glLinkProgram(var0);
        }
    }

    /**
     * Returns the location of a uniform variable
     */
    public static int gl20GetUniformLocation(int var0, CharSequence var1) {
        return arbShaderObjects ? ARBShaderObjects.glGetUniformLocationARB(var0, var1) : GL20.glGetUniformLocation(var0, var1);
    }

    /**
     * Specifies the value of a uniform variable for the current program object
     */
    public static void gl20Uniform1(int var0, IntBuffer var1) {
        if (arbShaderObjects) {
            ARBShaderObjects.glUniform1ARB(var0, var1);
        } else {
            GL20.glUniform1(var0, var1);
        }
    }

    /**
     * Specifies the value of a uniform variable for the current program object
     */
    public static void gl20Uniform1(int var0, int var1) {
        if (arbShaderObjects) {
            ARBShaderObjects.glUniform1iARB(var0, var1);
        } else {
            GL20.glUniform1i(var0, var1);
        }
    }

    /**
     * Specifies the value of a uniform variable for the current program object
     */
    public static void gl20Uniform(int var0, FloatBuffer var1) {
        if (arbShaderObjects) {
            ARBShaderObjects.glUniform1ARB(var0, var1);
        } else {
            GL20.glUniform1(var0, var1);
        }
    }

    /**
     * Specifies the value of a uniform variable for the current program object
     */
    public static void gl20Uniform2(int var0, IntBuffer var1) {
        if (arbShaderObjects) {
            ARBShaderObjects.glUniform2ARB(var0, var1);
        } else {
            GL20.glUniform2(var0, var1);
        }
    }

    /**
     * Specifies the value of a uniform variable for the current program object
     */
    public static void gl20Uniform2(int var0, FloatBuffer var1) {
        if (arbShaderObjects) {
            ARBShaderObjects.glUniform2ARB(var0, var1);
        } else {
            GL20.glUniform2(var0, var1);
        }
    }

    /**
     * Specifies the value of a uniform variable for the current program object
     */
    public static void gl20Uniform3(int var0, IntBuffer var1) {
        if (arbShaderObjects) {
            ARBShaderObjects.glUniform3ARB(var0, var1);
        } else {
            GL20.glUniform3(var0, var1);
        }
    }

    /**
     * Specifies the value of a uniform variable for the current program object
     */
    public static void gl20Uniform3(int var0, FloatBuffer var1) {
        if (arbShaderObjects) {
            ARBShaderObjects.glUniform3ARB(var0, var1);
        } else {
            GL20.glUniform3(var0, var1);
        }
    }

    /**
     * Specifies the value of a uniform variable for the current program object
     */
    public static void gl20Uniform4(int var0, IntBuffer var1) {
        if (arbShaderObjects) {
            ARBShaderObjects.glUniform4ARB(var0, var1);
        } else {
            GL20.glUniform4(var0, var1);
        }
    }

    /**
     * Specifies the value of a uniform variable for the current program object
     */
    public static void gl20Uniform4(int var0, FloatBuffer var1) {
        if (arbShaderObjects) {
            ARBShaderObjects.glUniform4ARB(var0, var1);
        } else {
            GL20.glUniform4(var0, var1);
        }
    }

    /**
     * Specifies the value of a uniform variable for the current program object
     */
    public static void gl20UniformMatrix2(int var0, boolean var1, FloatBuffer var2) {
        if (arbShaderObjects) {
            ARBShaderObjects.glUniformMatrix2ARB(var0, var1, var2);
        } else {
            GL20.glUniformMatrix2(var0, var1, var2);
        }
    }

    /**
     * Specifies the value of a uniform variable for the current program object
     */
    public static void gl20UniformMatrix3(int var0, boolean var1, FloatBuffer var2) {
        if (arbShaderObjects) {
            ARBShaderObjects.glUniformMatrix3ARB(var0, var1, var2);
        } else {
            GL20.glUniformMatrix3(var0, var1, var2);
        }
    }

    /**
     * Specifies the value of a uniform variable for the current program object
     */
    public static void gl20UniformMatrix4(int var0, boolean var1, FloatBuffer var2) {
        if (arbShaderObjects) {
            ARBShaderObjects.glUniformMatrix4ARB(var0, var1, var2);
        } else {
            GL20.glUniformMatrix4(var0, var1, var2);
        }
    }

    /**
     * Returns the location of an attribute variable
     */
    public static int gl20GetAttribLocation(int var0, CharSequence var1) {
        return arbShaderObjects ? ARBVertexShader.glGetAttribLocationARB(var0, var1) : GL20.glGetAttribLocation(var0, var1);
    }

    /**
     * Generates buffer object names
     */
    public static int gl15GenBuffers() {
        return vboShadersSupported ? ARBVertexBufferObject.glGenBuffersARB() : GL15.glGenBuffers();
    }

    public static void gl15BindBuffer(int var0, int var1) {
        if (vboShadersSupported) {
            ARBVertexBufferObject.glBindBufferARB(var0, var1);
        } else {
            GL15.glBindBuffer(var0, var1);
        }
    }

    /**
     * Binds a named buffer object
     */
    public static void gl15BufferData(int var0, ByteBuffer var1, int var2) {
        if (vboShadersSupported) {
            ARBVertexBufferObject.glBufferDataARB(var0, var1, var2);
        } else {
            GL15.glBufferData(var0, var1, var2);
        }
    }

    /**
     * Deletes named buffer objects
     */
    public static void gl15DeleteBuffers(int var0) {
        if (vboShadersSupported) {
            ARBVertexBufferObject.glDeleteBuffersARB(var0);
        } else {
            GL15.glDeleteBuffers(var0);
        }
    }

    /**
     * Returns whether OpenGl supports Vertex Buffer Objects
     */
    public static boolean supportsVbo() {
        return vboSupported && MinecraftClient.getInstance().options.vbo;
    }

    /**
     * Binds a framebuffer to a framebuffer target
     */
    public static void advancedBindFramebuffer(int var0, int var1) {
        if (advanced) {
            switch (type) {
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

    /**
     * Binds a renderbuffer to a renderbuffer target
     */
    public static void advancedBindRenderBuffer(int var0, int var1) {
        if (advanced) {
            switch (type) {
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

    /**
     * Deletes renderbuffer objects
     */
    public static void advancedDeleteRenderBuffers(int var0) {
        if (advanced) {
            switch (type) {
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

    /**
     * Deletes framebuffer objects
     */
    public static void advancedDeleteFrameBuffers(int var0) {
        if (advanced) {
            switch (type) {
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

    /**
     * Generates framebuffer object names
     */
    public static int advancedGenFrameBuffers() {
        if (!advanced) {
            return -1;
        }

        switch (type) {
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

    /**
     * Generates renderbuffer object names
     */
    public static int advancedGenRenderBuffers() {
        if (!advanced) {
            return -1;
        }

        switch (type) {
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

    /**
     * Establishes data storage, format and dimensions of a renderbuffer object's image
     */
    public static void advancedRenderBufferStorage(int var0, int var1, int var2, int var3) {
        if (advanced) {
            switch (type) {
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

    /**
     * Attaches a renderbuffer as a logical buffer of a framebuffer object
     */
    public static void advancedFramebufferRenderbuffer(int var0, int var1, int var2, int var3) {
        if (advanced) {
            switch (type) {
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

    /**
     * Checks the completeness of a framebuffer
     */
    public static int advancedCheckFrameBufferStatus(int var0) {
        if (!advanced) {
            return -1;
        }

        switch (type) {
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

    /**
     * Attaches a level of a texture object as a logical buffer of a framebuffer object
     */
    public static void advancedFrameBufferTexture2D(int var0, int var1, int var2, int var3, int var4) {
        if (advanced) {
            switch (type) {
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

    /**
     * Allows selecting the active texture unit
     */
    public static void gl13ActiveTexture(int var0) {
        if (arbMultitexture) {
            ARBMultitexture.glActiveTextureARB(var0);
        } else {
            GL13.glActiveTexture(var0);
        }
    }

    /**
     * Allows selecting the active texture unit
     */
    public static void gl13ClientActiveTexture(int var0) {
        if (arbMultitexture) {
            ARBMultitexture.glClientActiveTextureARB(var0);
        } else {
            GL13.glClientActiveTexture(var0);
        }
    }

    /**
     * Sets the current texture coordinates
     */
    public static void gl13MultiTexCoord2f(int var0, float var1, float var2) {
        if (arbMultitexture) {
            ARBMultitexture.glMultiTexCoord2fARB(var0, var1, var2);
        } else {
            GL13.glMultiTexCoord2f(var0, var1, var2);
        }
    }

    /**
     * Specifies pixel arithmetic for RGB and alpha components separately
     */
    public static void glBlendFuncSeparate(int var0, int var1, int var2, int var3) {
        if (gl14Supported) {
            if (blendFuncSeparateSupported) {
                EXTBlendFuncSeparate.glBlendFuncSeparateEXT(var0, var1, var2, var3);
            } else {
                GL14.glBlendFuncSeparate(var0, var1, var2, var3);
            }
        } else {
            GL11.glBlendFunc(var0, var1);
        }
    }

    /**
     * Returns whether OpenGl supports  Frame Buffer Objects
     */
    public static boolean supportsFbo() {
        return advanced && MinecraftClient.getInstance().options.fbo;
    }
}

