import java.awt.image.BufferedImage;
import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.io.IOUtils;

@Environment(EnvType.CLIENT)
public class bwx {
    private final File b;
    private bws c;
    private bxv d;
    private BufferedImage e;
    private bwp f;

    private bwx(bwu var1, File var2) {
        this.a = var1;
        this.b = var2;
    }

    public void a() {
        this.c = this.b.isDirectory() ? new bwk(this.b) : new bwj(this.b);
        this.d = (bxv)this.c.a(this.a.c, "pack");

        try {
            this.e = this.c.a();
        } catch (IOException var2) {
        }

        if (this.e == null) {
            this.e = this.a.b.a();
        }

        this.b();
    }

    public void a(bvx var1) {
        if (this.f == null) {
            this.f = var1.a("texturepackicon", new bvi(this.e));
        }

        var1.a(this.f);
    }

    public void b() {
        if (this.c instanceof Closeable) {
            IOUtils.closeQuietly((Closeable)this.c);
        }
    }

    public bws c() {
        return this.c;
    }

    public String d() {
        return this.c.b();
    }

    public String e() {
        return this.d == null ? a.m + "Invalid pack.mcmeta (or missing 'pack' section)" : this.d.a().d();
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        } else {
            return var1 instanceof bwx ? this.toString().equals(var1.toString()) : false;
        }
    }

    @Override
    public int hashCode() {
        return this.toString().hashCode();
    }

    @Override
    public String toString() {
        return String.format("%s:%s:%d", this.b.getName(), this.b.isDirectory() ? "folder" : "zip", this.b.lastModified());
    }
}

