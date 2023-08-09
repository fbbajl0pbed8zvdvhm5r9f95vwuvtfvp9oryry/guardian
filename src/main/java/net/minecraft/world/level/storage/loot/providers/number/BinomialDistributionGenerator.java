package net.minecraft.world.level.storage.loot.providers.number;

import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Set;
import java.util.function.BiFunction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;

public record BinomialDistributionGenerator(NumberProvider n, NumberProvider p) implements NumberProvider {
    public static final Codec<BinomialDistributionGenerator> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(NumberProviders.CODEC.fieldOf("n").forGetter(BinomialDistributionGenerator::n), NumberProviders.CODEC.fieldOf("p").forGetter(BinomialDistributionGenerator::p)).apply(instance, (BiFunction)(BinomialDistributionGenerator::new));
    });

    public BinomialDistributionGenerator(NumberProvider numberProvider, NumberProvider numberProvider2) {
        this.n = numberProvider;
        this.p = numberProvider2;
    }

    public LootNumberProviderType getType() {
        return NumberProviders.BINOMIAL;
    }

    public int getInt(LootContext lootContext) {
        int i = this.n.getInt(lootContext);
        float f = this.p.getFloat(lootContext);
        RandomSource randomSource = lootContext.getRandom();
        int j = 0;

        for(int k = 0; k < i; ++k) {
            if (randomSource.nextFloat() < f) {
                ++j;
            }
        }

        return j;
    }

    public float getFloat(LootContext lootContext) {
        return (float)this.getInt(lootContext);
    }

    public static BinomialDistributionGenerator binomial(int i, float f) {
        return new BinomialDistributionGenerator(ConstantValue.exactly((float)i), ConstantValue.exactly(f));
    }

    public Set<LootContextParam<?>> getReferencedContextParams() {
        return Sets.union(this.n.getReferencedContextParams(), this.p.getReferencedContextParams());
    }

    public NumberProvider n() {
        return this.n;
    }

    public NumberProvider p() {
        return this.p;
    }
}

