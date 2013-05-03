package net.minecraft.client.render.texture;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.awt.image.BufferedImage;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.resource.metadata.AnimationMetadata;
import net.minecraft.client.resource.pack.TexturePack;
import net.minecraft.item.Item;

@Environment(EnvType.CLIENT)
public class TextureAtlas extends AbstractTexture implements TickableTexture, SpriteRegistry {
    private final List animatedSprites = Lists.newArrayList();
    private final Map sourcedSprites = Maps.newHashMap();
    private final HashMap stitchedSprites = Maps.newHashMap();
    private final int type;
    private final String path;
    private final TextureAtlasSprite missingSprite = new TextureAtlasSprite("missingno");

    public TextureAtlas(int var1, String var2) {
        this.type = var1;
        this.path = var2;
        this.registerSprites();
    }

    private void loadMissingTexture() {
        this.missingSprite.setFrames(Lists.newArrayList(TextureUtil.MISSING_DATA));
        this.missingSprite.setWidth(16);
        this.missingSprite.setHeight(16);
    }

    @Override
    public void load(TexturePack var1) {
        this.loadMissingTexture();
        this.loadAndStitch(var1);
    }

    public void loadAndStitch(TexturePack var1) {
        int var2 = Minecraft.getMaxTextureSize();
        Stitcher var3 = new Stitcher(var2, var2, true);
        this.stitchedSprites.clear();
        this.animatedSprites.clear();

        for (Entry var5 : this.sourcedSprites.entrySet()) {
            String var6 = (String)var5.getKey();
            TextureAtlasSprite var7 = (TextureAtlasSprite)var5.getValue();
            if (this.getFrames(var7, var1, var6)) {
                var3.registerSprite(var7);
            }
        }

        var3.registerSprite(this.missingSprite);

        try {
            var3.stitch();
        } catch (StitcherException var15) {
            throw var15;
        }

        TextureUtil.prepare(this.getGlId(), var3.getWidth(), var3.getHeight());
        HashMap var16 = Maps.newHashMap(this.sourcedSprites);

        for (TextureAtlasSprite var19 : var3.collectSprites()) {
            String var21 = var19.getName();
            var16.remove(var21);
            this.stitchedSprites.put(var21, var19);
            int var8 = var19.getFrameCount();
            TextureUtil.upload(var19.getFrame(0), var19.getWidth(), var19.getHeight(), var19.getX(), var19.getY(), false, false);
            AnimationMetadata var9 = null;
            if (var8 == 1) {
                var19.setFrames(Collections.emptyList());
            } else {
                this.animatedSprites.add(var19);
                String var10 = this.path + var21 + ".txt";
                boolean var11 = !var1.hasResource(this.path + var21 + ".png", false);

                try {
                    InputStream var12 = var1.getResource(var10, var11);
                    if (var12 == null) {
                        throw new FileNotFoundException(var10);
                    }

                    Minecraft.getInstance().getLogger().info("Found animation info for: " + var10);
                    var9 = new AnimationMetadata().deserialize(var12);
                } catch (RuntimeException var13) {
                    Minecraft.getInstance().getLogger().severe("Unable to parse animation data from " + var10, var13);
                } catch (IOException var14) {
                }
            }

            var19.setAnimation(var9);
        }

        for (TextureAtlasSprite var20 : var16.values()) {
            var20.set(this.missingSprite);
        }
    }

    private void registerSprites() {
        this.sourcedSprites.clear();
        if (this.type == 0) {
            for (Block var4 : Block.BY_ID) {
                if (var4 != null) {
                    var4.registerSprites(this);
                }
            }

            Minecraft.getInstance().worldRenderer.registerSprites(this);
            EntityRenderDispatcher.INSTANCE.registerSprites(this);
        }

        for (Item var8 : Item.BY_ID) {
            if (var8 != null && var8.getAtlasType() == this.type) {
                var8.registerSprites(this);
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
            new RuntimeException("Don't register null!").printStackTrace();
        }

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
    }

    private boolean getFrames(TextureAtlasSprite var1, TexturePack var2, String var3) {
        String var4 = this.path + var3 + ".png";
        ArrayList var5 = Lists.newArrayList();

        try {
            BufferedImage var6 = ImageIO.read(var2.getResource(var4));
            int var7 = var6.getHeight();
            int var8 = var6.getWidth();
            int[] var9 = new int[var7 * var8];
            var6.getRGB(0, 0, var8, var7, var9, 0, var8);
            if (hasAnimation(var4, var2)) {
                int var10 = var8;
                int var11 = var8;
                var1.setWidth(var10);
                var1.setHeight(var11);
                int var12 = var7 / var10;

                for (int var13 = 0; var13 < var12; var13++) {
                    int[] var14 = new int[var10 * var11];
                    int var15 = var11 * var13 * var8;
                    System.arraycopy(var9, var15, var14, 0, var14.length);
                    var5.add(var14);
                }
            } else {
                if (var8 != var7) {
                    Minecraft.getInstance()
                        .getLogger()
                        .warning("TextureAtlas.getFrames: Skipping " + var4 + " because of broken aspect ratio and not animation");
                    return false;
                }

                var1.setWidth(var8);
                var1.setHeight(var7);
                var5.add(var9);
            }

            var1.setFrames(var5);
            return true;
        } catch (FileNotFoundException var16) {
            Minecraft.getInstance().getLogger().warning("TextureAtlas.getFrames called for file " + var4 + ", but that file does not exist. Ignoring.");
        } catch (IOException var17) {
            Minecraft.getInstance().getLogger().warning("TextureAtlas.getFrames encountered an IOException when trying to read file " + var4 + ". Ignoring.");
        }

        return false;
    }

    private static boolean hasAnimation(String var0, TexturePack var1) {
        String var2 = var0.substring(0, var0.lastIndexOf(46)) + ".txt";
        boolean var3 = var1.hasResource(var0, false);
        return var1.hasResource(var2, !var3);
    }

    @Override
    public void tick() {
        this.bindAndTick();
    }
}

