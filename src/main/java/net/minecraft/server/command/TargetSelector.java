package net.minecraft.server.command;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.common.base.Splitter;
import com.google.common.collect.ComparisonChain;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.Formatting;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;

public class TargetSelector {
    private static final Pattern TARGET_SELECTOR_PATTERN = Pattern.compile("^@([pares])(?:\\[([^ ]*)\\])?$");
    private static final Splitter ARG_SPLITTER = Splitter.on(',').omitEmptyStrings();
    private static final Splitter ARG_VALUE_SPLITTER = Splitter.on('=').limit(2);
    private static final Set<String> ARGS = Sets.newHashSet();
    private static final String MAX_DISTANCE = register("r");
    private static final String MIN_DISTANCE = register("rm");
    private static final String MAX_LEVEL = register("l");
    private static final String MIN_LEVEL = register("lm");
    private static final String X = register("x");
    private static final String Y = register("y");
    private static final String Z = register("z");
    private static final String DX = register("dx");
    private static final String DY = register("dy");
    private static final String DZ = register("dz");
    private static final String MAX_PITCH = register("rx");
    private static final String MIN_PITCH = register("rxm");
    private static final String MAX_YAW = register("ry");
    private static final String MIN_YAW = register("rym");
    private static final String COUNT = register("c");
    private static final String GAME_MODE = register("m");
    private static final String TEAM = register("team");
    private static final String NAME = register("name");
    private static final String TYPE = register("type");
    private static final String NBT = register("tag");
    private static final Predicate<String> IS_ARG = new Predicate<String>() {
        public boolean apply(@Nullable String string) {
            return string != null && (TargetSelector.ARGS.contains(string) || string.length() > "score_".length() && string.startsWith("score_"));
        }
    };
    private static final Set<String> POS_ARGS = Sets.newHashSet(X, Y, Z, DX, DY, DZ, MIN_DISTANCE, MAX_DISTANCE);

    private static String register(String string) {
        ARGS.add(string);
        return string;
    }

    @Nullable
    public static ServerPlayerEntity selectFirstPlayer(CommandSource commandSource, String string) throws CommandException {
        return selectFirst(commandSource, string, ServerPlayerEntity.class);
    }

    public static List<ServerPlayerEntity> selectPlayers(CommandSource commandSource, String string) throws CommandException {
        return select(commandSource, string, ServerPlayerEntity.class);
    }

    @Nullable
    public static <T extends Entity> T selectFirst(CommandSource commandSource, String string, Class<? extends T> class_) throws CommandException {
        List<T> list = select(commandSource, string, class_);
        return list.size() == 1 ? list.get(0) : null;
    }

    @Nullable
    public static Text getSelectionAsText(CommandSource commandSource, String string) throws CommandException {
        List<Entity> list = select(commandSource, string, Entity.class);
        if (list.isEmpty()) {
            return null;
        }

        List<Text> list2 = Lists.newArrayList();

        for (Entity entity : list) {
            list2.add(entity.getDisplayName());
        }

        return AbstractCommand.listText(list2);
    }

    public static <T extends Entity> List<T> select(CommandSource commandSource, String string, Class<? extends T> class_) throws CommandException {
        Matcher matcher = TARGET_SELECTOR_PATTERN.matcher(string);
        if (matcher.matches() && commandSource.canUseCommand(1, "@")) {
            Map<String, String> map = parseArgs(matcher.group(2));
            if (!hasTypeArg(commandSource, map)) {
                return Collections.emptyList();
            }

            String string2 = matcher.group(1);
            BlockPos blockPos = parsePos(map, commandSource.getCommandSourceBlockPos());
            Vec3d vec3d = parsePos(map, commandSource.getCommandSourcePos());
            List<World> list = getWorlds(commandSource, map);
            List<T> list2 = Lists.newArrayList();

            for (World world : list) {
                if (world != null) {
                    List<Predicate<Entity>> list3 = Lists.newArrayList();
                    list3.addAll(getTypePredicates(map, string2));
                    list3.addAll(getXpPredicates(map));
                    list3.addAll(getGameModePredicates(map));
                    list3.addAll(getTeamPredicates(map));
                    list3.addAll(getScoreboardPredicates(commandSource, map));
                    list3.addAll(getNamePredicates(map));
                    list3.addAll(getNbtPredicates(map));
                    list3.addAll(getDistancePredicates(map, vec3d));
                    list3.addAll(getRotationPredicates(map));
                    if ("s".equalsIgnoreCase(string2)) {
                        Entity entity = commandSource.asEntity();
                        if (entity != null && class_.isAssignableFrom(entity.getClass())) {
                            if (map.containsKey(DX) || map.containsKey(DY) || map.containsKey(DZ)) {
                                int i = parseInt(map, DX, 0);
                                int j = parseInt(map, DY, 0);
                                int k = parseInt(map, DZ, 0);
                                Box box = getBox(blockPos, i, j, k);
                                if (!box.intersects(entity.getShape())) {
                                    return Collections.emptyList();
                                }
                            }

                            for (Predicate<Entity> predicate : list3) {
                                if (!predicate.apply(entity)) {
                                    return Collections.emptyList();
                                }
                            }

                            return Lists.newArrayList((T[])(new Entity[]{entity}));
                        }

                        return Collections.emptyList();
                    }

                    list2.addAll(select(map, class_, list3, string2, world, blockPos));
                }
            }

            return filterSelection(list2, map, commandSource, class_, string2, vec3d);
        } else {
            return Collections.emptyList();
        }
    }

