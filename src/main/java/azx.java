import java.io.File;
import java.io.FilenameFilter;

class azx implements FilenameFilter {
    azx(azw var1) {
        this.a = var1;
    }

    @Override
    public boolean accept(File var1, String var2) {
        return var2.endsWith(".mcr");
    }
}

