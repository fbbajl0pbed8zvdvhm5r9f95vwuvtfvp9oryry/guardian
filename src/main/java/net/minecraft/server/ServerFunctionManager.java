package net.minecraft.server;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandFunction;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.GameRules;

public class ServerFunctionManager {
    private static final Component NO_RECURSIVE_TRACES = Component.translatable("commands.debug.function.noRecursion");
    private static final ResourceLocation TICK_FUNCTION_TAG = new ResourceLocation("tick");
    private static final ResourceLocation LOAD_FUNCTION_TAG = new ResourceLocation("load");
    final MinecraftServer server;
    @Nullable
    private ServerFunctionManager.ExecutionContext context;
    private List<CommandFunction> ticking = ImmutableList.of();
    private boolean postReload;
    private ServerFunctionLibrary library;

    public ServerFunctionManager(MinecraftServer server, ServerFunctionLibrary library) {
        this.server = server;
        this.library = library;
        this.postReload(library);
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

    private void executeTagFunctions(Collection<CommandFunction> functionObjects, ResourceLocation identifier) {
        this.server.getProfiler().push(identifier::toString);

        for (CommandFunction commandFunction : functionObjects) {
            this.execute(commandFunction, this.getGameLoopSender());
        }

        this.server.getProfiler().pop();
    }

    public int execute(CommandFunction functionObject, CommandSourceStack source) {
        return this.execute(functionObject, source, null);
    }

    public int execute(CommandFunction functionObject, CommandSourceStack source, @Nullable ServerFunctionManager.TraceCallbacks tracer) {
        if (this.context != null) {
            if (tracer != null) {
                this.context.reportError(NO_RECURSIVE_TRACES.getString());
                return 0;
            } else {
                this.context.delayFunctionCall(functionObject, source);
                return 0;
            }
        } else {
            try {
                this.context = new ServerFunctionManager.ExecutionContext(tracer);
                return this.context.runTopCommand(functionObject, source);
            } finally {
                this.context = null;
            }
        }
    }

    public void replaceLibrary(ServerFunctionLibrary reloader) {
        this.library = reloader;
        this.postReload(reloader);
    }

    private void postReload(ServerFunctionLibrary reloader) {
        this.ticking = ImmutableList.copyOf(reloader.getTag(TICK_FUNCTION_TAG));
        this.postReload = true;
    }

    public CommandSourceStack getGameLoopSender() {
        return this.server.createCommandSourceStack().withPermission(2).withSuppressedOutput();
    }

    public Optional<CommandFunction> get(ResourceLocation functionIdentifier) {
        return this.library.getFunction(functionIdentifier);
    }

    public Collection<CommandFunction> getTag(ResourceLocation functionTagIdentifier) {
        return this.library.getTag(functionTagIdentifier);
    }

    public Iterable<ResourceLocation> getFunctionNames() {
        return this.library.getFunctions().keySet();
    }

    public Iterable<ResourceLocation> getTagNames() {
        return this.library.getAvailableTags();
    }

    class ExecutionContext {
        private int depth;
        @Nullable
        private final ServerFunctionManager.TraceCallbacks tracer;
        private final Deque<ServerFunctionManager.QueuedCommand> commandQueue = Queues.newArrayDeque();
        private final List<ServerFunctionManager.QueuedCommand> nestedCalls = Lists.newArrayList();

        ExecutionContext(@Nullable ServerFunctionManager.TraceCallbacks tracer) {
            this.tracer = tracer;
        }

        void delayFunctionCall(CommandFunction function, CommandSourceStack sender) {
            int i = ServerFunctionManager.this.getCommandLimit();
            if (this.commandQueue.size() + this.nestedCalls.size() < i) {
                this.nestedCalls.add(new ServerFunctionManager.QueuedCommand(sender, this.depth, new CommandFunction.FunctionEntry(function)));
            }
        }

        int runTopCommand(CommandFunction function, CommandSourceStack source) {
            int i = ServerFunctionManager.this.getCommandLimit();
            int j = 0;
            CommandFunction.Entry[] entrys = function.getEntries();

            for (int k = entrys.length - 1; k >= 0; k--) {
                this.commandQueue.push(new ServerFunctionManager.QueuedCommand(source, 0, entrys[k]));
            }

            while (!this.commandQueue.isEmpty()) {
                try {
                    ServerFunctionManager.QueuedCommand queuedCommand = this.commandQueue.removeFirst();
                    ServerFunctionManager.this.server.getProfiler().push(queuedCommand::toString);
                    this.depth = queuedCommand.depth;
                    queuedCommand.execute(ServerFunctionManager.this, this.commandQueue, i, this.tracer);
                    if (!this.nestedCalls.isEmpty()) {
                        Lists.reverse(this.nestedCalls).forEach(this.commandQueue::addFirst);
                        this.nestedCalls.clear();
                    }
                } finally {
                    ServerFunctionManager.this.server.getProfiler().pop();
                }

                if (++j >= i) {
                    return j;
                }
            }

            return j;
        }

        public void reportError(String error) {
            if (this.tracer != null) {
                this.tracer.onError(this.depth, error);
            }
        }
    }

    public static class QueuedCommand {
        private final CommandSourceStack sender;
        final int depth;
        private final CommandFunction.Entry entry;

        public QueuedCommand(CommandSourceStack sender, int depth, CommandFunction.Entry entry) {
            this.sender = sender;
            this.depth = depth;
            this.entry = entry;
        }

        public void execute(
            ServerFunctionManager serverFunctionManager,
            Deque<ServerFunctionManager.QueuedCommand> deque,
            int i,
            @Nullable ServerFunctionManager.TraceCallbacks traceCallbacks
        ) {
            try {
                this.entry.execute(serverFunctionManager, this.sender, deque, i, this.depth, traceCallbacks);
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

        @Override
        public String toString() {
            return this.entry.toString();
        }
    }

    public interface TraceCallbacks {
        void onCommand(int i, String string);

        void onReturn(int i, String string, int j);

        void onError(int i, String string);

        void onCall(int i, ResourceLocation resourceLocation, int j);
    }
}

