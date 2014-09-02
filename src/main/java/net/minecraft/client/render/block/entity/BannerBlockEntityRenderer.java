package net.minecraft.client.render.block.entity;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2472;
import net.minecraft.block.BannerPattern;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.model.BannerBlockEntityModel;
import net.minecraft.client.texture.ColorMaskTexture;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class BannerBlockEntityRenderer extends BlockEntityRenderer {
    private static final Map textures = Maps.newHashMap();
    private static final Identifier BASE_TEXTURE = new Identifier("textures/entity/banner_base.png");
    private BannerBlockEntityModel model = new BannerBlockEntityModel();

    public void render(BannerBlockEntity var1, double var2, double var4, double var6, float var8, int var9) {
        boolean var10 = var1.getEntityWorld() != null;
        boolean var11 = !var10 || var1.getBlock() == Blocks.STANDING_BANNER;
        int var12 = var10 ? var1.getDataValue() : 0;
        long var13 = var10 ? var1.getEntityWorld().getLastUpdateTime() : 0L;
        GlStateManager.pushMatrix();
        float var15 = 0.6666667F;
        if (var11) {
            GlStateManager.translate((float)var2 + 0.5F, (float)var4 + 0.75F * var15, (float)var6 + 0.5F);
            float var16 = var12 * 360 / 16.0F;
            GlStateManager.rotate(-var16, 0.0F, 1.0F, 0.0F);
            this.model.pillar.visible = true;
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

            GlStateManager.translate((float)var2 + 0.5F, (float)var4 - 0.25F * var15, (float)var6 + 0.5F);
            GlStateManager.rotate(-var17, 0.0F, 1.0F, 0.0F);
            GlStateManager.translate(0.0F, -0.3125F, -0.4375F);
            this.model.pillar.visible = false;
        }

        BlockPos var20 = var1.getPos();
        float var21 = var20.getX() * 7 + var20.getY() * 9 + var20.getZ() * 13 + (float)var13 + var8;
        this.model.banner.posX = (-0.0125F + 0.01F * MathHelper.cos(var21 * (float) Math.PI * 0.02F)) * (float) Math.PI;
        GlStateManager.enableRescaleNormal();
        Identifier var18 = this.getTexture(var1);
        if (var18 != null) {
            this.bindTexture(var18);
            GlStateManager.pushMatrix();
            GlStateManager.scale(var15, -var15, -var15);
            this.model.render();
            GlStateManager.popMatrix();
        }

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
    }

    private Identifier getTexture(BannerBlockEntity var1) {
        String var2 = var1.getTextureIdentifier();
        if (var2.isEmpty()) {
            return null;
        }

        class_2472 var3 = (class_2472)textures.get(var2);
        if (var3 == null) {
            if (textures.size() >= 256) {
                long var4 = System.currentTimeMillis();
                Iterator var6 = textures.keySet().iterator();

                while (var6.hasNext()) {
                    String var7 = (String)var6.next();
                    class_2472 var8 = (class_2472)textures.get(var7);
                    if (var4 - var8.field_11012 > 60000L) {
                        MinecraftClient.getInstance().getTextureManager().close(var8.field_11013);
                        var6.remove();
                    }
                }

                if (textures.size() >= 256) {
                    return null;
                }
            }

            List var9 = var1.getPatterns();
            List var5 = var1.getColors();
            ArrayList var10 = Lists.newArrayList();

            for (BannerPattern var12 : var9) {
                var10.add("textures/entity/banner/" + var12.getName() + ".png");
            }

            var3 = new class_2472(null);
            var3.field_11013 = new Identifier(var2);
            MinecraftClient.getInstance().getTextureManager().loadTexture(var3.field_11013, new ColorMaskTexture(BASE_TEXTURE, var10, var5));
            textures.put(var2, var3);
        }

        var3.field_11012 = System.currentTimeMillis();
        return var3.field_11013;
    }
}

