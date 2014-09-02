package com.mojang.blaze3d.platform;

import java.nio.FloatBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2404;
import net.minecraft.class_2405;
import net.minecraft.class_2406;
import net.minecraft.class_2407;
import net.minecraft.class_2408;
import net.minecraft.class_2409;
import net.minecraft.class_2410;
import net.minecraft.class_2411;
import net.minecraft.class_2412;
import net.minecraft.class_2413;
import net.minecraft.class_2414;
import net.minecraft.class_2415;
import net.minecraft.class_2417;
import net.minecraft.class_2418;
import net.minecraft.class_2419;
import net.minecraft.class_2420;
import net.minecraft.class_2421;
import net.minecraft.class_4987;
import org.lwjgl.opengl.GL11;

/**
 * Helper for modifying OpenGL state.
 */
@Environment(EnvType.CLIENT)
public class GlStateManager {
    private static class_2404 field_10708 = new class_2404(null);
    private static class_2406 field_10709 = new class_2406(2896);
    private static class_2406[] field_10710 = new class_2406[8];
    private static class_2411 field_10711 = new class_2411(null);
    private static class_2405 field_10712 = new class_2405(null);
    private static class_2413 field_10713 = new class_2413(null);
    private static class_2414 field_10714 = new class_2414(null);
    private static class_2412 field_10715 = new class_2412(null);
    private static class_2415 field_10716 = new class_2415(null);
    private static class_2409 field_10717 = new class_2409(null);
    private static class_2420 field_10718 = new class_2420(null);
    private static class_2407 field_10719 = new class_2407(null);
    private static class_2417 field_10720 = new class_2417(null);
    private static class_2406 field_10721 = new class_2406(2977);
    /**
     * Stores the currently active texture
     */
    private static int activeTexture = 0;
    private static class_2421[] field_10723 = new class_2421[8];
    /**
     * Stores the shading mode
     */
    private static int modelShadeMode = 7425;
    private static class_2406 field_10725 = new class_2406(32826);
    private static class_2410 field_10726 = new class_2410(null);
    private static class_2408 field_10727 = new class_2408();
    private static class_4987 field_22410 = new class_4987(null);

    /**
     * Pushes the attribute stack
     */
    public static void pushLightingAttributes() {
        GL11.glPushAttrib(8256);
    }

    /**
     * Pops the attribute stack
     */
    public static void popAttributes() {
        GL11.glPopAttrib();
    }

    /**
     * Disables alpha testing
     */
    public static void disableAlphaTest() {
        field_10708.field_10729.method_9859();
    }

    /**
     * Enables alpha testing
     */
    public static void enableAlphaTest() {
        field_10708.field_10729.method_9861();
    }

    /**
     * Sets the alpha test function
     */
    public static void alphaFunc(int var0, float var1) {
        if (var0 != field_10708.field_10730 || var1 != field_10708.field_10731) {
            field_10708.field_10730 = var0;
            field_10708.field_10731 = var1;
            GL11.glAlphaFunc(var0, var1);
        }
    }

    /**
     * Enables lighting
     */
    public static void enableLighting() {
        field_10709.method_9861();
    }

    /**
     * Disables lighting
     */
    public static void disableLighting() {
        field_10709.method_9859();
    }

    /**
     * Enables lighting for a certain element
     */
    public static void enableLight(int var0) {
        field_10710[var0].method_9861();
    }

    /**
     * Disables lighting for a certain element
     */
    public static void disableLight(int var0) {
        field_10710[var0].method_9859();
    }

    /**
     * Enables tracking of the current color by the material color
     */
    public static void enableColorMaterial() {
        field_10711.field_10752.method_9861();
    }

    /**
     * Disables tracking of the current color by the material color
     */
    public static void disableColorMaterial() {
        field_10711.field_10752.method_9859();
    }

    /**
     * Causes a material color to track the current color
     */
    public static void colorMaterial(int var0, int var1) {
        if (var0 != field_10711.field_10753 || var1 != field_10711.field_10754) {
            field_10711.field_10753 = var0;
            field_10711.field_10754 = var1;
            GL11.glColorMaterial(var0, var1);
        }
    }

    /**
     * Disables depth testing
     */
    public static void disableDepthTest() {
        field_10713.field_10757.method_9859();
    }

