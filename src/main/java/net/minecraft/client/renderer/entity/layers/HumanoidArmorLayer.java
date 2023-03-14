package net.minecraft.client.renderer.entity.layers;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.DyeableArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;

@Environment(EnvType.CLIENT)
public class HumanoidArmorLayer<T extends LivingEntity, M extends HumanoidModel<T>, A extends HumanoidModel<T>> extends RenderLayer<T, M> {
    private static final Map<String, ResourceLocation> ARMOR_LOCATION_CACHE = Maps.newHashMap();
    private final A innerModel;
    private final A outerModel;
    private final TextureAtlas armorTrimAtlas;

    public HumanoidArmorLayer(RenderLayerParent<T, M> renderer, A innerModel, A outerModel, ModelManager modelManager) {
        super(renderer);
        this.innerModel = innerModel;
        this.outerModel = outerModel;
        this.armorTrimAtlas = modelManager.getAtlas(Sheets.ARMOR_TRIMS_SHEET);
    }

    public void render(
        PoseStack matrixStack,
        MultiBufferSource buffer,
        int packedLight,
        T livingEntity,
        float limbSwing,
        float limbSwingAmount,
        float partialTicks,
        float ageInTicks,
        float netHeadYaw,
        float headPitch
    ) {
        this.renderArmorPiece(matrixStack, buffer, livingEntity, EquipmentSlot.CHEST, packedLight, this.getArmorModel(EquipmentSlot.CHEST));
        this.renderArmorPiece(matrixStack, buffer, livingEntity, EquipmentSlot.LEGS, packedLight, this.getArmorModel(EquipmentSlot.LEGS));
        this.renderArmorPiece(matrixStack, buffer, livingEntity, EquipmentSlot.FEET, packedLight, this.getArmorModel(EquipmentSlot.FEET));
        this.renderArmorPiece(matrixStack, buffer, livingEntity, EquipmentSlot.HEAD, packedLight, this.getArmorModel(EquipmentSlot.HEAD));
    }

    private void renderArmorPiece(PoseStack poseStack, MultiBufferSource buffer, T livingEntity, EquipmentSlot slot, int packedLight, A model) {
        ItemStack itemStack = livingEntity.getItemBySlot(slot);
        if (itemStack.getItem() instanceof ArmorItem armorItem) {
            if (armorItem.getEquipmentSlot() == slot) {
                this.getParentModel().copyPropertiesTo(model);
                this.setPartVisibility(model, slot);
                boolean bl = this.usesInnerModel(slot);
                boolean bl2 = itemStack.hasFoil();
                if (armorItem instanceof DyeableArmorItem) {
                    int i = ((DyeableArmorItem)armorItem).getColor(itemStack);
                    float f = (i >> 16 & 0xFF) / 255.0F;
                    float g = (i >> 8 & 0xFF) / 255.0F;
                    float h = (i & 0xFF) / 255.0F;
                    this.renderModel(poseStack, buffer, packedLight, armorItem, bl2, model, bl, f, g, h, null);
                    this.renderModel(poseStack, buffer, packedLight, armorItem, bl2, model, bl, 1.0F, 1.0F, 1.0F, "overlay");
                } else {
                    this.renderModel(poseStack, buffer, packedLight, armorItem, bl2, model, bl, 1.0F, 1.0F, 1.0F, null);
                }

                if (livingEntity.level.enabledFeatures().contains(FeatureFlags.UPDATE_1_20)) {
                    ArmorTrim.getTrim(livingEntity.level.registryAccess(), itemStack)
                        .ifPresent(trim -> this.renderTrim(armorItem.getMaterial(), poseStack, buffer, packedLight, trim, bl2, model, bl, 1.0F, 1.0F, 1.0F));
                }
            }
        }
    }

    protected void setPartVisibility(A model, EquipmentSlot slot) {
        model.setAllVisible(false);
        switch (slot) {
            case HEAD:
                model.head.visible = true;
                model.hat.visible = true;
                break;
            case CHEST:
                model.body.visible = true;
                model.rightArm.visible = true;
                model.leftArm.visible = true;
                break;
            case LEGS:
                model.body.visible = true;
                model.rightLeg.visible = true;
                model.leftLeg.visible = true;
                break;
            case FEET:
                model.rightLeg.visible = true;
                model.leftLeg.visible = true;
        }
    }

    private void renderModel(
        PoseStack poseStack,
        MultiBufferSource buffer,
        int packedLight,
        ArmorItem armorItem,
        boolean withGlint,
        A model,
        boolean layer2,
        float red,
        float green,
        float blue,
        @Nullable String armorSuffix
    ) {
        VertexConsumer vertexConsumer = ItemRenderer.getArmorFoilBuffer(
            buffer, RenderType.armorCutoutNoCull(this.getArmorLocation(armorItem, layer2, armorSuffix)), false, withGlint
        );
        model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, red, green, blue, 1.0F);
    }

    private void renderTrim(
        ArmorMaterial armorMaterial,
        PoseStack poseStack,
        MultiBufferSource buffer,
        int packedLight,
        ArmorTrim trim,
        boolean withGlint,
        A model,
        boolean innerTexture,
        float red,
        float green,
        float blue
    ) {
        TextureAtlasSprite textureAtlasSprite = this.armorTrimAtlas
            .getSprite(innerTexture ? trim.innerTexture(armorMaterial) : trim.outerTexture(armorMaterial));
        VertexConsumer vertexConsumer = textureAtlasSprite.wrap(ItemRenderer.getFoilBufferDirect(buffer, Sheets.armorTrimsSheet(), true, withGlint));
        model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, red, green, blue, 1.0F);
    }

    private A getArmorModel(EquipmentSlot slot) {
        return this.usesInnerModel(slot) ? this.innerModel : this.outerModel;
    }

    private boolean usesInnerModel(EquipmentSlot slot) {
        return slot == EquipmentSlot.LEGS;
    }

    private ResourceLocation getArmorLocation(ArmorItem armorItem, boolean layer2, @Nullable String suffix) {
        String string = "textures/models/armor/"
            + armorItem.getMaterial().getName()
            + "_layer_"
            + (layer2 ? 2 : 1)
            + (suffix == null ? "" : "_" + suffix)
            + ".png";
        return ARMOR_LOCATION_CACHE.computeIfAbsent(string, ResourceLocation::new);
    }
}

