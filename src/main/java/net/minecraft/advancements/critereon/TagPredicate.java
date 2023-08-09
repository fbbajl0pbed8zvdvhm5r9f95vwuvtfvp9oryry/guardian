package net.minecraft.advancements.critereon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

public record TagPredicate<T>(TagKey<T> tag, boolean expected) {
    public TagPredicate(TagKey<T> tagKey, boolean bl) {
        this.tag = tagKey;
        this.expected = bl;
    }

    public static <T> Codec<TagPredicate<T>> codec(ResourceKey<? extends Registry<T>> resourceKey) {
        return RecordCodecBuilder.create((instance) -> {
            return instance.group(TagKey.codec(resourceKey).fieldOf("id").forGetter(TagPredicate::tag), Codec.BOOL.fieldOf("expected").forGetter(TagPredicate::expected)).apply(instance, (BiFunction)(TagPredicate::new));
        });
    }

    public static <T> TagPredicate<T> is(TagKey<T> tagKey) {
        return new TagPredicate(tagKey, true);
    }

    public static <T> TagPredicate<T> isNot(TagKey<T> tagKey) {
        return new TagPredicate(tagKey, false);
    }

    public boolean matches(Holder<T> holder) {
        return holder.is(this.tag) == this.expected;
    }

    public TagKey<T> tag() {
        return this.tag;
    }

    public boolean expected() {
        return this.expected;
    }
}

