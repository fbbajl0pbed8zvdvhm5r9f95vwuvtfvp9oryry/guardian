package com.mojang.blaze3d.platform;

import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_58596497;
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
import org.lwjgl.system.MemoryUtil;
import oshi.SystemInfo;
import oshi.hardware.Processor;

@Environment(EnvType.CLIENT)
public class GLX {
    private static final Logger LOGGER = LogManager.getLogger();
    public static boolean nvidia;
    public static boolean ati;
    public static int f_84571442;
    public static int f_50936782;
    public static int f_03042584;
    public static int f_16625824;
    public static int f_41422453;
    public static int errFramebufferIncompleteAttachment;
    public static int errFramebufferIncompleteMissingAttachment;
    public static int errFramebufferIncompleteDrawBuffer;
    public static int errFramebufferIncompleteReadBuffer;
    private static GLX.FboMode arbExtFramebuffer;
    public static final boolean f_55116004 = true;
    private static boolean shaders;
    private static boolean arbSHaderObjects;
    public static int f_50374961;
    public static int f_21886706;
    public static int f_24382046;
    public static int f_93171234;
    private static boolean arbMultiTexture;
    public static int GL_TEXTURE0;
    public static int GL_TEXTURE1;
    public static int f_13326673;
    private static boolean arbTextureEnvCombine;
    public static int f_35825039;
    public static int f_39956884;
    public static int f_41698755;
    public static int f_69878237;
    public static int f_43770440;
    public static int f_75576345;
    public static int f_00025418;
    public static int f_12273186;
    public static int f_74966178;
    public static int f_46896304;
    public static int f_04149705;
    public static int f_12473910;
    public static int f_79691753;
    public static int f_83994298;
    public static int f_16628742;
    public static int f_45894534;
    public static int f_41745420;
    public static int f_01509021;
    public static int f_68227817;
    private static boolean blendFuncSeparate;
    public static boolean extBlendFuncSeparate;
    public static boolean opengl21;
    public static boolean f_87214299;
    private static String message = "";
    private static String f_07301156;
    public static final boolean f_53377012 = true;
    public static boolean f_18973486;
    private static boolean arbVertexBufferObject;
    public static int f_85492075;
    public static int f_62013195;
    private static final Map<Integer, String> ERRORS = configure(Maps.newHashMap(), hashMap -> {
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

    public static void m_19874639(C_58596497 c_58596497) {
        c_58596497.m_30046422("opengl_version", GlStateManager.getString(7938));
        c_58596497.m_30046422("opengl_vendor", GlStateManager.getString(7936));
        GLCapabilities gLCapabilities = GL.getCapabilities();
        c_58596497.m_30046422("gl_caps[ARB_arrays_of_arrays]", gLCapabilities.GL_ARB_arrays_of_arrays);
        c_58596497.m_30046422("gl_caps[ARB_base_instance]", gLCapabilities.GL_ARB_base_instance);
        c_58596497.m_30046422("gl_caps[ARB_blend_func_extended]", gLCapabilities.GL_ARB_blend_func_extended);
        c_58596497.m_30046422("gl_caps[ARB_clear_buffer_object]", gLCapabilities.GL_ARB_clear_buffer_object);
        c_58596497.m_30046422("gl_caps[ARB_color_buffer_float]", gLCapabilities.GL_ARB_color_buffer_float);
        c_58596497.m_30046422("gl_caps[ARB_compatibility]", gLCapabilities.GL_ARB_compatibility);
        c_58596497.m_30046422("gl_caps[ARB_compressed_texture_pixel_storage]", gLCapabilities.GL_ARB_compressed_texture_pixel_storage);
        c_58596497.m_30046422("gl_caps[ARB_compute_shader]", gLCapabilities.GL_ARB_compute_shader);
        c_58596497.m_30046422("gl_caps[ARB_copy_buffer]", gLCapabilities.GL_ARB_copy_buffer);
        c_58596497.m_30046422("gl_caps[ARB_copy_image]", gLCapabilities.GL_ARB_copy_image);
        c_58596497.m_30046422("gl_caps[ARB_depth_buffer_float]", gLCapabilities.GL_ARB_depth_buffer_float);
        c_58596497.m_30046422("gl_caps[ARB_compute_shader]", gLCapabilities.GL_ARB_compute_shader);
        c_58596497.m_30046422("gl_caps[ARB_copy_buffer]", gLCapabilities.GL_ARB_copy_buffer);
        c_58596497.m_30046422("gl_caps[ARB_copy_image]", gLCapabilities.GL_ARB_copy_image);
        c_58596497.m_30046422("gl_caps[ARB_depth_buffer_float]", gLCapabilities.GL_ARB_depth_buffer_float);
        c_58596497.m_30046422("gl_caps[ARB_depth_clamp]", gLCapabilities.GL_ARB_depth_clamp);
        c_58596497.m_30046422("gl_caps[ARB_depth_texture]", gLCapabilities.GL_ARB_depth_texture);
        c_58596497.m_30046422("gl_caps[ARB_draw_buffers]", gLCapabilities.GL_ARB_draw_buffers);
        c_58596497.m_30046422("gl_caps[ARB_draw_buffers_blend]", gLCapabilities.GL_ARB_draw_buffers_blend);
        c_58596497.m_30046422("gl_caps[ARB_draw_elements_base_vertex]", gLCapabilities.GL_ARB_draw_elements_base_vertex);
        c_58596497.m_30046422("gl_caps[ARB_draw_indirect]", gLCapabilities.GL_ARB_draw_indirect);
        c_58596497.m_30046422("gl_caps[ARB_draw_instanced]", gLCapabilities.GL_ARB_draw_instanced);
        c_58596497.m_30046422("gl_caps[ARB_explicit_attrib_location]", gLCapabilities.GL_ARB_explicit_attrib_location);
        c_58596497.m_30046422("gl_caps[ARB_explicit_uniform_location]", gLCapabilities.GL_ARB_explicit_uniform_location);
        c_58596497.m_30046422("gl_caps[ARB_fragment_layer_viewport]", gLCapabilities.GL_ARB_fragment_layer_viewport);
        c_58596497.m_30046422("gl_caps[ARB_fragment_program]", gLCapabilities.GL_ARB_fragment_program);
        c_58596497.m_30046422("gl_caps[ARB_fragment_shader]", gLCapabilities.GL_ARB_fragment_shader);
        c_58596497.m_30046422("gl_caps[ARB_fragment_program_shadow]", gLCapabilities.GL_ARB_fragment_program_shadow);
        c_58596497.m_30046422("gl_caps[ARB_framebuffer_object]", gLCapabilities.GL_ARB_framebuffer_object);
        c_58596497.m_30046422("gl_caps[ARB_framebuffer_sRGB]", gLCapabilities.GL_ARB_framebuffer_sRGB);
        c_58596497.m_30046422("gl_caps[ARB_geometry_shader4]", gLCapabilities.GL_ARB_geometry_shader4);
        c_58596497.m_30046422("gl_caps[ARB_gpu_shader5]", gLCapabilities.GL_ARB_gpu_shader5);
        c_58596497.m_30046422("gl_caps[ARB_half_float_pixel]", gLCapabilities.GL_ARB_half_float_pixel);
        c_58596497.m_30046422("gl_caps[ARB_half_float_vertex]", gLCapabilities.GL_ARB_half_float_vertex);
        c_58596497.m_30046422("gl_caps[ARB_instanced_arrays]", gLCapabilities.GL_ARB_instanced_arrays);
        c_58596497.m_30046422("gl_caps[ARB_map_buffer_alignment]", gLCapabilities.GL_ARB_map_buffer_alignment);
        c_58596497.m_30046422("gl_caps[ARB_map_buffer_range]", gLCapabilities.GL_ARB_map_buffer_range);
        c_58596497.m_30046422("gl_caps[ARB_multisample]", gLCapabilities.GL_ARB_multisample);
        c_58596497.m_30046422("gl_caps[ARB_multitexture]", gLCapabilities.GL_ARB_multitexture);
        c_58596497.m_30046422("gl_caps[ARB_occlusion_query2]", gLCapabilities.GL_ARB_occlusion_query2);
        c_58596497.m_30046422("gl_caps[ARB_pixel_buffer_object]", gLCapabilities.GL_ARB_pixel_buffer_object);
        c_58596497.m_30046422("gl_caps[ARB_seamless_cube_map]", gLCapabilities.GL_ARB_seamless_cube_map);
        c_58596497.m_30046422("gl_caps[ARB_shader_objects]", gLCapabilities.GL_ARB_shader_objects);
        c_58596497.m_30046422("gl_caps[ARB_shader_stencil_export]", gLCapabilities.GL_ARB_shader_stencil_export);
        c_58596497.m_30046422("gl_caps[ARB_shader_texture_lod]", gLCapabilities.GL_ARB_shader_texture_lod);
        c_58596497.m_30046422("gl_caps[ARB_shadow]", gLCapabilities.GL_ARB_shadow);
        c_58596497.m_30046422("gl_caps[ARB_shadow_ambient]", gLCapabilities.GL_ARB_shadow_ambient);
        c_58596497.m_30046422("gl_caps[ARB_stencil_texturing]", gLCapabilities.GL_ARB_stencil_texturing);
        c_58596497.m_30046422("gl_caps[ARB_sync]", gLCapabilities.GL_ARB_sync);
        c_58596497.m_30046422("gl_caps[ARB_tessellation_shader]", gLCapabilities.GL_ARB_tessellation_shader);
        c_58596497.m_30046422("gl_caps[ARB_texture_border_clamp]", gLCapabilities.GL_ARB_texture_border_clamp);
        c_58596497.m_30046422("gl_caps[ARB_texture_buffer_object]", gLCapabilities.GL_ARB_texture_buffer_object);
        c_58596497.m_30046422("gl_caps[ARB_texture_cube_map]", gLCapabilities.GL_ARB_texture_cube_map);
        c_58596497.m_30046422("gl_caps[ARB_texture_cube_map_array]", gLCapabilities.GL_ARB_texture_cube_map_array);
        c_58596497.m_30046422("gl_caps[ARB_texture_non_power_of_two]", gLCapabilities.GL_ARB_texture_non_power_of_two);
        c_58596497.m_30046422("gl_caps[ARB_uniform_buffer_object]", gLCapabilities.GL_ARB_uniform_buffer_object);
        c_58596497.m_30046422("gl_caps[ARB_vertex_blend]", gLCapabilities.GL_ARB_vertex_blend);
        c_58596497.m_30046422("gl_caps[ARB_vertex_buffer_object]", gLCapabilities.GL_ARB_vertex_buffer_object);
        c_58596497.m_30046422("gl_caps[ARB_vertex_program]", gLCapabilities.GL_ARB_vertex_program);
        c_58596497.m_30046422("gl_caps[ARB_vertex_shader]", gLCapabilities.GL_ARB_vertex_shader);
        c_58596497.m_30046422("gl_caps[EXT_bindable_uniform]", gLCapabilities.GL_EXT_bindable_uniform);
        c_58596497.m_30046422("gl_caps[EXT_blend_equation_separate]", gLCapabilities.GL_EXT_blend_equation_separate);
        c_58596497.m_30046422("gl_caps[EXT_blend_func_separate]", gLCapabilities.GL_EXT_blend_func_separate);
        c_58596497.m_30046422("gl_caps[EXT_blend_minmax]", gLCapabilities.GL_EXT_blend_minmax);
        c_58596497.m_30046422("gl_caps[EXT_blend_subtract]", gLCapabilities.GL_EXT_blend_subtract);
        c_58596497.m_30046422("gl_caps[EXT_draw_instanced]", gLCapabilities.GL_EXT_draw_instanced);
        c_58596497.m_30046422("gl_caps[EXT_framebuffer_multisample]", gLCapabilities.GL_EXT_framebuffer_multisample);
        c_58596497.m_30046422("gl_caps[EXT_framebuffer_object]", gLCapabilities.GL_EXT_framebuffer_object);
        c_58596497.m_30046422("gl_caps[EXT_framebuffer_sRGB]", gLCapabilities.GL_EXT_framebuffer_sRGB);
        c_58596497.m_30046422("gl_caps[EXT_geometry_shader4]", gLCapabilities.GL_EXT_geometry_shader4);
        c_58596497.m_30046422("gl_caps[EXT_gpu_program_parameters]", gLCapabilities.GL_EXT_gpu_program_parameters);
        c_58596497.m_30046422("gl_caps[EXT_gpu_shader4]", gLCapabilities.GL_EXT_gpu_shader4);
        c_58596497.m_30046422("gl_caps[EXT_packed_depth_stencil]", gLCapabilities.GL_EXT_packed_depth_stencil);
        c_58596497.m_30046422("gl_caps[EXT_separate_shader_objects]", gLCapabilities.GL_EXT_separate_shader_objects);
        c_58596497.m_30046422("gl_caps[EXT_shader_image_load_store]", gLCapabilities.GL_EXT_shader_image_load_store);
        c_58596497.m_30046422("gl_caps[EXT_shadow_funcs]", gLCapabilities.GL_EXT_shadow_funcs);
        c_58596497.m_30046422("gl_caps[EXT_shared_texture_palette]", gLCapabilities.GL_EXT_shared_texture_palette);
        c_58596497.m_30046422("gl_caps[EXT_stencil_clear_tag]", gLCapabilities.GL_EXT_stencil_clear_tag);
        c_58596497.m_30046422("gl_caps[EXT_stencil_two_side]", gLCapabilities.GL_EXT_stencil_two_side);
        c_58596497.m_30046422("gl_caps[EXT_stencil_wrap]", gLCapabilities.GL_EXT_stencil_wrap);
        c_58596497.m_30046422("gl_caps[EXT_texture_array]", gLCapabilities.GL_EXT_texture_array);
        c_58596497.m_30046422("gl_caps[EXT_texture_buffer_object]", gLCapabilities.GL_EXT_texture_buffer_object);
        c_58596497.m_30046422("gl_caps[EXT_texture_integer]", gLCapabilities.GL_EXT_texture_integer);
        c_58596497.m_30046422("gl_caps[EXT_texture_sRGB]", gLCapabilities.GL_EXT_texture_sRGB);
        c_58596497.m_30046422("gl_caps[ARB_vertex_shader]", gLCapabilities.GL_ARB_vertex_shader);
        c_58596497.m_30046422("gl_caps[gl_max_vertex_uniforms]", GlStateManager.getInteger(35658));
        GlStateManager.getError();
        c_58596497.m_30046422("gl_caps[gl_max_fragment_uniforms]", GlStateManager.getInteger(35657));
        GlStateManager.getError();
        c_58596497.m_30046422("gl_caps[gl_max_vertex_attribs]", GlStateManager.getInteger(34921));
        GlStateManager.getError();
        c_58596497.m_30046422("gl_caps[gl_max_vertex_texture_image_units]", GlStateManager.getInteger(35660));
        GlStateManager.getError();
        c_58596497.m_30046422("gl_caps[gl_max_texture_image_units]", GlStateManager.getInteger(34930));
        GlStateManager.getError();
        c_58596497.m_30046422("gl_caps[gl_max_array_texture_layers]", GlStateManager.getInteger(35071));
        GlStateManager.getError();
    }

    public static String getCurrentContextVersion() {
        return GLFW.glfwGetCurrentContext() == 0L
            ? "NO CONTEXT"
            : GlStateManager.getString(7937) + " GL version " + GlStateManager.getString(7938) + ", " + GlStateManager.getString(7936);
    }

    public static int getRefreshRateOfMonitor(Window window) {
        long l = GLFW.glfwGetWindowMonitor(window.getWindow());
        if (l == 0L) {
            l = GLFW.glfwGetPrimaryMonitor();
        }

        GLFWVidMode gLFWVidMode = l == 0L ? null : GLFW.glfwGetVideoMode(l);
        return gLFWVidMode == null ? 0 : gLFWVidMode.refreshRate();
    }

    public static String getVersion() {
        return Version.getVersion();
    }

    public static LongSupplier initGlfw() {
        Window.checkGlfwError((integer, stringx) -> {
            throw new IllegalStateException(String.format("GLFW error before init: [0x%X]%s", integer, stringx));
        });
        List<String> list = Lists.newArrayList();
        GLFWErrorCallback gLFWErrorCallback = GLFW.glfwSetErrorCallback((i, l) -> list.add(String.format("GLFW error during init: [0x%X]%s", i, l)));
        if (!GLFW.glfwInit()) {
            throw new IllegalStateException("Failed to initialize GLFW, errors: " + Joiner.on(",").join(list));
        }

        LongSupplier longSupplier = () -> (long)(GLFW.glfwGetTime() * 1.0E9);

        for (String string : list) {
            LOGGER.error("GLFW error collected during initialization: {}", string);
        }

        setErrorCallback(gLFWErrorCallback);
        return longSupplier;
    }

    public static void setErrorCallback(GLFWErrorCallbackI gLFWErrorCallbackI) {
        GLFW.glfwSetErrorCallback(gLFWErrorCallbackI).free();
    }

    public static boolean shouldWindowClose(Window window) {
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

    public static boolean isOpenGL20Avaliable() {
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

    public static ByteBuffer alloc(int i) {
        return MemoryUtil.memAlloc(i);
    }

    public static void free(Buffer buffer) {
        MemoryUtil.memFree(buffer);
    }

    public static void init() {
        GLCapabilities gLCapabilities = GL.getCapabilities();
        arbMultiTexture = gLCapabilities.GL_ARB_multitexture && !gLCapabilities.OpenGL13;
        arbTextureEnvCombine = gLCapabilities.GL_ARB_texture_env_combine && !gLCapabilities.OpenGL13;
        if (arbMultiTexture) {
            message = message + "Using ARB_multitexture.\n";
            GL_TEXTURE0 = 33984;
            GL_TEXTURE1 = 33985;
            f_13326673 = 33986;
        } else {
            message = message + "Using GL 1.3 multitexturing.\n";
            GL_TEXTURE0 = 33984;
            GL_TEXTURE1 = 33985;
            f_13326673 = 33986;
        }

        if (arbTextureEnvCombine) {
            message = message + "Using ARB_texture_env_combine.\n";
            f_35825039 = 34160;
            f_39956884 = 34165;
            f_41698755 = 34167;
            f_69878237 = 34166;
            f_43770440 = 34168;
            f_75576345 = 34161;
            f_00025418 = 34176;
            f_12273186 = 34177;
            f_74966178 = 34178;
            f_46896304 = 34192;
            f_04149705 = 34193;
            f_12473910 = 34194;
            f_79691753 = 34162;
            f_83994298 = 34184;
            f_16628742 = 34185;
            f_45894534 = 34186;
            f_41745420 = 34200;
            f_01509021 = 34201;
            f_68227817 = 34202;
        } else {
            message = message + "Using GL 1.3 texture combiners.\n";
            f_35825039 = 34160;
            f_39956884 = 34165;
            f_41698755 = 34167;
            f_69878237 = 34166;
            f_43770440 = 34168;
            f_75576345 = 34161;
            f_00025418 = 34176;
            f_12273186 = 34177;
            f_74966178 = 34178;
            f_46896304 = 34192;
            f_04149705 = 34193;
            f_12473910 = 34194;
            f_79691753 = 34162;
            f_83994298 = 34184;
            f_16628742 = 34185;
            f_45894534 = 34186;
            f_41745420 = 34200;
            f_01509021 = 34201;
            f_68227817 = 34202;
        }

        extBlendFuncSeparate = gLCapabilities.GL_EXT_blend_func_separate && !gLCapabilities.OpenGL14;
        blendFuncSeparate = gLCapabilities.OpenGL14 || gLCapabilities.GL_EXT_blend_func_separate;
        message = message + "Using framebuffer objects because ";
        if (gLCapabilities.OpenGL30) {
            message = message + "OpenGL 3.0 is supported and separate blending is supported.\n";
            arbExtFramebuffer = GLX.FboMode.BASE;
            f_84571442 = 36160;
            f_50936782 = 36161;
            f_03042584 = 36064;
            f_16625824 = 36096;
            f_41422453 = 36053;
            errFramebufferIncompleteAttachment = 36054;
            errFramebufferIncompleteMissingAttachment = 36055;
            errFramebufferIncompleteDrawBuffer = 36059;
            errFramebufferIncompleteReadBuffer = 36060;
        } else if (gLCapabilities.GL_ARB_framebuffer_object) {
            message = message + "ARB_framebuffer_object is supported and separate blending is supported.\n";
            arbExtFramebuffer = GLX.FboMode.ARB;
            f_84571442 = 36160;
            f_50936782 = 36161;
            f_03042584 = 36064;
            f_16625824 = 36096;
            f_41422453 = 36053;
            errFramebufferIncompleteMissingAttachment = 36055;
            errFramebufferIncompleteAttachment = 36054;
            errFramebufferIncompleteDrawBuffer = 36059;
            errFramebufferIncompleteReadBuffer = 36060;
        } else {
            if (!gLCapabilities.GL_EXT_framebuffer_object) {
                throw new IllegalStateException("The driver does not appear to support framebuffer objects");
            }

            message = message + "EXT_framebuffer_object is supported.\n";
            arbExtFramebuffer = GLX.FboMode.EXT;
            f_84571442 = 36160;
            f_50936782 = 36161;
            f_03042584 = 36064;
            f_16625824 = 36096;
            f_41422453 = 36053;
            errFramebufferIncompleteMissingAttachment = 36055;
            errFramebufferIncompleteAttachment = 36054;
            errFramebufferIncompleteDrawBuffer = 36059;
            errFramebufferIncompleteReadBuffer = 36060;
        }

        opengl21 = gLCapabilities.OpenGL21;
        shaders = opengl21 || gLCapabilities.GL_ARB_vertex_shader && gLCapabilities.GL_ARB_fragment_shader && gLCapabilities.GL_ARB_shader_objects;
        message = message + "Shaders are " + (shaders ? "" : "not ") + "available because ";
        if (shaders) {
            if (gLCapabilities.OpenGL21) {
                message = message + "OpenGL 2.1 is supported.\n";
                arbSHaderObjects = false;
                f_50374961 = 35714;
                f_21886706 = 35713;
                f_24382046 = 35633;
                f_93171234 = 35632;
            } else {
                message = message + "ARB_shader_objects, ARB_vertex_shader, and ARB_fragment_shader are supported.\n";
                arbSHaderObjects = true;
                f_50374961 = 35714;
                f_21886706 = 35713;
                f_24382046 = 35633;
                f_93171234 = 35632;
            }
        } else {
            message = message + "OpenGL 2.1 is " + (gLCapabilities.OpenGL21 ? "" : "not ") + "supported, ";
            message = message + "ARB_shader_objects is " + (gLCapabilities.GL_ARB_shader_objects ? "" : "not ") + "supported, ";
            message = message + "ARB_vertex_shader is " + (gLCapabilities.GL_ARB_vertex_shader ? "" : "not ") + "supported, and ";
            message = message + "ARB_fragment_shader is " + (gLCapabilities.GL_ARB_fragment_shader ? "" : "not ") + "supported.\n";
        }

        f_87214299 = shaders;
        String string = GL11.glGetString(7936).toLowerCase(Locale.ROOT);
        nvidia = string.contains("nvidia");
        arbVertexBufferObject = !gLCapabilities.OpenGL15 && gLCapabilities.GL_ARB_vertex_buffer_object;
        message = message + "VBOs are available because ";
        if (arbVertexBufferObject) {
            message = message + "ARB_vertex_buffer_object is supported.\n";
            f_62013195 = 35044;
            f_85492075 = 34962;
        } else {
            message = message + "OpenGL 1.5 is supported.\n";
            f_62013195 = 35044;
            f_85492075 = 34962;
        }

        ati = string.contains("ati");
        if (ati) {
            f_18973486 = true;
        }

        try {
            Processor[] processors = new SystemInfo().getHardware().getProcessors();
            f_07301156 = String.format("%dx %s", processors.length, processors[0]).replaceAll("\\s+", " ");
        } catch (Throwable var3) {
        }
    }

    public static boolean m_91786967() {
        return f_87214299;
    }

    public static String getStatusMessage() {
        return message;
    }

    public static int getProgram(int i, int j) {
        return arbSHaderObjects ? ARBShaderObjects.glGetObjectParameteriARB(i, j) : GL20.glGetProgrami(i, j);
    }

    public static void attachShader(int i, int j) {
        if (arbSHaderObjects) {
            ARBShaderObjects.glAttachObjectARB(i, j);
        } else {
            GL20.glAttachShader(i, j);
        }
    }

    public static void deleteShader(int i) {
        if (arbSHaderObjects) {
            ARBShaderObjects.glDeleteObjectARB(i);
        } else {
            GL20.glDeleteShader(i);
        }
    }

    public static int createShader(int i) {
        return arbSHaderObjects ? ARBShaderObjects.glCreateShaderObjectARB(i) : GL20.glCreateShader(i);
    }

    public static void shaderSource(int i, CharSequence charSequence) {
        if (arbSHaderObjects) {
            ARBShaderObjects.glShaderSourceARB(i, charSequence);
        } else {
            GL20.glShaderSource(i, charSequence);
        }
    }

    public static void compileShader(int i) {
        if (arbSHaderObjects) {
            ARBShaderObjects.glCompileShaderARB(i);
        } else {
            GL20.glCompileShader(i);
        }
    }

    public static int getShader(int i, int j) {
        return arbSHaderObjects ? ARBShaderObjects.glGetObjectParameteriARB(i, j) : GL20.glGetShaderi(i, j);
    }

    public static String getShaderInfoLog(int i, int j) {
        return arbSHaderObjects ? ARBShaderObjects.glGetInfoLogARB(i, j) : GL20.glGetShaderInfoLog(i, j);
    }

    public static String getProgramInfoLog(int i, int j) {
        return arbSHaderObjects ? ARBShaderObjects.glGetInfoLogARB(i, j) : GL20.glGetProgramInfoLog(i, j);
    }

    public static void useProgram(int i) {
        if (arbSHaderObjects) {
            ARBShaderObjects.glUseProgramObjectARB(i);
        } else {
            GL20.glUseProgram(i);
        }
    }

    public static int createProgram() {
        return arbSHaderObjects ? ARBShaderObjects.glCreateProgramObjectARB() : GL20.glCreateProgram();
    }

    public static void deleteProgram(int i) {
        if (arbSHaderObjects) {
            ARBShaderObjects.glDeleteObjectARB(i);
        } else {
            GL20.glDeleteProgram(i);
        }
    }

    public static void linkProgram(int i) {
        if (arbSHaderObjects) {
            ARBShaderObjects.glLinkProgramARB(i);
        } else {
            GL20.glLinkProgram(i);
        }
    }

    public static int getUniformLocation(int i, CharSequence charSequence) {
        return arbSHaderObjects ? ARBShaderObjects.glGetUniformLocationARB(i, charSequence) : GL20.glGetUniformLocation(i, charSequence);
    }

    public static void uniform1(int i, IntBuffer intBuffer) {
        if (arbSHaderObjects) {
            ARBShaderObjects.glUniform1ivARB(i, intBuffer);
        } else {
            GL20.glUniform1iv(i, intBuffer);
        }
    }

    public static void uniform1(int i, int j) {
        if (arbSHaderObjects) {
            ARBShaderObjects.glUniform1iARB(i, j);
        } else {
            GL20.glUniform1i(i, j);
        }
    }

    public static void uniform1(int i, FloatBuffer floatBuffer) {
        if (arbSHaderObjects) {
            ARBShaderObjects.glUniform1fvARB(i, floatBuffer);
        } else {
            GL20.glUniform1fv(i, floatBuffer);
        }
    }

    public static void uniform2(int i, IntBuffer intBuffer) {
        if (arbSHaderObjects) {
            ARBShaderObjects.glUniform2ivARB(i, intBuffer);
        } else {
            GL20.glUniform2iv(i, intBuffer);
        }
    }

    public static void uniform2(int i, FloatBuffer floatBuffer) {
        if (arbSHaderObjects) {
            ARBShaderObjects.glUniform2fvARB(i, floatBuffer);
        } else {
            GL20.glUniform2fv(i, floatBuffer);
        }
    }

    public static void uniform3(int i, IntBuffer intBuffer) {
        if (arbSHaderObjects) {
            ARBShaderObjects.glUniform3ivARB(i, intBuffer);
        } else {
            GL20.glUniform3iv(i, intBuffer);
        }
    }

    public static void uniform3(int i, FloatBuffer floatBuffer) {
        if (arbSHaderObjects) {
            ARBShaderObjects.glUniform3fvARB(i, floatBuffer);
        } else {
            GL20.glUniform3fv(i, floatBuffer);
        }
    }

    public static void uniform4(int i, IntBuffer intBuffer) {
        if (arbSHaderObjects) {
            ARBShaderObjects.glUniform4ivARB(i, intBuffer);
        } else {
            GL20.glUniform4iv(i, intBuffer);
        }
    }

    public static void uniform4(int i, FloatBuffer floatBuffer) {
        if (arbSHaderObjects) {
            ARBShaderObjects.glUniform4fvARB(i, floatBuffer);
        } else {
            GL20.glUniform4fv(i, floatBuffer);
        }
    }

    public static void uniformMatrix2(int i, boolean bl, FloatBuffer floatBuffer) {
        if (arbSHaderObjects) {
            ARBShaderObjects.glUniformMatrix2fvARB(i, bl, floatBuffer);
        } else {
            GL20.glUniformMatrix2fv(i, bl, floatBuffer);
        }
    }

    public static void uniformMatrix3(int i, boolean bl, FloatBuffer floatBuffer) {
        if (arbSHaderObjects) {
            ARBShaderObjects.glUniformMatrix3fvARB(i, bl, floatBuffer);
        } else {
            GL20.glUniformMatrix3fv(i, bl, floatBuffer);
        }
    }

    public static void uniformMatrix4(int i, boolean bl, FloatBuffer floatBuffer) {
        if (arbSHaderObjects) {
            ARBShaderObjects.glUniformMatrix4fvARB(i, bl, floatBuffer);
        } else {
            GL20.glUniformMatrix4fv(i, bl, floatBuffer);
        }
    }

    public static int getAttribLocation(int i, CharSequence charSequence) {
        return arbSHaderObjects ? ARBVertexShader.glGetAttribLocationARB(i, charSequence) : GL20.glGetAttribLocation(i, charSequence);
    }

    public static int genBuffers() {
        return arbVertexBufferObject ? ARBVertexBufferObject.glGenBuffersARB() : GL15.glGenBuffers();
    }

    public static void genBuffers(IntBuffer intBuffer) {
        if (arbVertexBufferObject) {
            ARBVertexBufferObject.glGenBuffersARB(intBuffer);
        } else {
            GL15.glGenBuffers(intBuffer);
        }
    }

    public static void bindBuffer(int i, int j) {
        if (arbVertexBufferObject) {
            ARBVertexBufferObject.glBindBufferARB(i, j);
        } else {
            GL15.glBindBuffer(i, j);
        }
    }

    public static void bufferData(int i, ByteBuffer byteBuffer, int j) {
        if (arbVertexBufferObject) {
            ARBVertexBufferObject.glBufferDataARB(i, byteBuffer, j);
        } else {
            GL15.glBufferData(i, byteBuffer, j);
        }
    }

    public static void deleteBuffers(int i) {
        if (arbVertexBufferObject) {
            ARBVertexBufferObject.glDeleteBuffersARB(i);
        } else {
            GL15.glDeleteBuffers(i);
        }
    }

    public static void deleteBuffers(IntBuffer intBuffer) {
        if (arbVertexBufferObject) {
            ARBVertexBufferObject.glDeleteBuffersARB(intBuffer);
        } else {
            GL15.glDeleteBuffers(intBuffer);
        }
    }

    public static boolean m_14995630() {
        return true;
    }

    public static void bindFramebuffer(int i, int j) {
        switch (arbExtFramebuffer) {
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

    public static void bindRenderbuffer(int i, int j) {
        switch (arbExtFramebuffer) {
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

    public static void deleteRenderbuffers(int i) {
        switch (arbExtFramebuffer) {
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

    public static void deleteFramebuffers(int i) {
        switch (arbExtFramebuffer) {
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

    public static int genFramebuffers() {
        switch (arbExtFramebuffer) {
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
        switch (arbExtFramebuffer) {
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

    public static void renderbuggerStorage(int i, int j, int k, int l) {
        switch (arbExtFramebuffer) {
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

    public static void framebufferRenderbuffer(int i, int j, int k, int l) {
        switch (arbExtFramebuffer) {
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

    public static int checkFramebufferStatus(int i) {
        switch (arbExtFramebuffer) {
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
        switch (arbExtFramebuffer) {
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

    public static int m_32205374() {
        switch (arbExtFramebuffer) {
            case BASE:
                return GlStateManager.getInteger(36006);
            case ARB:
                return GlStateManager.getInteger(36006);
            case EXT:
                return GlStateManager.getInteger(36006);
            default:
                return 0;
        }
    }

    public static void activeTexture(int i) {
        if (arbMultiTexture) {
            ARBMultitexture.glActiveTextureARB(i);
        } else {
            GL13.glActiveTexture(i);
        }
    }

    public static void clientActiveTexture(int i) {
        if (arbMultiTexture) {
            ARBMultitexture.glClientActiveTextureARB(i);
        } else {
            GL13.glClientActiveTexture(i);
        }
    }

    public static void multiTexCoord(int i, float f, float g) {
        if (arbMultiTexture) {
            ARBMultitexture.glMultiTexCoord2fARB(i, f, g);
        } else {
            GL13.glMultiTexCoord2f(i, f, g);
        }
    }

    public static void blendFuncSeparate(int i, int j, int k, int l) {
        if (blendFuncSeparate) {
            if (extBlendFuncSeparate) {
                EXTBlendFuncSeparate.glBlendFuncSeparateEXT(i, j, k, l);
            } else {
                GL14.glBlendFuncSeparate(i, j, k, l);
            }
        } else {
            GL11.glBlendFunc(i, j);
        }
    }

    public static boolean m_16091954() {
        return true;
    }

    public static String m_24812603() {
        return f_07301156 == null ? "<unknown>" : f_07301156;
    }

    public static void m_13816451(int i) {
        m_93520169(i, true, true, true);
    }

    public static void m_93520169(int i, boolean bl, boolean bl2, boolean bl3) {
        GlStateManager.disableBoundTexture();
        GlStateManager.depthMask(false);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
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

        tessellator.end();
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

        tessellator.end();
        GL11.glLineWidth(1.0F);
        GlStateManager.depthMask(true);
        GlStateManager.enableBoundTexture();
    }

    public static String getErrorString(int i) {
        return ERRORS.get(i);
    }

    public static <T> T m_65352238(Supplier<T> supplier) {
        return supplier.get();
    }

    public static <T> T configure(T object, Consumer<T> consumer) {
        consumer.accept(object);
        return object;
    }

    @Environment(EnvType.CLIENT)
    enum FboMode {
        BASE,
        ARB,
        EXT;
    }
}

