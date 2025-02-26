package net.minecraft;

import java.nio.ByteBuffer;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.GlBufferTarget;
import net.minecraft.client.gl.GlUsage;
import net.minecraft.client.gl.GpuBuffer;
import net.minecraft.client.gl.ShaderPipeline;
import net.minecraft.client.gl.Type;
import net.minecraft.client.texture.DrawableTexture;
import net.minecraft.client.texture.TextureType;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public interface class_10882 {
    class_10881 method_68389();

    DrawableTexture method_68388(@Nullable Supplier<String> supplier, TextureType textureType, int i, int j, int k);

    DrawableTexture method_68385(@Nullable String string, TextureType textureType, int i, int j, int k);

    GpuBuffer method_68386(@Nullable Supplier<String> supplier, GlBufferTarget glBufferTarget, GlUsage glUsage, int i);

    GpuBuffer method_68387(@Nullable Supplier<String> supplier, GlBufferTarget glBufferTarget, GlUsage glUsage, ByteBuffer byteBuffer);

    String method_68391();

    List<String> method_68393();

    boolean method_68394();

    String method_68396();

    String method_68397();

    String method_68398();

    String method_68395();

    int method_68399();

    default class_10878 method_68451(ShaderPipeline shaderPipeline) {
        return this.method_68390(shaderPipeline, null);
    }

    class_10878 method_68390(ShaderPipeline shaderPipeline, @Nullable BiFunction<Identifier, Type, String> biFunction);

    void method_68400();
}