    /**
     * Enables depth testing
     */
    public static void enableDepthTest() {
        field_10713.field_10757.method_9861();
    }

    /**
     * Sets the value used for depth buffer comparisons
     */
    public static void depthFunc(int var0) {
        if (var0 != field_10713.field_10759) {
            field_10713.field_10759 = var0;
            GL11.glDepthFunc(var0);
        }
    }

    /**
     * Enables or disables writing into the depth buffer
     */
    public static void depthMask(boolean var0) {
        if (var0 != field_10713.field_10758) {
            field_10713.field_10758 = var0;
            GL11.glDepthMask(var0);
        }
    }

    /**
     * Enables implementing transparency within objects
     */
    public static void disableBlend() {
        field_10712.field_10732.method_9859();
    }

    /**
     * Disables implementing transparency within objects
     */
    public static void enableBlend() {
        field_10712.field_10732.method_9861();
    }

    /**
     * Sets pixel arithmetic
     */
    public static void blendFunc(int var0, int var1) {
        if (var0 != field_10712.field_10733 || var1 != field_10712.field_10734) {
            field_10712.field_10733 = var0;
            field_10712.field_10734 = var1;
            GL11.glBlendFunc(var0, var1);
        }
    }

    /**
     * Sets pixel arithmetic for RGB and alpha components separately
     */
    public static void blendFuncSeparate(int var0, int var1, int var2, int var3) {
        if (var0 != field_10712.field_10733 || var1 != field_10712.field_10734 || var2 != field_10712.field_10735 || var3 != field_10712.field_10736) {
            field_10712.field_10733 = var0;
            field_10712.field_10734 = var1;
            field_10712.field_10735 = var2;
            field_10712.field_10736 = var3;
            GLX.glBlendFuncSeparate(var0, var1, var2, var3);
        }
    }

    /**
     * Enabled fog
     */
    public static void enableFog() {
        field_10714.field_10760.method_9861();
    }

    /**
     * Disables fog
     */
    public static void disableFog() {
        field_10714.field_10760.method_9859();
    }

    /**
     * Sets fog parameters
     */
    public static void fogMode(int var0) {
        if (var0 != field_10714.field_10761) {
            field_10714.field_10761 = var0;
            GL11.glFogi(2917, var0);
        }
    }

    /**
     * Sets fog parameters
     */
    public static void fogDensity(float var0) {
        if (var0 != field_10714.field_10762) {
            field_10714.field_10762 = var0;
            GL11.glFogf(2914, var0);
        }
    }

    /**
     * Sets fog parameters
     */
    public static void fogStart(float var0) {
        if (var0 != field_10714.field_10763) {
            field_10714.field_10763 = var0;
            GL11.glFogf(2915, var0);
        }
    }

    /**
     * Sets fog parameters
     */
    public static void fogEnd(float var0) {
        if (var0 != field_10714.field_10764) {
            field_10714.field_10764 = var0;
            GL11.glFogf(2916, var0);
        }
    }

    /**
     * Enables culling
     */
    public static void enableCull() {
        field_10715.field_10755.method_9861();
    }

    /**
     * Disables Culling
     */
    public static void disableCull() {
        field_10715.field_10755.method_9859();
    }

    /**
     * Sets whether front- or back-facing facets can be culled
     */
    public static void cullFace(int var0) {
        if (var0 != field_10715.field_10756) {
            field_10715.field_10756 = var0;
            GL11.glCullFace(var0);
        }
    }

    /**
     * Enables Polygon Offset
     */
    public static void enablePolyOffset() {
        field_10716.field_10765.method_9861();
    }

    /**
     * Disables Polygon offset
     */
    public static void disablePolyOffset() {
        field_10716.field_10765.method_9859();
    }

    /**
     * Sets the scale and units used to calculate depth values
     */
    public static void polygonOffset(float var0, float var1) {
        if (var0 != field_10716.field_10767 || var1 != field_10716.field_10768) {
            field_10716.field_10767 = var0;
            field_10716.field_10768 = var1;
            GL11.glPolygonOffset(var0, var1);
        }
    }

    /**
     * Enables color index rendering
     */
    public static void enableColorLogic() {
        field_10717.field_10746.method_9861();
    }

    /**
     * Disables color index rendering
     */
    public static void disableColorLogic() {
        field_10717.field_10746.method_9859();
    }

