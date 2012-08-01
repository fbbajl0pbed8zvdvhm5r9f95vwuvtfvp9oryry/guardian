package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GLContext;

@Environment(EnvType.CLIENT)
public class GLHelper {
    public static boolean supportsOcclusionQuery() {
        return GLContext.getCapabilities().GL_ARB_occlusion_query;
    }
}

