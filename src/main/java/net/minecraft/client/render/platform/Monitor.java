package net.minecraft.client.render.platform;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWVidMode;
import org.lwjgl.glfw.GLFWVidMode.Buffer;

@Environment(EnvType.CLIENT)
public final class Monitor {
    private final ScreenManager screenManager;
    private final long monitor;
    private final List<VideoMode> videoModes;
    private VideoMode currentMode;
    private int x;
    private int y;

    public Monitor(ScreenManager screenManager, long l) {
        this.screenManager = screenManager;
        this.monitor = l;
        this.videoModes = Lists.newArrayList();
        this.refreshVideoModes();
    }

    public void refreshVideoModes() {
        this.videoModes.clear();
        Buffer buffer = GLFW.glfwGetVideoModes(this.monitor);

        for (int i = 0; i < buffer.limit(); i++) {
            buffer.position(i);
            VideoMode videoMode = new VideoMode(buffer);
            if (videoMode.getRedBits() >= 8 && videoMode.getGreenBits() >= 8 && videoMode.getBlueBits() >= 8) {
                this.videoModes.add(videoMode);
            }
        }

        int[] is = new int[1];
        int[] js = new int[1];
        GLFW.glfwGetMonitorPos(this.monitor, is, js);
        this.x = is[0];
        this.y = js[0];
        GLFWVidMode gLFWVidMode = GLFW.glfwGetVideoMode(this.monitor);
        this.currentMode = new VideoMode(gLFWVidMode);
    }

    public VideoMode getPreferredVideoMode(Optional<VideoMode> optional) {
        if (optional.isPresent()) {
            VideoMode videoMode = optional.get();

            for (VideoMode videoMode2 : Lists.reverse(this.videoModes)) {
                if (videoMode2.equals(videoMode)) {
                    return videoMode2;
                }
            }
        }

        return this.getCurrentMode();
    }

    public int getPreferredVideoModeIndex(Optional<VideoMode> optional) {
        if (optional.isPresent()) {
            VideoMode videoMode = optional.get();

            for (int i = this.videoModes.size() - 1; i >= 0; i--) {
                if (videoMode.equals(this.videoModes.get(i))) {
                    return i;
                }
            }
        }

        return this.videoModes.indexOf(this.getCurrentMode());
    }

    public VideoMode getCurrentMode() {
        return this.currentMode;
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public VideoMode getMode(int i) {
        return this.videoModes.get(i);
    }

    public int getModeCount() {
        return this.videoModes.size();
    }

    public long getMonitor() {
        return this.monitor;
    }

    @Override
    public String toString() {
        return String.format("Monitor[%s %sx%s %s]", this.monitor, this.x, this.y, this.currentMode);
    }
}

