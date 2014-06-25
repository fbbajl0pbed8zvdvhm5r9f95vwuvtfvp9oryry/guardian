package net.minecraft.client.render.shaders;

import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.util.JsonUtils;
import org.lwjgl.opengl.GL14;

@Environment(EnvType.CLIENT)
public class BlendMode {
    private static BlendMode lastApplied = null;
    private final int srcColorFactor;
    private final int srcAlphaFactor;
    private final int dstColorFactor;
    private final int dstAlphaFactor;
    private final int blendFunc;
    private final boolean separateBlend;
    private final boolean opaque;

    private BlendMode(boolean var1, boolean var2, int var3, int var4, int var5, int var6, int var7) {
        this.separateBlend = var1;
        this.srcColorFactor = var3;
        this.dstColorFactor = var4;
        this.srcAlphaFactor = var5;
        this.dstAlphaFactor = var6;
        this.opaque = var2;
        this.blendFunc = var7;
    }

    public BlendMode() {
        this(false, true, 1, 0, 1, 0, 32774);
    }

    public BlendMode(int var1, int var2, int var3) {
        this(false, false, var1, var2, var1, var2, var3);
    }

    public BlendMode(int var1, int var2, int var3, int var4, int var5) {
        this(true, false, var1, var2, var3, var4, var5);
    }

    public void apply() {
        if (!this.equals(lastApplied)) {
            if (lastApplied == null || this.opaque != lastApplied.isOpaque()) {
                lastApplied = this;
                if (this.opaque) {
                    GlStateManager.disableBlend();
                    return;
                }

                GlStateManager.enableBlend();
            }

            GL14.glBlendEquation(this.blendFunc);
            if (this.separateBlend) {
                GlStateManager.blendFuncSeparate(this.srcColorFactor, this.dstColorFactor, this.srcAlphaFactor, this.dstAlphaFactor);
            } else {
                GlStateManager.blendFunc(this.srcColorFactor, this.dstColorFactor);
            }
        }
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        } else if (!(var1 instanceof BlendMode)) {
            return false;
        } else {
            BlendMode var2 = (BlendMode)var1;
            if (this.blendFunc != var2.blendFunc) {
                return false;
            } else if (this.dstAlphaFactor != var2.dstAlphaFactor) {
                return false;
            } else if (this.dstColorFactor != var2.dstColorFactor) {
                return false;
            } else if (this.opaque != var2.opaque) {
                return false;
            } else if (this.separateBlend != var2.separateBlend) {
                return false;
            } else {
                return this.srcAlphaFactor != var2.srcAlphaFactor ? false : this.srcColorFactor == var2.srcColorFactor;
            }
        }
    }

    @Override
    public int hashCode() {
        int var1 = this.srcColorFactor;
        var1 = 31 * var1 + this.srcAlphaFactor;
        var1 = 31 * var1 + this.dstColorFactor;
        var1 = 31 * var1 + this.dstAlphaFactor;
        var1 = 31 * var1 + this.blendFunc;
        var1 = 31 * var1 + (this.separateBlend ? 1 : 0);
        return 31 * var1 + (this.opaque ? 1 : 0);
    }

    public boolean isOpaque() {
        return this.opaque;
    }

    public static BlendMode fromJson(JsonObject var0) {
        if (var0 == null) {
            return new BlendMode();
        }

        int var1 = 32774;
        int var2 = 1;
        int var3 = 0;
        int var4 = 1;
        int var5 = 0;
        boolean var6 = true;
        boolean var7 = false;
        if (JsonUtils.hasString(var0, "func")) {
            var1 = stringToBlendFunc(var0.get("func").getAsString());
            if (var1 != 32774) {
                var6 = false;
            }
        }

        if (JsonUtils.hasString(var0, "srcrgb")) {
            var2 = stringToBlendFactor(var0.get("srcrgb").getAsString());
            if (var2 != 1) {
                var6 = false;
            }
        }

        if (JsonUtils.hasString(var0, "dstrgb")) {
            var3 = stringToBlendFactor(var0.get("dstrgb").getAsString());
            if (var3 != 0) {
                var6 = false;
            }
        }

        if (JsonUtils.hasString(var0, "srcalpha")) {
            var4 = stringToBlendFactor(var0.get("srcalpha").getAsString());
            if (var4 != 1) {
                var6 = false;
            }

            var7 = true;
        }

        if (JsonUtils.hasString(var0, "dstalpha")) {
            var5 = stringToBlendFactor(var0.get("dstalpha").getAsString());
            if (var5 != 0) {
                var6 = false;
            }

            var7 = true;
        }

        if (var6) {
            return new BlendMode();
        } else {
            return var7 ? new BlendMode(var2, var3, var4, var5, var1) : new BlendMode(var2, var3, var1);
        }
    }

    private static int stringToBlendFunc(String var0) {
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

    private static int stringToBlendFactor(String var0) {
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

