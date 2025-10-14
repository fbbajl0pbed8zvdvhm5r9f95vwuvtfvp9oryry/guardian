package net.minecraft.client.texture;

import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.resource.metadata.AnimationFrameResourceMetadata;
import net.minecraft.client.resource.metadata.AnimationResourceMetadata;
import net.minecraft.resource.metadata.ResourceMetadataSerializer;
import net.minecraft.util.Identifier;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.ColorHelper;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class SpriteContents implements TextureStitcher.Stitchable, AutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int field_63616 = 2;
    final Identifier id;
    final int width;
    final int height;
    private final NativeImage image;
    NativeImage[] mipmapLevelsImages;
    @Nullable
    private final SpriteContents.Animation animation;
    private final List<ResourceMetadataSerializer.Value<?>> additionalMetadata;
    private final boolean darkenedCutoutMipmap;

    public SpriteContents(Identifier id, SpriteDimensions dimensions, NativeImage image) {
        this(id, dimensions, image, Optional.empty(), List.of(), false);
    }

    public SpriteContents(
        Identifier id,
        SpriteDimensions dimensions,
        NativeImage image,
        Optional<AnimationResourceMetadata> animationResourceMetadata,
        List<ResourceMetadataSerializer.Value<?>> additionalMetadata,
        boolean darkenedCutoutMipmap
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
        this.darkenedCutoutMipmap = darkenedCutoutMipmap;
    }

    public void generateMipmaps(int mipmapLevels) {
        try {
            this.mipmapLevelsImages = MipmapHelper.getMipmapLevelsImages(this.mipmapLevelsImages, mipmapLevels, this.darkenedCutoutMipmap);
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

    @Nullable
    private SpriteContents.Animation createAnimation(SpriteDimensions dimensions, int imageWidth, int imageHeight, AnimationResourceMetadata metadata) {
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

    void upload(int x, int y, int unpackSkipPixels, int unpackSkipRows, NativeImage[] images, GpuTexture texture, int maxMipmapLevels) {
        for (int i = 0; i < Math.min(this.mipmapLevelsImages.length, maxMipmapLevels); i++) {
            RenderSystem.getDevice()
                .createCommandEncoder()
                .writeToTexture(texture, images[i], i, 0, x >> i, y >> i, this.width >> i, this.height >> i, unpackSkipPixels >> i, unpackSkipRows >> i);
        }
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

    @Nullable
    public Animator createAnimator() {
        return this.animation != null ? this.animation.createAnimator() : null;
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

    public void upload(int x, int y, GpuTexture texture) {
        if (this.animation != null) {
            this.animation.upload(x, y, texture);
        } else {
            this.upload(x, y, 0, 0, this.mipmapLevelsImages, texture, this.mipmapLevelsImages.length);
        }
    }

    @Environment(EnvType.CLIENT)
    class Animation {
        final List<SpriteContents.AnimationFrame> frames;
        private final int frameCount;
        private final boolean interpolation;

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

        void upload(int x, int y, int frame, GpuTexture texture, int maxMipmapLevels) {
            int i = this.getFrameX(frame) * SpriteContents.this.width;
            int j = this.getFrameY(frame) * SpriteContents.this.height;
            SpriteContents.this.upload(x, y, i, j, SpriteContents.this.mipmapLevelsImages, texture, maxMipmapLevels);
        }

        public Animator createAnimator() {
            return SpriteContents.this.new AnimatorImpl(this, this.interpolation ? SpriteContents.this.new Interpolation() : null);
        }

        public void upload(int x, int y, GpuTexture texture) {
            this.upload(x, y, this.frames.get(0).index, texture, texture.getMipLevels());
        }

        public IntStream getDistinctFrameCount() {
            return this.frames.stream().mapToInt(frame -> frame.index).distinct();
        }
    }

    @Environment(EnvType.CLIENT)
    record AnimationFrame(int index, int time) {
    }

    @Environment(EnvType.CLIENT)
    class AnimatorImpl implements Animator {
        int frame;
        int currentTime;
        final SpriteContents.Animation animation;
        @Nullable
        private final SpriteContents.Interpolation interpolation;

        AnimatorImpl(final SpriteContents.Animation animation, @Nullable final SpriteContents.Interpolation interpolation) {
            this.animation = animation;
            this.interpolation = interpolation;
        }

        @Override
        public void tick(int x, int y, GpuTexture texture) {
            this.currentTime++;
            SpriteContents.AnimationFrame animationFrame = this.animation.frames.get(this.frame);
            if (this.currentTime >= animationFrame.time) {
                int i = animationFrame.index;
                this.frame = (this.frame + 1) % this.animation.frames.size();
                this.currentTime = 0;
                int j = this.animation.frames.get(this.frame).index;
                if (i != j) {
                    this.animation.upload(x, y, j, texture, 2);
                }
            } else if (this.interpolation != null) {
                this.interpolation.upload(x, y, this, texture);
            }
        }

        @Override
        public void close() {
            if (this.interpolation != null) {
                this.interpolation.close();
            }
        }
    }

    @Environment(EnvType.CLIENT)
    final class Interpolation implements AutoCloseable {
        private final NativeImage[] images = new NativeImage[SpriteContents.this.mipmapLevelsImages.length];

        Interpolation() {
            for (int i = 0; i < this.images.length; i++) {
                int j = SpriteContents.this.width >> i;
                int k = SpriteContents.this.height >> i;
                this.images[i] = new NativeImage(j, k, false);
            }
        }

        void upload(int x, int y, SpriteContents.AnimatorImpl animator, GpuTexture gpuTexture) {
            SpriteContents.Animation animation = animator.animation;
            List<SpriteContents.AnimationFrame> list = animation.frames;
            SpriteContents.AnimationFrame animationFrame = list.get(animator.frame);
            float f = (float)animator.currentTime / animationFrame.time;
            int i = animationFrame.index;
            int j = list.get((animator.frame + 1) % list.size()).index;
            if (i != j) {
                for (int k = 0; k < this.images.length; k++) {
                    int l = SpriteContents.this.width >> k;
                    int m = SpriteContents.this.height >> k;

                    for (int n = 0; n < m; n++) {
                        for (int o = 0; o < l; o++) {
                            int p = this.getPixelColor(animation, i, k, o, n);
                            int q = this.getPixelColor(animation, j, k, o, n);
                            this.images[k].setColorArgb(o, n, ColorHelper.lerp(f, p, q));
                        }
                    }
                }

                SpriteContents.this.upload(x, y, 0, 0, this.images, gpuTexture, 2);
                if (SharedConstants.DUMP_INTERPOLATED_TEXTURE_FRAMES) {
                    try {
                        Path path = TextureUtil.getDebugTexturePath();
                        Path path2 = path.resolve(SpriteContents.this.id.toUnderscoreSeparatedString());
                        Files.createDirectories(path2);

                        for (int r = 0; r < this.images.length; r++) {
                            this.images[r].writeTo(path2.resolve(SpriteContents.this.id.toUnderscoreSeparatedString() + "_" + r + "_" + i + "_" + j + ".png"));
                        }
                    } catch (IOException var18) {
                    }
                }
            }
        }

        /**
         * {@return the pixel color at frame {@code frameIndex} within mipmap {@code layer} at sprite relative coordinates}
         */
        private int getPixelColor(SpriteContents.Animation animation, int frameIndex, int layer, int x, int y) {
            return SpriteContents.this.mipmapLevelsImages[layer]
                .getColorArgb(
                    x + (animation.getFrameX(frameIndex) * SpriteContents.this.width >> layer),
                    y + (animation.getFrameY(frameIndex) * SpriteContents.this.height >> layer)
                );
        }

        @Override
        public void close() {
            for (NativeImage nativeImage : this.images) {
                nativeImage.close();
            }
        }
    }
}

