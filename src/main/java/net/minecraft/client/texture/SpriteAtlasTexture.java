package net.minecraft.client.texture;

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
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.TextureRegistry;
import net.minecraft.client.class_1879;
import net.minecraft.client.class_1880;
import net.minecraft.client.class_1881;
import net.minecraft.client.render.TextureStitchException;
import net.minecraft.client.render.TextureStitcher;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.resource.AnimationMetadata;
import net.minecraft.client.resource.metadata.TextureResourceMetadata;
import net.minecraft.item.Item;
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
public class SpriteAtlasTexture extends AbstractTexture implements TickableTexture, TextureRegistry {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final Identifier BLOCK_ATLAS_TEX = new Identifier("textures/atlas/blocks.png");
    public static final Identifier field_6557 = new Identifier("textures/atlas/items.png");
    private final List animatedSprites = Lists.newArrayList();
    private final Map spritesToLoad = Maps.newHashMap();
    private final Map sprites = Maps.newHashMap();
    private final int field_6014;
    private final String name;
    private int maxTextureSize;
    private int field_8089 = 1;
    private final Sprite texture = new Sprite("missingno");

    public SpriteAtlasTexture(int var1, String var2) {
        this.field_6014 = var1;
        this.name = var2;
        this.method_5830();
    }

    private void method_5829() {
        int[] var1;
        if (this.field_8089 > 1.0F) {
            byte var2 = 16;
            byte var3 = 32;
            byte var4 = 32;
            this.texture.setWidth(32);
            this.texture.setHeight(32);
            var1 = new int[1024];
            System.arraycopy(TextureUtil.field_6583, 0, var1, 0, TextureUtil.field_6583.length);
            TextureUtil.method_7026(var1, 16, 16, 8);
        } else {
            var1 = TextureUtil.field_6583;
            this.texture.setWidth(16);
            this.texture.setHeight(16);
        }

        int[][] var5 = new int[this.maxTextureSize + 1][];
        var5[0] = var1;
        this.texture.setFrames(Lists.newArrayList(var5));
    }

    @Override
    public void load(ResourceManager var1) {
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

        for (Entry var6 : this.spritesToLoad.entrySet()) {
            Identifier var7 = new Identifier((String)var6.getKey());
            Sprite var8 = (Sprite)var6.getValue();
            Identifier var9 = this.method_7003(var7, 0);

            try {
                Resource var10 = var1.getResource(var9);
                BufferedImage[] var11 = new BufferedImage[1 + this.maxTextureSize];
                var11[0] = ImageIO.read(var10.getInputStream());
                TextureResourceMetadata var12 = (TextureResourceMetadata)var10.getMetadata("texture");
                if (var12 != null) {
                    List var13 = var12.method_7049();
                    if (!var13.isEmpty()) {
                        int var14 = var11[0].getWidth();
                        int var15 = var11[0].getHeight();
                        if (MathHelper.smallestEncompassingPowerOfTwo(var14) != var14 || MathHelper.smallestEncompassingPowerOfTwo(var15) != var15) {
                            throw new RuntimeException("Unable to load extra miplevels, source-texture is not power of two");
                        }
                    }

                    for (int var39 : var13) {
                        if (var39 > 0 && var39 < var11.length - 1 && var11[var39] == null) {
                            Identifier var16 = this.method_7003(var7, var39);

                            try {
                                var11[var39] = ImageIO.read(var1.getResource(var16).getInputStream());
                            } catch (IOException var21) {
                                LOGGER.error("Unable to load miplevel {} from: {}", var39, var16, var21);
                            }
                        }
                    }
                }

                AnimationMetadata var37 = (AnimationMetadata)var10.getMetadata("animation");
                var8.method_7009(var11, var37, this.field_8089 > 1.0F);
            } catch (RuntimeException var22) {
                LOGGER.error("Unable to parse metadata from " + var9, var22);
                continue;
            } catch (IOException var23) {
                LOGGER.error("Using missing texture, unable to load " + var9, var23);
                continue;
            }

            var4 = Math.min(var4, Math.min(var8.getWidth(), var8.getHeight()));
            var3.add(var8);
        }

        int var24 = MathHelper.log2(var4);
        if (var24 < this.maxTextureSize) {
            LOGGER.debug("{}: dropping miplevel from {} to {}, because of minTexel: {}", this.name, this.maxTextureSize, var24, var4);
            this.maxTextureSize = var24;
        }

        for (Sprite var27 : this.spritesToLoad.values()) {
            try {
                var27.method_7013(this.maxTextureSize);
            } catch (Throwable var20) {
                CrashReport var32 = CrashReport.create(var20, "Applying mipmap");
                CrashReportSection var34 = var32.addElement("Sprite being mipmapped");
                var34.add("Sprite name", new class_1879(this, var27));
                var34.add("Sprite size", new class_1880(this, var27));
                var34.add("Sprite frames", new class_1881(this, var27));
                var34.add("Mipmap levels", this.maxTextureSize);
                throw new CrashException(var32);
            }
        }

        this.texture.method_7013(this.maxTextureSize);
        var3.add(this.texture);

        try {
            var3.stitch();
        } catch (TextureStitchException var19) {
            throw var19;
        }

        LOGGER.info("Created: {}x{} {}-atlas", var3.getWidth(), var3.getHeight(), this.name);
        TextureUtil.method_7018(this.getGlId(), this.maxTextureSize, var3.getWidth(), var3.getHeight(), this.field_8089);
        HashMap var26 = Maps.newHashMap(this.spritesToLoad);

        for (Sprite var30 : var3.getStitchedSprites()) {
            String var33 = var30.getName();
            var26.remove(var33);
            this.sprites.put(var33, var30);

            try {
                TextureUtil.method_7027(var30.method_5831(0), var30.getWidth(), var30.getHeight(), var30.getX(), var30.getY(), false, false);
            } catch (Throwable var18) {
                CrashReport var35 = CrashReport.create(var18, "Stitching texture atlas");
                CrashReportSection var36 = var35.addElement("Texture being stitched together");
                var36.add("Atlas path", this.name);
                var36.add("Sprite", var30);
                throw new CrashException(var35);
            }

            if (var30.hasMeta()) {
                this.animatedSprites.add(var30);
            } else {
                var30.clearFrames();
            }
        }

        for (Sprite var31 : var26.values()) {
            var31.copyData(this.texture);
        }
    }

