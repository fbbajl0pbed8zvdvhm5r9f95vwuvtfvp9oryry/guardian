package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class C_2847524 {
    public static void m_1679265() {
        MemoryUtil.memSet(0L, 0, 1L);
    }

    public static double m_7686131() {
        return GLFW.glfwGetTime();
    }
}

