package net.minecraft;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.systems.GpuDevice;
import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_11541 {
    private static final List<String> field_61073 = List.of(
        "i3-1000g1",
        "i3-1000g4",
        "i3-1000ng4",
        "i3-1005g1",
        "i3-l13g4",
        "i5-1030g4",
        "i5-1030g7",
        "i5-1030ng7",
        "i5-1034g1",
        "i5-1035g1",
        "i5-1035g4",
        "i5-1035g7",
        "i5-1038ng7",
        "i5-l16g7",
        "i7-1060g7",
        "i7-1060ng7",
        "i7-1065g7",
        "i7-1068g7",
        "i7-1068ng7"
    );
    private static final List<String> field_61074 = List.of("x6211e", "x6212re", "x6214re", "x6413e", "x6414re", "x6416re", "x6425e", "x6425re", "x6427fe");
    private static final List<String> field_61075 = List.of("j6412", "j6413", "n4500", "n4505", "n5095", "n5095a", "n5100", "n5105", "n6210", "n6211");
    private static final List<String> field_61076 = List.of("6805", "j6426", "n6415", "n6000", "n6005");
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
        String string2 = gpuDevice.getRenderer().toLowerCase(Locale.ROOT);
        if (!string.contains("intel") || !string2.contains("intel") || string2.contains("mesa")) {
            return false;
        } else if (string2.endsWith("gen11")) {
            return true;
        } else {
            return !string2.contains("uhd graphics") && !string2.contains("iris")
                ? false
                : string.contains("atom") && field_61074.stream().anyMatch(string::contains)
                    || string.contains("celeron") && field_61075.stream().anyMatch(string::contains)
                    || string.contains("pentium") && field_61076.stream().anyMatch(string::contains)
                    || field_61073.stream().anyMatch(string::contains);
        }
    }
}

