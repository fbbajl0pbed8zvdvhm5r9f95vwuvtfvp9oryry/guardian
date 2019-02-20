package net.minecraft.client.render.entity;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.MushroomLayer;
import net.minecraft.client.render.model.entity.CowModel;
import net.minecraft.entity.living.mob.passive.animal.MooshroomEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.Utils;

@Environment(EnvType.CLIENT)
public class MooshroomRenderer extends MobRenderer<MooshroomEntity, CowModel<MooshroomEntity>> {
    private static final Map<MooshroomEntity.C_9771096, Identifier> MOOSHROOM_LOCATION = Utils.make(Maps.newHashMap(), hashMap -> {
        hashMap.put(MooshroomEntity.C_9771096.f_7931993, new Identifier("textures/entity/cow/brown_mooshroom.png"));
        hashMap.put(MooshroomEntity.C_9771096.f_3103209, new Identifier("textures/entity/cow/red_mooshroom.png"));
    });

    public MooshroomRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new CowModel<>(), 0.7F);
        this.addLayer(new MushroomLayer<>(this));
    }

    protected Identifier getTextureLocation(MooshroomEntity mooshroomEntity) {
        return MOOSHROOM_LOCATION.get(mooshroomEntity.m_0712049());
    }
}

