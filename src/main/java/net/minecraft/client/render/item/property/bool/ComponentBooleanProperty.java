package net.minecraft.client.render.item.property.bool;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ModelTransformationMode;
import net.minecraft.predicate.item.ItemSubPredicate;

@Environment(EnvType.CLIENT)
public record ComponentBooleanProperty(ItemSubPredicate.TypedSubPredicate<?> predicate) implements BooleanProperty {
    public static final MapCodec<ComponentBooleanProperty> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(ItemSubPredicate.createCodec("predicate").forGetter(ComponentBooleanProperty::predicate))
            .apply(instance, ComponentBooleanProperty::new)
    );

    @Override
    public boolean test(ItemStack stack, @Nullable ClientWorld world, @Nullable LivingEntity entity, int seed, ModelTransformationMode transformationMode) {
        return this.predicate.predicate().test(stack);
    }

    @Override
    public MapCodec<ComponentBooleanProperty> getCodec() {
        return CODEC;
    }
}

