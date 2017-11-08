package net.minecraft.command.argument;

import com.google.common.collect.Lists;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.ParameterizedCommandExceptionType;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.server.command.source.CommandSourceStack;

public class ScoreHolderArgument implements ArgumentType<ScoreHolderArgument.Result> {
    private static final ParameterizedCommandExceptionType EMPTY_EXCEPTION = new ParameterizedCommandExceptionType(
        "scoreHolder.notFound", "Unknown score holder '${name}'", "name"
    );
    @Nullable
    private final Supplier<Collection<String>> f_5657717;
    private final boolean multiple;

    public ScoreHolderArgument(@Nullable Supplier<Collection<String>> supplier, boolean bl) {
        this.f_5657717 = supplier;
        this.multiple = bl;
    }

    public static String getName(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        Collection<String> collection = commandContext.getArgument(string, ScoreHolderArgument.Result.class).getNames(commandContext.getSource());
        if (collection.isEmpty()) {
            throw EntityArgument.ENTITY_NOT_FOUND_EXCEPTION.create();
        } else {
            return collection.iterator().next();
        }
    }

    public static Collection<String> getNames(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        Collection<String> collection = commandContext.getArgument(string, ScoreHolderArgument.Result.class).getNames(commandContext.getSource());
        if (collection.isEmpty()) {
            throw EntityArgument.ENTITY_NOT_FOUND_EXCEPTION.create();
        } else {
            return collection;
        }
    }

    public static ScoreHolderArgument scoreHolder() {
        return new ScoreHolderArgument(null, false);
    }

    public static ScoreHolderArgument scoreHolders() {
        return new ScoreHolderArgument(null, true);
    }

    public <S> ScoreHolderArgument.Result parse(StringReader stringReader, CommandContextBuilder<S> commandContextBuilder) throws CommandSyntaxException {
        if (stringReader.canRead() && stringReader.peek() == '@') {
            EntitySelector entitySelector = EntitySelectorParser.parse(stringReader);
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
            if (!string.equals("*") || this.multiple && this.f_5657717 != null) {
                Collection<String> collection = Collections.singleton(string);
                return commandSourceStack -> collection;
            } else {
                throw EMPTY_EXCEPTION.create(string);
            }
        }
    }

    @FunctionalInterface
    public interface Result {
        Collection<String> getNames(CommandSourceStack commandSourceStack) throws CommandSyntaxException;
    }

    public static class SelectorResult implements ScoreHolderArgument.Result {
        private final EntitySelector selector;

        public SelectorResult(EntitySelector entitySelector) {
            this.selector = entitySelector;
        }

        @Override
        public Collection<String> getNames(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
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
}

