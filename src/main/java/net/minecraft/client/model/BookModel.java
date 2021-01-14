package net.minecraft.client.model;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class BookModel extends Model {
    private final ModelPart leftLid = new ModelPart(64, 32, 0, 0).addBox(-6.0F, -5.0F, -0.005F, 6.0F, 10.0F, 0.005F);
    private final ModelPart rightLid = new ModelPart(64, 32, 16, 0).addBox(0.0F, -5.0F, -0.005F, 6.0F, 10.0F, 0.005F);
    private final ModelPart leftPages;
    private final ModelPart rightPages;
    private final ModelPart flipPage1;
    private final ModelPart flipPage2;
    private final ModelPart seam = new ModelPart(64, 32, 12, 0).addBox(-1.0F, -5.0F, 0.0F, 2.0F, 10.0F, 0.005F);
    private final List<ModelPart> parts;

    public BookModel() {
        super(RenderType::entitySolid);
        this.leftPages = new ModelPart(64, 32, 0, 10).addBox(0.0F, -4.0F, -0.99F, 5.0F, 8.0F, 1.0F);
        this.rightPages = new ModelPart(64, 32, 12, 10).addBox(0.0F, -4.0F, -0.01F, 5.0F, 8.0F, 1.0F);
        this.flipPage1 = new ModelPart(64, 32, 24, 10).addBox(0.0F, -4.0F, 0.0F, 5.0F, 8.0F, 0.005F);
        this.flipPage2 = new ModelPart(64, 32, 24, 10).addBox(0.0F, -4.0F, 0.0F, 5.0F, 8.0F, 0.005F);
        this.parts = ImmutableList.of(this.leftLid, this.rightLid, this.seam, this.leftPages, this.rightPages, this.flipPage1, this.flipPage2);
        this.leftLid.setPos(0.0F, 0.0F, -1.0F);
        this.rightLid.setPos(0.0F, 0.0F, 1.0F);
        this.seam.yRot = (float) (Math.PI / 2);
    }

    @Override
    public void renderToBuffer(
        PoseStack matrixStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha
    ) {
        this.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }

    public void render(PoseStack matrixStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.parts.forEach(modelPart -> modelPart.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha));
    }

    public void setupAnim(float f, float rightPageFlipAmount, float leftPageFlipAmount, float bookOpenAmount) {
        float g = (Mth.sin(f * 0.02F) * 0.1F + 1.25F) * bookOpenAmount;
        this.leftLid.yRot = (float) Math.PI + g;
        this.rightLid.yRot = -g;
        this.leftPages.yRot = g;
        this.rightPages.yRot = -g;
        this.flipPage1.yRot = g - g * 2.0F * rightPageFlipAmount;
        this.flipPage2.yRot = g - g * 2.0F * leftPageFlipAmount;
        this.leftPages.x = Mth.sin(g);
        this.rightPages.x = Mth.sin(g);
        this.flipPage1.x = Mth.sin(g);
        this.flipPage2.x = Mth.sin(g);
    }
}

