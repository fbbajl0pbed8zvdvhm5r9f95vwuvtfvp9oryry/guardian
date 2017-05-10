package net.minecraft.server.command.function;

import com.google.common.collect.Lists;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.resource.Identifier;
import net.minecraft.server.FunctionManager;
import net.minecraft.server.command.source.CommandSource;

public class CommandFunction {
    private final FunctionManager f_46045119;
    private final CommandFunction.Entry[] entries;

    public CommandFunction(FunctionManager functionManager, CommandFunction.Entry[] entrys) {
        this.f_46045119 = functionManager;
        this.entries = entrys;
    }

    public int m_92025128(CommandSource commandSource) {
        Deque<CommandFunction.Entry> deque = new ArrayDeque<>(Arrays.asList(this.entries));
        int i = this.f_46045119.getMaxCommandChainLength();
        int j = 0;

        while (!deque.isEmpty()) {
            CommandFunction.Entry entry = deque.removeFirst();
            entry.run(this.f_46045119, commandSource, deque);
            if (++j >= i) {
                return j;
            }
        }

        return j;
    }

    public static CommandFunction of(FunctionManager functionManager, List<String> list) {
        List<CommandFunction.Entry> list2 = Lists.newArrayListWithCapacity(list.size());

        for (String string : list) {
            string = string.trim();
            if (string.startsWith("/")) {
                string = string.substring(1);
            }

            if (!string.startsWith("/") && !string.startsWith("#") && !string.isEmpty()) {
                String[] strings = string.split(" ");
                if ("function".equals(strings[0]) && strings.length == 2) {
                    list2.add(new CommandFunction.FunctionEntry(new Identifier(strings[1])));
                } else {
                    list2.add(new CommandFunction.CommandEntry(string));
                }
            }
        }

        return new CommandFunction(functionManager, list2.toArray(new CommandFunction.Entry[list2.size()]));
    }

    public CommandFunction.Entry[] getEntries() {
        return this.entries;
    }

    static class CommandEntry implements CommandFunction.Entry {
        private final String command;

        private CommandEntry(String string) {
            this.command = string;
        }

        @Override
        public void run(FunctionManager functionManager, CommandSource commandSource, Deque<CommandFunction.Entry> deque) {
            functionManager.getCommandHandler().run(commandSource, this.command);
        }
    }

    interface Entry {
        void run(FunctionManager functionManager, CommandSource commandSource, Deque<CommandFunction.Entry> deque);
    }

    static class FunctionEntry implements CommandFunction.Entry {
        private final CommandFunction.Lazy function;

        private FunctionEntry(Identifier identifier) {
            this.function = new CommandFunction.Lazy(identifier);
        }

        @Override
        public void run(FunctionManager functionManager, CommandSource commandSource, Deque<CommandFunction.Entry> deque) {
            CommandFunction commandFunction = this.function.get(functionManager);
            if (commandFunction != null) {
                CommandFunction.Entry[] entrys = commandFunction.getEntries();

                for (int i = entrys.length - 1; i >= 0; i--) {
                    deque.addFirst(entrys[i]);
                }
            }
        }
    }

    public static class Lazy {
        public static final CommandFunction.Lazy EMPTY = new CommandFunction.Lazy(null);
        private final Identifier location;
        private boolean initialized;
        private CommandFunction function;

        public Lazy(@Nullable Identifier identifier) {
            this.location = identifier;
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

