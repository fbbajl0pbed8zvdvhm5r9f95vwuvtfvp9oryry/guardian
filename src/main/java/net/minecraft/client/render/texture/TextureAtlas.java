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
import net.minecraft.unmapped.C_5142493;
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
    public static final Identifier f_0408333 = new Identifier("textures/atlas/particles.png");
    public static final Identifier f_2300071 = new Identifier("textures/atlas/paintings.png");
    public static final Identifier f_5891195 = new Identifier("textures/atlas/mob_effects.png");
    private final List<TextureAtlasSprite> animatedSprites = Lists.newArrayList();
    private final Set<Identifier> spritesToLoad = Sets.newHashSet();
    private final Map<Identifier, TextureAtlasSprite> stitchedSprites = Maps.newHashMap();
    private final String path;
    private final int f_4588054;
    private int maxMipLevel;
    private final TextureAtlasSprite missingSprite = MissingTextureAtlasSprite.getInstance();

    public TextureAtlas(String string) {
        this.path = string;
        this.f_4588054 = Minecraft.getMaxTextureSize();
    }

    @Override
    public void load(ResourceManager resourceManager) throws IOException {
    }

    public void m_3299210(TextureAtlas.C_5897828 c_5897828) {
        this.spritesToLoad.clear();
        this.spritesToLoad.addAll(c_5897828.f_3904146);
        LOGGER.info("Created: {}x{} {}-atlas", c_5897828.f_7364706, c_5897828.f_2608719, this.path);
        TextureUtil.prepareImage(this.getGlId(), this.maxMipLevel, c_5897828.f_7364706, c_5897828.f_2608719);
        this.clear();

        for (TextureAtlasSprite textureAtlasSprite : c_5897828.f_5986760) {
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

    public TextureAtlas.C_5897828 m_7090936(ResourceManager resourceManager, Iterable<Identifier> iterable, C_5142493 c_5142493) {
        Set<Identifier> set = Sets.newHashSet();
        c_5142493.push("preparing");
        iterable.forEach(identifier -> {
            if (identifier == null) {
                throw new IllegalArgumentException("Location cannot be null!");
            }

            set.add(identifier);
        });
        int i = this.f_4588054;
        Stitcher stitcher = new Stitcher(i, i, this.maxMipLevel);
        int j = Integer.MAX_VALUE;
        int k = 1 << this.maxMipLevel;
        c_5142493.swap("extracting_frames");

        for (TextureAtlasSprite textureAtlasSprite : this.m_8805044(resourceManager, set)) {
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

        c_5142493.swap("mipmapping");
        this.missingSprite.applyMipmaps(this.maxMipLevel);
        c_5142493.swap("register");
        stitcher.registerSprite(this.missingSprite);
        c_5142493.swap("stitching");

        try {
            stitcher.stitch();
        } catch (StitcherException stitcherException) {
            CrashReport crashReport = CrashReport.of(stitcherException, "Stitching");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Stitcher");
            crashReportCategory.add(
                "Sprites",
                stitcherException.m_5121950()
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

        c_5142493.swap("loading");
        List<TextureAtlasSprite> list = this.m_1640927(resourceManager, stitcher);
        c_5142493.pop();
        return new TextureAtlas.C_5897828(set, stitcher.getWidth(), stitcher.getHeight(), list);
    }

    private Collection<TextureAtlasSprite> m_8805044(ResourceManager resourceManager, Set<Identifier> set) {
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
                }, Utils.m_5883471()));
            }
        }

        CompletableFuture.allOf(list.toArray(new CompletableFuture[0])).join();
        return concurrentLinkedQueue;
    }

    private List<TextureAtlasSprite> m_1640927(ResourceManager resourceManager, Stitcher stitcher) {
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
                }, Utils.m_5883471()));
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
    public static class C_5897828 {
        final Set<Identifier> f_3904146;
        final int f_7364706;
        final int f_2608719;
        final List<TextureAtlasSprite> f_5986760;

        public C_5897828(Set<Identifier> set, int i, int j, List<TextureAtlasSprite> list) {
            this.f_3904146 = set;
            this.f_7364706 = i;
            this.f_2608719 = j;
            this.f_5986760 = list;
        }
    }
}

