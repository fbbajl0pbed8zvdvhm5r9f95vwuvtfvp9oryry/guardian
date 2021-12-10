package com.mojang.blaze3d.platform;

import ca.weblite.objc.NSObject;
import com.sun.jna.Pointer;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.glfw.GLFWNativeCocoa;

@Environment(EnvType.CLIENT)
public class MacosUtil {
    private static final int NS_FULL_SCREEN_WINDOW_MASK = 16384;

    public static void toggleFullscreen(long windowId) {
        getNsWindow(windowId).filter(MacosUtil::isInKioskMode).ifPresent(MacosUtil::toggleFullscreen);
    }

    private static Optional<NSObject> getNsWindow(long windowId) {
        long l = GLFWNativeCocoa.glfwGetCocoaWindow(windowId);
        return l != 0L ? Optional.of(new NSObject(new Pointer(l))) : Optional.empty();
    }

    private static boolean isInKioskMode(NSObject window) {
        return ((Long)window.sendRaw("styleMask") & 16384L) == 16384L;
    }

    private static void toggleFullscreen(NSObject window) {
        window.send("toggleFullScreen:");
    }
}

