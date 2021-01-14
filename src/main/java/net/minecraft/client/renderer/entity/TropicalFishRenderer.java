package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.ColorableListModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.TropicalFishModelA;
import net.minecraft.client.model.TropicalFishModelB;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.TropicalFishPatternLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.TropicalFish;

@Environment(EnvType.CLIENT)
public class TropicalFishRenderer extends MobRenderer<TropicalFish, EntityModel<TropicalFish>> {
    /**
     * Breaking recompile intentionally since modelA/B incorrectly mapped.
     */
    private final TropicalFishModelA<TropicalFish> modelA = new TropicalFishModelA<>(0.0F);
    /**
     * Breaking recompile intentionally since modelA/B incorrectly mapped.
     */
    private final TropicalFishModelB<TropicalFish> modelB = new TropicalFishModelB<>(0.0F);

    public TropicalFishRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new TropicalFishModelA<>(0.0F), 0.15F);
        this.addLayer(new TropicalFishPatternLayer(this));
    }

    /**
     * Returns the location of an entity's texture.
     */
    public ResourceLocation getTextureLocation(TropicalFish entity) {
        return entity.getBaseTextureLocation();
    }

    public void render(TropicalFish entity, float entityYaw, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer, int packedLight) {
        ColorableListModel<TropicalFish> colorableListModel = entity.getBaseVariant() == 0 ? this.modelA : this.modelB;
        this.model = colorableListModel;
        float[] fs = entity.getBaseColor();
        colorableListModel.setColor(fs[0], fs[1], fs[2]);
        super.render(entity, entityYaw, partialTicks, matrixStack, buffer, packedLight);
        colorableListModel.setColor(1.0F, 1.0F, 1.0F);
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

