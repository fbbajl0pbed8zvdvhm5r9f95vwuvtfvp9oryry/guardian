package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;

@Environment(EnvType.CLIENT)
public class C_05340280 {
    public final List<ModelPart> f_92079471 = Lists.newArrayList();
    public int f_35376783 = 64;
    public int f_50207596 = 32;

    public ModelPart m_91333115(Random random) {
        return this.f_92079471.get(random.nextInt(this.f_92079471.size()));
    }
}

