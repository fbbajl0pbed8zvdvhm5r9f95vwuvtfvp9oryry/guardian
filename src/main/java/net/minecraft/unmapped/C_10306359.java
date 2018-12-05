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
public class C_10306359 {
    private final ByteBuffer f_06962652 = ByteBuffer.allocateDirect(1024);

    public String m_42617832(long l, GLFWErrorCallbackI gLFWErrorCallbackI) {
        GLFWErrorCallback gLFWErrorCallback = GLFW.glfwSetErrorCallback(gLFWErrorCallbackI);
        String string = GLFW.glfwGetClipboardString(l);
        string = string != null ? SharedConstants.m_54343197(string) : "";
        GLFWErrorCallback gLFWErrorCallback2 = GLFW.glfwSetErrorCallback(gLFWErrorCallback);
        if (gLFWErrorCallback2 != null) {
            gLFWErrorCallback2.free();
        }

        return string;
    }

    private void m_55598942(long l, ByteBuffer byteBuffer, String string) {
        MemoryUtil.memUTF8(string, true, byteBuffer);
        GLFW.glfwSetClipboardString(l, byteBuffer);
    }

    public void m_36248683(long l, String string) {
        int i = MemoryUtil.memLengthUTF8(string, true);
        if (i < this.f_06962652.capacity()) {
            this.m_55598942(l, this.f_06962652, string);
            ((Buffer)this.f_06962652).clear();
        } else {
            ByteBuffer byteBuffer = ByteBuffer.allocateDirect(i);
            this.m_55598942(l, byteBuffer, string);
        }
    }
}

