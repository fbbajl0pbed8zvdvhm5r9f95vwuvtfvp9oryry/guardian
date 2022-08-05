package net.minecraft.client.renderer.texture;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.PngInfo;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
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
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class TextureAtlas extends AbstractTexture implements Tickable {
    private static final Logger LOGGER = LogUtils.getLogger();
    @Deprecated
    public static final ResourceLocation LOCATION_BLOCKS = InventoryMenu.BLOCK_ATLAS;
    @Deprecated
    public static final ResourceLocation LOCATION_PARTICLES = new ResourceLocation("textures/atlas/particles.png");
    private static final String FILE_EXTENSION = ".png";
    private final List<Tickable> animatedTextures = Lists.newArrayList();
    private final Set<ResourceLocation> sprites = Sets.newHashSet();
    private final Map<ResourceLocation, TextureAtlasSprite> texturesByName = Maps.newHashMap();
    private final ResourceLocation location;
    private final int maxSupportedTextureSize;

    public TextureAtlas(ResourceLocation location) {
        this.location = location;
        this.maxSupportedTextureSize = RenderSystem.maxSupportedTextureSize();
    }

    @Override
    public void load(ResourceManager resourceManager) {
    }

    public void reload(TextureAtlas.Preparations preparations) {
        this.sprites.clear();
        this.sprites.addAll(preparations.sprites);
        LOGGER.info("Created: {}x{}x{} {}-atlas", preparations.width, preparations.height, preparations.mipLevel, this.location);
        TextureUtil.prepareImage(this.getId(), preparations.mipLevel, preparations.width, preparations.height);
        this.clearTextureData();

        for (TextureAtlasSprite textureAtlasSprite : preparations.regions) {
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

            Tickable tickable = textureAtlasSprite.getAnimationTicker();
            if (tickable != null) {
                this.animatedTextures.add(tickable);
            }
        }
    }

    public TextureAtlas.Preparations prepareToStitch(
        ResourceManager resourceManager, Stream<ResourceLocation> spriteNames, ProfilerFiller profiler, int mipLevel
    ) {
        profiler.push("preparing");
        Set<ResourceLocation> set = spriteNames.peek(spriteName -> {
            if (spriteName == null) {
                throw new IllegalArgumentException("Location cannot be null!");
            }
        }).collect(Collectors.toSet());
        int i = this.maxSupportedTextureSize;
        Stitcher stitcher = new Stitcher(i, i, mipLevel);
        int j = Integer.MAX_VALUE;
        int k = 1 << mipLevel;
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
        if (n < mipLevel) {
            LOGGER.warn("{}: dropping miplevel from {} to {}, because of minimum power of two: {}", this.location, mipLevel, n, m);
            o = n;
        } else {
            o = mipLevel;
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
                    .map(spriteInfo -> String.format(Locale.ROOT, "%s[%dx%d]", spriteInfo.name(), spriteInfo.width(), spriteInfo.height()))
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

    private Collection<TextureAtlasSprite.Info> getBasicSpriteInfos(ResourceManager resourceManager, Set<ResourceLocation> spriteNames) {
        List<CompletableFuture<?>> list = Lists.newArrayList();
        Queue<TextureAtlasSprite.Info> queue = new ConcurrentLinkedQueue<>();

        for (ResourceLocation resourceLocation : spriteNames) {
            if (!MissingTextureAtlasSprite.getLocation().equals(resourceLocation)) {
                list.add(
                    CompletableFuture.runAsync(
                        () -> {
                            ResourceLocation resourceLocation2 = this.getResourceLocation(resourceLocation);
                            Optional<Resource> optional = resourceManager.getResource(resourceLocation2);
                            if (optional.isEmpty()) {
                                LOGGER.error("Using missing texture, file {} not found", resourceLocation2);
                            } else {
                                Resource resource = optional.get();

                                PngInfo pngInfo;
                                try (InputStream inputStream = resource.open()) {
                                    pngInfo = new PngInfo(resourceLocation2::toString, inputStream);
                                } catch (IOException iOException) {
                                    LOGGER.error("Using missing texture, unable to load {} : {}", resourceLocation2, iOException);
                                    return;
                                }

                                AnimationMetadataSection animationMetadataSection;
                                try {
                                    animationMetadataSection = resource.metadata()
                                        .getSection(AnimationMetadataSection.SERIALIZER)
                                        .orElse(AnimationMetadataSection.EMPTY);
                                } catch (Exception exception) {
                                    LOGGER.error("Unable to parse metadata from {} : {}", resourceLocation2, exception);
                                    return;
                                }

                                Pair<Integer, Integer> pair = animationMetadataSection.getFrameSize(pngInfo.width, pngInfo.height);
                                TextureAtlasSprite.Info info = new TextureAtlasSprite.Info(
                                    resourceLocation, pair.getFirst(), pair.getSecond(), animationMetadataSection
                                );
                                queue.add(info);
                            }
                        },
                        Util.backgroundExecutor()
                    )
                );
            }
        }

        CompletableFuture.allOf(list.toArray(new CompletableFuture[0])).join();
        return queue;
    }

    private List<TextureAtlasSprite> getLoadedSprites(ResourceManager resourceManager, Stitcher stitcher, int mipLevel) {
        Queue<TextureAtlasSprite> queue = new ConcurrentLinkedQueue<>();
        List<CompletableFuture<?>> list = Lists.newArrayList();
        stitcher.gatherSprites((spriteInfo, storageX, storageY, x, y) -> {
            if (spriteInfo == MissingTextureAtlasSprite.info()) {
                MissingTextureAtlasSprite missingTextureAtlasSprite = MissingTextureAtlasSprite.newInstance(this, mipLevel, storageX, storageY, x, y);
                queue.add(missingTextureAtlasSprite);
            } else {
                list.add(CompletableFuture.runAsync(() -> {
                    TextureAtlasSprite textureAtlasSprite = this.load(resourceManager, spriteInfo, storageX, storageY, mipLevel, x, y);
                    if (textureAtlasSprite != null) {
                        queue.add(textureAtlasSprite);
                    }
                }, Util.backgroundExecutor()));
            }
        });
        CompletableFuture.allOf(list.toArray(new CompletableFuture[0])).join();
        return Lists.newArrayList(queue);
    }

    @Nullable
    private TextureAtlasSprite load(ResourceManager resourceManager, TextureAtlasSprite.Info spriteInfo, int storageX, int storageY, int mipLevel, int x, int y) {
        ResourceLocation resourceLocation = this.getResourceLocation(spriteInfo.name());

        try (InputStream inputStream = resourceManager.open(resourceLocation)) {
            NativeImage nativeImage = NativeImage.read(inputStream);
            return new TextureAtlasSprite(this, spriteInfo, mipLevel, storageX, storageY, x, y, nativeImage);
        } catch (RuntimeException runtimeException) {
            LOGGER.error("Unable to parse metadata from {}", resourceLocation, runtimeException);
            return null;
        } catch (IOException iOException) {
            LOGGER.error("Using missing texture, unable to load {}", resourceLocation, iOException);
            return null;
        }
    }

    private ResourceLocation getResourceLocation(ResourceLocation spriteName) {
        return new ResourceLocation(spriteName.getNamespace(), String.format(Locale.ROOT, "textures/%s%s", spriteName.getPath(), ".png"));
    }

    public void cycleAnimationFrames() {
        this.bind();

        for (Tickable tickable : this.animatedTextures) {
            tickable.tick();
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

    public TextureAtlasSprite getSprite(ResourceLocation name) {
        TextureAtlasSprite textureAtlasSprite = this.texturesByName.get(name);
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

    public void updateFilter(TextureAtlas.Preparations preparations) {
        this.setFilter(false, preparations.mipLevel > 0);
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

