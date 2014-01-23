import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class bvj extends bvm {
    private static final Logger c = LogManager.getLogger();
    private static final AtomicInteger d = new AtomicInteger(0);
    private final File e;
    private final String f;
    private final bpm g;
    private BufferedImage h;
    private Thread i;
    private boolean j;

    public bvj(File var1, String var2, bwp var3, bpm var4) {
        super(var3);
        this.e = var1;
        this.f = var2;
        this.g = var4;
    }

    private void f() {
        if (!this.j) {
            if (this.h != null) {
                if (this.b != null) {
                    this.c();
                }

                bwa.a(super.b(), this.h);
                this.j = true;
            }
        }
    }

    @Override
    public int b() {
        this.f();
        return super.b();
    }

    public void a(BufferedImage var1) {
        this.h = var1;
    }

    @Override
    public void a(bwq var1) {
        if (this.h == null && this.b != null) {
            super.a(var1);
        }

        if (this.i == null) {
            if (this.e != null && this.e.isFile()) {
                c.debug("Loading http texture from local cache ({})", new Object[]{this.e});

                try {
                    this.h = ImageIO.read(this.e);
                } catch (IOException var3) {
                    c.error("Couldn't load skin " + this.e, var3);
                    this.a();
                }
            } else {
                this.a();
            }
        }
    }

    protected void a() {
        this.i = new bvk(this, "Texture Downloader #" + d.incrementAndGet());
        this.i.setDaemon(true);
        this.i.start();
    }

    public boolean d() {
        this.f();
        return this.j;
    }
}

