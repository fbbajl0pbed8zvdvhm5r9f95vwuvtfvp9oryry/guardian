package net.minecraft.client.render.texture;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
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
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class TextureAtlas extends AbstractTexture implements TickableTexture {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final Identifier MISSING_TEXTURE_ID = new Identifier("missingno");
    public static final Identifier BLOCKS_LOCATION = new Identifier("textures/atlas/blocks.png");
    private final List animatedSprites = Lists.newArrayList();
    private final Map sourcedSprites = Maps.newHashMap();
    private final Map stitchedSprites = Maps.newHashMap();
    private final String path;
    private final SpriteSource spriteSource;
    private int maxMipLevel;
    private final TextureAtlasSprite missingSprite = new TextureAtlasSprite("missingno");

    public TextureAtlas(String var1) {
        this(var1, null);
    }

    public TextureAtlas(String var1, SpriteSource var2) {
        this.path = var1;
        this.spriteSource = var2;
    }

    private void loadMissingTexture() {
        int[] var1 = TextureUtil.MISSING_DATA;
        this.missingSprite.setWidth(16);
        this.missingSprite.setHeight(16);
        int[][] var2 = new int[this.maxMipLevel + 1][];
        var2[0] = var1;
        this.missingSprite.setFrames(Lists.newArrayList(var2));
    }

    @Override
    public void load(ResourceManager var1) {
        if (this.spriteSource != null) {
            this.load(var1, this.spriteSource);
        }
    }

    public void load(ResourceManager var1, SpriteSource var2) {
        this.sourcedSprites.clear();
        var2.registerSprites(this);
        this.loadMissingTexture();
        this.clearGlId();
        this.loadAndStitch(var1);
    }

    public void loadAndStitch(ResourceManager var1) {
        int var2 = Minecraft.getMaxTextureSize();
        Stitcher var3 = new Stitcher(var2, var2, true, 0, this.maxMipLevel);
        this.stitchedSprites.clear();
        this.animatedSprites.clear();
        int var4 = Integer.MAX_VALUE;
        int var5 = 1 << this.maxMipLevel;

        for (Entry var7 : this.sourcedSprites.entrySet()) {
            TextureAtlasSprite var8 = (TextureAtlasSprite)var7.getValue();
            Identifier var9 = new Identifier(var8.getName());
            Identifier var10 = this.getResourceId(var9, 0);

            try {
                Resource var11 = var1.getResource(var10);
                BufferedImage[] var12 = new BufferedImage[1 + this.maxMipLevel];
                var12[0] = TextureUtil.readImage(var11.asStream());
                TextureMetadata var13 = (TextureMetadata)var11.getMetadata("texture");
                if (var13 != null) {
                    List var14 = var13.getMipmaps();
                    if (!var14.isEmpty()) {
                        int var15 = var12[0].getWidth();
                        int var16 = var12[0].getHeight();
                        if (MathHelper.smallestEncompassingPowerOfTwo(var15) != var15 || MathHelper.smallestEncompassingPowerOfTwo(var16) != var16) {
                            throw new RuntimeException("Unable to load extra miplevels, source-texture is not power of two");
                        }
                    }

                    for (int var42 : var14) {
                        if (var42 > 0 && var42 < var12.length - 1 && var12[var42] == null) {
                            Identifier var17 = this.getResourceId(var9, var42);

                            try {
                                var12[var42] = TextureUtil.readImage(var1.getResource(var17).asStream());
                            } catch (IOException var22) {
                                LOGGER.error("Unable to load miplevel {} from: {}", var42, var17, var22);
                            }
                        }
                    }
                }

                AnimationMetadata var39 = (AnimationMetadata)var11.getMetadata("animation");
                var8.load(var12, var39);
            } catch (RuntimeException var23) {
                LOGGER.error("Unable to parse metadata from " + var10, var23);
                continue;
            } catch (IOException var24) {
                LOGGER.error("Using missing texture, unable to load " + var10, var24);
                continue;
            }

            var4 = Math.min(var4, Math.min(var8.getWidth(), var8.getHeight()));
            int var34 = Math.min(Integer.lowestOneBit(var8.getWidth()), Integer.lowestOneBit(var8.getHeight()));
            if (var34 < var5) {
                LOGGER.warn(
                    "Texture {} with size {}x{} limits mip level from {} to {}",
                    var10,
                    var8.getWidth(),
                    var8.getHeight(),
                    MathHelper.log2(var5),
                    MathHelper.log2(var34)
                );
                var5 = var34;
            }

            var3.registerSprite(var8);
        }

        int var25 = Math.min(var4, var5);
        int var26 = MathHelper.log2(var25);
        if (var26 < this.maxMipLevel) {
            LOGGER.debug("{}: dropping miplevel from {} to {}, because of minimum power of two: {}", this.path, this.maxMipLevel, var26, var25);
            this.maxMipLevel = var26;
        }

        for (TextureAtlasSprite var29 : this.sourcedSprites.values()) {
            try {
                var29.applyMipmaps(this.maxMipLevel);
            } catch (Throwable var21) {
                CrashReport var35 = CrashReport.of(var21, "Applying mipmap");
                CrashReportCategory var37 = var35.addCategory("Sprite being mipmapped");
                var37.add("Sprite name", new TextureAtlas__64651716(this, var29));
                var37.add("Sprite size", new TextureAtlas__68595481(this, var29));
                var37.add("Sprite frames", new TextureAtlas__14937195(this, var29));
                var37.add("Mipmap levels", this.maxMipLevel);
                throw new CrashException(var35);
            }
        }

        this.missingSprite.applyMipmaps(this.maxMipLevel);
        var3.registerSprite(this.missingSprite);

        try {
            var3.stitch();
        } catch (StitcherException var20) {
            throw var20;
        }

        LOGGER.info("Created: {}x{} {}-atlas", var3.getWidth(), var3.getHeight(), this.path);
        TextureUtil.prepare(this.getGlId(), this.maxMipLevel, var3.getWidth(), var3.getHeight());
        HashMap var28 = Maps.newHashMap(this.sourcedSprites);

        for (TextureAtlasSprite var32 : var3.collectSprites()) {
            String var36 = var32.getName();
            var28.remove(var36);
            this.stitchedSprites.put(var36, var32);

            try {
                TextureUtil.upload(var32.getFrame(0), var32.getWidth(), var32.getHeight(), var32.getX(), var32.getY(), false, false);
            } catch (Throwable var19) {
                CrashReport var38 = CrashReport.of(var19, "Stitching texture atlas");
                CrashReportCategory var40 = var38.addCategory("Texture being stitched together");
                var40.add("Atlas path", this.path);
                var40.add("Sprite", var32);
                throw new CrashException(var38);
            }

            if (var32.isAnimated()) {
                this.animatedSprites.add(var32);
            }
        }

        for (TextureAtlasSprite var33 : var28.values()) {
            var33.set(this.missingSprite);
        }

        TextureUtil.savePng(this.path.replaceAll("/", "_"), this.getGlId(), this.maxMipLevel, var3.getWidth(), var3.getHeight());
    }

    private Identifier getResourceId(Identifier var1, int var2) {
        return var2 == 0
            ? new Identifier(var1.getNamespace(), String.format("%s/%s%s", this.path, var1.getPath(), ".png"))
            : new Identifier(var1.getNamespace(), String.format("%s/mipmaps/%s.%d%s", this.path, var1.getPath(), var2, ".png"));
    }

    public TextureAtlasSprite getSprite(String var1) {
        TextureAtlasSprite var2 = (TextureAtlasSprite)this.stitchedSprites.get(var1);
        if (var2 == null) {
            var2 = this.missingSprite;
        }

        return var2;
    }

    public void bindAndTick() {
        TextureUtil.bind(this.getGlId());

        for (TextureAtlasSprite var2 : this.animatedSprites) {
            var2.tick();
        }
    }

    public TextureAtlasSprite registerSprite(Identifier var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("Location cannot be null!");
        }

        TextureAtlasSprite var2 = (TextureAtlasSprite)this.sourcedSprites.get(var1);
        if (var2 == null) {
            var2 = TextureAtlasSprite.builtIn(var1);
            this.sourcedSprites.put(var1.toString(), var2);
        }

        return var2;
    }

    @Override
    public void tick() {
        this.bindAndTick();
    }

    public void setMaxMipLevel(int var1) {
        this.maxMipLevel = var1;
    }

    public TextureAtlasSprite getMissingSprite() {
        return this.missingSprite;
    }
}

