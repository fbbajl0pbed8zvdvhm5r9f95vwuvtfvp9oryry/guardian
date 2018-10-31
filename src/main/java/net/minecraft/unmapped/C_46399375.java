package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class C_46399375 {
    public static void m_16611480() {
        MemoryUtil.memSet(0L, 0, 1L);
    }

    public static double m_92937822() {
        return GLFW.glfwGetTime();
    }
}

