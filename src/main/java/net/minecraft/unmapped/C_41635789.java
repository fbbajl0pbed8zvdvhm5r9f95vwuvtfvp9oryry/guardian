package net.minecraft.unmapped;

import java.nio.file.Path;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.gen.WorldGeneratorType;

public class C_41635789 extends C_64770101<C_41635789> {
    public final boolean f_53930961 = this.m_82553917("online-mode", true);
    public final boolean f_56650703 = this.m_82553917("prevent-proxy-connections", false);
    public final String f_26074420 = this.m_66899950("server-ip", "");
    public final boolean f_86376858 = this.m_82553917("spawn-animals", true);
    public final boolean f_91002266 = this.m_82553917("spawn-npcs", true);
    public final boolean f_51020374 = this.m_82553917("pvp", true);
    public final boolean f_53682610 = this.m_82553917("allow-flight", false);
    public final String f_13358273 = this.m_66899950("resource-pack", "");
    public final String f_74004995 = this.m_66899950("motd", "A Minecraft Server");
    public final boolean f_73633319 = this.m_82553917("force-gamemode", false);
    public final boolean f_04285361 = this.m_82553917("enforce-whitelist", false);
    public final boolean f_85289352 = this.m_82553917("generate-structures", true);
    public final Difficulty f_01573625 = this.m_05285247(
        "difficulty", m_30175281(Difficulty::byId, Difficulty::m_74944145), Difficulty::getKey, Difficulty.EASY
    );
    public final GameMode f_71996969 = this.m_05285247("gamemode", m_30175281(GameMode::byId, GameMode::byKey), GameMode::getKey, GameMode.SURVIVAL);
    public final String f_22832516 = this.m_66899950("level-name", "world");
    public final String f_72742134 = this.m_66899950("level-seed", "");
    public final WorldGeneratorType f_59995699 = this.m_05285247(
        "level-type", WorldGeneratorType::byKey, WorldGeneratorType::getKey, WorldGeneratorType.DEFAULT
    );
    public final String f_64973829 = this.m_66899950("generator-settings", "");
    public final int f_20928170 = this.m_09044456("server-port", 25565);
    public final int f_37733870 = this.m_99428872("max-build-height", integer -> MathHelper.clamp((integer + 8) / 16 * 16, 64, 256), 256);
    public final Boolean f_91382604 = this.m_50760675("announce-player-achievements");
    public final boolean f_73544628 = this.m_82553917("enable-query", false);
    public final int f_00707295 = this.m_09044456("query.port", 25565);
    public final boolean f_87524007 = this.m_82553917("enable-rcon", false);
    public final int f_68320138 = this.m_09044456("rcon.port", 25575);
    public final String f_73377467 = this.m_66899950("rcon.password", "");
    public final String f_06901680 = this.m_59456746("resource-pack-hash");
    public final String f_21673735 = this.m_66899950("resource-pack-sha1", "");
    public final boolean f_81412754 = this.m_82553917("hardcore", false);
    public final boolean f_95894191 = this.m_82553917("allow-nether", true);
    public final boolean f_31541881 = this.m_82553917("spawn-monsters", true);
    public final boolean f_41422947;
    public final boolean f_01520235;
    public final boolean f_82336954;
    public final int f_03966625;
    public final int f_86859146;
    public final int f_12783533;
    public final long f_99537136;
    public final int f_48010406;
    public final int f_46306222;
    public final int f_90244978;
    public final boolean f_22614349;
    public final boolean f_66447764;
    public final int f_47522989;
    public final C_64770101<C_41635789>.C_17436636<Integer> f_65259950;
    public final C_64770101<C_41635789>.C_17436636<Boolean> f_85256598;

    public C_41635789(Properties properties) {
        super(properties);
        if (this.m_82553917("snooper-enabled", true)) {
        }

        this.f_41422947 = false;
        this.f_01520235 = this.m_82553917("use-native-transport", true);
        this.f_82336954 = this.m_82553917("enable-command-block", false);
        this.f_03966625 = this.m_09044456("spawn-protection", 16);
        this.f_86859146 = this.m_09044456("op-permission-level", 4);
        this.f_12783533 = this.m_09044456("function-permission-level", 2);
        this.f_99537136 = this.m_14756857("max-tick-time", TimeUnit.MINUTES.toMillis(1L));
        this.f_48010406 = this.m_09044456("view-distance", 10);
        this.f_46306222 = this.m_09044456("max-players", 20);
        this.f_90244978 = this.m_09044456("network-compression-threshold", 256);
        this.f_22614349 = this.m_82553917("broadcast-rcon-to-ops", true);
        this.f_66447764 = this.m_82553917("broadcast-console-to-ops", true);
        this.f_47522989 = this.m_99428872("max-world-size", integer -> MathHelper.clamp(integer, 1, 29999984), 29999984);
        this.f_65259950 = this.m_26358595("player-idle-timeout", 0);
        this.f_85256598 = this.m_22595602("white-list", false);
    }

    public static C_41635789 m_94079799(Path path) {
        return new C_41635789(m_26665718(path));
    }

    protected C_41635789 m_64007395(Properties properties) {
        return new C_41635789(properties);
    }
}

