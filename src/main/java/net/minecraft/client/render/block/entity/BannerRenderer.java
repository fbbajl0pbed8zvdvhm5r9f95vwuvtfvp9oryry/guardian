package net.minecraft.client.render.block.entity;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.model.block.entity.BannerModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.LayeredColorMaskTexture;
import net.minecraft.item.DyeColor;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class BannerRenderer extends BlockEntityRenderer<BannerBlockEntity> {
    private static final Map<String, BannerRenderer.CachedTexture> TEXTURE_CACHE = Maps.newHashMap();
    private static final Identifier BASE_TEXTURE = new Identifier("textures/entity/banner_base.png");
    private BannerModel model = new BannerModel();

    public void render(BannerBlockEntity bannerBlockEntity, double d, double e, double f, float g, int i) {
        boolean bl = bannerBlockEntity.getWorld() != null;
        boolean bl2 = !bl || bannerBlockEntity.getBlock() == Blocks.STANDING_BANNER;
        int j = bl ? bannerBlockEntity.getBlockMetadata() : 0;
        long l = bl ? bannerBlockEntity.getWorld().getTime() : 0L;
        GlStateManager.pushMatrix();
        float h = 0.6666667F;
        if (bl2) {
            GlStateManager.translatef((float)d + 0.5F, (float)e + 0.75F * h, (float)f + 0.5F);
            float k = j * 360 / 16.0F;
            GlStateManager.rotatef(-k, 0.0F, 1.0F, 0.0F);
            this.model.pole.visible = true;
        } else {
            int m = j;
            float n = 0.0F;
            if (m == 2) {
                n = 180.0F;
            }

            if (m == 4) {
                n = 90.0F;
            }

            if (m == 5) {
                n = -90.0F;
            }

            GlStateManager.translatef((float)d + 0.5F, (float)e - 0.25F * h, (float)f + 0.5F);
            GlStateManager.rotatef(-n, 0.0F, 1.0F, 0.0F);
            GlStateManager.translatef(0.0F, -0.3125F, -0.4375F);
            this.model.pole.visible = false;
        }

        BlockPos blockPos = bannerBlockEntity.getPos();
        float o = blockPos.getX() * 7 + blockPos.getY() * 9 + blockPos.getZ() * 13 + (float)l + g;
        this.model.flag.rotationX = (-0.0125F + 0.01F * MathHelper.cos(o * (float) Math.PI * 0.02F)) * (float) Math.PI;
        GlStateManager.enableRescaleNormal();
        Identifier identifier = this.getTexture(bannerBlockEntity);
        if (identifier != null) {
            this.bindTexture(identifier);
            GlStateManager.pushMatrix();
            GlStateManager.scalef(h, -h, -h);
            this.model.render();
            GlStateManager.popMatrix();
        }

        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
    }

    private Identifier getTexture(BannerBlockEntity bannerBlockEntity) {
        String string = bannerBlockEntity.getTexture();
        if (string.isEmpty()) {
            return null;
        }

        BannerRenderer.CachedTexture cachedTexture = TEXTURE_CACHE.get(string);
        if (cachedTexture == null) {
            if (TEXTURE_CACHE.size() >= 256) {
                long l = System.currentTimeMillis();
                Iterator<String> iterator = TEXTURE_CACHE.keySet().iterator();

                while (iterator.hasNext()) {
                    String string2 = iterator.next();
                    BannerRenderer.CachedTexture cachedTexture2 = TEXTURE_CACHE.get(string2);
                    if (l - cachedTexture2.cachedTime > 60000L) {
                        Minecraft.getInstance().getTextureManager().close(cachedTexture2.texture);
                        iterator.remove();
                    }
                }

                if (TEXTURE_CACHE.size() >= 256) {
                    return null;
                }
            }

            List<BannerBlockEntity.Pattern> list = bannerBlockEntity.getPatterns();
            List<DyeColor> list2 = bannerBlockEntity.getColors();
            List<String> list3 = Lists.newArrayList();

            for (BannerBlockEntity.Pattern pattern : list) {
                list3.add("textures/entity/banner/" + pattern.getKey() + ".png");
            }

            cachedTexture = new BannerRenderer.CachedTexture();
            cachedTexture.texture = new Identifier(string);
            Minecraft.getInstance().getTextureManager().register(cachedTexture.texture, new LayeredColorMaskTexture(BASE_TEXTURE, list3, list2));
            TEXTURE_CACHE.put(string, cachedTexture);
        }

        cachedTexture.cachedTime = System.currentTimeMillis();
        return cachedTexture.texture;
    }

    @Environment(EnvType.CLIENT)
    static class CachedTexture {
        public long cachedTime;
        public Identifier texture;

        private CachedTexture() {
        }
    }
}

