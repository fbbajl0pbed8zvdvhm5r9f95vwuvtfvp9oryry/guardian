package net.minecraft.commands.execution;

import com.mojang.brigadier.exceptions.CommandSyntaxException;

public record CommandQueueEntry<T>(int depth, EntryAction<T> action) {
    public CommandQueueEntry(int i, EntryAction<T> entryAction) {
        this.depth = i;
        this.action = entryAction;
    }

    public void execute(ExecutionContext<T> executionContext) {
        TraceCallbacks traceCallbacks = executionContext.tracer();

        try {
            this.action.execute(executionContext, this.depth);
        } catch (CommandSyntaxException var4) {
            if (traceCallbacks != null) {
                traceCallbacks.onError(this.depth, var4.getRawMessage().getString());
            }
        } catch (Exception var5) {
            if (traceCallbacks != null) {
                traceCallbacks.onError(this.depth, var5.getMessage());
            }
        }

    }

    public int depth() {
        return this.depth;
    }

    public EntryAction<T> action() {
        return this.action;
    }
}

