package net.minecraft.server.command;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.network.packet.s2c.play.CustomSoundEventS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class PlaySoundCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "playsound";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.playsound.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 2) {
            throw new IncorrectUsageException(this.getUsage(commandSource));
        }

        int i = 0;
        String string = strings[i++];
        String string2 = strings[i++];
        SoundCategory soundCategory = SoundCategory.byName(string2);
        if (soundCategory == null) {
            throw new CommandException("commands.playsound.unknownSoundSource", string2);
        }

        ServerPlayerEntity serverPlayerEntity = parsePlayer(minecraftServer, commandSource, strings[i++]);
        Vec3d vec3d = commandSource.getCommandSourcePos();
        double d = strings.length > i ? parseCoordinate(vec3d.x, strings[i++], true) : vec3d.x;
        double e = strings.length > i ? parseCoordinate(vec3d.y, strings[i++], 0, 0, false) : vec3d.y;
        double f = strings.length > i ? parseCoordinate(vec3d.z, strings[i++], true) : vec3d.z;
        double g = strings.length > i ? parseDouble(strings[i++], 0.0, Float.MAX_VALUE) : 1.0;
        double h = strings.length > i ? parseDouble(strings[i++], 0.0, 2.0) : 1.0;
        double j = strings.length > i ? parseDouble(strings[i], 0.0, 1.0) : 0.0;
        double k = g > 1.0 ? g * 16.0 : 16.0;
        double l = serverPlayerEntity.distanceTo(d, e, f);
        if (l > k) {
            if (j <= 0.0) {
                throw new CommandException("commands.playsound.playerTooFar", serverPlayerEntity.getName());
            }

            double m = d - serverPlayerEntity.x;
            double n = e - serverPlayerEntity.y;
            double o = f - serverPlayerEntity.z;
            double p = Math.sqrt(m * m + n * n + o * o);
            if (p > 0.0) {
                d = serverPlayerEntity.x + m / p * 2.0;
                e = serverPlayerEntity.y + n / p * 2.0;
                f = serverPlayerEntity.z + o / p * 2.0;
            }

            g = j;
        }

        serverPlayerEntity.networkHandler.sendPacket(new CustomSoundEventS2CPacket(string, soundCategory, d, e, f, (float)g, (float)h));
        sendSuccess(commandSource, this, "commands.playsound.success", string, serverPlayerEntity.getName());
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        if (strings.length == 1) {
            return suggestMatching(strings, SoundEvent.REGISTRY.keySet());
        } else if (strings.length == 2) {
            return suggestMatching(strings, SoundCategory.getNames());
        } else if (strings.length == 3) {
            return suggestMatching(strings, minecraftServer.getPlayerNames());
        } else {
            return strings.length > 3 && strings.length <= 6 ? suggestCoordinate(strings, 3, blockPos) : Collections.emptyList();
        }
    }

    @Override
    public boolean hasTargetSelectorAt(String[] strings, int i) {
        return i == 2;
    }
}

