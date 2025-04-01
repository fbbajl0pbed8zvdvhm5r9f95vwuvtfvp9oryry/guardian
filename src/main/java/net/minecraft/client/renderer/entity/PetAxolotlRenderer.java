package net.minecraft.client.renderer.entity;

import com.google.common.collect.Maps;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.model.AxolotlModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.AxolotlRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.pets.PetAxolotl;

@Environment(EnvType.CLIENT)
public class PetAxolotlRenderer extends AgeableMobRenderer<PetAxolotl, AxolotlRenderState, AxolotlModel> {
    private static final Map<Axolotl.Variant, ResourceLocation> TEXTURE_BY_TYPE = Util.make(
        Maps.newHashMap(),
        hashMap -> {
            for (Axolotl.Variant variant : Axolotl.Variant.values()) {
                hashMap.put(
                    variant, ResourceLocation.withDefaultNamespace(String.format(Locale.ROOT, "textures/entity/axolotl/axolotl_%s.png", variant.getName()))
                );
            }
        }
    );

    public PetAxolotlRenderer(EntityRendererProvider.Context context) {
        super(context, new AxolotlModel(context.bakeLayer(ModelLayers.AXOLOTL)), new AxolotlModel(context.bakeLayer(ModelLayers.AXOLOTL_BABY)), 0.5F);
    }

    public ResourceLocation getTextureLocation(AxolotlRenderState axolotlRenderState) {
        return TEXTURE_BY_TYPE.get(axolotlRenderState.variant);
    }

    public AxolotlRenderState createRenderState() {
        return new AxolotlRenderState();
    }

    public void extractRenderState(PetAxolotl petAxolotl, AxolotlRenderState axolotlRenderState, float f) {
        super.extractRenderState(petAxolotl, axolotlRenderState, f);
        axolotlRenderState.variant = petAxolotl.getVariant();
        axolotlRenderState.inWaterFactor = petAxolotl.inWaterAnimator.getFactor(f);
        axolotlRenderState.onGroundFactor = petAxolotl.onGroundAnimator.getFactor(f);
        axolotlRenderState.movingFactor = petAxolotl.movingAnimator.getFactor(f);
    }
}

