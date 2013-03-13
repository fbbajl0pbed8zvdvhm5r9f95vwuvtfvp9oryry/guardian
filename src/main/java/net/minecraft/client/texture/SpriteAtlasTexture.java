package net.minecraft.client.texture;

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
import net.minecraft.client.Sprite;
import net.minecraft.client.TextureRegistry;
import net.minecraft.client.class_1527;
import net.minecraft.client.class_1528;
import net.minecraft.client.class_1531;
import net.minecraft.client.render.TextureStitchException;
import net.minecraft.client.render.TextureStitcher;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.item.Item;

@Environment(EnvType.CLIENT)
public class SpriteAtlasTexture implements TextureRegistry {
    private final int field_6014;
    private final String field_6015;
    private final String name;
    private final String field_6017;
    private final HashMap field_6018 = new HashMap();
    private BufferedImage field_6019 = new BufferedImage(64, 64, 2);
    private class_1528 field_6020;
    private Sprite field_6021;
    private final List animatedSprites = new ArrayList();
    private final Map field_6023 = new HashMap();

    public SpriteAtlasTexture(int var1, String var2, String var3, BufferedImage var4) {
        this.field_6014 = var1;
        this.field_6015 = var2;
        this.name = var3;
        this.field_6017 = ".png";
        this.field_6019 = var4;
    }

    public void method_5237() {
        this.field_6023.clear();
        if (this.field_6014 == 0) {
            for (Block var4 : Block.BLOCKS) {
                if (var4 != null) {
                    var4.registerTextures(this);
                }
            }

            Minecraft.getMinecraft().worldRenderer.method_5136(this);
            EntityRenderDispatcher.INSTANCE.method_5175(this);
        }

        for (Item var25 : Item.ITEMS) {
            if (var25 != null && var25.method_5463() == this.field_6014) {
                var25.registerTextures(this);
            }
        }

        HashMap var20 = new HashMap();
        TextureStitcher var22 = TextureManager.method_5232().method_5233(this.field_6015);
        this.field_6018.clear();
        this.animatedSprites.clear();
        Sprite var24 = TextureManager.method_5232()
            .method_5229("missingno", 2, this.field_6019.getWidth(), this.field_6019.getHeight(), 10496, 6408, 9728, 9728, false, this.field_6019);
        class_1531 var26 = new class_1531(var24);
        var22.method_5198(var26);
        var20.put(var26, Arrays.asList(var24));

        for (String var6 : this.field_6023.keySet()) {
            String var7 = this.name + var6 + this.field_6017;
            List var8 = TextureManager.method_5232().method_5235(var7);
            if (!var8.isEmpty()) {
                class_1531 var9 = new class_1531((Sprite)var8.get(0));
                var22.method_5198(var9);
                var20.put(var9, var8);
            }
        }

        try {
            var22.stitch();
        } catch (TextureStitchException var18) {
            throw var18;
        }

        this.field_6021 = var22.method_5200();

        for (class_1527 var29 : var22.getStitchedSprites()) {
            class_1531 var31 = var29.method_5187();
            Sprite var32 = var31.method_5218();
            String var33 = var32.method_5215();
            List var10 = (List)var20.get(var31);
            class_1528 var11 = (class_1528)this.field_6023.get(var33);
            boolean var12 = false;
            if (var11 == null) {
                var12 = true;
                var11 = class_1528.method_5195(var33);
                if (!var33.equals("missingno")) {
                    Minecraft.getMinecraft().getLogManager().warn("Couldn't find premade icon for " + var33 + " doing " + this.field_6015);
                }
            }

            var11.method_5193(
                this.field_6021,
                var10,
                var29.method_5190(),
                var29.method_5191(),
                var31.method_5218().method_5213(),
                var31.method_5218().method_5214(),
                var31.method_5225()
            );
            this.field_6018.put(var33, var11);
            if (!var12) {
                this.field_6023.remove(var33);
            }

            if (var10.size() > 1) {
                this.animatedSprites.add(var11);
                String var13 = this.name + var33 + ".txt";
                ITexturePack var14 = Minecraft.getMinecraft().texturePackManager.getCurrentTexturePack();
                boolean var15 = !var14.method_5246("/" + this.name + var33 + ".png", false);

                try {
                    InputStream var16 = var14.method_5245("/" + var13, var15);
                    Minecraft.getMinecraft().getLogManager().info("Found animation info for: " + var13);
                    var11.method_5194(new BufferedReader(new InputStreamReader(var16)));
                } catch (IOException var17) {
                }
            }
        }

        this.field_6020 = (class_1528)this.field_6018.get("missingno");

        for (class_1528 var30 : this.field_6023.values()) {
            var30.method_5192(this.field_6020);
        }

        this.field_6021.method_5211("debug.stitched_" + this.field_6015 + ".png");
        this.field_6021.method_5216();
    }

    public void update() {
        for (class_1528 var2 : this.animatedSprites) {
            var2.method_5196();
        }
    }

    public Sprite method_5239() {
        return this.field_6021;
    }

    @Override
    public net.minecraft.client.Texture registerTexture(String var1) {
        if (var1 == null) {
            new RuntimeException("Don't register null!").printStackTrace();
        }

        class_1528 var2 = (class_1528)this.field_6023.get(var1);
        if (var2 == null) {
            var2 = class_1528.method_5195(var1);
            this.field_6023.put(var1, var2);
        }

        return var2;
    }

    public net.minecraft.client.Texture method_5240() {
        return this.field_6020;
    }
}

