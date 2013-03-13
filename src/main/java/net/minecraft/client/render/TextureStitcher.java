package net.minecraft.client.render;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Sprite;
import net.minecraft.client.class_1527;
import net.minecraft.client.class_1531;
import net.minecraft.client.texture.TextureManager;

@Environment(EnvType.CLIENT)
public class TextureStitcher {
    private final Set holders = new HashSet(256);
    private final List slots = new ArrayList(256);
    private int width = 0;
    private int height = 0;
    private final int maxWidth;
    private final int maxHeight;
    private final boolean powerOf2;
    private final int maxSize;
    private Sprite field_5984;
    private final String field_5985;

    public TextureStitcher(String var1, int var2, int var3, boolean var4) {
        this(var1, var2, var3, var4, 0);
    }

    public TextureStitcher(String var1, int var2, int var3, boolean var4, int var5) {
        this.field_5985 = var1;
        this.maxWidth = var2;
        this.maxHeight = var3;
        this.powerOf2 = var4;
        this.maxSize = var5;
    }

    public void method_5198(class_1531 var1) {
        if (this.maxSize > 0) {
            var1.method_5219(this.maxSize);
        }

        this.holders.add(var1);
    }

    public Sprite method_5200() {
        if (this.powerOf2) {
            this.width = this.method_5197(this.width);
            this.height = this.method_5197(this.height);
        }

        this.field_5984 = TextureManager.method_5232().method_5228(this.field_5985, 1, this.width, this.height, 6408);
        this.field_5984.method_5207(this.field_5984.method_5204(), -65536);
        List var1 = this.getStitchedSprites();

        for (int var2 = 0; var2 < var1.size(); var2++) {
            class_1527 var3 = (class_1527)var1.get(var2);
            class_1531 var4 = var3.method_5187();
            this.field_5984.method_5206(var3.method_5190(), var3.method_5191(), var4.method_5218(), var4.method_5225());
        }

        TextureManager.method_5232().method_5230(this.field_5985, this.field_5984);
        return this.field_5984;
    }

    public void stitch() {
        class_1531[] var1 = this.holders.toArray(new class_1531[this.holders.size()]);
        Arrays.sort(var1);
        this.field_5984 = null;

        for (int var2 = 0; var2 < var1.length; var2++) {
            class_1531 var3 = var1[var2];
            if (!this.method_5199(var3)) {
                throw new TextureStitchException(var3);
            }
        }
    }

    public List getStitchedSprites() {
        ArrayList var1 = new ArrayList();

        for (class_1527 var3 : this.slots) {
            var3.method_5189(var1);
        }

        return var1;
    }

    private int method_5197(int var1) {
        int var2 = var1 - 1;
        var2 |= var2 >> 1;
        var2 |= var2 >> 2;
        var2 |= var2 >> 4;
        var2 |= var2 >> 8;
        var2 |= var2 >> 16;
        return var2 + 1;
    }

    private boolean method_5199(class_1531 var1) {
        for (int var2 = 0; var2 < this.slots.size(); var2++) {
            if (((class_1527)this.slots.get(var2)).method_5188(var1)) {
                return true;
            }

            var1.method_5224();
            if (((class_1527)this.slots.get(var2)).method_5188(var1)) {
                return true;
            }

            var1.method_5224();
        }

        return this.method_5201(var1);
    }

    private boolean method_5201(class_1531 var1) {
        int var2 = Math.min(var1.method_5223(), var1.method_5221());
        boolean var3 = this.width == 0 && this.height == 0;
        boolean var4;
        if (this.powerOf2) {
            int var5 = this.method_5197(this.width);
            int var6 = this.method_5197(this.height);
            int var7 = this.method_5197(this.width + var2);
            int var8 = this.method_5197(this.height + var2);
            boolean var9 = var7 <= this.maxWidth;
            boolean var10 = var8 <= this.maxHeight;
            if (!var9 && !var10) {
                return false;
            }

            int var11 = Math.max(var1.method_5223(), var1.method_5221());
            if (var3 && !var9 && this.method_5197(this.height + var11) > this.maxHeight) {
                return false;
            }

            boolean var12 = var5 != var7;
            boolean var13 = var6 != var8;
            if (var12 ^ var13) {
                var4 = var12 && var9;
            } else {
                var4 = var9 && var5 <= var6;
            }
        } else {
            boolean var14 = this.width + var2 <= this.maxWidth;
            boolean var16 = this.height + var2 <= this.maxHeight;
            if (!var14 && !var16) {
                return false;
            }

            var4 = (var3 || this.width <= this.height) && var14;
        }

        class_1527 var15;
        if (var4) {
            if (var1.method_5221() > var1.method_5223()) {
                var1.method_5224();
            }

            if (this.height == 0) {
                this.height = var1.method_5223();
            }

            var15 = new class_1527(this.width, 0, var1.method_5221(), this.height);
            this.width = this.width + var1.method_5221();
        } else {
            var15 = new class_1527(0, this.height, this.width, var1.method_5223());
            this.height = this.height + var1.method_5223();
        }

        var15.method_5188(var1);
        this.slots.add(var15);
        return true;
    }
}

