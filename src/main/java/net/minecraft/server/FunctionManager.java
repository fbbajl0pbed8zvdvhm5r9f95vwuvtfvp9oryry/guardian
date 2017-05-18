package net.minecraft.server;

import com.google.common.collect.Maps;
import com.google.common.io.Files;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.resource.Identifier;
import net.minecraft.server.command.function.CommandFunction;
import net.minecraft.server.command.handler.CommandHandler;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.Tickable;
import net.minecraft.world.World;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FunctionManager implements Tickable {
    private static final Logger LOGGER = LogManager.getLogger();
    private final File dir;
    private final MinecraftServer server;
    private final Map<Identifier, CommandFunction> customFunctions = Maps.newHashMap();
    private String name = "-";
    private CommandFunction gameLoopFunction;
    private final ArrayDeque<FunctionManager.QueuedCommand> queuedCommands = new ArrayDeque<>();
    private boolean isInFunction = false;
    private final CommandSource source = new CommandSource() {
        @Override
        public String getName() {
            return FunctionManager.this.name;
        }

        @Override
        public boolean canUseCommand(int i, String string) {
            return i <= 2;
        }

        @Override
        public World getCommandSourceWorld() {
            return FunctionManager.this.server.worlds[0];
        }

        @Override
        public MinecraftServer getServer() {
            return FunctionManager.this.server;
        }
    };

    public FunctionManager(@Nullable File file, MinecraftServer minecraftServer) {
        this.dir = file;
        this.server = minecraftServer;
        this.reload();
    }

    @Nullable
    public CommandFunction get(Identifier identifier) {
        return this.customFunctions.get(identifier);
    }

    public CommandHandler getCommandHandler() {
        return this.server.getCommandHandler();
    }

    public int getMaxCommandChainLength() {
        return this.server.worlds[0].getGameRules().getInt("maxCommandChainLength");
    }

    public Map<Identifier, CommandFunction> getAll() {
        return this.customFunctions;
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

    public int run(CommandFunction commandFunction, CommandSource commandSource) {
        int i = this.getMaxCommandChainLength();
        if (this.isInFunction) {
            if (this.queuedCommands.size() < i) {
                this.queuedCommands.addFirst(new FunctionManager.QueuedCommand(this, commandSource, new CommandFunction.FunctionEntry(commandFunction)));
            }

            return 0;
        } else {
            try {
                this.isInFunction = true;
                int j = 0;
                CommandFunction.Entry[] entrys = commandFunction.getEntries();

                for (int k = entrys.length - 1; k >= 0; k--) {
                    this.queuedCommands.push(new FunctionManager.QueuedCommand(this, commandSource, entrys[k]));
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

    public void reload() {
        this.customFunctions.clear();
        this.gameLoopFunction = null;
        this.name = "-";
        this.load();
    }

    private void load() {
        if (this.dir != null) {
            this.dir.mkdirs();

            for (File file : FileUtils.listFiles(this.dir, new String[]{"mcfunction"}, true)) {
                String string = FilenameUtils.removeExtension(this.dir.toURI().relativize(file.toURI()).toString());
                String[] strings = string.split("/", 2);
                if (strings.length == 2) {
                    Identifier identifier = new Identifier(strings[0], strings[1]);

                    try {
                        this.customFunctions.put(identifier, CommandFunction.of(this, Files.readLines(file, StandardCharsets.UTF_8)));
                    } catch (Throwable throwable) {
                        LOGGER.error("Couldn't read custom function " + identifier + " from " + file, throwable);
                    }
                }
            }

            if (!this.customFunctions.isEmpty()) {
                LOGGER.info("Loaded " + this.customFunctions.size() + " custom command functions");
            }
        }
    }

    public static class QueuedCommand {
        private final FunctionManager manager;
        private final CommandSource source;
        private final CommandFunction.Entry entry;

        public QueuedCommand(FunctionManager functionManager, CommandSource commandSource, CommandFunction.Entry entry) {
            this.manager = functionManager;
            this.source = commandSource;
            this.entry = entry;
        }

        public void run(ArrayDeque<FunctionManager.QueuedCommand> arrayDeque, int i) {
            this.entry.run(this.manager, this.source, arrayDeque, i);
        }

        @Override
        public String toString() {
            return this.entry.toString();
        }
    }
}

