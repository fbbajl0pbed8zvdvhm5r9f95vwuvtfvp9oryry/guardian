package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SuspiciousStewItem;
import net.minecraft.world.level.block.SuspiciousEffectHolder;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;

public class SetStewEffectFunction extends LootItemConditionalFunction {
    private static final Codec<List<EffectEntry>> EFFECTS_LIST;
    public static final Codec<SetStewEffectFunction> CODEC;
    private final List<EffectEntry> effects;

    SetStewEffectFunction(List<LootItemCondition> list, List<EffectEntry> list2) {
        super(list);
        this.effects = list2;
    }

    public LootItemFunctionType getType() {
        return LootItemFunctions.SET_STEW_EFFECT;
    }

    public Set<LootContextParam<?>> getReferencedContextParams() {
        return (Set)this.effects.stream().flatMap((effectEntry) -> {
            return effectEntry.duration().getReferencedContextParams().stream();
        }).collect(ImmutableSet.toImmutableSet());
    }

    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        if (itemStack.is(Items.SUSPICIOUS_STEW) && !this.effects.isEmpty()) {
            EffectEntry effectEntry = (EffectEntry)Util.getRandom(this.effects, lootContext.getRandom());
            MobEffect mobEffect = (MobEffect)effectEntry.effect().value();
            int i = effectEntry.duration().getInt(lootContext);
            if (!mobEffect.isInstantenous()) {
                i *= 20;
            }

            SuspiciousStewItem.appendMobEffects(itemStack, List.of(new SuspiciousEffectHolder.EffectEntry(mobEffect, i)));
            return itemStack;
        } else {
            return itemStack;
        }
    }

    public static Builder stewEffect() {
        return new Builder();
    }

    static {
        EFFECTS_LIST = ExtraCodecs.validate(SetStewEffectFunction.EffectEntry.CODEC.listOf(), (list) -> {
            Set<Holder<MobEffect>> set = new ObjectOpenHashSet();
            Iterator var2 = list.iterator();

            EffectEntry effectEntry;
            do {
                if (!var2.hasNext()) {
                    return DataResult.success(list);
                }

                effectEntry = (EffectEntry)var2.next();
            } while(set.add(effectEntry.effect()));

            return DataResult.error(() -> {
                return "Encountered duplicate mob effect: '" + effectEntry.effect() + "'";
            });
        });
        CODEC = RecordCodecBuilder.create((instance) -> {
            return commonFields(instance).and((App)ExtraCodecs.strictOptionalField(EFFECTS_LIST, "effects", List.of()).forGetter((setStewEffectFunction) -> {
                return setStewEffectFunction.effects;
            })).apply(instance, (BiFunction)(SetStewEffectFunction::new));
        });
    }

    private static record EffectEntry(Holder<MobEffect> effect, NumberProvider duration) {
        public static final Codec<EffectEntry> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(BuiltInRegistries.MOB_EFFECT.holderByNameCodec().fieldOf("type").forGetter(EffectEntry::effect), NumberProviders.CODEC.fieldOf("duration").forGetter(EffectEntry::duration)).apply(instance, (BiFunction)(EffectEntry::new));
        });

        EffectEntry(Holder<MobEffect> holder, NumberProvider numberProvider) {
            this.effect = holder;
            this.duration = numberProvider;
        }

        public Holder<MobEffect> effect() {
            return this.effect;
        }

        public NumberProvider duration() {
            return this.duration;
        }
    }

    public static class Builder extends LootItemConditionalFunction.Builder<Builder> {
        private final ImmutableList.Builder<EffectEntry> effects = ImmutableList.builder();

        protected Builder getThis() {
            return this;
        }

        public Builder withEffect(MobEffect mobEffect, NumberProvider numberProvider) {
            this.effects.add((Object)(new EffectEntry(mobEffect.builtInRegistryHolder(), numberProvider)));
            return this;
        }

        public LootItemFunction build() {
            return new SetStewEffectFunction(this.getConditions(), this.effects.build());
        }
    }
}

