package net.minecraft.world.level.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;

public interface SuspiciousEffectHolder {
    List<EffectEntry> getSuspiciousEffects();

    static List<SuspiciousEffectHolder> getAllEffectHolders() {
        return (List)BuiltInRegistries.ITEM.stream().map(SuspiciousEffectHolder::tryGet).filter(Objects::nonNull).collect(Collectors.toList());
    }

    @Nullable
    static SuspiciousEffectHolder tryGet(ItemLike itemLike) {
        Item var3 = itemLike.asItem();
        if (var3 instanceof BlockItem blockItem) {
            Block var6 = blockItem.getBlock();
            if (var6 instanceof SuspiciousEffectHolder suspiciousEffectHolder) {
                return suspiciousEffectHolder;
            }
        }

        Item var2 = itemLike.asItem();
        if (var2 instanceof SuspiciousEffectHolder suspiciousEffectHolder2) {
            return suspiciousEffectHolder2;
        } else {
            return null;
        }
    }

    public static record EffectEntry(MobEffect effect, int duration) {
        public static final Codec<EffectEntry> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(BuiltInRegistries.MOB_EFFECT.byNameCodec().fieldOf("id").forGetter(EffectEntry::effect), Codec.INT.optionalFieldOf("duration", 160).forGetter(EffectEntry::duration)).apply(instance, (BiFunction)(EffectEntry::new));
        });
        public static final Codec<List<EffectEntry>> LIST_CODEC;

        public EffectEntry(MobEffect mobEffect, int i) {
            this.effect = mobEffect;
            this.duration = i;
        }

        public MobEffectInstance createEffectInstance() {
            return new MobEffectInstance(this.effect, this.duration);
        }

        public MobEffect effect() {
            return this.effect;
        }

        public int duration() {
            return this.duration;
        }

        static {
            LIST_CODEC = CODEC.listOf();
        }
    }
}

