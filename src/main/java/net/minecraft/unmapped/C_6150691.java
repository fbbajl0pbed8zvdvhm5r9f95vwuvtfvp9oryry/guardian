package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;

@Environment(EnvType.CLIENT)
public class C_6150691 extends C_8442284 {
    private final ModelPart f_6556904;
    private final ModelPart f_3010765;

    public C_6150691() {
        this.f_9972380 = 32;
        this.f_9233444 = 32;
        this.f_6556904 = new ModelPart(this, 0, 0);
        this.f_6556904.addBox(-3.0F, -6.0F, -3.0F, 6, 7, 6);
        this.f_6556904.setPos(8.0F, 12.0F, 8.0F);
        this.f_3010765 = new ModelPart(this, 0, 13);
        this.f_3010765.addBox(4.0F, 4.0F, 4.0F, 8, 2, 8);
        this.f_3010765.setPos(-8.0F, -12.0F, -8.0F);
        this.f_6556904.addChild(this.f_3010765);
    }

    public void m_6285355(float f, float g, float h) {
        this.f_6556904.rotationX = f;
        this.f_6556904.rotationZ = g;
        this.f_6556904.render(h);
    }
}

