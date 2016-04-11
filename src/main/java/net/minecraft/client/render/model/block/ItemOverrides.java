package net.minecraft.client.render.model.block;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class ItemOverrides {
    public static final ItemOverrides EMPTY = new ItemOverrides();
    private final List<ItemOverride> overrides = Lists.newArrayList();

    private ItemOverrides() {
    }

    public ItemOverrides(List<ItemOverride> list) {
        for (int i = list.size() - 1; i >= 0; i--) {
            this.overrides.add(list.get(i));
        }
    }

    @Nullable
    public Identifier resolve(ItemStack itemStack, @Nullable World world, @Nullable LivingEntity livingEntity) {
        if (!this.overrides.isEmpty()) {
            for (ItemOverride itemOverride : this.overrides) {
                if (itemOverride.test(itemStack, world, livingEntity)) {
                    return itemOverride.getModel();
                }
            }
        }

        return null;
    }
}

