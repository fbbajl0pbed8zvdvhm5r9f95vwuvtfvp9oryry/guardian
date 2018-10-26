package net.minecraft.client.renderer.system;

import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.render.platform.Window;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.snooper.Snooper;
import net.minecraft.util.Utils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.Version;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.glfw.GLFWErrorCallbackI;
import org.lwjgl.glfw.GLFWVidMode;
import org.lwjgl.opengl.ARBFramebufferObject;
import org.lwjgl.opengl.ARBMultitexture;
import org.lwjgl.opengl.ARBShaderObjects;
import org.lwjgl.opengl.ARBVertexBufferObject;
import org.lwjgl.opengl.ARBVertexShader;
import org.lwjgl.opengl.EXTBlendFuncSeparate;
import org.lwjgl.opengl.EXTFramebufferObject;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLCapabilities;
import oshi.SystemInfo;
import oshi.hardware.Processor;

@Environment(EnvType.CLIENT)
public class GLX {
    private static final Logger LOGGER = LogManager.getLogger();
    public static boolean isNvidia;
    public static boolean isAmd;
    public static int GL_FRAMEBUFFER;
    public static int GL_RENDERBUFFER;
    public static int GL_COLOR_ATTACHMENT0;
    public static int GL_COLOR_ATTACHMENT;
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
    public static boolean f_18973486;
    private static boolean useVboArb;
    public static int GL_ARRAY_BUFFER;
    public static int GL_STATIC_DRAW;
    private static final Map<Integer, String> f_20141605 = Utils.make(Maps.newHashMap(), hashMap -> {
        hashMap.put(0, "No error");
        hashMap.put(1280, "Enum parameter is invalid for this function");
        hashMap.put(1281, "Parameter is invalid for this function");
        hashMap.put(1282, "Current state is invalid for this function");
        hashMap.put(1283, "Stack overflow");
        hashMap.put(1284, "Stack underflow");
        hashMap.put(1285, "Out of memory");
        hashMap.put(1286, "Operation on incomplete framebuffer");
        hashMap.put(1286, "Operation on incomplete framebuffer");
    });

