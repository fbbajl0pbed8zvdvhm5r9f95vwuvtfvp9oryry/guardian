package net.minecraft.server.commands;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.Dynamic4CommandExceptionType;
import java.util.Collection;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.Vec2Argument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.scores.Team;

public class SpreadPlayersCommand {
    private static final int MAX_ITERATION_COUNT = 10000;
    private static final Dynamic4CommandExceptionType ERROR_FAILED_TO_SPREAD_TEAMS = new Dynamic4CommandExceptionType((object, object2, object3, object4) -> {
        return Component.translatable("commands.spreadplayers.failed.teams", object, object2, object3, object4);
    });
    private static final Dynamic4CommandExceptionType ERROR_FAILED_TO_SPREAD_ENTITIES = new Dynamic4CommandExceptionType((object, object2, object3, object4) -> {
        return Component.translatable("commands.spreadplayers.failed.entities", object, object2, object3, object4);
    });
    private static final Dynamic2CommandExceptionType ERROR_INVALID_MAX_HEIGHT = new Dynamic2CommandExceptionType((object, object2) -> {
        return Component.translatable("commands.spreadplayers.failed.invalid.height", object, object2);
    });

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("spreadplayers").requires((commandSourceStack) -> {
            return commandSourceStack.hasPermission(2);
        })).then(Commands.argument("center", Vec2Argument.vec2()).then(Commands.argument("spreadDistance", FloatArgumentType.floatArg(0.0F)).then(((RequiredArgumentBuilder)Commands.argument("maxRange", FloatArgumentType.floatArg(1.0F)).then(Commands.argument("respectTeams", BoolArgumentType.bool()).then(Commands.argument("targets", EntityArgument.entities()).executes((commandContext) -> {
            return spreadPlayers((CommandSourceStack)commandContext.getSource(), Vec2Argument.getVec2(commandContext, "center"), FloatArgumentType.getFloat(commandContext, "spreadDistance"), FloatArgumentType.getFloat(commandContext, "maxRange"), ((CommandSourceStack)commandContext.getSource()).getLevel().getMaxBuildHeight(), BoolArgumentType.getBool(commandContext, "respectTeams"), EntityArgument.getEntities(commandContext, "targets"));
        })))).then(Commands.literal("under").then(Commands.argument("maxHeight", IntegerArgumentType.integer()).then(Commands.argument("respectTeams", BoolArgumentType.bool()).then(Commands.argument("targets", EntityArgument.entities()).executes((commandContext) -> {
            return spreadPlayers((CommandSourceStack)commandContext.getSource(), Vec2Argument.getVec2(commandContext, "center"), FloatArgumentType.getFloat(commandContext, "spreadDistance"), FloatArgumentType.getFloat(commandContext, "maxRange"), IntegerArgumentType.getInteger(commandContext, "maxHeight"), BoolArgumentType.getBool(commandContext, "respectTeams"), EntityArgument.getEntities(commandContext, "targets"));
        })))))))));
    }

    private static int spreadPlayers(CommandSourceStack commandSourceStack, Vec2 vec2, float f, float g, int i, boolean bl, Collection<? extends Entity> collection) throws CommandSyntaxException {
        ServerLevel serverLevel = commandSourceStack.getLevel();
        int j = serverLevel.getMinBuildHeight();
        if (i < j) {
            throw ERROR_INVALID_MAX_HEIGHT.create(i, j);
        } else {
            RandomSource randomSource = RandomSource.create();
            double d = (double)(vec2.x - g);
            double e = (double)(vec2.y - g);
            double h = (double)(vec2.x + g);
            double k = (double)(vec2.y + g);
            Position[] positions = createInitialPositions(randomSource, bl ? getNumberOfTeams(collection) : collection.size(), d, e, h, k);
            spreadPositions(vec2, (double)f, serverLevel, randomSource, d, e, h, k, i, positions, bl);
            double l = setPlayerPositions(collection, serverLevel, positions, i, bl);
            commandSourceStack.sendSuccess(Component.translatable("commands.spreadplayers.success." + (bl ? "teams" : "entities"), positions.length, vec2.x, vec2.y, String.format(Locale.ROOT, "%.2f", l)), true);
            return positions.length;
        }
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

    private static void spreadPositions(Vec2 vec2, double d, ServerLevel serverLevel, RandomSource randomSource, double e, double f, double g, double h, int i, Position[] positions, boolean bl) throws CommandSyntaxException {
        boolean bl2 = true;
        double j = 3.4028234663852886E38;

        int k;
        for(k = 0; k < 10000 && bl2; ++k) {
            bl2 = false;
            j = 3.4028234663852886E38;

            int m;
            Position position4;
            for(int l = 0; l < positions.length; ++l) {
                Position position = positions[l];
                m = 0;
                position4 = new Position();

                for(int n = 0; n < positions.length; ++n) {
                    if (l != n) {
                        Position position3 = positions[n];
                        double o = position.dist(position3);
                        j = Math.min(o, j);
                        if (o < d) {
                            ++m;
                            position4.x += position3.x - position.x;
                            position4.z += position3.z - position.z;
                        }
                    }
                }

                if (m > 0) {
                    position4.x /= (double)m;
                    position4.z /= (double)m;
                    double p = position4.getLength();
                    if (p > 0.0) {
                        position4.normalize();
                        position.moveAway(position4);
                    } else {
                        position.randomize(randomSource, e, f, g, h);
                    }

                    bl2 = true;
                }

                if (position.clamp(e, f, g, h)) {
                    bl2 = true;
                }
            }

            if (!bl2) {
                Position[] var28 = positions;
                int var29 = positions.length;

                for(m = 0; m < var29; ++m) {
                    position4 = var28[m];
                    if (!position4.isSafe(serverLevel, i)) {
                        position4.randomize(randomSource, e, f, g, h);
                        bl2 = true;
                    }
                }
            }
        }

        if (j == 3.4028234663852886E38) {
            j = 0.0;
        }

        if (k >= 10000) {
            if (bl) {
                throw ERROR_FAILED_TO_SPREAD_TEAMS.create(positions.length, vec2.x, vec2.y, String.format(Locale.ROOT, "%.2f", j));
            } else {
                throw ERROR_FAILED_TO_SPREAD_ENTITIES.create(positions.length, vec2.x, vec2.y, String.format(Locale.ROOT, "%.2f", j));
            }
        }
    }

    private static double setPlayerPositions(Collection<? extends Entity> collection, ServerLevel serverLevel, Position[] positions, int i, boolean bl) {
        double d = 0.0;
        int j = 0;
        Map<Team, Position> map = Maps.newHashMap();

        double e;
        for(Iterator var9 = collection.iterator(); var9.hasNext(); d += e) {
            Entity entity = (Entity)var9.next();
            Position position2;
            if (bl) {
                Team team = entity instanceof Player ? entity.getTeam() : null;
                if (!map.containsKey(team)) {
                    map.put(team, positions[j++]);
                }

                position2 = (Position)map.get(team);
            } else {
                position2 = positions[j++];
            }

            entity.teleportTo(serverLevel, (double)Mth.floor(position2.x) + 0.5, (double)position2.getSpawnY(serverLevel, i), (double)Mth.floor(position2.z) + 0.5, Set.of(), entity.getYRot(), entity.getXRot());
            e = Double.MAX_VALUE;
            Position[] var14 = positions;
            int var15 = positions.length;

            for(int var16 = 0; var16 < var15; ++var16) {
                Position position3 = var14[var16];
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

    private static Position[] createInitialPositions(RandomSource randomSource, int i, double d, double e, double f, double g) {
        Position[] positions = new Position[i];

        for(int j = 0; j < positions.length; ++j) {
            Position position = new Position();
            position.randomize(randomSource, d, e, f, g);
            positions[j] = position;
        }

        return positions;
    }

    private static class Position {
        double x;
        double z;

        Position() {
        }

        double dist(Position position) {
            double d = this.x - position.x;
            double e = this.z - position.z;
            return Math.sqrt(d * d + e * e);
        }

        void normalize() {
            double d = this.getLength();
            this.x /= d;
            this.z /= d;
        }

        double getLength() {
            return Math.sqrt(this.x * this.x + this.z * this.z);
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

        public int getSpawnY(BlockGetter blockGetter, int i) {
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos(this.x, (double)(i + 1), this.z);
            boolean bl = blockGetter.getBlockState(mutableBlockPos).isAir();
            mutableBlockPos.move(Direction.DOWN);

            boolean bl3;
            for(boolean bl2 = blockGetter.getBlockState(mutableBlockPos).isAir(); mutableBlockPos.getY() > blockGetter.getMinBuildHeight(); bl2 = bl3) {
                mutableBlockPos.move(Direction.DOWN);
                bl3 = blockGetter.getBlockState(mutableBlockPos).isAir();
                if (!bl3 && bl2 && bl) {
                    return mutableBlockPos.getY() + 1;
                }

                bl = bl2;
            }

            return i + 1;
        }

        public boolean isSafe(BlockGetter blockGetter, int i) {
            BlockPos blockPos = BlockPos.containing(this.x, (double)(this.getSpawnY(blockGetter, i) - 1), this.z);
            BlockState blockState = blockGetter.getBlockState(blockPos);
            Material material = blockState.getMaterial();
            return blockPos.getY() < i && !blockState.liquid() && !blockState.is(BlockTags.FIRE);
        }

        public void randomize(RandomSource randomSource, double d, double e, double f, double g) {
            this.x = Mth.nextDouble(randomSource, d, f);
            this.z = Mth.nextDouble(randomSource, e, g);
        }
    }
}

