package net.minecraft.client.render.texture;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.PngInfo;
import net.minecraft.client.resource.Resource;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.texture.SpriteSource;
import net.minecraft.resource.Identifier;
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

    public TextureAtlas(String string, @Nullable SpriteSource spriteSource) {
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
        Stitcher stitcher = new Stitcher(i, i, 0, this.maxMipLevel);
        this.stitchedSprites.clear();
        this.animatedSprites.clear();
        int j = Integer.MAX_VALUE;
        int k = 1 << this.maxMipLevel;

        for (Entry<String, TextureAtlasSprite> entry : this.sourcedSprites.entrySet()) {
            TextureAtlasSprite textureAtlasSprite = entry.getValue();
            Identifier identifier = this.getResourceId(textureAtlasSprite);
            Resource resource = null;

            try {
                PngInfo pngInfo = PngInfo.of(resourceManager.getResource(identifier));
                resource = resourceManager.getResource(identifier);
                boolean bl = resource.getMetadata("animation") != null;
                textureAtlasSprite.setSize(pngInfo, bl);
            } catch (RuntimeException runtimeException) {
                LOGGER.error("Unable to parse metadata from {}", identifier, runtimeException);
                continue;
            } catch (IOException iOException) {
                LOGGER.error("Using missing texture, unable to load {}", identifier, iOException);
                continue;
            } finally {
                IOUtils.closeQuietly(resource);
            }

            j = Math.min(j, Math.min(textureAtlasSprite.getWidth(), textureAtlasSprite.getHeight()));
            int l = Math.min(Integer.lowestOneBit(textureAtlasSprite.getWidth()), Integer.lowestOneBit(textureAtlasSprite.getHeight()));
            if (l < k) {
                LOGGER.warn(
                    "Texture {} with size {}x{} limits mip level from {} to {}",
                    identifier,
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

        for (TextureAtlasSprite textureAtlasSprite2 : stitcher.collectSprites()) {
            if (textureAtlasSprite2 == this.missingSprite || this.loadSprite(resourceManager, textureAtlasSprite2)) {
                String string = textureAtlasSprite2.getName();
                map.remove(string);
                this.stitchedSprites.put(string, textureAtlasSprite2);

                try {
                    TextureUtil.upload(
                        textureAtlasSprite2.getFrame(0),
                        textureAtlasSprite2.getWidth(),
                        textureAtlasSprite2.getHeight(),
                        textureAtlasSprite2.getX(),
                        textureAtlasSprite2.getY(),
                        false,
                        false
                    );
                } catch (Throwable throwable) {
                    CrashReport crashReport = CrashReport.of(throwable, "Stitching texture atlas");
                    CrashReportCategory crashReportCategory = crashReport.addCategory("Texture being stitched together");
                    crashReportCategory.add("Atlas path", this.path);
                    crashReportCategory.add("Sprite", textureAtlasSprite2);
                    throw new CrashException(crashReport);
                }

                if (textureAtlasSprite2.isAnimated()) {
                    this.animatedSprites.add(textureAtlasSprite2);
                }
            }
        }

        for (TextureAtlasSprite textureAtlasSprite3 : map.values()) {
            textureAtlasSprite3.set(this.missingSprite);
        }
    }

    private boolean loadSprite(ResourceManager resourceManager, final TextureAtlasSprite textureAtlasSprite) {
        Identifier identifier = this.getResourceId(textureAtlasSprite);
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
                    return textureAtlasSprite.getName();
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

    private Identifier getResourceId(TextureAtlasSprite textureAtlasSprite) {
        Identifier identifier = new Identifier(textureAtlasSprite.getName());
        return new Identifier(identifier.getNamespace(), String.format("%s/%s%s", this.path, identifier.getPath(), ".png"));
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

