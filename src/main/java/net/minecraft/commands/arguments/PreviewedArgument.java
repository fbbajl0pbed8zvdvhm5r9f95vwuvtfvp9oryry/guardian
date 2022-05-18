package net.minecraft.commands.arguments;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.context.ParsedArgument;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

public interface PreviewedArgument<T> extends ArgumentType<T> {
    @Nullable
    static CompletableFuture<Component> resolvePreviewed(ArgumentCommandNode<?, ?> argumentCommandNode, CommandContextBuilder<CommandSourceStack> commandContextBuilder) throws CommandSyntaxException {
        ArgumentType var3 = argumentCommandNode.getType();
        if (var3 instanceof PreviewedArgument<?> previewedArgument) {
            return previewedArgument.resolvePreview(commandContextBuilder, argumentCommandNode.getName());
        } else {
            return null;
        }
    }

    static boolean isPreviewed(CommandNode<?> commandNode) {
        boolean var10000;
        if (commandNode instanceof ArgumentCommandNode<?, ?> argumentCommandNode) {
            if (argumentCommandNode.getType() instanceof PreviewedArgument) {
                var10000 = true;
                return var10000;
            }
        }

        var10000 = false;
        return var10000;
    }

    @Nullable
    default CompletableFuture<Component> resolvePreview(CommandContextBuilder<CommandSourceStack> commandContextBuilder, String string) throws CommandSyntaxException {
        ParsedArgument<CommandSourceStack, ?> parsedArgument = (ParsedArgument)commandContextBuilder.getArguments().get(string);
        return parsedArgument != null && this.getValueType().isInstance(parsedArgument.getResult()) ? this.resolvePreview((CommandSourceStack)commandContextBuilder.getSource(), this.getValueType().cast(parsedArgument.getResult())) : null;
    }

    CompletableFuture<Component> resolvePreview(CommandSourceStack var1, T var2) throws CommandSyntaxException;

    Class<T> getValueType();
}

