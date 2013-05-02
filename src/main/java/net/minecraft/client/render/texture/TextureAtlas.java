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
        this.registerSprites();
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
        } catch (StitcherException var13) {
            throw var13;
        }

        TextureUtil.prepare(this.getGlId(), var3.getWidth(), var3.getHeight());

        for (TextureAtlasSprite var16 : var3.collectSprites()) {
            String var18 = var16.getName();
            this.sourcedSprites.remove(var18);
            this.stitchedSprites.put(var18, var16);
            int var19 = var16.getFrameCount();
            TextureUtil.upload(var16.getFrame(0), var16.getWidth(), var16.getHeight(), var16.getX(), var16.getY(), false, false);
            AnimationMetadata var8 = null;
            if (var19 == 1) {
                var16.setFrames(Collections.emptyList());
            } else {
                this.animatedSprites.add(var16);
                String var9 = this.path + var18 + ".txt";
                boolean var10 = !var1.hasResource(this.path + var18 + ".png", false);

                try {
                    InputStream var11 = var1.getResource(var9, var10);
                    if (var11 == null) {
                        throw new FileNotFoundException(var9);
                    }

                    Minecraft.getInstance().getLogger().info("Found animation info for: " + var9);
                    var8 = new AnimationMetadata().deserialize(var11);
                } catch (IOException var12) {
                }
            }

            var16.setAnimation(var8);
        }

        for (TextureAtlasSprite var17 : this.sourcedSprites.values()) {
            var17.set(this.missingSprite);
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

