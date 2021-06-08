package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.SheepFurModel;
import net.minecraft.client.model.SheepModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.DyeColor;

@Environment(EnvType.CLIENT)
public class SheepFurLayer extends RenderLayer<Sheep, SheepModel<Sheep>> {
    private static final ResourceLocation SHEEP_FUR_LOCATION = new ResourceLocation("textures/entity/sheep/sheep_fur.png");
    private final SheepFurModel<Sheep> model;

    public SheepFurLayer(RenderLayerParent<Sheep, SheepModel<Sheep>> renderLayerParent, EntityModelSet entityModelSet) {
        super(renderLayerParent);
        this.model = new SheepFurModel<>(entityModelSet.bakeLayer(ModelLayers.SHEEP_FUR));
    }

    public void render(
        PoseStack matrixStack,
        MultiBufferSource buffer,
        int packedLight,
        Sheep livingEntity,
        float limbSwing,
        float limbSwingAmount,
        float partialTicks,
        float ageInTicks,
        float netHeadYaw,
        float headPitch
    ) {
        if (!livingEntity.isSheared()) {
            if (livingEntity.isInvisible()) {
                Minecraft minecraft = Minecraft.getInstance();
                boolean bl = minecraft.shouldEntityAppearGlowing(livingEntity);
                if (bl) {
                    this.getParentModel().copyPropertiesTo(this.model);
                    this.model.prepareMobModel(livingEntity, limbSwing, limbSwingAmount, partialTicks);
                    this.model.setupAnim(livingEntity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
                    VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.outline(SHEEP_FUR_LOCATION));
                    this.model
                        .renderToBuffer(
                            matrixStack, vertexConsumer, packedLight, LivingEntityRenderer.getOverlayCoords(livingEntity, 0.0F), 0.0F, 0.0F, 0.0F, 1.0F
                        );
                }
            } else {
                float g;
                float h;
                float n;
                if (livingEntity.hasCustomName() && "jeb_".equals(livingEntity.getName().getContents())) {
                    int i = 25;
                    int j = livingEntity.tickCount / 25 + livingEntity.getId();
                    int k = DyeColor.values().length;
                    int l = j % k;
                    int m = (j + 1) % k;
                    float f = (livingEntity.tickCount % 25 + partialTicks) / 25.0F;
                    float[] fs = Sheep.getColorArray(DyeColor.byId(l));
                    float[] gs = Sheep.getColorArray(DyeColor.byId(m));
                    g = fs[0] * (1.0F - f) + gs[0] * f;
                    h = fs[1] * (1.0F - f) + gs[1] * f;
                    n = fs[2] * (1.0F - f) + gs[2] * f;
                } else {
                    float[] hs = Sheep.getColorArray(livingEntity.getColor());
                    g = hs[0];
                    h = hs[1];
                    n = hs[2];
                }

                coloredCutoutModelCopyLayerRender(
                    this.getParentModel(),
                    this.model,
                    SHEEP_FUR_LOCATION,
                    matrixStack,
                    buffer,
                    packedLight,
                    livingEntity,
                    limbSwing,
                    limbSwingAmount,
                    ageInTicks,
                    netHeadYaw,
                    headPitch,
                    partialTicks,
                    g,
                    h,
                    n
                );
            }
        }
    }
}

