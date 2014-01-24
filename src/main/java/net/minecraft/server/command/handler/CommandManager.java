package net.minecraft.server.command.handler;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.AchievementCommand;
import net.minecraft.server.command.BlockDataCommand;
import net.minecraft.server.command.ClearCommand;
import net.minecraft.server.command.CloneCommand;
import net.minecraft.server.command.DebugCommand;
import net.minecraft.server.command.DefaultGameModeCommand;
import net.minecraft.server.command.DifficultyCommand;
import net.minecraft.server.command.EffectCommand;
import net.minecraft.server.command.EnchantCommand;
import net.minecraft.server.command.ExperienceCommand;
import net.minecraft.server.command.FillCommand;
import net.minecraft.server.command.GameModeCommand;
import net.minecraft.server.command.GameRuleCommand;
import net.minecraft.server.command.GiveCommand;
import net.minecraft.server.command.HelpCommand;
import net.minecraft.server.command.KillCommand;
import net.minecraft.server.command.MeCommand;
import net.minecraft.server.command.ParticleCommand;
import net.minecraft.server.command.PlaySoundCommand;
import net.minecraft.server.command.SayCommand;
import net.minecraft.server.command.ScoreboardCommand;
import net.minecraft.server.command.SeedCommand;
import net.minecraft.server.command.SetBlockCommand;
import net.minecraft.server.command.SetWorldSpawnCommand;
import net.minecraft.server.command.SpawnPointCommand;
import net.minecraft.server.command.SpreadPlayersCommand;
import net.minecraft.server.command.SummonCommand;
import net.minecraft.server.command.TellCommand;
import net.minecraft.server.command.TellRawCommand;
import net.minecraft.server.command.TestForBlockCommand;
import net.minecraft.server.command.TestForCommand;
import net.minecraft.server.command.TimeCommand;
import net.minecraft.server.command.ToggleDownfallCommand;
import net.minecraft.server.command.TpCommand;
import net.minecraft.server.command.WeatherCommand;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.dedicated.command.BanCommand;
import net.minecraft.server.dedicated.command.BanIpCommand;
import net.minecraft.server.dedicated.command.BanListCommand;
import net.minecraft.server.dedicated.command.DeOpCommand;
import net.minecraft.server.dedicated.command.KickCommand;
import net.minecraft.server.dedicated.command.ListCommand;
import net.minecraft.server.dedicated.command.OpCommand;
import net.minecraft.server.dedicated.command.PardonCommand;
import net.minecraft.server.dedicated.command.PardonIpCommand;
import net.minecraft.server.dedicated.command.SaveAllCommand;
import net.minecraft.server.dedicated.command.SaveOffCommand;
import net.minecraft.server.dedicated.command.SaveOnCommand;
import net.minecraft.server.dedicated.command.SetIdleTimeoutCommand;
import net.minecraft.server.dedicated.command.StopCommand;
import net.minecraft.server.dedicated.command.WhitelistCommand;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.integrated.command.PublishCommand;
import net.minecraft.text.Formatting;
import net.minecraft.text.TranslatableText;

public class CommandManager extends CommandRegistry implements CommandListener {
    public CommandManager() {
        this.register(new TimeCommand());
        this.register(new GameModeCommand());
        this.register(new DifficultyCommand());
        this.register(new DefaultGameModeCommand());
        this.register(new KillCommand());
        this.register(new ToggleDownfallCommand());
        this.register(new WeatherCommand());
        this.register(new ExperienceCommand());
        this.register(new TpCommand());
        this.register(new GiveCommand());
        this.register(new EffectCommand());
        this.register(new EnchantCommand());
        this.register(new ParticleCommand());
        this.register(new MeCommand());
        this.register(new SeedCommand());
        this.register(new HelpCommand());
        this.register(new DebugCommand());
        this.register(new TellCommand());
        this.register(new SayCommand());
        this.register(new SpawnPointCommand());
        this.register(new SetWorldSpawnCommand());
        this.register(new GameRuleCommand());
        this.register(new ClearCommand());
        this.register(new TestForCommand());
        this.register(new SpreadPlayersCommand());
        this.register(new PlaySoundCommand());
        this.register(new ScoreboardCommand());
        this.register(new AchievementCommand());
        this.register(new SummonCommand());
        this.register(new SetBlockCommand());
        this.register(new FillCommand());
        this.register(new CloneCommand());
        this.register(new BlockDataCommand());
        this.register(new TestForBlockCommand());
        this.register(new TellRawCommand());
        if (MinecraftServer.getInstance().isDedicated()) {
            this.register(new OpCommand());
            this.register(new DeOpCommand());
            this.register(new StopCommand());
            this.register(new SaveAllCommand());
            this.register(new SaveOffCommand());
            this.register(new SaveOnCommand());
            this.register(new BanIpCommand());
            this.register(new PardonIpCommand());
            this.register(new BanCommand());
            this.register(new BanListCommand());
            this.register(new PardonCommand());
            this.register(new KickCommand());
            this.register(new ListCommand());
            this.register(new WhitelistCommand());
            this.register(new SetIdleTimeoutCommand());
        } else {
            this.register(new PublishCommand());
        }

        AbstractCommand.setListener(this);
    }

    @Override
    public void sendSuccess(CommandSource var1, int var2, String var3, Object... var4) {
        boolean var5 = true;
        MinecraftServer var6 = MinecraftServer.getInstance();
        if (var1 instanceof CommandExecutor && !var6.worlds[0].getGameRules().getBoolean("commandBlockOutput")) {
            var5 = false;
        }

        TranslatableText var7 = new TranslatableText("chat.type.admin", var1.getName(), new TranslatableText(var3, var4));
        var7.getStyle().setColor(Formatting.GRAY);
        var7.getStyle().setItalic(true);
        if (var5) {
            for (ServerPlayerEntity var9 : var6.getPlayerManager().players) {
                if (var9 != var1 && var6.getPlayerManager().isOp(var9.getName())) {
                    var9.sendMessage(var7);
                }
            }
        }

        if (var1 != var6 && var6.worlds[0].getGameRules().getBoolean("logAdminCommands")) {
            var6.sendMessage(var7);
        }

        if ((var2 & 1) != 1) {
            var1.sendMessage(new TranslatableText(var3, var4));
        }
    }
}

