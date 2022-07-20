package net.minecraft.network.chat;

import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.context.ParsedArgument;
import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.commands.arguments.PreviewedArgument;

public record PreviewableCommand<S>(List<Argument<S>> arguments) {
    public PreviewableCommand(List<Argument<S>> list) {
        this.arguments = list;
    }

    public static <S> PreviewableCommand<S> of(ParseResults<S> parseResults) {
        CommandContextBuilder<S> commandContextBuilder = parseResults.getContext();
        CommandContextBuilder<S> commandContextBuilder2 = commandContextBuilder;

        List list;
        CommandContextBuilder commandContextBuilder3;
        for(list = collectArguments(commandContextBuilder); (commandContextBuilder3 = commandContextBuilder2.getChild()) != null; commandContextBuilder2 = commandContextBuilder3) {
            boolean bl = commandContextBuilder3.getRootNode() != commandContextBuilder.getRootNode();
            if (!bl) {
                break;
            }

            list.addAll(collectArguments(commandContextBuilder3));
        }

        return new PreviewableCommand(list);
    }

    private static <S> List<Argument<S>> collectArguments(CommandContextBuilder<S> commandContextBuilder) {
        List<Argument<S>> list = new ArrayList();
        Iterator var2 = commandContextBuilder.getNodes().iterator();

        while(var2.hasNext()) {
            ParsedCommandNode<S> parsedCommandNode = (ParsedCommandNode)var2.next();
            CommandNode var6 = parsedCommandNode.getNode();
            if (var6 instanceof ArgumentCommandNode<S, ?> argumentCommandNode) {
                ArgumentType var7 = argumentCommandNode.getType();
                if (var7 instanceof PreviewedArgument<?> previewedArgument) {
                    ParsedArgument<S, ?> parsedArgument = (ParsedArgument)commandContextBuilder.getArguments().get(argumentCommandNode.getName());
                    if (parsedArgument != null) {
                        list.add(new Argument(argumentCommandNode, parsedArgument, previewedArgument));
                    }
                }
            }
        }

        return list;
    }

    public boolean isPreviewed(CommandNode<?> commandNode) {
        Iterator var2 = this.arguments.iterator();

        Argument argument;
        do {
            if (!var2.hasNext()) {
                return false;
            }

            argument = (Argument)var2.next();
        } while(argument.node() != commandNode);

        return true;
    }

    public List<Argument<S>> arguments() {
        return this.arguments;
    }

    public static record Argument<S>(ArgumentCommandNode<S, ?> node, ParsedArgument<S, ?> parsedValue, PreviewedArgument<?> previewType) {
        public Argument(ArgumentCommandNode<S, ?> argumentCommandNode, ParsedArgument<S, ?> parsedArgument, PreviewedArgument<?> previewedArgument) {
            this.node = argumentCommandNode;
            this.parsedValue = parsedArgument;
            this.previewType = previewedArgument;
        }

        public String name() {
            return this.node.getName();
        }

        public ArgumentCommandNode<S, ?> node() {
            return this.node;
        }

        public ParsedArgument<S, ?> parsedValue() {
            return this.parsedValue;
        }

        public PreviewedArgument<?> previewType() {
            return this.previewType;
        }
    }
}

