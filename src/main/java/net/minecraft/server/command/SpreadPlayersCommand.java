package net.minecraft.server.command;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.ParameterizedCommandExceptionType;
import java.util.Collection;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.command.argument.Vec2fArgument;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.world.BlockView;

public class SpreadPlayersCommand {
    private static final ParameterizedCommandExceptionType COULD_NOT_SPREAD_TEAMS_EXCEPTION = new ParameterizedCommandExceptionType(
        "commands.spreadplayers.failed.teams",
        "Could not spread ${count} teams around ${x}, ${z} (too many entities for space - try using spread of at most ${recommended})",
        "count",
        "x",
        "z",
        "recommended"
    );
    private static final ParameterizedCommandExceptionType COULD_NOT_SPREAD_ENTITIES_EXCEPTION = new ParameterizedCommandExceptionType(
        "commands.spreadplayers.failed.entities",
        "Could not spread ${count} entities around ${x}, ${z} (too many entities for space - try using spread of at most ${recommended})",
        "count",
        "x",
        "z",
        "recommended"
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("spreadplayers")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.argument("center", Vec2fArgument.vec2f())
                        .then(
                            CommandManager.argument("spreadDistance", FloatArgumentType.floatArg(0.0F))
                                .then(
                                    CommandManager.argument("maxRange", FloatArgumentType.floatArg(1.0F))
                                        .then(
                                            CommandManager.argument("respectTeams", BoolArgumentType.bool())
                                                .then(
                                                    CommandManager.argument("targets", EntityArgument.entities())
                                                        .executes(
                                                            commandContext -> spreadPlayers(
                                                                commandContext.getSource(),
                                                                Vec2fArgument.getVec2f(commandContext, "center"),
                                                                FloatArgumentType.getFloat(commandContext, "spreadDistance"),
                                                                FloatArgumentType.getFloat(commandContext, "maxRange"),
                                                                BoolArgumentType.getBool(commandContext, "respectTeams"),
                                                                EntityArgument.getEntities(commandContext, "targets")
                                                            )
                                                        )
                                                )
                                        )
                                )
                        )
                )
        );
    }

    private static int spreadPlayers(CommandSourceStack commandSourceStack, Vec2f vec2f, float f, float g, boolean bl, Collection<? extends Entity> collection) throws CommandSyntaxException {
        Random random = new Random();
        double d = vec2f.x - g;
        double e = vec2f.y - g;
        double h = vec2f.x + g;
        double i = vec2f.y + g;
        SpreadPlayersCommand.Pile[] piles = makePiles(random, bl ? getTeamCount(collection) : collection.size(), d, e, h, i);
        spreadPlayers(vec2f, f, commandSourceStack.getWorld(), random, d, e, h, i, piles, bl);
        double j = teleportPlayers(collection, commandSourceStack.getWorld(), piles, bl);
        commandSourceStack.sendSuccess(
            new TranslatableText(
                "commands.spreadplayers.success." + (bl ? "teams" : "entities"), piles.length, vec2f.x, vec2f.y, String.format(Locale.ROOT, "%.2f", j)
            ),
            true
        );
        return piles.length;
    }

    private static int getTeamCount(Collection<? extends Entity> collection) {
        Set<AbstractTeam> set = Sets.newHashSet();

        for (Entity entity : collection) {
            if (entity instanceof PlayerEntity) {
                set.add(entity.getTeam());
            } else {
                set.add(null);
            }
        }

        return set.size();
    }

    private static void spreadPlayers(
        Vec2f vec2f, double d, ServerWorld serverWorld, Random random, double e, double f, double g, double h, SpreadPlayersCommand.Pile[] piles, boolean bl
    ) throws CommandSyntaxException {
        boolean bl2 = true;
        double i = Float.MAX_VALUE;

        int j;
        for (j = 0; j < 10000 && bl2; j++) {
            bl2 = false;
            i = Float.MAX_VALUE;

            for (int k = 0; k < piles.length; k++) {
                SpreadPlayersCommand.Pile pile = piles[k];
                int l = 0;
                SpreadPlayersCommand.Pile pile2 = new SpreadPlayersCommand.Pile();

                for (int m = 0; m < piles.length; m++) {
                    if (k != m) {
                        SpreadPlayersCommand.Pile pile3 = piles[m];
                        double n = pile.distanceTo(pile3);
                        i = Math.min(n, i);
                        if (n < d) {
                            l++;
                            pile2.x = pile2.x + (pile3.x - pile.x);
                            pile2.z = pile2.z + (pile3.z - pile.z);
                        }
                    }
                }

                if (l > 0) {
                    pile2.x = pile2.x / l;
                    pile2.z = pile2.z / l;
                    double o = pile2.absolute();
                    if (o > 0.0) {
                        pile2.normalize();
                        pile.subtract(pile2);
                    } else {
                        pile.setPileLocation(random, e, f, g, h);
                    }

                    bl2 = true;
                }

                if (pile.clamp(e, f, g, h)) {
                    bl2 = true;
                }
            }

            if (!bl2) {
                for (SpreadPlayersCommand.Pile pile4 : piles) {
                    if (!pile4.isNotFireOrLiquidAtTopOfWorld(serverWorld)) {
                        pile4.setPileLocation(random, e, f, g, h);
                        bl2 = true;
                    }
                }
            }
        }

        if (i == Float.MAX_VALUE) {
            i = 0.0;
        }

        if (j >= 10000) {
            if (bl) {
                throw COULD_NOT_SPREAD_TEAMS_EXCEPTION.create(piles.length, vec2f.x, vec2f.y, String.format(Locale.ROOT, "%.2f", i));
            } else {
                throw COULD_NOT_SPREAD_ENTITIES_EXCEPTION.create(piles.length, vec2f.x, vec2f.y, String.format(Locale.ROOT, "%.2f", i));
            }
        }
    }

    private static double teleportPlayers(Collection<? extends Entity> collection, ServerWorld serverWorld, SpreadPlayersCommand.Pile[] piles, boolean bl) {
        double d = 0.0;
        int i = 0;
        Map<AbstractTeam, SpreadPlayersCommand.Pile> map = Maps.newHashMap();

        for (Entity entity : collection) {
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

            entity.teleport(MathHelper.floor(pile.x) + 0.5F, pile.getAboveHighestNonAir(serverWorld), MathHelper.floor(pile.z) + 0.5);
            double e = Double.MAX_VALUE;

            for (SpreadPlayersCommand.Pile pile3 : piles) {
                if (pile != pile3) {
                    double f = pile.distanceTo(pile3);
                    e = Math.min(f, e);
                }
            }

            d += e;
        }

        return collection.size() < 2 ? 0.0 : d / collection.size();
    }

    private static SpreadPlayersCommand.Pile[] makePiles(Random random, int i, double d, double e, double f, double g) {
        SpreadPlayersCommand.Pile[] piles = new SpreadPlayersCommand.Pile[i];

        for (int j = 0; j < piles.length; j++) {
            SpreadPlayersCommand.Pile pile = new SpreadPlayersCommand.Pile();
            pile.setPileLocation(random, d, e, f, g);
            piles[j] = pile;
        }

        return piles;
    }

    static class Pile {
        private double x;
        private double z;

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

        public int getAboveHighestNonAir(BlockView blockView) {
            BlockPos blockPos = new BlockPos(this.x, 256.0, this.z);

            while (blockPos.getY() > 0) {
                blockPos = blockPos.down();
                if (!blockView.getBlockState(blockPos).isAir()) {
                    return blockPos.getY() + 1;
                }
            }

            return 257;
        }

        public boolean isNotFireOrLiquidAtTopOfWorld(BlockView blockView) {
            BlockPos blockPos = new BlockPos(this.x, 256.0, this.z);

            while (blockPos.getY() > 0) {
                blockPos = blockPos.down();
                BlockState blockState = blockView.getBlockState(blockPos);
                if (!blockState.isAir()) {
                    Material material = blockState.getMaterial();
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

