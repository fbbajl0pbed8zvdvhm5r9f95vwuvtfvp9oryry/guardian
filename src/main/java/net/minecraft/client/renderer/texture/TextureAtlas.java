package net.minecraft.client.renderer.texture;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.PngInfo;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Pair;
import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.inventory.InventoryMenu;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class TextureAtlas extends AbstractTexture implements Tickable {
    private static final Logger LOGGER = LogManager.getLogger();
    @Deprecated
    public static final ResourceLocation LOCATION_BLOCKS = InventoryMenu.BLOCK_ATLAS;
    @Deprecated
    public static final ResourceLocation LOCATION_PARTICLES = new ResourceLocation("textures/atlas/particles.png");
    private final List<TextureAtlasSprite> animatedTextures = Lists.newArrayList();
    private final Set<ResourceLocation> sprites = Sets.newHashSet();
    private final Map<ResourceLocation, TextureAtlasSprite> texturesByName = Maps.newHashMap();
    private final ResourceLocation location;
    private final int maxSupportedTextureSize;

    public TextureAtlas(ResourceLocation location) {
        this.location = location;
        this.maxSupportedTextureSize = RenderSystem.maxSupportedTextureSize();
    }

    @Override
    public void load(ResourceManager manager) throws IOException {
    }

    public void reload(TextureAtlas.Preparations sheetData) {
        this.sprites.clear();
        this.sprites.addAll(sheetData.sprites);
        LOGGER.info("Created: {}x{}x{} {}-atlas", sheetData.width, sheetData.height, sheetData.mipLevel, this.location);
        TextureUtil.prepareImage(this.getId(), sheetData.mipLevel, sheetData.width, sheetData.height);
        this.clearTextureData();

        for (TextureAtlasSprite textureAtlasSprite : sheetData.regions) {
            this.texturesByName.put(textureAtlasSprite.getName(), textureAtlasSprite);

            try {
                textureAtlasSprite.uploadFirstFrame();
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.forThrowable(throwable, "Stitching texture atlas");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Texture being stitched together");
                crashReportCategory.setDetail("Atlas path", this.location);
                crashReportCategory.setDetail("Sprite", textureAtlasSprite);
                throw new ReportedException(crashReport);
            }

            if (textureAtlasSprite.isAnimation()) {
                this.animatedTextures.add(textureAtlasSprite);
            }
        }
    }

    public TextureAtlas.Preparations prepareToStitch(
        ResourceManager resourceManager, Stream<ResourceLocation> resourceLocations, ProfilerFiller profiler, int maxMipmapLevel
    ) {
        profiler.push("preparing");
        Set<ResourceLocation> set = resourceLocations.peek(location -> {
            if (location == null) {
                throw new IllegalArgumentException("Location cannot be null!");
            }
        }).collect(Collectors.toSet());
        int i = this.maxSupportedTextureSize;
        Stitcher stitcher = new Stitcher(i, i, maxMipmapLevel);
        int j = Integer.MAX_VALUE;
        int k = 1 << maxMipmapLevel;
        profiler.popPush("extracting_frames");

        for (TextureAtlasSprite.Info info : this.getBasicSpriteInfos(resourceManager, set)) {
            j = Math.min(j, Math.min(info.width(), info.height()));
            int l = Math.min(Integer.lowestOneBit(info.width()), Integer.lowestOneBit(info.height()));
            if (l < k) {
                LOGGER.warn("Texture {} with size {}x{} limits mip level from {} to {}", info.name(), info.width(), info.height(), Mth.log2(k), Mth.log2(l));
                k = l;
            }

            stitcher.registerSprite(info);
        }

        int m = Math.min(j, k);
        int n = Mth.log2(m);
        int o;
        if (n < maxMipmapLevel) {
            LOGGER.warn("{}: dropping miplevel from {} to {}, because of minimum power of two: {}", this.location, maxMipmapLevel, n, m);
            o = n;
        } else {
            o = maxMipmapLevel;
        }

        profiler.popPush("register");
        stitcher.registerSprite(MissingTextureAtlasSprite.info());
        profiler.popPush("stitching");

        try {
            stitcher.stitch();
        } catch (StitcherException stitcherException) {
            CrashReport crashReport = CrashReport.forThrowable(stitcherException, "Stitching");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Stitcher");
            crashReportCategory.setDetail(
                "Sprites",
                stitcherException.getAllSprites()
                    .stream()
                    .map(info -> String.format("%s[%dx%d]", info.name(), info.width(), info.height()))
                    .collect(Collectors.joining(","))
            );
            crashReportCategory.setDetail("Max Texture Size", i);
            throw new ReportedException(crashReport);
        }

        profiler.popPush("loading");
        List<TextureAtlasSprite> list = this.getLoadedSprites(resourceManager, stitcher, o);
        profiler.pop();
        return new TextureAtlas.Preparations(set, stitcher.getWidth(), stitcher.getHeight(), o, list);
    }

    private Collection<TextureAtlasSprite.Info> getBasicSpriteInfos(ResourceManager resourceManager, Set<ResourceLocation> spriteLocations) {
        List<CompletableFuture<?>> list = Lists.newArrayList();
        ConcurrentLinkedQueue<TextureAtlasSprite.Info> concurrentLinkedQueue = new ConcurrentLinkedQueue<>();

        for (ResourceLocation resourceLocation : spriteLocations) {
            if (!MissingTextureAtlasSprite.getLocation().equals(resourceLocation)) {
                list.add(CompletableFuture.runAsync(() -> {
                    ResourceLocation resourceLocation2 = this.getResourceLocation(resourceLocation);

                    TextureAtlasSprite.Info info;
                    try (Resource resource = resourceManager.getResource(resourceLocation2)) {
                        PngInfo pngInfo = new PngInfo(resource.toString(), resource.getInputStream());
                        AnimationMetadataSection animationMetadataSection = resource.getMetadata(AnimationMetadataSection.SERIALIZER);
                        if (animationMetadataSection == null) {
                            animationMetadataSection = AnimationMetadataSection.EMPTY;
                        }

                        Pair<Integer, Integer> pair = animationMetadataSection.getFrameSize(pngInfo.width, pngInfo.height);
                        info = new TextureAtlasSprite.Info(resourceLocation, pair.getFirst(), pair.getSecond(), animationMetadataSection);
                    } catch (RuntimeException runtimeException) {
                        LOGGER.error("Unable to parse metadata from {} : {}", resourceLocation2, runtimeException);
                        return;
                    } catch (IOException iOException) {
                        LOGGER.error("Using missing texture, unable to load {} : {}", resourceLocation2, iOException);
                        return;
                    }

                    concurrentLinkedQueue.add(info);
                }, Util.backgroundExecutor()));
            }
        }

        CompletableFuture.allOf(list.toArray(new CompletableFuture[0])).join();
        return concurrentLinkedQueue;
    }

    private List<TextureAtlasSprite> getLoadedSprites(ResourceManager resourceManager, Stitcher stitcher, int mipmapLevel) {
        ConcurrentLinkedQueue<TextureAtlasSprite> concurrentLinkedQueue = new ConcurrentLinkedQueue<>();
        List<CompletableFuture<?>> list = Lists.newArrayList();
        stitcher.gatherSprites((info, j, k, l, m) -> {
            if (info == MissingTextureAtlasSprite.info()) {
                MissingTextureAtlasSprite missingTextureAtlasSprite = MissingTextureAtlasSprite.newInstance(this, mipmapLevel, j, k, l, m);
                concurrentLinkedQueue.add(missingTextureAtlasSprite);
            } else {
                list.add(CompletableFuture.runAsync(() -> {
                    TextureAtlasSprite textureAtlasSprite = this.load(resourceManager, info, j, k, mipmapLevel, l, m);
                    if (textureAtlasSprite != null) {
                        concurrentLinkedQueue.add(textureAtlasSprite);
                    }
                }, Util.backgroundExecutor()));
            }
        });
        CompletableFuture.allOf(list.toArray(new CompletableFuture[0])).join();
        return Lists.newArrayList(concurrentLinkedQueue);
    }

    @Nullable
    private TextureAtlasSprite load(
        ResourceManager resourceManager, TextureAtlasSprite.Info spriteInfo, int width, int height, int mipmapLevel, int originX, int originY
    ) {
        ResourceLocation resourceLocation = this.getResourceLocation(spriteInfo.name());

        try (Resource resource = resourceManager.getResource(resourceLocation)) {
            NativeImage nativeImage = NativeImage.read(resource.getInputStream());
            return new TextureAtlasSprite(this, spriteInfo, mipmapLevel, width, height, originX, originY, nativeImage);
        } catch (RuntimeException runtimeException) {
            LOGGER.error("Unable to parse metadata from {}", resourceLocation, runtimeException);
            return null;
        } catch (IOException iOException) {
            LOGGER.error("Using missing texture, unable to load {}", resourceLocation, iOException);
            return null;
        }
    }

    private ResourceLocation getResourceLocation(ResourceLocation location) {
        return new ResourceLocation(location.getNamespace(), String.format("textures/%s%s", location.getPath(), ".png"));
    }

    public void cycleAnimationFrames() {
        this.bind();

        for (TextureAtlasSprite textureAtlasSprite : this.animatedTextures) {
            textureAtlasSprite.cycleFrames();
        }
    }

    @Override
    public void tick() {
        if (!RenderSystem.isOnRenderThread()) {
            RenderSystem.recordRenderCall(this::cycleAnimationFrames);
        } else {
            this.cycleAnimationFrames();
        }
    }

    public TextureAtlasSprite getSprite(ResourceLocation location) {
        TextureAtlasSprite textureAtlasSprite = this.texturesByName.get(location);
        return textureAtlasSprite == null ? this.texturesByName.get(MissingTextureAtlasSprite.getLocation()) : textureAtlasSprite;
    }

    public void clearTextureData() {
        for (TextureAtlasSprite textureAtlasSprite : this.texturesByName.values()) {
            textureAtlasSprite.close();
        }

        this.texturesByName.clear();
        this.animatedTextures.clear();
    }

    public ResourceLocation location() {
        return this.location;
    }

    public void updateFilter(TextureAtlas.Preparations sheetData) {
        this.setFilter(false, sheetData.mipLevel > 0);
    }

    @Environment(EnvType.CLIENT)
    public static class Preparations {
        final Set<ResourceLocation> sprites;
        final int width;
        final int height;
        final int mipLevel;
        final List<TextureAtlasSprite> regions;

        public Preparations(Set<ResourceLocation> sprites, int width, int height, int mipLevel, List<TextureAtlasSprite> regions) {
            this.sprites = sprites;
            this.width = width;
            this.height = height;
            this.mipLevel = mipLevel;
            this.regions = regions;
        }
    }
}

