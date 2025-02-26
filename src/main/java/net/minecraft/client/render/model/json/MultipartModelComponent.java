package net.minecraft.client.render.model.json;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1087$class_10892;
import net.minecraft.state.State;
import net.minecraft.state.StateManager;

@Environment(EnvType.CLIENT)
public record MultipartModelComponent(Optional<MultipartModelCondition> selector, class_1087$class_10892 model) {
    public static final Codec<MultipartModelComponent> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                MultipartModelCondition.CODEC.optionalFieldOf("when").forGetter(MultipartModelComponent::selector),
                class_1087$class_10892.field_57944.fieldOf("apply").forGetter(MultipartModelComponent::model)
            )
            .apply(instance, MultipartModelComponent::new)
    );

    public <O, S extends State<O, S>> Predicate<S> init(StateManager<O, S> value) {
        return this.selector.<Predicate<S>>map(multipartModelCondition -> multipartModelCondition.instantiate(value)).orElse(state -> true);
    }
}

