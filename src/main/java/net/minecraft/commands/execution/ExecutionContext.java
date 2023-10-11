package net.minecraft.commands.execution;

import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.mojang.brigadier.context.ContextChain;
import com.mojang.logging.LogUtils;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.commands.ExecutionCommandSource;
import net.minecraft.commands.execution.tasks.BuildContexts;
import net.minecraft.commands.execution.tasks.CallFunction;
import net.minecraft.commands.functions.InstantiatedFunction;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;

public class ExecutionContext<T> implements AutoCloseable {
    private static final int MAX_QUEUE_DEPTH = 10000000;
    private static final Logger LOGGER = LogUtils.getLogger();
    private final int commandLimit;
    private final int forkLimit;
    private final ProfilerFiller profiler;
    @Nullable
    private TraceCallbacks tracer;
    private int commandQuota;
    private boolean queueOverflow;
    private final Deque<CommandQueueEntry<T>> commandQueue = Queues.newArrayDeque();
    private final List<CommandQueueEntry<T>> newTopCommands = Lists.newArrayList();

    public ExecutionContext(int i, int j, ProfilerFiller profilerFiller) {
        this.commandLimit = i;
        this.forkLimit = j;
        this.profiler = profilerFiller;
        this.commandQuota = i;
    }

    public void queueInitialFunctionCall(InstantiatedFunction<T> instantiatedFunction, T object) {
        this.queueNext(new CommandQueueEntry(0, (new CallFunction(instantiatedFunction)).bind(object)));
    }

    public static <T extends ExecutionCommandSource<T>> void queueInitialCommandExecution(ExecutionContext<T> executionContext, String string, ContextChain<T> contextChain, T executionCommandSource) {
        executionContext.queueNext(new CommandQueueEntry(0, new BuildContexts.TopLevel(string, contextChain, executionCommandSource)));
    }

    private void handleQueueOverflow() {
        this.queueOverflow = true;
        this.newTopCommands.clear();
        this.commandQueue.clear();
    }

    public void queueNext(CommandQueueEntry<T> commandQueueEntry) {
        if (this.newTopCommands.size() + this.commandQueue.size() > 10000000) {
            this.handleQueueOverflow();
        }

        if (!this.queueOverflow) {
            this.newTopCommands.add(commandQueueEntry);
        }

    }

    public void discardAtDepthOrHigher(int i) {
        while(!this.commandQueue.isEmpty() && ((CommandQueueEntry)this.commandQueue.peek()).depth() >= i) {
            this.commandQueue.removeFirst();
        }

    }

    public void runCommandQueue() {
        List var10000 = Lists.reverse(this.newTopCommands);
        Deque var10001 = this.commandQueue;
        Objects.requireNonNull(var10001);
        var10000.forEach(var10001::addFirst);
        this.newTopCommands.clear();

        while(!this.commandQueue.isEmpty()) {
            if (this.commandQuota == 0) {
                LOGGER.info((String)"Command execution stopped due to limit (executed {} commands)", (Object)this.commandLimit);
                break;
            }

            CommandQueueEntry<T> commandQueueEntry = (CommandQueueEntry)this.commandQueue.removeFirst();
            commandQueueEntry.execute(this);
            if (this.queueOverflow) {
                LOGGER.error((String)"Command execution stopped due to command queue overflow (max {})", (Object)10000000);
                break;
            }

            var10000 = Lists.reverse(this.newTopCommands);
            var10001 = this.commandQueue;
            Objects.requireNonNull(var10001);
            var10000.forEach(var10001::addFirst);
            this.newTopCommands.clear();
        }

    }

    public void tracer(@Nullable TraceCallbacks traceCallbacks) {
        this.tracer = traceCallbacks;
    }

    @Nullable
    public TraceCallbacks tracer() {
        return this.tracer;
    }

    public ProfilerFiller profiler() {
        return this.profiler;
    }

    public int forkLimit() {
        return this.forkLimit;
    }

    public void incrementCost() {
        --this.commandQuota;
    }

    public void close() {
        if (this.tracer != null) {
            this.tracer.close();
        }

    }
}

