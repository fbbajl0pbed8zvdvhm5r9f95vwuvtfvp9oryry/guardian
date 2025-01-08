package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.Arrays;
import java.util.Collection;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.text.TextCodecs;

public class TextArgumentType implements ArgumentType<Text> {
    private static final Collection<String> EXAMPLES = Arrays.asList("\"hello world\"", "'hello world'", "\"\"", "{text:\"hello world\"}", "[\"\"]");
    public static final DynamicCommandExceptionType INVALID_COMPONENT_EXCEPTION = new DynamicCommandExceptionType(
        text -> Text.stringifiedTranslatable("argument.component.invalid", text)
    );
    private final RegistryWrapper.WrapperLookup registries;

    private TextArgumentType(RegistryWrapper.WrapperLookup registries) {
        this.registries = registries;
    }

    public static Text getTextArgument(CommandContext<ServerCommandSource> context, String name) {
        return context.getArgument(name, Text.class);
    }

    public static TextArgumentType text(CommandRegistryAccess registryAccess) {
        return new TextArgumentType(registryAccess);
    }

    public Text parse(StringReader stringReader) throws CommandSyntaxException {
        return ArgumentReaderUtils.readSnbtCodec(TextCodecs.CODEC, this.registries, INVALID_COMPONENT_EXCEPTION, stringReader);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}

