import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.ARBFramebufferObject;
import org.lwjgl.opengl.ARBMultitexture;
import org.lwjgl.opengl.ARBShaderObjects;
import org.lwjgl.opengl.ARBVertexShader;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.EXTBlendFuncSeparate;
import org.lwjgl.opengl.EXTFramebufferObject;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLContext;

@Environment(EnvType.CLIENT)
public class cbj {
    public static boolean a;
    public static int b;
    public static int c;
    public static boolean d;
    public static int e;
    public static int f;
    public static int g;
    public static int h;
    public static int i;
    public static int j;
    public static int k;
    public static int l;
    public static int m;
    private static int w;
    public static boolean n;
    private static boolean x;
    private static boolean y;
    public static int o;
    public static int p;
    public static int q;
    public static int r;
    public static boolean s;
    public static int t;
    private static boolean z;
    private static boolean A;
    public static boolean u;
    public static boolean v;
    private static String B = "";

    public static void a() {
        ContextCapabilities var0 = GLContext.getCapabilities();
        z = var0.GL_ARB_multitexture && !var0.OpenGL13;
        if (z) {
            B = B + "Using multitexturing ARB.\n";
            b = 33984;
            c = 33985;
        } else {
            B = B + "Using GL 1.3 multitexturing.\n";
            b = 33984;
            c = 33985;
        }

        u = var0.GL_EXT_blend_func_separate && !var0.OpenGL14;
        A = var0.OpenGL14 || var0.GL_EXT_blend_func_separate;
        n = A && (var0.GL_ARB_framebuffer_object || var0.GL_EXT_framebuffer_object || var0.OpenGL30);
        if (n) {
            B = B + "Using framebuffer objects because ";
            if (var0.OpenGL30) {
                B = B + "OpenGL 3.0 is supported and separate blending is supported.\n";
                w = 0;
                e = 36160;
                f = 36161;
                g = 36064;
                h = 36096;
                i = 36053;
                j = 36054;
                k = 36055;
                l = 36059;
                m = 36060;
            } else if (var0.GL_ARB_framebuffer_object) {
                B = B + "ARB_framebuffer_object is supported and separate blending is supported.\n";
                w = 1;
                e = 36160;
                f = 36161;
                g = 36064;
                h = 36096;
                i = 36053;
                k = 36055;
                j = 36054;
                l = 36059;
                m = 36060;
            } else if (var0.GL_EXT_framebuffer_object) {
                B = B + "EXT_framebuffer_object is supported.\n";
                w = 2;
                e = 36160;
                f = 36161;
                g = 36064;
                h = 36096;
                i = 36053;
                k = 36055;
                j = 36054;
                l = 36059;
                m = 36060;
            }
        } else {
            B = B + "Not using framebuffer objects because ";
            B = B + "OpenGL 1.4 is " + (var0.OpenGL14 ? "" : "not ") + "supported, ";
            B = B + "EXT_blend_func_separate is " + (var0.GL_EXT_blend_func_separate ? "" : "not ") + "supported, ";
            B = B + "OpenGL 3.0 is " + (var0.OpenGL30 ? "" : "not ") + "supported, ";
            B = B + "ARB_framebuffer_object is " + (var0.GL_ARB_framebuffer_object ? "" : "not ") + "supported, and ";
            B = B + "EXT_framebuffer_object is " + (var0.GL_EXT_framebuffer_object ? "" : "not ") + "supported.\n";
        }

        s = var0.GL_EXT_texture_filter_anisotropic;
        t = (int)(s ? GL11.glGetFloat(34047) : 0.0F);
        B = B + "Anisotropic filtering is " + (s ? "" : "not ") + "supported";
        if (s) {
            B = B + " and maximum anisotropy is " + t + ".\n";
        } else {
            B = B + ".\n";
        }

        bcu.F.a((float)t);
        a = var0.OpenGL21;
        x = a || var0.GL_ARB_vertex_shader && var0.GL_ARB_fragment_shader && var0.GL_ARB_shader_objects;
        B = B + "Shaders are " + (x ? "" : "not ") + "available because ";
        if (x) {
            if (var0.OpenGL21) {
                B = B + "OpenGL 2.1 is supported.\n";
                y = false;
                o = 35714;
                p = 35713;
                q = 35633;
                r = 35632;
            } else {
                B = B + "ARB_shader_objects, ARB_vertex_shader, and ARB_fragment_shader are supported.\n";
                y = true;
                o = 35714;
                p = 35713;
                q = 35633;
                r = 35632;
            }
        } else {
            B = B + "OpenGL 2.1 is " + (var0.OpenGL21 ? "" : "not ") + "supported, ";
            B = B + "ARB_shader_objects is " + (var0.GL_ARB_shader_objects ? "" : "not ") + "supported, ";
            B = B + "ARB_vertex_shader is " + (var0.GL_ARB_vertex_shader ? "" : "not ") + "supported, and ";
            B = B + "ARB_fragment_shader is " + (var0.GL_ARB_fragment_shader ? "" : "not ") + "supported.\n";
        }

        v = n && x;
        d = GL11.glGetString(7936).toLowerCase().contains("nvidia");
    }

