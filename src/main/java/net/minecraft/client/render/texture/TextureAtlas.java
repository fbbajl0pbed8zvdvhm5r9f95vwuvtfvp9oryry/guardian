package net.minecraft.client.render.texture;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resource.Resource;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.resource.metadata.AnimationMetadata;
import net.minecraft.client.resource.metadata.TextureMetadata;
import net.minecraft.client.texture.SpriteSource;
import net.minecraft.resource.Identifier;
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
    public static final Identifier MISSING_TEXTURE_ID = new Identifier("missingno");
    public static final Identifier BLOCKS_LOCATION = new Identifier("textures/atlas/blocks.png");
    private final List<TextureAtlasSprite> animatedSprites = Lists.newArrayList();
    private final Map<String, TextureAtlasSprite> sourcedSprites = Maps.newHashMap();
    private final Map<String, TextureAtlasSprite> stitchedSprites = Maps.newHashMap();
    private final String path;
    private final SpriteSource spriteSource;
    private int maxMipLevel;
    private final TextureAtlasSprite missingSprite = new TextureAtlasSprite("missingno");

    public TextureAtlas(String string) {
        this(string, null);
    }

    public TextureAtlas(String string, SpriteSource spriteSource) {
        this.path = string;
        this.spriteSource = spriteSource;
    }

    private void loadMissingTexture() {
        int[] is = TextureUtil.MISSING_DATA;
        this.missingSprite.setWidth(16);
        this.missingSprite.setHeight(16);
        int[][] js = new int[this.maxMipLevel + 1][];
        js[0] = is;
        this.missingSprite.setFrames(Lists.newArrayList(js));
    }

    @Override
    public void load(ResourceManager resourceManager) throws IOException {
        if (this.spriteSource != null) {
            this.load(resourceManager, this.spriteSource);
        }
    }

    public void load(ResourceManager resourceManager, SpriteSource spriteSource) {
        this.sourcedSprites.clear();
        spriteSource.registerSprites(this);
        this.loadMissingTexture();
        this.clearGlId();
        this.loadAndStitch(resourceManager);
    }

    public void loadAndStitch(ResourceManager resourceManager) {
        int i = Minecraft.getMaxTextureSize();
        Stitcher stitcher = new Stitcher(i, i, true, 0, this.maxMipLevel);
        this.stitchedSprites.clear();
        this.animatedSprites.clear();
        int j = Integer.MAX_VALUE;
        int k = 1 << this.maxMipLevel;

        for (Entry<String, TextureAtlasSprite> entry : this.sourcedSprites.entrySet()) {
            TextureAtlasSprite textureAtlasSprite = entry.getValue();
            Identifier identifier = new Identifier(textureAtlasSprite.getName());
            Identifier identifier2 = this.getResourceId(identifier, 0);
            Resource resource = null;

            try {
                resource = resourceManager.getResource(identifier2);
                BufferedImage[] bufferedImages = new BufferedImage[1 + this.maxMipLevel];
                bufferedImages[0] = TextureUtil.readImage(resource.asStream());
                TextureMetadata textureMetadata = resource.getMetadata("texture");
                if (textureMetadata != null) {
                    List<Integer> list = textureMetadata.getMipmaps();
                    if (!list.isEmpty()) {
                        int l = bufferedImages[0].getWidth();
                        int m = bufferedImages[0].getHeight();
                        if (MathHelper.smallestEncompassingPowerOfTwo(l) != l || MathHelper.smallestEncompassingPowerOfTwo(m) != m) {
                            throw new RuntimeException("Unable to load extra miplevels, source-texture is not power of two");
                        }
                    }

                    for (int n : list) {
                        if (n > 0 && n < bufferedImages.length - 1 && bufferedImages[n] == null) {
                            Identifier identifier3 = this.getResourceId(identifier, n);
                            Resource resource2 = null;

                            try {
                                resource2 = resourceManager.getResource(identifier3);
                                bufferedImages[n] = TextureUtil.readImage(resource2.asStream());
                            } catch (IOException iOException) {
                                LOGGER.error("Unable to load miplevel {} from: {}", n, identifier3, iOException);
                            } finally {
                                IOUtils.closeQuietly(resource2);
                            }
                        }
                    }
                }

                AnimationMetadata animationMetadata = resource.getMetadata("animation");
                textureAtlasSprite.load(bufferedImages, animationMetadata);
            } catch (RuntimeException runtimeException) {
                LOGGER.error("Unable to parse metadata from " + identifier2, runtimeException);
                continue;
            } catch (IOException iOException2) {
                LOGGER.error("Using missing texture, unable to load " + identifier2, iOException2);
                continue;
            } finally {
                IOUtils.closeQuietly(resource);
            }

            j = Math.min(j, Math.min(textureAtlasSprite.getWidth(), textureAtlasSprite.getHeight()));
            int o = Math.min(Integer.lowestOneBit(textureAtlasSprite.getWidth()), Integer.lowestOneBit(textureAtlasSprite.getHeight()));
            if (o < k) {
                LOGGER.warn(
                    "Texture {} with size {}x{} limits mip level from {} to {}",
                    identifier2,
                    textureAtlasSprite.getWidth(),
                    textureAtlasSprite.getHeight(),
                    MathHelper.log2(k),
                    MathHelper.log2(o)
                );
                k = o;
            }

            stitcher.registerSprite(textureAtlasSprite);
        }

        int p = Math.min(j, k);
        int q = MathHelper.log2(p);
        if (q < this.maxMipLevel) {
            LOGGER.warn("{}: dropping miplevel from {} to {}, because of minimum power of two: {}", this.path, this.maxMipLevel, q, p);
            this.maxMipLevel = q;
        }

        for (final TextureAtlasSprite textureAtlasSprite2 : this.sourcedSprites.values()) {
            try {
                textureAtlasSprite2.applyMipmaps(this.maxMipLevel);
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.of(throwable, "Applying mipmap");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Sprite being mipmapped");
                crashReportCategory.add("Sprite name", new Callable<String>() {
                    public String call() throws Exception {
                        return textureAtlasSprite2.getName();
                    }
                });
                crashReportCategory.add("Sprite size", new Callable<String>() {
                    public String call() throws Exception {
                        return textureAtlasSprite2.getWidth() + " x " + textureAtlasSprite2.getHeight();
                    }
                });
                crashReportCategory.add("Sprite frames", new Callable<String>() {
                    public String call() throws Exception {
                        return textureAtlasSprite2.getFrameCount() + " frames";
                    }
                });
                crashReportCategory.add("Mipmap levels", this.maxMipLevel);
                throw new CrashException(crashReport);
            }
        }

        this.missingSprite.applyMipmaps(this.maxMipLevel);
        stitcher.registerSprite(this.missingSprite);

        try {
            stitcher.stitch();
        } catch (StitcherException stitcherException) {
            throw stitcherException;
        }

        LOGGER.info("Created: {}x{} {}-atlas", stitcher.getWidth(), stitcher.getHeight(), this.path);
        TextureUtil.prepare(this.getGlId(), this.maxMipLevel, stitcher.getWidth(), stitcher.getHeight());
        Map<String, TextureAtlasSprite> map = Maps.newHashMap(this.sourcedSprites);

        for (TextureAtlasSprite textureAtlasSprite3 : stitcher.collectSprites()) {
            String string = textureAtlasSprite3.getName();
            map.remove(string);
            this.stitchedSprites.put(string, textureAtlasSprite3);

            try {
                TextureUtil.upload(
                    textureAtlasSprite3.getFrame(0),
                    textureAtlasSprite3.getWidth(),
                    textureAtlasSprite3.getHeight(),
                    textureAtlasSprite3.getX(),
                    textureAtlasSprite3.getY(),
                    false,
                    false
                );
            } catch (Throwable throwable2) {
                CrashReport crashReport2 = CrashReport.of(throwable2, "Stitching texture atlas");
                CrashReportCategory crashReportCategory2 = crashReport2.addCategory("Texture being stitched together");
                crashReportCategory2.add("Atlas path", this.path);
                crashReportCategory2.add("Sprite", textureAtlasSprite3);
                throw new CrashException(crashReport2);
            }

            if (textureAtlasSprite3.isAnimated()) {
                this.animatedSprites.add(textureAtlasSprite3);
            }
        }

        for (TextureAtlasSprite textureAtlasSprite4 : map.values()) {
            textureAtlasSprite4.set(this.missingSprite);
        }
    }

    private Identifier getResourceId(Identifier identifier, int i) {
        return i == 0
            ? new Identifier(identifier.getNamespace(), String.format("%s/%s%s", this.path, identifier.getPath(), ".png"))
            : new Identifier(identifier.getNamespace(), String.format("%s/mipmaps/%s.%d%s", this.path, identifier.getPath(), i, ".png"));
    }

    public TextureAtlasSprite getSprite(String string) {
        TextureAtlasSprite textureAtlasSprite = this.stitchedSprites.get(string);
        if (textureAtlasSprite == null) {
            textureAtlasSprite = this.missingSprite;
        }

        return textureAtlasSprite;
    }

    public void bindAndTick() {
        TextureUtil.bind(this.getGlId());

        for (TextureAtlasSprite textureAtlasSprite : this.animatedSprites) {
            textureAtlasSprite.tick();
        }
    }

    public TextureAtlasSprite registerSprite(Identifier identifier) {
        if (identifier == null) {
            throw new IllegalArgumentException("Location cannot be null!");
        }

        TextureAtlasSprite textureAtlasSprite = this.sourcedSprites.get(identifier);
        if (textureAtlasSprite == null) {
            textureAtlasSprite = TextureAtlasSprite.builtIn(identifier);
            this.sourcedSprites.put(identifier.toString(), textureAtlasSprite);
        }

        return textureAtlasSprite;
    }

    @Override
    public void tick() {
        this.bindAndTick();
    }

    public void setMaxMipLevel(int i) {
        this.maxMipLevel = i;
    }

    public TextureAtlasSprite getMissingSprite() {
        return this.missingSprite;
    }
}

