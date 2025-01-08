package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.Collection;
import java.util.List;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Style;
import net.minecraft.text.Text;

public class StyleArgumentType implements ArgumentType<Style> {
    private static final Collection<String> EXAMPLES = List.of("{bold: true}", "{color: 'red'}", "{}");
    public static final DynamicCommandExceptionType INVALID_STYLE_EXCEPTION = new DynamicCommandExceptionType(
        style -> Text.stringifiedTranslatable("argument.style.invalid", style)
    );
    private final RegistryWrapper.WrapperLookup registries;

    private StyleArgumentType(RegistryWrapper.WrapperLookup registries) {
        this.registries = registries;
    }

    public static Style getStyle(CommandContext<ServerCommandSource> context, String style) {
        return context.getArgument(style, Style.class);
    }

    public static StyleArgumentType style(CommandRegistryAccess registryAccess) {
        return new StyleArgumentType(registryAccess);
    }

    public Style parse(StringReader stringReader) throws CommandSyntaxException {
        return ArgumentReaderUtils.readSnbtCodec(Style.Codecs.CODEC, this.registries, INVALID_STYLE_EXCEPTION, stringReader);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}

