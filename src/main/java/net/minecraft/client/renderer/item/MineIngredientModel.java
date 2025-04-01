package net.minecraft.client.renderer.item;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.WorldModifiers;

@Environment(EnvType.CLIENT)
public class MineIngredientModel implements ItemModel {
    static final ItemModel INSTANCE = new MineIngredientModel();

    @Override
    public void update(
        ItemStackRenderState itemStackRenderState,
        ItemStack itemStack,
        ItemModelResolver itemModelResolver,
        ItemDisplayContext itemDisplayContext,
        @Nullable ClientLevel clientLevel,
        @Nullable LivingEntity livingEntity,
        int i
    ) {
        WorldModifiers worldModifiers = itemStack.getOrDefault(DataComponents.WORLD_MODIFIERS, WorldModifiers.EMPTY);
        Optional<ResourceLocation> optional = worldModifiers.effects()
            .stream()
            .flatMap(worldEffect -> Optional.ofNullable(worldEffect.itemModel()).stream())
            .findFirst();
        if (optional.isPresent()) {
            ItemModel itemModel = itemModelResolver.get(optional.get());
            itemModel.update(itemStackRenderState, itemStack, itemModelResolver, itemDisplayContext, clientLevel, livingEntity, i);
        }
    }

    @Environment(EnvType.CLIENT)
    public record Unbaked() implements ItemModel.Unbaked {
        public static final MapCodec<MineIngredientModel.Unbaked> MAP_CODEC = MapCodec.unit(new MineIngredientModel.Unbaked());

        @Override
        public MapCodec<MineIngredientModel.Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public ItemModel bake(ItemModel.BakingContext bakingContext) {
            return MineIngredientModel.INSTANCE;
        }

        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
        }
    }
}

