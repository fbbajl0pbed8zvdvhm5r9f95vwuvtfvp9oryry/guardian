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

    private BlendMode(boolean bl, boolean bl2, int i, int j, int k, int l, int m) {
        this.separateBlend = bl;
        this.srcColorFactor = i;
        this.dstColorFactor = j;
        this.srcAlphaFactor = k;
        this.dstAlphaFactor = l;
        this.opaque = bl2;
        this.blendFunc = m;
    }

    public BlendMode() {
        this(false, true, 1, 0, 1, 0, 32774);
    }

    public BlendMode(int i, int j, int k) {
        this(false, false, i, j, i, j, k);
    }

    public BlendMode(int i, int j, int k, int l, int m) {
        this(true, false, i, j, k, l, m);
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
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (!(object instanceof BlendMode)) {
            return false;
        } else {
            BlendMode blendMode = (BlendMode)object;
            if (this.blendFunc != blendMode.blendFunc) {
                return false;
            } else if (this.dstAlphaFactor != blendMode.dstAlphaFactor) {
                return false;
            } else if (this.dstColorFactor != blendMode.dstColorFactor) {
                return false;
            } else if (this.opaque != blendMode.opaque) {
                return false;
            } else if (this.separateBlend != blendMode.separateBlend) {
                return false;
            } else {
                return this.srcAlphaFactor != blendMode.srcAlphaFactor ? false : this.srcColorFactor == blendMode.srcColorFactor;
            }
        }
    }

    @Override
    public int hashCode() {
        int i = this.srcColorFactor;
        i = 31 * i + this.srcAlphaFactor;
        i = 31 * i + this.dstColorFactor;
        i = 31 * i + this.dstAlphaFactor;
        i = 31 * i + this.blendFunc;
        i = 31 * i + (this.separateBlend ? 1 : 0);
        return 31 * i + (this.opaque ? 1 : 0);
    }

    public boolean isOpaque() {
        return this.opaque;
    }

    public static BlendMode fromJson(JsonObject jsonObject) {
        if (jsonObject == null) {
            return new BlendMode();
        }

        int i = 32774;
        int j = 1;
        int k = 0;
        int l = 1;
        int m = 0;
        boolean bl = true;
        boolean bl2 = false;
        if (JsonUtils.hasString(jsonObject, "func")) {
            i = stringToBlendFunc(jsonObject.get("func").getAsString());
            if (i != 32774) {
                bl = false;
            }
        }

        if (JsonUtils.hasString(jsonObject, "srcrgb")) {
            j = stringToBlendFactor(jsonObject.get("srcrgb").getAsString());
            if (j != 1) {
                bl = false;
            }
        }

        if (JsonUtils.hasString(jsonObject, "dstrgb")) {
            k = stringToBlendFactor(jsonObject.get("dstrgb").getAsString());
            if (k != 0) {
                bl = false;
            }
        }

        if (JsonUtils.hasString(jsonObject, "srcalpha")) {
            l = stringToBlendFactor(jsonObject.get("srcalpha").getAsString());
            if (l != 1) {
                bl = false;
            }

            bl2 = true;
        }

        if (JsonUtils.hasString(jsonObject, "dstalpha")) {
            m = stringToBlendFactor(jsonObject.get("dstalpha").getAsString());
            if (m != 0) {
                bl = false;
            }

            bl2 = true;
        }

        if (bl) {
            return new BlendMode();
        } else {
            return bl2 ? new BlendMode(j, k, l, m, i) : new BlendMode(j, k, i);
        }
    }

    private static int stringToBlendFunc(String string) {
        String string2 = string.trim().toLowerCase();
        if (string2.equals("add")) {
            return 32774;
        } else if (string2.equals("subtract")) {
            return 32778;
        } else if (string2.equals("reversesubtract")) {
            return 32779;
        } else if (string2.equals("reverse_subtract")) {
            return 32779;
        } else if (string2.equals("min")) {
            return 32775;
        } else {
            return string2.equals("max") ? 32776 : 32774;
        }
    }

    private static int stringToBlendFactor(String string) {
        String string2 = string.trim().toLowerCase();
        string2 = string2.replaceAll("_", "");
        string2 = string2.replaceAll("one", "1");
        string2 = string2.replaceAll("zero", "0");
        string2 = string2.replaceAll("minus", "-");
        if (string2.equals("0")) {
            return 0;
        } else if (string2.equals("1")) {
            return 1;
        } else if (string2.equals("srccolor")) {
            return 768;
        } else if (string2.equals("1-srccolor")) {
            return 769;
        } else if (string2.equals("dstcolor")) {
            return 774;
        } else if (string2.equals("1-dstcolor")) {
            return 775;
        } else if (string2.equals("srcalpha")) {
            return 770;
        } else if (string2.equals("1-srcalpha")) {
            return 771;
        } else if (string2.equals("dstalpha")) {
            return 772;
        } else {
            return string2.equals("1-dstalpha") ? 773 : -1;
        }
    }
}