    /**
     * Sets a logical pixel operation for color index rendering
     */
    public static void logicOp(int var0) {
        if (var0 != field_10717.field_10747) {
            field_10717.field_10747 = var0;
            GL11.glLogicOp(var0);
        }
    }

    public static void method_9807(class_2418 var0) {
        method_9827(var0).field_10782.method_9861();
    }

    public static void method_9821(class_2418 var0) {
        method_9827(var0).field_10782.method_9859();
    }

    public static void method_9808(class_2418 var0, int var1) {
        class_2419 var2 = method_9827(var0);
        if (var1 != var2.field_10784) {
            var2.field_10784 = var1;
            GL11.glTexGeni(var2.field_10783, 9472, var1);
        }
    }

    public static void method_9809(class_2418 var0, int var1, FloatBuffer var2) {
        GL11.glTexGen(method_9827(var0).field_10783, var1, var2);
    }

    private static class_2419 method_9827(class_2418 var0) {
        switch (var0) {
            case S:
                return field_10718.field_10785;
            case T:
                return field_10718.field_10786;
            case R:
                return field_10718.field_10787;
            case Q:
                return field_10718.field_10788;
            default:
                return field_10718.field_10785;
        }
    }

    /**
     * Sets the active texture unit
     */
    public static void activeTexture(int var0) {
        if (activeTexture != var0 - GLX.textureUnit) {
            activeTexture = var0 - GLX.textureUnit;
            GLX.gl13ActiveTexture(var0);
        }
    }

    /**
     * Enables active texture units
     */
    public static void enableTexture() {
        field_10723[activeTexture].field_10789.method_9861();
    }

    /**
     * Disables active texture units
     */
    public static void disableTexture() {
        field_10723[activeTexture].field_10789.method_9859();
    }

    /**
     * Generates texture names
     */
    public static int getTexLevelParameter() {
        return GL11.glGenTextures();
    }

    /**
     * Deletes a certain specified texture
     */
    public static void deleteTexture(int var0) {
        GL11.glDeleteTextures(var0);

        for (class_2421 var4 : field_10723) {
            if (var4.field_10790 == var0) {
                var4.field_10790 = -1;
            }
        }
    }

    /**
     * Binds a certain specified texture to a texturing target
     */
    public static void bindTexture(int var0) {
        if (var0 != field_10723[activeTexture].field_10790) {
            field_10723[activeTexture].field_10790 = var0;
            GL11.glBindTexture(3553, var0);
        }
    }

    /**
     * Enables normalize
     */
    public static void enableNormalize() {
        field_10721.method_9861();
    }

    /**
     * Disables Normalize
     */
    public static void disableNormalize() {
        field_10721.method_9859();
    }

    /**
     * Sets shading mode as flat or smooth
     */
    public static void shadeModel(int var0) {
        if (var0 != modelShadeMode) {
            modelShadeMode = var0;
            GL11.glShadeModel(var0);
        }
    }

    /**
     * Enables rescale
     */
    public static void enableRescaleNormal() {
        field_10725.method_9861();
    }

    /**
     * Disables rescale
     */
    public static void disableRescaleNormal() {
        field_10725.method_9859();
    }

    /**
     * Sets the viewport
     */
    public static void viewport(int var0, int var1, int var2, int var3) {
        if (var0 != field_22410.field_22411 || var1 != field_22410.field_22412 || var2 != field_22410.field_22413 || var3 != field_22410.field_22414) {
            field_22410.field_22411 = var0;
            field_22410.field_22412 = var1;
            field_22410.field_22413 = var2;
            field_22410.field_22414 = var3;
            GL11.glViewport(var0, var1, var2, var3);
        }
    }

    /**
     * Enables or Disables writing of frame buffer color components
     */
    public static void colorMask(boolean var0, boolean var1, boolean var2, boolean var3) {
        if (var0 != field_10726.field_10748 || var1 != field_10726.field_10749 || var2 != field_10726.field_10750 || var3 != field_10726.field_10751) {
            field_10726.field_10748 = var0;
            field_10726.field_10749 = var1;
            field_10726.field_10750 = var2;
            field_10726.field_10751 = var3;
            GL11.glColorMask(var0, var1, var2, var3);
        }
    }

