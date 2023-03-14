package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.client.renderer.texture.atlas.SpriteResourceLoader;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class SpriteLoader {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final ResourceLocation location;
    private final int maxSupportedTextureSize;
    private final int minWidth;
    private final int minHeight;

    public SpriteLoader(ResourceLocation location, int maxSupportedTextureSize, int minWidth, int minHeight) {
        this.location = location;
        this.maxSupportedTextureSize = maxSupportedTextureSize;
        this.minWidth = minWidth;
        this.minHeight = minHeight;
    }

    public static SpriteLoader create(TextureAtlas atlas) {
        return new SpriteLoader(atlas.location(), atlas.maxSupportedTextureSize(), atlas.getWidth(), atlas.getHeight());
    }

    public SpriteLoader.Preparations stitch(List<SpriteContents> contents, int mipLevel, Executor executor) {
        int i = this.maxSupportedTextureSize;
        Stitcher<SpriteContents> stitcher = new Stitcher<>(i, i, mipLevel);
        int j = Integer.MAX_VALUE;
        int k = 1 << mipLevel;

        for (SpriteContents spriteContents : contents) {
            j = Math.min(j, Math.min(spriteContents.width(), spriteContents.height()));
            int l = Math.min(Integer.lowestOneBit(spriteContents.width()), Integer.lowestOneBit(spriteContents.height()));
            if (l < k) {
                LOGGER.warn(
                    "Texture {} with size {}x{} limits mip level from {} to {}",
                    spriteContents.name(),
                    spriteContents.width(),
                    spriteContents.height(),
                    Mth.log2(k),
                    Mth.log2(l)
                );
                k = l;
            }

            stitcher.registerSprite(spriteContents);
        }

        int m = Math.min(j, k);
        int n = Mth.log2(m);
        int o;
        if (n < mipLevel) {
            LOGGER.warn("{}: dropping miplevel from {} to {}, because of minimum power of two: {}", this.location, mipLevel, n, m);
            o = n;
        } else {
            o = mipLevel;
        }

        try {
            stitcher.stitch();
        } catch (StitcherException stitcherException) {
            CrashReport crashReport = CrashReport.forThrowable(stitcherException, "Stitching");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Stitcher");
            crashReportCategory.setDetail(
                "Sprites",
                stitcherException.getAllSprites()
                    .stream()
                    .map(entry -> String.format(Locale.ROOT, "%s[%dx%d]", entry.name(), entry.width(), entry.height()))
                    .collect(Collectors.joining(","))
            );
            crashReportCategory.setDetail("Max Texture Size", i);
            throw new ReportedException(crashReport);
        }

        int q = Math.max(stitcher.getWidth(), this.minWidth);
        int r = Math.max(stitcher.getHeight(), this.minHeight);
        Map<ResourceLocation, TextureAtlasSprite> map = this.getStitchedSprites(stitcher, q, r);
        TextureAtlasSprite textureAtlasSprite = map.get(MissingTextureAtlasSprite.getLocation());
        CompletableFuture<Void> completableFuture;
        if (o > 0) {
            completableFuture = CompletableFuture.runAsync(
                () -> map.values().forEach(textureAtlasSpritex -> textureAtlasSpritex.contents().increaseMipLevel(o)), executor
            );
        } else {
            completableFuture = CompletableFuture.completedFuture(null);
        }

        return new SpriteLoader.Preparations(q, r, o, textureAtlasSprite, map, completableFuture);
    }

    public static CompletableFuture<List<SpriteContents>> runSpriteSuppliers(List<Supplier<SpriteContents>> spriteSuppliers, Executor executor) {
        List<CompletableFuture<SpriteContents>> list = spriteSuppliers.stream()
            .map(supplier -> CompletableFuture.supplyAsync((Supplier<SpriteContents>)supplier, executor))
            .toList();
        return Util.sequence(list).thenApply(listx -> listx.stream().filter(Objects::nonNull).toList());
    }

    public CompletableFuture<SpriteLoader.Preparations> loadAndStitch(
        ResourceManager resouceManager, ResourceLocation location, int mipLevel, Executor executor
    ) {
        return CompletableFuture.<List<Supplier<SpriteContents>>>supplyAsync(
                () -> SpriteResourceLoader.load(resouceManager, location).list(resouceManager), executor
            )
            .thenCompose(list -> runSpriteSuppliers((List<Supplier<SpriteContents>>)list, executor))
            .thenApply(contents -> this.stitch((List<SpriteContents>)contents, mipLevel, executor));
    }

    @Nullable
    public static SpriteContents loadSprite(ResourceLocation location, Resource resource) {
        AnimationMetadataSection animationMetadataSection;
        try {
            animationMetadataSection = resource.metadata().getSection(AnimationMetadataSection.SERIALIZER).orElse(AnimationMetadataSection.EMPTY);
        } catch (Exception exception) {
            LOGGER.error("Unable to parse metadata from {}", location, exception);
            return null;
        }

        NativeImage nativeImage;
        try (InputStream inputStream = resource.open()) {
            nativeImage = NativeImage.read(inputStream);
        } catch (IOException iOException) {
            LOGGER.error("Using missing texture, unable to load {}", location, iOException);
            return null;
        }

        FrameSize frameSize = animationMetadataSection.calculateFrameSize(nativeImage.getWidth(), nativeImage.getHeight());
        if (Mth.isMultipleOf(nativeImage.getWidth(), frameSize.width()) && Mth.isMultipleOf(nativeImage.getHeight(), frameSize.height())) {
            return new SpriteContents(location, frameSize, nativeImage, animationMetadataSection);
        }

        LOGGER.error(
            "Image {} size {},{} is not multiple of frame size {},{}",
            location,
            nativeImage.getWidth(),
            nativeImage.getHeight(),
            frameSize.width(),
            frameSize.height()
        );
        nativeImage.close();
        return null;
    }

    private Map<ResourceLocation, TextureAtlasSprite> getStitchedSprites(Stitcher<SpriteContents> stitcher, int x, int y) {
        Map<ResourceLocation, TextureAtlasSprite> map = new HashMap<>();
        stitcher.gatherSprites((spriteContents, k, l) -> map.put(spriteContents.name(), new TextureAtlasSprite(this.location, spriteContents, x, y, k, l)));
        return map;
    }

    @Environment(EnvType.CLIENT)
    public record Preparations(
        int width,
        int height,
        int mipLevel,
        TextureAtlasSprite missing,
        Map<ResourceLocation, TextureAtlasSprite> regions,
        CompletableFuture<Void> readyForUpload
    ) {
        public CompletableFuture<SpriteLoader.Preparations> waitForUpload() {
            return this.readyForUpload.thenApply(void_ -> this);
        }
    }
}

