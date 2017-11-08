package net.minecraft.server;

import com.google.common.collect.Maps;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.server.command.function.CommandFunction;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.util.Tickable;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FunctionManager implements Tickable, ResourceReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final int PATH_PREFIX_LENGTH = "functions/".length();
    public static final int PATH_SUFFIX_LENGTH = ".mcfunction".length();
    private final MinecraftServer server;
    private final Map<Identifier, CommandFunction> customFunctions = Maps.newHashMap();
    private String name = "-";
    private CommandFunction gameLoopFunction;
    private final ArrayDeque<FunctionManager.QueuedCommand> queuedCommands = new ArrayDeque<>();
    private boolean isInFunction = false;
    private final CommandSourceStack source;

    public FunctionManager(MinecraftServer minecraftServer) {
        this.server = minecraftServer;
        this.source = minecraftServer.createCommandSourceStack().withPermissions(2).silent();
        minecraftServer.getResourceManager().addListener(this);
    }

    @Nullable
    public CommandFunction get(Identifier identifier) {
        return this.customFunctions.get(identifier);
    }

    public MinecraftServer getServer() {
        return this.server;
    }

    public int getMaxCommandChainLength() {
        return this.server.worlds[0].getGameRules().getInt("maxCommandChainLength");
    }

    @Override
    public void tick() {
        String string = this.server.worlds[0].getGameRules().get("gameLoopFunction");
        if (!string.equals(this.name)) {
            this.name = string;
            this.gameLoopFunction = this.get(new Identifier(string));
        }

        if (this.gameLoopFunction != null) {
            this.run(this.gameLoopFunction, this.source);
        }
    }

    public int run(CommandFunction commandFunction, CommandSourceStack commandSourceStack) {
        int i = this.getMaxCommandChainLength();
        if (this.isInFunction) {
            if (this.queuedCommands.size() < i) {
                this.queuedCommands.addFirst(new FunctionManager.QueuedCommand(this, commandSourceStack, new CommandFunction.FunctionEntry(commandFunction)));
            }

            return 0;
        } else {
            try {
                this.isInFunction = true;
                int j = 0;
                CommandFunction.Entry[] entrys = commandFunction.getEntries();

                for (int k = entrys.length - 1; k >= 0; k--) {
                    this.queuedCommands.push(new FunctionManager.QueuedCommand(this, commandSourceStack, entrys[k]));
                }

                while (!this.queuedCommands.isEmpty()) {
                    this.queuedCommands.removeFirst().run(this.queuedCommands, i);
                    if (++j >= i) {
                        return j;
                    }
                }

                return j;
            } finally {
                this.queuedCommands.clear();
                this.isInFunction = false;
            }
        }
    }

    @Override
    public void reload(ResourceManager resourceManager) {
        this.customFunctions.clear();
        this.gameLoopFunction = null;
        this.name = "-";

        for (Identifier identifier : resourceManager.listResources("functions")) {
            String string = identifier.getPath();
            Identifier identifier2 = new Identifier(identifier.getNamespace(), string.substring(PATH_PREFIX_LENGTH, string.length() - PATH_SUFFIX_LENGTH));

            try (Resource resource = resourceManager.getResource(identifier)) {
                this.customFunctions.put(identifier2, CommandFunction.of(identifier2, this, IOUtils.readLines(resource.asStream(), StandardCharsets.UTF_8)));
            } catch (Throwable throwable) {
                LOGGER.error("Couldn't read function " + identifier2 + " from " + identifier, throwable);
            }
        }

        if (!this.customFunctions.isEmpty()) {
            LOGGER.info("Loaded " + this.customFunctions.size() + " custom command functions");
        }
    }

    public CommandSourceStack getCommandHandler() {
        return this.source;
    }

    public static class QueuedCommand {
        private final FunctionManager manager;
        private final CommandSourceStack source;
        private final CommandFunction.Entry entry;

        public QueuedCommand(FunctionManager functionManager, CommandSourceStack commandSourceStack, CommandFunction.Entry entry) {
            this.manager = functionManager;
            this.source = commandSourceStack;
            this.entry = entry;
        }

        public void run(ArrayDeque<FunctionManager.QueuedCommand> arrayDeque, int i) {
            try {
                this.entry.run(this.manager, this.source, arrayDeque, i);
            } catch (CommandSyntaxException var4) {
            }
        }

        @Override
        public String toString() {
            return this.entry.toString();
        }
    }
}

