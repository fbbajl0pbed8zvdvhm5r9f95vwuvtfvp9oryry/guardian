package net.minecraft.client.model;

import com.google.common.collect.ImmutableList;
import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

@Environment(EnvType.CLIENT)
public class BlazeModel<T extends Entity> extends ListModel<T> {
    private final ModelPart[] upperBodyParts;
    private final ModelPart head = new ModelPart(this, 0, 0);
    private final ImmutableList<ModelPart> parts;

    public BlazeModel() {
        this.head.addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F);
        this.upperBodyParts = new ModelPart[12];

        for(int i = 0; i < this.upperBodyParts.length; ++i) {
            this.upperBodyParts[i] = new ModelPart(this, 0, 16);
            this.upperBodyParts[i].addBox(0.0F, 0.0F, 0.0F, 2.0F, 8.0F, 2.0F);
        }

        ImmutableList.Builder<ModelPart> builder = ImmutableList.builder();
        builder.add((Object)this.head);
        builder.addAll((Iterable)Arrays.asList(this.upperBodyParts));
        this.parts = builder.build();
    }

    public Iterable<ModelPart> parts() {
        return this.parts;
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

