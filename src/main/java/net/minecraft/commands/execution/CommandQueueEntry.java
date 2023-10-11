package net.minecraft.commands.execution;

import com.mojang.brigadier.exceptions.CommandSyntaxException;

public record CommandQueueEntry<T>(int depth, EntryAction<T> action) {
    public void execute(ExecutionContext<T> executionContext) {
        TraceCallbacks traceCallbacks = executionContext.tracer();

        try {
            this.action.execute(executionContext, this.depth);
        } catch (CommandSyntaxException commandSyntaxException) {
            if (traceCallbacks != null) {
                traceCallbacks.onError(this.depth, commandSyntaxException.getRawMessage().getString());
            }
        } catch (Exception exception) {
            if (traceCallbacks != null) {
                traceCallbacks.onError(this.depth, exception.getMessage());
            }
        }
    }
}

