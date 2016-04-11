package net.minecraft.server.command;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class ParticleCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "particle";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.particle.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 8) {
            throw new IncorrectUsageException("commands.particle.usage");
        }

        boolean bl = false;
        ParticleType particleType = ParticleType.byName(strings[0]);
        if (particleType == null) {
            throw new CommandException("commands.particle.notFound", strings[0]);
        }

        String string = strings[0];
        Vec3d vec3d = commandSource.getCommandSourcePos();
        double d = (float)parseCoordinate(vec3d.x, strings[1], true);
        double e = (float)parseCoordinate(vec3d.y, strings[2], true);
        double f = (float)parseCoordinate(vec3d.z, strings[3], true);
        double g = (float)parseDouble(strings[4]);
        double h = (float)parseDouble(strings[5]);
        double i = (float)parseDouble(strings[6]);
        double j = (float)parseDouble(strings[7]);
        int k = 0;
        if (strings.length > 8) {
            k = parseInt(strings[8], 0);
        }

        boolean bl2 = false;
        if (strings.length > 9 && "force".equals(strings[9])) {
            bl2 = true;
        }

        ServerPlayerEntity serverPlayerEntity;
        if (strings.length > 10) {
            serverPlayerEntity = parsePlayer(minecraftServer, commandSource, strings[10]);
        } else {
            serverPlayerEntity = null;
        }

        int[] is = new int[particleType.getParameterCount()];

        for (int l = 0; l < is.length; l++) {
            if (strings.length > 11 + l) {
                try {
                    is[l] = Integer.parseInt(strings[11 + l]);
                } catch (NumberFormatException numberFormatException) {
                    throw new CommandException("commands.particle.invalidParam", strings[11 + l]);
                }
            }
        }

        World world = commandSource.getCommandSourceWorld();
        if (world instanceof ServerWorld) {
            ServerWorld serverWorld = (ServerWorld)world;
            if (serverPlayerEntity == null) {
                serverWorld.addParticle(particleType, bl2, d, e, f, k, g, h, i, j, is);
            } else {
                serverWorld.addParticle(serverPlayerEntity, particleType, bl2, d, e, f, k, g, h, i, j, is);
            }

            sendSuccess(commandSource, this, "commands.particle.success", string, Math.max(k, 1));
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        if (strings.length == 1) {
            return suggestMatching(strings, ParticleType.getNames());
        } else if (strings.length > 1 && strings.length <= 4) {
            return suggestCoordinate(strings, 1, blockPos);
        } else if (strings.length == 10) {
            return suggestMatching(strings, "normal", "force");
        } else {
            return strings.length == 11 ? suggestMatching(strings, minecraftServer.getPlayerNames()) : Collections.emptyList();
        }
    }

    @Override
    public boolean hasTargetSelectorAt(String[] strings, int i) {
        return i == 10;
    }
}

