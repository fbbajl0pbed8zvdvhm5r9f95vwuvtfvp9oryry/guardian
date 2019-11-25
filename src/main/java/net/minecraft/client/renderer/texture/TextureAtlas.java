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
import java.util.Iterator;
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
    public static final ResourceLocation LOCATION_BLOCKS;
    @Deprecated
    public static final ResourceLocation LOCATION_PARTICLES;
    private final List<TextureAtlasSprite> animatedTextures = Lists.newArrayList();
    private final Set<ResourceLocation> sprites = Sets.newHashSet();
    private final Map<ResourceLocation, TextureAtlasSprite> texturesByName = Maps.newHashMap();
    private final ResourceLocation location;
    private final int maxSupportedTextureSize;

    public TextureAtlas(ResourceLocation resourceLocation) {
        this.location = resourceLocation;
        this.maxSupportedTextureSize = RenderSystem.maxSupportedTextureSize();
    }

    public void load(ResourceManager resourceManager) throws IOException {
    }

    public void reload(Preparations preparations) {
        this.sprites.clear();
        this.sprites.addAll(preparations.sprites);
        LOGGER.info((String)"Created: {}x{}x{} {}-atlas", (Object)preparations.width, preparations.height, preparations.mipLevel, this.location);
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

            if (textureAtlasSprite.isAnimation()) {
                this.animatedTextures.add(textureAtlasSprite);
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
                LOGGER.warn((String)"Texture {} with size {}x{} limits mip level from {} to {}", (Object)info.name(), info.width(), info.height(), Mth.log2(l), Mth.log2(q));
                l = q;
            }
        }

        int n = Math.min(k, l);
        int o = Mth.log2(n);
        if (o < i) {
            LOGGER.warn((String)"{}: dropping miplevel from {} to {}, because of minimum power of two: {}", (Object)this.location, i, o, n);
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
                return String.format("%s[%dx%d]", infox.name(), infox.width(), infox.height());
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
        ConcurrentLinkedQueue<TextureAtlasSprite.Info> concurrentLinkedQueue = new ConcurrentLinkedQueue();
        Iterator var5 = set.iterator();

        while(var5.hasNext()) {
            ResourceLocation resourceLocation = (ResourceLocation)var5.next();
            if (!MissingTextureAtlasSprite.getLocation().equals(resourceLocation)) {
                list.add(CompletableFuture.runAsync(() -> {
                    ResourceLocation resourceLocation2 = this.getResourceLocation(resourceLocation);

                    TextureAtlasSprite.Info info3;
                    try {
                        Resource resource = resourceManager.getResource(resourceLocation2);
                        Throwable var7 = null;

                        try {
                            PngInfo pngInfo = new PngInfo(resource.toString(), resource.getInputStream());
                            AnimationMetadataSection animationMetadataSection = (AnimationMetadataSection)resource.getMetadata(AnimationMetadataSection.SERIALIZER);
                            if (animationMetadataSection == null) {
                                animationMetadataSection = AnimationMetadataSection.EMPTY;
                            }

                            Pair<Integer, Integer> pair = animationMetadataSection.getFrameSize(pngInfo.width, pngInfo.height);
                            info3 = new TextureAtlasSprite.Info(resourceLocation, (Integer)pair.getFirst(), (Integer)pair.getSecond(), animationMetadataSection);
                        } catch (Throwable var20) {
                            var7 = var20;
                            throw var20;
                        } finally {
                            if (resource != null) {
                                if (var7 != null) {
                                    try {
                                        resource.close();
                                    } catch (Throwable var19) {
                                        var7.addSuppressed(var19);
                                    }
                                } else {
                                    resource.close();
                                }
                            }

                        }
                    } catch (RuntimeException var22) {
                        LOGGER.error((String)"Unable to parse metadata from {} : {}", (Object)resourceLocation2, (Object)var22);
                        return;
                    } catch (IOException var23) {
                        LOGGER.error((String)"Using missing texture, unable to load {} : {}", (Object)resourceLocation2, (Object)var23);
                        return;
                    }

                    concurrentLinkedQueue.add(info3);
                }, Util.backgroundExecutor()));
            }
        }

        CompletableFuture.allOf((CompletableFuture[])list.toArray(new CompletableFuture[0])).join();
        return concurrentLinkedQueue;
    }

    private List<TextureAtlasSprite> getLoadedSprites(ResourceManager resourceManager, Stitcher stitcher, int i) {
        ConcurrentLinkedQueue<TextureAtlasSprite> concurrentLinkedQueue = new ConcurrentLinkedQueue();
        List<CompletableFuture<?>> list = Lists.newArrayList();
        stitcher.gatherSprites((info, j, k, l, m) -> {
            if (info == MissingTextureAtlasSprite.info()) {
                MissingTextureAtlasSprite missingTextureAtlasSprite = MissingTextureAtlasSprite.newInstance(this, i, j, k, l, m);
                concurrentLinkedQueue.add(missingTextureAtlasSprite);
            } else {
                list.add(CompletableFuture.runAsync(() -> {
                    TextureAtlasSprite textureAtlasSprite = this.load(resourceManager, info, j, k, i, l, m);
                    if (textureAtlasSprite != null) {
                        concurrentLinkedQueue.add(textureAtlasSprite);
                    }

                }, Util.backgroundExecutor()));
            }

        });
        CompletableFuture.allOf((CompletableFuture[])list.toArray(new CompletableFuture[0])).join();
        return Lists.newArrayList((Iterable)concurrentLinkedQueue);
    }

    @Nullable
    private TextureAtlasSprite load(ResourceManager resourceManager, TextureAtlasSprite.Info info, int i, int j, int k, int l, int m) {
        ResourceLocation resourceLocation = this.getResourceLocation(info.name());

        try {
            Resource resource = resourceManager.getResource(resourceLocation);
            Throwable var10 = null;

            TextureAtlasSprite var12;
            try {
                NativeImage nativeImage = NativeImage.read(resource.getInputStream());
                var12 = new TextureAtlasSprite(this, info, k, i, j, l, m, nativeImage);
            } catch (Throwable var23) {
                var10 = var23;
                throw var23;
            } finally {
                if (resource != null) {
                    if (var10 != null) {
                        try {
                            resource.close();
                        } catch (Throwable var22) {
                            var10.addSuppressed(var22);
                        }
                    } else {
                        resource.close();
                    }
                }

            }

            return var12;
        } catch (RuntimeException var25) {
            LOGGER.error((String)"Unable to parse metadata from {}", (Object)resourceLocation, (Object)var25);
            return null;
        } catch (IOException var26) {
            LOGGER.error((String)"Using missing texture, unable to load {}", (Object)resourceLocation, (Object)var26);
            return null;
        }
    }

    private ResourceLocation getResourceLocation(ResourceLocation resourceLocation) {
        return new ResourceLocation(resourceLocation.getNamespace(), String.format("textures/%s%s", resourceLocation.getPath(), ".png"));
    }

    public void cycleAnimationFrames() {
        this.bind();
        Iterator var1 = this.animatedTextures.iterator();

        while(var1.hasNext()) {
            TextureAtlasSprite textureAtlasSprite = (TextureAtlasSprite)var1.next();
            textureAtlasSprite.cycleFrames();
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

