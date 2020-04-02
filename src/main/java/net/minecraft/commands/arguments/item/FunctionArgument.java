package net.minecraft.commands.arguments.item;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import net.minecraft.commands.CommandFunction;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.Tag;

public class FunctionArgument implements ArgumentType<Result> {
    private static final Collection<String> EXAMPLES = Arrays.asList("foo", "foo:bar", "#foo");
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_TAG = new DynamicCommandExceptionType((object) -> {
        return new TranslatableComponent("arguments.function.tag.unknown", new Object[]{object});
    });
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_FUNCTION = new DynamicCommandExceptionType((object) -> {
        return new TranslatableComponent("arguments.function.unknown", new Object[]{object});
    });

    public static FunctionArgument functions() {
        return new FunctionArgument();
    }

    public Result parse(StringReader stringReader) throws CommandSyntaxException {
        final ResourceLocation resourceLocation2;
        if (stringReader.canRead() && stringReader.peek() == '#') {
            stringReader.skip();
            resourceLocation2 = ResourceLocation.read(stringReader);
            return new Result() {
                public Collection<CommandFunction> create(CommandContext<CommandSourceStack> commandContext) throws CommandSyntaxException {
                    Tag<CommandFunction> tag = FunctionArgument.getFunctionTag(commandContext, resourceLocation2);
                    return tag.getValues();
                }

                public Pair<ResourceLocation, Either<CommandFunction, Tag<CommandFunction>>> unwrap(CommandContext<CommandSourceStack> commandContext) throws CommandSyntaxException {
                    return Pair.of(resourceLocation2, Either.right(FunctionArgument.getFunctionTag(commandContext, resourceLocation2)));
                }
            };
        } else {
            resourceLocation2 = ResourceLocation.read(stringReader);
            return new Result() {
                public Collection<CommandFunction> create(CommandContext<CommandSourceStack> commandContext) throws CommandSyntaxException {
                    return Collections.singleton(FunctionArgument.getFunction(commandContext, resourceLocation2));
                }

                public Pair<ResourceLocation, Either<CommandFunction, Tag<CommandFunction>>> unwrap(CommandContext<CommandSourceStack> commandContext) throws CommandSyntaxException {
                    return Pair.of(resourceLocation2, Either.left(FunctionArgument.getFunction(commandContext, resourceLocation2)));
                }
            };
        }
    }

    private static CommandFunction getFunction(CommandContext<CommandSourceStack> commandContext, ResourceLocation resourceLocation) throws CommandSyntaxException {
        return (CommandFunction)((CommandSourceStack)commandContext.getSource()).getServer().getFunctions().get(resourceLocation).orElseThrow(() -> {
            return ERROR_UNKNOWN_FUNCTION.create(resourceLocation.toString());
        });
    }

    private static Tag<CommandFunction> getFunctionTag(CommandContext<CommandSourceStack> commandContext, ResourceLocation resourceLocation) throws CommandSyntaxException {
        Tag<CommandFunction> tag = ((CommandSourceStack)commandContext.getSource()).getServer().getFunctions().getTags().getTag(resourceLocation);
        if (tag == null) {
            throw ERROR_UNKNOWN_TAG.create(resourceLocation.toString());
        } else {
            return tag;
        }
    }

    public static Collection<CommandFunction> getFunctions(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        return ((Result)commandContext.getArgument(string, Result.class)).create(commandContext);
    }

    public static Pair<ResourceLocation, Either<CommandFunction, Tag<CommandFunction>>> getFunctionOrTag(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        return ((Result)commandContext.getArgument(string, Result.class)).unwrap(commandContext);
    }

    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    public interface Result {
        Collection<CommandFunction> create(CommandContext<CommandSourceStack> var1) throws CommandSyntaxException;

        Pair<ResourceLocation, Either<CommandFunction, Tag<CommandFunction>>> unwrap(CommandContext<CommandSourceStack> var1) throws CommandSyntaxException;
    }
}