    public static void populateSnooper(Snooper snooper) {
        snooper.putFixed("opengl_version", GlStateManager.getString(7938));
        snooper.putFixed("opengl_vendor", GlStateManager.getString(7936));
        GLCapabilities gLCapabilities = GL.getCapabilities();
        snooper.putFixed("gl_caps[ARB_arrays_of_arrays]", gLCapabilities.GL_ARB_arrays_of_arrays);
        snooper.putFixed("gl_caps[ARB_base_instance]", gLCapabilities.GL_ARB_base_instance);
        snooper.putFixed("gl_caps[ARB_blend_func_extended]", gLCapabilities.GL_ARB_blend_func_extended);
        snooper.putFixed("gl_caps[ARB_clear_buffer_object]", gLCapabilities.GL_ARB_clear_buffer_object);
        snooper.putFixed("gl_caps[ARB_color_buffer_float]", gLCapabilities.GL_ARB_color_buffer_float);
        snooper.putFixed("gl_caps[ARB_compatibility]", gLCapabilities.GL_ARB_compatibility);
        snooper.putFixed("gl_caps[ARB_compressed_texture_pixel_storage]", gLCapabilities.GL_ARB_compressed_texture_pixel_storage);
        snooper.putFixed("gl_caps[ARB_compute_shader]", gLCapabilities.GL_ARB_compute_shader);
        snooper.putFixed("gl_caps[ARB_copy_buffer]", gLCapabilities.GL_ARB_copy_buffer);
        snooper.putFixed("gl_caps[ARB_copy_image]", gLCapabilities.GL_ARB_copy_image);
        snooper.putFixed("gl_caps[ARB_depth_buffer_float]", gLCapabilities.GL_ARB_depth_buffer_float);
        snooper.putFixed("gl_caps[ARB_compute_shader]", gLCapabilities.GL_ARB_compute_shader);
        snooper.putFixed("gl_caps[ARB_copy_buffer]", gLCapabilities.GL_ARB_copy_buffer);
        snooper.putFixed("gl_caps[ARB_copy_image]", gLCapabilities.GL_ARB_copy_image);
        snooper.putFixed("gl_caps[ARB_depth_buffer_float]", gLCapabilities.GL_ARB_depth_buffer_float);
        snooper.putFixed("gl_caps[ARB_depth_clamp]", gLCapabilities.GL_ARB_depth_clamp);
        snooper.putFixed("gl_caps[ARB_depth_texture]", gLCapabilities.GL_ARB_depth_texture);
        snooper.putFixed("gl_caps[ARB_draw_buffers]", gLCapabilities.GL_ARB_draw_buffers);
        snooper.putFixed("gl_caps[ARB_draw_buffers_blend]", gLCapabilities.GL_ARB_draw_buffers_blend);
        snooper.putFixed("gl_caps[ARB_draw_elements_base_vertex]", gLCapabilities.GL_ARB_draw_elements_base_vertex);
        snooper.putFixed("gl_caps[ARB_draw_indirect]", gLCapabilities.GL_ARB_draw_indirect);
        snooper.putFixed("gl_caps[ARB_draw_instanced]", gLCapabilities.GL_ARB_draw_instanced);
        snooper.putFixed("gl_caps[ARB_explicit_attrib_location]", gLCapabilities.GL_ARB_explicit_attrib_location);
        snooper.putFixed("gl_caps[ARB_explicit_uniform_location]", gLCapabilities.GL_ARB_explicit_uniform_location);
        snooper.putFixed("gl_caps[ARB_fragment_layer_viewport]", gLCapabilities.GL_ARB_fragment_layer_viewport);
        snooper.putFixed("gl_caps[ARB_fragment_program]", gLCapabilities.GL_ARB_fragment_program);
        snooper.putFixed("gl_caps[ARB_fragment_shader]", gLCapabilities.GL_ARB_fragment_shader);
        snooper.putFixed("gl_caps[ARB_fragment_program_shadow]", gLCapabilities.GL_ARB_fragment_program_shadow);
        snooper.putFixed("gl_caps[ARB_framebuffer_object]", gLCapabilities.GL_ARB_framebuffer_object);
        snooper.putFixed("gl_caps[ARB_framebuffer_sRGB]", gLCapabilities.GL_ARB_framebuffer_sRGB);
        snooper.putFixed("gl_caps[ARB_geometry_shader4]", gLCapabilities.GL_ARB_geometry_shader4);
        snooper.putFixed("gl_caps[ARB_gpu_shader5]", gLCapabilities.GL_ARB_gpu_shader5);
        snooper.putFixed("gl_caps[ARB_half_float_pixel]", gLCapabilities.GL_ARB_half_float_pixel);
        snooper.putFixed("gl_caps[ARB_half_float_vertex]", gLCapabilities.GL_ARB_half_float_vertex);
        snooper.putFixed("gl_caps[ARB_instanced_arrays]", gLCapabilities.GL_ARB_instanced_arrays);
        snooper.putFixed("gl_caps[ARB_map_buffer_alignment]", gLCapabilities.GL_ARB_map_buffer_alignment);
        snooper.putFixed("gl_caps[ARB_map_buffer_range]", gLCapabilities.GL_ARB_map_buffer_range);
        snooper.putFixed("gl_caps[ARB_multisample]", gLCapabilities.GL_ARB_multisample);
        snooper.putFixed("gl_caps[ARB_multitexture]", gLCapabilities.GL_ARB_multitexture);
        snooper.putFixed("gl_caps[ARB_occlusion_query2]", gLCapabilities.GL_ARB_occlusion_query2);
        snooper.putFixed("gl_caps[ARB_pixel_buffer_object]", gLCapabilities.GL_ARB_pixel_buffer_object);
        snooper.putFixed("gl_caps[ARB_seamless_cube_map]", gLCapabilities.GL_ARB_seamless_cube_map);
        snooper.putFixed("gl_caps[ARB_shader_objects]", gLCapabilities.GL_ARB_shader_objects);
        snooper.putFixed("gl_caps[ARB_shader_stencil_export]", gLCapabilities.GL_ARB_shader_stencil_export);
        snooper.putFixed("gl_caps[ARB_shader_texture_lod]", gLCapabilities.GL_ARB_shader_texture_lod);
        snooper.putFixed("gl_caps[ARB_shadow]", gLCapabilities.GL_ARB_shadow);
        snooper.putFixed("gl_caps[ARB_shadow_ambient]", gLCapabilities.GL_ARB_shadow_ambient);
        snooper.putFixed("gl_caps[ARB_stencil_texturing]", gLCapabilities.GL_ARB_stencil_texturing);
        snooper.putFixed("gl_caps[ARB_sync]", gLCapabilities.GL_ARB_sync);
        snooper.putFixed("gl_caps[ARB_tessellation_shader]", gLCapabilities.GL_ARB_tessellation_shader);
        snooper.putFixed("gl_caps[ARB_texture_border_clamp]", gLCapabilities.GL_ARB_texture_border_clamp);
        snooper.putFixed("gl_caps[ARB_texture_buffer_object]", gLCapabilities.GL_ARB_texture_buffer_object);
        snooper.putFixed("gl_caps[ARB_texture_cube_map]", gLCapabilities.GL_ARB_texture_cube_map);
        snooper.putFixed("gl_caps[ARB_texture_cube_map_array]", gLCapabilities.GL_ARB_texture_cube_map_array);
        snooper.putFixed("gl_caps[ARB_texture_non_power_of_two]", gLCapabilities.GL_ARB_texture_non_power_of_two);
        snooper.putFixed("gl_caps[ARB_uniform_buffer_object]", gLCapabilities.GL_ARB_uniform_buffer_object);
        snooper.putFixed("gl_caps[ARB_vertex_blend]", gLCapabilities.GL_ARB_vertex_blend);
        snooper.putFixed("gl_caps[ARB_vertex_buffer_object]", gLCapabilities.GL_ARB_vertex_buffer_object);
        snooper.putFixed("gl_caps[ARB_vertex_program]", gLCapabilities.GL_ARB_vertex_program);
        snooper.putFixed("gl_caps[ARB_vertex_shader]", gLCapabilities.GL_ARB_vertex_shader);
        snooper.putFixed("gl_caps[EXT_bindable_uniform]", gLCapabilities.GL_EXT_bindable_uniform);
        snooper.putFixed("gl_caps[EXT_blend_equation_separate]", gLCapabilities.GL_EXT_blend_equation_separate);
        snooper.putFixed("gl_caps[EXT_blend_func_separate]", gLCapabilities.GL_EXT_blend_func_separate);
        snooper.putFixed("gl_caps[EXT_blend_minmax]", gLCapabilities.GL_EXT_blend_minmax);
        snooper.putFixed("gl_caps[EXT_blend_subtract]", gLCapabilities.GL_EXT_blend_subtract);
        snooper.putFixed("gl_caps[EXT_draw_instanced]", gLCapabilities.GL_EXT_draw_instanced);
        snooper.putFixed("gl_caps[EXT_framebuffer_multisample]", gLCapabilities.GL_EXT_framebuffer_multisample);
        snooper.putFixed("gl_caps[EXT_framebuffer_object]", gLCapabilities.GL_EXT_framebuffer_object);
        snooper.putFixed("gl_caps[EXT_framebuffer_sRGB]", gLCapabilities.GL_EXT_framebuffer_sRGB);
        snooper.putFixed("gl_caps[EXT_geometry_shader4]", gLCapabilities.GL_EXT_geometry_shader4);
        snooper.putFixed("gl_caps[EXT_gpu_program_parameters]", gLCapabilities.GL_EXT_gpu_program_parameters);
        snooper.putFixed("gl_caps[EXT_gpu_shader4]", gLCapabilities.GL_EXT_gpu_shader4);
        snooper.putFixed("gl_caps[EXT_packed_depth_stencil]", gLCapabilities.GL_EXT_packed_depth_stencil);
        snooper.putFixed("gl_caps[EXT_separate_shader_objects]", gLCapabilities.GL_EXT_separate_shader_objects);
        snooper.putFixed("gl_caps[EXT_shader_image_load_store]", gLCapabilities.GL_EXT_shader_image_load_store);
        snooper.putFixed("gl_caps[EXT_shadow_funcs]", gLCapabilities.GL_EXT_shadow_funcs);
        snooper.putFixed("gl_caps[EXT_shared_texture_palette]", gLCapabilities.GL_EXT_shared_texture_palette);
        snooper.putFixed("gl_caps[EXT_stencil_clear_tag]", gLCapabilities.GL_EXT_stencil_clear_tag);
        snooper.putFixed("gl_caps[EXT_stencil_two_side]", gLCapabilities.GL_EXT_stencil_two_side);
        snooper.putFixed("gl_caps[EXT_stencil_wrap]", gLCapabilities.GL_EXT_stencil_wrap);
        snooper.putFixed("gl_caps[EXT_texture_array]", gLCapabilities.GL_EXT_texture_array);
        snooper.putFixed("gl_caps[EXT_texture_buffer_object]", gLCapabilities.GL_EXT_texture_buffer_object);
        snooper.putFixed("gl_caps[EXT_texture_integer]", gLCapabilities.GL_EXT_texture_integer);
        snooper.putFixed("gl_caps[EXT_texture_sRGB]", gLCapabilities.GL_EXT_texture_sRGB);
        snooper.putFixed("gl_caps[ARB_vertex_shader]", gLCapabilities.GL_ARB_vertex_shader);
        snooper.putFixed("gl_caps[gl_max_vertex_uniforms]", GlStateManager.m_25647647(35658));
        GlStateManager.m_07769953();
        snooper.putFixed("gl_caps[gl_max_fragment_uniforms]", GlStateManager.m_25647647(35657));
        GlStateManager.m_07769953();
        snooper.putFixed("gl_caps[gl_max_vertex_attribs]", GlStateManager.m_25647647(34921));
        GlStateManager.m_07769953();
        snooper.putFixed("gl_caps[gl_max_vertex_texture_image_units]", GlStateManager.m_25647647(35660));
        GlStateManager.m_07769953();
        snooper.putFixed("gl_caps[gl_max_texture_image_units]", GlStateManager.m_25647647(34930));
        GlStateManager.m_07769953();
        snooper.putFixed("gl_caps[gl_max_array_texture_layers]", GlStateManager.m_25647647(35071));
        GlStateManager.m_07769953();
    }

