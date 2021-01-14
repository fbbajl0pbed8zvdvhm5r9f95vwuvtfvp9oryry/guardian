package net.minecraft.client.model;

import com.google.common.collect.ImmutableList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;

@Environment(EnvType.CLIENT)
public class LeashKnotModel<T extends Entity> extends ListModel<T> {
    private final ModelPart knot;

    public LeashKnotModel() {
        this.texWidth = 32;
        this.texHeight = 32;
        this.knot = new ModelPart(this, 0, 0);
        this.knot.addBox(-3.0F, -6.0F, -3.0F, 6.0F, 8.0F, 6.0F, 0.0F);
        this.knot.setPos(0.0F, 0.0F, 0.0F);
    }

    @Override
    public Iterable<ModelPart> parts() {
        return ImmutableList.of(this.knot);
    }

    /**
     * Sets this entity's model rotation angles
     */
    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.knot.yRot = netHeadYaw * (float) (Math.PI / 180.0);
        this.knot.xRot = headPitch * (float) (Math.PI / 180.0);
    }
}

