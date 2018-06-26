package net.minecraft.client.render.model.block;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.client.resource.model.ModelRotation;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class ItemOverrides {
    public static final ItemOverrides EMPTY = new ItemOverrides();
    private final List<ItemOverride> overrides = Lists.newArrayList();
    private final List<BakedModel> overrideModels;

    private ItemOverrides() {
        this.overrideModels = Collections.emptyList();
    }

    public ItemOverrides(
        BlockModel blockModel, Function<Identifier, Model> function, Function<Identifier, TextureAtlasSprite> function2, List<ItemOverride> list
    ) {
        this.overrideModels = list.stream().map(itemOverride -> {
            Model model = function.apply(itemOverride.getModel());
            return Objects.equals(model, blockModel) ? null : model.bake(function, function2, ModelRotation.X0_Y0, false);
        }).collect(Collectors.toList());
        Collections.reverse(this.overrideModels);

        for (int i = list.size() - 1; i >= 0; i--) {
            this.overrides.add(list.get(i));
        }
    }

    @Nullable
    public BakedModel resolve(BakedModel bakedModel, ItemStack itemStack, @Nullable World world, @Nullable LivingEntity livingEntity) {
        if (!this.overrides.isEmpty()) {
            for (int i = 0; i < this.overrides.size(); i++) {
                ItemOverride itemOverride = this.overrides.get(i);
                if (itemOverride.test(itemStack, world, livingEntity)) {
                    BakedModel bakedModel2 = this.overrideModels.get(i);
                    if (bakedModel2 == null) {
                        return bakedModel;
                    }

                    return bakedModel2;
                }
            }
        }

        return bakedModel;
    }
}

