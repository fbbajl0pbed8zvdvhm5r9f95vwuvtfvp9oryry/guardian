package net.minecraft.unmapped;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.command.argument.MessageArgument;
import net.minecraft.entity.Entity;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class C_98455557 {
    private static final SimpleCommandExceptionType f_80896347 = new SimpleCommandExceptionType(new TranslatableText("commands.teammsg.failed.noteam"));

    public static void m_72255945(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        LiteralCommandNode<CommandSourceStack> literalCommandNode = commandDispatcher.register(
            CommandManager.literal("teammsg")
                .then(
                    CommandManager.argument("message", MessageArgument.message())
                        .executes(commandContext -> m_78858003(commandContext.getSource(), MessageArgument.getMessage(commandContext, "message")))
                )
        );
        commandDispatcher.register(CommandManager.literal("tm").redirect(literalCommandNode));
    }

    private static int m_78858003(CommandSourceStack commandSourceStack, Text text) throws CommandSyntaxException {
        Entity entity = commandSourceStack.getEntityOrThrow();
        Team team = (Team)entity.getTeam();
        if (team == null) {
            throw f_80896347.create();
        }

        Consumer<Style> consumer = style -> style.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TranslatableText("chat.type.team.hover")))
            .setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/teammsg "));
        Text text2 = team.getDecoratedDisplayName().withStyle(consumer);

        for (Text text3 : text2.getSiblings()) {
            text3.withStyle(consumer);
        }

        List<ServerPlayerEntity> list = commandSourceStack.getServer().getPlayerManager().getAll();

        for (ServerPlayerEntity serverPlayerEntity : list) {
            if (serverPlayerEntity == entity) {
                serverPlayerEntity.sendMessage(new TranslatableText("chat.type.team.sent", text2, commandSourceStack.getDisplayName(), text.deepCopy()));
            } else if (serverPlayerEntity.getTeam() == team) {
                serverPlayerEntity.sendMessage(new TranslatableText("chat.type.team.text", text2, commandSourceStack.getDisplayName(), text.deepCopy()));
            }
        }

        return list.size();
    }
}

