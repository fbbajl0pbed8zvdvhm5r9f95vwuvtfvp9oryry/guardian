package net.minecraft.world;

public interface GameRuleGetter {
    <T extends GameRules.Rule<T>> T getRule(GameRules.Key<T> key);
}