    public static boolean b() {
        return v;
    }

    public static String c() {
        return B;
    }

    public static int a(int var0, int var1) {
        return y ? ARBShaderObjects.glGetObjectParameteriARB(var0, var1) : GL20.glGetProgrami(var0, var1);
    }

    public static void b(int var0, int var1) {
        if (y) {
            ARBShaderObjects.glAttachObjectARB(var0, var1);
        } else {
            GL20.glAttachShader(var0, var1);
        }
    }

    public static void a(int var0) {
        if (y) {
            ARBShaderObjects.glDeleteObjectARB(var0);
        } else {
            GL20.glDeleteShader(var0);
        }
    }

    public static int b(int var0) {
        return y ? ARBShaderObjects.glCreateShaderObjectARB(var0) : GL20.glCreateShader(var0);
    }

    public static void a(int var0, ByteBuffer var1) {
        if (y) {
            ARBShaderObjects.glShaderSourceARB(var0, var1);
        } else {
            GL20.glShaderSource(var0, var1);
        }
    }

    public static void c(int var0) {
        if (y) {
            ARBShaderObjects.glCompileShaderARB(var0);
        } else {
            GL20.glCompileShader(var0);
        }
    }

    public static int c(int var0, int var1) {
        return y ? ARBShaderObjects.glGetObjectParameteriARB(var0, var1) : GL20.glGetShaderi(var0, var1);
    }

    public static String d(int var0, int var1) {
        return y ? ARBShaderObjects.glGetInfoLogARB(var0, var1) : GL20.glGetShaderInfoLog(var0, var1);
    }

    public static String e(int var0, int var1) {
        return y ? ARBShaderObjects.glGetInfoLogARB(var0, var1) : GL20.glGetProgramInfoLog(var0, var1);
    }

    public static void d(int var0) {
        if (y) {
            ARBShaderObjects.glUseProgramObjectARB(var0);
        } else {
            GL20.glUseProgram(var0);
        }
    }

    public static int d() {
        return y ? ARBShaderObjects.glCreateProgramObjectARB() : GL20.glCreateProgram();
    }

    public static void e(int var0) {
        if (y) {
            ARBShaderObjects.glDeleteObjectARB(var0);
        } else {
            GL20.glDeleteProgram(var0);
        }
    }

    public static void f(int var0) {
        if (y) {
            ARBShaderObjects.glLinkProgramARB(var0);
        } else {
            GL20.glLinkProgram(var0);
        }
    }

    public static int a(int var0, CharSequence var1) {
        return y ? ARBShaderObjects.glGetUniformLocationARB(var0, var1) : GL20.glGetUniformLocation(var0, var1);
    }

    public static void a(int var0, IntBuffer var1) {
        if (y) {
            ARBShaderObjects.glUniform1ARB(var0, var1);
        } else {
            GL20.glUniform1(var0, var1);
        }
    }

    public static void f(int var0, int var1) {
        if (y) {
            ARBShaderObjects.glUniform1iARB(var0, var1);
        } else {
            GL20.glUniform1i(var0, var1);
        }
    }

    public static void a(int var0, FloatBuffer var1) {
        if (y) {
            ARBShaderObjects.glUniform1ARB(var0, var1);
        } else {
            GL20.glUniform1(var0, var1);
        }
    }

