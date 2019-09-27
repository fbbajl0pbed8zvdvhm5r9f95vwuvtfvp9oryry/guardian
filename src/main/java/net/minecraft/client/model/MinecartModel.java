package net.minecraft.client.model;

import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;

@Environment(EnvType.CLIENT)
public class MinecartModel<T extends Entity> extends ListModel<T> {
    private final ModelPart[] cubes = new ModelPart[6];

    public MinecartModel() {
        this.cubes[0] = new ModelPart(this, 0, 10);
        this.cubes[1] = new ModelPart(this, 0, 0);
        this.cubes[2] = new ModelPart(this, 0, 0);
        this.cubes[3] = new ModelPart(this, 0, 0);
        this.cubes[4] = new ModelPart(this, 0, 0);
        this.cubes[5] = new ModelPart(this, 44, 10);
        int i = true;
        int j = true;
        int k = true;
        int l = true;
        this.cubes[0].addBox(-10.0F, -8.0F, -1.0F, 20.0F, 16.0F, 2.0F, 0.0F);
        this.cubes[0].setPos(0.0F, 4.0F, 0.0F);
        this.cubes[5].addBox(-9.0F, -7.0F, -1.0F, 18.0F, 14.0F, 1.0F, 0.0F);
        this.cubes[5].setPos(0.0F, 4.0F, 0.0F);
        this.cubes[1].addBox(-8.0F, -9.0F, -1.0F, 16.0F, 8.0F, 2.0F, 0.0F);
        this.cubes[1].setPos(-9.0F, 4.0F, 0.0F);
        this.cubes[2].addBox(-8.0F, -9.0F, -1.0F, 16.0F, 8.0F, 2.0F, 0.0F);
        this.cubes[2].setPos(9.0F, 4.0F, 0.0F);
        this.cubes[3].addBox(-8.0F, -9.0F, -1.0F, 16.0F, 8.0F, 2.0F, 0.0F);
        this.cubes[3].setPos(0.0F, 4.0F, -7.0F);
        this.cubes[4].addBox(-8.0F, -9.0F, -1.0F, 16.0F, 8.0F, 2.0F, 0.0F);
        this.cubes[4].setPos(0.0F, 4.0F, 7.0F);
        this.cubes[0].xRot = 1.5707964F;
        this.cubes[1].yRot = 4.712389F;
        this.cubes[2].yRot = 1.5707964F;
        this.cubes[3].yRot = 3.1415927F;
        this.cubes[5].xRot = -1.5707964F;
    }

    public void setupAnim(T entity, float f, float g, float h, float i, float j, float k) {
        this.cubes[5].y = 4.0F - h;
    }

    public Iterable<ModelPart> parts() {
        return Arrays.asList(this.cubes);
    }
}

