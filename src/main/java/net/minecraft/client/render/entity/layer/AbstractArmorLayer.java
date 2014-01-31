package net.minecraft.client.render.entity.layer;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class AbstractArmorLayer implements EntityRenderLayer {
    protected static final Identifier ENCHANTMENT_GLINT_TEXTURE = new Identifier("textures/misc/enchanted_item_glint.png");
    protected Model innerModel;
    protected Model outerModel;
    private final LivingEntityRenderer parent;
    private float alpha = 1.0F;
    private float red = 1.0F;
    private float green = 1.0F;
    private float blue = 1.0F;
    private boolean hasColor;
    private static final Map TEXTURE_CACHE = Maps.newHashMap();

    public AbstractArmorLayer(LivingEntityRenderer var1) {
        this.parent = var1;
        this.hideAll();
    }

    @Override
    public void render(LivingEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        this.renderArmor(var1, var2, var3, var4, var5, var6, var7, var8, 4);
        this.renderArmor(var1, var2, var3, var4, var5, var6, var7, var8, 3);
        this.renderArmor(var1, var2, var3, var4, var5, var6, var7, var8, 2);
        this.renderArmor(var1, var2, var3, var4, var5, var6, var7, var8, 1);
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }

    public void clearColor() {
        this.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        this.hasColor = false;
    }

    public void setColor(float var1, float var2, float var3, float var4) {
        this.hasColor = true;
        this.alpha = var4;
        this.red = var1;
        this.green = var2;
        this.blue = var3;
    }

    private void renderArmor(LivingEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, int var9) {
        ItemStack var10 = this.getArmor(var1, var9);
        if (var10 != null && var10.getItem() instanceof ArmorItem) {
            if (this.hasColor) {
                LivingEntityRenderer.m_57727841();
            }

            ArmorItem var11 = (ArmorItem)var10.getItem();
            Model var12 = this.getModel(var9);
            var12.copyPropertiesFrom(this.parent.getModel());
            var12.prepare(var1, var2, var3, var4);
            this.setVisible(var12, var9);
            boolean var13 = this.usesInnerModel(var9);
            this.parent.bindTexture(this.getArmorTexture(var11, var13));
            switch (var11.getTier()) {
                case CLOTH:
                    int var14 = var11.getColor(var10);
                    float var15 = (var14 >> 16 & 0xFF) / 255.0F;
                    float var16 = (var14 >> 8 & 0xFF) / 255.0F;
                    float var17 = (var14 & 0xFF) / 255.0F;
                    GL11.glColor4f(this.red * var15, this.green * var16, this.blue * var17, this.alpha);
                    var12.render(var1, var2, var3, var5, var6, var7, var8);
                    this.parent.bindTexture(this.getArmorTexture(var11, var13, "overlay"));
                case CHAIN:
                case IRON:
                case GOLD:
                case DIAMOND:
                    GL11.glColor4f(this.red, this.green, this.blue, this.alpha);
                    var12.render(var1, var2, var3, var5, var6, var7, var8);
                default:
                    if (!this.hasColor && var10.hasEnchantments()) {
                        this.renderEnchantmentGlint(var1, var12, var2, var3, var4, var5, var6, var7, var8);
                    }

                    if (this.hasColor) {
                        LivingEntityRenderer.m_62732139();
                    }
            }
        }
    }

    public ItemStack getArmor(LivingEntity var1, int var2) {
        return var1.getArmor(var2 - 1);
    }

    public Model getModel(int var1) {
        return this.usesInnerModel(var1) ? this.innerModel : this.outerModel;
    }

    private boolean usesInnerModel(int var1) {
        return var1 == 2;
    }

    private void renderEnchantmentGlint(LivingEntity var1, Model var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9) {
        float var10 = var1.ticks + var5;
        this.parent.bindTexture(ENCHANTMENT_GLINT_TEXTURE);
        GL11.glEnable(3042);
        GL11.glDepthFunc(514);
        GL11.glDepthMask(false);
        float var11 = 0.5F;
        GL11.glColor4f(var11, var11, var11, 1.0F);

        for (int var12 = 0; var12 < 2; var12++) {
            GL11.glDisable(2896);
            GL11.glBlendFunc(768, 1);
            float var13 = 0.76F;
            GL11.glColor4f(0.5F * var13, 0.25F * var13, 0.8F * var13, 1.0F);
            GL11.glMatrixMode(5890);
            GL11.glLoadIdentity();
            float var14 = 0.33333334F;
            GL11.glScalef(var14, var14, var14);
            GL11.glRotatef(30.0F - var12 * 60.0F, 0.0F, 0.0F, 1.0F);
            GL11.glTranslatef(0.0F, var10 * (0.001F + var12 * 0.003F) * 20.0F, 0.0F);
            GL11.glMatrixMode(5888);
            var2.render(var1, var3, var4, var6, var7, var8, var9);
        }

        GL11.glMatrixMode(5890);
        GL11.glLoadIdentity();
        GL11.glMatrixMode(5888);
        GL11.glEnable(2896);
        GL11.glDepthMask(true);
        GL11.glDepthFunc(515);
        GL11.glDisable(3042);
    }

    private Identifier getArmorTexture(ArmorItem var1, boolean var2) {
        return this.getArmorTexture(var1, var2, null);
    }

    private Identifier getArmorTexture(ArmorItem var1, boolean var2, String var3) {
        String var4 = String.format(
            "textures/models/armor/%s_layer_%d%s.png", var1.getTier().getKey(), var2 ? 2 : 1, var3 == null ? "" : String.format("_%s", var3)
        );
        Identifier var5 = (Identifier)TEXTURE_CACHE.get(var4);
        if (var5 == null) {
            var5 = new Identifier(var4);
            TEXTURE_CACHE.put(var4, var5);
        }

        return var5;
    }

    protected abstract void hideAll();

    protected abstract void setVisible(Model model, int i);
}

