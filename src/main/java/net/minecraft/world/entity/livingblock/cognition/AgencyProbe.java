package net.minecraft.world.entity.livingblock.cognition;

public class AgencyProbe implements Agency {
    private int mutex;
    private int pursuedDesires;

    @Override
    public <V> Prize<V> inPursuitOf(final Desire<V> desire) {
        this.pursuedDesires = this.pursuedDesires | 1 << desire.index();
        return new Prize.None<>();
    }

    @Override
    public <V> Intent<V> withIntentTo(final Action<V> action) {
        this.mutex = this.mutex | 1 << action.index();
        return new Intent.None<>();
    }

    public int getMutex() {
        return this.mutex;
    }

    public int getPursuedDesires() {
        return this.pursuedDesires;
    }
}