    public static void b(int var0, IntBuffer var1) {
        if (y) {
            ARBShaderObjects.glUniform2ARB(var0, var1);
        } else {
            GL20.glUniform2(var0, var1);
        }
    }

    public static void b(int var0, FloatBuffer var1) {
        if (y) {
            ARBShaderObjects.glUniform2ARB(var0, var1);
        } else {
            GL20.glUniform2(var0, var1);
        }
    }

    public static void c(int var0, IntBuffer var1) {
        if (y) {
            ARBShaderObjects.glUniform3ARB(var0, var1);
        } else {
            GL20.glUniform3(var0, var1);
        }
    }

    public static void c(int var0, FloatBuffer var1) {
        if (y) {
            ARBShaderObjects.glUniform3ARB(var0, var1);
        } else {
            GL20.glUniform3(var0, var1);
        }
    }

    public static void d(int var0, IntBuffer var1) {
        if (y) {
            ARBShaderObjects.glUniform4ARB(var0, var1);
        } else {
            GL20.glUniform4(var0, var1);
        }
    }

    public static void d(int var0, FloatBuffer var1) {
        if (y) {
            ARBShaderObjects.glUniform4ARB(var0, var1);
        } else {
            GL20.glUniform4(var0, var1);
        }
    }

    public static void a(int var0, boolean var1, FloatBuffer var2) {
        if (y) {
            ARBShaderObjects.glUniformMatrix2ARB(var0, var1, var2);
        } else {
            GL20.glUniformMatrix2(var0, var1, var2);
        }
    }

    public static void b(int var0, boolean var1, FloatBuffer var2) {
        if (y) {
            ARBShaderObjects.glUniformMatrix3ARB(var0, var1, var2);
        } else {
            GL20.glUniformMatrix3(var0, var1, var2);
        }
    }

    public static void c(int var0, boolean var1, FloatBuffer var2) {
        if (y) {
            ARBShaderObjects.glUniformMatrix4ARB(var0, var1, var2);
        } else {
            GL20.glUniformMatrix4(var0, var1, var2);
        }
    }

    public static int b(int var0, CharSequence var1) {
        return y ? ARBVertexShader.glGetAttribLocationARB(var0, var1) : GL20.glGetAttribLocation(var0, var1);
    }

    public static void g(int var0, int var1) {
        if (n) {
            switch (w) {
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

    public static void h(int var0, int var1) {
        if (n) {
            switch (w) {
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

    public static void g(int var0) {
        if (n) {
            switch (w) {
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

    public static void h(int var0) {
        if (n) {
            switch (w) {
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

    public static int e() {
        if (!n) {
            return -1;
        }

        switch (w) {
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

    public static int f() {
        if (!n) {
            return -1;
        }

        switch (w) {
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

    public static void a(int var0, int var1, int var2, int var3) {
        if (n) {
            switch (w) {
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

    public static void b(int var0, int var1, int var2, int var3) {
        if (n) {
            switch (w) {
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

    public static int i(int var0) {
        if (!n) {
            return -1;
        }

        switch (w) {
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

    public static void a(int var0, int var1, int var2, int var3, int var4) {
        if (n) {
            switch (w) {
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

    public static void j(int var0) {
        if (z) {
            ARBMultitexture.glActiveTextureARB(var0);
        } else {
            GL13.glActiveTexture(var0);
        }
    }

    public static void k(int var0) {
        if (z) {
            ARBMultitexture.glClientActiveTextureARB(var0);
        } else {
            GL13.glClientActiveTexture(var0);
        }
    }

    public static void a(int var0, float var1, float var2) {
        if (z) {
            ARBMultitexture.glMultiTexCoord2fARB(var0, var1, var2);
        } else {
            GL13.glMultiTexCoord2f(var0, var1, var2);
        }
    }

    public static void c(int var0, int var1, int var2, int var3) {
        if (A) {
            if (u) {
                EXTBlendFuncSeparate.glBlendFuncSeparateEXT(var0, var1, var2, var3);
            } else {
                GL14.glBlendFuncSeparate(var0, var1, var2, var3);
            }
        } else {
            GL11.glBlendFunc(var0, var1);
        }
    }

    public static boolean g() {
        return n && bby.B().u.g;
    }
}

