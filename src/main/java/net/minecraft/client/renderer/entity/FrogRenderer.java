package net.minecraft.client.renderer.entity;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.model.FrogModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.frog.Frog;

@Environment(EnvType.CLIENT)
public class FrogRenderer extends MobRenderer<Frog, FrogModel<Frog>> {
    private static final Map<Frog.Variant, ResourceLocation> TEXTURE_BY_TYPE = (Map)Util.make(Maps.newHashMap(), (hashMap) -> {
        Frog.Variant[] var1 = Frog.Variant.values();
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            Frog.Variant variant = var1[var3];
            hashMap.put(variant, new ResourceLocation(String.format("textures/entity/frog/%s_frog.png", variant.getName())));
        }

    });

    public FrogRenderer(EntityRendererProvider.Context context) {
        super(context, new FrogModel(context.bakeLayer(ModelLayers.FROG)), 0.3F);
    }

    public ResourceLocation getTextureLocation(Frog frog) {
        return (ResourceLocation)TEXTURE_BY_TYPE.get(frog.getVariant());
    }
}