    private Identifier method_7003(Identifier var1, int var2) {
        return var2 == 0
            ? new Identifier(var1.getNamespace(), String.format("%s/%s%s", this.name, var1.getPath(), ".png"))
            : new Identifier(var1.getNamespace(), String.format("%s/mipmaps/%s.%d%s", this.name, var1.getPath(), var2, ".png"));
    }

    private void method_5830() {
        this.spritesToLoad.clear();
        if (this.field_6014 == 0) {
            for (Block var2 : Block.REGISTRY) {
                if (var2.getMaterial() != Material.AIR) {
                    var2.registerTextures(this);
                }
            }

            MinecraftClient.getInstance().worldRenderer.method_5136(this);
            EntityRenderDispatcher.INSTANCE.method_5175(this);
        }

        for (Item var4 : Item.REGISTRY) {
            if (var4 != null && var4.method_5463() == this.field_6014) {
                var4.registerTextures(this);
            }
        }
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

    @Override
    public net.minecraft.client.Texture registerTexture(String var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("Name cannot be null!");
        }

        if (var1.indexOf(47) == -1 && var1.indexOf(92) == -1) {
            Sprite var2 = (Sprite)this.spritesToLoad.get(var1);
            if (var2 == null) {
                if (this.field_6014 == 1) {
                    if ("clock".equals(var1)) {
                        var2 = new ClockSprite(var1);
                    } else if ("compass".equals(var1)) {
                        var2 = new CompassSprite(var1);
                    } else {
                        var2 = new Sprite(var1);
                    }
                } else {
                    var2 = new Sprite(var1);
                }

                this.spritesToLoad.put(var1, var2);
            }

            return var2;
        } else {
            throw new IllegalArgumentException("Name cannot contain slashes!");
        }
    }

    public int method_5826() {
        return this.field_6014;
    }

    @Override
    public void tick() {
        this.update();
    }

    public void setMaxTextureSize(int var1) {
        this.maxTextureSize = var1;
    }

    public void method_7004(int var1) {
        this.field_8089 = var1;
    }
}

