package net.minecraft.server.command;

import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandProvider;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.command.BanCommand;
import net.minecraft.server.dedicated.command.BanIpCommand;
import net.minecraft.server.dedicated.command.BanListCommand;
import net.minecraft.server.dedicated.command.DeOpCommand;
import net.minecraft.server.dedicated.command.OpCommand;
import net.minecraft.server.dedicated.command.PardonCommand;
import net.minecraft.server.dedicated.command.PardonIpCommand;
import net.minecraft.server.dedicated.command.SaveAllCommand;
import net.minecraft.server.dedicated.command.SaveOffCommand;
import net.minecraft.server.dedicated.command.SaveOnCommand;
import net.minecraft.server.dedicated.command.StopCommand;
import net.minecraft.server.dedicated.command.WhitelistCommand;
import net.minecraft.text.ChatMessage;
import net.minecraft.util.Formatting;

public class CommandManager extends CommandRegistry implements CommandProvider {
    public CommandManager() {
        this.registerCommand(new TimeCommand());
        this.registerCommand(new GameModeCommand());
        this.registerCommand(new DifficultyCommand());
        this.registerCommand(new DefaultGameModeCommand());
        this.registerCommand(new KillCommand());
        this.registerCommand(new ToggleDownfallCommand());
        this.registerCommand(new WeatherCommand());
        this.registerCommand(new ExperienceCommand());
        this.registerCommand(new TeleportCommand());
        this.registerCommand(new GiveCommand());
        this.registerCommand(new EffectCommand());
        this.registerCommand(new EnchantCommand());
        this.registerCommand(new MeCommand());
        this.registerCommand(new SeedCommand());
        this.registerCommand(new HelpCommand());
        this.registerCommand(new DebugCommand());
        this.registerCommand(new MessageCommand());
        this.registerCommand(new SayCommand());
        this.registerCommand(new SpawnPointCommand());
        this.registerCommand(new GameRuleCommand());
        this.registerCommand(new ClearCommand());
        this.registerCommand(new TestForCommand());
        this.registerCommand(new SpreadPlayersCommand());
        this.registerCommand(new PlaySoundCommand());
        this.registerCommand(new ScoreboardCommand());
        if (MinecraftServer.getServer().isDedicated()) {
            this.registerCommand(new OpCommand());
            this.registerCommand(new DeOpCommand());
            this.registerCommand(new StopCommand());
            this.registerCommand(new SaveAllCommand());
            this.registerCommand(new SaveOffCommand());
            this.registerCommand(new SaveOnCommand());
            this.registerCommand(new BanIpCommand());
            this.registerCommand(new PardonIpCommand());
            this.registerCommand(new BanCommand());
            this.registerCommand(new BanListCommand());
            this.registerCommand(new PardonCommand());
            this.registerCommand(new KickCommand());
            this.registerCommand(new ListCommand());
            this.registerCommand(new WhitelistCommand());
        } else {
            this.registerCommand(new PublishCommand());
        }

        AbstractCommand.setCommandProvider(this);
    }

    @Override
    public void method_2767(CommandSource var1, int var2, String var3, Object... var4) {
        boolean var5 = true;
        if (var1 instanceof CommandBlockBlockEntity && !MinecraftServer.getServer().worlds[0].getGameRules().getBoolean("commandBlockOutput")) {
            var5 = false;
        }

        ChatMessage var6 = ChatMessage.createTranslateMessage("chat.type.admin", var1.getUsername(), ChatMessage.createTranslateMessage(var3, var4));
        var6.setColor(Formatting.GRAY);
        var6.setItalic(true);
        if (var5) {
            for (ServerPlayerEntity var8 : MinecraftServer.getServer().getPlayerManager().players) {
                if (var8 != var1 && MinecraftServer.getServer().getPlayerManager().canCheat(var8.getUsername())) {
                    var8.method_5505(var6);
                }
            }
        }

        if (var1 != MinecraftServer.getServer()) {
            MinecraftServer.getServer().method_5505(var6);
        }

        if ((var2 & 1) != 1) {
            var1.method_5505(ChatMessage.createTranslateMessage(var3, var4));
        }
    }
}

