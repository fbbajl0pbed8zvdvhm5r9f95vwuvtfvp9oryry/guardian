package net.minecraft.client.model;

import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

@Environment(EnvType.CLIENT)
public class BlazeModel<T extends Entity> extends HierarchicalModel<T> {
    private final ModelPart root;
    private final ModelPart[] upperBodyParts;
    private final ModelPart head;

    public BlazeModel(ModelPart modelPart) {
        this.root = modelPart;
        this.head = modelPart.getChild("head");
        this.upperBodyParts = new ModelPart[12];
        Arrays.setAll(this.upperBodyParts, i -> modelPart.getChild(getPartName(i)));
    }

    private static String getPartName(int i) {
        return "part" + i;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();
        partDefinition.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.ZERO);
        float f = 0.0F;
        CubeListBuilder cubeListBuilder = CubeListBuilder.create().texOffs(0, 16).addBox(0.0F, 0.0F, 0.0F, 2.0F, 8.0F, 2.0F);

        for (int i = 0; i < 4; i++) {
            float g = Mth.cos(f) * 9.0F;
            float h = -2.0F + Mth.cos(i * 2 * 0.25F);
            float j = Mth.sin(f) * 9.0F;
            partDefinition.addOrReplaceChild(getPartName(i), cubeListBuilder, PartPose.offset(g, h, j));
            f += (float) (Math.PI / 2);
        }

        f = (float) (Math.PI / 4);

        for (int k = 4; k < 8; k++) {
            float l = Mth.cos(f) * 7.0F;
            float m = 2.0F + Mth.cos(k * 2 * 0.25F);
            float n = Mth.sin(f) * 7.0F;
            partDefinition.addOrReplaceChild(getPartName(k), cubeListBuilder, PartPose.offset(l, m, n));
            f += (float) (Math.PI / 2);
        }

        f = 0.47123894F;

        for (int o = 8; o < 12; o++) {
            float p = Mth.cos(f) * 5.0F;
            float q = 11.0F + Mth.cos(o * 1.5F * 0.5F);
            float r = Mth.sin(f) * 5.0F;
            partDefinition.addOrReplaceChild(getPartName(o), cubeListBuilder, PartPose.offset(p, q, r));
            f += (float) (Math.PI / 2);
        }

        return LayerDefinition.create(meshDefinition, 64, 32);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(T entity, float f, float g, float h, float i, float j) {
        float k = h * (float) Math.PI * -0.1F;

        for (int l = 0; l < 4; l++) {
            this.upperBodyParts[l].y = -2.0F + Mth.cos((l * 2 + h) * 0.25F);
            this.upperBodyParts[l].x = Mth.cos(k) * 9.0F;
            this.upperBodyParts[l].z = Mth.sin(k) * 9.0F;
            k += (float) (Math.PI / 2);
        }

        k = (float) (Math.PI / 4) + h * (float) Math.PI * 0.03F;

        for (int m = 4; m < 8; m++) {
            this.upperBodyParts[m].y = 2.0F + Mth.cos((m * 2 + h) * 0.25F);
            this.upperBodyParts[m].x = Mth.cos(k) * 7.0F;
            this.upperBodyParts[m].z = Mth.sin(k) * 7.0F;
            k += (float) (Math.PI / 2);
        }

        k = 0.47123894F + h * (float) Math.PI * -0.05F;

        for (int n = 8; n < 12; n++) {
            this.upperBodyParts[n].y = 11.0F + Mth.cos((n * 1.5F + h) * 0.5F);
            this.upperBodyParts[n].x = Mth.cos(k) * 5.0F;
            this.upperBodyParts[n].z = Mth.sin(k) * 5.0F;
            k += (float) (Math.PI / 2);
        }

        this.head.yRot = i * (float) (Math.PI / 180.0);
        this.head.xRot = j * (float) (Math.PI / 180.0);
    }
}

