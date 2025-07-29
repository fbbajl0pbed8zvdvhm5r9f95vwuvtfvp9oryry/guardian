package net.minecraft.client.render.block.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_9943$class_11649;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class BellBlockModel extends Model<class_9943$class_11649> {
    private static final String BELL_BODY = "bell_body";
    private final ModelPart bellBody;

    public BellBlockModel(ModelPart root) {
        super(root, RenderLayer::getEntitySolid);
        this.bellBody = root.getChild("bell_body");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData modelPartData = modelData.getRoot();
        ModelPartData modelPartData2 = modelPartData.addChild(
            "bell_body", ModelPartBuilder.create().uv(0, 0).cuboid(-3.0F, -6.0F, -3.0F, 6.0F, 7.0F, 6.0F), ModelTransform.origin(8.0F, 12.0F, 8.0F)
        );
        modelPartData2.addChild(
            "bell_base", ModelPartBuilder.create().uv(0, 13).cuboid(4.0F, 4.0F, 4.0F, 8.0F, 2.0F, 8.0F), ModelTransform.origin(-8.0F, -12.0F, -8.0F)
        );
        return TexturedModelData.of(modelData, 32, 32);
    }

    public void setAngles(class_9943$class_11649 lvt1) {
        super.setAngles(lvt1);
        float f = 0.0F;
        float g = 0.0F;
        if (lvt1.field_61663 != null) {
            float h = MathHelper.sin(lvt1.field_61662 / (float) Math.PI) / (4.0F + lvt1.field_61662 / 3.0F);
            switch (lvt1.field_61663) {
                case NORTH:
                    f = -h;
                    break;
                case SOUTH:
                    f = h;
                    break;
                case EAST:
                    g = -h;
                    break;
                case WEST:
                    g = h;
            }
        }

        this.bellBody.pitch = f;
        this.bellBody.roll = g;
    }
}

