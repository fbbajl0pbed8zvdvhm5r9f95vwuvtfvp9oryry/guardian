package net.minecraft.client.texture;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.AnimationResourceMetadata;
import net.minecraft.client.util.PngFile;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.profiler.Profiler;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class SpriteAtlasTexture extends AbstractTexture implements TextureTickListener {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final Identifier BLOCK_ATLAS_TEX = new Identifier("textures/atlas/blocks.png");
    public static final Identifier PARTICLE_ATLAS_TEX = new Identifier("textures/atlas/particles.png");
    public static final Identifier PAINTING_ATLAS_TEX = new Identifier("textures/atlas/paintings.png");
    public static final Identifier STATUS_EFFECT_ATLAS_TEX = new Identifier("textures/atlas/mob_effects.png");
    private final List<Sprite> animatedSprites = Lists.newArrayList();
    private final Set<Identifier> spritesToLoad = Sets.newHashSet();
    private final Map<Identifier, Sprite> sprites = Maps.newHashMap();
    private final String atlasPath;
    private final int maxTextureSize;
    private int mipLevel;
    private final Sprite missingSprite = MissingSprite.getMissingSprite();

    public SpriteAtlasTexture(String atlasPath) {
        this.atlasPath = atlasPath;
        this.maxTextureSize = RenderSystem.maxSupportedTextureSize();
    }

    @Override
    public void load(ResourceManager resourceManager) throws IOException {
    }

    public void upload(SpriteAtlasTexture.Data data) {
        this.spritesToLoad.clear();
        this.spritesToLoad.addAll(data.spriteIds);
        LOGGER.info("Created: {}x{} {}-atlas", data.width, data.height, this.atlasPath);
        TextureUtil.prepareImage(this.getGlId(), this.mipLevel, data.width, data.height);
        this.clear();

        for (Sprite sprite : data.sprites) {
            this.sprites.put(sprite.getId(), sprite);

            try {
                sprite.upload();
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.create(throwable, "Stitching texture atlas");
                CrashReportSection crashReportSection = crashReport.addElement("Texture being stitched together");
                crashReportSection.add("Atlas path", this.atlasPath);
                crashReportSection.add("Sprite", sprite);
                throw new CrashException(crashReport);
            }

            if (sprite.isAnimated()) {
                this.animatedSprites.add(sprite);
            }
        }
    }

    public SpriteAtlasTexture.Data stitch(ResourceManager resourceManager, Iterable<Identifier> iterable, Profiler profiler) {
        Set<Identifier> set = Sets.newHashSet();
        profiler.push("preparing");
        iterable.forEach(identifier -> {
            if (identifier == null) {
                throw new IllegalArgumentException("Location cannot be null!");
            }

            set.add(identifier);
        });
        int i = this.maxTextureSize;
        TextureStitcher textureStitcher = new TextureStitcher(i, i, this.mipLevel);
        int j = Integer.MAX_VALUE;
        int k = 1 << this.mipLevel;
        profiler.swap("extracting_frames");

        for (Sprite sprite : this.loadSprites(resourceManager, set)) {
            j = Math.min(j, Math.min(sprite.getWidth(), sprite.getHeight()));
            int l = Math.min(Integer.lowestOneBit(sprite.getWidth()), Integer.lowestOneBit(sprite.getHeight()));
            if (l < k) {
                LOGGER.warn(
                    "Texture {} with size {}x{} limits mip level from {} to {}",
                    sprite.getId(),
                    sprite.getWidth(),
                    sprite.getHeight(),
                    MathHelper.log2(k),
                    MathHelper.log2(l)
                );
                k = l;
            }

            textureStitcher.add(sprite);
        }

        int m = Math.min(j, k);
        int n = MathHelper.log2(m);
        if (n < this.mipLevel) {
            LOGGER.warn("{}: dropping miplevel from {} to {}, because of minimum power of two: {}", this.atlasPath, this.mipLevel, n, m);
            this.mipLevel = n;
        }

        profiler.swap("mipmapping");
        this.missingSprite.generateMipmaps(this.mipLevel);
        profiler.swap("register");
        textureStitcher.add(this.missingSprite);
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
                    .map(sprite -> String.format("%s[%dx%d]", sprite.getId(), sprite.getWidth(), sprite.getHeight()))
                    .collect(Collectors.joining(","))
            );
            crashReportSection.add("Max Texture Size", i);
            throw new CrashException(crashReport);
        }

        profiler.swap("loading");
        List<Sprite> list = this.loadSprites(resourceManager, textureStitcher);
        profiler.pop();
        return new SpriteAtlasTexture.Data(set, textureStitcher.getWidth(), textureStitcher.getHeight(), list);
    }

    private Collection<Sprite> loadSprites(ResourceManager resourceManager, Set<Identifier> set) {
        List<CompletableFuture<?>> list = Lists.newArrayList();
        ConcurrentLinkedQueue<Sprite> concurrentLinkedQueue = new ConcurrentLinkedQueue<>();

        for (Identifier identifier : set) {
            if (!this.missingSprite.getId().equals(identifier)) {
                list.add(CompletableFuture.runAsync(() -> {
                    Identifier identifier2 = this.getTexturePath(identifier);

                    Sprite sprite;
                    try (Resource resource = resourceManager.getResource(identifier2)) {
                        PngFile pngFile = new PngFile(resource.toString(), resource.getInputStream());
                        AnimationResourceMetadata animationResourceMetadata = resource.getMetadata(AnimationResourceMetadata.READER);
                        sprite = new Sprite(identifier, pngFile, animationResourceMetadata);
                    } catch (RuntimeException runtimeException) {
                        LOGGER.error("Unable to parse metadata from {} : {}", identifier2, runtimeException);
                        return;
                    } catch (IOException iOException) {
                        LOGGER.error("Using missing texture, unable to load {} : {}", identifier2, iOException);
                        return;
                    }

                    concurrentLinkedQueue.add(sprite);
                }, Util.getServerWorkerExecutor()));
            }
        }

        CompletableFuture.allOf(list.toArray(new CompletableFuture[0])).join();
        return concurrentLinkedQueue;
    }

    private List<Sprite> loadSprites(ResourceManager resourceManager, TextureStitcher stitcher) {
        ConcurrentLinkedQueue<Sprite> concurrentLinkedQueue = new ConcurrentLinkedQueue<>();
        List<CompletableFuture<?>> list = Lists.newArrayList();

        for (Sprite sprite : stitcher.getStitchedSprites()) {
            if (sprite == this.missingSprite) {
                concurrentLinkedQueue.add(sprite);
            } else {
                list.add(CompletableFuture.runAsync(() -> {
                    if (this.loadSprite(resourceManager, sprite)) {
                        concurrentLinkedQueue.add(sprite);
                    }
                }, Util.getServerWorkerExecutor()));
            }
        }

        CompletableFuture.allOf(list.toArray(new CompletableFuture[0])).join();
        return Lists.newArrayList(concurrentLinkedQueue);
    }

    private boolean loadSprite(ResourceManager container, Sprite sprite) {
        Identifier identifier = this.getTexturePath(sprite.getId());
        Resource resource = null;

        try {
            resource = container.getResource(identifier);
            sprite.load(resource, this.mipLevel + 1);
        } catch (RuntimeException runtimeException) {
            LOGGER.error("Unable to parse metadata from {}", identifier, runtimeException);
            return false;
        } catch (IOException iOException) {
            LOGGER.error("Using missing texture, unable to load {}", identifier, iOException);
            return false;
        } finally {
            IOUtils.closeQuietly(resource);
        }

        try {
            sprite.generateMipmaps(this.mipLevel);
            return true;
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.create(throwable, "Applying mipmap");
            CrashReportSection crashReportSection = crashReport.addElement("Sprite being mipmapped");
            crashReportSection.add("Sprite name", () -> sprite.getId().toString());
            crashReportSection.add("Sprite size", () -> sprite.getWidth() + " x " + sprite.getHeight());
            crashReportSection.add("Sprite frames", () -> sprite.getFrameCount() + " frames");
            crashReportSection.add("Mipmap levels", this.mipLevel);
            throw new CrashException(crashReport);
        }
    }

    private Identifier getTexturePath(Identifier identifier) {
        return new Identifier(identifier.getNamespace(), String.format("%s/%s%s", this.atlasPath, identifier.getPath(), ".png"));
    }

    public Sprite getSprite(String string) {
        return this.getSprite(new Identifier(string));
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
        return sprite == null ? this.missingSprite : sprite;
    }

    public void clear() {
        for (Sprite sprite : this.sprites.values()) {
            sprite.destroy();
        }

        this.sprites.clear();
        this.animatedSprites.clear();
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

