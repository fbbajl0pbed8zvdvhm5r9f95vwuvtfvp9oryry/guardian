package net.minecraft.client.render.entity;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.HorseModel;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.mob.passive.animal.SkeletonHorseEntity;
import net.minecraft.entity.living.mob.passive.animal.ZombieHorseEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class UndeadHorseRenderer extends HorseBaseRenderer<HorseBaseEntity, HorseModel<HorseBaseEntity>> {
    private static final Map<Class<?>, Identifier> TEXTURE_LOCATIONS = Maps.newHashMap(
        ImmutableMap.of(
            ZombieHorseEntity.class,
            new Identifier("textures/entity/horse/horse_zombie.png"),
            SkeletonHorseEntity.class,
            new Identifier("textures/entity/horse/horse_skeleton.png")
        )
    );

    public UndeadHorseRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new HorseModel<>(0.0F), 1.0F);
    }

    protected Identifier getTextureLocation(HorseBaseEntity horseBaseEntity) {
        return TEXTURE_LOCATIONS.get(horseBaseEntity.getClass());
    }
}

