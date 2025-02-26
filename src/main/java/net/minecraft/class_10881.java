package net.minecraft;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.GpuBuffer;
import net.minecraft.client.texture.DrawableTexture;
import net.minecraft.client.texture.NativeImage;

@Environment(EnvType.CLIENT)
public interface class_10881 {
    class_10883 method_68367(DrawableTexture drawableTexture, OptionalInt optionalInt);

    class_10883 method_68368(
        DrawableTexture drawableTexture, OptionalInt optionalInt, @Nullable DrawableTexture drawableTexture2, OptionalDouble optionalDouble
    );

    void method_68359(DrawableTexture drawableTexture, int i);

    void method_68360(DrawableTexture drawableTexture, int i, DrawableTexture drawableTexture2, double d);

    void method_68358(DrawableTexture drawableTexture, double d);

    void method_68350(GpuBuffer gpuBuffer, ByteBuffer byteBuffer, int i);

    void method_68348(GpuBuffer gpuBuffer, int i);

    GpuBuffer.class_10858 method_68347(GpuBuffer gpuBuffer);

    GpuBuffer.class_10858 method_68349(GpuBuffer gpuBuffer, int i, int j);

    void method_68363(DrawableTexture drawableTexture, NativeImage nativeImage);

    void method_68364(DrawableTexture drawableTexture, NativeImage nativeImage, int i, int j, int k, int l, int m, int n, int o);

    void method_68366(DrawableTexture drawableTexture, IntBuffer intBuffer, NativeImage.Format format, int i, int j, int k, int l, int m);

    void method_68361(DrawableTexture drawableTexture, GpuBuffer gpuBuffer, int i, Runnable runnable, int j);

    void method_68362(DrawableTexture drawableTexture, GpuBuffer gpuBuffer, int i, Runnable runnable, int j, int k, int l, int m, int n);

    void method_68365(DrawableTexture drawableTexture, DrawableTexture drawableTexture2, int i, int j, int k, int l, int m, int n, int o);

    void method_68357(DrawableTexture drawableTexture);
}