    public static String m_99396081() {
        return GLFW.glfwGetCurrentContext() == 0L
            ? "NO CONTEXT"
            : GlStateManager.getString(7937) + " GL version " + GlStateManager.getString(7938) + ", " + GlStateManager.getString(7936);
    }

    public static int m_10340337(Window window) {
        long l = GLFW.glfwGetWindowMonitor(window.getWindow());
        if (l == 0L) {
            l = GLFW.glfwGetPrimaryMonitor();
        }

        GLFWVidMode gLFWVidMode = l == 0L ? null : GLFW.glfwGetVideoMode(l);
        return gLFWVidMode == null ? 0 : gLFWVidMode.refreshRate();
    }

    public static String m_89035436() {
        return Version.getVersion();
    }

    public static void m_05664291() {
        Window.checkGlfwError((integer, stringx) -> {
            throw new IllegalStateException(String.format("GLFW error before init: [0x%X]%s", integer, stringx));
        });
        List<String> list = Lists.newArrayList();
        GLFWErrorCallback gLFWErrorCallback = GLFW.glfwSetErrorCallback((i, l) -> list.add(String.format("GLFW error during init: [0x%X]%s", i, l)));
        if (!GLFW.glfwInit()) {
            throw new IllegalStateException("Failed to initialize GLFW, errors: " + Joiner.on(",").join(list));
        }

        Utils.time = () -> (long)(GLFW.glfwGetTime() * 1.0E9);

        for (String string : list) {
            LOGGER.error("GLFW error collected during initialization: {}", string);
        }

        m_95383413(gLFWErrorCallback);
    }

