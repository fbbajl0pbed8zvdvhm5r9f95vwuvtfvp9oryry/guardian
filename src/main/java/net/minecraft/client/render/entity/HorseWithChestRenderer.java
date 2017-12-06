package net.minecraft.client.render.entity;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.HorseWithChestModel;
import net.minecraft.entity.living.mob.passive.animal.DonkeyEntity;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.mob.passive.animal.HorseEntity;
import net.minecraft.entity.living.mob.passive.animal.MuleEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class HorseWithChestRenderer extends HorseBaseRenderer<HorseEntity> {
    private static final Map<Class<?>, Identifier> TEXTURE_LOCATIONS = Maps.newHashMap(
        ImmutableMap.of(
            DonkeyEntity.class, new Identifier("textures/entity/horse/donkey.png"), MuleEntity.class, new Identifier("textures/entity/horse/mule.png")
        )
    );

    public HorseWithChestRenderer(EntityRenderDispatcher entityRenderDispatcher, float f) {
        super(entityRenderDispatcher, new HorseWithChestModel(), f);
    }

    protected Identifier getTextureLocation(HorseBaseEntity horseBaseEntity) {
        return TEXTURE_LOCATIONS.get(horseBaseEntity.getClass());
    }

    public void render(HorseBaseEntity horseBaseEntity, double d, double e, double f, float g, float h) {
        super.render(horseBaseEntity, d, e, f, g, h);
    }
}

