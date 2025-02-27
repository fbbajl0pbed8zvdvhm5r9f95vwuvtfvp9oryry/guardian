package net.minecraft.command.argument.packrat;

public interface ParsingRuleEntry<S, T> {
    Symbol<T> getSymbol();

    ParsingRule<S, T> getRule();
}

