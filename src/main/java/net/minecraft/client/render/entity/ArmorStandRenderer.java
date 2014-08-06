package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.ItemInHandLayer;
import net.minecraft.client.render.entity.layer.WornSkullLayer;
import net.minecraft.client.render.model.entity.ArmorStandModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.ArmorStandEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class ArmorStandRenderer extends LivingEntityRenderer {
    public static final Identifier TEXTURE = new Identifier("textures/entity/armorstand/wood.png");

    public ArmorStandRenderer(EntityRenderDispatcher var1) {
        super(var1, new ArmorStandModel(), 0.0F);
        ArmorStandRenderer__75219132 var2 = new ArmorStandRenderer__75219132(this, this);
        this.addLayer(var2);
        this.addLayer(new ItemInHandLayer(this));
        this.addLayer(new WornSkullLayer(this.getModel().head));
    }

    protected Identifier getTextureLocation(ArmorStandEntity var1) {
        return TEXTURE;
    }

    public ArmorStandModel getModel() {
        return (ArmorStandModel)super.getModel();
    }

    protected void applyRotation(ArmorStandEntity var1, float var2, float var3, float var4) {
        GlStateManager.rotatef(180.0F - var3, 0.0F, 1.0F, 0.0F);
    }

    protected boolean shouldRenderNameTag(ArmorStandEntity var1) {
        return var1.isCustomNameVisible();
    }
}

