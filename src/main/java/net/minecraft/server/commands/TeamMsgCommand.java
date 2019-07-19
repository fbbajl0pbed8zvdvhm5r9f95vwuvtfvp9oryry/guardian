package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.scores.PlayerTeam;

public class TeamMsgCommand {
    private static final SimpleCommandExceptionType ERROR_NOT_ON_TEAM = new SimpleCommandExceptionType(new TranslatableComponent("commands.teammsg.failed.noteam", new Object[0]));

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        LiteralCommandNode<CommandSourceStack> literalCommandNode = commandDispatcher.register((LiteralArgumentBuilder)Commands.literal("teammsg").then(Commands.argument("message", MessageArgument.message()).executes((commandContext) -> {
            return sendMessage((CommandSourceStack)commandContext.getSource(), MessageArgument.getMessage(commandContext, "message"));
        })));
        commandDispatcher.register((LiteralArgumentBuilder)Commands.literal("tm").redirect(literalCommandNode));
    }

    private static int sendMessage(CommandSourceStack commandSourceStack, Component component) throws CommandSyntaxException {
        Entity entity = commandSourceStack.getEntityOrException();
        PlayerTeam playerTeam = (PlayerTeam)entity.getTeam();
        if (playerTeam == null) {
            throw ERROR_NOT_ON_TEAM.create();
        } else {
            Consumer<Style> consumer = (style) -> {
                style.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TranslatableComponent("chat.type.team.hover", new Object[0]))).setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/teammsg "));
            };
            Component component2 = playerTeam.getFormattedDisplayName().withStyle(consumer);
            Iterator var6 = component2.getSiblings().iterator();

            while(var6.hasNext()) {
                Component component3 = (Component)var6.next();
                component3.withStyle(consumer);
            }

            List<ServerPlayer> list = commandSourceStack.getServer().getPlayerList().getPlayers();
            Iterator var10 = list.iterator();

            while(var10.hasNext()) {
                ServerPlayer serverPlayer = (ServerPlayer)var10.next();
                if (serverPlayer == entity) {
                    serverPlayer.sendMessage(new TranslatableComponent("chat.type.team.sent", new Object[]{component2, commandSourceStack.getDisplayName(), component.deepCopy()}));
                } else if (serverPlayer.getTeam() == playerTeam) {
                    serverPlayer.sendMessage(new TranslatableComponent("chat.type.team.text", new Object[]{component2, commandSourceStack.getDisplayName(), component.deepCopy()}));
                }
            }

            return list.size();
        }
    }
}

