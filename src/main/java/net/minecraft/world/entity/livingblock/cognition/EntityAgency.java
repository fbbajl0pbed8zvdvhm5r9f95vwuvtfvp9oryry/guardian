package net.minecraft.world.entity.livingblock.cognition;

import java.util.Objects;
import net.minecraft.world.entity.livingblock.LivingBlock;

public record EntityAgency<T extends LivingBlock>(T entity) implements Agency {
    @Override
    public <V> Prize<V> inPursuitOf(final Desire<V> desire) {
        return new Prize<V>() {
            @Override
            public V get() {
                return Objects.requireNonNull(EntityAgency.this.entity.hopesAndDreams.getDesire(desire), "no object of desire");
            }

            @Override
            public void forget() {
                EntityAgency.this.entity.hopesAndDreams.forget(desire);
            }

            @Override
            public boolean exists() {
                return EntityAgency.this.entity.hopesAndDreams.hasDesire(desire);
            }
        };
    }

    @Override
    public <V> Intent<V> withIntentTo(final Action<V> action) {
        return action.intent().apply(this.entity);
    }
}

