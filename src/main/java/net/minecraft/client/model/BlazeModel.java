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
        Arrays.setAll(this.upperBodyParts, (i) -> {
            return modelPart.getChild(getPartName(i));
        });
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

        int o;
        float p;
        float q;
        float r;
        for(o = 0; o < 4; ++o) {
            p = Mth.cos(f) * 9.0F;
            q = -2.0F + Mth.cos((float)(o * 2) * 0.25F);
            r = Mth.sin(f) * 9.0F;
            partDefinition.addOrReplaceChild(getPartName(o), cubeListBuilder, PartPose.offset(p, q, r));
            ++f;
        }

        f = 0.7853982F;

        for(o = 4; o < 8; ++o) {
            p = Mth.cos(f) * 7.0F;
            q = 2.0F + Mth.cos((float)(o * 2) * 0.25F);
            r = Mth.sin(f) * 7.0F;
            partDefinition.addOrReplaceChild(getPartName(o), cubeListBuilder, PartPose.offset(p, q, r));
            ++f;
        }

        f = 0.47123894F;

        for(o = 8; o < 12; ++o) {
            p = Mth.cos(f) * 5.0F;
            q = 11.0F + Mth.cos((float)o * 1.5F * 0.5F);
            r = Mth.sin(f) * 5.0F;
            partDefinition.addOrReplaceChild(getPartName(o), cubeListBuilder, PartPose.offset(p, q, r));
            ++f;
        }

        return LayerDefinition.create(meshDefinition, 64, 32);
    }

    public ModelPart root() {
        return this.root;
    }

    public void setupAnim(T entity, float f, float g, float h, float i, float j) {
        float k = h * 3.1415927F * -0.1F;

        int n;
        for(n = 0; n < 4; ++n) {
            this.upperBodyParts[n].y = -2.0F + Mth.cos(((float)(n * 2) + h) * 0.25F);
            this.upperBodyParts[n].x = Mth.cos(k) * 9.0F;
            this.upperBodyParts[n].z = Mth.sin(k) * 9.0F;
            ++k;
        }

        k = 0.7853982F + h * 3.1415927F * 0.03F;

        for(n = 4; n < 8; ++n) {
            this.upperBodyParts[n].y = 2.0F + Mth.cos(((float)(n * 2) + h) * 0.25F);
            this.upperBodyParts[n].x = Mth.cos(k) * 7.0F;
            this.upperBodyParts[n].z = Mth.sin(k) * 7.0F;
            ++k;
        }

        k = 0.47123894F + h * 3.1415927F * -0.05F;

        for(n = 8; n < 12; ++n) {
            this.upperBodyParts[n].y = 11.0F + Mth.cos(((float)n * 1.5F + h) * 0.5F);
            this.upperBodyParts[n].x = Mth.cos(k) * 5.0F;
            this.upperBodyParts[n].z = Mth.sin(k) * 5.0F;
            ++k;
        }

        this.head.yRot = i * 0.017453292F;
        this.head.xRot = j * 0.017453292F;
    }
}

