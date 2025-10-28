package net.minecraft.client.texture;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_7764$class_12298;
import net.minecraft.client.resource.metadata.AnimationFrameResourceMetadata;
import net.minecraft.client.resource.metadata.AnimationResourceMetadata;
import net.minecraft.resource.metadata.ResourceMetadataSerializer;
import net.minecraft.util.Identifier;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.ColorHelper;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class SpriteContents implements TextureStitcher.Stitchable, AutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final int field_64235 = new Std140SizeCalculator().putMat4f().putMat4f().putFloat().putFloat().putInt().get();
    final Identifier id;
    final int width;
    final int height;
    private final NativeImage image;
    NativeImage[] mipmapLevelsImages;
    private final SpriteContents.@Nullable Animation animation;
    private final List<ResourceMetadataSerializer.Value<?>> additionalMetadata;
    private final MipmapStrategy field_64084;

    public SpriteContents(Identifier id, SpriteDimensions dimensions, NativeImage image) {
        this(id, dimensions, image, Optional.empty(), List.of(), MipmapStrategy.AUTO);
    }

    public SpriteContents(
        Identifier id,
        SpriteDimensions dimensions,
        NativeImage image,
        Optional<AnimationResourceMetadata> animationResourceMetadata,
        List<ResourceMetadataSerializer.Value<?>> additionalMetadata,
        MipmapStrategy mipmapStrategy
    ) {
        this.id = id;
        this.width = dimensions.width();
        this.height = dimensions.height();
        this.additionalMetadata = additionalMetadata;
        this.animation = animationResourceMetadata.<SpriteContents.Animation>map(
                animationMetadata -> this.createAnimation(dimensions, image.getWidth(), image.getHeight(), animationMetadata)
            )
            .orElse(null);
        this.image = image;
        this.mipmapLevelsImages = new NativeImage[]{this.image};
        this.field_64084 = mipmapStrategy;
    }

    public void generateMipmaps(int mipmapLevels) {
        try {
            this.mipmapLevelsImages = MipmapHelper.getMipmapLevelsImages(this.id, this.mipmapLevelsImages, mipmapLevels, this.field_64084);
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.create(throwable, "Generating mipmaps for frame");
            CrashReportSection crashReportSection = crashReport.addElement("Frame being iterated");
            crashReportSection.add("Sprite name", this.id);
            crashReportSection.add("Sprite size", () -> this.width + " x " + this.height);
            crashReportSection.add("Sprite frames", () -> this.getFrameCount() + " frames");
            crashReportSection.add("Mipmap levels", mipmapLevels);
            crashReportSection.add("Original image size", () -> this.image.getWidth() + "x" + this.image.getHeight());
            throw new CrashException(crashReport);
        }
    }

    private int getFrameCount() {
        return this.animation != null ? this.animation.frames.size() : 1;
    }

    public boolean isAnimated() {
        return this.getFrameCount() > 1;
    }

    private SpriteContents.@Nullable Animation createAnimation(SpriteDimensions dimensions, int imageWidth, int imageHeight, AnimationResourceMetadata metadata) {
        int i = imageWidth / dimensions.width();
        int j = imageHeight / dimensions.height();
        int k = i * j;
        int l = metadata.defaultFrameTime();
        List<SpriteContents.AnimationFrame> list;
        if (metadata.frames().isEmpty()) {
            list = new ArrayList<>(k);

            for (int m = 0; m < k; m++) {
                list.add(new SpriteContents.AnimationFrame(m, l));
            }
        } else {
            List<AnimationFrameResourceMetadata> list2 = metadata.frames().get();
            list = new ArrayList<>(list2.size());

            for (AnimationFrameResourceMetadata animationFrameResourceMetadata : list2) {
                list.add(new SpriteContents.AnimationFrame(animationFrameResourceMetadata.index(), animationFrameResourceMetadata.getTime(l)));
            }

            int n = 0;
            IntSet intSet = new IntOpenHashSet();

            for (Iterator<SpriteContents.AnimationFrame> iterator = list.iterator(); iterator.hasNext(); n++) {
                SpriteContents.AnimationFrame animationFrame = iterator.next();
                boolean bl = true;
                if (animationFrame.time <= 0) {
                    LOGGER.warn("Invalid frame duration on sprite {} frame {}: {}", this.id, n, animationFrame.time);
                    bl = false;
                }

                if (animationFrame.index < 0 || animationFrame.index >= k) {
                    LOGGER.warn("Invalid frame index on sprite {} frame {}: {}", this.id, n, animationFrame.index);
                    bl = false;
                }

                if (bl) {
                    intSet.add(animationFrame.index);
                } else {
                    iterator.remove();
                }
            }

            int[] is = IntStream.range(0, k).filter(ix -> !intSet.contains(ix)).toArray();
            if (is.length > 0) {
                LOGGER.warn("Unused frames in sprite {}: {}", this.id, Arrays.toString(is));
            }
        }

        return list.size() <= 1 ? null : new SpriteContents.Animation(List.copyOf(list), i, metadata.interpolate());
    }

    @Override
    public int getWidth() {
        return this.width;
    }

    @Override
    public int getHeight() {
        return this.height;
    }

    @Override
    public Identifier getId() {
        return this.id;
    }

    public IntStream getDistinctFrameCount() {
        return this.animation != null ? this.animation.getDistinctFrameCount() : IntStream.of(1);
    }

    public class_7764.@Nullable class_7764$class_12298 createAnimator(GpuBufferSlice gpuBufferSlice, int i) {
        return this.animation != null ? this.animation.method_76305(gpuBufferSlice, i) : null;
    }

    public <T> Optional<T> getAdditionalMetadataValue(ResourceMetadataSerializer<T> serializer) {
        for (ResourceMetadataSerializer.Value<?> value : this.additionalMetadata) {
            Optional<T> optional = value.getValueIfMatching(serializer);
            if (optional.isPresent()) {
                return optional;
            }
        }

        return Optional.empty();
    }

    @Override
    public void close() {
        for (NativeImage nativeImage : this.mipmapLevelsImages) {
            nativeImage.close();
        }
    }

    @Override
    public String toString() {
        return "SpriteContents{name=" + this.id + ", frameCount=" + this.getFrameCount() + ", height=" + this.height + ", width=" + this.width + "}";
    }

    public boolean isPixelTransparent(int frame, int x, int y) {
        int i = x;
        int j = y;
        if (this.animation != null) {
            i += this.animation.getFrameX(frame) * this.width;
            j += this.animation.getFrameY(frame) * this.height;
        }

        return ColorHelper.getAlpha(this.image.getColorArgb(i, j)) == 0;
    }

    public void upload(GpuTexture gpuTexture, int y) {
        RenderSystem.getDevice()
            .createCommandEncoder()
            .writeToTexture(gpuTexture, this.mipmapLevelsImages[y], y, 0, 0, 0, this.width >> y, this.height >> y, 0, 0);
    }

    @Environment(EnvType.CLIENT)
    class Animation {
        final List<SpriteContents.AnimationFrame> frames;
        private final int frameCount;
        final boolean interpolation;

        Animation(final List<SpriteContents.AnimationFrame> frames, final int frameCount, final boolean interpolation) {
            this.frames = frames;
            this.frameCount = frameCount;
            this.interpolation = interpolation;
        }

        int getFrameX(int frame) {
            return frame % this.frameCount;
        }

        int getFrameY(int frame) {
            return frame / this.frameCount;
        }

        public class_7764$class_12298 method_76305(GpuBufferSlice gpuBufferSlice, int i) {
            GpuDevice gpuDevice = RenderSystem.getDevice();
            Int2ObjectMap<GpuTextureView> int2ObjectMap = new Int2ObjectOpenHashMap<>();
            GpuBufferSlice[] gpuBufferSlices = new GpuBufferSlice[SpriteContents.this.mipmapLevelsImages.length];

            for (int j : this.getDistinctFrameCount().toArray()) {
                GpuTexture gpuTexture = gpuDevice.createTexture(
                    () -> SpriteContents.this.id + " animation frame " + j,
                    5,
                    TextureFormat.RGBA8,
                    SpriteContents.this.width,
                    SpriteContents.this.height,
                    1,
                    SpriteContents.this.mipmapLevelsImages.length + 1
                );
                int k = this.getFrameX(j) * SpriteContents.this.width;
                int l = this.getFrameY(j) * SpriteContents.this.height;

                for (int m = 0; m < SpriteContents.this.mipmapLevelsImages.length; m++) {
                    RenderSystem.getDevice()
                        .createCommandEncoder()
                        .writeToTexture(
                            gpuTexture,
                            SpriteContents.this.mipmapLevelsImages[m],
                            m,
                            0,
                            0,
                            0,
                            SpriteContents.this.width >> m,
                            SpriteContents.this.height >> m,
                            k >> m,
                            l >> m
                        );
                }

                int2ObjectMap.put(j, RenderSystem.getDevice().createTextureView(gpuTexture));
            }

            for (int n = 0; n < SpriteContents.this.mipmapLevelsImages.length; n++) {
                gpuBufferSlices[n] = gpuBufferSlice.slice(n * i, i);
            }

            return new class_7764$class_12298(SpriteContents.this, this, int2ObjectMap, gpuBufferSlices);
        }

        public IntStream getDistinctFrameCount() {
            return this.frames.stream().mapToInt(frame -> frame.index).distinct();
        }
    }

    @Environment(EnvType.CLIENT)
    record AnimationFrame(int index, int time) {
    }
}

