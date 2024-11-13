package net.minecraft.client.renderer.item;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperties;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public class ConditionalItemModel implements ItemModel {
    private final ConditionalItemModelProperty property;
    private final ItemModel onTrue;
    private final ItemModel onFalse;

    public ConditionalItemModel(ConditionalItemModelProperty conditionalItemModelProperty, ItemModel itemModel, ItemModel itemModel2) {
        this.property = conditionalItemModelProperty;
        this.onTrue = itemModel;
        this.onFalse = itemModel2;
    }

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
        (this.property.get(itemStack, clientLevel, livingEntity, i, itemDisplayContext) ? this.onTrue : this.onFalse)
            .update(itemStackRenderState, itemStack, itemModelResolver, itemDisplayContext, clientLevel, livingEntity, i);
    }

    @Environment(EnvType.CLIENT)
    public record Unbaked(ConditionalItemModelProperty property, ItemModel.Unbaked onTrue, ItemModel.Unbaked onFalse) implements ItemModel.Unbaked {
        public static final MapCodec<ConditionalItemModel.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    ConditionalItemModelProperties.MAP_CODEC.forGetter(ConditionalItemModel.Unbaked::property),
                    ItemModels.CODEC.fieldOf("on_true").forGetter(ConditionalItemModel.Unbaked::onTrue),
                    ItemModels.CODEC.fieldOf("on_false").forGetter(ConditionalItemModel.Unbaked::onFalse)
                )
                .apply(instance, ConditionalItemModel.Unbaked::new)
        );

        @Override
        public MapCodec<ConditionalItemModel.Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public ItemModel bake(ItemModel.BakingContext bakingContext) {
            return new ConditionalItemModel(this.property, this.onTrue.bake(bakingContext), this.onFalse.bake(bakingContext));
        }

        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
            this.onTrue.resolveDependencies(resolver);
            this.onFalse.resolveDependencies(resolver);
        }
    }
}

