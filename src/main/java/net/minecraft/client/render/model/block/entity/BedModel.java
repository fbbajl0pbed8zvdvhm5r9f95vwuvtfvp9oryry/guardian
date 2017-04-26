package net.minecraft.client.render.model.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;

@Environment(EnvType.CLIENT)
public class BedModel extends Model {
    public ModelPart head;
    public ModelPart foot;
    public ModelPart[] legs = new ModelPart[4];

    public BedModel() {
        this.textureWidth = 64;
        this.textureHeight = 64;
        this.head = new ModelPart(this, 0, 0);
        this.head.addBox(0.0F, 0.0F, 0.0F, 16, 16, 6, 0.0F);
        this.foot = new ModelPart(this, 0, 22);
        this.foot.addBox(0.0F, 0.0F, 0.0F, 16, 16, 6, 0.0F);
        this.legs[0] = new ModelPart(this, 50, 0);
        this.legs[1] = new ModelPart(this, 50, 6);
        this.legs[2] = new ModelPart(this, 50, 12);
        this.legs[3] = new ModelPart(this, 50, 18);
        this.legs[0].addBox(0.0F, 6.0F, -16.0F, 3, 3, 3);
        this.legs[1].addBox(0.0F, 6.0F, 0.0F, 3, 3, 3);
        this.legs[2].addBox(-16.0F, 6.0F, -16.0F, 3, 3, 3);
        this.legs[3].addBox(-16.0F, 6.0F, 0.0F, 3, 3, 3);
        this.legs[0].rotationX = (float) (Math.PI / 2);
        this.legs[1].rotationX = (float) (Math.PI / 2);
        this.legs[2].rotationX = (float) (Math.PI / 2);
        this.legs[3].rotationX = (float) (Math.PI / 2);
        this.legs[0].rotationZ = 0.0F;
        this.legs[1].rotationZ = (float) (Math.PI / 2);
        this.legs[2].rotationZ = (float) (Math.PI * 3.0 / 2.0);
        this.legs[3].rotationZ = (float) Math.PI;
    }

    public int getVersion() {
        return 51;
    }

    public void render() {
        this.head.render(0.0625F);
        this.foot.render(0.0625F);
        this.legs[0].render(0.0625F);
        this.legs[1].render(0.0625F);
        this.legs[2].render(0.0625F);
        this.legs[3].render(0.0625F);
    }

    public void setVisible(boolean bl) {
        this.head.visible = bl;
        this.foot.visible = !bl;
        this.legs[0].visible = !bl;
        this.legs[1].visible = bl;
        this.legs[2].visible = !bl;
        this.legs[3].visible = bl;
    }
}

