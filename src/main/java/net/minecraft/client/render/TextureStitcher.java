package net.minecraft.client.render;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1527;
import net.minecraft.client.class_1531;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class TextureStitcher {
    private final int mipLevel;
    private final Set holders = Sets.newHashSetWithExpectedSize(256);
    private final List slots = Lists.newArrayListWithCapacity(256);
    private int width;
    private int height;
    private final int maxWidth;
    private final int maxHeight;
    private final boolean powerOf2;
    private final int maxSize;

    public TextureStitcher(int var1, int var2, boolean var3, int var4, int var5) {
        this.mipLevel = var5;
        this.maxWidth = var1;
        this.maxHeight = var2;
        this.powerOf2 = var3;
        this.maxSize = var4;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public void add(Sprite var1) {
        class_1531 var2 = new class_1531(var1, this.mipLevel);
        if (this.maxSize > 0) {
            var2.method_5219(this.maxSize);
        }

        this.holders.add(var2);
    }

    public void stitch() {
        class_1531[] var1 = this.holders.toArray(new class_1531[this.holders.size()]);
        Arrays.sort(var1);

        for (class_1531 var5 : var1) {
            if (!this.method_5199(var5)) {
                String var6 = String.format(
                    "Unable to fit: %s - size: %dx%d - Maybe try a lowerresolution resourcepack?",
                    var5.method_5218().getName(),
                    var5.method_5218().getWidth(),
                    var5.method_5218().getHeight()
                );
                throw new TextureStitchException(var5, var6);
            }
        }

        if (this.powerOf2) {
            this.width = MathHelper.smallestEncompassingPowerOfTwo(this.width);
            this.height = MathHelper.smallestEncompassingPowerOfTwo(this.height);
        }
    }

    public List getStitchedSprites() {
        ArrayList var1 = Lists.newArrayList();

        for (class_1527 var3 : this.slots) {
            var3.method_5189(var1);
        }

        ArrayList var7 = Lists.newArrayList();

        for (class_1527 var4 : var1) {
            class_1531 var5 = var4.method_5187();
            Sprite var6 = var5.method_5218();
            var6.reInitialize(this.width, this.height, var4.method_5190(), var4.method_5191(), var5.method_5225());
            var7.add(var6);
        }

        return var7;
    }

    private static int applyMipLevel(int var0, int var1) {
        return (var0 >> var1) + ((var0 & (1 << var1) - 1) == 0 ? 0 : 1) << var1;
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
        int var2 = Math.min(var1.method_7000(), var1.method_7001());
        boolean var3 = this.width == 0 && this.height == 0;
        boolean var4;
        if (this.powerOf2) {
            int var5 = MathHelper.smallestEncompassingPowerOfTwo(this.width);
            int var6 = MathHelper.smallestEncompassingPowerOfTwo(this.height);
            int var7 = MathHelper.smallestEncompassingPowerOfTwo(this.width + var2);
            int var8 = MathHelper.smallestEncompassingPowerOfTwo(this.height + var2);
            boolean var9 = var7 <= this.maxWidth;
            boolean var10 = var8 <= this.maxHeight;
            if (!var9 && !var10) {
                return false;
            }

            boolean var11 = var5 != var7;
            boolean var12 = var6 != var8;
            if (var11 ^ var12) {
                var4 = !var11;
            } else {
                var4 = var9 && var5 <= var6;
            }
        } else {
            boolean var13 = this.width + var2 <= this.maxWidth;
            boolean var15 = this.height + var2 <= this.maxHeight;
            if (!var13 && !var15) {
                return false;
            }

            var4 = var13 && (var3 || this.width <= this.height);
        }

        int var14 = Math.max(var1.method_7000(), var1.method_7001());
        if (MathHelper.smallestEncompassingPowerOfTwo((var4 ? this.height : this.width) + var14) > (var4 ? this.maxHeight : this.maxWidth)) {
            return false;
        }

        class_1527 var16;
        if (var4) {
            if (var1.method_7000() > var1.method_7001()) {
                var1.method_5224();
            }

            if (this.height == 0) {
                this.height = var1.method_7001();
            }

            var16 = new class_1527(this.width, 0, var1.method_7000(), this.height);
            this.width = this.width + var1.method_7000();
        } else {
            var16 = new class_1527(0, this.height, this.width, var1.method_7001());
            this.height = this.height + var1.method_7001();
        }

        var16.method_5188(var1);
        this.slots.add(var16);
        return true;
    }
}

