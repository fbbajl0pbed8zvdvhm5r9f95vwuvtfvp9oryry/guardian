package com.mojang.blaze3d.shaders;

import com.mojang.blaze3d.platform.GLX;
import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_88999172;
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

    public void releaseProgram(C_88999172 c_88999172) {
        c_88999172.getFragmentProgram().close();
        c_88999172.getVertexProgram().close();
        GLX.deleteProgram(c_88999172.getId());
    }

    public int createProgram() throws IOException {
        int i = GLX.createProgram();
        if (i <= 0) {
            throw new IOException("Could not create shader program (returned program ID " + i + ")");
        } else {
            return i;
        }
    }

    public void linkProgram(C_88999172 c_88999172) throws IOException {
        c_88999172.getFragmentProgram().attachToEffect(c_88999172);
        c_88999172.getVertexProgram().attachToEffect(c_88999172);
        GLX.linkProgram(c_88999172.getId());
        int i = GLX.getProgram(c_88999172.getId(), GLX.f_50374961);
        if (i == 0) {
            LOGGER.warn(
                "Error encountered when linking program containing VS {} and FS {}. Log output:",
                c_88999172.getVertexProgram().getName(),
                c_88999172.getFragmentProgram().getName()
            );
            LOGGER.warn(GLX.getProgramInfoLog(c_88999172.getId(), 32768));
        }
    }
}

