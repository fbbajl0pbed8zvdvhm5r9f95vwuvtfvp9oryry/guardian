package net.minecraft.server.command;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.CommandNotFoundException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.exception.InvalidNumberException;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

public class HelpCommand extends AbstractCommand {
    private static final String[] SEARGE_SAYS = new String[]{
        "Yolo",
        "/achievement take achievement.understandCommands @p",
        "Ask for help on twitter",
        "/deop @p",
        "Scoreboard deleted, commands blocked",
        "Contact helpdesk for help",
        "/testfornoob @p",
        "/trigger warning",
        "Oh my god, it's full of stats",
        "/kill @p[name=!Searge]",
        "Have you tried turning it off and on again?",
        "Sorry, no help today"
    };
    private final Random random = new Random();

    @Override
    public String getName() {
        return "help";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.help.usage";
    }

    @Override
    public List<String> getAliases() {
        return Arrays.asList("?");
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (commandSource instanceof CommandExecutor) {
            commandSource.sendMessage(new LiteralText("Searge says: ").append(SEARGE_SAYS[this.random.nextInt(SEARGE_SAYS.length) % SEARGE_SAYS.length]));
        } else {
            List<Command> list = this.getAvailableCommands(commandSource, minecraftServer);
            int i = 7;
            int j = (list.size() - 1) / 7;
            int k = 0;

            try {
                k = strings.length == 0 ? 0 : parseInt(strings[0], 1, j + 1) - 1;
            } catch (InvalidNumberException invalidNumberException) {
                Map<String, Command> map = this.getCommands(minecraftServer);
                Command command = map.get(strings[0]);
                if (command != null) {
                    throw new IncorrectUsageException(command.getUsage(commandSource));
                }

                if (MathHelper.parseInt(strings[0], -1) == -1 && MathHelper.parseInt(strings[0], -2) == -2) {
                    throw new CommandNotFoundException();
                }

                throw invalidNumberException;
            }

            int l = Math.min((k + 1) * 7, list.size());
            TranslatableText translatableText = new TranslatableText("commands.help.header", k + 1, j + 1);
            translatableText.getStyle().setColor(Formatting.DARK_GREEN);
            commandSource.sendMessage(translatableText);

            for (int m = k * 7; m < l; m++) {
                Command command2 = list.get(m);
                TranslatableText translatableText2 = new TranslatableText(command2.getUsage(commandSource));
                translatableText2.getStyle().setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/" + command2.getName() + " "));
                commandSource.sendMessage(translatableText2);
            }

            if (k == 0 && commandSource instanceof PlayerEntity) {
                TranslatableText translatableText3 = new TranslatableText("commands.help.footer");
                translatableText3.getStyle().setColor(Formatting.GREEN);
                commandSource.sendMessage(translatableText3);
            }
        }
    }

    protected List<Command> getAvailableCommands(CommandSource commandSource, MinecraftServer minecraftServer) {
        List<Command> list = minecraftServer.getCommandHandler().getAvailableCommands(commandSource);
        Collections.sort(list);
        return list;
    }

    protected Map<String, Command> getCommands(MinecraftServer minecraftServer) {
        return minecraftServer.getCommandHandler().getCommands();
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        if (strings.length == 1) {
            Set<String> set = this.getCommands(minecraftServer).keySet();
            return suggestMatching(strings, set.toArray(new String[set.size()]));
        } else {
            return Collections.emptyList();
        }
    }
}

