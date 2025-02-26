package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.ARBDirectStateAccess;

@Environment(EnvType.CLIENT)
public class class_10873 implements class_10874 {
    @Override
    public int method_68431() {
        return ARBDirectStateAccess.glCreateFramebuffers();
    }

    @Override
    public void method_68432(int i, int j, int k, int l) {
        ARBDirectStateAccess.glNamedFramebufferTexture(i, 36064, j, l);
        ARBDirectStateAccess.glNamedFramebufferTexture(i, 36096, k, l);
    }
}

