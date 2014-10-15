package net.minecraft.client.render.model.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.Direction;
import org.lwjgl.util.vector.Vector3f;

@Environment(EnvType.CLIENT)
public class ItemModelGenerator {
    public static final List LAYERS = Lists.newArrayList("layer0", "layer1", "layer2", "layer3", "layer4");

    public BlockModel generate(TextureAtlas var1, BlockModel var2) {
        HashMap var3 = Maps.newHashMap();
        ArrayList var4 = Lists.newArrayList();

        for (int var5 = 0; var5 < LAYERS.size(); var5++) {
            String var6 = (String)LAYERS.get(var5);
            if (!var2.hasTexture(var6)) {
                break;
            }

            String var7 = var2.getTexture(var6);
            var3.put(var6, var7);
            TextureAtlasSprite var8 = var1.getSprite(new Identifier(var7).toString());
            var4.addAll(this.processFrames(var5, var6, var8));
        }

        if (var4.isEmpty()) {
            return null;
        }

        var3.put("particle", var2.hasTexture("particle") ? var2.getTexture("particle") : (String)var3.get("layer0"));
        return new BlockModel(
            var4,
            var3,
            false,
            false,
            new ModelTransformations(
                var2.getThirdPersonTransformation(), var2.getFirstPersonTransformation(), var2.getHeadTransformation(), var2.getGuiTransformation()
            )
        );
    }

    private List processFrames(int var1, String var2, TextureAtlasSprite var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(Direction.SOUTH, new BlockElementFace(null, var1, var2, new BlockElementTexture(new float[]{0.0F, 0.0F, 16.0F, 16.0F}, 0)));
        var4.put(Direction.NORTH, new BlockElementFace(null, var1, var2, new BlockElementTexture(new float[]{16.0F, 0.0F, 0.0F, 16.0F}, 0)));
        ArrayList var5 = Lists.newArrayList();
        var5.add(new BlockElement(new Vector3f(0.0F, 0.0F, 7.5F), new Vector3f(16.0F, 16.0F, 8.5F), var4, null, true));
        var5.addAll(this.addSideElements(var3, var2, var1));
        return var5;
    }

    private List addSideElements(TextureAtlasSprite var1, String var2, int var3) {
        float var4 = var1.getWidth();
        float var5 = var1.getHeight();
        ArrayList var6 = Lists.newArrayList();

        for (ItemModelGenerator__Span var8 : this.getSpans(var1)) {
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
            float var19 = var8.getMin();
            float var20 = var8.getMax();
            float var21 = var8.getAnchor();
            ItemModelGenerator__Facing var22 = var8.getFacing();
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
            var25.put(var22.asDirection(), new BlockElementFace(null, var3, var2, new BlockElementTexture(new float[]{var13, var15, var14, var16}, 0)));
            switch (var22) {
                case UP:
                    var6.add(new BlockElement(new Vector3f(var9, var10, 7.5F), new Vector3f(var11, var10, 8.5F), var25, null, true));
                    break;
                case DOWN:
                    var6.add(new BlockElement(new Vector3f(var9, var12, 7.5F), new Vector3f(var11, var12, 8.5F), var25, null, true));
                    break;
                case LEFT:
                    var6.add(new BlockElement(new Vector3f(var9, var10, 7.5F), new Vector3f(var9, var12, 8.5F), var25, null, true));
                    break;
                case RIGHT:
                    var6.add(new BlockElement(new Vector3f(var11, var10, 7.5F), new Vector3f(var11, var12, 8.5F), var25, null, true));
            }
        }

        return var6;
    }

    private List getSpans(TextureAtlasSprite var1) {
        int var2 = var1.getWidth();
        int var3 = var1.getHeight();
        ArrayList var4 = Lists.newArrayList();

        for (int var5 = 0; var5 < var1.getFrameCount(); var5++) {
            int[] var6 = var1.getFrame(var5)[0];

            for (int var7 = 0; var7 < var3; var7++) {
                for (int var8 = 0; var8 < var2; var8++) {
                    boolean var9 = !this.isTransparent(var6, var8, var7, var2, var3);
                    this.checkTransition(ItemModelGenerator__Facing.UP, var4, var6, var8, var7, var2, var3, var9);
                    this.checkTransition(ItemModelGenerator__Facing.DOWN, var4, var6, var8, var7, var2, var3, var9);
                    this.checkTransition(ItemModelGenerator__Facing.LEFT, var4, var6, var8, var7, var2, var3, var9);
                    this.checkTransition(ItemModelGenerator__Facing.RIGHT, var4, var6, var8, var7, var2, var3, var9);
                }
            }
        }

        return var4;
    }

    private void checkTransition(ItemModelGenerator__Facing var1, List var2, int[] var3, int var4, int var5, int var6, int var7, boolean var8) {
        boolean var9 = this.isTransparent(var3, var4 + var1.getOffsetX(), var5 + var1.getOffsetY(), var6, var7) && var8;
        if (var9) {
            this.expandSpan(var2, var1, var4, var5);
        }
    }

    private void expandSpan(List var1, ItemModelGenerator__Facing var2, int var3, int var4) {
        ItemModelGenerator__Span var5 = null;

        for (ItemModelGenerator__Span var7 : var1) {
            if (var7.getFacing() == var2) {
                int var8 = ItemModelGenerator__Facing.m_28304767(var2) ? var4 : var3;
                if (var7.getAnchor() == var8) {
                    var5 = var7;
                    break;
                }
            }
        }

        int var9 = ItemModelGenerator__Facing.m_28304767(var2) ? var4 : var3;
        int var10 = ItemModelGenerator__Facing.m_28304767(var2) ? var3 : var4;
        if (var5 == null) {
            var1.add(new ItemModelGenerator__Span(var2, var10, var9));
        } else {
            var5.expand(var10);
        }
    }

    private boolean isTransparent(int[] var1, int var2, int var3, int var4, int var5) {
        return var2 >= 0 && var3 >= 0 && var2 < var4 && var3 < var5 ? (var1[var3 * var4 + var2] >> 24 & 0xFF) == 0 : true;
    }
}

