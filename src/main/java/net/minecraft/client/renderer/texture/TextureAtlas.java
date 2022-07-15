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
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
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
    /** @deprecated */
    @Deprecated
    public static final ResourceLocation LOCATION_BLOCKS;
    /** @deprecated */
    @Deprecated
    public static final ResourceLocation LOCATION_PARTICLES;
    private static final String FILE_EXTENSION = ".png";
    private final List<Tickable> animatedTextures = Lists.newArrayList();
    private final Set<ResourceLocation> sprites = Sets.newHashSet();
    private final Map<ResourceLocation, TextureAtlasSprite> texturesByName = Maps.newHashMap();
    private final ResourceLocation location;
    private final int maxSupportedTextureSize;

    public TextureAtlas(ResourceLocation resourceLocation) {
        this.location = resourceLocation;
        this.maxSupportedTextureSize = RenderSystem.maxSupportedTextureSize();
    }

    public void load(ResourceManager resourceManager) {
    }

    public void reload(Preparations preparations) {
        this.sprites.clear();
        this.sprites.addAll(preparations.sprites);
        LOGGER.info("Created: {}x{}x{} {}-atlas", preparations.width, preparations.height, preparations.mipLevel, this.location);
        TextureUtil.prepareImage(this.getId(), preparations.mipLevel, preparations.width, preparations.height);
        this.clearTextureData();
        Iterator var2 = preparations.regions.iterator();

        while(var2.hasNext()) {
            TextureAtlasSprite textureAtlasSprite = (TextureAtlasSprite)var2.next();
            this.texturesByName.put(textureAtlasSprite.getName(), textureAtlasSprite);

            try {
                textureAtlasSprite.uploadFirstFrame();
            } catch (Throwable var7) {
                CrashReport crashReport = CrashReport.forThrowable(var7, "Stitching texture atlas");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Texture being stitched together");
                crashReportCategory.setDetail("Atlas path", (Object)this.location);
                crashReportCategory.setDetail("Sprite", (Object)textureAtlasSprite);
                throw new ReportedException(crashReport);
            }

            Tickable tickable = textureAtlasSprite.getAnimationTicker();
            if (tickable != null) {
                this.animatedTextures.add(tickable);
            }
        }

    }

    public Preparations prepareToStitch(ResourceManager resourceManager, Stream<ResourceLocation> stream, ProfilerFiller profilerFiller, int i) {
        profilerFiller.push("preparing");
        Set<ResourceLocation> set = (Set)stream.peek((resourceLocation) -> {
            if (resourceLocation == null) {
                throw new IllegalArgumentException("Location cannot be null!");
            }
        }).collect(Collectors.toSet());
        int j = this.maxSupportedTextureSize;
        Stitcher stitcher = new Stitcher(j, j, i);
        int k = Integer.MAX_VALUE;
        int l = 1 << i;
        profilerFiller.popPush("extracting_frames");

        TextureAtlasSprite.Info info;
        int q;
        for(Iterator var10 = this.getBasicSpriteInfos(resourceManager, set).iterator(); var10.hasNext(); stitcher.registerSprite(info)) {
            info = (TextureAtlasSprite.Info)var10.next();
            k = Math.min(k, Math.min(info.width(), info.height()));
            q = Math.min(Integer.lowestOneBit(info.width()), Integer.lowestOneBit(info.height()));
            if (q < l) {
                LOGGER.warn("Texture {} with size {}x{} limits mip level from {} to {}", info.name(), info.width(), info.height(), Mth.log2(l), Mth.log2(q));
                l = q;
            }
        }

        int n = Math.min(k, l);
        int o = Mth.log2(n);
        if (o < i) {
            LOGGER.warn("{}: dropping miplevel from {} to {}, because of minimum power of two: {}", this.location, i, o, n);
            q = o;
        } else {
            q = i;
        }

        profilerFiller.popPush("register");
        stitcher.registerSprite(MissingTextureAtlasSprite.info());
        profilerFiller.popPush("stitching");

        try {
            stitcher.stitch();
        } catch (StitcherException var16) {
            CrashReport crashReport = CrashReport.forThrowable(var16, "Stitching");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Stitcher");
            crashReportCategory.setDetail("Sprites", var16.getAllSprites().stream().map((infox) -> {
                return String.format(Locale.ROOT, "%s[%dx%d]", infox.name(), infox.width(), infox.height());
            }).collect(Collectors.joining(",")));
            crashReportCategory.setDetail("Max Texture Size", (Object)j);
            throw new ReportedException(crashReport);
        }

        profilerFiller.popPush("loading");
        List<TextureAtlasSprite> list = this.getLoadedSprites(resourceManager, stitcher, q);
        profilerFiller.pop();
        return new Preparations(set, stitcher.getWidth(), stitcher.getHeight(), q, list);
    }

    private Collection<TextureAtlasSprite.Info> getBasicSpriteInfos(ResourceManager resourceManager, Set<ResourceLocation> set) {
        List<CompletableFuture<?>> list = Lists.newArrayList();
        Queue<TextureAtlasSprite.Info> queue = new ConcurrentLinkedQueue();
        Iterator var5 = set.iterator();

        while(var5.hasNext()) {
            ResourceLocation resourceLocation = (ResourceLocation)var5.next();
            if (!MissingTextureAtlasSprite.getLocation().equals(resourceLocation)) {
                list.add(CompletableFuture.runAsync(() -> {
                    ResourceLocation resourceLocation2 = this.getResourceLocation(resourceLocation);
                    Optional<Resource> optional = resourceManager.getResource(resourceLocation2);
                    if (optional.isEmpty()) {
                        LOGGER.error((String)"Using missing texture, file {} not found", (Object)resourceLocation2);
                    } else {
                        Resource resource = (Resource)optional.get();

                        PngInfo pngInfo3;
                        try {
                            InputStream inputStream = resource.open();

                            try {
                                Objects.requireNonNull(resourceLocation2);
                                pngInfo3 = new PngInfo(resourceLocation2::toString, inputStream);
                            } catch (Throwable var14) {
                                if (inputStream != null) {
                                    try {
                                        inputStream.close();
                                    } catch (Throwable var12) {
                                        var14.addSuppressed(var12);
                                    }
                                }

                                throw var14;
                            }

                            if (inputStream != null) {
                                inputStream.close();
                            }
                        } catch (IOException var15) {
                            LOGGER.error((String)"Using missing texture, unable to load {} : {}", (Object)resourceLocation2, (Object)var15);
                            return;
                        }

                        AnimationMetadataSection animationMetadataSection2;
                        try {
                            animationMetadataSection2 = (AnimationMetadataSection)resource.metadata().getSection(AnimationMetadataSection.SERIALIZER).orElse(AnimationMetadataSection.EMPTY);
                        } catch (Exception var13) {
                            LOGGER.error((String)"Unable to parse metadata from {} : {}", (Object)resourceLocation2, (Object)var13);
                            return;
                        }

                        Pair<Integer, Integer> pair = animationMetadataSection2.getFrameSize(pngInfo3.width, pngInfo3.height);
                        TextureAtlasSprite.Info info = new TextureAtlasSprite.Info(resourceLocation, (Integer)pair.getFirst(), (Integer)pair.getSecond(), animationMetadataSection2);
                        queue.add(info);
                    }
                }, Util.backgroundExecutor()));
            }
        }

        CompletableFuture.allOf((CompletableFuture[])list.toArray(new CompletableFuture[0])).join();
        return queue;
    }

    private List<TextureAtlasSprite> getLoadedSprites(ResourceManager resourceManager, Stitcher stitcher, int i) {
        Queue<TextureAtlasSprite> queue = new ConcurrentLinkedQueue();
        List<CompletableFuture<?>> list = Lists.newArrayList();
        stitcher.gatherSprites((info, j, k, l, m) -> {
            if (info == MissingTextureAtlasSprite.info()) {
                MissingTextureAtlasSprite missingTextureAtlasSprite = MissingTextureAtlasSprite.newInstance(this, i, j, k, l, m);
                queue.add(missingTextureAtlasSprite);
            } else {
                list.add(CompletableFuture.runAsync(() -> {
                    TextureAtlasSprite textureAtlasSprite = this.load(resourceManager, info, j, k, i, l, m);
                    if (textureAtlasSprite != null) {
                        queue.add(textureAtlasSprite);
                    }

                }, Util.backgroundExecutor()));
            }

        });
        CompletableFuture.allOf((CompletableFuture[])list.toArray(new CompletableFuture[0])).join();
        return Lists.newArrayList((Iterable)queue);
    }

    @Nullable
    private TextureAtlasSprite load(ResourceManager resourceManager, TextureAtlasSprite.Info info, int i, int j, int k, int l, int m) {
        ResourceLocation resourceLocation = this.getResourceLocation(info.name());

        try {
            InputStream inputStream = resourceManager.open(resourceLocation);

            TextureAtlasSprite var11;
            try {
                NativeImage nativeImage = NativeImage.read(inputStream);
                var11 = new TextureAtlasSprite(this, info, k, i, j, l, m, nativeImage);
            } catch (Throwable var13) {
                if (inputStream != null) {
                    try {
                        inputStream.close();
                    } catch (Throwable var12) {
                        var13.addSuppressed(var12);
                    }
                }

                throw var13;
            }

            if (inputStream != null) {
                inputStream.close();
            }

            return var11;
        } catch (RuntimeException var14) {
            LOGGER.error((String)"Unable to parse metadata from {}", (Object)resourceLocation, (Object)var14);
            return null;
        } catch (IOException var15) {
            LOGGER.error((String)"Using missing texture, unable to load {}", (Object)resourceLocation, (Object)var15);
            return null;
        }
    }

    private ResourceLocation getResourceLocation(ResourceLocation resourceLocation) {
        return new ResourceLocation(resourceLocation.getNamespace(), String.format(Locale.ROOT, "textures/%s%s", resourceLocation.getPath(), ".png"));
    }

    public void cycleAnimationFrames() {
        this.bind();
        Iterator var1 = this.animatedTextures.iterator();

        while(var1.hasNext()) {
            Tickable tickable = (Tickable)var1.next();
            tickable.tick();
        }

    }

    public void tick() {
        if (!RenderSystem.isOnRenderThread()) {
            RenderSystem.recordRenderCall(this::cycleAnimationFrames);
        } else {
            this.cycleAnimationFrames();
        }

    }

    public TextureAtlasSprite getSprite(ResourceLocation resourceLocation) {
        TextureAtlasSprite textureAtlasSprite = (TextureAtlasSprite)this.texturesByName.get(resourceLocation);
        return textureAtlasSprite == null ? (TextureAtlasSprite)this.texturesByName.get(MissingTextureAtlasSprite.getLocation()) : textureAtlasSprite;
    }

    public void clearTextureData() {
        Iterator var1 = this.texturesByName.values().iterator();

        while(var1.hasNext()) {
            TextureAtlasSprite textureAtlasSprite = (TextureAtlasSprite)var1.next();
            textureAtlasSprite.close();
        }

        this.texturesByName.clear();
        this.animatedTextures.clear();
    }

    public ResourceLocation location() {
        return this.location;
    }

    public void updateFilter(Preparations preparations) {
        this.setFilter(false, preparations.mipLevel > 0);
    }

    static {
        LOCATION_BLOCKS = InventoryMenu.BLOCK_ATLAS;
        LOCATION_PARTICLES = new ResourceLocation("textures/atlas/particles.png");
    }

    @Environment(EnvType.CLIENT)
    public static class Preparations {
        final Set<ResourceLocation> sprites;
        final int width;
        final int height;
        final int mipLevel;
        final List<TextureAtlasSprite> regions;

        public Preparations(Set<ResourceLocation> set, int i, int j, int k, List<TextureAtlasSprite> list) {
            this.sprites = set;
            this.width = i;
            this.height = j;
            this.mipLevel = k;
            this.regions = list;
        }
    }
}

