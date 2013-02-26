package net.minecraft.client.render.texture;

import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.item.Item;

@Environment(EnvType.CLIENT)
public class TextureAtlas implements SpriteRegistry {
    private final int type;
    private final String name;
    private final String path;
    private final String extension;
    private final HashMap stitchedSprites = new HashMap();
    private BufferedImage image = new BufferedImage(64, 64, 2);
    private TextureAtlasSprite missingSprite;
    private Texture texture;
    private final List animatedSprites = new ArrayList();
    private final Map sourcedSprites = new HashMap();

    public TextureAtlas(int var1, String var2, String var3, BufferedImage var4) {
        this.type = var1;
        this.name = var2;
        this.path = var3;
        this.extension = ".png";
        this.image = var4;
    }

    public void init() {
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

        for (Item var24 : Item.BY_ID) {
            if (var24 != null && var24.getAtlasType() == this.type) {
                var24.registerSprites(this);
            }
        }

        HashMap var19 = new HashMap();
        Stitcher var21 = TextureRegistry.getInstance().createStitcher(this.name);
        this.stitchedSprites.clear();
        this.animatedSprites.clear();
        Texture var23 = TextureRegistry.getInstance()
            .register("missingno", 2, this.image.getWidth(), this.image.getHeight(), 10496, 6408, 9728, 9728, false, this.image);
        SpriteHolder var25 = new SpriteHolder(var23);
        var21.registerSprite(var25);
        var19.put(var25, Arrays.asList(var23));

        for (String var6 : this.sourcedSprites.keySet()) {
            String var7 = this.path + var6 + this.extension;
            List var8 = TextureRegistry.getInstance().create(var7);
            if (!var8.isEmpty()) {
                SpriteHolder var9 = new SpriteHolder((Texture)var8.get(0));
                var21.registerSprite(var9);
                var19.put(var9, var8);
            }
        }

        try {
            var21.stitch();
        } catch (StitcherException var17) {
            throw var17;
        }

        this.texture = var21.rebuild();

        for (TextureRegion var28 : var21.collectSprites()) {
            SpriteHolder var30 = var28.getSprite();
            Texture var31 = var30.getTexture();
            String var32 = var31.getPath();
            List var10 = (List)var19.get(var30);
            TextureAtlasSprite var11 = (TextureAtlasSprite)this.sourcedSprites.get(var32);
            boolean var12 = false;
            if (var11 == null) {
                var12 = true;
                var11 = TextureAtlasSprite.of(var32);
                if (!var32.equals("missingno")) {
                    Minecraft.getInstance().getLogger().warning("Couldn't find premade icon for " + var32 + " doing " + this.name);
                }
            }

            var11.set(this.texture, var10, var28.getX(), var28.getY(), var30.getWidth(), var30.getHeight(), var30.isRotated());
            this.stitchedSprites.put(var32, var11);
            if (!var12) {
                this.sourcedSprites.remove(var32);
            }

            if (var10.size() > 1) {
                this.animatedSprites.add(var11);
                String var13 = this.path + var32 + ".txt";
                boolean var14 = !Minecraft.getInstance().texturePacks.getSelected().hasResource("/" + this.path + var32 + ".png", false);

                try {
                    InputStream var15 = Minecraft.getInstance().texturePacks.getSelected().getResource("/" + var13, var14);
                    Minecraft.getInstance().getLogger().info("Found animation info for: " + var13);
                    var11.loadAnimation(new BufferedReader(new InputStreamReader(var15)));
                } catch (IOException var16) {
                }
            }
        }

        this.missingSprite = (TextureAtlasSprite)this.stitchedSprites.get("missingno");

        for (TextureAtlasSprite var29 : this.sourcedSprites.values()) {
            var29.set(this.missingSprite);
        }

        this.texture.write("debug.stitched_" + this.name + ".png");
        this.texture.upload();
    }

    public void tick() {
        for (TextureAtlasSprite var2 : this.animatedSprites) {
            var2.tick();
        }
    }

    public Texture getTexture() {
        return this.texture;
    }

    @Override
    public Sprite registerSprite(String var1) {
        if (var1 == null) {
            new RuntimeException("Don't register null!").printStackTrace();
        }

        TextureAtlasSprite var2 = (TextureAtlasSprite)this.sourcedSprites.get(var1);
        if (var2 == null) {
            var2 = TextureAtlasSprite.of(var1);
            this.sourcedSprites.put(var1, var2);
        }

        return var2;
    }

    public Sprite getMissingTextureSprite() {
        return this.missingSprite;
    }
}

