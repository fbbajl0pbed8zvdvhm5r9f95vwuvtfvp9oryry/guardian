package net.minecraft.client.model;

import com.google.common.collect.ImmutableList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Shulker;

@Environment(EnvType.CLIENT)
public class ShulkerModel<T extends Shulker> extends ListModel<T> {
    private final ModelPart base = new ModelPart(64, 64, 0, 28);
    private final ModelPart lid = new ModelPart(64, 64, 0, 0);
    private final ModelPart head = new ModelPart(64, 64, 0, 52);

    public ShulkerModel() {
        super(RenderType::entityCutoutNoCull);
        this.lid.addBox(-8.0F, -16.0F, -8.0F, 16.0F, 12.0F, 16.0F);
        this.lid.setPos(0.0F, 24.0F, 0.0F);
        this.base.addBox(-8.0F, -8.0F, -8.0F, 16.0F, 8.0F, 16.0F);
        this.base.setPos(0.0F, 24.0F, 0.0F);
        this.head.addBox(-3.0F, 0.0F, -3.0F, 6.0F, 6.0F, 6.0F);
        this.head.setPos(0.0F, 12.0F, 0.0F);
    }

    public void setupAnim(T shulker, float f, float g, float h, float i, float j, float k) {
        float l = h - (float)shulker.tickCount;
        float m = (0.5F + shulker.getClientPeekAmount(l)) * 3.1415927F;
        float n = -1.0F + Mth.sin(m);
        float o = 0.0F;
        if (m > 3.1415927F) {
            o = Mth.sin(h * 0.1F) * 0.7F;
        }

        this.lid.setPos(0.0F, 16.0F + Mth.sin(m) * 8.0F + o, 0.0F);
        if (shulker.getClientPeekAmount(l) > 0.3F) {
            this.lid.yRot = n * n * n * n * 3.1415927F * 0.125F;
        } else {
            this.lid.yRot = 0.0F;
        }

        this.head.xRot = j * 0.017453292F;
        this.head.yRot = i * 0.017453292F;
    }

    public Iterable<ModelPart> parts() {
        return ImmutableList.of(this.base, this.lid);
    }

    public ModelPart getBase() {
        return this.base;
    }

    public ModelPart getLid() {
        return this.lid;
    }

    public ModelPart getHead() {
        return this.head;
    }
}

