package net.minecraft.client.render.texture;

import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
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
    private final HashMap<String, TextureAtlasSprite> stitchedSprites = new HashMap<>();
    private BufferedImage image = new BufferedImage(64, 64, 2);
    private TextureAtlasSprite missingSprite;
    private Texture texture;
    private final List<TextureAtlasSprite> animatedSprites = new ArrayList<>();
    private final Map<String, TextureAtlasSprite> sourcedSprites = new HashMap<>();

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

        for (Item var21 : Item.BY_ID) {
            if (var21 != null && var21.getAtlasType() == this.type) {
                var21.registerSprites(this);
            }
        }

        HashMap var16 = new HashMap();
        HashMap var18 = new HashMap();
        Stitcher var20 = TextureRegistry.getInstance().createStitcher(this.name);
        this.stitchedSprites.clear();
        this.animatedSprites.clear();

        for (String var5 : this.sourcedSprites.keySet()) {
            String var6 = this.path + var5 + this.extension;
            List var7 = TextureRegistry.getInstance().create(var6);
            if (var7 != null && !var7.isEmpty()) {
                Texture var8 = (Texture)var7.get(0);
                SpriteHolder var9 = new SpriteHolder(var8.getPath(), var8.getWidth(), var8.getHeight());
                var20.registerSprite(var9);
                var16.put(var9, var7);
            }
        }

        Texture var23 = TextureRegistry.getInstance().register(2, this.image.getWidth(), this.image.getHeight(), 10496, 6408, 9728, 9728, false, this.image);
        SpriteHolder var24 = new SpriteHolder("missingno", var23.getWidth(), var23.getHeight());
        var23.setPath("missingno");
        var20.registerSprite(var24);
        var16.put(var24, Arrays.asList(var23));
        if (var20.m_97417421() != 0) {
            throw new Error("Couldn't stitch terrain together.");
        }

        for (TextureRegion var28 : var20.collectSprites()) {
            var18.put(var28, ((List)var16.get(var28.getSprite())).get(0));
        }

        var20.rebuild(var18);
        this.texture = var20.getTexture();

        for (Entry var29 : var18.entrySet()) {
            Texture var31 = (Texture)var29.getValue();
            TextureRegion var32 = (TextureRegion)var29.getKey();
            List var10 = (List)var16.get(var32.getSprite());
            TextureAtlasSprite var11 = this.sourcedSprites.get(var31.getPath());
            boolean var12 = false;
            if (var11 == null) {
                var12 = true;
                var11 = TextureAtlasSprite.of(var31.getPath());
                if (!var31.getPath().equals("missingno")) {
                    Minecraft.getInstance().getLogger().warning("Couldn't find premade icon for " + var31.getPath() + " doing " + this.name);
                }
            }

            var11.set(
                this.texture, var10, var32.getX(), var32.getY(), var32.getSprite().getWidth(), var32.getSprite().getHeight(), var32.getSprite().isRotated()
            );
            this.stitchedSprites.put(var31.getPath(), var11);
            if (!var12) {
                this.sourcedSprites.remove(var31.getPath());
            }

            if (var10.size() > 1) {
                this.animatedSprites.add(var11);
                String var13 = this.path + var31.getPath() + ".txt";
                InputStream var14 = Minecraft.getInstance().texturePacks.getSelected().getResource("/" + var13);
                if (var14 != null) {
                    Minecraft.getInstance().getLogger().info("Found animation info for: " + var13);
                    var11.loadAnimation(new BufferedReader(new InputStreamReader(var14)));
                }
            }
        }

        this.missingSprite = this.stitchedSprites.get("missingno");

        for (TextureAtlasSprite var30 : this.sourcedSprites.values()) {
            var30.set(this.missingSprite);
        }

        this.texture.write("stitched_" + this.name + ".png");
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
        try {
            if (var1 == null) {
                throw new RuntimeException("Don't register null!");
            }
        } catch (RuntimeException var3) {
            var3.printStackTrace();
        }

        TextureAtlasSprite var2 = this.sourcedSprites.get(var1);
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