    private static List<World> getWorlds(CommandSource commandSource, Map<String, String> map) {
        List<World> list = Lists.newArrayList();
        if (hasPosArg(map)) {
            list.add(commandSource.getCommandSourceWorld());
        } else {
            Collections.addAll(list, commandSource.getServer().worlds);
        }

        return list;
    }

    private static <T extends Entity> boolean hasTypeArg(CommandSource commandSource, Map<String, String> map) {
        String string = getArg(map, TYPE);
        if (string == null) {
            return true;
        }

        Identifier identifier = new Identifier(string.startsWith("!") ? string.substring(1) : string);
        if (Entities.exists(identifier)) {
            return true;
        }

        TranslatableText translatableText = new TranslatableText("commands.generic.entity.invalidType", identifier);
        translatableText.getStyle().setColor(Formatting.RED);
        commandSource.sendMessage(translatableText);
        return false;
    }

    private static List<Predicate<Entity>> getTypePredicates(Map<String, String> map, String string) {
        String string2 = getArg(map, TYPE);
        if (string2 == null || !string.equals("e") && !string.equals("r") && !string.equals("s")) {
            return !string.equals("e") && !string.equals("s") ? Collections.singletonList(new Predicate<Entity>() {
                public boolean apply(@Nullable Entity entity) {
                    return entity instanceof PlayerEntity;
                }
            }) : Collections.emptyList();
        }

        final boolean bl = string2.startsWith("!");
        final Identifier identifier = new Identifier(bl ? string2.substring(1) : string2);
        return Collections.singletonList(new Predicate<Entity>() {
            public boolean apply(@Nullable Entity entity) {
                return Entities.is(entity, identifier) != bl;
            }
        });
    }

    private static List<Predicate<Entity>> getXpPredicates(Map<String, String> map) {
        List<Predicate<Entity>> list = Lists.newArrayList();
        final int i = parseInt(map, MIN_LEVEL, -1);
        final int j = parseInt(map, MAX_LEVEL, -1);
        if (i > -1 || j > -1) {
            list.add(new Predicate<Entity>() {
                public boolean apply(@Nullable Entity entity) {
                    if (!(entity instanceof ServerPlayerEntity)) {
                        return false;
                    }

                    ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity)entity;
                    return (i <= -1 || serverPlayerEntity.xpLevel >= i) && (j <= -1 || serverPlayerEntity.xpLevel <= j);
                }
            });
        }

