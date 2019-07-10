package net.minecraft.unmapped;

import java.nio.file.Path;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.gen.WorldGeneratorType;

public class C_7217989 extends C_9624354<C_7217989> {
    public final boolean f_7857009 = this.m_7192667("online-mode", true);
    public final boolean f_3438127 = this.m_7192667("prevent-proxy-connections", false);
    public final String f_5576790 = this.m_2266172("server-ip", "");
    public final boolean f_2709014 = this.m_7192667("spawn-animals", true);
    public final boolean f_1502920 = this.m_7192667("spawn-npcs", true);
    public final boolean f_5781204 = this.m_7192667("pvp", true);
    public final boolean f_0512351 = this.m_7192667("allow-flight", false);
    public final String f_7413122 = this.m_2266172("resource-pack", "");
    public final String f_7713064 = this.m_2266172("motd", "A Minecraft Server");
    public final boolean f_9329588 = this.m_7192667("force-gamemode", false);
    public final boolean f_3657132 = this.m_7192667("enforce-whitelist", false);
    public final boolean f_7216400 = this.m_7192667("generate-structures", true);
    public final Difficulty f_2431137 = this.m_6428016("difficulty", m_5639688(Difficulty::byId, Difficulty::m_8277209), Difficulty::getKey, Difficulty.EASY);
    public final GameMode f_0834337 = this.m_6428016("gamemode", m_5639688(GameMode::byId, GameMode::byKey), GameMode::getKey, GameMode.SURVIVAL);
    public final String f_0140319 = this.m_2266172("level-name", "world");
    public final String f_1404981 = this.m_2266172("level-seed", "");
    public final WorldGeneratorType f_0231995 = this.m_6428016("level-type", WorldGeneratorType::byKey, WorldGeneratorType::getKey, WorldGeneratorType.DEFAULT);
    public final String f_6585886 = this.m_2266172("generator-settings", "");
    public final int f_4623113 = this.m_3532266("server-port", 25565);
    public final int f_8852294 = this.m_9683444("max-build-height", integer -> MathHelper.clamp((integer + 8) / 16 * 16, 64, 256), 256);
    public final Boolean f_2582513 = this.m_8956322("announce-player-achievements");
    public final boolean f_7264373 = this.m_7192667("enable-query", false);
    public final int f_9117033 = this.m_3532266("query.port", 25565);
    public final boolean f_4511096 = this.m_7192667("enable-rcon", false);
    public final int f_2775230 = this.m_3532266("rcon.port", 25575);
    public final String f_7722824 = this.m_2266172("rcon.password", "");
    public final String f_6974953 = this.m_8843055("resource-pack-hash");
    public final String f_3483270 = this.m_2266172("resource-pack-sha1", "");
    public final boolean f_6928532 = this.m_7192667("hardcore", false);
    public final boolean f_2925962 = this.m_7192667("allow-nether", true);
    public final boolean f_2659193 = this.m_7192667("spawn-monsters", true);
    public final boolean f_2873623;
    public final boolean f_4248181;
    public final boolean f_3987028;
    public final int f_1068398;
    public final int f_2700040;
    public final int f_3508222;
    public final long f_9488544;
    public final int f_9445835;
    public final int f_8002583;
    public final int f_3621517;
    public final boolean f_0995523;
    public final boolean f_1480326;
    public final int f_0337427;
    public final C_9624354<C_7217989>.C_4021190<Integer> f_7568242;
    public final C_9624354<C_7217989>.C_4021190<Boolean> f_8826001;

    public C_7217989(Properties properties) {
        super(properties);
        if (this.m_7192667("snooper-enabled", true)) {
        }

        this.f_2873623 = false;
        this.f_4248181 = this.m_7192667("use-native-transport", true);
        this.f_3987028 = this.m_7192667("enable-command-block", false);
        this.f_1068398 = this.m_3532266("spawn-protection", 16);
        this.f_2700040 = this.m_3532266("op-permission-level", 4);
        this.f_3508222 = this.m_3532266("function-permission-level", 2);
        this.f_9488544 = this.m_5343429("max-tick-time", TimeUnit.MINUTES.toMillis(1L));
        this.f_9445835 = this.m_3532266("view-distance", 10);
        this.f_8002583 = this.m_3532266("max-players", 20);
        this.f_3621517 = this.m_3532266("network-compression-threshold", 256);
        this.f_0995523 = this.m_7192667("broadcast-rcon-to-ops", true);
        this.f_1480326 = this.m_7192667("broadcast-console-to-ops", true);
        this.f_0337427 = this.m_9683444("max-world-size", integer -> MathHelper.clamp(integer, 1, 29999984), 29999984);
        this.f_7568242 = this.m_6255839("player-idle-timeout", 0);
        this.f_8826001 = this.m_2788375("white-list", false);
    }

    public static C_7217989 m_6573464(Path path) {
        return new C_7217989(m_0416690(path));
    }

    protected C_7217989 m_7397506(Properties properties) {
        return new C_7217989(properties);
    }
}

