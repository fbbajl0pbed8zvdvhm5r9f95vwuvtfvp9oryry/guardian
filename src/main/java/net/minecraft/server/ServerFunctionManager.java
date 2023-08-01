package net.minecraft.server;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.IntConsumer;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandFunction;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.FunctionInstantiationException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.GameRules;

public class ServerFunctionManager {
    private static final Component NO_RECURSIVE_TRACES = Component.translatable("commands.debug.function.noRecursion");
    private static final ResourceLocation TICK_FUNCTION_TAG = new ResourceLocation("tick");
    private static final ResourceLocation LOAD_FUNCTION_TAG = new ResourceLocation("load");
    final MinecraftServer server;
    @Nullable
    private ExecutionContext context;
    private List<CommandFunction> ticking = ImmutableList.of();
    private boolean postReload;
    private ServerFunctionLibrary library;

    public ServerFunctionManager(MinecraftServer minecraftServer, ServerFunctionLibrary serverFunctionLibrary) {
        this.server = minecraftServer;
        this.library = serverFunctionLibrary;
        this.postReload(serverFunctionLibrary);
    }

    public int getCommandLimit() {
        return this.server.getGameRules().getInt(GameRules.RULE_MAX_COMMAND_CHAIN_LENGTH);
    }

    public CommandDispatcher<CommandSourceStack> getDispatcher() {
        return this.server.getCommands().getDispatcher();
    }

    public void tick() {
        if (this.postReload) {
            this.postReload = false;
            Collection<CommandFunction> collection = this.library.getTag(LOAD_FUNCTION_TAG);
            this.executeTagFunctions(collection, LOAD_FUNCTION_TAG);
        }

        this.executeTagFunctions(this.ticking, TICK_FUNCTION_TAG);
    }

    private void executeTagFunctions(Collection<CommandFunction> collection, ResourceLocation resourceLocation) {
        ProfilerFiller var10000 = this.server.getProfiler();
        Objects.requireNonNull(resourceLocation);
        var10000.push(resourceLocation::toString);
        Iterator var3 = collection.iterator();

        while(var3.hasNext()) {
            CommandFunction commandFunction = (CommandFunction)var3.next();
            this.execute(commandFunction, this.getGameLoopSender());
        }

        this.server.getProfiler().pop();
    }

    public int execute(CommandFunction commandFunction, CommandSourceStack commandSourceStack) {
        try {
            return this.execute(commandFunction, commandSourceStack, (TraceCallbacks)null, (CompoundTag)null);
        } catch (FunctionInstantiationException var4) {
            return 0;
        }
    }

    public int execute(CommandFunction commandFunction, CommandSourceStack commandSourceStack, @Nullable TraceCallbacks traceCallbacks, @Nullable CompoundTag compoundTag) throws FunctionInstantiationException {
        CommandFunction commandFunction2 = commandFunction.instantiate(compoundTag, this.getDispatcher(), commandSourceStack);
        if (this.context != null) {
            if (traceCallbacks != null) {
                this.context.reportError(NO_RECURSIVE_TRACES.getString());
                return 0;
            } else {
                this.context.delayFunctionCall(commandFunction2, commandSourceStack);
                return 0;
            }
        } else {
            int var6;
            try {
                this.context = new ExecutionContext(traceCallbacks);
                var6 = this.context.runTopCommand(commandFunction2, commandSourceStack);
            } finally {
                this.context = null;
            }

            return var6;
        }
    }

    public void replaceLibrary(ServerFunctionLibrary serverFunctionLibrary) {
        this.library = serverFunctionLibrary;
        this.postReload(serverFunctionLibrary);
    }

    private void postReload(ServerFunctionLibrary serverFunctionLibrary) {
        this.ticking = ImmutableList.copyOf(serverFunctionLibrary.getTag(TICK_FUNCTION_TAG));
        this.postReload = true;
    }

    public CommandSourceStack getGameLoopSender() {
        return this.server.createCommandSourceStack().withPermission(2).withSuppressedOutput();
    }

    public Optional<CommandFunction> get(ResourceLocation resourceLocation) {
        return this.library.getFunction(resourceLocation);
    }

    public Collection<CommandFunction> getTag(ResourceLocation resourceLocation) {
        return this.library.getTag(resourceLocation);
    }

    public Iterable<ResourceLocation> getFunctionNames() {
        return this.library.getFunctions().keySet();
    }

    public Iterable<ResourceLocation> getTagNames() {
        return this.library.getAvailableTags();
    }

    public interface TraceCallbacks {
        void onCommand(int var1, String var2);

        void onReturn(int var1, String var2, int var3);

        void onError(int var1, String var2);

