package net.minecraft.client.render.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.TurtleModel;
import net.minecraft.entity.living.mob.passive.animal.TurtleEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class TurtleRenderer extends MobRenderer<TurtleEntity> {
    private static final Identifier TEXTURE_LOCATION = new Identifier("textures/entity/turtle/big_sea_turtle.png");
    private int f_94849301;

    public TurtleRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new TurtleModel(0.0F), 0.35F);
    }

    public void render(TurtleEntity turtleEntity, double d, double e, double f, float g, float h) {
        int i = ((TurtleModel)this.model).m_04779353();
        if (i != this.f_94849301) {
            this.model = new TurtleModel(0.0F);
            this.f_94849301 = i;
        }

        if (turtleEntity.isBaby()) {
            this.shadowSize *= 0.5F;
        }

        super.render(turtleEntity, d, e, f, g, h);
    }

    @Nullable
    protected Identifier getTextureLocation(TurtleEntity turtleEntity) {
        return TEXTURE_LOCATION;
    }
}

