package net.minecraft.client.gl;

import com.mojang.blaze3d.platform.GLX;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class GlProgramManager {
    private static final Logger LOGGER = LogManager.getLogger();
    private static GlProgramManager instance;

    public static void newInstance() {
        instance = new GlProgramManager();
    }

    public static GlProgramManager getInstance() {
        return instance;
    }

    private GlProgramManager() {
    }

    public void destroyProgram(JsonGlProgram var1) {
        var1.getFsh().deleteShader(var1);
        var1.getVsh().deleteShader(var1);
        GLX.gl20DeleteProgram(var1.getProgramRef());
    }

    public int createProgram() {
        int var1 = GLX.gl20CreateProgram();
        if (var1 <= 0) {
            throw new ShaderParseException("Could not create shader program (returned program ID " + var1 + ")");
        } else {
            return var1;
        }
    }

    public void attachProgram(JsonGlProgram var1) {
        var1.getFsh().attachShader(var1);
        var1.getVsh().attachShader(var1);
        GLX.gl20LinkProgram(var1.getProgramRef());
        int var2 = GLX.gl20GetProgrami(var1.getProgramRef(), GLX.linkStatus);
        if (var2 == 0) {
            LOGGER.warn(
                "Error encountered when linking program containing VS " + var1.getVsh().getName() + " and FS " + var1.getFsh().getName() + ". Log output:"
            );
            LOGGER.warn(GLX.gl20GetProgramInfoLog(var1.getProgramRef(), 32768));
        }
    }
}

