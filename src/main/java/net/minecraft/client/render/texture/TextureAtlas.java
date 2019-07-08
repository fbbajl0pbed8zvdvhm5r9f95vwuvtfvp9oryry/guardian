package net.minecraft.client.render.texture;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.platform.PngInfo;
import com.mojang.blaze3d.platform.TextureUtil;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resource.metadata.AnimationMetadata;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.unmapped.C_74621486;
import net.minecraft.util.Utils;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.MathHelper;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class TextureAtlas extends AbstractTexture implements TickableTexture {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final Identifier BLOCKS_LOCATION = new Identifier("textures/atlas/blocks.png");
    public static final Identifier f_04249339 = new Identifier("textures/atlas/particles.png");
    public static final Identifier f_54509511 = new Identifier("textures/atlas/paintings.png");
    public static final Identifier f_90616538 = new Identifier("textures/atlas/mob_effects.png");
    private final List<TextureAtlasSprite> animatedSprites = Lists.newArrayList();
    private final Set<Identifier> spritesToLoad = Sets.newHashSet();
    private final Map<Identifier, TextureAtlasSprite> stitchedSprites = Maps.newHashMap();
    private final String path;
    private final int f_64663714;
    private int maxMipLevel;
    private final TextureAtlasSprite missingSprite = MissingTextureAtlasSprite.getInstance();

    public TextureAtlas(String string) {
        this.path = string;
        this.f_64663714 = Minecraft.getMaxTextureSize();
    }

    @Override
    public void load(ResourceManager resourceManager) throws IOException {
    }

    public void m_70235832(TextureAtlas.C_59162852 c_59162852) {
        this.spritesToLoad.clear();
        this.spritesToLoad.addAll(c_59162852.f_32692346);
        LOGGER.info("Created: {}x{} {}-atlas", c_59162852.f_19485401, c_59162852.f_70918076, this.path);
        TextureUtil.m_46691186(this.getGlId(), this.maxMipLevel, c_59162852.f_19485401, c_59162852.f_70918076);
        this.clear();

        for (TextureAtlasSprite textureAtlasSprite : c_59162852.f_44006754) {
            this.stitchedSprites.put(textureAtlasSprite.getName(), textureAtlasSprite);

            try {
                textureAtlasSprite.clearFrames();
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.of(throwable, "Stitching texture atlas");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Texture being stitched together");
                crashReportCategory.add("Atlas path", this.path);
                crashReportCategory.add("Sprite", textureAtlasSprite);
                throw new CrashException(crashReport);
            }

            if (textureAtlasSprite.isAnimated()) {
                this.animatedSprites.add(textureAtlasSprite);
            }
        }
    }

    public TextureAtlas.C_59162852 m_29655603(ResourceManager resourceManager, Iterable<Identifier> iterable, C_74621486 c_74621486) {
        Set<Identifier> set = Sets.newHashSet();
        c_74621486.push("preparing");
        iterable.forEach(identifier -> {
            if (identifier == null) {
                throw new IllegalArgumentException("Location cannot be null!");
            }

            set.add(identifier);
        });
        int i = this.f_64663714;
        Stitcher stitcher = new Stitcher(i, i, this.maxMipLevel);
        int j = Integer.MAX_VALUE;
        int k = 1 << this.maxMipLevel;
        c_74621486.swap("extracting_frames");

        for (TextureAtlasSprite textureAtlasSprite : this.m_50970647(resourceManager, set)) {
            j = Math.min(j, Math.min(textureAtlasSprite.getWidth(), textureAtlasSprite.getHeight()));
            int l = Math.min(Integer.lowestOneBit(textureAtlasSprite.getWidth()), Integer.lowestOneBit(textureAtlasSprite.getHeight()));
            if (l < k) {
                LOGGER.warn(
                    "Texture {} with size {}x{} limits mip level from {} to {}",
                    textureAtlasSprite.getName(),
                    textureAtlasSprite.getWidth(),
                    textureAtlasSprite.getHeight(),
                    MathHelper.log2(k),
                    MathHelper.log2(l)
                );
                k = l;
            }

            stitcher.registerSprite(textureAtlasSprite);
        }

        int m = Math.min(j, k);
        int n = MathHelper.log2(m);
        if (n < this.maxMipLevel) {
            LOGGER.warn("{}: dropping miplevel from {} to {}, because of minimum power of two: {}", this.path, this.maxMipLevel, n, m);
            this.maxMipLevel = n;
        }

        c_74621486.swap("mipmapping");
        this.missingSprite.applyMipmaps(this.maxMipLevel);
        c_74621486.swap("register");
        stitcher.registerSprite(this.missingSprite);
        c_74621486.swap("stitching");

        try {
            stitcher.stitch();
        } catch (StitcherException stitcherException) {
            CrashReport crashReport = CrashReport.of(stitcherException, "Stitching");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Stitcher");
            crashReportCategory.add(
                "Sprites",
                stitcherException.m_81292112()
                    .stream()
                    .map(
                        textureAtlasSprite -> String.format(
                            "%s[%dx%d]", textureAtlasSprite.getName(), textureAtlasSprite.getWidth(), textureAtlasSprite.getHeight()
                        )
                    )
                    .collect(Collectors.joining(","))
            );
            crashReportCategory.add("Max Texture Size", i);
            throw new CrashException(crashReport);
        }

        c_74621486.swap("loading");
        List<TextureAtlasSprite> list = this.m_97792833(resourceManager, stitcher);
        c_74621486.pop();
        return new TextureAtlas.C_59162852(set, stitcher.getWidth(), stitcher.getHeight(), list);
    }

    private Collection<TextureAtlasSprite> m_50970647(ResourceManager resourceManager, Set<Identifier> set) {
        List<CompletableFuture<?>> list = new ArrayList<>();
        ConcurrentLinkedQueue<TextureAtlasSprite> concurrentLinkedQueue = new ConcurrentLinkedQueue<>();

        for (Identifier identifier : set) {
            if (!this.missingSprite.getName().equals(identifier)) {
                list.add(CompletableFuture.runAsync(() -> {
                    Identifier identifier2 = this.getResourceId(identifier);

                    TextureAtlasSprite textureAtlasSprite;
                    try (Resource resource = resourceManager.getResource(identifier2)) {
                        PngInfo pngInfo = new PngInfo(resource.toString(), resource.asStream());
                        AnimationMetadata animationMetadata = resource.getMetadata(AnimationMetadata.SERIALIZER);
                        textureAtlasSprite = new TextureAtlasSprite(identifier, pngInfo, animationMetadata);
                    } catch (RuntimeException runtimeException) {
                        LOGGER.error("Unable to parse metadata from {} : {}", identifier2, runtimeException);
                        return;
                    } catch (IOException iOException) {
                        LOGGER.error("Using missing texture, unable to load {} : {}", identifier2, iOException);
                        return;
                    }

                    concurrentLinkedQueue.add(textureAtlasSprite);
                }, Utils.m_82786589()));
            }
        }

        CompletableFuture.allOf(list.toArray(new CompletableFuture[0])).join();
        return concurrentLinkedQueue;
    }

    private List<TextureAtlasSprite> m_97792833(ResourceManager resourceManager, Stitcher stitcher) {
        ConcurrentLinkedQueue<TextureAtlasSprite> concurrentLinkedQueue = new ConcurrentLinkedQueue<>();
        List<CompletableFuture<?>> list = new ArrayList<>();

        for (TextureAtlasSprite textureAtlasSprite : stitcher.collectSprites()) {
            if (textureAtlasSprite == this.missingSprite) {
                concurrentLinkedQueue.add(textureAtlasSprite);
            } else {
                list.add(CompletableFuture.runAsync(() -> {
                    if (this.loadSprite(resourceManager, textureAtlasSprite)) {
                        concurrentLinkedQueue.add(textureAtlasSprite);
                    }
                }, Utils.m_82786589()));
            }
        }

        CompletableFuture.allOf(list.toArray(new CompletableFuture[0])).join();
        return new ArrayList<>(concurrentLinkedQueue);
    }

    private boolean loadSprite(ResourceManager resourceManager, TextureAtlasSprite textureAtlasSprite) {
        Identifier identifier = this.getResourceId(textureAtlasSprite.getName());
        Resource resource = null;

        try {
            resource = resourceManager.getResource(identifier);
            textureAtlasSprite.load(resource, this.maxMipLevel + 1);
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
            textureAtlasSprite.applyMipmaps(this.maxMipLevel);
            return true;
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.of(throwable, "Applying mipmap");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Sprite being mipmapped");
            crashReportCategory.add("Sprite name", () -> textureAtlasSprite.getName().toString());
            crashReportCategory.add("Sprite size", () -> textureAtlasSprite.getWidth() + " x " + textureAtlasSprite.getHeight());
            crashReportCategory.add("Sprite frames", () -> textureAtlasSprite.getFrameCount() + " frames");
            crashReportCategory.add("Mipmap levels", this.maxMipLevel);
            throw new CrashException(crashReport);
        }
    }

    private Identifier getResourceId(Identifier identifier) {
        return new Identifier(identifier.getNamespace(), String.format("%s/%s%s", this.path, identifier.getPath(), ".png"));
    }

    public TextureAtlasSprite getSprite(String string) {
        return this.getSprite(new Identifier(string));
    }

    public void bindAndTick() {
        this.bind();

        for (TextureAtlasSprite textureAtlasSprite : this.animatedSprites) {
            textureAtlasSprite.tick();
        }
    }

    @Override
    public void tick() {
        this.bindAndTick();
    }

    public void setMaxMipLevel(int i) {
        this.maxMipLevel = i;
    }

    public TextureAtlasSprite getSprite(Identifier identifier) {
        TextureAtlasSprite textureAtlasSprite = this.stitchedSprites.get(identifier);
        return textureAtlasSprite == null ? this.missingSprite : textureAtlasSprite;
    }

    public void clear() {
        for (TextureAtlasSprite textureAtlasSprite : this.stitchedSprites.values()) {
            textureAtlasSprite.clear();
        }

        this.stitchedSprites.clear();
        this.animatedSprites.clear();
    }

    @Environment(EnvType.CLIENT)
    public static class C_59162852 {
        final Set<Identifier> f_32692346;
        final int f_19485401;
        final int f_70918076;
        final List<TextureAtlasSprite> f_44006754;

        public C_59162852(Set<Identifier> set, int i, int j, List<TextureAtlasSprite> list) {
            this.f_32692346 = set;
            this.f_19485401 = i;
            this.f_70918076 = j;
            this.f_44006754 = list;
        }
    }
}

