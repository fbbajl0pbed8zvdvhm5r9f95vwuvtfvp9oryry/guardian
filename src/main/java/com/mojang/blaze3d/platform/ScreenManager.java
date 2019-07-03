package com.mojang.blaze3d.platform;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_6915064;
import org.lwjgl.PointerBuffer;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWMonitorCallback;

@Environment(EnvType.CLIENT)
public class ScreenManager {
    private final Long2ObjectMap<Monitor> monitors = new Long2ObjectOpenHashMap<>();
    private final C_6915064 minecraft;

    public ScreenManager(C_6915064 c_6915064) {
        this.minecraft = c_6915064;
        GLFW.glfwSetMonitorCallback(this::onMonitorChange);
        PointerBuffer pointerBuffer = GLFW.glfwGetMonitors();
        if (pointerBuffer != null) {
            for (int i = 0; i < pointerBuffer.limit(); i++) {
                long l = pointerBuffer.get(i);
                this.monitors.put(l, c_6915064.createMonitor(l));
            }
        }
    }

    private void onMonitorChange(long l, int i) {
        if (i == 262145) {
            this.monitors.put(l, this.minecraft.createMonitor(l));
        } else if (i == 262146) {
            this.monitors.remove(l);
        }
    }

    @Nullable
    public Monitor getMonitor(long l) {
        return this.monitors.get(l);
    }

    @Nullable
    public Monitor findBestMonitor(Window window) {
        long l = GLFW.glfwGetWindowMonitor(window.getWindow());
        if (l != 0L) {
            return this.getMonitor(l);
        }

        int i = window.getY();
        int j = i + window.getScreenWidth();
        int k = window.getX();
        int m = k + window.getScreenHeight();
        int n = -1;
        Monitor monitor = null;

        for (Monitor monitor2 : this.monitors.values()) {
            int o = monitor2.getX();
            int p = o + monitor2.getCurrentMode().getWidth();
            int q = monitor2.getY();
            int r = q + monitor2.getCurrentMode().getHeight();
            int s = m_3851170(i, o, p);
            int t = m_3851170(j, o, p);
            int u = m_3851170(k, q, r);
            int v = m_3851170(m, q, r);
            int w = Math.max(0, t - s);
            int x = Math.max(0, v - u);
            int y = w * x;
            if (y > n) {
                monitor = monitor2;
                n = y;
            }
        }

        return monitor;
    }

    public static int m_3851170(int i, int j, int k) {
        if (i < j) {
            return j;
        } else {
            return i > k ? k : i;
        }
    }

    public void shutdown() {
        GLFWMonitorCallback gLFWMonitorCallback = GLFW.glfwSetMonitorCallback(null);
        if (gLFWMonitorCallback != null) {
            gLFWMonitorCallback.free();
        }
    }
}

