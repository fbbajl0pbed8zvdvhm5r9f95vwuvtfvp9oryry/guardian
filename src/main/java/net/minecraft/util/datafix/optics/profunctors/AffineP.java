package net.minecraft.util.datafix.optics.profunctors;

import com.google.common.reflect.TypeToken;

public interface AffineP<P, Mu extends AffineP.Mu> extends Cartesian<P, Mu>, Cocartesian<P, Mu> {
    interface Mu extends Cartesian.Mu, Cocartesian.Mu {
        TypeToken<AffineP.Mu> TYPE_TOKEN = new TypeToken<AffineP.Mu>() {};
    }
}

