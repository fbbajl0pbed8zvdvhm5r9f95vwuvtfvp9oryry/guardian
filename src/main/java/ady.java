import com.google.common.collect.Sets;
import java.util.Set;

public class ady extends acr {
    private static final Set c = Sets.newHashSet(
        ajz.e,
        ajz.T,
        ajz.U,
        ajz.b,
        ajz.A,
        ajz.Y,
        ajz.p,
        ajz.S,
        ajz.q,
        ajz.R,
        ajz.o,
        ajz.ag,
        ajz.ah,
        ajz.aD,
        ajz.aL,
        ajz.x,
        ajz.y,
        ajz.ax,
        ajz.ay,
        ajz.aq,
        ajz.E,
        ajz.D,
        ajz.cc
    );

    protected ady(adn var1) {
        super(2.0F, var1, c);
    }

    @Override
    public boolean b(aju var1) {
        if (var1 == ajz.Z) {
            return this.b.d() == 3;
        }

        if (var1 == ajz.ah || var1 == ajz.ag) {
            return this.b.d() >= 2;
        }

        if (var1 == ajz.bA || var1 == ajz.bE) {
            return this.b.d() >= 2;
        }

        if (var1 == ajz.R || var1 == ajz.o) {
            return this.b.d() >= 2;
        }

        if (var1 == ajz.S || var1 == ajz.p) {
            return this.b.d() >= 1;
        }

        if (var1 == ajz.y || var1 == ajz.x) {
            return this.b.d() >= 1;
        }

        if (var1 != ajz.ax && var1 != ajz.ay) {
            if (var1.o() == ayc.e) {
                return true;
            } else {
                return var1.o() == ayc.f ? true : var1.o() == ayc.g;
            }
        } else {
            return this.b.d() >= 2;
        }
    }

    @Override
    public float a(ado var1, aju var2) {
        return var2.o() != ayc.f && var2.o() != ayc.g && var2.o() != ayc.e ? super.a(var1, var2) : this.a;
    }
}

