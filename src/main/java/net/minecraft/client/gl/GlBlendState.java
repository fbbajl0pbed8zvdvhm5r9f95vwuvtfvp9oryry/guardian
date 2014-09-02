package net.minecraft.client.gl;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.JsonHelper;
import org.lwjgl.opengl.GL14;

@Environment(EnvType.CLIENT)
public class GlBlendState {
    private static GlBlendState activeBlendState = null;
    private final int srcRgb;
    private final int srcAlpha;
    private final int dstRgb;
    private final int dstAlpha;
    private final int func;
    private final boolean separateBlend;
    private final boolean blendDisabled;

    private GlBlendState(boolean var1, boolean var2, int var3, int var4, int var5, int var6, int var7) {
        this.separateBlend = var1;
        this.srcRgb = var3;
        this.dstRgb = var4;
        this.srcAlpha = var5;
        this.dstAlpha = var6;
        this.blendDisabled = var2;
        this.func = var7;
    }

    public GlBlendState() {
        this(false, true, 1, 0, 1, 0, 32774);
    }

    public GlBlendState(int var1, int var2, int var3) {
        this(false, false, var1, var2, var1, var2, var3);
    }

    public GlBlendState(int var1, int var2, int var3, int var4, int var5) {
        this(true, false, var1, var2, var3, var4, var5);
    }

    public void enable() {
        if (!this.equals(activeBlendState)) {
            if (activeBlendState == null || this.blendDisabled != activeBlendState.isBlendDisabled()) {
                activeBlendState = this;
                if (this.blendDisabled) {
                    GlStateManager.disableBlend();
                    return;
                }

                GlStateManager.enableBlend();
            }

            GL14.glBlendEquation(this.func);
            if (this.separateBlend) {
                GlStateManager.blendFuncSeparate(this.srcRgb, this.dstRgb, this.srcAlpha, this.dstAlpha);
            } else {
                GlStateManager.blendFunc(this.srcRgb, this.dstRgb);
            }
        }
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        } else if (!(var1 instanceof GlBlendState)) {
            return false;
        } else {
            GlBlendState var2 = (GlBlendState)var1;
            if (this.func != var2.func) {
                return false;
            } else if (this.dstAlpha != var2.dstAlpha) {
                return false;
            } else if (this.dstRgb != var2.dstRgb) {
                return false;
            } else if (this.blendDisabled != var2.blendDisabled) {
                return false;
            } else if (this.separateBlend != var2.separateBlend) {
                return false;
            } else {
                return this.srcAlpha != var2.srcAlpha ? false : this.srcRgb == var2.srcRgb;
            }
        }
    }

    @Override
    public int hashCode() {
        int var1 = this.srcRgb;
        var1 = 31 * var1 + this.srcAlpha;
        var1 = 31 * var1 + this.dstRgb;
        var1 = 31 * var1 + this.dstAlpha;
        var1 = 31 * var1 + this.func;
        var1 = 31 * var1 + (this.separateBlend ? 1 : 0);
        return 31 * var1 + (this.blendDisabled ? 1 : 0);
    }

    public boolean isBlendDisabled() {
        return this.blendDisabled;
    }

    public static GlBlendState deserializeBlendState(JsonObject var0) {
        if (var0 == null) {
            return new GlBlendState();
        }

        int var1 = 32774;
        int var2 = 1;
        int var3 = 0;
        int var4 = 1;
        int var5 = 0;
        boolean var6 = true;
        boolean var7 = false;
        if (JsonHelper.hasString(var0, "func")) {
            var1 = getFuncFromString(var0.get("func").getAsString());
            if (var1 != 32774) {
                var6 = false;
            }
        }

        if (JsonHelper.hasString(var0, "srcrgb")) {
            var2 = getComponentFromString(var0.get("srcrgb").getAsString());
            if (var2 != 1) {
                var6 = false;
            }
        }

        if (JsonHelper.hasString(var0, "dstrgb")) {
            var3 = getComponentFromString(var0.get("dstrgb").getAsString());
            if (var3 != 0) {
                var6 = false;
            }
        }

        if (JsonHelper.hasString(var0, "srcalpha")) {
            var4 = getComponentFromString(var0.get("srcalpha").getAsString());
            if (var4 != 1) {
                var6 = false;
            }

            var7 = true;
        }

        if (JsonHelper.hasString(var0, "dstalpha")) {
            var5 = getComponentFromString(var0.get("dstalpha").getAsString());
            if (var5 != 0) {
                var6 = false;
            }

            var7 = true;
        }

        if (var6) {
            return new GlBlendState();
        } else {
            return var7 ? new GlBlendState(var2, var3, var4, var5, var1) : new GlBlendState(var2, var3, var1);
        }
    }

    private static int getFuncFromString(String var0) {
        String var1 = var0.trim().toLowerCase();
        if (var1.equals("add")) {
            return 32774;
        } else if (var1.equals("subtract")) {
            return 32778;
        } else if (var1.equals("reversesubtract")) {
            return 32779;
        } else if (var1.equals("reverse_subtract")) {
            return 32779;
        } else if (var1.equals("min")) {
            return 32775;
        } else {
            return var1.equals("max") ? 32776 : 32774;
        }
    }

    private static int getComponentFromString(String var0) {
        String var1 = var0.trim().toLowerCase();
        var1 = var1.replaceAll("_", "");
        var1 = var1.replaceAll("one", "1");
        var1 = var1.replaceAll("zero", "0");
        var1 = var1.replaceAll("minus", "-");
        if (var1.equals("0")) {
            return 0;
        } else if (var1.equals("1")) {
            return 1;
        } else if (var1.equals("srccolor")) {
            return 768;
        } else if (var1.equals("1-srccolor")) {
            return 769;
        } else if (var1.equals("dstcolor")) {
            return 774;
        } else if (var1.equals("1-dstcolor")) {
            return 775;
        } else if (var1.equals("srcalpha")) {
            return 770;
        } else if (var1.equals("1-srcalpha")) {
            return 771;
        } else if (var1.equals("dstalpha")) {
            return 772;
        } else {
            return var1.equals("1-dstalpha") ? 773 : -1;
        }
    }
}

