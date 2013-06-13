package net.minecraft.client.render.texture;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.awt.image.BufferedImage;
import java.io.FileNotFoundException;
import java.io.IOException;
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
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.Resource;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.resource.metadata.AnimationMetadata;
import net.minecraft.item.Item;

@Environment(EnvType.CLIENT)
public class TextureAtlas extends AbstractTexture implements TickableTexture, SpriteRegistry {
    public static final Identifier BLOCKS_LOCATION = new Identifier("textures/atlas/blocks.png");
    public static final Identifier ITEMS_LOCATION = new Identifier("textures/atlas/items.png");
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
    public void load(ResourceManager var1) {
        this.loadMissingTexture();
        this.loadAndStitch(var1);
    }

    public void loadAndStitch(ResourceManager var1) {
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
        } catch (StitcherException var14) {
            throw var14;
        }

        TextureUtil.prepare(this.getGlId(), var3.getWidth(), var3.getHeight());
        HashMap var15 = Maps.newHashMap(this.sourcedSprites);

        for (TextureAtlasSprite var18 : var3.collectSprites()) {
            String var20 = var18.getName();
            var15.remove(var20);
            this.stitchedSprites.put(var20, var18);
            int var8 = var18.getFrameCount();
            TextureUtil.upload(var18.getFrame(0), var18.getWidth(), var18.getHeight(), var18.getX(), var18.getY(), false, false);
            AnimationMetadata var9 = null;
            if (var8 == 1) {
                var18.setFrames(Collections.emptyList());
            } else {
                this.animatedSprites.add(var18);
                String var10 = this.path + var20 + ".png";

                try {
                    var9 = (AnimationMetadata)var1.getResource(new Identifier(var10)).getMetadata("animation");
                } catch (RuntimeException var12) {
                    Minecraft.getInstance().getLogger().severe("Unable to parse animation data from " + var10, var12);
                } catch (IOException var13) {
                }
            }

            var18.setAnimation(var9);
        }

        for (TextureAtlasSprite var19 : var15.values()) {
            var19.set(this.missingSprite);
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

        if (var1.equals("skeleton")) {
            var1 = var1.substring(2);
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

    private boolean getFrames(TextureAtlasSprite var1, ResourceManager var2, String var3) {
        String var4 = this.path + var3 + ".png";
        ArrayList var5 = Lists.newArrayList();

        try {
            Resource var6 = var2.getResource(new Identifier(var4));
            BufferedImage var7 = ImageIO.read(var6.asStream());
            int var8 = var7.getHeight();
            int var9 = var7.getWidth();
            int[] var10 = new int[var8 * var9];
            var7.getRGB(0, 0, var9, var8, var10, 0, var9);
            if (var6.hasMetadata()) {
                int var11 = var9;
                int var12 = var9;
                var1.setWidth(var11);
                var1.setHeight(var12);
                int var13 = var8 / var11;

                for (int var14 = 0; var14 < var13; var14++) {
                    int[] var15 = new int[var11 * var12];
                    int var16 = var12 * var14 * var9;
                    System.arraycopy(var10, var16, var15, 0, var15.length);
                    var5.add(var15);
                }
            } else {
                if (var9 != var8) {
                    Minecraft.getInstance()
                        .getLogger()
                        .warning("TextureAtlas.getFrames: Skipping " + var4 + " because of broken aspect ratio and not animation");
                    return false;
                }

                var1.setWidth(var9);
                var1.setHeight(var8);
                var5.add(var10);
            }

            var1.setFrames(var5);
            return true;
        } catch (FileNotFoundException var17) {
            Minecraft.getInstance().getLogger().warning("TextureAtlas.getFrames called for file " + var4 + ", but that file does not exist. Ignoring.");
        } catch (IOException var18) {
            Minecraft.getInstance().getLogger().warning("TextureAtlas.getFrames encountered an IOException when trying to read file " + var4 + ". Ignoring.");
        }

        return false;
    }

    @Override
    public void tick() {
        this.bindAndTick();
    }
}

