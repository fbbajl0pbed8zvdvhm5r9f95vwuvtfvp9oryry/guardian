package net.minecraft.world.gen.loot;

import net.minecraft.resource.Identifier;

public class LootContextParameter<T> {
    private final Identifier key;

    public LootContextParameter(Identifier identifier) {
        this.key = identifier;
    }

    public Identifier getKey() {
        return this.key;
    }

    @Override
    public String toString() {
        return "<parameter " + this.key + ">";
    }
}

