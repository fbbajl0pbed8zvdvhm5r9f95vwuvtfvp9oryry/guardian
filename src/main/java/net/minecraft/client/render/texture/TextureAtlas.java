package net.minecraft.client.render.texture;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.Resource;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.resource.metadata.AnimationMetadata;
import net.minecraft.client.resource.metadata.TextureMetadata;
import net.minecraft.item.Item;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class TextureAtlas extends AbstractTexture implements TickableTexture, SpriteRegistry {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final Identifier BLOCKS_LOCATION = new Identifier("textures/atlas/blocks.png");
    public static final Identifier ITEMS_LOCATION = new Identifier("textures/atlas/items.png");
    private final List animatedSprites = Lists.newArrayList();
    private final Map sourcedSprites = Maps.newHashMap();
    private final Map stitchedSprites = Maps.newHashMap();
    private final int type;
    private final String path;
    private int maxMipLevel;
    private int anisotropicFiltering = 1;
    private final TextureAtlasSprite missingSprite = new TextureAtlasSprite("missingno");

    public TextureAtlas(int var1, String var2) {
        this.type = var1;
        this.path = var2;
        this.registerSprites();
    }

    private void loadMissingTexture() {
        int[] var1;
        if (this.anisotropicFiltering > 1.0F) {
            byte var2 = 16;
            byte var3 = 32;
            byte var4 = 32;
            this.missingSprite.setWidth(32);
            this.missingSprite.setHeight(32);
            var1 = new int[1024];
            System.arraycopy(TextureUtil.MISSING_DATA, 0, var1, 0, TextureUtil.MISSING_DATA.length);
            TextureUtil.setTextureFrames(var1, 16, 16, 8);
        } else {
            var1 = TextureUtil.MISSING_DATA;
            this.missingSprite.setWidth(16);
            this.missingSprite.setHeight(16);
        }

        int[][] var5 = new int[this.maxMipLevel + 1][];
        var5[0] = var1;
        this.missingSprite.setFrames(Lists.newArrayList(var5));
    }

    @Override
    public void load(ResourceManager var1) {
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

        for (Entry var6 : this.sourcedSprites.entrySet()) {
            Identifier var7 = new Identifier((String)var6.getKey());
            TextureAtlasSprite var8 = (TextureAtlasSprite)var6.getValue();
            Identifier var9 = this.getResourceId(var7, 0);

            try {
                Resource var10 = var1.getResource(var9);
                BufferedImage[] var11 = new BufferedImage[1 + this.maxMipLevel];
                var11[0] = ImageIO.read(var10.asStream());
                TextureMetadata var12 = (TextureMetadata)var10.getMetadata("texture");
                if (var12 != null) {
                    List var13 = var12.getMipmaps();
                    if (!var13.isEmpty()) {
                        int var14 = var11[0].getWidth();
                        int var15 = var11[0].getHeight();
                        if (MathHelper.smallestEncompassingPowerOfTwo(var14) != var14 || MathHelper.smallestEncompassingPowerOfTwo(var15) != var15) {
                            throw new RuntimeException("Unable to load extra miplevels, source-texture is not power of two");
                        }
                    }

                    for (int var39 : var13) {
                        if (var39 > 0 && var39 < var11.length - 1 && var11[var39] == null) {
                            Identifier var16 = this.getResourceId(var7, var39);

                            try {
                                var11[var39] = ImageIO.read(var1.getResource(var16).asStream());
                            } catch (IOException var21) {
                                LOGGER.error("Unable to load miplevel {} from: {}", var39, var16, var21);
                            }
                        }
                    }
                }

                AnimationMetadata var37 = (AnimationMetadata)var10.getMetadata("animation");
                var8.load(var11, var37, this.anisotropicFiltering > 1.0F);
            } catch (RuntimeException var22) {
                LOGGER.error("Unable to parse metadata from " + var9, var22);
                continue;
            } catch (IOException var23) {
                LOGGER.error("Using missing texture, unable to load " + var9, var23);
                continue;
            }

            var4 = Math.min(var4, Math.min(var8.getWidth(), var8.getHeight()));
            var3.registerSprite(var8);
        }

        int var24 = MathHelper.log2(var4);
        if (var24 < this.maxMipLevel) {
            LOGGER.debug("{}: dropping miplevel from {} to {}, because of minTexel: {}", this.path, this.maxMipLevel, var24, var4);
            this.maxMipLevel = var24;
        }

        for (TextureAtlasSprite var27 : this.sourcedSprites.values()) {
            try {
                var27.applyMipmaps(this.maxMipLevel);
            } catch (Throwable var20) {
                CrashReport var32 = CrashReport.of(var20, "Applying mipmap");
                CrashReportCategory var34 = var32.addCategory("Sprite being mipmapped");
                var34.add("Sprite name", new TextureAtlas__64651716(this, var27));
                var34.add("Sprite size", new TextureAtlas__68595481(this, var27));
                var34.add("Sprite frames", new TextureAtlas__14937195(this, var27));
                var34.add("Mipmap levels", this.maxMipLevel);
                throw new CrashException(var32);
            }
        }

        this.missingSprite.applyMipmaps(this.maxMipLevel);
        var3.registerSprite(this.missingSprite);

        try {
            var3.stitch();
        } catch (StitcherException var19) {
            throw var19;
        }

        LOGGER.info("Created: {}x{} {}-atlas", var3.getWidth(), var3.getHeight(), this.path);
        TextureUtil.prepare(this.getGlId(), this.maxMipLevel, var3.getWidth(), var3.getHeight(), this.anisotropicFiltering);
        HashMap var26 = Maps.newHashMap(this.sourcedSprites);

        for (TextureAtlasSprite var30 : var3.collectSprites()) {
            String var33 = var30.getName();
            var26.remove(var33);
            this.stitchedSprites.put(var33, var30);

            try {
                TextureUtil.upload(var30.getFrame(0), var30.getWidth(), var30.getHeight(), var30.getX(), var30.getY(), false, false);
            } catch (Throwable var18) {
                CrashReport var35 = CrashReport.of(var18, "Stitching texture atlas");
                CrashReportCategory var36 = var35.addCategory("Texture being stitched together");
                var36.add("Atlas path", this.path);
                var36.add("Sprite", var30);
                throw new CrashException(var35);
            }

            if (var30.isAnimated()) {
                this.animatedSprites.add(var30);
            } else {
                var30.clearFrames();
            }
        }

        for (TextureAtlasSprite var31 : var26.values()) {
            var31.set(this.missingSprite);
        }
    }

    private Identifier getResourceId(Identifier var1, int var2) {
        return var2 == 0
            ? new Identifier(var1.getNamespace(), String.format("%s/%s%s", this.path, var1.getPath(), ".png"))
            : new Identifier(var1.getNamespace(), String.format("%s/mipmaps/%s.%d%s", this.path, var1.getPath(), var2, ".png"));
    }

    private void registerSprites() {
        this.sourcedSprites.clear();
        if (this.type == 0) {
            for (Block var2 : Block.REGISTRY) {
                if (var2.getMaterial() != Material.AIR) {
                    var2.registerSprites(this);
                }
            }

            Minecraft.getInstance().worldRenderer.registerSprites(this);
            EntityRenderDispatcher.INSTANCE.registerSprites(this);
        }

        for (Item var4 : Item.REGISTRY) {
            if (var4 != null && var4.getAtlasType() == this.type) {
                var4.registerSprites(this);
            }
        }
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

    @Override
    public Sprite registerSprite(String var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("Name cannot be null!");
        }

        if (var1.indexOf(47) == -1 && var1.indexOf(92) == -1) {
            TextureAtlasSprite var2 = (TextureAtlasSprite)this.sourcedSprites.get(var1);
            if (var2 == null) {
                if (this.type == 1) {
                    if ("clock".equals(var1)) {
                        var2 = new ClockSprite(var1);
                    } else if ("compass".equals(var1)) {
                        var2 = new CompassSprite(var1);
                    } else {
                        var2 = new TextureAtlasSprite(var1);
                    }
                } else {
                    var2 = new TextureAtlasSprite(var1);
                }

                this.sourcedSprites.put(var1, var2);
            }

            return var2;
        } else {
            throw new IllegalArgumentException("Name cannot contain slashes!");
        }
    }

    public int getType() {
        return this.type;
    }

    @Override
    public void tick() {
        this.bindAndTick();
    }

    public void setMaxMipLevel(int var1) {
        this.maxMipLevel = var1;
    }

    public void setAnisotropicFiltering(int var1) {
        this.anisotropicFiltering = var1;
    }
}

