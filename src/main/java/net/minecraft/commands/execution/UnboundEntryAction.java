package net.minecraft.commands.execution;

import com.mojang.brigadier.exceptions.CommandSyntaxException;

@FunctionalInterface
public interface UnboundEntryAction<T> {
    void execute(T var1, ExecutionContext<T> var2, int var3) throws CommandSyntaxException;

    default EntryAction<T> bind(T object) {
        return (executionContext, i) -> {
            this.execute(object, executionContext, i);
        };
    }
}

