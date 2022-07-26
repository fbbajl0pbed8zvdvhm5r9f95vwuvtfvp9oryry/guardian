package net.minecraft.command.argument;

import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import java.util.ArrayList;
import java.util.List;

/**
 * A list of parsed {@linkplain DecoratableArgumentType decoratable arguments}.
 * 
 * @see #of
 */
public record DecoratableArgumentList<S>(List<DecoratableArgumentList.ParsedArgument<S>> arguments) {
    /**
     * {@return a new instance of this list from {@code parseResults}}
     */
    public static <S> DecoratableArgumentList<S> of(ParseResults<S> parseResults) {
        CommandContextBuilder<S> commandContextBuilder = parseResults.getContext();
        CommandContextBuilder<S> commandContextBuilder2 = commandContextBuilder;
        List<DecoratableArgumentList.ParsedArgument<S>> list = collectDecoratableArguments(commandContextBuilder2);

        CommandContextBuilder<S> commandContextBuilder3;
        while ((commandContextBuilder3 = commandContextBuilder2.getChild()) != null) {
            boolean bl = commandContextBuilder3.getRootNode() != commandContextBuilder.getRootNode();
            if (!bl) {
                break;
            }

            list.addAll(collectDecoratableArguments(commandContextBuilder3));
            commandContextBuilder2 = commandContextBuilder3;
        }

        return new DecoratableArgumentList<>(list);
    }

    private static <S> List<DecoratableArgumentList.ParsedArgument<S>> collectDecoratableArguments(CommandContextBuilder<S> contextBuilder) {
        List<DecoratableArgumentList.ParsedArgument<S>> list = new ArrayList<>();

        for (ParsedCommandNode<S> parsedCommandNode : contextBuilder.getNodes()) {
            if (parsedCommandNode.getNode() instanceof ArgumentCommandNode<S, ?> argumentCommandNode
                && argumentCommandNode.getType() instanceof DecoratableArgumentType<?> decoratableArgumentType) {
                com.mojang.brigadier.context.ParsedArgument<S, ?> parsedArgument = contextBuilder.getArguments().get(argumentCommandNode.getName());
                if (parsedArgument != null) {
                    list.add(new DecoratableArgumentList.ParsedArgument<>(argumentCommandNode, parsedArgument, decoratableArgumentType));
                }
            }
        }

        return list;
    }

    /**
     * {@return whether {@code node} is in this list of parsed decorated arguments}
     */
    public boolean contains(CommandNode<?> node) {
        for (DecoratableArgumentList.ParsedArgument<S> parsedArgument : this.arguments) {
            if (parsedArgument.node() == node) {
                return true;
            }
        }

        return false;
    }

    /**
     * A parsed decoratable argument, also used as the entry of {@link DecoratableArgumentList}.
     */
    public record ParsedArgument<S>(
        ArgumentCommandNode<S, ?> node, com.mojang.brigadier.context.ParsedArgument<S, ?> parsedValue, DecoratableArgumentType<?> argumentType
    ) {
        public String getNodeName() {
            return this.node.getName();
        }
    }
}

