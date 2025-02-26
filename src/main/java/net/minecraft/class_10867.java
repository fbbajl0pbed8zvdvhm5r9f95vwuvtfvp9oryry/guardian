package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.ShaderPipeline;
import net.minecraft.client.gl.ShaderProgram;

@Environment(EnvType.CLIENT)
public record class_10867(ShaderPipeline info, ShaderProgram program) implements class_10878 {
    @Override
    public boolean method_68422(String string) {
        return this.program.getUniform(string) != null;
    }

    @Override
    public boolean method_68421() {
        return this.program != ShaderProgram.INVALID;
    }
}

