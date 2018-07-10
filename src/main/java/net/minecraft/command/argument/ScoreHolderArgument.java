package net.minecraft.command.argument;

import com.google.common.collect.Lists;
import com.google.gson.JsonObject;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.command.serdes.ArgumentSerializer;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;

public class ScoreHolderArgument implements ArgumentType<ScoreHolderArgument.Result> {
    public static final SuggestionProvider<CommandSourceStack> SCORE_HOLDER_SUGGESTIONS = (commandContext, suggestionsBuilder) -> {
        StringReader stringReader = new StringReader(suggestionsBuilder.getInput());
        stringReader.setCursor(suggestionsBuilder.getStart());
        EntitySelectorParser entitySelectorParser = new EntitySelectorParser(stringReader);

        try {
            entitySelectorParser.parse();
        } catch (CommandSyntaxException var5) {
        }

        return entitySelectorParser.addSuggestions(
            suggestionsBuilder,
            suggestionsBuilderx -> net.minecraft.command.SuggestionProvider.suggestMatching(commandContext.getSource().getPlayerNames(), suggestionsBuilderx)
        );
    };
    private static final Collection<String> EXAMPLES = Arrays.asList("Player", "0123", "*", "@e");
    private static final SimpleCommandExceptionType EMPTY_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("argument.scoreHolder.empty"));
    private final boolean multiple;

    public ScoreHolderArgument(boolean bl) {
        this.multiple = bl;
    }

    public static String getName(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        return getNames(commandContext, string).iterator().next();
    }

    public static Collection<String> getNames(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        return getNames(commandContext, string, Collections::emptyList);
    }

    public static Collection<String> getNamesOrDefault(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        return getNames(commandContext, string, commandContext.getSource().getServer().getScoreboard()::getScoreOwners);
    }

    public static Collection<String> getNames(CommandContext<CommandSourceStack> commandContext, String string, Supplier<Collection<String>> supplier) throws CommandSyntaxException {
        Collection<String> collection = commandContext.getArgument(string, ScoreHolderArgument.Result.class).create(commandContext.getSource(), supplier);
        if (collection.isEmpty()) {
            throw EntityArgument.ENTITY_NOT_FOUND_EXCEPTION.create();
        } else {
            return collection;
        }
    }

    public static ScoreHolderArgument scoreHolder() {
        return new ScoreHolderArgument(false);
    }

    public static ScoreHolderArgument scoreHolders() {
        return new ScoreHolderArgument(true);
    }

    public ScoreHolderArgument.Result parse(StringReader stringReader) throws CommandSyntaxException {
        if (stringReader.canRead() && stringReader.peek() == '@') {
            EntitySelectorParser entitySelectorParser = new EntitySelectorParser(stringReader);
            EntitySelector entitySelector = entitySelectorParser.parse();
            if (!this.multiple && entitySelector.getMax() > 1) {
                throw EntityArgument.TOO_MANY_ENTITIES_EXCEPTION.create();
            } else {
                return new ScoreHolderArgument.SelectorResult(entitySelector);
            }
        } else {
            int i = stringReader.getCursor();

            while (stringReader.canRead() && stringReader.peek() != ' ') {
                stringReader.skip();
            }

            String string = stringReader.getString().substring(i, stringReader.getCursor());
            if (string.equals("*")) {
                return (commandSourceStack, supplier) -> {
                    Collection<String> collectionx = (Collection<String>)supplier.get();
                    if (collectionx.isEmpty()) {
                        throw EMPTY_EXCEPTION.create();
                    } else {
                        return collectionx;
                    }
                };
            }

            Collection<String> collection = Collections.singleton(string);
            return (commandSourceStack, supplier) -> collection;
        }
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    @FunctionalInterface
    public interface Result {
        Collection<String> create(CommandSourceStack commandSourceStack, Supplier<Collection<String>> supplier) throws CommandSyntaxException;
    }

    public static class SelectorResult implements ScoreHolderArgument.Result {
        private final EntitySelector selector;

        public SelectorResult(EntitySelector entitySelector) {
            this.selector = entitySelector;
        }

        @Override
        public Collection<String> create(CommandSourceStack commandSourceStack, Supplier<Collection<String>> supplier) throws CommandSyntaxException {
            List<? extends Entity> list = this.selector.findEntities(commandSourceStack);
            if (list.isEmpty()) {
                throw EntityArgument.ENTITY_NOT_FOUND_EXCEPTION.create();
            }

            List<String> list2 = Lists.newArrayList();

            for (Entity entity : list) {
                list2.add(entity.getScoreboardName());
            }

            return list2;
        }
    }

    public static class Serializer implements ArgumentSerializer<ScoreHolderArgument> {
        public void serialize(ScoreHolderArgument scoreHolderArgument, PacketByteBuf packetByteBuf) {
            byte b = 0;
            if (scoreHolderArgument.multiple) {
                b = (byte)(b | 1);
            }

            packetByteBuf.writeByte(b);
        }

        public ScoreHolderArgument deserialize(PacketByteBuf packetByteBuf) {
            byte b = packetByteBuf.readByte();
            boolean bl = (b & 1) != 0;
            return new ScoreHolderArgument(bl);
        }

        public void serialize(ScoreHolderArgument scoreHolderArgument, JsonObject jsonObject) {
            jsonObject.addProperty("amount", scoreHolderArgument.multiple ? "multiple" : "single");
        }
    }
}

