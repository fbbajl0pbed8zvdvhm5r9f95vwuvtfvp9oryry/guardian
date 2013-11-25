package net.minecraft.client.render.shaders;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Effect;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.server.ChainedJsonException;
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

    public void releaseProgram(Effect var1) {
        var1.getFragmentProgram().close(var1);
        var1.getVertexProgram().close(var1);
        GLX.deleteProgram(var1.getId());
    }

    public int createProgram() {
        int var1 = GLX.createProgram();
        if (var1 <= 0) {
            throw new ChainedJsonException("Could not create shader program (returned program ID " + var1 + ")");
        } else {
            return var1;
        }
    }

    public void linkProgram(Effect var1) {
        var1.getFragmentProgram().attachToEffect(var1);
        var1.getVertexProgram().attachToEffect(var1);
        GLX.linkProgram(var1.getId());
        int var2 = GLX.getProgram(var1.getId(), GLX.GL_LINK_STATUS);
        if (var2 == 0) {
            LOGGER.warn(
                "Error encountered when linking program containing VS "
                    + var1.getVertexProgram().getName()
                    + " and FS "
                    + var1.getFragmentProgram().getName()
                    + ". Log output:"
            );
            LOGGER.warn(GLX.getProgramInfoLog(var1.getId(), 32768));
        }
    }
}

