package com.mojang.blaze3d;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.systems.GpuDevice;
import java.lang.ref.WeakReference;
import java.util.Locale;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class GraphicsWorkarounds {
    @Nullable
    private static GraphicsWorkarounds instance;
    private final WeakReference<GpuDevice> gpuDevice;
    private final boolean alwaysCreateFreshImmediateBuffer;

    private GraphicsWorkarounds(GpuDevice gpuDevice) {
        this.gpuDevice = new WeakReference<>(gpuDevice);
        this.alwaysCreateFreshImmediateBuffer = isIntelGen11(gpuDevice);
    }

    public static GraphicsWorkarounds get(GpuDevice gpuDevice) {
        GraphicsWorkarounds graphicsWorkarounds = instance;
        if (graphicsWorkarounds == null || graphicsWorkarounds.gpuDevice.get() != gpuDevice) {
            instance = graphicsWorkarounds = new GraphicsWorkarounds(gpuDevice);
        }

        return graphicsWorkarounds;
    }

    public boolean alwaysCreateFreshImmediateBuffer() {
        return this.alwaysCreateFreshImmediateBuffer;
    }

    private static boolean isIntelGen11(GpuDevice gpuDevice) {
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

