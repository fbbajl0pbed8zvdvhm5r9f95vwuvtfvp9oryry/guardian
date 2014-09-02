package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4812;
import net.minecraft.client.render.entity.feature.HeadFeatureRenderer;
import net.minecraft.client.render.entity.feature.HeldItemRenderer;
import net.minecraft.client.render.entity.model.ArmorStandEntityModel;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class ArmorStandEntityRenderer extends LivingEntityRenderer {
    public static final Identifier TEXTURE = new Identifier("textures/entity/armorstand/wood.png");

    public ArmorStandEntityRenderer(EntityRenderDispatcher var1) {
        super(var1, new ArmorStandEntityModel(), 0.0F);
        class_4812 var2 = new class_4812(this, this);
        this.addFeature(var2);
        this.addFeature(new HeldItemRenderer(this));
        this.addFeature(new HeadFeatureRenderer(this.getModel().head));
    }

    protected Identifier getTexture(ArmorStandEntity var1) {
        return TEXTURE;
    }

    public ArmorStandEntityModel getModel() {
        return (ArmorStandEntityModel)super.getModel();
    }

    protected void method_5777(ArmorStandEntity var1, float var2, float var3, float var4) {
        GlStateManager.rotate(180.0F - var3, 0.0F, 1.0F, 0.0F);
    }

    protected boolean hasLabel(ArmorStandEntity var1) {
        return var1.isCustomNameVisible();
    }
}

