package net.minecraft.client.model;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Slime;

@Environment(EnvType.CLIENT)
public class LavaSlimeModel<T extends Slime> extends ListModel<T> {
    private final ModelPart[] bodyCubes = new ModelPart[8];
    private final ModelPart insideCube;
    private final ImmutableList<ModelPart> parts;

    public LavaSlimeModel() {
        for (int i = 0; i < this.bodyCubes.length; i++) {
            int j = 0;
            int k = i;
            if (i == 2) {
                j = 24;
                k = 10;
            } else if (i == 3) {
                j = 24;
                k = 19;
            }

            this.bodyCubes[i] = new ModelPart(this, j, k);
            this.bodyCubes[i].addBox(-4.0F, 16 + i, -4.0F, 8.0F, 1.0F, 8.0F);
        }

        this.insideCube = new ModelPart(this, 0, 16);
        this.insideCube.addBox(-2.0F, 18.0F, -2.0F, 4.0F, 4.0F, 4.0F);
        Builder<ModelPart> builder = ImmutableList.builder();
        builder.add(this.insideCube);
        builder.addAll(Arrays.asList(this.bodyCubes));
        this.parts = builder.build();
    }

    /**
     * Sets this entity's model rotation angles
     */
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
    }

    public void prepareMobModel(T entity, float limbSwing, float limbSwingAmount, float partialTick) {
        float f = Mth.lerp(partialTick, entity.oSquish, entity.squish);
        if (f < 0.0F) {
            f = 0.0F;
        }

        for (int i = 0; i < this.bodyCubes.length; i++) {
            this.bodyCubes[i].y = -(4 - i) * f * 1.7F;
        }
    }

    public ImmutableList<ModelPart> parts() {
        return this.parts;
    }
}

