package net.minecraft.client.texture;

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
import net.minecraft.class_4830;
import net.minecraft.class_4831;
import net.minecraft.class_4832;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.TextureStitchException;
import net.minecraft.client.render.TextureStitcher;
import net.minecraft.client.resource.AnimationMetadata;
import net.minecraft.client.resource.metadata.TextureResourceMetadata;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class SpriteAtlasTexture extends AbstractTexture implements TickableTexture {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final Identifier MISSING = new Identifier("missingno");
    public static final Identifier BLOCK_ATLAS_TEX = new Identifier("textures/atlas/blocks.png");
    private final List animatedSprites = Lists.newArrayList();
    private final Map spritesToLoad = Maps.newHashMap();
    private final Map sprites = Maps.newHashMap();
    private final String name;
    private final TextureCreator textureCreator;
    private int maxTextureSize;
    private final Sprite texture = new Sprite("missingno");

    public SpriteAtlasTexture(String var1) {
        this(var1, null);
    }

    public SpriteAtlasTexture(String var1, TextureCreator var2) {
        this.name = var1;
        this.textureCreator = var2;
    }

    private void method_5829() {
        int[] var1 = TextureUtil.field_6583;
        this.texture.setWidth(16);
        this.texture.setHeight(16);
        int[][] var2 = new int[this.maxTextureSize + 1][];
        var2[0] = var1;
        this.texture.setFrames(Lists.newArrayList(var2));
    }

    @Override
    public void load(ResourceManager var1) {
        if (this.textureCreator != null) {
            this.method_10315(var1, this.textureCreator);
        }
    }

    public void method_10315(ResourceManager var1, TextureCreator var2) {
        this.spritesToLoad.clear();
        var2.create(this);
        this.method_5829();
        this.clearGlId();
        this.method_7005(var1);
    }

    public void method_7005(ResourceManager var1) {
        int var2 = MinecraftClient.getMaxTextureSize();
        TextureStitcher var3 = new TextureStitcher(var2, var2, true, 0, this.maxTextureSize);
        this.sprites.clear();
        this.animatedSprites.clear();
        int var4 = Integer.MAX_VALUE;
        int var5 = 1 << this.maxTextureSize;

        for (Entry var7 : this.spritesToLoad.entrySet()) {
            Sprite var8 = (Sprite)var7.getValue();
            Identifier var9 = new Identifier(var8.getName());
            Identifier var10 = this.method_7003(var9, 0);

            try {
                Resource var11 = var1.getResource(var10);
                BufferedImage[] var12 = new BufferedImage[1 + this.maxTextureSize];
                var12[0] = TextureUtil.create(var11.getInputStream());
                TextureResourceMetadata var13 = (TextureResourceMetadata)var11.getMetadata("texture");
                if (var13 != null) {
                    List var14 = var13.method_7049();
                    if (!var14.isEmpty()) {
                        int var15 = var12[0].getWidth();
                        int var16 = var12[0].getHeight();
                        if (MathHelper.smallestEncompassingPowerOfTwo(var15) != var15 || MathHelper.smallestEncompassingPowerOfTwo(var16) != var16) {
                            throw new RuntimeException("Unable to load extra miplevels, source-texture is not power of two");
                        }
                    }

                    for (int var42 : var14) {
                        if (var42 > 0 && var42 < var12.length - 1 && var12[var42] == null) {
                            Identifier var17 = this.method_7003(var9, var42);

                            try {
                                var12[var42] = TextureUtil.create(var1.getResource(var17).getInputStream());
                            } catch (IOException var22) {
                                LOGGER.error("Unable to load miplevel {} from: {}", var42, var17, var22);
                            }
                        }
                    }
                }

                AnimationMetadata var39 = (AnimationMetadata)var11.getMetadata("animation");
                var8.method_7009(var12, var39);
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

            var3.add(var8);
        }

        int var25 = Math.min(var4, var5);
        int var26 = MathHelper.log2(var25);
        if (var26 < this.maxTextureSize) {
            LOGGER.debug("{}: dropping miplevel from {} to {}, because of minimum power of two: {}", this.name, this.maxTextureSize, var26, var25);
            this.maxTextureSize = var26;
        }

        for (Sprite var29 : this.spritesToLoad.values()) {
            try {
                var29.method_7013(this.maxTextureSize);
            } catch (Throwable var21) {
                CrashReport var35 = CrashReport.create(var21, "Applying mipmap");
                CrashReportSection var37 = var35.addElement("Sprite being mipmapped");
                var37.add("Sprite name", new class_4830(this, var29));
                var37.add("Sprite size", new class_4831(this, var29));
                var37.add("Sprite frames", new class_4832(this, var29));
                var37.add("Mipmap levels", this.maxTextureSize);
                throw new CrashException(var35);
            }
        }

        this.texture.method_7013(this.maxTextureSize);
        var3.add(this.texture);

        try {
            var3.stitch();
        } catch (TextureStitchException var20) {
            throw var20;
        }

        LOGGER.info("Created: {}x{} {}-atlas", var3.getWidth(), var3.getHeight(), this.name);
        TextureUtil.prepareImage(this.getGlId(), this.maxTextureSize, var3.getWidth(), var3.getHeight());
        HashMap var28 = Maps.newHashMap(this.spritesToLoad);

        for (Sprite var32 : var3.getStitchedSprites()) {
            String var36 = var32.getName();
            var28.remove(var36);
            this.sprites.put(var36, var32);

            try {
                TextureUtil.method_7027(var32.method_5831(0), var32.getWidth(), var32.getHeight(), var32.getX(), var32.getY(), false, false);
            } catch (Throwable var19) {
                CrashReport var38 = CrashReport.create(var19, "Stitching texture atlas");
                CrashReportSection var40 = var38.addElement("Texture being stitched together");
                var40.add("Atlas path", this.name);
                var40.add("Sprite", var32);
                throw new CrashException(var38);
            }

            if (var32.hasMeta()) {
                this.animatedSprites.add(var32);
            }
        }

        for (Sprite var33 : var28.values()) {
            var33.copyData(this.texture);
        }

        TextureUtil.method_21841(this.name.replaceAll("/", "_"), this.getGlId(), this.maxTextureSize, var3.getWidth(), var3.getHeight());
    }

    private Identifier method_7003(Identifier var1, int var2) {
        return var2 == 0
            ? new Identifier(var1.getNamespace(), String.format("%s/%s%s", this.name, var1.getPath(), ".png"))
            : new Identifier(var1.getNamespace(), String.format("%s/mipmaps/%s.%d%s", this.name, var1.getPath(), var2, ".png"));
    }

    public Sprite getSprite(String var1) {
        Sprite var2 = (Sprite)this.sprites.get(var1);
        if (var2 == null) {
            var2 = this.texture;
        }

        return var2;
    }

    public void update() {
        TextureUtil.bindTexture(this.getGlId());

        for (Sprite var2 : this.animatedSprites) {
            var2.update();
        }
    }

    public Sprite getSprite(Identifier var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("Location cannot be null!");
        }

        Sprite var2 = (Sprite)this.spritesToLoad.get(var1);
        if (var2 == null) {
            var2 = Sprite.get(var1);
            this.spritesToLoad.put(var1.toString(), var2);
        }

        return var2;
    }

    @Override
    public void tick() {
        this.update();
    }

    public void setMaxTextureSize(int var1) {
        this.maxTextureSize = var1;
    }

    public Sprite getTexture() {
        return this.texture;
    }
}

