package net.minecraft.client.render.platform;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.main.RunArgs;
import net.minecraft.client.options.GameOptions;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.PointerBuffer;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWMonitorCallback;

@Environment(EnvType.CLIENT)
public final class ScreenManager implements AutoCloseable {
    private final Minecraft minecraft;
    private final Map<Long, Monitor> monitors = Maps.newHashMap();
    private final Map<Long, Window> windows = Maps.newHashMap();
    private final Map<Window, Monitor> monitorsByWindow = Maps.newHashMap();

    public ScreenManager(Minecraft minecraft) {
        this.minecraft = minecraft;
        if (!GLFW.glfwInit()) {
            throw new IllegalStateException("Failed to initialize GLFW");
        }

        GLFW.glfwSetMonitorCallback(this::onMonitorChange);
        PointerBuffer pointerBuffer = GLFW.glfwGetMonitors();

        for (int i = 0; i < pointerBuffer.limit(); i++) {
            long l = pointerBuffer.get(i);
            this.monitors.put(l, new Monitor(this, l));
        }
    }

    private void onMonitorChange(long l, int i) {
        if (i == 262145) {
            this.monitors.put(l, new Monitor(this, l));
        } else if (i == 262146) {
            this.monitors.remove(l);
        }
    }

    public Monitor getMonitor(long l) {
        return this.monitors.get(l);
    }

    public Monitor findBestMonitor(Window window) {
        long l = GLFW.glfwGetWindowMonitor(window.getWindow());
        if (l != 0L) {
            return this.monitors.get(l);
        }

        Monitor monitor = this.monitors.values().iterator().next();
        int i = -1;
        int j = window.getX();
        int k = j + window.getScreenWidth();
        int m = window.getY();
        int n = m + window.getScreenHeight();

        for (Monitor monitor2 : this.monitors.values()) {
            int o = monitor2.getX();
            int p = o + monitor2.getCurrentMode().getWidth();
            int q = monitor2.getY();
            int r = q + monitor2.getCurrentMode().getHeight();
            int s = MathHelper.clamp(j, o, p);
            int t = MathHelper.clamp(k, o, p);
            int u = MathHelper.clamp(m, q, r);
            int v = MathHelper.clamp(n, q, r);
            int w = Math.max(0, t - s);
            int x = Math.max(0, v - u);
            int y = w * x;
            if (y > i) {
                monitor = monitor2;
                i = y;
            }
        }

        if (monitor != this.monitorsByWindow.get(window)) {
            this.monitorsByWindow.put(window, monitor);
            GameOptions.Option.FULLSCREEN_RESOLUTION.setMax(monitor.getModeCount());
        }

        return monitor;
    }

    public Window newWindow(RunArgs.Display display, String string) {
        return new Window(this.minecraft, this, display, string);
    }

    @Override
    public void close() {
        GLFWMonitorCallback gLFWMonitorCallback = GLFW.glfwSetMonitorCallback(null);
        if (gLFWMonitorCallback != null) {
            gLFWMonitorCallback.free();
        }
    }
}

