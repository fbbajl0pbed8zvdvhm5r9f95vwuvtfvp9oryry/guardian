package net.minecraft.server.command.function;

import com.google.common.collect.Lists;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.resource.Identifier;
import net.minecraft.server.FunctionManager;
import net.minecraft.server.command.source.CommandSourceStack;

public class CommandFunction {
    private final CommandFunction.Entry[] entries;
    private final Identifier location;

    public CommandFunction(Identifier identifier, CommandFunction.Entry[] entrys) {
        this.location = identifier;
        this.entries = entrys;
    }

    public Identifier getLocation() {
        return this.location;
    }

    public CommandFunction.Entry[] getEntries() {
        return this.entries;
    }

    public static CommandFunction of(Identifier identifier, FunctionManager functionManager, List<String> list) {
        List<CommandFunction.Entry> list2 = Lists.newArrayListWithCapacity(list.size());

        for (int i = 0; i < list.size(); i++) {
            int j = i + 1;
            String string = list.get(i).trim();
            StringReader stringReader = new StringReader(string);
            if (stringReader.canRead() && stringReader.peek() != '#') {
                if (stringReader.peek() == '/') {
                    stringReader.skip();
                    if (stringReader.peek() == '/') {
                        throw new IllegalArgumentException(
                            "Unknown or invalid command '" + string + "' on line " + j + " (if you intended to make a comment, use '#' not '//')"
                        );
                    }

                    String string2 = stringReader.readUnquotedString();
                    throw new IllegalArgumentException(
                        "Unknown or invalid command '"
                            + string
                            + "' on line "
                            + j
                            + " (did you mean '"
                            + string2
                            + "'? Do not use a preceding forwards slash.)"
                    );
                }

                try {
                    ParseResults<CommandSourceStack> parseResults = functionManager.getServer()
                        .getCommandHandler()
                        .getDispatcher()
                        .parse(stringReader, functionManager.getCommandHandler());
                    if (parseResults.getReader().canRead()) {
                        if (parseResults.getExceptions().size() == 1) {
                            throw (CommandSyntaxException)parseResults.getExceptions().values().iterator().next();
                        }

                        if (parseResults.getContext().getRange().isEmpty()) {
                            throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand().createWithContext(parseResults.getReader());
                        }

                        throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownArgument().createWithContext(parseResults.getReader());
                    }

                    list2.add(new CommandFunction.CommandEntry(parseResults));
                } catch (CommandSyntaxException commandSyntaxException) {
                    throw new IllegalArgumentException("Whilst parsing command on line " + j + ": " + commandSyntaxException.getMessage());
                }
            }
        }

        return new CommandFunction(identifier, list2.toArray(new CommandFunction.Entry[0]));
    }

    public static class CommandEntry implements CommandFunction.Entry {
        private final ParseResults<CommandSourceStack> results;

        public CommandEntry(ParseResults<CommandSourceStack> parseResults) {
            this.results = parseResults;
        }

        @Override
        public void run(FunctionManager functionManager, CommandSourceStack commandSourceStack, ArrayDeque<FunctionManager.QueuedCommand> arrayDeque, int i) throws CommandSyntaxException {
            functionManager.getCommandDispatcher()
                .execute(
                    new ParseResults<>(
                        this.results.getContext().withSource(commandSourceStack),
                        this.results.getStartIndex(),
                        this.results.getReader(),
                        this.results.getExceptions()
                    )
                );
        }

        @Override
        public String toString() {
            return this.results.getReader().getString();
        }
    }

    public interface Entry {
        void run(FunctionManager functionManager, CommandSourceStack commandSourceStack, ArrayDeque<FunctionManager.QueuedCommand> arrayDeque, int i) throws CommandSyntaxException;
    }

    public static class FunctionEntry implements CommandFunction.Entry {
        private final CommandFunction.Lazy function;

        public FunctionEntry(CommandFunction commandFunction) {
            this.function = new CommandFunction.Lazy(commandFunction);
        }

        @Override
        public void run(FunctionManager functionManager, CommandSourceStack commandSourceStack, ArrayDeque<FunctionManager.QueuedCommand> arrayDeque, int i) {
            this.function.get(functionManager).ifPresent(commandFunction -> {
                CommandFunction.Entry[] entrys = commandFunction.getEntries();
                int j = i - arrayDeque.size();
                int k = Math.min(entrys.length, j);

                for (int l = k - 1; l >= 0; l--) {
                    arrayDeque.addFirst(new FunctionManager.QueuedCommand(functionManager, commandSourceStack, entrys[l]));
                }
            });
        }

        @Override
        public String toString() {
            return "function " + this.function.getLocation();
        }
    }

    public static class Lazy {
        public static final CommandFunction.Lazy EMPTY = new CommandFunction.Lazy((Identifier)null);
        @Nullable
        private final Identifier location;
        private boolean initialized;
        private Optional<CommandFunction> function = Optional.empty();

        public Lazy(@Nullable Identifier identifier) {
            this.location = identifier;
        }

        public Lazy(CommandFunction commandFunction) {
            this.initialized = true;
            this.location = null;
            this.function = Optional.of(commandFunction);
        }

        public Optional<CommandFunction> get(FunctionManager functionManager) {
            if (!this.initialized) {
                if (this.location != null) {
                    this.function = functionManager.get(this.location);
                }

                this.initialized = true;
            }

            return this.function;
        }

        @Nullable
        public Identifier getLocation() {
            return this.function.<Identifier>map(commandFunction -> commandFunction.location).orElse(this.location);
        }
    }
}

