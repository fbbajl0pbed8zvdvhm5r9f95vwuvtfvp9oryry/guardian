package net.minecraft.client.render.shaders;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Effect;
import net.minecraft.server.ChainedJsonException;
import org.lwjgl.opengl.GL20;

@Environment(EnvType.CLIENT)
public class ProgramManager {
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
        GL20.glDeleteProgram(var1.getId());
    }

    public int createProgram() {
        int var1 = GL20.glCreateProgram();
        if (var1 <= 0) {
            throw new ChainedJsonException("Could not create shader program (returned program ID " + var1 + ")");
        } else {
            return var1;
        }
    }

    public void linkProgram(Effect var1) {
        var1.getFragmentProgram().attachToEffect(var1);
        var1.getVertexProgram().attachToEffect(var1);
        GL20.glLinkProgram(var1.getId());
        int var2 = GL20.glGetProgrami(var1.getId(), 35714);
        if (var2 == 0) {
            Minecraft.getInstance()
                .getLogger()
                .warning(
                    "Error encountered when linking program containing VS "
                        + var1.getVertexProgram().getName()
                        + " and FS "
                        + var1.getFragmentProgram().getName()
                        + ". Log output:"
                );
            Minecraft.getInstance().getLogger().warning(GL20.glGetProgramInfoLog(var1.getId(), 32768));
        }
    }
}

