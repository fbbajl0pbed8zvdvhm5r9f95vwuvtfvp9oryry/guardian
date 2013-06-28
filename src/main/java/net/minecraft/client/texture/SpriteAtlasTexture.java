package net.minecraft.client.texture;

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
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.TextureRegistry;
import net.minecraft.client.render.TextureStitchException;
import net.minecraft.client.render.TextureStitcher;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.item.Item;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;

@Environment(EnvType.CLIENT)
public class SpriteAtlasTexture extends AbstractTexture implements TickableTexture, TextureRegistry {
    public static final Identifier BLOCK_ATLAS_TEX = new Identifier("textures/atlas/blocks.png");
    public static final Identifier field_6557 = new Identifier("textures/atlas/items.png");
    private final List animatedSprites = Lists.newArrayList();
    private final Map spritesToLoad = Maps.newHashMap();
    private final HashMap field_6559 = Maps.newHashMap();
    private final int field_6014;
    private final String name;
    private final Sprite texture = new Sprite("missingno");

    public SpriteAtlasTexture(int var1, String var2) {
        this.field_6014 = var1;
        this.name = var2;
        this.method_5830();
    }

    private void method_5829() {
        this.texture.setFrames(Lists.newArrayList(TextureUtil.field_6583));
        this.texture.setWidth(16);
        this.texture.setHeight(16);
    }

    @Override
    public void load(ResourceManager var1) {
        this.method_5829();
        this.method_5827(var1);
    }

    public void method_5827(ResourceManager var1) {
        int var2 = MinecraftClient.getMaxTextureSize();
        TextureStitcher var3 = new TextureStitcher(var2, var2, true);
        this.field_6559.clear();
        this.animatedSprites.clear();

        for (Entry var5 : this.spritesToLoad.entrySet()) {
            String var6 = (String)var5.getKey();
            Sprite var7 = (Sprite)var5.getValue();
            Identifier var8 = new Identifier(this.name + var6 + ".png");

            try {
                var7.method_5834(var1.getResource(var8));
            } catch (RuntimeException var13) {
                MinecraftClient.getInstance().getLogManager().severe(String.format("Unable to parse animation metadata from %s: %s", var8, var13.getMessage()));
                continue;
            } catch (IOException var14) {
                MinecraftClient.getInstance().getLogManager().severe("Using missing texture, unable to load: " + var8);
                continue;
            }

            var3.add(var7);
        }

        var3.add(this.texture);

        try {
            var3.stitch();
        } catch (TextureStitchException var12) {
            throw var12;
        }

        TextureUtil.prepareImage(this.getGlId(), var3.getWidth(), var3.getHeight());
        HashMap var15 = Maps.newHashMap(this.spritesToLoad);

        for (Sprite var18 : var3.getStitchedSprites()) {
            String var20 = var18.getName();
            var15.remove(var20);
            this.field_6559.put(var20, var18);

            try {
                TextureUtil.method_5868(var18.getFrame(0), var18.getWidth(), var18.getHeight(), var18.getX(), var18.getY(), false, false);
            } catch (Throwable var11) {
                CrashReport var9 = CrashReport.create(var11, "Stitching texture atlas");
                CrashReportSection var10 = var9.addElement("Texture being stitched together");
                var10.add("Atlas path", this.name);
                var10.add("Sprite", var18);
                throw new CrashException(var9);
            }

            if (var18.hasMeta()) {
                this.animatedSprites.add(var18);
            } else {
                var18.clearFrames();
            }
        }

        for (Sprite var19 : var15.values()) {
            var19.copyData(this.texture);
        }
    }

    private void method_5830() {
        this.spritesToLoad.clear();
        if (this.field_6014 == 0) {
            for (Block var4 : Block.BLOCKS) {
                if (var4 != null) {
                    var4.registerTextures(this);
                }
            }

            MinecraftClient.getInstance().worldRenderer.method_5136(this);
            EntityRenderDispatcher.INSTANCE.method_5175(this);
        }

        for (Item var8 : Item.ITEMS) {
            if (var8 != null && var8.method_5463() == this.field_6014) {
                var8.registerTextures(this);
            }
        }
    }

    public Sprite getSprite(String var1) {
        Sprite var2 = (Sprite)this.field_6559.get(var1);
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
            new RuntimeException("Don't register null!").printStackTrace();
        }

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
    }

    public int method_5826() {
        return this.field_6014;
    }

    @Override
    public void tick() {
        this.update();
    }
}