    public static void m_95383413(GLFWErrorCallbackI gLFWErrorCallbackI) {
        GLFW.glfwSetErrorCallback(gLFWErrorCallbackI).free();
    }

    public static boolean m_66630548(Window window) {
        return GLFW.glfwWindowShouldClose(window.getWindow());
    }

    public static void m_02537969() {
        GLFW.glfwPollEvents();
    }

    public static String m_72438454() {
        return GlStateManager.getString(7938);
    }

    public static String m_79901666() {
        return GlStateManager.getString(7937);
    }

    public static String m_54460475() {
        return GlStateManager.getString(7936);
    }

    public static void m_07228859() {
        if (GL.getCapabilities().GL_NV_fog_distance) {
            GlStateManager.fog(34138, 34139);
        }
    }

    public static boolean m_91529298() {
        return GL.getCapabilities().OpenGL20;
    }

    public static void m_46206767(Runnable runnable) {
        GL11.glPushAttrib(270336);

        try {
            runnable.run();
        } finally {
            GL11.glPopAttrib();
        }
    }

    public static void init() {
        GLCapabilities gLCapabilities = GL.getCapabilities();
        useMultitextureArb = gLCapabilities.GL_ARB_multitexture && !gLCapabilities.OpenGL13;
        useTextureEnvCombineArb = gLCapabilities.GL_ARB_texture_env_combine && !gLCapabilities.OpenGL13;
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

        useSeparateBlendExt = gLCapabilities.GL_EXT_blend_func_separate && !gLCapabilities.OpenGL14;
        separateBlend = gLCapabilities.OpenGL14 || gLCapabilities.GL_EXT_blend_func_separate;
        useFramebufferObjects = separateBlend
            && (gLCapabilities.GL_ARB_framebuffer_object || gLCapabilities.GL_EXT_framebuffer_object || gLCapabilities.OpenGL30);
        if (useFramebufferObjects) {
            glCapsInfo = glCapsInfo + "Using framebuffer objects because ";
            if (gLCapabilities.OpenGL30) {
                glCapsInfo = glCapsInfo + "OpenGL 3.0 is supported and separate blending is supported.\n";
                fboMode = GLX.FboMode.BASE;
                GL_FRAMEBUFFER = 36160;
                GL_RENDERBUFFER = 36161;
                GL_COLOR_ATTACHMENT0 = 36064;
                GL_COLOR_ATTACHMENT = 36096;
                GL_FRAMEBUFFER_COMPLETE = 36053;
                GL_FRAMEBUFFER_INCOMPLETE_ATTACHMENT = 36054;
                GL_FRAMEBUFFER_INCOMPLETE_MISSING_ATTACHMENT = 36055;
                GL_FRAMEBUFFER_INCOMPLETE_DRAW_BUFFER = 36059;
                GL_FRAMEBUFFER_INCOMPLETE_READ_BUFFER = 36060;
            } else if (gLCapabilities.GL_ARB_framebuffer_object) {
                glCapsInfo = glCapsInfo + "ARB_framebuffer_object is supported and separate blending is supported.\n";
                fboMode = GLX.FboMode.ARB;
                GL_FRAMEBUFFER = 36160;
                GL_RENDERBUFFER = 36161;
                GL_COLOR_ATTACHMENT0 = 36064;
                GL_COLOR_ATTACHMENT = 36096;
                GL_FRAMEBUFFER_COMPLETE = 36053;
                GL_FRAMEBUFFER_INCOMPLETE_MISSING_ATTACHMENT = 36055;
                GL_FRAMEBUFFER_INCOMPLETE_ATTACHMENT = 36054;
                GL_FRAMEBUFFER_INCOMPLETE_DRAW_BUFFER = 36059;
                GL_FRAMEBUFFER_INCOMPLETE_READ_BUFFER = 36060;
            } else if (gLCapabilities.GL_EXT_framebuffer_object) {
                glCapsInfo = glCapsInfo + "EXT_framebuffer_object is supported.\n";
                fboMode = GLX.FboMode.EXT;
                GL_FRAMEBUFFER = 36160;
                GL_RENDERBUFFER = 36161;
                GL_COLOR_ATTACHMENT0 = 36064;
                GL_COLOR_ATTACHMENT = 36096;
                GL_FRAMEBUFFER_COMPLETE = 36053;
                GL_FRAMEBUFFER_INCOMPLETE_MISSING_ATTACHMENT = 36055;
                GL_FRAMEBUFFER_INCOMPLETE_ATTACHMENT = 36054;
                GL_FRAMEBUFFER_INCOMPLETE_DRAW_BUFFER = 36059;
                GL_FRAMEBUFFER_INCOMPLETE_READ_BUFFER = 36060;
            }
        } else {
            glCapsInfo = glCapsInfo + "Not using framebuffer objects because ";
            glCapsInfo = glCapsInfo + "OpenGL 1.4 is " + (gLCapabilities.OpenGL14 ? "" : "not ") + "supported, ";
            glCapsInfo = glCapsInfo + "EXT_blend_func_separate is " + (gLCapabilities.GL_EXT_blend_func_separate ? "" : "not ") + "supported, ";
            glCapsInfo = glCapsInfo + "OpenGL 3.0 is " + (gLCapabilities.OpenGL30 ? "" : "not ") + "supported, ";
            glCapsInfo = glCapsInfo + "ARB_framebuffer_object is " + (gLCapabilities.GL_ARB_framebuffer_object ? "" : "not ") + "supported, and ";
            glCapsInfo = glCapsInfo + "EXT_framebuffer_object is " + (gLCapabilities.GL_EXT_framebuffer_object ? "" : "not ") + "supported.\n";
        }

        openGl21 = gLCapabilities.OpenGL21;
        hasShaders = openGl21 || gLCapabilities.GL_ARB_vertex_shader && gLCapabilities.GL_ARB_fragment_shader && gLCapabilities.GL_ARB_shader_objects;
        glCapsInfo = glCapsInfo + "Shaders are " + (hasShaders ? "" : "not ") + "available because ";
        if (hasShaders) {
            if (gLCapabilities.OpenGL21) {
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
            glCapsInfo = glCapsInfo + "OpenGL 2.1 is " + (gLCapabilities.OpenGL21 ? "" : "not ") + "supported, ";
            glCapsInfo = glCapsInfo + "ARB_shader_objects is " + (gLCapabilities.GL_ARB_shader_objects ? "" : "not ") + "supported, ";
            glCapsInfo = glCapsInfo + "ARB_vertex_shader is " + (gLCapabilities.GL_ARB_vertex_shader ? "" : "not ") + "supported, and ";
            glCapsInfo = glCapsInfo + "ARB_fragment_shader is " + (gLCapabilities.GL_ARB_fragment_shader ? "" : "not ") + "supported.\n";
        }

        usePostProcess = useFramebufferObjects && hasShaders;
        String string = GL11.glGetString(7936).toLowerCase(Locale.ROOT);
        isNvidia = string.contains("nvidia");
        useVboArb = !gLCapabilities.OpenGL15 && gLCapabilities.GL_ARB_vertex_buffer_object;
        useVbos = gLCapabilities.OpenGL15 || useVboArb;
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
                f_18973486 = true;
            } else {
                GameOptions.Option.RENDER_DISTANCE.setMax(16.0F);
            }
        }

