package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;

@Environment(EnvType.CLIENT)
public class C_8442284 {
    public final List<ModelPart> f_0633474 = Lists.newArrayList();
    public int f_9972380 = 64;
    public int f_9233444 = 32;

    public ModelPart m_6342704(Random random) {
        return this.f_0633474.get(random.nextInt(this.f_0633474.size()));
    }
}

