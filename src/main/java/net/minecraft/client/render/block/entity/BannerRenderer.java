package net.minecraft.client.render.block.entity;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.block.entity.BannerBlockEntity__Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.model.block.entity.BannerModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.LayeredColorMaskTexture;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class BannerRenderer extends BlockEntityRenderer {
    private static final Map TEXTURE_CACHE = Maps.newHashMap();
    private static final Identifier BASE_TEXTURE = new Identifier("textures/entity/banner_base.png");
    private BannerModel model = new BannerModel();

    public void render(BannerBlockEntity var1, double var2, double var4, double var6, float var8, int var9) {
        boolean var10 = var1.getWorld() != null;
        boolean var11 = !var10 || var1.getBlock() == Blocks.STANDING_BANNER;
        int var12 = var10 ? var1.getBlockMetadata() : 0;
        long var13 = var10 ? var1.getWorld().getTime() : 0L;
        GlStateManager.pushMatrix();
        float var15 = 0.6666667F;
        if (var11) {
            GlStateManager.translatef((float)var2 + 0.5F, (float)var4 + 0.75F * var15, (float)var6 + 0.5F);
            float var16 = var12 * 360 / 16.0F;
            GlStateManager.rotatef(-var16, 0.0F, 1.0F, 0.0F);
            this.model.pole.visible = true;
        } else {
            int var19 = var12;
            float var17 = 0.0F;
            if (var19 == 2) {
                var17 = 180.0F;
            }

            if (var19 == 4) {
                var17 = 90.0F;
            }

            if (var19 == 5) {
                var17 = -90.0F;
            }

            GlStateManager.translatef((float)var2 + 0.5F, (float)var4 - 0.25F * var15, (float)var6 + 0.5F);
            GlStateManager.rotatef(-var17, 0.0F, 1.0F, 0.0F);
            GlStateManager.translatef(0.0F, -0.3125F, -0.4375F);
            this.model.pole.visible = false;
        }

        BlockPos var20 = var1.getPos();
        float var21 = var20.getX() * 7 + var20.getY() * 9 + var20.getZ() * 13 + (float)var13 + var8;
        this.model.flag.rotationX = (-0.0125F + 0.01F * MathHelper.cos(var21 * (float) Math.PI * 0.02F)) * (float) Math.PI;
        GlStateManager.enableRescaleNormal();
        Identifier var18 = this.getTexture(var1);
        if (var18 != null) {
            this.bindTexture(var18);
            GlStateManager.pushMatrix();
            GlStateManager.scalef(var15, -var15, -var15);
            this.model.render();
            GlStateManager.popMatrix();
        }

        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
    }

    private Identifier getTexture(BannerBlockEntity var1) {
        String var2 = var1.getTexture();
        if (var2.isEmpty()) {
            return null;
        }

        BannerRenderer__CachedTexture var3 = (BannerRenderer__CachedTexture)TEXTURE_CACHE.get(var2);
        if (var3 == null) {
            if (TEXTURE_CACHE.size() >= 256) {
                long var4 = System.currentTimeMillis();
                Iterator var6 = TEXTURE_CACHE.keySet().iterator();

                while (var6.hasNext()) {
                    String var7 = (String)var6.next();
                    BannerRenderer__CachedTexture var8 = (BannerRenderer__CachedTexture)TEXTURE_CACHE.get(var7);
                    if (var4 - var8.cachedTime > 60000L) {
                        Minecraft.getInstance().getTextureManager().close(var8.texture);
                        var6.remove();
                    }
                }

                if (TEXTURE_CACHE.size() >= 256) {
                    return null;
                }
            }

            List var9 = var1.getPatterns();
            List var5 = var1.getColors();
            ArrayList var10 = Lists.newArrayList();

            for (BannerBlockEntity__Pattern var12 : var9) {
                var10.add("textures/entity/banner/" + var12.getKey() + ".png");
            }

            var3 = new BannerRenderer__CachedTexture(null);
            var3.texture = new Identifier(var2);
            Minecraft.getInstance().getTextureManager().register(var3.texture, new LayeredColorMaskTexture(BASE_TEXTURE, var10, var5));
            TEXTURE_CACHE.put(var2, var3);
        }

        var3.cachedTime = System.currentTimeMillis();
        return var3.texture;
    }
}

