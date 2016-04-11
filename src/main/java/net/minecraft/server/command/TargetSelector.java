package net.minecraft.server.command;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.common.collect.ComparisonChain;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.Collections;
import java.util.Comparator;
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
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.Formatting;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;

public class TargetSelector {
    private static final Pattern TARGET_SELECTOR_PATTERN = Pattern.compile("^@([pare])(?:\\[([\\w=,!-]*)\\])?$");
    private static final Pattern VALUE_PATTERN = Pattern.compile("\\G([-!]?[\\w-]*)(?:$|,)");
    private static final Pattern ARG_PATTERN = Pattern.compile("\\G(\\w+)=([-!]?[\\w-]*)(?:$|,)");
    private static final Set<String> POS_ARGS = Sets.newHashSet("x", "y", "z", "dx", "dy", "dz", "rm", "r");

    @Nullable
    public static ServerPlayerEntity selectFirstPlayer(CommandSource commandSource, String string) {
        return selectFirst(commandSource, string, ServerPlayerEntity.class);
    }

    @Nullable
    public static <T extends Entity> T selectFirst(CommandSource commandSource, String string, Class<? extends T> class_) {
        List<T> list = select(commandSource, string, class_);
        return list.size() == 1 ? list.get(0) : null;
    }

    @Nullable
    public static Text getSelectionAsText(CommandSource commandSource, String string) {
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

    public static <T extends Entity> List<T> select(CommandSource commandSource, String string, Class<? extends T> class_) {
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
        String string = getArg(map, "type");
        string = string != null && string.startsWith("!") ? string.substring(1) : string;
        if (string != null && !Entities.isKey(string)) {
            TranslatableText translatableText = new TranslatableText("commands.generic.entity.invalidType", string);
            translatableText.getStyle().setColor(Formatting.RED);
            commandSource.sendMessage(translatableText);
            return false;
        } else {
            return true;
        }
    }

    private static List<Predicate<Entity>> getTypePredicates(Map<String, String> map, String string) {
        List<Predicate<Entity>> list = Lists.newArrayList();
        String string2 = getArg(map, "type");
        final boolean bl = string2 != null && string2.startsWith("!");
        if (bl) {
            string2 = string2.substring(1);
        }

        final String string3 = string2;
        boolean bl2 = !string.equals("e");
        boolean bl3 = string.equals("r") && string2 != null;
        if ((string2 == null || !string.equals("e")) && !bl3) {
            if (bl2) {
                list.add(new Predicate<Entity>() {
                    public boolean apply(@Nullable Entity entity) {
                        return entity instanceof PlayerEntity;
                    }
                });
            }
        } else {
            list.add(new Predicate<Entity>() {
                public boolean apply(@Nullable Entity entity) {
                    return Entities.is(entity, string3) != bl;
                }
            });
        }

        return list;
    }

    private static List<Predicate<Entity>> getXpPredicates(Map<String, String> map) {
        List<Predicate<Entity>> list = Lists.newArrayList();
        final int i = parseInt(map, "lm", -1);
        final int j = parseInt(map, "l", -1);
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
        String string = getArg(map, "m");
        if (string == null) {
            return list;
        }

        final boolean bl = string.startsWith("!");
        if (bl) {
            string = string.substring(1);
        }

        WorldSettings.GameMode gameMode;
        try {
            int i = Integer.parseInt(string);
            gameMode = WorldSettings.GameMode.byIdOrDefault(i, WorldSettings.GameMode.NOT_SET);
        } catch (Throwable throwable) {
            gameMode = WorldSettings.GameMode.byKeyOrDefault(string, WorldSettings.GameMode.NOT_SET);
        }

        final WorldSettings.GameMode gameMode2 = gameMode;
        list.add(new Predicate<Entity>() {
            public boolean apply(@Nullable Entity entity) {
                if (!(entity instanceof ServerPlayerEntity)) {
                    return false;
                }

                ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity)entity;
                WorldSettings.GameMode gameModex = serverPlayerEntity.interactionManager.getGameMode();
                return bl ? gameModex != gameMode2 : gameModex == gameMode2;
            }
        });
        return list;
    }

