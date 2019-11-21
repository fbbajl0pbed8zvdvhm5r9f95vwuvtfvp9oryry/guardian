package net.minecraft.client.texture;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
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
import net.minecraft.class_1058$class_4727;
import net.minecraft.client.resource.metadata.AnimationResourceMetadata;
import net.minecraft.client.util.PngFile;
import net.minecraft.container.PlayerContainer;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.profiler.Profiler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class SpriteAtlasTexture extends AbstractTexture implements TextureTickListener {
    private static final Logger LOGGER = LogManager.getLogger();
    @Deprecated
    public static final Identifier BLOCK_ATLAS_TEX = PlayerContainer.field_21668;
    @Deprecated
    public static final Identifier PARTICLE_ATLAS_TEX = new Identifier("textures/atlas/particles.png");
    private final List<Sprite> animatedSprites = Lists.newArrayList();
    private final Set<Identifier> spritesToLoad = Sets.newHashSet();
    private final Map<Identifier, Sprite> sprites = Maps.newHashMap();
    private final Identifier field_21749;
    private final int maxTextureSize;
    private int mipLevel;

    public SpriteAtlasTexture(Identifier identifier) {
        this.field_21749 = identifier;
        this.maxTextureSize = RenderSystem.maxSupportedTextureSize();
    }

    @Override
    public void load(ResourceManager manager) throws IOException {
    }

    public void upload(SpriteAtlasTexture.Data data) {
        this.spritesToLoad.clear();
        this.spritesToLoad.addAll(data.spriteIds);
        LOGGER.info("Created: {}x{} {}-atlas", data.width, data.height, this.field_21749);
        TextureUtil.prepareImage(this.getGlId(), this.mipLevel, data.width, data.height);
        this.clear();

        for (Sprite sprite : data.sprites) {
            this.sprites.put(sprite.getId(), sprite);

            try {
                sprite.upload();
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.create(throwable, "Stitching texture atlas");
                CrashReportSection crashReportSection = crashReport.addElement("Texture being stitched together");
                crashReportSection.add("Atlas path", this.field_21749);
                crashReportSection.add("Sprite", sprite);
                throw new CrashException(crashReport);
            }

            if (sprite.isAnimated()) {
                this.animatedSprites.add(sprite);
            }
        }
    }

    public SpriteAtlasTexture.Data stitch(ResourceManager resourceManager, Stream<Identifier> stream, Profiler profiler, int i) {
        profiler.push("preparing");
        Set<Identifier> set = stream.peek(identifier -> {
            if (identifier == null) {
                throw new IllegalArgumentException("Location cannot be null!");
            }
        }).collect(Collectors.toSet());
        int j = this.maxTextureSize;
        TextureStitcher textureStitcher = new TextureStitcher(j, j, i);
        int k = Integer.MAX_VALUE;
        int l = 1 << i;
        profiler.swap("extracting_frames");

        for (class_1058$class_4727 lvt11 : this.loadSprites(resourceManager, set)) {
            k = Math.min(k, Math.min(lvt11.method_24123(), lvt11.method_24125()));
            int m = Math.min(Integer.lowestOneBit(lvt11.method_24123()), Integer.lowestOneBit(lvt11.method_24125()));
            if (m < l) {
                LOGGER.warn(
                    "Texture {} with size {}x{} limits mip level from {} to {}",
                    lvt11.method_24121(),
                    lvt11.method_24123(),
                    lvt11.method_24125(),
                    MathHelper.log2(l),
                    MathHelper.log2(m)
                );
                l = m;
            }

            textureStitcher.add(lvt11);
        }

        int n = Math.min(k, l);
        int o = MathHelper.log2(n);
        this.mipLevel = i;
        if (o < this.mipLevel) {
            LOGGER.warn("{}: dropping miplevel from {} to {}, because of minimum power of two: {}", this.field_21749, this.mipLevel, o, n);
            this.mipLevel = o;
        }

        profiler.swap("register");
        textureStitcher.add(MissingSprite.method_24104());
        profiler.swap("stitching");

        try {
            textureStitcher.stitch();
        } catch (TextureStitcherCannotFitException textureStitcherCannotFitException) {
            CrashReport crashReport = CrashReport.create(textureStitcherCannotFitException, "Stitching");
            CrashReportSection crashReportSection = crashReport.addElement("Stitcher");
            crashReportSection.add(
                "Sprites",
                textureStitcherCannotFitException.getSprites()
                    .stream()
                    .map(lvt0 -> String.format("%s[%dx%d]", lvt0.method_24121(), lvt0.method_24123(), lvt0.method_24125()))
                    .collect(Collectors.joining(","))
            );
            crashReportSection.add("Max Texture Size", j);
            throw new CrashException(crashReport);
        }

        profiler.swap("loading");
        List<Sprite> list = this.loadSprites(resourceManager, textureStitcher);
        profiler.pop();
        return new SpriteAtlasTexture.Data(set, textureStitcher.getWidth(), textureStitcher.getHeight(), list);
    }

    private Collection<class_1058$class_4727> loadSprites(ResourceManager resourceManager, Set<Identifier> set) {
        List<CompletableFuture<?>> list = Lists.newArrayList();
        ConcurrentLinkedQueue<class_1058$class_4727> concurrentLinkedQueue = new ConcurrentLinkedQueue<>();

        for (Identifier identifier : set) {
            if (!MissingSprite.getMissingSpriteId().equals(identifier)) {
                list.add(CompletableFuture.runAsync(() -> {
                    Identifier identifier2 = this.getTexturePath(identifier);

                    class_1058$class_4727 lvt5;
                    try (Resource resource = resourceManager.getResource(identifier2)) {
                        PngFile pngFile = new PngFile(resource.toString(), resource.getInputStream());
                        AnimationResourceMetadata animationResourceMetadata = resource.getMetadata(AnimationResourceMetadata.READER);
                        if (animationResourceMetadata == null) {
                            animationResourceMetadata = AnimationResourceMetadata.field_21768;
                        }

                        Pair<Integer, Integer> pair = animationResourceMetadata.method_24141(pngFile.width, pngFile.height);
                        lvt5 = new class_1058$class_4727(identifier, pair.getFirst(), pair.getSecond(), animationResourceMetadata);
                    } catch (RuntimeException runtimeException) {
                        LOGGER.error("Unable to parse metadata from {} : {}", identifier2, runtimeException);
                        return;
                    } catch (IOException iOException) {
                        LOGGER.error("Using missing texture, unable to load {} : {}", identifier2, iOException);
                        return;
                    }

                    concurrentLinkedQueue.add(lvt5);
                }, Util.getServerWorkerExecutor()));
            }
        }

        CompletableFuture.allOf(list.toArray(new CompletableFuture[0])).join();
        return concurrentLinkedQueue;
    }

    private List<Sprite> loadSprites(ResourceManager resourceManager, TextureStitcher stitcher) {
        ConcurrentLinkedQueue<Sprite> concurrentLinkedQueue = new ConcurrentLinkedQueue<>();
        List<CompletableFuture<?>> list = Lists.newArrayList();
        stitcher.getStitchedSprites((lvt4, i, j, k, l) -> {
            if (lvt4 == MissingSprite.method_24104()) {
                MissingSprite missingSprite = MissingSprite.getMissingSprite(this, this.mipLevel, i, j, k, l);
                concurrentLinkedQueue.add(missingSprite);
            } else {
                list.add(CompletableFuture.runAsync(() -> {
                    Sprite sprite = this.loadSprite(resourceManager, lvt4, i, j, k, l);
                    if (sprite != null) {
                        concurrentLinkedQueue.add(sprite);
                    }
                }, Util.getServerWorkerExecutor()));
            }
        });
        CompletableFuture.allOf(list.toArray(new CompletableFuture[0])).join();
        return Lists.newArrayList(concurrentLinkedQueue);
    }

    @Nullable
    private Sprite loadSprite(ResourceManager container, class_1058$class_4727 lvt2, int i, int j, int k, int l) {
        Identifier identifier = this.getTexturePath(lvt2.method_24121());

        try (Resource resource = container.getResource(identifier)) {
            NativeImage nativeImage = NativeImage.read(resource.getInputStream());
            return new Sprite(this, lvt2, this.mipLevel, i, j, k, l, nativeImage);
        } catch (RuntimeException runtimeException) {
            LOGGER.error("Unable to parse metadata from {}", identifier, runtimeException);
            return null;
        } catch (IOException iOException) {
            LOGGER.error("Using missing texture, unable to load {}", identifier, iOException);
            return null;
        }
    }

    private Identifier getTexturePath(Identifier identifier) {
        return new Identifier(identifier.getNamespace(), String.format("textures/%s%s", identifier.getPath(), ".png"));
    }

    public void tickAnimatedSprites() {
        this.bindTexture();

        for (Sprite sprite : this.animatedSprites) {
            sprite.tickAnimation();
        }
    }

    @Override
    public void method_22604() {
        if (!RenderSystem.isOnRenderThread()) {
            RenderSystem.recordRenderCall(this::tickAnimatedSprites);
        } else {
            this.tickAnimatedSprites();
        }
    }

    public void setMipLevel(int mipLevel) {
        this.mipLevel = mipLevel;
    }

    public Sprite getSprite(Identifier identifier) {
        Sprite sprite = this.sprites.get(identifier);
        return sprite == null ? this.sprites.get(MissingSprite.getMissingSpriteId()) : sprite;
    }

    public void clear() {
        for (Sprite sprite : this.sprites.values()) {
            sprite.destroy();
        }

        this.sprites.clear();
        this.animatedSprites.clear();
    }

    public Identifier method_24106() {
        return this.field_21749;
    }

    @Environment(EnvType.CLIENT)
    public static class Data {
        final Set<Identifier> spriteIds;
        final int width;
        final int height;
        final List<Sprite> sprites;

        public Data(Set<Identifier> spriteIds, int width, int height, List<Sprite> sprites) {
            this.spriteIds = spriteIds;
            this.width = width;
            this.height = height;
            this.sprites = sprites;
        }
    }
}

