package net.minecraft.unmapped;

import com.mojang.blaze3d.shaders.Program;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface C_88999172 {
    int getId();

    void markDirty();

    Program getVertexProgram();

    Program getFragmentProgram();
}

