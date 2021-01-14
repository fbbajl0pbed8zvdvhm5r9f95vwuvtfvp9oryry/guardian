package net.minecraft.server;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import net.minecraft.commands.CommandFunction;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.Tag;
import net.minecraft.world.level.GameRules;

public class ServerFunctionManager {
    private static final ResourceLocation TICK_FUNCTION_TAG = new ResourceLocation("tick");
    private static final ResourceLocation LOAD_FUNCTION_TAG = new ResourceLocation("load");
    private final MinecraftServer server;
    private boolean isInFunction;
    private final ArrayDeque<ServerFunctionManager.QueuedCommand> commandQueue = new ArrayDeque<>();
    private final List<ServerFunctionManager.QueuedCommand> nestedCalls = Lists.newArrayList();
    private final List<CommandFunction> ticking = Lists.newArrayList();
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
        this.executeTagFunctions(this.ticking, TICK_FUNCTION_TAG);
        if (this.postReload) {
            this.postReload = false;
            Collection<CommandFunction> collection = this.library.getTags().getTagOrEmpty(LOAD_FUNCTION_TAG).getValues();
            this.executeTagFunctions(collection, LOAD_FUNCTION_TAG);
        }
    }

    private void executeTagFunctions(Collection<CommandFunction> functionObjects, ResourceLocation identifier) {
        this.server.getProfiler().push(identifier::toString);

        for (CommandFunction commandFunction : functionObjects) {
            this.execute(commandFunction, this.getGameLoopSender());
        }

        this.server.getProfiler().pop();
    }

    public int execute(CommandFunction functionObject, CommandSourceStack source) {
        int i = this.getCommandLimit();
        if (this.isInFunction) {
            if (this.commandQueue.size() + this.nestedCalls.size() < i) {
                this.nestedCalls.add(new ServerFunctionManager.QueuedCommand(this, source, new CommandFunction.FunctionEntry(functionObject)));
            }

            return 0;
        } else {
            try {
                this.isInFunction = true;
                int j = 0;
                CommandFunction.Entry[] entrys = functionObject.getEntries();

                for (int k = entrys.length - 1; k >= 0; k--) {
                    this.commandQueue.push(new ServerFunctionManager.QueuedCommand(this, source, entrys[k]));
                }

                while (!this.commandQueue.isEmpty()) {
                    try {
                        ServerFunctionManager.QueuedCommand queuedCommand = this.commandQueue.removeFirst();
                        this.server.getProfiler().push(queuedCommand::toString);
                        queuedCommand.execute(this.commandQueue, i);
                        if (!this.nestedCalls.isEmpty()) {
                            Lists.reverse(this.nestedCalls).forEach(this.commandQueue::addFirst);
                            this.nestedCalls.clear();
                        }
                    } finally {
                        this.server.getProfiler().pop();
                    }

                    if (++j >= i) {
                        return j;
                    }
                }

                return j;
            } finally {
                this.commandQueue.clear();
                this.nestedCalls.clear();
                this.isInFunction = false;
            }
        }
    }

    public void replaceLibrary(ServerFunctionLibrary reloader) {
        this.library = reloader;
        this.postReload(reloader);
    }

    private void postReload(ServerFunctionLibrary reloader) {
        this.ticking.clear();
        this.ticking.addAll(reloader.getTags().getTagOrEmpty(TICK_FUNCTION_TAG).getValues());
        this.postReload = true;
    }

    public CommandSourceStack getGameLoopSender() {
        return this.server.createCommandSourceStack().withPermission(2).withSuppressedOutput();
    }

    public Optional<CommandFunction> get(ResourceLocation functionIdentifier) {
        return this.library.getFunction(functionIdentifier);
    }

    public Tag<CommandFunction> getTag(ResourceLocation functionTagIdentifier) {
        return this.library.getTag(functionTagIdentifier);
    }

    public Iterable<ResourceLocation> getFunctionNames() {
        return this.library.getFunctions().keySet();
    }

    public Iterable<ResourceLocation> getTagNames() {
        return this.library.getTags().getAvailableTags();
    }

    public static class QueuedCommand {
        private final ServerFunctionManager manager;
        private final CommandSourceStack sender;
        private final CommandFunction.Entry entry;

        public QueuedCommand(ServerFunctionManager serverFunctionManager, CommandSourceStack commandSourceStack, CommandFunction.Entry entry) {
            this.manager = serverFunctionManager;
            this.sender = commandSourceStack;
            this.entry = entry;
        }

        public void execute(ArrayDeque<ServerFunctionManager.QueuedCommand> arrayDeque, int i) {
            try {
                this.entry.execute(this.manager, this.sender, arrayDeque, i);
            } catch (Throwable var4) {
            }
        }

        @Override
        public String toString() {
            return this.entry.toString();
        }
    }
}

