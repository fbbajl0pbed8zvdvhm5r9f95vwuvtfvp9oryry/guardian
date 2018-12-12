package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.unmapped.C_05340280;

@Environment(EnvType.CLIENT)
public class TridentModel extends C_05340280 {
    private final ModelPart pole;
    private final ModelPart fork;

    public TridentModel() {
        this.f_35376783 = 64;
        this.f_50207596 = 64;
        this.pole = new ModelPart(this, 0, 0);
        this.pole.addBox(-6.0F, -11.0F, -2.0F, 12, 22, 1, 0.0F);
        this.fork = new ModelPart(this, 26, 0);
        this.fork.addBox(-1.0F, -3.0F, -1.0F, 2, 6, 6, 0.0F);
    }

    public void render() {
        this.pole.render(0.0625F);
        this.fork.render(0.0625F);
    }
}

