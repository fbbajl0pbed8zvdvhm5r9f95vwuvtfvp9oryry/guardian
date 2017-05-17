package net.minecraft.server.command.function;

import com.google.common.collect.Lists;
import java.util.ArrayDeque;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.resource.Identifier;
import net.minecraft.server.FunctionManager;
import net.minecraft.server.command.source.CommandSource;

public class CommandFunction {
    private final CommandFunction.Entry[] entries;

    public CommandFunction(CommandFunction.Entry[] entrys) {
        this.entries = entrys;
    }

    public CommandFunction.Entry[] getEntries() {
        return this.entries;
    }

    public static CommandFunction of(FunctionManager functionManager, List<String> list) {
        List<CommandFunction.Entry> list2 = Lists.newArrayListWithCapacity(list.size());

        for (String string : list) {
            string = string.trim();
            if (!string.startsWith("#") && !string.isEmpty()) {
                String[] strings = string.split(" ", 2);
                String string2 = strings[0];
                if ("function".equals(string2) && strings.length == 2) {
                    list2.add(new CommandFunction.FunctionEntry(new Identifier(strings[1])));
                } else {
                    if (!functionManager.getCommandHandler().getCommands().containsKey(string2)) {
                        if (string2.startsWith("//")) {
                            throw new IllegalArgumentException(
                                "Unknown or invalid command '" + string2 + "' (if you intended to make a comment, use '#' not '//')"
                            );
                        }

                        if (string2.startsWith("/") && string2.length() > 1) {
                            throw new IllegalArgumentException(
                                "Unknown or invalid command '"
                                    + string2
                                    + "' (did you mean '"
                                    + string2.substring(1)
                                    + "'? Do not use a preceding forwards slash.)"
                            );
                        }

                        throw new IllegalArgumentException("Unknown or invalid command '" + string2 + "'");
                    }

                    list2.add(new CommandFunction.CommandEntry(string));
                }
            }
        }

        return new CommandFunction(list2.toArray(new CommandFunction.Entry[list2.size()]));
    }

    public static class CommandEntry implements CommandFunction.Entry {
        private final String command;

        public CommandEntry(String string) {
            this.command = string;
        }

        @Override
        public void run(FunctionManager functionManager, CommandSource commandSource, ArrayDeque<FunctionManager.QueuedCommand> arrayDeque, int i) {
            functionManager.getCommandHandler().run(commandSource, this.command);
        }

        @Override
        public String toString() {
            return "/" + this.command;
        }
    }

    public interface Entry {
        void run(FunctionManager functionManager, CommandSource commandSource, ArrayDeque<FunctionManager.QueuedCommand> arrayDeque, int i);
    }

    public static class FunctionEntry implements CommandFunction.Entry {
        private final CommandFunction.Lazy function;

        public FunctionEntry(Identifier identifier) {
            this.function = new CommandFunction.Lazy(identifier);
        }

        public FunctionEntry(CommandFunction commandFunction) {
            this.function = new CommandFunction.Lazy(commandFunction);
        }

        @Override
        public void run(FunctionManager functionManager, CommandSource commandSource, ArrayDeque<FunctionManager.QueuedCommand> arrayDeque, int i) {
            CommandFunction commandFunction = this.function.get(functionManager);
            if (commandFunction != null) {
                CommandFunction.Entry[] entrys = commandFunction.getEntries();
                int j = i - arrayDeque.size();
                int k = Math.min(entrys.length, j);

                for (int l = k - 1; l >= 0; l--) {
                    arrayDeque.addFirst(new FunctionManager.QueuedCommand(functionManager, commandSource, entrys[l]));
                }
            }
        }

        @Override
        public String toString() {
            return "/function " + this.function;
        }
    }

    public static class Lazy {
        public static final CommandFunction.Lazy EMPTY = new CommandFunction.Lazy((Identifier)null);
        @Nullable
        private final Identifier location;
        private boolean initialized;
        private CommandFunction function;

        public Lazy(@Nullable Identifier identifier) {
            this.location = identifier;
        }

        public Lazy(CommandFunction commandFunction) {
            this.location = null;
            this.function = commandFunction;
        }

        @Nullable
        public CommandFunction get(FunctionManager functionManager) {
            if (!this.initialized) {
                if (this.location != null) {
                    this.function = functionManager.get(this.location);
                }

                this.initialized = true;
            }

            return this.function;
        }

        @Override
        public String toString() {
            return String.valueOf(this.location);
        }
    }
}

