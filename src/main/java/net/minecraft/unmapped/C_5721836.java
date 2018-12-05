package net.minecraft.unmapped;

import java.nio.Buffer;
import java.nio.ByteBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.glfw.GLFWErrorCallbackI;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class C_5721836 {
    private final ByteBuffer f_2691359 = ByteBuffer.allocateDirect(1024);

    public String m_3274570(long l, GLFWErrorCallbackI gLFWErrorCallbackI) {
        GLFWErrorCallback gLFWErrorCallback = GLFW.glfwSetErrorCallback(gLFWErrorCallbackI);
        String string = GLFW.glfwGetClipboardString(l);
        string = string != null ? SharedConstants.m_1029670(string) : "";
        GLFWErrorCallback gLFWErrorCallback2 = GLFW.glfwSetErrorCallback(gLFWErrorCallback);
        if (gLFWErrorCallback2 != null) {
            gLFWErrorCallback2.free();
        }

        return string;
    }

    private void m_9974002(long l, ByteBuffer byteBuffer, String string) {
        MemoryUtil.memUTF8(string, true, byteBuffer);
        GLFW.glfwSetClipboardString(l, byteBuffer);
    }

    public void m_5115583(long l, String string) {
        int i = MemoryUtil.memLengthUTF8(string, true);
        if (i < this.f_2691359.capacity()) {
            this.m_9974002(l, this.f_2691359, string);
            ((Buffer)this.f_2691359).clear();
        } else {
            ByteBuffer byteBuffer = ByteBuffer.allocateDirect(i);
            this.m_9974002(l, byteBuffer, string);
        }
    }
}

