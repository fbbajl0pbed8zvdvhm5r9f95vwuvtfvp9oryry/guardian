package net.minecraft.client.render.entity.layer;

import com.google.common.collect.Maps;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.DyeableArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public abstract class AbstractArmorLayer<T extends Model> implements EntityRenderLayer<LivingEntity> {
    protected static final Identifier ENCHANTMENT_GLINT_TEXTURE = new Identifier("textures/misc/enchanted_item_glint.png");
    protected T innerModel;
    protected T outerModel;
    private final LivingEntityRenderer<?> parent;
    private float alpha = 1.0F;
    private float red = 1.0F;
    private float green = 1.0F;
    private float blue = 1.0F;
    private boolean hasColor;
    private static final Map<String, Identifier> TEXTURE_CACHE = Maps.newHashMap();

    public AbstractArmorLayer(LivingEntityRenderer<?> livingEntityRenderer) {
        this.parent = livingEntityRenderer;
        this.hideAll();
    }

    @Override
    public void render(LivingEntity livingEntity, float f, float g, float h, float i, float j, float k, float l) {
        this.renderArmor(livingEntity, f, g, h, i, j, k, l, EquipmentSlot.CHEST);
        this.renderArmor(livingEntity, f, g, h, i, j, k, l, EquipmentSlot.LEGS);
        this.renderArmor(livingEntity, f, g, h, i, j, k, l, EquipmentSlot.FEET);
        this.renderArmor(livingEntity, f, g, h, i, j, k, l, EquipmentSlot.HEAD);
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }

    private void renderArmor(LivingEntity livingEntity, float f, float g, float h, float i, float j, float k, float l, EquipmentSlot equipmentSlot) {
        ItemStack itemStack = livingEntity.getEquipment(equipmentSlot);
        if (itemStack.getItem() instanceof ArmorItem) {
            ArmorItem armorItem = (ArmorItem)itemStack.getItem();
            if (armorItem.getSlot() == equipmentSlot) {
                T model = this.getModel(equipmentSlot);
                model.copyPropertiesFrom(this.parent.getModel());
                model.prepare(livingEntity, f, g, h);
                this.setVisible(model, equipmentSlot);
                boolean bl = this.usesInnerModel(equipmentSlot);
                this.parent.bindTexture(this.getArmorTexture(armorItem, bl));
                if (armorItem instanceof DyeableArmorItem) {
                    int m = ((DyeableArmorItem)armorItem).getColor(itemStack);
                    float n = (m >> 16 & 0xFF) / 255.0F;
                    float o = (m >> 8 & 0xFF) / 255.0F;
                    float p = (m & 0xFF) / 255.0F;
                    GlStateManager.m_64365553(this.red * n, this.green * o, this.blue * p, this.alpha);
                    model.render(livingEntity, f, g, i, j, k, l);
                    this.parent.bindTexture(this.getArmorTexture(armorItem, bl, "overlay"));
                }

                GlStateManager.m_64365553(this.red, this.green, this.blue, this.alpha);
                model.render(livingEntity, f, g, i, j, k, l);
                if (!this.hasColor && itemStack.hasEnchantments()) {
                    renderEnchantmentGlint(this.parent, livingEntity, model, f, g, h, i, j, k, l);
                }
            }
        }
    }

    public T getModel(EquipmentSlot equipmentSlot) {
        return this.usesInnerModel(equipmentSlot) ? this.innerModel : this.outerModel;
    }

    private boolean usesInnerModel(EquipmentSlot equipmentSlot) {
        return equipmentSlot == EquipmentSlot.LEGS;
    }

    public static void renderEnchantmentGlint(
        LivingEntityRenderer<?> livingEntityRenderer, LivingEntity livingEntity, Model model, float f, float g, float h, float i, float j, float k, float l
    ) {
        float m = livingEntity.ticks + h;
        livingEntityRenderer.bindTexture(ENCHANTMENT_GLINT_TEXTURE);
        Minecraft.getInstance().gameRenderer.resetFogColor(true);
        GlStateManager.enableBlend();
        GlStateManager.depthFunc(514);
        GlStateManager.depthMask(false);
        float n = 0.5F;
        GlStateManager.m_64365553(0.5F, 0.5F, 0.5F, 1.0F);

        for (int o = 0; o < 2; o++) {
            GlStateManager.disableLighting();
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_COLOR, GlStateManager.DestFactor.ONE);
            float p = 0.76F;
            GlStateManager.m_64365553(0.38F, 0.19F, 0.608F, 1.0F);
            GlStateManager.m_76931806(5890);
            GlStateManager.m_89802155();
            float q = 0.33333334F;
            GlStateManager.m_77345436(0.33333334F, 0.33333334F, 0.33333334F);
            GlStateManager.m_51248307(30.0F - o * 60.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.m_36201038(0.0F, m * (0.001F + o * 0.003F) * 20.0F, 0.0F);
            GlStateManager.m_76931806(5888);
            model.render(livingEntity, f, g, i, j, k, l);
            GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        }

        GlStateManager.m_76931806(5890);
        GlStateManager.m_89802155();
        GlStateManager.m_76931806(5888);
        GlStateManager.enableLighting();
        GlStateManager.depthMask(true);
        GlStateManager.depthFunc(515);
        GlStateManager.disableBlend();
        Minecraft.getInstance().gameRenderer.resetFogColor(false);
    }

    private Identifier getArmorTexture(ArmorItem armorItem, boolean bl) {
        return this.getArmorTexture(armorItem, bl, null);
    }

    private Identifier getArmorTexture(ArmorItem armorItem, boolean bl, @Nullable String string) {
        String string2 = "textures/models/armor/" + armorItem.getTier().getName() + "_layer_" + (bl ? 2 : 1) + (string == null ? "" : "_" + string) + ".png";
        return TEXTURE_CACHE.computeIfAbsent(string2, Identifier::new);
    }

    protected abstract void hideAll();

    protected abstract void setVisible(T model, EquipmentSlot equipmentSlot);
}

