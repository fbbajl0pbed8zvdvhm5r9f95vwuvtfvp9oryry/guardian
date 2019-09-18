package net.minecraft.client.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Ravager;

@Environment(EnvType.CLIENT)
public class RavagerModel extends EntityModel<Ravager> {
    private final ModelPart head;
    private final ModelPart mouth;
    private final ModelPart body;
    private final ModelPart leg0;
    private final ModelPart leg1;
    private final ModelPart leg2;
    private final ModelPart leg3;
    private final ModelPart neck;

    public RavagerModel() {
        this.texWidth = 128;
        this.texHeight = 128;
        int i = true;
        float f = 0.0F;
        this.neck = new ModelPart(this);
        this.neck.setPos(0.0F, -7.0F, -1.5F);
        this.neck.texOffs(68, 73).addBox(-5.0F, -1.0F, -18.0F, 10.0F, 10.0F, 18.0F, 0.0F);
        this.head = new ModelPart(this);
        this.head.setPos(0.0F, 16.0F, -17.0F);
        this.head.texOffs(0, 0).addBox(-8.0F, -20.0F, -14.0F, 16.0F, 20.0F, 16.0F, 0.0F);
        this.head.texOffs(0, 0).addBox(-2.0F, -6.0F, -18.0F, 4.0F, 8.0F, 4.0F, 0.0F);
        ModelPart modelPart = new ModelPart(this);
        modelPart.setPos(-10.0F, -14.0F, -8.0F);
        modelPart.texOffs(74, 55).addBox(0.0F, -14.0F, -2.0F, 2.0F, 14.0F, 4.0F, 0.0F);
        modelPart.xRot = 1.0995574F;
        this.head.addChild(modelPart);
        ModelPart modelPart2 = new ModelPart(this);
        modelPart2.mirror = true;
        modelPart2.setPos(8.0F, -14.0F, -8.0F);
        modelPart2.texOffs(74, 55).addBox(0.0F, -14.0F, -2.0F, 2.0F, 14.0F, 4.0F, 0.0F);
        modelPart2.xRot = 1.0995574F;
        this.head.addChild(modelPart2);
        this.mouth = new ModelPart(this);
        this.mouth.setPos(0.0F, -2.0F, 2.0F);
        this.mouth.texOffs(0, 36).addBox(-8.0F, 0.0F, -16.0F, 16.0F, 3.0F, 16.0F, 0.0F);
        this.head.addChild(this.mouth);
        this.neck.addChild(this.head);
        this.body = new ModelPart(this);
        this.body.texOffs(0, 55).addBox(-7.0F, -10.0F, -7.0F, 14.0F, 16.0F, 20.0F, 0.0F);
        this.body.texOffs(0, 91).addBox(-6.0F, 6.0F, -7.0F, 12.0F, 13.0F, 18.0F, 0.0F);
        this.body.setPos(0.0F, 1.0F, 2.0F);
        this.leg0 = new ModelPart(this, 96, 0);
        this.leg0.addBox(-4.0F, 0.0F, -4.0F, 8.0F, 37.0F, 8.0F, 0.0F);
        this.leg0.setPos(-8.0F, -13.0F, 18.0F);
        this.leg1 = new ModelPart(this, 96, 0);
        this.leg1.mirror = true;
        this.leg1.addBox(-4.0F, 0.0F, -4.0F, 8.0F, 37.0F, 8.0F, 0.0F);
        this.leg1.setPos(8.0F, -13.0F, 18.0F);
        this.leg2 = new ModelPart(this, 64, 0);
        this.leg2.addBox(-4.0F, 0.0F, -4.0F, 8.0F, 37.0F, 8.0F, 0.0F);
        this.leg2.setPos(-8.0F, -13.0F, -5.0F);
        this.leg3 = new ModelPart(this, 64, 0);
        this.leg3.mirror = true;
        this.leg3.addBox(-4.0F, 0.0F, -4.0F, 8.0F, 37.0F, 8.0F, 0.0F);
        this.leg3.setPos(8.0F, -13.0F, -5.0F);
    }

    public void render(Ravager ravager, float f, float g, float h, float i, float j, float k) {
        this.setupAnim(ravager, f, g, h, i, j, k);
        this.neck.render(k);
        this.body.render(k);
        this.leg0.render(k);
        this.leg1.render(k);
        this.leg2.render(k);
        this.leg3.render(k);
    }

    public void setupAnim(Ravager ravager, float f, float g, float h, float i, float j, float k) {
        this.head.xRot = j * 0.017453292F;
        this.head.yRot = i * 0.017453292F;
        this.body.xRot = 1.5707964F;
        float l = 0.4F * g;
        this.leg0.xRot = Mth.cos(f * 0.6662F) * l;
        this.leg1.xRot = Mth.cos(f * 0.6662F + 3.1415927F) * l;
        this.leg2.xRot = Mth.cos(f * 0.6662F + 3.1415927F) * l;
        this.leg3.xRot = Mth.cos(f * 0.6662F) * l;
    }

    public void prepareMobModel(Ravager ravager, float f, float g, float h) {
        super.prepareMobModel(ravager, f, g, h);
        int i = ravager.getStunnedTick();
        int j = ravager.getRoarTick();
        int k = true;
        int l = ravager.getAttackTick();
        int m = true;
        float n;
        float o;
        float u;
        if (l > 0) {
            n = this.triangleWave((float)l - h, 10.0F);
            o = (1.0F + n) * 0.5F;
            float p = o * o * o * 12.0F;
            u = p * Mth.sin(this.neck.xRot);
            this.neck.z = -6.5F + p;
            this.neck.y = -7.0F - u;
            float r = Mth.sin(((float)l - h) / 10.0F * 3.1415927F * 0.25F);
            this.mouth.xRot = 1.5707964F * r;
            if (l > 5) {
                this.mouth.xRot = Mth.sin(((float)(-4 + l) - h) / 4.0F) * 3.1415927F * 0.4F;
            } else {
                this.mouth.xRot = 0.15707964F * Mth.sin(3.1415927F * ((float)l - h) / 10.0F);
            }
        } else {
            n = -1.0F;
            o = -1.0F * Mth.sin(this.neck.xRot);
            this.neck.x = 0.0F;
            this.neck.y = -7.0F - o;
            this.neck.z = 5.5F;
            boolean bl = i > 0;
            this.neck.xRot = bl ? 0.21991149F : 0.0F;
            this.mouth.xRot = 3.1415927F * (bl ? 0.05F : 0.01F);
            if (bl) {
                double d = (double)i / 40.0;
                this.neck.x = (float)Math.sin(d * 10.0) * 3.0F;
            } else if (j > 0) {
                u = Mth.sin(((float)(20 - j) - h) / 20.0F * 3.1415927F * 0.25F);
                this.mouth.xRot = 1.5707964F * u;
            }
        }

    }

    private float triangleWave(float f, float g) {
        return (Math.abs(f % g - g * 0.5F) - g * 0.25F) / (g * 0.25F);
    }
}

