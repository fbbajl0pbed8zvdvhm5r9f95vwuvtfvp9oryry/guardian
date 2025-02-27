package net.minecraft.client.gl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record CompiledShaderPipeline(ShaderPipeline info, ShaderProgram program) implements UniformContainer {
    @Override
    public boolean hasUniform(String name) {
        return this.program.getUniform(name) != null;
    }

    @Override
    public boolean isValid() {
        return this.program != ShaderProgram.INVALID;
    }
}

