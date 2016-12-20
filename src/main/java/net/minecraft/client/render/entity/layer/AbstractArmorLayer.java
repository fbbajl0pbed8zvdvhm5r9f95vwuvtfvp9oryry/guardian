package net.minecraft.client.render.entity.layer;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ArmorItem;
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
                switch (armorItem.getTier()) {
                    case CLOTH:
                        int m = armorItem.getColor(itemStack);
                        float n = (m >> 16 & 0xFF) / 255.0F;
                        float o = (m >> 8 & 0xFF) / 255.0F;
                        float p = (m & 0xFF) / 255.0F;
                        GlStateManager.color4f(this.red * n, this.green * o, this.blue * p, this.alpha);
                        model.render(livingEntity, f, g, i, j, k, l);
                        this.parent.bindTexture(this.getArmorTexture(armorItem, bl, "overlay"));
                    case CHAIN:
                    case IRON:
                    case GOLD:
                    case DIAMOND:
                        GlStateManager.color4f(this.red, this.green, this.blue, this.alpha);
                        model.render(livingEntity, f, g, i, j, k, l);
                    default:
                        if (!this.hasColor && itemStack.hasEnchantments()) {
                            renderEnchantmentGlint(this.parent, livingEntity, model, f, g, h, i, j, k, l);
                        }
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
        GlStateManager.color4f(0.5F, 0.5F, 0.5F, 1.0F);

        for (int o = 0; o < 2; o++) {
            GlStateManager.disableLighting();
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_COLOR, GlStateManager.DestFactor.ONE);
            float p = 0.76F;
            GlStateManager.color4f(0.38F, 0.19F, 0.608F, 1.0F);
            GlStateManager.matrixMode(5890);
            GlStateManager.loadIdentity();
            float q = 0.33333334F;
            GlStateManager.scalef(0.33333334F, 0.33333334F, 0.33333334F);
            GlStateManager.rotatef(30.0F - o * 60.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.translatef(0.0F, m * (0.001F + o * 0.003F) * 20.0F, 0.0F);
            GlStateManager.matrixMode(5888);
            model.render(livingEntity, f, g, i, j, k, l);
            GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        }

        GlStateManager.matrixMode(5890);
        GlStateManager.loadIdentity();
        GlStateManager.matrixMode(5888);
        GlStateManager.enableLighting();
        GlStateManager.depthMask(true);
        GlStateManager.depthFunc(515);
        GlStateManager.disableBlend();
        Minecraft.getInstance().gameRenderer.resetFogColor(false);
    }

    private Identifier getArmorTexture(ArmorItem armorItem, boolean bl) {
        return this.getArmorTexture(armorItem, bl, null);
    }

    private Identifier getArmorTexture(ArmorItem armorItem, boolean bl, String string) {
        String string2 = String.format(
            "textures/models/armor/%s_layer_%d%s.png", armorItem.getTier().getKey(), bl ? 2 : 1, string == null ? "" : String.format("_%s", string)
        );
        Identifier identifier = TEXTURE_CACHE.get(string2);
        if (identifier == null) {
            identifier = new Identifier(string2);
            TEXTURE_CACHE.put(string2, identifier);
        }

        return identifier;
    }

    protected abstract void hideAll();

    protected abstract void setVisible(T model, EquipmentSlot equipmentSlot);
}

