package net.minecraft.server.commands;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic4CommandExceptionType;
import java.util.Collection;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.Vec2Argument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.scores.Team;

public class SpreadPlayersCommand {
    private static final Dynamic4CommandExceptionType ERROR_FAILED_TO_SPREAD_TEAMS = new Dynamic4CommandExceptionType((object, object2, object3, object4) -> {
        return new TranslatableComponent("commands.spreadplayers.failed.teams", new Object[]{object, object2, object3, object4});
    });
    private static final Dynamic4CommandExceptionType ERROR_FAILED_TO_SPREAD_ENTITIES = new Dynamic4CommandExceptionType((object, object2, object3, object4) -> {
        return new TranslatableComponent("commands.spreadplayers.failed.entities", new Object[]{object, object2, object3, object4});
    });

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("spreadplayers").requires((commandSourceStack) -> {
            return commandSourceStack.hasPermission(2);
        })).then(Commands.argument("center", Vec2Argument.vec2()).then(Commands.argument("spreadDistance", FloatArgumentType.floatArg(0.0F)).then(Commands.argument("maxRange", FloatArgumentType.floatArg(1.0F)).then(Commands.argument("respectTeams", BoolArgumentType.bool()).then(Commands.argument("targets", EntityArgument.entities()).executes((commandContext) -> {
            return spreadPlayers((CommandSourceStack)commandContext.getSource(), Vec2Argument.getVec2(commandContext, "center"), FloatArgumentType.getFloat(commandContext, "spreadDistance"), FloatArgumentType.getFloat(commandContext, "maxRange"), BoolArgumentType.getBool(commandContext, "respectTeams"), EntityArgument.getEntities(commandContext, "targets"));
        })))))));
    }

    private static int spreadPlayers(CommandSourceStack commandSourceStack, Vec2 vec2, float f, float g, boolean bl, Collection<? extends Entity> collection) throws CommandSyntaxException {
        Random random = new Random();
        double d = (double)(vec2.x - g);
        double e = (double)(vec2.y - g);
        double h = (double)(vec2.x + g);
        double i = (double)(vec2.y + g);
        Position[] positions = createInitialPositions(random, bl ? getNumberOfTeams(collection) : collection.size(), d, e, h, i);
        spreadPositions(vec2, (double)f, commandSourceStack.getLevel(), random, d, e, h, i, positions, bl);
        double j = setPlayerPositions(collection, commandSourceStack.getLevel(), positions, bl);
        commandSourceStack.sendSuccess(new TranslatableComponent("commands.spreadplayers.success." + (bl ? "teams" : "entities"), new Object[]{positions.length, vec2.x, vec2.y, String.format(Locale.ROOT, "%.2f", j)}), true);
        return positions.length;
    }

    private static int getNumberOfTeams(Collection<? extends Entity> collection) {
        Set<Team> set = Sets.newHashSet();
        Iterator var2 = collection.iterator();

        while(var2.hasNext()) {
            Entity entity = (Entity)var2.next();
            if (entity instanceof Player) {
                set.add(entity.getTeam());
            } else {
                set.add((Object)null);
            }
        }

        return set.size();
    }

    private static void spreadPositions(Vec2 vec2, double d, ServerLevel serverLevel, Random random, double e, double f, double g, double h, Position[] positions, boolean bl) throws CommandSyntaxException {
        boolean bl2 = true;
        double i = 3.4028234663852886E38;

        int j;
        for(j = 0; j < 10000 && bl2; ++j) {
            bl2 = false;
            i = 3.4028234663852886E38;

            int l;
            Position position4;
            for(int k = 0; k < positions.length; ++k) {
                Position position = positions[k];
                l = 0;
                position4 = new Position();

                for(int m = 0; m < positions.length; ++m) {
                    if (k != m) {
                        Position position3 = positions[m];
                        double n = position.dist(position3);
                        i = Math.min(n, i);
                        if (n < d) {
                            ++l;
                            position4.x = position4.x + (position3.x - position.x);
                            position4.z = position4.z + (position3.z - position.z);
                        }
                    }
                }

                if (l > 0) {
                    position4.x = position4.x / (double)l;
                    position4.z = position4.z / (double)l;
                    double o = (double)position4.getLength();
                    if (o > 0.0) {
                        position4.normalize();
                        position.moveAway(position4);
                    } else {
                        position.randomize(random, e, f, g, h);
                    }

                    bl2 = true;
                }

                if (position.clamp(e, f, g, h)) {
                    bl2 = true;
                }
            }

            if (!bl2) {
                Position[] var27 = positions;
                int var28 = positions.length;

                for(l = 0; l < var28; ++l) {
                    position4 = var27[l];
                    if (!position4.isSafe(serverLevel)) {
                        position4.randomize(random, e, f, g, h);
                        bl2 = true;
                    }
                }
            }
        }

        if (i == 3.4028234663852886E38) {
            i = 0.0;
        }

        if (j >= 10000) {
            if (bl) {
                throw ERROR_FAILED_TO_SPREAD_TEAMS.create(positions.length, vec2.x, vec2.y, String.format(Locale.ROOT, "%.2f", i));
            } else {
                throw ERROR_FAILED_TO_SPREAD_ENTITIES.create(positions.length, vec2.x, vec2.y, String.format(Locale.ROOT, "%.2f", i));
            }
        }
    }

    private static double setPlayerPositions(Collection<? extends Entity> collection, ServerLevel serverLevel, Position[] positions, boolean bl) {
        double d = 0.0;
        int i = 0;
        Map<Team, Position> map = Maps.newHashMap();

        double e;
        for(Iterator var8 = collection.iterator(); var8.hasNext(); d += e) {
            Entity entity = (Entity)var8.next();
            Position position2;
            if (bl) {
                Team team = entity instanceof Player ? entity.getTeam() : null;
                if (!map.containsKey(team)) {
                    map.put(team, positions[i++]);
                }

                position2 = (Position)map.get(team);
            } else {
                position2 = positions[i++];
            }

            entity.teleportToWithTicket((double)((float)Mth.floor(position2.x) + 0.5F), (double)position2.getSpawnY(serverLevel), (double)Mth.floor(position2.z) + 0.5);
            e = Double.MAX_VALUE;
            Position[] var13 = positions;
            int var14 = positions.length;

            for(int var15 = 0; var15 < var14; ++var15) {
                Position position3 = var13[var15];
                if (position2 != position3) {
                    double f = position2.dist(position3);
                    e = Math.min(f, e);
                }
            }
        }

        if (collection.size() < 2) {
            return 0.0;
        } else {
            d /= (double)collection.size();
            return d;
        }
    }

    private static Position[] createInitialPositions(Random random, int i, double d, double e, double f, double g) {
        Position[] positions = new Position[i];

        for(int j = 0; j < positions.length; ++j) {
            Position position = new Position();
            position.randomize(random, d, e, f, g);
            positions[j] = position;
        }

        return positions;
    }

    static class Position {
        private double x;
        private double z;

        double dist(Position position) {
            double d = this.x - position.x;
            double e = this.z - position.z;
            return Math.sqrt(d * d + e * e);
        }

        void normalize() {
            double d = (double)this.getLength();
            this.x /= d;
            this.z /= d;
        }

        float getLength() {
            return Mth.sqrt(this.x * this.x + this.z * this.z);
        }

        public void moveAway(Position position) {
            this.x -= position.x;
            this.z -= position.z;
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

        public int getSpawnY(BlockGetter blockGetter) {
            BlockPos blockPos = new BlockPos(this.x, 256.0, this.z);

            do {
                if (blockPos.getY() <= 0) {
                    return 257;
                }

                blockPos = blockPos.below();
            } while(blockGetter.getBlockState(blockPos).isAir());

            return blockPos.getY() + 1;
        }

        public boolean isSafe(BlockGetter blockGetter) {
            BlockPos blockPos = new BlockPos(this.x, 256.0, this.z);

            BlockState blockState;
            do {
                if (blockPos.getY() <= 0) {
                    return false;
                }

                blockPos = blockPos.below();
                blockState = blockGetter.getBlockState(blockPos);
            } while(blockState.isAir());

            Material material = blockState.getMaterial();
            return !material.isLiquid() && material != Material.FIRE;
        }

        public void randomize(Random random, double d, double e, double f, double g) {
            this.x = Mth.nextDouble(random, d, f);
            this.z = Mth.nextDouble(random, e, g);
        }
    }
}

