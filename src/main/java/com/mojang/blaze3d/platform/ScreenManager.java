package com.mojang.blaze3d.platform;

import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.PointerBuffer;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWMonitorCallback;

@Environment(EnvType.CLIENT)
public class ScreenManager {
    private final Long2ObjectMap<Monitor> monitors = new Long2ObjectOpenHashMap<>();
    private final MonitorCreator monitorCreator;

    public ScreenManager(MonitorCreator monitorCreator) {
        RenderSystem.assertThread(RenderSystem::isInInitPhase);
        this.monitorCreator = monitorCreator;
        GLFW.glfwSetMonitorCallback(this::onMonitorChange);
        PointerBuffer pointerBuffer = GLFW.glfwGetMonitors();
        if (pointerBuffer != null) {
            for (int i = 0; i < pointerBuffer.limit(); i++) {
                long l = pointerBuffer.get(i);
                this.monitors.put(l, monitorCreator.createMonitor(l));
            }
        }
    }

    private void onMonitorChange(long monitorID, int opCode) {
        RenderSystem.assertThread(RenderSystem::isOnRenderThread);
        if (opCode == 262145) {
            this.monitors.put(monitorID, this.monitorCreator.createMonitor(monitorID));
        } else if (opCode == 262146) {
            this.monitors.remove(monitorID);
        }
    }

    @Nullable
    public Monitor getMonitor(long monitorID) {
        RenderSystem.assertThread(RenderSystem::isInInitPhase);
        return this.monitors.get(monitorID);
    }

    @Nullable
    public Monitor findBestMonitor(Window window) {
        long l = GLFW.glfwGetWindowMonitor(window.getWindow());
        if (l != 0L) {
            return this.getMonitor(l);
        }

        int i = window.getX();
        int j = i + window.getScreenWidth();
        int k = window.getY();
        int m = k + window.getScreenHeight();
        int n = -1;
        Monitor monitor = null;

        for (Monitor monitor2 : this.monitors.values()) {
            int o = monitor2.getX();
            int p = o + monitor2.getCurrentMode().getWidth();
            int q = monitor2.getY();
            int r = q + monitor2.getCurrentMode().getHeight();
            int s = clamp(i, o, p);
            int t = clamp(j, o, p);
            int u = clamp(k, q, r);
            int v = clamp(m, q, r);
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

    public static int clamp(int value, int min, int max) {
        if (value < min) {
            return min;
        } else {
            return value > max ? max : value;
        }
    }

    public void shutdown() {
        RenderSystem.assertThread(RenderSystem::isOnRenderThread);
        GLFWMonitorCallback gLFWMonitorCallback = GLFW.glfwSetMonitorCallback(null);
        if (gLFWMonitorCallback != null) {
            gLFWMonitorCallback.free();
        }
    }
}

