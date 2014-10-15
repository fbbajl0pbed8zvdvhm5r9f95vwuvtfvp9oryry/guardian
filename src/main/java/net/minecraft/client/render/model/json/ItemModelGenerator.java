package net.minecraft.client.render.model.json;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2458;
import net.minecraft.class_2459;
import net.minecraft.class_4801;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import org.lwjgl.util.vector.Vector3f;

@Environment(EnvType.CLIENT)
public class ItemModelGenerator {
    public static final List LAYERS = Lists.newArrayList("layer0", "layer1", "layer2", "layer3", "layer4");

    public BlockModel method_10065(SpriteAtlasTexture var1, BlockModel var2) {
        HashMap var3 = Maps.newHashMap();
        ArrayList var4 = Lists.newArrayList();

        for (int var5 = 0; var5 < LAYERS.size(); var5++) {
            String var6 = (String)LAYERS.get(var5);
            if (!var2.isValidTexture(var6)) {
                break;
            }

            String var7 = var2.resolveTexture(var6);
            var3.put(var6, var7);
            Sprite var8 = var1.getSprite(new Identifier(var7).toString());
            var4.addAll(this.method_10063(var5, var6, var8));
        }

        if (var4.isEmpty()) {
            return null;
        }

        var3.put("particle", var2.isValidTexture("particle") ? var2.resolveTexture("particle") : (String)var3.get("layer0"));
        return new BlockModel(var4, var3, false, false, new class_4801(var2.method_21810(), var2.method_21811(), var2.method_21812(), var2.method_21813()));
    }

    private List method_10063(int var1, String var2, Sprite var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(Direction.SOUTH, new ModelElementFace(null, var1, var2, new ModelElementTexture(new float[]{0.0F, 0.0F, 16.0F, 16.0F}, 0)));
        var4.put(Direction.NORTH, new ModelElementFace(null, var1, var2, new ModelElementTexture(new float[]{16.0F, 0.0F, 0.0F, 16.0F}, 0)));
        ArrayList var5 = Lists.newArrayList();
        var5.add(new ModelElement(new Vector3f(0.0F, 0.0F, 7.5F), new Vector3f(16.0F, 16.0F, 8.5F), var4, null, true));
        var5.addAll(this.method_10067(var3, var2, var1));
        return var5;
    }