        void onCall(int var1, ResourceLocation var2, int var3);
    }

    private class ExecutionContext {
        private int depth;
        @Nullable
        private final TraceCallbacks tracer;
        private final Deque<QueuedCommand> commandQueue = Queues.newArrayDeque();
        private final List<QueuedCommand> nestedCalls = Lists.newArrayList();
        boolean abortCurrentDepth = false;

        ExecutionContext(@Nullable TraceCallbacks traceCallbacks) {
            this.tracer = traceCallbacks;
        }

        void delayFunctionCall(CommandFunction commandFunction, CommandSourceStack commandSourceStack) {
            int i = ServerFunctionManager.this.getCommandLimit();
            CommandSourceStack commandSourceStack2 = this.wrapSender(commandSourceStack);
            if (this.commandQueue.size() + this.nestedCalls.size() < i) {
                this.nestedCalls.add(new QueuedCommand(commandSourceStack2, this.depth, new CommandFunction.FunctionEntry(commandFunction)));
            }

        }

        private CommandSourceStack wrapSender(CommandSourceStack commandSourceStack) {
            IntConsumer intConsumer = commandSourceStack.getReturnValueConsumer();
            return intConsumer instanceof AbortingReturnValueConsumer ? commandSourceStack : commandSourceStack.withReturnValueConsumer(new AbortingReturnValueConsumer(intConsumer));
        }

        int runTopCommand(CommandFunction commandFunction, CommandSourceStack commandSourceStack) {
            int i = ServerFunctionManager.this.getCommandLimit();
            CommandSourceStack commandSourceStack2 = this.wrapSender(commandSourceStack);
            int j = 0;
            CommandFunction.Entry[] entrys = commandFunction.getEntries();

            for(int k = entrys.length - 1; k >= 0; --k) {
                this.commandQueue.push(new QueuedCommand(commandSourceStack2, 0, entrys[k]));
            }

            do {
                if (this.commandQueue.isEmpty()) {
                    return j;
                }

                try {
                    QueuedCommand queuedCommand = (QueuedCommand)this.commandQueue.removeFirst();
                    ProfilerFiller var10000 = ServerFunctionManager.this.server.getProfiler();
                    Objects.requireNonNull(queuedCommand);
                    var10000.push(queuedCommand::toString);
                    this.depth = queuedCommand.depth;
                    queuedCommand.execute(ServerFunctionManager.this, this.commandQueue, i, this.tracer);
                    if (!this.abortCurrentDepth) {
                        if (!this.nestedCalls.isEmpty()) {
                            List var11 = Lists.reverse(this.nestedCalls);
                            Deque var10001 = this.commandQueue;
                            Objects.requireNonNull(var10001);
                            var11.forEach(var10001::addFirst);
                        }
                    } else {
                        while(!this.commandQueue.isEmpty() && ((QueuedCommand)this.commandQueue.peek()).depth >= this.depth) {
                            this.commandQueue.removeFirst();
                        }

                        this.abortCurrentDepth = false;
                    }

                    this.nestedCalls.clear();
                } finally {
                    ServerFunctionManager.this.server.getProfiler().pop();
                }

                ++j;
            } while(j < i);

            return j;
        }

        public void reportError(String string) {
            if (this.tracer != null) {
                this.tracer.onError(this.depth, string);
            }

        }

        class AbortingReturnValueConsumer implements IntConsumer {
            private final IntConsumer wrapped;

            AbortingReturnValueConsumer(IntConsumer intConsumer) {
                this.wrapped = intConsumer;
            }

            public void accept(int i) {
                this.wrapped.accept(i);
                ExecutionContext.this.abortCurrentDepth = true;
            }
        }
    }

    public static class QueuedCommand {
        private final CommandSourceStack sender;
        final int depth;
        private final CommandFunction.Entry entry;

        public QueuedCommand(CommandSourceStack commandSourceStack, int i, CommandFunction.Entry entry) {
            this.sender = commandSourceStack;
            this.depth = i;
            this.entry = entry;
        }

        public void execute(ServerFunctionManager serverFunctionManager, Deque<QueuedCommand> deque, int i, @Nullable TraceCallbacks traceCallbacks) {
            try {
                this.entry.execute(serverFunctionManager, this.sender, deque, i, this.depth, traceCallbacks);
            } catch (CommandSyntaxException var6) {
                if (traceCallbacks != null) {
                    traceCallbacks.onError(this.depth, var6.getRawMessage().getString());
                }
            } catch (Exception var7) {
                if (traceCallbacks != null) {
                    traceCallbacks.onError(this.depth, var7.getMessage());
                }
            }

        }

        public String toString() {
            return this.entry.toString();
        }
    }
}

