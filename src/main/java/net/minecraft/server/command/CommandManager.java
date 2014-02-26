package net.minecraft.server.command;

import net.minecraft.command.AbstractCommand;
import net.minecraft.command.Command;
import net.minecraft.command.CommandProvider;
import net.minecraft.command.CommandSource;
import net.minecraft.command.class_1794;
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
import net.minecraft.server.dedicated.command.SetIdleTimeoutCommand;
import net.minecraft.server.dedicated.command.StopCommand;
import net.minecraft.server.dedicated.command.WhitelistCommand;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;
import net.minecraft.world.CommandBlockExecutor;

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
        this.registerCommand(new SetWorldSpawnCommand());
        this.registerCommand(new GameRuleCommand());
        this.registerCommand(new ClearCommand());
        this.registerCommand(new TestForCommand());
        this.registerCommand(new SpreadPlayersCommand());
        this.registerCommand(new PlaySoundCommand());
        this.registerCommand(new ScoreboardCommand());
        this.registerCommand(new AchievementCommand());
        this.registerCommand(new SummonCommand());
        this.registerCommand(new SetBlockCommand());
        this.registerCommand(new TestForBlockCommand());
        this.registerCommand(new TellRawCommand());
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
            this.registerCommand(new SetIdleTimeoutCommand());
            this.registerCommand(new class_1794());
        } else {
            this.registerCommand(new PublishCommand());
        }

        AbstractCommand.setCommandProvider(this);
    }

    @Override
    public void run(CommandSource var1, Command var2, int var3, String var4, Object... var5) {
        boolean var6 = true;
        if (var1 instanceof CommandBlockExecutor && !MinecraftServer.getServer().worlds[0].getGameRules().getBoolean("commandBlockOutput")) {
            var6 = false;
        }

        TranslatableText var7 = new TranslatableText("chat.type.admin", var1.getTranslationKey(), new TranslatableText(var4, var5));
        var7.getStyle().setFormatting(Formatting.GRAY);
        var7.getStyle().setItalic(true);
        if (var6) {
            for (ServerPlayerEntity var9 : MinecraftServer.getServer().getPlayerManager().players) {
                if (var9 != var1
                    && MinecraftServer.getServer().getPlayerManager().method_8232(var9.getTranslationKey())
                    && var2.isAccessible(var9)
                    && (!(var1 instanceof Console) || MinecraftServer.getServer().shouldBroadcastRconToOps())) {
                    var9.sendMessage(var7);
                }
            }
        }

        if (var1 != MinecraftServer.getServer()) {
            MinecraftServer.getServer().sendMessage(var7);
        }

        if ((var3 & 1) != 1) {
            var1.sendMessage(new TranslatableText(var4, var5));
        }
    }
}

