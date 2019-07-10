package net.minecraft.server;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.brigadier.CommandDispatcher;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import javax.annotation.Nullable;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.SimpleResource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.server.command.function.CommandFunction;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.tag.TagCollection;
import net.minecraft.text.LiteralText;
import net.minecraft.unmapped.C_75610005;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameRules;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FunctionManager implements C_75610005 {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier TICK_TAG_LOCATION = new Identifier("tick");
    private static final Identifier LOAD_TAG_LOCATION = new Identifier("load");
    public static final int PATH_PREFIX_LENGTH = "functions/".length();
    public static final int PATH_SUFFIX_LENGTH = ".mcfunction".length();
    private final MinecraftServer server;
    private final Map<Identifier, CommandFunction> customFunctions = Maps.newHashMap();
    private boolean isInFunction;
    private final ArrayDeque<FunctionManager.QueuedCommand> queuedCommands = new ArrayDeque<>();
    private final List<FunctionManager.QueuedCommand> f_93140242 = Lists.newArrayList();
    private final TagCollection<CommandFunction> tags = new TagCollection<>(this::get, "tags/functions", true, "function");
    private final List<CommandFunction> functions = Lists.newArrayList();
    private boolean loaded;

    public FunctionManager(MinecraftServer minecraftServer) {
        this.server = minecraftServer;
    }

    public Optional<CommandFunction> get(Identifier identifier) {
        return Optional.ofNullable(this.customFunctions.get(identifier));
    }

    public MinecraftServer getServer() {
        return this.server;
    }

    public int getMaxCommandChainLength() {
        return this.server.getGameRules().getInt(GameRules.MAX_COMMAND_CHAIN_LENGTH);
    }

    public Map<Identifier, CommandFunction> getFunctions() {
        return this.customFunctions;
    }

    public CommandDispatcher<CommandSourceStack> getCommandDispatcher() {
        return this.server.getCommandHandler().getDispatcher();
    }

    public void m_12407198() {
        this.server.m_87981447().push(TICK_TAG_LOCATION::toString);

        for (CommandFunction commandFunction : this.functions) {
            this.run(commandFunction, this.getCommandHandler());
        }

        this.server.m_87981447().pop();
        if (this.loaded) {
            this.loaded = false;
            Collection<CommandFunction> collection = this.getFunctionTags().getOrEmpty(LOAD_TAG_LOCATION).values();
            this.server.m_87981447().push(LOAD_TAG_LOCATION::toString);

            for (CommandFunction commandFunction2 : collection) {
                this.run(commandFunction2, this.getCommandHandler());
            }

            this.server.m_87981447().pop();
        }
    }

    public int run(CommandFunction commandFunction, CommandSourceStack commandSourceStack) {
        int i = this.getMaxCommandChainLength();
        if (this.isInFunction) {
            if (this.queuedCommands.size() + this.f_93140242.size() < i) {
                this.f_93140242.add(new FunctionManager.QueuedCommand(this, commandSourceStack, new CommandFunction.FunctionEntry(commandFunction)));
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
                    try {
                        FunctionManager.QueuedCommand queuedCommand = this.queuedCommands.removeFirst();
                        this.server.m_87981447().push(queuedCommand::toString);
                        queuedCommand.run(this.queuedCommands, i);
                        if (!this.f_93140242.isEmpty()) {
                            Lists.reverse(this.f_93140242).forEach(this.queuedCommands::addFirst);
                            this.f_93140242.clear();
                        }
                    } finally {
                        this.server.m_87981447().pop();
                    }

                    if (++j >= i) {
                        return j;
                    }
                }

                return j;
            } finally {
                this.queuedCommands.clear();
                this.f_93140242.clear();
                this.isInFunction = false;
            }
        }
    }

    @Override
    public void m_94505059(ResourceManager resourceManager) {
        this.customFunctions.clear();
        this.functions.clear();
        Collection<Identifier> collection = resourceManager.listResources("functions", stringx -> stringx.endsWith(".mcfunction"));
        List<CompletableFuture<CommandFunction>> list = Lists.newArrayList();

        for (Identifier identifier : collection) {
            String string = identifier.getPath();
            Identifier identifier2 = new Identifier(identifier.getNamespace(), string.substring(PATH_PREFIX_LENGTH, string.length() - PATH_SUFFIX_LENGTH));
            list.add(
                CompletableFuture.<List<String>>supplyAsync(() -> loadResource(resourceManager, identifier), SimpleResource.RESOURCE_IO)
                    .thenApplyAsync(listx -> CommandFunction.of(identifier2, this, listx), this.server.m_83603477())
                    .handle((commandFunction, throwable) -> this.loadFunction(commandFunction, throwable, identifier))
            );
        }

        CompletableFuture.allOf(list.toArray(new CompletableFuture[0])).join();
        if (!this.customFunctions.isEmpty()) {
            LOGGER.info("Loaded {} custom command functions", this.customFunctions.size());
        }

        this.tags.m_13503122(this.tags.load(resourceManager, this.server.m_83603477()).join());
        this.functions.addAll(this.tags.getOrEmpty(TICK_TAG_LOCATION).values());
        this.loaded = true;
    }

    @Nullable
    private CommandFunction loadFunction(CommandFunction commandFunction, @Nullable Throwable throwable, Identifier identifier) {
        if (throwable != null) {
            LOGGER.error("Couldn't load function at {}", identifier, throwable);
            return null;
        }

        synchronized (this.customFunctions) {
            this.customFunctions.put(commandFunction.getLocation(), commandFunction);
            return commandFunction;
        }
    }

    private static List<String> loadResource(ResourceManager resourceManager, Identifier identifier) {
        try (Resource resource = resourceManager.getResource(identifier)) {
            return IOUtils.readLines(resource.asStream(), StandardCharsets.UTF_8);
        } catch (IOException iOException) {
            throw new CompletionException(iOException);
        }
    }

    public CommandSourceStack getCommandHandler() {
        return this.server.createCommandSourceStack().withPermissions(2).silent();
    }

    public CommandSourceStack m_90242354() {
        return new CommandSourceStack(
            CommandSource.f_36556011, Vec3d.ZERO, Vec2f.ZERO, null, this.server.m_80724457(), "", new LiteralText(""), this.server, null
        );
    }

    public TagCollection<CommandFunction> getFunctionTags() {
        return this.tags;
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
            } catch (Throwable var4) {
            }
        }

        @Override
        public String toString() {
            return this.entry.toString();
        }
    }
}

