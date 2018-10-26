package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.ArmorLayer;
import net.minecraft.client.render.entity.layer.ElytraLayer;
import net.minecraft.client.render.entity.layer.ItemInHandLayer;
import net.minecraft.client.render.entity.layer.WornSkullLayer;
import net.minecraft.client.render.model.entity.ArmorStandArmorModel;
import net.minecraft.client.render.model.entity.ArmorStandModel;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.ArmorStandEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class ArmorStandRenderer extends LivingEntityRenderer<ArmorStandEntity> {
    public static final Identifier TEXTURE = new Identifier("textures/entity/armorstand/wood.png");

    public ArmorStandRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new ArmorStandModel(), 0.0F);
        ArmorLayer armorLayer = new ArmorLayer(this) {
            @Override
            protected void hideAll() {
                this.innerModel = new ArmorStandArmorModel(0.5F);
                this.outerModel = new ArmorStandArmorModel(1.0F);
            }
        };
        this.addLayer(armorLayer);
        this.addLayer(new ItemInHandLayer(this));
        this.addLayer(new ElytraLayer(this));
        this.addLayer(new WornSkullLayer(this.getModel().head));
    }

    protected Identifier getTextureLocation(ArmorStandEntity armorStandEntity) {
        return TEXTURE;
    }

    public ArmorStandModel getModel() {
        return (ArmorStandModel)super.getModel();
    }

    protected void applyRotation(ArmorStandEntity armorStandEntity, float f, float g, float h) {
        GlStateManager.m_51248307(180.0F - g, 0.0F, 1.0F, 0.0F);
        float i = (float)(armorStandEntity.world.getTime() - armorStandEntity.lastDamageTime) + h;
        if (i < 5.0F) {
            GlStateManager.m_51248307(MathHelper.sin(i / 1.5F * (float) Math.PI) * 3.0F, 0.0F, 1.0F, 0.0F);
        }
    }

    protected boolean shouldRenderNameTag(ArmorStandEntity armorStandEntity) {
        return armorStandEntity.isCustomNameVisible();
    }

    public void render(ArmorStandEntity armorStandEntity, double d, double e, double f, float g, float h) {
        if (armorStandEntity.isMarker()) {
            this.solidRender = true;
        }

        super.render(armorStandEntity, d, e, f, g, h);
        if (armorStandEntity.isMarker()) {
            this.solidRender = false;
        }
    }
}

