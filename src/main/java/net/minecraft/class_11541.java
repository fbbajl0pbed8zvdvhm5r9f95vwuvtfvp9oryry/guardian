package net.minecraft;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.systems.GpuDevice;
import java.lang.ref.WeakReference;
import java.util.Locale;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_11541 {
    @Nullable
    private static class_11541 field_61070;
    private final WeakReference<GpuDevice> field_61071;
    private final boolean field_61072;

    private class_11541(GpuDevice gpuDevice) {
        this.field_61071 = new WeakReference<>(gpuDevice);
        this.field_61072 = method_72244(gpuDevice);
    }

    public static class_11541 method_72243(GpuDevice gpuDevice) {
        class_11541 lvt1 = field_61070;
        if (lvt1 == null || lvt1.field_61071.get() != gpuDevice) {
            field_61070 = lvt1 = new class_11541(gpuDevice);
        }

        return lvt1;
    }

    public boolean method_72242() {
        return this.field_61072;
    }

    private static boolean method_72244(GpuDevice gpuDevice) {
        String string = GLX._getCpuInfo().toLowerCase(Locale.ROOT);
        if (!string.contains("intel")) {
            return false;
        }

        return switch (gpuDevice.getRenderer()) {
            case "Intel(R) HD Graphics Gen11" -> true;
            case "Intel(R) UHD Graphics" -> string.contains("i3-1005g1")
                || string.contains("i5-1035g1")
                || string.contains("i3-l13g4")
                || string.contains("i5-l16g7")
                || string.contains("atom") && string.contains("x6413e")
                || string.contains("celeron") && (string.contains("n6210") || string.contains("j6412"))
                || string.contains("atom") && (string.contains("x6425re") || string.contains("x6425e"))
                || string.contains("celeron") && (string.contains("n4500") || string.contains("n4505") || string.contains("n5095"))
                || string.contains("celeron") && (string.contains("n5100") || string.contains("n5105"))
                || string.contains("pentium(r) silver") && (string.contains("n6000") || string.contains("n6005"));
            case "Intel(R) Iris(R) Plus Graphics" -> string.contains("i5-1035g4")
                || string.contains("i5-1035g7")
                || string.contains("i5-1038ng7")
                || string.contains("i7-1065g7");
            default -> false;
        };
    }
}

