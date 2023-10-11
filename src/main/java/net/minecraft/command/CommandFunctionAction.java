package net.minecraft.command;

import java.util.List;
import net.minecraft.server.function.Procedure;
import net.minecraft.server.function.Tracer;

public class CommandFunctionAction<T> implements SourcedCommandAction<T> {
    private final Procedure<T> function;

    public CommandFunctionAction(Procedure<T> function) {
        this.function = function;
    }

    @Override
    public void execute(T source, CommandExecutionContext<T> context, int depth) {
        context.decrementCommandQuota();
        List<SourcedCommandAction<T>> list = this.function.entries();
        Tracer tracer = context.getTracer();
        if (tracer != null) {
            tracer.traceFunctionCall(depth, this.function.id(), this.function.entries().size());
        }

        SteppedCommandAction.enqueueCommands(context, depth + 1, list, (depthx, action) -> new CommandQueueEntry<>(depthx, action.bind(source)));
    }
}

