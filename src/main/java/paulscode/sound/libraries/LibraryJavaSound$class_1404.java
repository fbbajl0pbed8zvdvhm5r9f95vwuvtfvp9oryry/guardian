package paulscode.sound.libraries;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import paulscode.sound.SoundSystemException;

@Environment(EnvType.CLIENT)
public class LibraryJavaSound$class_1404 extends SoundSystemException {
    public static final int MIXER_PROBLEM = 101;
    public static LibraryJavaSound$class_1405 mixerRanking = null;

    public LibraryJavaSound$class_1404(String var1) {
        super(var1);
    }

    public LibraryJavaSound$class_1404(String var1, int var2) {
        super(var1, var2);
    }

    public LibraryJavaSound$class_1404(String var1, LibraryJavaSound$class_1405 var2) {
        super(var1, 101);
        mixerRanking = var2;
    }
}