    private static List<Predicate<Entity>> getTeamPredicates(Map<String, String> map) {
        List<Predicate<Entity>> list = Lists.newArrayList();
        String string = getArg(map, "team");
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

                    String string2 = entity instanceof ServerPlayerEntity ? entity.getName() : entity.getUuid().toString();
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
        String string = getArg(map, "name");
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
        String string = getArg(map, "tag");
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
        double d = parseInt(map, "rm", -1);
        double e = parseInt(map, "r", -1);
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
        if (map.containsKey("rym") || map.containsKey("ry")) {
            final int i = MathHelper.wrapDegrees(parseInt(map, "rym", 0));
            final int j = MathHelper.wrapDegrees(parseInt(map, "ry", 359));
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

        if (map.containsKey("rxm") || map.containsKey("rx")) {
            final int k = MathHelper.wrapDegrees(parseInt(map, "rxm", 0));
            final int l = MathHelper.wrapDegrees(parseInt(map, "rx", 359));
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
        String string2 = getArg(map, "type");
        string2 = string2 != null && string2.startsWith("!") ? string2.substring(1) : string2;
        boolean bl = !string.equals("e");
        boolean bl2 = string.equals("r") && string2 != null;
        int i = parseInt(map, "dx", 0);
        int j = parseInt(map, "dy", 0);
        int k = parseInt(map, "dz", 0);
        int l = parseInt(map, "r", -1);
        Predicate<Entity> predicate = Predicates.and(list);
        Predicate<Entity> predicate2 = Predicates.and(EntityFilter.ALIVE, predicate);
        int m = world.players.size();
        int n = world.entities.size();
        boolean bl3 = m < n / 16;
        if (map.containsKey("dx") || map.containsKey("dy") || map.containsKey("dz")) {
            final Box box = getBox(blockPos, i, j, k);
            if (bl && bl3 && !bl2) {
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
            if (bl && bl3 && !bl2) {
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
        int i = parseInt(map, "c", !string.equals("a") && !string.equals("e") ? 1 : 0);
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
        return new BlockPos(parseInt(map, "x", blockPos.getX()), parseInt(map, "y", blockPos.getY()), parseInt(map, "z", blockPos.getZ()));
    }

    private static Vec3d parsePos(Map<String, String> map, Vec3d vec3d) {
        return new Vec3d(parseDouble(map, "x", vec3d.x, true), parseDouble(map, "y", vec3d.y, false), parseDouble(map, "z", vec3d.z, true));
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

    public static boolean matchesMultiple(String string) {
        Matcher matcher = TARGET_SELECTOR_PATTERN.matcher(string);
        if (!matcher.matches()) {
            return false;
        }

        Map<String, String> map = parseArgs(matcher.group(2));
        String string2 = matcher.group(1);
        int i = !"a".equals(string2) && !"e".equals(string2) ? 1 : 0;
        return parseInt(map, "c", i) != 1;
    }

    public static boolean isValid(String string) {
        return TARGET_SELECTOR_PATTERN.matcher(string).matches();
    }

    private static Map<String, String> parseArgs(@Nullable String string) {
        Map<String, String> map = Maps.newHashMap();
        if (string == null) {
            return map;
        }

        int i = 0;
        int j = -1;

        for (Matcher matcher = VALUE_PATTERN.matcher(string); matcher.find(); j = matcher.end()) {
            String string2 = null;
            switch (i++) {
                case 0:
                    string2 = "x";
                    break;
                case 1:
                    string2 = "y";
                    break;
                case 2:
                    string2 = "z";
                    break;
                case 3:
                    string2 = "r";
            }

            if (string2 != null && !matcher.group(1).isEmpty()) {
                map.put(string2, matcher.group(1));
            }
        }

        if (j < string.length()) {
            Matcher matcher2 = ARG_PATTERN.matcher(j == -1 ? string : string.substring(j));

            while (matcher2.find()) {
                map.put(matcher2.group(1), matcher2.group(2));
            }
        }

        return map;
    }
}

