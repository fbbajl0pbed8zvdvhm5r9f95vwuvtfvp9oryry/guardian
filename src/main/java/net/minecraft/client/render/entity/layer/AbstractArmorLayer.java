package net.minecraft.client.render.entity.layer;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.Map;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.DyeableArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public abstract class AbstractArmorLayer<T extends LivingEntity, M extends HumanoidModel<T>, A extends HumanoidModel<T>> extends EntityRenderLayer<T, M> {
    protected static final Identifier ENCHANTMENT_GLINT_TEXTURE = new Identifier("textures/misc/enchanted_item_glint.png");
    protected final A innerModel;
    protected final A outerModel;
    private float alpha = 1.0F;
    private float red = 1.0F;
    private float green = 1.0F;
    private float blue = 1.0F;
    private boolean hasColor;
    private static final Map<String, Identifier> TEXTURE_CACHE = Maps.newHashMap();

    protected AbstractArmorLayer(EntityRenderLayerParent<T, M> entityRenderLayerParent, A humanoidModel, A humanoidModel2) {
        super(entityRenderLayerParent);
        this.innerModel = humanoidModel;
        this.outerModel = humanoidModel2;
    }

    public void render(T livingEntity, float f, float g, float h, float i, float j, float k, float l) {
        this.renderArmor(livingEntity, f, g, h, i, j, k, l, EquipmentSlot.CHEST);
        this.renderArmor(livingEntity, f, g, h, i, j, k, l, EquipmentSlot.LEGS);
        this.renderArmor(livingEntity, f, g, h, i, j, k, l, EquipmentSlot.FEET);
        this.renderArmor(livingEntity, f, g, h, i, j, k, l, EquipmentSlot.HEAD);
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }

    private void renderArmor(T livingEntity, float f, float g, float h, float i, float j, float k, float l, EquipmentSlot equipmentSlot) {
        ItemStack itemStack = livingEntity.getEquipment(equipmentSlot);
        if (itemStack.getItem() instanceof ArmorItem) {
            ArmorItem armorItem = (ArmorItem)itemStack.getItem();
            if (armorItem.getSlot() == equipmentSlot) {
                A humanoidModel = this.getModel(equipmentSlot);
                this.getModel().m_4827963(humanoidModel);
                humanoidModel.prepare(livingEntity, f, g, h);
                this.setVisible(humanoidModel, equipmentSlot);
                boolean bl = this.usesInnerModel(equipmentSlot);
                this.bindTexture(this.getArmorTexture(armorItem, bl));
                if (armorItem instanceof DyeableArmorItem) {
                    int m = ((DyeableArmorItem)armorItem).getColor(itemStack);
                    float n = (m >> 16 & 0xFF) / 255.0F;
                    float o = (m >> 8 & 0xFF) / 255.0F;
                    float p = (m & 0xFF) / 255.0F;
                    GlStateManager.color4f(this.red * n, this.green * o, this.blue * p, this.alpha);
                    humanoidModel.render(livingEntity, f, g, i, j, k, l);
                    this.bindTexture(this.getArmorTexture(armorItem, bl, "overlay"));
                }

                GlStateManager.color4f(this.red, this.green, this.blue, this.alpha);
                humanoidModel.render(livingEntity, f, g, i, j, k, l);
                if (!this.hasColor && itemStack.hasEnchantments()) {
                    renderEnchantmentGlint(this::bindTexture, livingEntity, humanoidModel, f, g, h, i, j, k, l);
                }
            }
        }
    }

    public A getModel(EquipmentSlot equipmentSlot) {
        return this.usesInnerModel(equipmentSlot) ? this.innerModel : this.outerModel;
    }

    private boolean usesInnerModel(EquipmentSlot equipmentSlot) {
        return equipmentSlot == EquipmentSlot.LEGS;
    }

    public static <T extends Entity> void renderEnchantmentGlint(
        Consumer<Identifier> consumer, T entity, Model<T> model, float f, float g, float h, float i, float j, float k, float l
    ) {
        float m = entity.ticks + h;
        consumer.accept(ENCHANTMENT_GLINT_TEXTURE);
        GameRenderer gameRenderer = Minecraft.getInstance().gameRenderer;
        gameRenderer.resetFogColor(true);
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
            model.render(entity, f, g, i, j, k, l);
            GlStateManager.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        }

        GlStateManager.matrixMode(5890);
        GlStateManager.loadIdentity();
        GlStateManager.matrixMode(5888);
        GlStateManager.enableLighting();
        GlStateManager.depthMask(true);
        GlStateManager.depthFunc(515);
        GlStateManager.disableBlend();
        gameRenderer.resetFogColor(false);
    }

    private Identifier getArmorTexture(ArmorItem armorItem, boolean bl) {
        return this.getArmorTexture(armorItem, bl, null);
    }

    private Identifier getArmorTexture(ArmorItem armorItem, boolean bl, @Nullable String string) {
        String string2 = "textures/models/armor/" + armorItem.getTier().getName() + "_layer_" + (bl ? 2 : 1) + (string == null ? "" : "_" + string) + ".png";
        return TEXTURE_CACHE.computeIfAbsent(string2, Identifier::new);
    }

    protected abstract void setVisible(A humanoidModel, EquipmentSlot equipmentSlot);

    protected abstract void m_6350176(A humanoidModel);
}

