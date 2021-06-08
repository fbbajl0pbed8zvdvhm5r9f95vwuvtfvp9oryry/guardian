package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.ColorableHierarchicalModel;
import net.minecraft.client.model.TropicalFishModelA;
import net.minecraft.client.model.TropicalFishModelB;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.TropicalFishPatternLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.TropicalFish;

@Environment(EnvType.CLIENT)
public class TropicalFishRenderer extends MobRenderer<TropicalFish, ColorableHierarchicalModel<TropicalFish>> {
    /**
     * Breaking recompile intentionally since modelA/B incorrectly mapped.
     */
    private final ColorableHierarchicalModel<TropicalFish> modelA = this.getModel();
    /**
     * Breaking recompile intentionally since modelA/B incorrectly mapped.
     */
    private final ColorableHierarchicalModel<TropicalFish> modelB;

    public TropicalFishRenderer(EntityRendererProvider.Context context) {
        super(context, new TropicalFishModelA<>(context.bakeLayer(ModelLayers.TROPICAL_FISH_SMALL)), 0.15F);
        this.modelB = new TropicalFishModelB<>(context.bakeLayer(ModelLayers.TROPICAL_FISH_LARGE));
        this.addLayer(new TropicalFishPatternLayer(this, context.getModelSet()));
    }

    /**
     * Returns the location of an entity's texture.
     */
    public ResourceLocation getTextureLocation(TropicalFish entity) {
        return entity.getBaseTextureLocation();
    }

    public void render(TropicalFish entity, float entityYaw, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer, int packedLight) {
        ColorableHierarchicalModel<TropicalFish> colorableHierarchicalModel = entity.getBaseVariant() == 0 ? this.modelA : this.modelB;
        this.model = colorableHierarchicalModel;
        float[] fs = entity.getBaseColor();
        colorableHierarchicalModel.setColor(fs[0], fs[1], fs[2]);
        super.render(entity, entityYaw, partialTicks, matrixStack, buffer, packedLight);
        colorableHierarchicalModel.setColor(1.0F, 1.0F, 1.0F);
    }

    protected void setupRotations(TropicalFish entityLiving, PoseStack matrixStack, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStack, ageInTicks, rotationYaw, partialTicks);
        float f = 4.3F * Mth.sin(0.6F * ageInTicks);
        matrixStack.mulPose(Vector3f.YP.rotationDegrees(f));
        if (!entityLiving.isInWater()) {
            matrixStack.translate(0.2F, 0.1F, 0.0);
            matrixStack.mulPose(Vector3f.ZP.rotationDegrees(90.0F));
        }
    }
}