        return list;
    }

    private static List<Predicate<Entity>> getGameModePredicates(Map<String, String> map) {
        List<Predicate<Entity>> list = Lists.newArrayList();
        String string = getArg(map, GAME_MODE);
        if (string == null) {
            return list;
        }

        final boolean bl = string.startsWith("!");
        if (bl) {
            string = string.substring(1);
        }

        GameMode gameMode;
        try {
            int i = Integer.parseInt(string);
            gameMode = GameMode.byIdOrDefault(i, GameMode.NOT_SET);
        } catch (Throwable throwable) {
            gameMode = GameMode.byKeyOrDefault(string, GameMode.NOT_SET);
        }

        final GameMode gameMode3 = gameMode;
        list.add(new Predicate<Entity>() {
            public boolean apply(@Nullable Entity entity) {
                if (!(entity instanceof ServerPlayerEntity)) {
                    return false;
                }

                ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity)entity;
                GameMode gameModex = serverPlayerEntity.interactionManager.getGameMode();
                return bl ? gameModex != gameMode3 : gameModex == gameMode3;
            }
        });
        return list;
    }

    private static List<Predicate<Entity>> getTeamPredicates(Map<String, String> map) {
        List<Predicate<Entity>> list = Lists.newArrayList();
        String string = getArg(map, TEAM);
        final boolean bl = string != null && string.startsWith("!");
        if (bl) {
            string = string.substring(1);
        }

        final String string2 = string;
        if (string != null) {
            list.add(new Predicate<Entity>() {
                public boolean apply(@Nullable Entity entity) {
                    if (!(entity instanceof LivingEntity)) {
                        return false;
                    }

                    LivingEntity livingEntity = (LivingEntity)entity;
                    AbstractTeam abstractTeam = livingEntity.getTeam();
                    String stringx = abstractTeam == null ? "" : abstractTeam.getName();
                    return stringx.equals(string2) != bl;
                }
            });
        }

        return list;
    }

    private static List<Predicate<Entity>> getScoreboardPredicates(final CommandSource commandSource, Map<String, String> map) {
        final Map<String, Integer> map2 = parseScoreboardScores(map);
        return map2.isEmpty() ? Collections.emptyList() : Lists.newArrayList(new Predicate<Entity>() {
            public boolean apply(@Nullable Entity entity) {
                if (entity == null) {
                    return false;
                }

                Scoreboard scoreboard = commandSource.getServer().getWorld(0).getScoreboard();

                for (Entry<String, Integer> entry : map2.entrySet()) {
                    String string = entry.getKey();
                    boolean bl = false;
                    if (string.endsWith("_min") && string.length() > 4) {
                        bl = true;
                        string = string.substring(0, string.length() - 4);
                    }

                    ScoreboardObjective scoreboardObjective = scoreboard.getObjective(string);
                    if (scoreboardObjective == null) {
                        return false;
                    }

                    String string2 = entity instanceof ServerPlayerEntity ? entity.getName() : entity.getUuidString();
                    if (!scoreboard.hasScore(string2, scoreboardObjective)) {
                        return false;
                    }

                    ScoreboardScore scoreboardScore = scoreboard.getScore(string2, scoreboardObjective);
                    int i = scoreboardScore.get();
                    if (i < entry.getValue() && bl) {
                        return false;
                    }

                    if (i > entry.getValue() && !bl) {
                        return false;
                    }
                }

                return true;
            }
        });
    }

    private static List<Predicate<Entity>> getNamePredicates(Map<String, String> map) {
        List<Predicate<Entity>> list = Lists.newArrayList();
        String string = getArg(map, NAME);
        final boolean bl = string != null && string.startsWith("!");
        if (bl) {
            string = string.substring(1);
        }

        final String string2 = string;
        if (string != null) {
            list.add(new Predicate<Entity>() {
                public boolean apply(@Nullable Entity entity) {
                    return entity != null && entity.getName().equals(string2) != bl;
                }
            });
        }

        return list;
    }

    private static List<Predicate<Entity>> getNbtPredicates(Map<String, String> map) {
        List<Predicate<Entity>> list = Lists.newArrayList();
        String string = getArg(map, NBT);
        final boolean bl = string != null && string.startsWith("!");
        if (bl) {
            string = string.substring(1);
        }

        if (string != null) {
            final String string2 = string;
            list.add(new Predicate<Entity>() {
                public boolean apply(@Nullable Entity entity) {
                    if (entity == null) {
                        return false;
                    } else {
                        return "".equals(string2) ? entity.getCommandTags().isEmpty() != bl : entity.getCommandTags().contains(string2) != bl;
                    }
                }
            });
        }

        return list;
    }

    private static List<Predicate<Entity>> getDistancePredicates(Map<String, String> map, final Vec3d vec3d) {
        double d = parseInt(map, MIN_DISTANCE, -1);
        double e = parseInt(map, MAX_DISTANCE, -1);
        final boolean bl = d < -0.5;
        final boolean bl2 = e < -0.5;
        if (bl && bl2) {
            return Collections.emptyList();
        }

        double f = Math.max(d, 1.0E-4);
        final double g = f * f;
        double h = Math.max(e, 1.0E-4);
        final double i = h * h;
        return Lists.newArrayList(new Predicate<Entity>() {
            public boolean apply(@Nullable Entity entity) {
                if (entity == null) {
                    return false;
                }

                double dx = vec3d.squaredDistanceTo(entity.x, entity.y, entity.z);
                return (bl || dx >= g) && (bl2 || dx <= i);
            }
        });
    }

    private static List<Predicate<Entity>> getRotationPredicates(Map<String, String> map) {
        List<Predicate<Entity>> list = Lists.newArrayList();
        if (map.containsKey(MIN_YAW) || map.containsKey(MAX_YAW)) {
            final int i = MathHelper.wrapDegrees(parseInt(map, MIN_YAW, 0));
            final int j = MathHelper.wrapDegrees(parseInt(map, MAX_YAW, 359));
            list.add(new Predicate<Entity>() {
                public boolean apply(@Nullable Entity entity) {
                    if (entity == null) {
                        return false;
                    }

                    int ix = MathHelper.wrapDegrees(MathHelper.floor(entity.yaw));
                    return i > j ? ix >= i || ix <= j : ix >= i && ix <= j;
                }
            });
        }

        if (map.containsKey(MIN_PITCH) || map.containsKey(MAX_PITCH)) {
            final int k = MathHelper.wrapDegrees(parseInt(map, MIN_PITCH, 0));
            final int l = MathHelper.wrapDegrees(parseInt(map, MAX_PITCH, 359));
            list.add(new Predicate<Entity>() {
                public boolean apply(@Nullable Entity entity) {
                    if (entity == null) {
                        return false;
                    }

                    int i = MathHelper.wrapDegrees(MathHelper.floor(entity.pitch));
                    return k > l ? i >= k || i <= l : i >= k && i <= l;
                }
            });
        }

        return list;
    }

    private static <T extends Entity> List<T> select(
        Map<String, String> map, Class<? extends T> class_, List<Predicate<Entity>> list, String string, World world, BlockPos blockPos
    ) {
        List<T> list2 = Lists.newArrayList();
        String string2 = getArg(map, TYPE);
        string2 = string2 != null && string2.startsWith("!") ? string2.substring(1) : string2;
        boolean bl = !string.equals("e");
        boolean bl2 = string.equals("r") && string2 != null;
        int i = parseInt(map, DX, 0);
        int j = parseInt(map, DY, 0);
        int k = parseInt(map, DZ, 0);
        int l = parseInt(map, MAX_DISTANCE, -1);
        Predicate<Entity> predicate = Predicates.and(list);
        Predicate<Entity> predicate2 = Predicates.and(EntityFilter.ALIVE, predicate);
        if (map.containsKey(DX) || map.containsKey(DY) || map.containsKey(DZ)) {
            final Box box = getBox(blockPos, i, j, k);
            if (bl && !bl2) {
                Predicate<Entity> predicate3 = new Predicate<Entity>() {
                    public boolean apply(@Nullable Entity entity) {
                        return entity != null && box.intersects(entity.getShape());
                    }
                };
                list2.addAll(world.getPlayers(class_, Predicates.and(predicate2, predicate3)));
            } else {
                list2.addAll(world.getEntitiesOfType(class_, box, predicate2));
            }
        } else if (l >= 0) {
            Box box2 = new Box(
                blockPos.getX() - l, blockPos.getY() - l, blockPos.getZ() - l, blockPos.getX() + l + 1, blockPos.getY() + l + 1, blockPos.getZ() + l + 1
            );
            if (bl && !bl2) {
                list2.addAll(world.getPlayers(class_, predicate2));
            } else {
                list2.addAll(world.getEntitiesOfType(class_, box2, predicate2));
            }
        } else if (string.equals("a")) {
            list2.addAll(world.getPlayers(class_, predicate));
        } else if (!string.equals("p") && (!string.equals("r") || bl2)) {
            list2.addAll(world.getEntities(class_, predicate2));
        } else {
            list2.addAll(world.getPlayers(class_, predicate2));
        }

        return list2;
    }

    private static <T extends Entity> List<T> filterSelection(
        List<T> list, Map<String, String> map, CommandSource commandSource, Class<? extends T> class_, String string, final Vec3d vec3d
    ) {
        int i = parseInt(map, COUNT, !string.equals("a") && !string.equals("e") ? 1 : 0);
        if (string.equals("p") || string.equals("a") || string.equals("e")) {
            Collections.sort(
                list,
                new Comparator<Entity>() {
                    public int compare(Entity entity, Entity entity2) {
                        return ComparisonChain.start()
                            .compare(entity.squaredDistanceTo(vec3d.x, vec3d.y, vec3d.z), entity2.squaredDistanceTo(vec3d.x, vec3d.y, vec3d.z))
                            .result();
                    }
                }
            );
        } else if (string.equals("r")) {
            Collections.shuffle(list);
        }

        Entity entity = commandSource.asEntity();
        if (entity != null && class_.isAssignableFrom(entity.getClass()) && i == 1 && list.contains(entity) && !"r".equals(string)) {
            list = Lists.newArrayList((T[])(new Entity[]{entity}));
        }

        if (i != 0) {
            if (i < 0) {
                Collections.reverse(list);
            }

            list = list.subList(0, Math.min(Math.abs(i), list.size()));
        }

        return list;
    }

    private static Box getBox(BlockPos blockPos, int i, int j, int k) {
        boolean bl = i < 0;
        boolean bl2 = j < 0;
        boolean bl3 = k < 0;
        int l = blockPos.getX() + (bl ? i : 0);
        int m = blockPos.getY() + (bl2 ? j : 0);
        int n = blockPos.getZ() + (bl3 ? k : 0);
        int o = blockPos.getX() + (bl ? 0 : i) + 1;
        int p = blockPos.getY() + (bl2 ? 0 : j) + 1;
        int q = blockPos.getZ() + (bl3 ? 0 : k) + 1;
        return new Box(l, m, n, o, p, q);
    }

    private static BlockPos parsePos(Map<String, String> map, BlockPos blockPos) {
        return new BlockPos(parseInt(map, X, blockPos.getX()), parseInt(map, Y, blockPos.getY()), parseInt(map, Z, blockPos.getZ()));
    }

    private static Vec3d parsePos(Map<String, String> map, Vec3d vec3d) {
        return new Vec3d(parseDouble(map, X, vec3d.x, true), parseDouble(map, Y, vec3d.y, false), parseDouble(map, Z, vec3d.z, true));
    }

    private static double parseDouble(Map<String, String> map, String string, double d, boolean bl) {
        return map.containsKey(string) ? MathHelper.parseInt(map.get(string), MathHelper.floor(d)) + (bl ? 0.5 : 0.0) : d;
    }

    private static boolean hasPosArg(Map<String, String> map) {
        for (String string : POS_ARGS) {
            if (map.containsKey(string)) {
                return true;
            }
        }

        return false;
    }

    private static int parseInt(Map<String, String> map, String string, int i) {
        return map.containsKey(string) ? MathHelper.parseInt(map.get(string), i) : i;
    }

    @Nullable
    private static String getArg(Map<String, String> map, String string) {
        return map.get(string);
    }

    public static Map<String, Integer> parseScoreboardScores(Map<String, String> map) {
        Map<String, Integer> map2 = Maps.newHashMap();

        for (String string : map.keySet()) {
            if (string.startsWith("score_") && string.length() > "score_".length()) {
                map2.put(string.substring("score_".length()), MathHelper.parseInt(map.get(string), 1));
            }
        }

        return map2;
    }

    public static boolean matchesMultiple(String string) throws CommandException {
        Matcher matcher = TARGET_SELECTOR_PATTERN.matcher(string);
        if (!matcher.matches()) {
            return false;
        }

        Map<String, String> map = parseArgs(matcher.group(2));
        String string2 = matcher.group(1);
        int i = !"a".equals(string2) && !"e".equals(string2) ? 1 : 0;
        return parseInt(map, COUNT, i) != 1;
    }

    public static boolean isValid(String string) {
        return TARGET_SELECTOR_PATTERN.matcher(string).matches();
    }

    private static Map<String, String> parseArgs(@Nullable String string) throws CommandException {
        Map<String, String> map = Maps.newHashMap();
        if (string == null) {
            return map;
        }

        for (String string2 : ARG_SPLITTER.split(string)) {
            Iterator<String> iterator = ARG_VALUE_SPLITTER.split(string2).iterator();
            String string3 = iterator.next();
            if (!IS_ARG.apply(string3)) {
                throw new CommandException("commands.generic.selector_argument", string2);
            }

            map.put(string3, iterator.hasNext() ? iterator.next() : "");
        }

        return map;
    }
}

