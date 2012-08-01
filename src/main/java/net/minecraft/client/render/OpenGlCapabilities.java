package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GLContext;

@Environment(EnvType.CLIENT)
public class OpenGlCapabilities {
    public static boolean glArbOcclusionQuery() {
        return GLContext.getCapabilities().GL_ARB_occlusion_query;
    }
}