        try {
            Processor[] processors = new SystemInfo().getHardware().getProcessors();
            cpuInfo = String.format("%dx %s", processors.length, processors[0]).replaceAll("\\s+", " ");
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

    public static void shaderSource(int i, CharSequence charSequence) {
        if (useShaderArb) {
            ARBShaderObjects.glShaderSourceARB(i, charSequence);
        } else {
            GL20.glShaderSource(i, charSequence);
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
            ARBShaderObjects.glUniform1ivARB(i, intBuffer);
        } else {
            GL20.glUniform1iv(i, intBuffer);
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
            ARBShaderObjects.glUniform1fvARB(i, floatBuffer);
        } else {
            GL20.glUniform1fv(i, floatBuffer);
        }
    }

    public static void uniform2(int i, IntBuffer intBuffer) {
        if (useShaderArb) {
            ARBShaderObjects.glUniform2ivARB(i, intBuffer);
        } else {
            GL20.glUniform2iv(i, intBuffer);
        }
    }

    public static void uniform2(int i, FloatBuffer floatBuffer) {
        if (useShaderArb) {
            ARBShaderObjects.glUniform2fvARB(i, floatBuffer);
        } else {
            GL20.glUniform2fv(i, floatBuffer);
        }
    }

    public static void uniform3(int i, IntBuffer intBuffer) {
        if (useShaderArb) {
            ARBShaderObjects.glUniform3ivARB(i, intBuffer);
        } else {
            GL20.glUniform3iv(i, intBuffer);
        }
    }

    public static void uniform3(int i, FloatBuffer floatBuffer) {
        if (useShaderArb) {
            ARBShaderObjects.glUniform3fvARB(i, floatBuffer);
        } else {
            GL20.glUniform3fv(i, floatBuffer);
        }
    }

    public static void uniform4(int i, IntBuffer intBuffer) {
        if (useShaderArb) {
            ARBShaderObjects.glUniform4ivARB(i, intBuffer);
        } else {
            GL20.glUniform4iv(i, intBuffer);
        }
    }

    public static void uniform4(int i, FloatBuffer floatBuffer) {
        if (useShaderArb) {
            ARBShaderObjects.glUniform4fvARB(i, floatBuffer);
        } else {
            GL20.glUniform4fv(i, floatBuffer);
        }
    }

    public static void uniformMatrix2(int i, boolean bl, FloatBuffer floatBuffer) {
        if (useShaderArb) {
            ARBShaderObjects.glUniformMatrix2fvARB(i, bl, floatBuffer);
        } else {
            GL20.glUniformMatrix2fv(i, bl, floatBuffer);
        }
    }

    public static void uniformMatrix3(int i, boolean bl, FloatBuffer floatBuffer) {
        if (useShaderArb) {
            ARBShaderObjects.glUniformMatrix3fvARB(i, bl, floatBuffer);
        } else {
            GL20.glUniformMatrix3fv(i, bl, floatBuffer);
        }
    }

    public static void uniformMatrix4(int i, boolean bl, FloatBuffer floatBuffer) {
        if (useShaderArb) {
            ARBShaderObjects.glUniformMatrix4fvARB(i, bl, floatBuffer);
        } else {
            GL20.glUniformMatrix4fv(i, bl, floatBuffer);
        }
    }

    public static int getAttribLocation(int i, CharSequence charSequence) {
        return useShaderArb ? ARBVertexShader.glGetAttribLocationARB(i, charSequence) : GL20.glGetAttribLocation(i, charSequence);
    }

    public static int genBuffers() {
        return useVboArb ? ARBVertexBufferObject.glGenBuffersARB() : GL15.glGenBuffers();
    }

    public static void genBuffers(IntBuffer intBuffer) {
        if (useVboArb) {
            ARBVertexBufferObject.glGenBuffersARB(intBuffer);
        } else {
            GL15.glGenBuffers(intBuffer);
        }
    }

    public static void bindBuffer(int i, int j) {
        if (useVboArb) {
            ARBVertexBufferObject.glBindBufferARB(i, j);
        } else {
            GL15.glBindBuffer(i, j);
        }
    }

    public static void findBuffer(int i, ByteBuffer byteBuffer, int j) {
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

    public static void deleteBuffer(IntBuffer intBuffer) {
        if (useVboArb) {
            ARBVertexBufferObject.glDeleteBuffersARB(intBuffer);
        } else {
            GL15.glDeleteBuffers(intBuffer);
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

    public static void genBufferStorage(int i, int j, int k, int l) {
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

    public static int m_32205374() {
        if (!useFramebufferObjects) {
            return 0;
        }

        switch (fboMode) {
            case BASE:
                return GlStateManager.m_25647647(36006);
            case ARB:
                return GlStateManager.m_25647647(36006);
            case EXT:
                return GlStateManager.m_25647647(36006);
            default:
                return 0;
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
        renderCrosshair(i, true, true, true);
    }

    public static void renderCrosshair(int i, boolean bl, boolean bl2, boolean bl3) {
        GlStateManager.disableTexture();
        GlStateManager.depthMask(false);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        GL11.glLineWidth(4.0F);
        bufferBuilder.begin(1, DefaultVertexFormat.POSITION_COLOR);
        if (bl) {
            bufferBuilder.vertex(0.0, 0.0, 0.0).color(0, 0, 0, 255).nextVertex();
            bufferBuilder.vertex(i, 0.0, 0.0).color(0, 0, 0, 255).nextVertex();
        }

        if (bl2) {
            bufferBuilder.vertex(0.0, 0.0, 0.0).color(0, 0, 0, 255).nextVertex();
            bufferBuilder.vertex(0.0, i, 0.0).color(0, 0, 0, 255).nextVertex();
        }

        if (bl3) {
            bufferBuilder.vertex(0.0, 0.0, 0.0).color(0, 0, 0, 255).nextVertex();
            bufferBuilder.vertex(0.0, 0.0, i).color(0, 0, 0, 255).nextVertex();
        }

        tesselator.end();
        GL11.glLineWidth(2.0F);
        bufferBuilder.begin(1, DefaultVertexFormat.POSITION_COLOR);
        if (bl) {
            bufferBuilder.vertex(0.0, 0.0, 0.0).color(255, 0, 0, 255).nextVertex();
            bufferBuilder.vertex(i, 0.0, 0.0).color(255, 0, 0, 255).nextVertex();
        }

        if (bl2) {
            bufferBuilder.vertex(0.0, 0.0, 0.0).color(0, 255, 0, 255).nextVertex();
            bufferBuilder.vertex(0.0, i, 0.0).color(0, 255, 0, 255).nextVertex();
        }

        if (bl3) {
            bufferBuilder.vertex(0.0, 0.0, 0.0).color(127, 127, 255, 255).nextVertex();
            bufferBuilder.vertex(0.0, 0.0, i).color(127, 127, 255, 255).nextVertex();
        }

        tesselator.end();
        GL11.glLineWidth(1.0F);
        GlStateManager.depthMask(true);
        GlStateManager.enableTexture();
    }

    public static String m_17255296(int i) {
        return f_20141605.get(i);
    }

    @Environment(EnvType.CLIENT)
    enum FboMode {
        BASE,
        ARB,
        EXT;
    }
}

