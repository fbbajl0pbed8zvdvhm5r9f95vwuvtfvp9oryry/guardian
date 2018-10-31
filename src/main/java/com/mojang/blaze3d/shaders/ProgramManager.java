package com.mojang.blaze3d.shaders;

import com.mojang.blaze3d.platform.GLX;
import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_2551831;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ProgramManager {
    private static final Logger LOGGER = LogManager.getLogger();
    private static ProgramManager instance;

    public static void createInstance() {
        instance = new ProgramManager();
    }

    public static ProgramManager getInstance() {
        return instance;
    }

    private ProgramManager() {
    }

    public void releaseProgram(C_2551831 c_2551831) {
        c_2551831.getFragmentProgram().close();
        c_2551831.getVertexProgram().close();
        GLX.glDeleteProgram(c_2551831.getId());
    }

    public int createProgram() throws IOException {
        int i = GLX.glCreateProgram();
        if (i <= 0) {
            throw new IOException("Could not create shader program (returned program ID " + i + ")");
        } else {
            return i;
        }
    }

    public void linkProgram(C_2551831 c_2551831) throws IOException {
        c_2551831.getFragmentProgram().attachToEffect(c_2551831);
        c_2551831.getVertexProgram().attachToEffect(c_2551831);
        GLX.glLinkProgram(c_2551831.getId());
        int i = GLX.glGetProgrami(c_2551831.getId(), GLX.GL_LINK_STATUS);
        if (i == 0) {
            LOGGER.warn(
                "Error encountered when linking program containing VS {} and FS {}. Log output:",
                c_2551831.getVertexProgram().getName(),
                c_2551831.getFragmentProgram().getName()
            );
            LOGGER.warn(GLX.glGetProgramInfoLog(c_2551831.getId(), 32768));
        }
    }
}

