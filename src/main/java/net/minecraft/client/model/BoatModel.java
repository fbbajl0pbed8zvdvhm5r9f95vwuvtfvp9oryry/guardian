package net.minecraft.client.model;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.Boat;

@Environment(EnvType.CLIENT)
public class BoatModel extends EntityModel<Boat> {
    private final ModelPart[] cubes = new ModelPart[5];
    private final ModelPart[] paddles = new ModelPart[2];
    private final ModelPart waterPatch;

    public BoatModel() {
        this.cubes[0] = (new ModelPart(this, 0, 0)).setTexSize(128, 64);
        this.cubes[1] = (new ModelPart(this, 0, 19)).setTexSize(128, 64);
        this.cubes[2] = (new ModelPart(this, 0, 27)).setTexSize(128, 64);
        this.cubes[3] = (new ModelPart(this, 0, 35)).setTexSize(128, 64);
        this.cubes[4] = (new ModelPart(this, 0, 43)).setTexSize(128, 64);
        int i = true;
        int j = true;
        int k = true;
        int l = true;
        int m = true;
        this.cubes[0].addBox(-14.0F, -9.0F, -3.0F, 28.0F, 16.0F, 3.0F, 0.0F);
        this.cubes[0].setPos(0.0F, 3.0F, 1.0F);
        this.cubes[1].addBox(-13.0F, -7.0F, -1.0F, 18.0F, 6.0F, 2.0F, 0.0F);
        this.cubes[1].setPos(-15.0F, 4.0F, 4.0F);
        this.cubes[2].addBox(-8.0F, -7.0F, -1.0F, 16.0F, 6.0F, 2.0F, 0.0F);
        this.cubes[2].setPos(15.0F, 4.0F, 0.0F);
        this.cubes[3].addBox(-14.0F, -7.0F, -1.0F, 28.0F, 6.0F, 2.0F, 0.0F);
        this.cubes[3].setPos(0.0F, 4.0F, -9.0F);
        this.cubes[4].addBox(-14.0F, -7.0F, -1.0F, 28.0F, 6.0F, 2.0F, 0.0F);
        this.cubes[4].setPos(0.0F, 4.0F, 9.0F);
        this.cubes[0].xRot = 1.5707964F;
        this.cubes[1].yRot = 4.712389F;
        this.cubes[2].yRot = 1.5707964F;
        this.cubes[3].yRot = 3.1415927F;
        this.paddles[0] = this.makePaddle(true);
        this.paddles[0].setPos(3.0F, -5.0F, 9.0F);
        this.paddles[1] = this.makePaddle(false);
        this.paddles[1].setPos(3.0F, -5.0F, -9.0F);
        this.paddles[1].yRot = 3.1415927F;
        this.paddles[0].zRot = 0.19634955F;
        this.paddles[1].zRot = 0.19634955F;
        this.waterPatch = (new ModelPart(this, 0, 0)).setTexSize(128, 64);
        this.waterPatch.addBox(-14.0F, -9.0F, -3.0F, 28.0F, 16.0F, 3.0F, 0.0F);
        this.waterPatch.setPos(0.0F, -3.0F, 1.0F);
        this.waterPatch.xRot = 1.5707964F;
    }

    public void render(Boat boat, float f, float g, float h, float i, float j, float k) {
        RenderSystem.rotatef(90.0F, 0.0F, 1.0F, 0.0F);
        this.setupAnim(boat, f, g, h, i, j, k);

        for(int l = 0; l < 5; ++l) {
            this.cubes[l].render(k);
        }

        this.animatePaddle(boat, 0, k, f);
        this.animatePaddle(boat, 1, k, f);
    }

    public void renderSecondPass(Entity entity, float f, float g, float h, float i, float j, float k) {
        RenderSystem.rotatef(90.0F, 0.0F, 1.0F, 0.0F);
        RenderSystem.colorMask(false, false, false, false);
        this.waterPatch.render(k);
        RenderSystem.colorMask(true, true, true, true);
    }

    protected ModelPart makePaddle(boolean bl) {
        ModelPart modelPart = (new ModelPart(this, 62, bl ? 0 : 20)).setTexSize(128, 64);
        int i = true;
        int j = true;
        int k = true;
        float f = -5.0F;
        modelPart.addBox(-1.0F, 0.0F, -5.0F, 2.0F, 2.0F, 18.0F);
        modelPart.addBox(bl ? -1.001F : 0.001F, -3.0F, 8.0F, 1.0F, 6.0F, 7.0F);
        return modelPart;
    }

    protected void animatePaddle(Boat boat, int i, float f, float g) {
        float h = boat.getRowingTime(i, g);
        ModelPart modelPart = this.paddles[i];
        modelPart.xRot = (float)Mth.clampedLerp(-1.0471975803375244, -0.2617993950843811, (double)((Mth.sin(-h) + 1.0F) / 2.0F));
        modelPart.yRot = (float)Mth.clampedLerp(-0.7853981852531433, 0.7853981852531433, (double)((Mth.sin(-h + 1.0F) + 1.0F) / 2.0F));
        if (i == 1) {
            modelPart.yRot = 3.1415927F - modelPart.yRot;
        }

        modelPart.render(f);
    }
}

