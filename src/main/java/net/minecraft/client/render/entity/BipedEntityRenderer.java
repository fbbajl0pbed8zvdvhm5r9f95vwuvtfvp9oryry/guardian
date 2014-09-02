package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.feature.HeadFeatureRenderer;
import net.minecraft.client.render.entity.feature.HeldItemRenderer;
import net.minecraft.client.render.entity.model.BiPedModel;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class BipedEntityRenderer extends MobEntityRenderer {
    private static final Identifier STEVE_TEXTURE = new Identifier("textures/entity/steve.png");
    protected BiPedModel bipedModel;
    protected float field_2122;

    public BipedEntityRenderer(EntityRenderDispatcher var1, BiPedModel var2, float var3) {
        this(var1, var2, var3, 1.0F);
        this.addFeature(new HeldItemRenderer(this));
    }

    public BipedEntityRenderer(EntityRenderDispatcher var1, BiPedModel var2, float var3, float var4) {
        super(var1, var2, var3);
        this.bipedModel = var2;
        this.field_2122 = var4;
        this.addFeature(new HeadFeatureRenderer(var2.head));
    }

    protected Identifier getTexture(MobEntity var1) {
        return STEVE_TEXTURE;
    }

    @Override
    public void translate() {
        GlStateManager.translate(0.0F, 0.1875F, 0.0F);
    }
}

