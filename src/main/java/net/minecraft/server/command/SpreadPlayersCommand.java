package net.minecraft.server.command;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.EntityNotFoundException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.exception.PlayerNotFoundException;
import net.minecraft.server.command.source.CommandResults;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class SpreadPlayersCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "spreadplayers";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.spreadplayers.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 6) {
            throw new IncorrectUsageException("commands.spreadplayers.usage");
        }

        int i = 0;
        BlockPos blockPos = commandSource.getCommandSourceBlockPos();
        double d = parseCoordinate(blockPos.getX(), strings[i++], true);
        double e = parseCoordinate(blockPos.getZ(), strings[i++], true);
        double f = parseDouble(strings[i++], 0.0);
        double g = parseDouble(strings[i++], f + 1.0);
        boolean bl = parseBoolean(strings[i++]);
        List<Entity> list = Lists.newArrayList();

        while (i < strings.length) {
            String string = strings[i++];
            if (TargetSelector.isValid(string)) {
                List<Entity> list2 = TargetSelector.select(commandSource, string, Entity.class);
                if (list2.isEmpty()) {
                    throw new EntityNotFoundException("commands.generic.selector.notFound", string);
                }

                list.addAll(list2);
            } else {
                PlayerEntity playerEntity = minecraftServer.getPlayerManager().get(string);
                if (playerEntity == null) {
                    throw new PlayerNotFoundException("commands.generic.player.notFound", string);
                }

                list.add(playerEntity);
            }
        }

        commandSource.addResult(CommandResults.Type.AFFECTED_ENTITIES, list.size());
        if (list.isEmpty()) {
            throw new EntityNotFoundException("commands.spreadplayers.noop");
        }

        commandSource.sendMessage(new TranslatableText("commands.spreadplayers.spreading." + (bl ? "teams" : "players"), list.size(), g, d, e, f));
        this.spreadPlayers(commandSource, list, new SpreadPlayersCommand.Pile(d, e), f, g, list.get(0).world, bl);
    }

    private void spreadPlayers(CommandSource commandSource, List<Entity> list, SpreadPlayersCommand.Pile pile, double d, double e, World world, boolean bl) throws CommandException {
        Random random = new Random();
        double f = pile.x - e;
        double g = pile.z - e;
        double h = pile.x + e;
        double i = pile.z + e;
        SpreadPlayersCommand.Pile[] piles = this.makePiles(random, bl ? this.getTeamCount(list) : list.size(), f, g, h, i);
        int j = this.spreadPlayers(pile, d, world, random, f, g, h, i, piles, bl);
        double k = this.teleportPlayers(list, world, piles, bl);
        sendSuccess(commandSource, this, "commands.spreadplayers.success." + (bl ? "teams" : "players"), piles.length, pile.x, pile.z);
        if (piles.length > 1) {
            commandSource.sendMessage(new TranslatableText("commands.spreadplayers.info." + (bl ? "teams" : "players"), String.format("%.2f", k), j));
        }
    }

    private int getTeamCount(List<Entity> list) {
        Set<AbstractTeam> set = Sets.newHashSet();

        for (Entity entity : list) {
            if (entity instanceof PlayerEntity) {
                set.add(entity.getTeam());
            } else {
                set.add(null);
            }
        }

        return set.size();
    }

    private int spreadPlayers(
        SpreadPlayersCommand.Pile pile,
        double d,
        World world,
        Random random,
        double e,
        double f,
        double g,
        double h,
        SpreadPlayersCommand.Pile[] piles,
        boolean bl
    ) throws CommandException {
        boolean bl2 = true;
        double i = Float.MAX_VALUE;

        int j;
        for (j = 0; j < 10000 && bl2; j++) {
            bl2 = false;
            i = Float.MAX_VALUE;

            for (int k = 0; k < piles.length; k++) {
                SpreadPlayersCommand.Pile pile2 = piles[k];
                int l = 0;
                SpreadPlayersCommand.Pile pile3 = new SpreadPlayersCommand.Pile();

                for (int m = 0; m < piles.length; m++) {
                    if (k != m) {
                        SpreadPlayersCommand.Pile pile4 = piles[m];
                        double n = pile2.distanceTo(pile4);
                        i = Math.min(n, i);
                        if (n < d) {
                            l++;
                            pile3.x = pile3.x + (pile4.x - pile2.x);
                            pile3.z = pile3.z + (pile4.z - pile2.z);
                        }
                    }
                }

                if (l > 0) {
                    pile3.x /= l;
                    pile3.z /= l;
                    double o = pile3.absolute();
                    if (o > 0.0) {
                        pile3.normalize();
                        pile2.subtract(pile3);
                    } else {
                        pile2.setPileLocation(random, e, f, g, h);
                    }

                    bl2 = true;
                }

                if (pile2.clamp(e, f, g, h)) {
                    bl2 = true;
                }
            }

            if (!bl2) {
                for (SpreadPlayersCommand.Pile pile5 : piles) {
                    if (!pile5.isNotFireOrLiquidAtTopOfWorld(world)) {
                        pile5.setPileLocation(random, e, f, g, h);
                        bl2 = true;
                    }
                }
            }
        }

        if (j >= 10000) {
            throw new CommandException("commands.spreadplayers.failure." + (bl ? "teams" : "players"), piles.length, pile.x, pile.z, String.format("%.2f", i));
        } else {
            return j;
        }
    }

    private double teleportPlayers(List<Entity> list, World world, SpreadPlayersCommand.Pile[] piles, boolean bl) {
        double d = 0.0;
        int i = 0;
        Map<AbstractTeam, SpreadPlayersCommand.Pile> map = Maps.newHashMap();

        for (int j = 0; j < list.size(); j++) {
            Entity entity = list.get(j);
            SpreadPlayersCommand.Pile pile;
            if (bl) {
                AbstractTeam abstractTeam = entity instanceof PlayerEntity ? entity.getTeam() : null;
                if (!map.containsKey(abstractTeam)) {
                    map.put(abstractTeam, piles[i++]);
                }

                pile = map.get(abstractTeam);
            } else {
                pile = piles[i++];
            }

            entity.teleport(MathHelper.floor(pile.x) + 0.5F, pile.getAboveHighestNonAir(world), MathHelper.floor(pile.z) + 0.5);
            double e = Double.MAX_VALUE;

            for (SpreadPlayersCommand.Pile pile3 : piles) {
                if (pile != pile3) {
                    double f = pile.distanceTo(pile3);
                    e = Math.min(f, e);
                }
            }

            d += e;
        }

        return d / list.size();
    }

    private SpreadPlayersCommand.Pile[] makePiles(Random random, int i, double d, double e, double f, double g) {
        SpreadPlayersCommand.Pile[] piles = new SpreadPlayersCommand.Pile[i];

        for (int j = 0; j < piles.length; j++) {
            SpreadPlayersCommand.Pile pile = new SpreadPlayersCommand.Pile();
            pile.setPileLocation(random, d, e, f, g);
            piles[j] = pile;
        }

        return piles;
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        return strings.length >= 1 && strings.length <= 2 ? suggestHorizontalCoordinate(strings, 0, blockPos) : Collections.emptyList();
    }

    static class Pile {
        double x;
        double z;

        Pile() {
        }

        Pile(double d, double e) {
            this.x = d;
            this.z = e;
        }

        double distanceTo(SpreadPlayersCommand.Pile pile) {
            double d = this.x - pile.x;
            double e = this.z - pile.z;
            return Math.sqrt(d * d + e * e);
        }

        void normalize() {
            double d = this.absolute();
            this.x /= d;
            this.z /= d;
        }

        float absolute() {
            return MathHelper.sqrt(this.x * this.x + this.z * this.z);
        }

        public void subtract(SpreadPlayersCommand.Pile pile) {
            this.x = this.x - pile.x;
            this.z = this.z - pile.z;
        }

        public boolean clamp(double d, double e, double f, double g) {
            boolean bl = false;
            if (this.x < d) {
                this.x = d;
                bl = true;
            } else if (this.x > f) {
                this.x = f;
                bl = true;
            }

            if (this.z < e) {
                this.z = e;
                bl = true;
            } else if (this.z > g) {
                this.z = g;
                bl = true;
            }

            return bl;
        }

        public int getAboveHighestNonAir(World world) {
            BlockPos blockPos = new BlockPos(this.x, 256.0, this.z);

            while (blockPos.getY() > 0) {
                blockPos = blockPos.down();
                if (world.getBlockState(blockPos).getMaterial() != Material.AIR) {
                    return blockPos.getY() + 1;
                }
            }

            return 257;
        }

        public boolean isNotFireOrLiquidAtTopOfWorld(World world) {
            BlockPos blockPos = new BlockPos(this.x, 256.0, this.z);

            while (blockPos.getY() > 0) {
                blockPos = blockPos.down();
                Material material = world.getBlockState(blockPos).getMaterial();
                if (material != Material.AIR) {
                    return !material.isLiquid() && material != Material.FIRE;
                }
            }

            return false;
        }

        public void setPileLocation(Random random, double d, double e, double f, double g) {
            this.x = MathHelper.nextDouble(random, d, f);
            this.z = MathHelper.nextDouble(random, e, g);
        }
    }
}

