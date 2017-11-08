package net.minecraft.command.argument;

import com.mojang.brigadier.exceptions.CommandSyntaxException;

public interface EntitySelectorOption {
    void apply(EntitySelectorParser entitySelectorParser) throws CommandSyntaxException;
}

