package net.minecraft.util;

import net.minecraft.util.math.MathHelper;

public enum EntityBoundaryEnum {
    SIZE_1,
    SIZE_2,
    SIZE_3,
    SIZE_4,
    SIZE_5,
    SIZE_6;

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public int method_2565(double var1) {
        double var3 = var1 - (MathHelper.floor(var1) + 0.5);
        switch (this) {
            case SIZE_1:
                return (var3 < 0.0 ? !(var3 < -0.3125) : !(var3 < 0.3125)) ? MathHelper.floor(var1 * 32.0) : MathHelper.ceil(var1 * 32.0);
            case SIZE_2:
                if (var3 < 0.0 ? !(var3 < -0.3125) : !(var3 < 0.3125)) {
                    return MathHelper.ceil(var1 * 32.0);
                }

                return MathHelper.floor(var1 * 32.0);
            case SIZE_3:
                if (var3 > 0.0) {
                    return MathHelper.floor(var1 * 32.0);
                }

                return MathHelper.ceil(var1 * 32.0);
            case SIZE_4:
                if (var3 < 0.0 ? !(var3 < -0.1875) : !(var3 < 0.1875)) {
                    return MathHelper.floor(var1 * 32.0);
                }

                return MathHelper.ceil(var1 * 32.0);
            case SIZE_5:
                if (var3 < 0.0 ? !(var3 < -0.1875) : !(var3 < 0.1875)) {
                    return MathHelper.ceil(var1 * 32.0);
                }

                return MathHelper.floor(var1 * 32.0);
            case SIZE_6:
            default:
                return var3 > 0.0 ? MathHelper.ceil(var1 * 32.0) : MathHelper.floor(var1 * 32.0);
        }
    }
}

