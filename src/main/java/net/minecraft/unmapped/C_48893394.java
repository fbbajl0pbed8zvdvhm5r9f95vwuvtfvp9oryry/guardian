package net.minecraft.unmapped;

import java.util.Random;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class C_48893394 {
    private static final String[] f_33467005 = new String[]{
        "Slim", "Far", "River", "Silly", "Fat", "Thin", "Fish", "Bat", "Dark", "Oak", "Sly", "Bush", "Zen", "Bark", "Cry", "Slack", "Soup", "Grim", "Hook"
    };
    private static final String[] f_50769355 = new String[]{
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

    public static String m_22762457(UUID uUID) {
        Random random = m_50208393(uUID);
        return m_36775906(random, f_33467005) + m_36775906(random, f_50769355);
    }

    private static String m_36775906(Random random, String[] strings) {
        return strings[random.nextInt(strings.length)];
    }

    private static Random m_50208393(UUID uUID) {
        return new Random(uUID.hashCode() >> 2);
    }
}

