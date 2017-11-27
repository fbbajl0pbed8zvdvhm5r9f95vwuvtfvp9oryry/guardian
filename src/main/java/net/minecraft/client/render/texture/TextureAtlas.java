package net.minecraft.client.render.texture;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.PngInfo;
import net.minecraft.client.resource.metadata.AnimationMetadata;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.crash.CrashReportDetail;
import net.minecraft.util.math.MathHelper;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class TextureAtlas extends AbstractTexture implements TickableTexture {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final Identifier BLOCKS_LOCATION = new Identifier("textures/atlas/blocks.png");
    private final List<TextureAtlasSprite> animatedSprites = Lists.newArrayList();
    private final Set<Identifier> spritesToLoad = Sets.newHashSet();
    private final Map<Identifier, TextureAtlasSprite> stitchedSprites = Maps.newHashMap();
    private final String path;
    private int maxMipLevel;
    private final TextureAtlasSprite missingSprite = MissingTextureAtlasSprite.getInstance();

    public TextureAtlas(String string) {
        this.path = string;
    }

    @Override
    public void load(ResourceManager resourceManager) throws IOException {
    }

    public void load(ResourceManager resourceManager, Iterable<Identifier> iterable) {
        this.spritesToLoad.clear();
        iterable.forEach(identifier -> this.registerSprite(resourceManager, identifier));
        this.loadAndStitch(resourceManager);
    }

    public void loadAndStitch(ResourceManager resourceManager) {
        int i = Minecraft.getMaxTextureSize();
        Stitcher stitcher = new Stitcher(i, i, 0, this.maxMipLevel);
        this.clear();
        int j = Integer.MAX_VALUE;
        int k = 1 << this.maxMipLevel;

        for (Identifier identifier : this.spritesToLoad) {
            if (!this.missingSprite.getName().equals(identifier)) {
                Identifier identifier2 = this.getResourceId(identifier);

                TextureAtlasSprite textureAtlasSprite;
                try (Resource resource = resourceManager.getResource(identifier2)) {
                    PngInfo pngInfo = new PngInfo(resource);
                    AnimationMetadata animationMetadata = resource.getMetadata(AnimationMetadata.SERIALIZER);
                    textureAtlasSprite = new TextureAtlasSprite(identifier, pngInfo, animationMetadata);
                } catch (RuntimeException runtimeException) {
                    LOGGER.error("Unable to parse metadata from {} : {}", identifier2, runtimeException);
                    continue;
                } catch (IOException iOException) {
                    LOGGER.error("Using missing texture, unable to load {} : {}", identifier2, iOException);
                    continue;
                }

                j = Math.min(j, Math.min(textureAtlasSprite.getWidth(), textureAtlasSprite.getHeight()));
                int l = Math.min(Integer.lowestOneBit(textureAtlasSprite.getWidth()), Integer.lowestOneBit(textureAtlasSprite.getHeight()));
                if (l < k) {
                    LOGGER.warn(
                        "Texture {} with size {}x{} limits mip level from {} to {}",
                        identifier2,
                        textureAtlasSprite.getWidth(),
                        textureAtlasSprite.getHeight(),
                        MathHelper.log2(k),
                        MathHelper.log2(l)
                    );
                    k = l;
                }

                stitcher.registerSprite(textureAtlasSprite);
            }
        }

        int m = Math.min(j, k);
        int n = MathHelper.log2(m);
        if (n < this.maxMipLevel) {
            LOGGER.warn("{}: dropping miplevel from {} to {}, because of minimum power of two: {}", this.path, this.maxMipLevel, n, m);
            this.maxMipLevel = n;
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

        for (TextureAtlasSprite textureAtlasSprite4 : stitcher.collectSprites()) {
            if (textureAtlasSprite4 == this.missingSprite || this.loadSprite(resourceManager, textureAtlasSprite4)) {
                this.stitchedSprites.put(textureAtlasSprite4.getName(), textureAtlasSprite4);

                try {
                    textureAtlasSprite4.clearFrames();
                } catch (Throwable throwable) {
                    CrashReport crashReport = CrashReport.of(throwable, "Stitching texture atlas");
                    CrashReportCategory crashReportCategory = crashReport.addCategory("Texture being stitched together");
                    crashReportCategory.add("Atlas path", this.path);
                    crashReportCategory.add("Sprite", textureAtlasSprite4);
                    throw new CrashException(crashReport);
                }

                if (textureAtlasSprite4.isAnimated()) {
                    this.animatedSprites.add(textureAtlasSprite4);
                }
            }
        }
    }

    private boolean loadSprite(ResourceManager resourceManager, final TextureAtlasSprite textureAtlasSprite) {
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
            crashReportCategory.add("Sprite name", new CrashReportDetail<String>() {
                public String call() throws Exception {
                    return textureAtlasSprite.getName().toString();
                }
            });
            crashReportCategory.add("Sprite size", new CrashReportDetail<String>() {
                public String call() throws Exception {
                    return textureAtlasSprite.getWidth() + " x " + textureAtlasSprite.getHeight();
                }
            });
            crashReportCategory.add("Sprite frames", new CrashReportDetail<String>() {
                public String call() throws Exception {
                    return textureAtlasSprite.getFrameCount() + " frames";
                }
            });
            crashReportCategory.add("Mipmap levels", this.maxMipLevel);
            throw new CrashException(crashReport);
        }
    }

    private Identifier getResourceId(Identifier identifier) {
        Identifier identifier2 = identifier;
        return new Identifier(identifier2.getNamespace(), String.format("%s/%s%s", this.path, identifier2.getPath(), ".png"));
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

    public void registerSprite(ResourceManager resourceManager, Identifier identifier) {
        if (identifier == null) {
            throw new IllegalArgumentException("Location cannot be null!");
        }

        this.spritesToLoad.add(identifier);
    }

    @Override
    public void tick() {
        this.bindAndTick();
    }

    public void setMaxMipLevel(int i) {
        this.maxMipLevel = i;
    }

    public void m_88278636() {
        for (TextureAtlasSprite textureAtlasSprite : this.stitchedSprites.values()) {
            if (!textureAtlasSprite.isAnimated()) {
                textureAtlasSprite.clear();
            }
        }
    }

    public TextureAtlasSprite getSprite(Identifier identifier) {
        TextureAtlasSprite textureAtlasSprite = this.stitchedSprites.get(identifier);
        return textureAtlasSprite == null ? this.missingSprite : textureAtlasSprite;
    }

    public void clear() {
        this.stitchedSprites.clear();

        for (TextureAtlasSprite textureAtlasSprite : this.animatedSprites) {
            textureAtlasSprite.clear();
        }

        this.animatedSprites.clear();
    }
}

