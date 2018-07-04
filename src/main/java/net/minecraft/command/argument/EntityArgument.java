package net.minecraft.command.argument;

import com.google.common.collect.Iterables;
import com.google.gson.JsonObject;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.command.serdes.ArgumentSerializer;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.TranslatableText;

public class EntityArgument implements ArgumentType<EntitySelector> {
    private static final Collection<String> EXAMPLES = Arrays.asList("Player", "0123", "@e", "@e[type=foo]", "dd12be42-52a9-4a91-a8a1-11c01849e498");
    public static final SimpleCommandExceptionType TOO_MANY_ENTITIES_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("argument.entity.toomany"));
    public static final SimpleCommandExceptionType TOO_MANY_PLAYERS_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("argument.player.toomany"));
    public static final SimpleCommandExceptionType NOT_PLAYER_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("argument.player.entities"));
    public static final SimpleCommandExceptionType ENTITY_NOT_FOUND_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("argument.entity.notfound.entity")
    );
    public static final SimpleCommandExceptionType PLAYER_NOT_FOUND_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("argument.entity.notfound.player")
    );
    public static final SimpleCommandExceptionType SELECTOR_NOT_ALLOWED_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("argument.entity.selector.not_allowed")
    );
    private final boolean single;
    private final boolean players;

    protected EntityArgument(boolean bl, boolean bl2) {
        this.single = bl;
        this.players = bl2;
    }

    public static EntityArgument entity() {
        return new EntityArgument(true, false);
    }

    public static Entity getEntity(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        return commandContext.getArgument(string, EntitySelector.class).findSingleEntity(commandContext.getSource());
    }

    public static EntityArgument entities() {
        return new EntityArgument(false, false);
    }

    public static Collection<? extends Entity> getEntities(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        Collection<? extends Entity> collection = getOptionalEntities(commandContext, string);
        if (collection.isEmpty()) {
            throw ENTITY_NOT_FOUND_EXCEPTION.create();
        } else {
            return collection;
        }
    }

    public static Collection<? extends Entity> getOptionalEntities(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        return commandContext.getArgument(string, EntitySelector.class).findEntities(commandContext.getSource());
    }

    public static Collection<ServerPlayerEntity> getOptionalPlayers(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        return commandContext.getArgument(string, EntitySelector.class).findPlayers(commandContext.getSource());
    }

    public static EntityArgument player() {
        return new EntityArgument(true, true);
    }

    public static ServerPlayerEntity getPlayer(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        return commandContext.getArgument(string, EntitySelector.class).findSinglePlayer(commandContext.getSource());
    }

    public static EntityArgument players() {
        return new EntityArgument(false, true);
    }

    public static Collection<ServerPlayerEntity> getPlayers(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        List<ServerPlayerEntity> list = commandContext.getArgument(string, EntitySelector.class).findPlayers(commandContext.getSource());
        if (list.isEmpty()) {
            throw PLAYER_NOT_FOUND_EXCEPTION.create();
        } else {
            return list;
        }
    }

    public EntitySelector parse(StringReader stringReader) throws CommandSyntaxException {
        int i = 0;
        EntitySelectorParser entitySelectorParser = new EntitySelectorParser(stringReader);
        EntitySelector entitySelector = entitySelectorParser.parse();
        if (entitySelector.getMax() > 1 && this.single) {
            if (this.players) {
                stringReader.setCursor(0);
                throw TOO_MANY_PLAYERS_EXCEPTION.createWithContext(stringReader);
            } else {
                stringReader.setCursor(0);
                throw TOO_MANY_ENTITIES_EXCEPTION.createWithContext(stringReader);
            }
        } else if (entitySelector.hasNonPlayers() && this.players && !entitySelector.hasSelf()) {
            stringReader.setCursor(0);
            throw NOT_PLAYER_EXCEPTION.createWithContext(stringReader);
        } else {
            return entitySelector;
        }
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
        if (commandContext.getSource() instanceof SuggestionProvider) {
            StringReader stringReader = new StringReader(suggestionsBuilder.getInput());
            stringReader.setCursor(suggestionsBuilder.getStart());
            SuggestionProvider suggestionProvider = (SuggestionProvider)commandContext.getSource();
            EntitySelectorParser entitySelectorParser = new EntitySelectorParser(stringReader, suggestionProvider.hasPermissions(2));

            try {
                entitySelectorParser.parse();
            } catch (CommandSyntaxException var7) {
            }

            return entitySelectorParser.addSuggestions(suggestionsBuilder, suggestionsBuilderx -> {
                Collection<String> collection = suggestionProvider.getPlayerNames();
                Iterable<String> iterable = this.players ? collection : Iterables.concat(collection, suggestionProvider.getSelectedEntities());
                SuggestionProvider.suggestMatching(iterable, suggestionsBuilderx);
            });
        } else {
            return Suggestions.empty();
        }
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    public static class Serializer implements ArgumentSerializer<EntityArgument> {
        public void serialize(EntityArgument entityArgument, PacketByteBuf packetByteBuf) {
            byte b = 0;
            if (entityArgument.single) {
                b = (byte)(b | 1);
            }

            if (entityArgument.players) {
                b = (byte)(b | 2);
            }

            packetByteBuf.writeByte(b);
        }

        public EntityArgument deserialize(PacketByteBuf packetByteBuf) {
            byte b = packetByteBuf.readByte();
            return new EntityArgument((b & 1) != 0, (b & 2) != 0);
        }

        public void serialize(EntityArgument entityArgument, JsonObject jsonObject) {
            jsonObject.addProperty("amount", entityArgument.single ? "single" : "multiple");
            jsonObject.addProperty("type", entityArgument.players ? "players" : "entities");
        }
    }
}

