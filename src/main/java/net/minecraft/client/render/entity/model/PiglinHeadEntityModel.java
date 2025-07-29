package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5598$class_11652;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.block.entity.SkullBlockEntityModel;

@Environment(EnvType.CLIENT)
public class PiglinHeadEntityModel extends SkullBlockEntityModel {
    private final ModelPart head;
    private final ModelPart leftEar;
    private final ModelPart rightEar;

    public PiglinHeadEntityModel(ModelPart root) {
        super(root);
        this.head = root.getChild(EntityModelPartNames.HEAD);
        this.leftEar = this.head.getChild(EntityModelPartNames.LEFT_EAR);
        this.rightEar = this.head.getChild(EntityModelPartNames.RIGHT_EAR);
    }

    public static ModelData getModelData() {
        ModelData modelData = new ModelData();
        PiglinEntityModel.getModelPartData(Dilation.NONE, modelData);
        return modelData;
    }

    public void setAngles(class_5598$class_11652 lvt1) {
        super.setAngles(lvt1);
        this.head.yaw = lvt1.field_61682 * (float) (Math.PI / 180.0);
        this.head.pitch = lvt1.field_61683 * (float) (Math.PI / 180.0);
        float f = 1.2F;
        this.leftEar.roll = (float)(-(Math.cos(lvt1.field_61681 * (float) Math.PI * 0.2F * 1.2F) + 2.5)) * 0.2F;
        this.rightEar.roll = (float)(Math.cos(lvt1.field_61681 * (float) Math.PI * 0.2F) + 2.5) * 0.2F;
    }
}

