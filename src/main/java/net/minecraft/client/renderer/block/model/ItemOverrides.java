package net.minecraft.client.renderer.block.model;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.item.ItemPropertyFunction;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public class ItemOverrides {
    public static final ItemOverrides EMPTY = new ItemOverrides();
    private final BakedOverride[] overrides;
    private final ResourceLocation[] properties;

    private ItemOverrides() {
        this.overrides = new BakedOverride[0];
        this.properties = new ResourceLocation[0];
    }

    public ItemOverrides(ModelBakery modelBakery, BlockModel blockModel, Function<ResourceLocation, UnbakedModel> function, List<ItemOverride> list) {
        this.properties = (ResourceLocation[])list.stream().flatMap(ItemOverride::getPredicates).map(ItemOverride.Predicate::getProperty).distinct().toArray((ix) -> {
            return new ResourceLocation[ix];
        });
        Object2IntMap<ResourceLocation> object2IntMap = new Object2IntOpenHashMap();

        for(int i = 0; i < this.properties.length; ++i) {
            object2IntMap.put(this.properties[i], i);
        }

        List<BakedOverride> list2 = Lists.newArrayList();

        for(int j = list.size() - 1; j >= 0; --j) {
            ItemOverride itemOverride = (ItemOverride)list.get(j);
            BakedModel bakedModel = this.bakeModel(modelBakery, blockModel, function, itemOverride);
            PropertyMatcher[] propertyMatchers = (PropertyMatcher[])itemOverride.getPredicates().map((predicate) -> {
                int i = object2IntMap.getInt(predicate.getProperty());
                return new PropertyMatcher(i, predicate.getValue());
            }).toArray((ix) -> {
                return new PropertyMatcher[ix];
            });
            list2.add(new BakedOverride(propertyMatchers, bakedModel));
        }

        this.overrides = (BakedOverride[])list2.toArray(new BakedOverride[0]);
    }

    @Nullable
    private BakedModel bakeModel(ModelBakery modelBakery, BlockModel blockModel, Function<ResourceLocation, UnbakedModel> function, ItemOverride itemOverride) {
        UnbakedModel unbakedModel = (UnbakedModel)function.apply(itemOverride.getModel());
        return Objects.equals(unbakedModel, blockModel) ? null : modelBakery.bake(itemOverride.getModel(), BlockModelRotation.X0_Y0);
    }

    @Nullable
    public BakedModel resolve(BakedModel bakedModel, ItemStack itemStack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity livingEntity, int i) {
        if (this.overrides.length != 0) {
            Item item = itemStack.getItem();
            int j = this.properties.length;
            float[] fs = new float[j];

            for(int k = 0; k < j; ++k) {
                ResourceLocation resourceLocation = this.properties[k];
                ItemPropertyFunction itemPropertyFunction = ItemProperties.getProperty(item, resourceLocation);
                if (itemPropertyFunction != null) {
                    fs[k] = itemPropertyFunction.call(itemStack, clientLevel, livingEntity, i);
                } else {
                    fs[k] = Float.NEGATIVE_INFINITY;
                }
            }

            BakedOverride[] var16 = this.overrides;
            int var14 = var16.length;

            for(int var15 = 0; var15 < var14; ++var15) {
                BakedOverride bakedOverride = var16[var15];
                if (bakedOverride.test(fs)) {
                    BakedModel bakedModel2 = bakedOverride.model;
                    if (bakedModel2 == null) {
                        return bakedModel;
                    }

                    return bakedModel2;
                }
            }
        }

        return bakedModel;
    }

    @Environment(EnvType.CLIENT)
    static class BakedOverride {
        private final PropertyMatcher[] matchers;
        @Nullable
        private final BakedModel model;

        private BakedOverride(PropertyMatcher[] propertyMatchers, @Nullable BakedModel bakedModel) {
            this.matchers = propertyMatchers;
            this.model = bakedModel;
        }

        private boolean test(float[] fs) {
            PropertyMatcher[] var2 = this.matchers;
            int var3 = var2.length;

            for(int var4 = 0; var4 < var3; ++var4) {
                PropertyMatcher propertyMatcher = var2[var4];
                float f = fs[propertyMatcher.index];
                if (f < propertyMatcher.value) {
                    return false;
                }
            }

            return true;
        }
    }

    @Environment(EnvType.CLIENT)
    static class PropertyMatcher {
        public final int index;
        public final float value;

        private PropertyMatcher(int i, float f) {
            this.index = i;
            this.value = f;
        }
    }
}

