package net.minecraft.unmapped;

import java.util.Random;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class C_9540872 {
    private static final String[] f_4207664 = new String[]{
        "Slim", "Far", "River", "Silly", "Fat", "Thin", "Fish", "Bat", "Dark", "Oak", "Sly", "Bush", "Zen", "Bark", "Cry", "Slack", "Soup", "Grim", "Hook"
    };
    private static final String[] f_6789479 = new String[]{
        "Fox",
        "Tail",
        "Jaw",
        "Whisper",
        "Twig",
        "Root",
        "Finder",
        "Nose",
        "Brow",
        "Blade",
        "Fry",
        "Seek",
        "Tooth",
        "Foot",
        "Leaf",
        "Stone",
        "Fall",
        "Face",
        "Tongue"
    };

    public static String m_8085108(UUID uUID) {
        Random random = m_3990091(uUID);
        return m_8758752(random, f_4207664) + m_8758752(random, f_6789479);
    }

    private static String m_8758752(Random random, String[] strings) {
        return strings[random.nextInt(strings.length)];
    }

    private static Random m_3990091(UUID uUID) {
        return new Random(uUID.hashCode() >> 2);
    }
}

