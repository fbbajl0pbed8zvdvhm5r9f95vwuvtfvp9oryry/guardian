package net.minecraft.client.render.texture;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.manager.ResourceManager;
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
            Identifier var8 = new Identifier(this.path + var6 + ".png");

            try {
                var7.load(var1.getResource(var8));
            } catch (RuntimeException var11) {
                Minecraft.getInstance().getLogger().severe(String.format("Unable to parse animation metadata from %s: %s", var8, var11.getMessage()));
                continue;
            } catch (IOException var12) {
                Minecraft.getInstance().getLogger().severe("Using missing texture, unable to load: " + var8);
                continue;
            }

            var3.registerSprite(var7);
        }

        var3.registerSprite(this.missingSprite);

        try {
            var3.stitch();
        } catch (StitcherException var10) {
            throw var10;
        }

        TextureUtil.prepare(this.getGlId(), var3.getWidth(), var3.getHeight());
        HashMap var13 = Maps.newHashMap(this.sourcedSprites);

        for (TextureAtlasSprite var16 : var3.collectSprites()) {
            String var18 = var16.getName();
            var13.remove(var18);
            this.stitchedSprites.put(var18, var16);
            TextureUtil.upload(var16.getFrame(0), var16.getWidth(), var16.getHeight(), var16.getX(), var16.getY(), false, false);
            if (var16.isAnimated()) {
                this.animatedSprites.add(var16);
            } else {
                var16.clearFrames();
            }
        }

        for (TextureAtlasSprite var17 : var13.values()) {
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

    public int getType() {
        return this.type;
    }

    @Override
    public void tick() {
        this.bindAndTick();
    }
}

