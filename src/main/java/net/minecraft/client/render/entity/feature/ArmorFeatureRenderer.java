package net.minecraft.client.render.entity.feature;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public abstract class ArmorFeatureRenderer implements FeatureRenderer {
    protected static final Identifier GLINT_TEXTURE = new Identifier("textures/misc/enchanted_item_glint.png");
    protected EntityModel secondLayer;
    protected EntityModel firstLayer;
    private final LivingEntityRenderer renderer;
    private float alpha = 1.0F;
    private float red = 1.0F;
    private float blue = 1.0F;
    private float green = 1.0F;
    private boolean ignoreGlint;
    private static final Map ARMOR_TEXTURE_CACHE = Maps.newHashMap();

    public ArmorFeatureRenderer(LivingEntityRenderer var1) {
        this.renderer = var1;
        this.init();
    }

    @Override
    public void render(LivingEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        this.renderFeature(var1, var2, var3, var4, var5, var6, var7, var8, 4);
        this.renderFeature(var1, var2, var3, var4, var5, var6, var7, var8, 3);
        this.renderFeature(var1, var2, var3, var4, var5, var6, var7, var8, 2);
        this.renderFeature(var1, var2, var3, var4, var5, var6, var7, var8, 1);
    }

    @Override
    public boolean combineTextures() {
        return false;
    }

    private void renderFeature(LivingEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9) {
        ItemStack var10 = this.getSlot(var1, var9);
        if (var10 != null && var10.getItem() instanceof ArmorItem) {
            ArmorItem var11 = (ArmorItem)var10.getItem();
            EntityModel var12 = this.getLayer(var9);
            var12.copy(this.renderer.getModel());
            var12.animateModel(var1, var2, var3, var4);
            this.setVisible(var12, var9);
            boolean var13 = this.usesSecondLayer(var9);
            this.renderer.bindTexture(this.getArmorTexture(var11, var13));
            switch (var11.method_4602()) {
                case LEATHER:
                    int var14 = var11.getColor(var10);
                    float var15 = (var14 >> 16 & 0xFF) / 255.0F;
                    float var16 = (var14 >> 8 & 0xFF) / 255.0F;
                    float var17 = (var14 & 0xFF) / 255.0F;
                    GlStateManager.color(this.red * var15, this.blue * var16, this.green * var17, this.alpha);
                    var12.render(var1, var2, var3, var5, var6, var7, var8);
                    this.renderer.bindTexture(this.getArmorTexture(var11, var13, "overlay"));
                case CHAIN:
                case IRON:
                case GOLD:
                case DIAMOND:
                    GlStateManager.color(this.red, this.blue, this.green, this.alpha);
                    var12.render(var1, var2, var3, var5, var6, var7, var8);
                default:
                    if (!this.ignoreGlint && var10.hasEnchantments()) {
                        this.renderGlint(var1, var12, var2, var3, var4, var5, var6, var7, var8);
                    }
            }
        }
    }

    public ItemStack getSlot(LivingEntity var1, int var2) {
        return var1.getArmorSlot(var2 - 1);
    }

    public EntityModel getLayer(int var1) {
        return this.usesSecondLayer(var1) ? this.secondLayer : this.firstLayer;
    }

    private boolean usesSecondLayer(int var1) {
        return var1 == 2;
    }

    private void renderGlint(LivingEntity var1, EntityModel var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9) {
        float var10 = var1.ticksAlive + var5;
        this.renderer.bindTexture(GLINT_TEXTURE);
        GlStateManager.enableBlend();
        GlStateManager.depthFunc(514);
        GlStateManager.depthMask(false);
        float var11 = 0.5F;
        GlStateManager.color(var11, var11, var11, 1.0F);

        for (int var12 = 0; var12 < 2; var12++) {
            GlStateManager.disableLighting();
            GlStateManager.blendFunc(768, 1);
            float var13 = 0.76F;
            GlStateManager.color(0.5F * var13, 0.25F * var13, 0.8F * var13, 1.0F);
            GlStateManager.matrixMode(5890);
            GlStateManager.loadIdentity();
            float var14 = 0.33333334F;
            GlStateManager.scale(var14, var14, var14);
            GlStateManager.rotate(30.0F - var12 * 60.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.translate(0.0F, var10 * (0.001F + var12 * 0.003F) * 20.0F, 0.0F);
            GlStateManager.matrixMode(5888);
            var2.render(var1, var3, var4, var6, var7, var8, var9);
        }

        GlStateManager.matrixMode(5890);
        GlStateManager.loadIdentity();
        GlStateManager.matrixMode(5888);
        GlStateManager.enableLighting();
        GlStateManager.depthMask(true);
        GlStateManager.depthFunc(515);
        GlStateManager.disableBlend();
    }

    private Identifier getArmorTexture(ArmorItem var1, boolean var2) {
        return this.getArmorTexture(var1, var2, null);
    }

    private Identifier getArmorTexture(ArmorItem var1, boolean var2, String var3) {
        String var4 = String.format(
            "textures/models/armor/%s_layer_%d%s.png", var1.method_4602().method_11266(), var2 ? 2 : 1, var3 == null ? "" : String.format("_%s", var3)
        );
        Identifier var5 = (Identifier)ARMOR_TEXTURE_CACHE.get(var4);
        if (var5 == null) {
            var5 = new Identifier(var4);
            ARMOR_TEXTURE_CACHE.put(var4, var5);
        }

        return var5;
    }

    protected abstract void init();

    protected abstract void setVisible(EntityModel bipedModel, int slot);
}