    private List method_10067(Sprite var1, String var2, int var3) {
        float var4 = var1.getWidth();
        float var5 = var1.getHeight();
        ArrayList var6 = Lists.newArrayList();

        for (class_2458 var8 : this.method_10066(var1)) {
            float var9 = 0.0F;
            float var10 = 0.0F;
            float var11 = 0.0F;
            float var12 = 0.0F;
            float var13 = 0.0F;
            float var14 = 0.0F;
            float var15 = 0.0F;
            float var16 = 0.0F;
            float var17 = 0.0F;
            float var18 = 0.0F;
            float var19 = var8.method_10072();
            float var20 = var8.method_10073();
            float var21 = var8.method_10074();
            class_2459 var22 = var8.method_10070();
            switch (var22) {
                case UP:
                    var13 = var19;
                    var9 = var19;
                    var11 = var14 = var20 + 1.0F;
                    var15 = var21;
                    var10 = var21;
                    var16 = var21;
                    var12 = var21;
                    var17 = 16.0F / var4;
                    var18 = 16.0F / (var5 - 1.0F);
                    break;
                case DOWN:
                    var16 = var21;
                    var15 = var21;
                    var13 = var19;
                    var9 = var19;
                    var11 = var14 = var20 + 1.0F;
                    var10 = var21 + 1.0F;
                    var12 = var21 + 1.0F;
                    var17 = 16.0F / var4;
                    var18 = 16.0F / (var5 - 1.0F);
                    break;
                case LEFT:
                    var13 = var21;
                    var9 = var21;
                    var14 = var21;
                    var11 = var21;
                    var16 = var19;
                    var10 = var19;
                    var12 = var15 = var20 + 1.0F;
                    var17 = 16.0F / (var4 - 1.0F);
                    var18 = 16.0F / var5;
                    break;
                case RIGHT:
                    var14 = var21;
                    var13 = var21;
                    var9 = var21 + 1.0F;
                    var11 = var21 + 1.0F;
                    var16 = var19;
                    var10 = var19;
                    var12 = var15 = var20 + 1.0F;
                    var17 = 16.0F / (var4 - 1.0F);
                    var18 = 16.0F / var5;
            }

            float var23 = 16.0F / var4;
            float var24 = 16.0F / var5;
            var9 *= var23;
            var11 *= var23;
            var10 *= var24;
            var12 *= var24;
            var10 = 16.0F - var10;
            var12 = 16.0F - var12;
            var13 *= var17;
            var14 *= var17;
            var15 *= var18;
            var16 *= var18;
            HashMap var25 = Maps.newHashMap();
            var25.put(var22.method_10075(), new ModelElementFace(null, var3, var2, new ModelElementTexture(new float[]{var13, var15, var14, var16}, 0)));
            switch (var22) {
                case UP:
                    var6.add(new ModelElement(new Vector3f(var9, var10, 7.5F), new Vector3f(var11, var10, 8.5F), var25, null, true));
                    break;
                case DOWN:
                    var6.add(new ModelElement(new Vector3f(var9, var12, 7.5F), new Vector3f(var11, var12, 8.5F), var25, null, true));
                    break;
                case LEFT:
                    var6.add(new ModelElement(new Vector3f(var9, var10, 7.5F), new Vector3f(var9, var12, 8.5F), var25, null, true));
                    break;
                case RIGHT:
                    var6.add(new ModelElement(new Vector3f(var11, var10, 7.5F), new Vector3f(var11, var12, 8.5F), var25, null, true));
            }
        }

        return var6;
    }

    private List method_10066(Sprite var1) {
        int var2 = var1.getWidth();
        int var3 = var1.getHeight();
        ArrayList var4 = Lists.newArrayList();

        for (int var5 = 0; var5 < var1.getSize(); var5++) {
            int[] var6 = var1.method_5831(var5)[0];

            for (int var7 = 0; var7 < var3; var7++) {
                for (int var8 = 0; var8 < var2; var8++) {
                    boolean var9 = !this.method_10069(var6, var8, var7, var2, var3);
                    this.method_10064(class_2459.UP, var4, var6, var8, var7, var2, var3, var9);
                    this.method_10064(class_2459.DOWN, var4, var6, var8, var7, var2, var3, var9);
                    this.method_10064(class_2459.LEFT, var4, var6, var8, var7, var2, var3, var9);
                    this.method_10064(class_2459.RIGHT, var4, var6, var8, var7, var2, var3, var9);
                }
            }
        }

        return var4;
    }

    private void method_10064(class_2459 var1, List var2, int[] var3, int var4, int var5, int var6, int var7, boolean var8) {
        boolean var9 = this.method_10069(var3, var4 + var1.method_10077(), var5 + var1.method_10078(), var6, var7) && var8;
        if (var9) {
            this.method_10068(var2, var1, var4, var5);
        }
    }

    private void method_10068(List var1, class_2459 var2, int var3, int var4) {
        class_2458 var5 = null;

        for (class_2458 var7 : var1) {
            if (var7.method_10070() == var2) {
                int var8 = class_2459.method_10076(var2) ? var4 : var3;
                if (var7.method_10074() == var8) {
                    var5 = var7;
                    break;
                }
            }
        }

        int var9 = class_2459.method_10076(var2) ? var4 : var3;
        int var10 = class_2459.method_10076(var2) ? var3 : var4;
        if (var5 == null) {
            var1.add(new class_2458(var2, var10, var9));
        } else {
            var5.method_10071(var10);
        }
    }

    private boolean method_10069(int[] var1, int var2, int var3, int var4, int var5) {
        return var2 >= 0 && var3 >= 0 && var2 < var4 && var3 < var5 ? (var1[var3 * var4 + var2] >> 24 & 0xFF) == 0 : true;
    }
}

