package net.minecraft.network.chat;

import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.context.ParsedArgument;
import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.commands.arguments.SignedArgument;

public record SignableCommand<S>(List<Argument<S>> arguments) {
    public SignableCommand(List<Argument<S>> list) {
        this.arguments = list;
    }

    public static <S> SignableCommand<S> of(ParseResults<S> parseResults) {
        String string = parseResults.getReader().getString();
        CommandContextBuilder<S> commandContextBuilder = parseResults.getContext();
        CommandContextBuilder<S> commandContextBuilder2 = commandContextBuilder;

        List list;
        CommandContextBuilder commandContextBuilder3;
        for(list = collectArguments(string, commandContextBuilder); (commandContextBuilder3 = commandContextBuilder2.getChild()) != null; commandContextBuilder2 = commandContextBuilder3) {
            boolean bl = commandContextBuilder3.getRootNode() != commandContextBuilder.getRootNode();
            if (!bl) {
                break;
            }

            list.addAll(collectArguments(string, commandContextBuilder3));
        }

        return new SignableCommand(list);
    }

    private static <S> List<Argument<S>> collectArguments(String string, CommandContextBuilder<S> commandContextBuilder) {
        List<Argument<S>> list = new ArrayList();
        Iterator var3 = commandContextBuilder.getNodes().iterator();

        while(var3.hasNext()) {
            ParsedCommandNode<S> parsedCommandNode = (ParsedCommandNode)var3.next();
            CommandNode var6 = parsedCommandNode.getNode();
            if (var6 instanceof ArgumentCommandNode<S, ?> argumentCommandNode) {
                if (argumentCommandNode.getType() instanceof SignedArgument) {
                    ParsedArgument<S, ?> parsedArgument = (ParsedArgument)commandContextBuilder.getArguments().get(argumentCommandNode.getName());
                    if (parsedArgument != null) {
                        String string2 = parsedArgument.getRange().get(string);
                        list.add(new Argument(argumentCommandNode, string2));
                    }
                }
            }
        }

        return list;
    }

    public List<Argument<S>> arguments() {
        return this.arguments;
    }

    public static record Argument<S>(ArgumentCommandNode<S, ?> node, String value) {
        public Argument(ArgumentCommandNode<S, ?> argumentCommandNode, String string) {
            this.node = argumentCommandNode;
            this.value = string;
        }

        public String name() {
            return this.node.getName();
        }

        public ArgumentCommandNode<S, ?> node() {
            return this.node;
        }

        public String value() {
            return this.value;
        }
    }
}

