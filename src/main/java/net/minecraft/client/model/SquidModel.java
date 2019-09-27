package net.minecraft.client.model;

import com.google.common.collect.ImmutableList;
import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;

@Environment(EnvType.CLIENT)
public class SquidModel<T extends Entity> extends ListModel<T> {
    private final ModelPart body;
    private final ModelPart[] tentacles = new ModelPart[8];
    private final ImmutableList<ModelPart> parts;

    public SquidModel() {
        int i = true;
        this.body = new ModelPart(this, 0, 0);
        this.body.addBox(-6.0F, -8.0F, -6.0F, 12.0F, 16.0F, 12.0F);
        ModelPart var10000 = this.body;
        var10000.y += 8.0F;

        for(int j = 0; j < this.tentacles.length; ++j) {
            this.tentacles[j] = new ModelPart(this, 48, 0);
            double d = (double)j * Math.PI * 2.0 / (double)this.tentacles.length;
            float f = (float)Math.cos(d) * 5.0F;
            float g = (float)Math.sin(d) * 5.0F;
            this.tentacles[j].addBox(-1.0F, 0.0F, -1.0F, 2.0F, 18.0F, 2.0F);
            this.tentacles[j].x = f;
            this.tentacles[j].z = g;
            this.tentacles[j].y = 15.0F;
            d = (double)j * Math.PI * -2.0 / (double)this.tentacles.length + 1.5707963267948966;
            this.tentacles[j].yRot = (float)d;
        }

        ImmutableList.Builder<ModelPart> builder = ImmutableList.builder();
        builder.add((Object)this.body);
        builder.addAll((Iterable)Arrays.asList(this.tentacles));
        this.parts = builder.build();
    }

    public void setupAnim(T entity, float f, float g, float h, float i, float j, float k) {
        ModelPart[] var8 = this.tentacles;
        int var9 = var8.length;

        for(int var10 = 0; var10 < var9; ++var10) {
            ModelPart modelPart = var8[var10];
            modelPart.xRot = h;
        }

    }

    public Iterable<ModelPart> parts() {
        return this.parts;
    }
}

