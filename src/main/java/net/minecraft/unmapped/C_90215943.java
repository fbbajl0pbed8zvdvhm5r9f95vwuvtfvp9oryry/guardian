package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;

@Environment(EnvType.CLIENT)
public class C_90215943 extends C_05340280 {
    private final ModelPart f_81388864;
    private final ModelPart f_23944337;

    public C_90215943() {
        this.f_35376783 = 32;
        this.f_50207596 = 32;
        this.f_81388864 = new ModelPart(this, 0, 0);
        this.f_81388864.addBox(-3.0F, -6.0F, -3.0F, 6, 7, 6);
        this.f_81388864.setPos(8.0F, 12.0F, 8.0F);
        this.f_23944337 = new ModelPart(this, 0, 13);
        this.f_23944337.addBox(4.0F, 4.0F, 4.0F, 8, 2, 8);
        this.f_23944337.setPos(-8.0F, -12.0F, -8.0F);
        this.f_81388864.addChild(this.f_23944337);
    }

    public void m_16165081(float f, float g, float h) {
        this.f_81388864.rotationX = f;
        this.f_81388864.rotationZ = g;
        this.f_81388864.render(h);
    }
}

