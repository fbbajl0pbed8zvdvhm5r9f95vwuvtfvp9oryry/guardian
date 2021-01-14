package net.minecraft.commands;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ServerFunctionManager;

public class CommandFunction {
    private final CommandFunction.Entry[] entries;
    private final ResourceLocation id;

    public CommandFunction(ResourceLocation id, CommandFunction.Entry[] entries) {
        this.id = id;
        this.entries = entries;
    }

    public ResourceLocation getId() {
        return this.id;
    }

    public CommandFunction.Entry[] getEntries() {
        return this.entries;
    }

    public static CommandFunction fromLines(
        ResourceLocation id, CommandDispatcher<CommandSourceStack> dispatcher, CommandSourceStack source, List<String> lines
    ) {
        List<CommandFunction.Entry> list = Lists.newArrayListWithCapacity(lines.size());

        for (int i = 0; i < lines.size(); i++) {
            int j = i + 1;
            String string = lines.get(i).trim();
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
                    ParseResults<CommandSourceStack> parseResults = dispatcher.parse(stringReader, source);
                    if (parseResults.getReader().canRead()) {
                        throw Commands.getParseException(parseResults);
                    }

                    list.add(new CommandFunction.CommandEntry(parseResults));
                } catch (CommandSyntaxException commandSyntaxException) {
                    throw new IllegalArgumentException("Whilst parsing command on line " + j + ": " + commandSyntaxException.getMessage());
                }
            }
        }

        return new CommandFunction(id, list.toArray(new CommandFunction.Entry[0]));
    }

    public static class CacheableFunction {
        public static final CommandFunction.CacheableFunction NONE = new CommandFunction.CacheableFunction((ResourceLocation)null);
        @Nullable
        private final ResourceLocation id;
        private boolean resolved;
        private Optional<CommandFunction> function = Optional.empty();

        public CacheableFunction(@Nullable ResourceLocation id) {
            this.id = id;
        }

        public CacheableFunction(CommandFunction function) {
            this.resolved = true;
            this.id = null;
            this.function = Optional.of(function);
        }

        public Optional<CommandFunction> get(ServerFunctionManager functionManager) {
            if (!this.resolved) {
                if (this.id != null) {
                    this.function = functionManager.get(this.id);
                }

                this.resolved = true;
            }

            return this.function;
        }

        @Nullable
        public ResourceLocation getId() {
            return this.function.<ResourceLocation>map(function -> function.id).orElse(this.id);
        }
    }

    public static class CommandEntry implements CommandFunction.Entry {
        private final ParseResults<CommandSourceStack> parse;

        public CommandEntry(ParseResults<CommandSourceStack> parse) {
            this.parse = parse;
        }

        @Override
        public void execute(
            ServerFunctionManager functionManager, CommandSourceStack commandSourceStack, ArrayDeque<ServerFunctionManager.QueuedCommand> arrayDeque, int i
        ) throws CommandSyntaxException {
            functionManager.getDispatcher()
                .execute(new ParseResults<>(this.parse.getContext().withSource(commandSourceStack), this.parse.getReader(), this.parse.getExceptions()));
        }

        @Override
        public String toString() {
            return this.parse.getReader().getString();
        }
    }

    public interface Entry {
        void execute(
            ServerFunctionManager functionManager, CommandSourceStack commandSourceStack, ArrayDeque<ServerFunctionManager.QueuedCommand> arrayDeque, int i
        ) throws CommandSyntaxException;
    }

    public static class FunctionEntry implements CommandFunction.Entry {
        private final CommandFunction.CacheableFunction function;

        public FunctionEntry(CommandFunction function) {
            this.function = new CommandFunction.CacheableFunction(function);
        }

        @Override
        public void execute(
            ServerFunctionManager functionManager, CommandSourceStack commandSourceStack, ArrayDeque<ServerFunctionManager.QueuedCommand> arrayDeque, int i
        ) {
            this.function.get(functionManager).ifPresent(function -> {
                CommandFunction.Entry[] entrys = function.getEntries();
                int j = i - arrayDeque.size();
                int k = Math.min(entrys.length, j);

                for (int l = k - 1; l >= 0; l--) {
                    arrayDeque.addFirst(new ServerFunctionManager.QueuedCommand(functionManager, commandSourceStack, entrys[l]));
                }
            });
        }

        @Override
        public String toString() {
            return "function " + this.function.getId();
        }
    }
}

