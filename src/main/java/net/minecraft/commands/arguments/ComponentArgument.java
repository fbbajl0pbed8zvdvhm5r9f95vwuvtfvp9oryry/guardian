package net.minecraft.commands.arguments;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.serialization.JavaOps;
import java.util.Arrays;
import java.util.Collection;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.SnbtGrammar;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.util.parsing.packrat.commands.CommandArgumentParser;
import net.minecraft.util.parsing.packrat.commands.ParserBasedArgument;
import net.minecraft.world.entity.Entity;

public class ComponentArgument extends ParserBasedArgument<Component> {
    private static final Collection<String> EXAMPLES = Arrays.asList("\"hello world\"", "'hello world'", "\"\"", "{text:\"hello world\"}", "[\"\"]");
    public static final DynamicCommandExceptionType ERROR_INVALID_COMPONENT = new DynamicCommandExceptionType(
        object -> Component.translatableEscape("argument.component.invalid", object)
    );
    private static final CommandArgumentParser<Object> TAG_PARSER = SnbtGrammar.createParser(JavaOps.INSTANCE);

    private ComponentArgument(HolderLookup.Provider provider) {
        super(TAG_PARSER.withCodec(provider.createSerializationContext(JavaOps.INSTANCE), TAG_PARSER, ComponentSerialization.CODEC, ERROR_INVALID_COMPONENT));
    }

    public static Component getRawComponent(CommandContext<CommandSourceStack> commandContext, String string) {
        return commandContext.getArgument(string, Component.class);
    }

    public static Component getResolvedComponent(CommandContext<CommandSourceStack> commandContext, String string, @Nullable Entity entity) throws CommandSyntaxException {
        return ComponentUtils.updateForEntity(commandContext.getSource(), getRawComponent(commandContext, string), entity, 0);
    }

    public static Component getResolvedComponent(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        return getResolvedComponent(commandContext, string, commandContext.getSource().getEntity());
    }

    public static ComponentArgument textComponent(CommandBuildContext commandBuildContext) {
        return new ComponentArgument(commandBuildContext);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}