    /**
     * Sets the clear value for the depth buffer
     */
    public static void clearDepth(double var0) {
        if (var0 != field_10719.field_10739) {
            field_10719.field_10739 = var0;
            GL11.glClearDepth(var0);
        }
    }

    /**
     * Sets clear values for the color buffers
     */
    public static void clearColor(float var0, float var1, float var2, float var3) {
        if (var0 != field_10719.field_10740.field_10742
            || var1 != field_10719.field_10740.field_10743
            || var2 != field_10719.field_10740.field_10744
            || var3 != field_10719.field_10740.field_10745) {
            field_10719.field_10740.field_10742 = var0;
            field_10719.field_10740.field_10743 = var1;
            field_10719.field_10740.field_10744 = var2;
            field_10719.field_10740.field_10745 = var3;
            GL11.glClearColor(var0, var1, var2, var3);
        }
    }

    /**
     * Clears buffers to preset values
     */
    public static void clear(int var0) {
        GL11.glClear(var0);
    }

    /**
     * Allows specifying which matrix is the current matrix
     */
    public static void matrixMode(int var0) {
        GL11.glMatrixMode(var0);
    }

    /**
     * Replaces the current matrix with the identity matrix
     */
    public static void loadIdentity() {
        GL11.glLoadIdentity();
    }

    /**
     * Pushes the current matrix stack
     */
    public static void pushMatrix() {
        GL11.glPushMatrix();
    }

    /**
     * Pops the current matrix stack
     */
    public static void popMatrix() {
        GL11.glPopMatrix();
    }

    /**
     * Gets a float for a float buffer
     */
    public static void getFloat(int var0, FloatBuffer var1) {
        GL11.glGetFloat(var0, var1);
    }

    /**
     * Multiplies the current matrix with an orthographic matrix
     */
    public static void ortho(double var0, double var2, double var4, double var6, double var8, double var10) {
        GL11.glOrtho(var0, var2, var4, var6, var8, var10);
    }

    /**
     * Multiplies the current matrix by a rotation matrix
     */
    public static void rotate(float var0, float var1, float var2, float var3) {
        GL11.glRotatef(var0, var1, var2, var3);
    }

    /**
     * Multiplies the current matrix by a general scaling matrix
     */
    public static void scale(float var0, float var1, float var2) {
        GL11.glScalef(var0, var1, var2);
    }

    /**
     * Multiplies the current matrix by a general scaling matrix
     */
    public static void scale(double var0, double var2, double var4) {
        GL11.glScaled(var0, var2, var4);
    }

    /**
     * Multiplies the current matrix by a translation matrix
     */
    public static void translate(float var0, float var1, float var2) {
        GL11.glTranslatef(var0, var1, var2);
    }

    /**
     * Multiplies the current matrix by a translation matrix
     */
    public static void translate(double var0, double var2, double var4) {
        GL11.glTranslated(var0, var2, var4);
    }

    /**
     * Multiplies the current matrix with the specified matrix
     */
    public static void multiMatrix(FloatBuffer var0) {
        GL11.glMultMatrix(var0);
    }

    /**
     * Sets the current color
     */
    public static void color(float var0, float var1, float var2, float var3) {
        if (var0 != field_10727.field_10742 || var1 != field_10727.field_10743 || var2 != field_10727.field_10744 || var3 != field_10727.field_10745) {
            field_10727.field_10742 = var0;
            field_10727.field_10743 = var1;
            field_10727.field_10744 = var2;
            field_10727.field_10745 = var3;
            GL11.glColor4f(var0, var1, var2, var3);
        }
    }

    /**
     * Sets the current color without alpha
     */
    public static void color(float var0, float var1, float var2) {
        color(var0, var1, var2, 1.0F);
    }

    /**
     * Clears the current color
     */
    public static void clearColor() {
        field_10727.field_10742 = field_10727.field_10743 = field_10727.field_10744 = field_10727.field_10745 = -1.0F;
    }

    /**
     * Executes a display list
     */
    public static void callList(int var0) {
        GL11.glCallList(var0);
    }

    static {
        for (int var0 = 0; var0 < 8; var0++) {
            field_10710[var0] = new class_2406(16384 + var0);
        }

        for (int var1 = 0; var1 < 8; var1++) {
            field_10723[var1] = new class_2421(null);
        }
    }
}

