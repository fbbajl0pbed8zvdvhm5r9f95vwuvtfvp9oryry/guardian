package net.minecraft.client.render.texture;

import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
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
import net.minecraft.client.resource.pack.TexturePack;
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

        for (Item var25 : Item.BY_ID) {
            if (var25 != null && var25.getAtlasType() == this.type) {
                var25.registerSprites(this);
            }
        }

        HashMap var20 = new HashMap();
        Stitcher var22 = TextureRegistry.getInstance().createStitcher(this.name);
        this.stitchedSprites.clear();
        this.animatedSprites.clear();
        Texture var24 = TextureRegistry.getInstance()
            .register("missingno", 2, this.image.getWidth(), this.image.getHeight(), 10496, 6408, 9728, 9728, false, this.image);
        SpriteHolder var26 = new SpriteHolder(var24);
        var22.registerSprite(var26);
        var20.put(var26, Arrays.asList(var24));

        for (String var6 : this.sourcedSprites.keySet()) {
            String var7 = this.path + var6 + this.extension;
            List var8 = TextureRegistry.getInstance().create(var7);
            if (!var8.isEmpty()) {
                SpriteHolder var9 = new SpriteHolder((Texture)var8.get(0));
                var22.registerSprite(var9);
                var20.put(var9, var8);
            }
        }

        try {
            var22.stitch();
        } catch (StitcherException var18) {
            throw var18;
        }

        this.texture = var22.rebuild();

        for (TextureRegion var29 : var22.collectSprites()) {
            SpriteHolder var31 = var29.getSprite();
            Texture var32 = var31.getTexture();
            String var33 = var32.getPath();
            List var10 = (List)var20.get(var31);
            TextureAtlasSprite var11 = (TextureAtlasSprite)this.sourcedSprites.get(var33);
            boolean var12 = false;
            if (var11 == null) {
                var12 = true;
                var11 = TextureAtlasSprite.of(var33);
                if (!var33.equals("missingno")) {
                    Minecraft.getInstance().getLogger().warning("Couldn't find premade icon for " + var33 + " doing " + this.name);
                }
            }

            var11.set(this.texture, var10, var29.getX(), var29.getY(), var31.getTexture().getWidth(), var31.getTexture().getHeight(), var31.isRotated());
            this.stitchedSprites.put(var33, var11);
            if (!var12) {
                this.sourcedSprites.remove(var33);
            }

            if (var10.size() > 1) {
                this.animatedSprites.add(var11);
                String var13 = this.path + var33 + ".txt";
                TexturePack var14 = Minecraft.getInstance().texturePacks.getSelected();
                boolean var15 = !var14.hasResource("/" + this.path + var33 + ".png", false);

                try {
                    InputStream var16 = var14.getResource("/" + var13, var15);
                    Minecraft.getInstance().getLogger().info("Found animation info for: " + var13);
                    var11.loadAnimation(new BufferedReader(new InputStreamReader(var16)));
                } catch (IOException var17) {
                }
            }
        }

        this.missingSprite = (TextureAtlasSprite)this.stitchedSprites.get("missingno");

        for (TextureAtlasSprite var30 : this.sourcedSprites.values()) {
            var30.set(this.missingSprite);
        }

        this.texture.write(new File(Minecraft.getInstance().gameDir, "debug.stitched_" + this.name + ".png"));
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

