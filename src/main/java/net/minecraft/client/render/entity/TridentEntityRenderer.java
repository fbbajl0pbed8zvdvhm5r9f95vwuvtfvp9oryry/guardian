package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_4608;
import net.minecraft.block.BlockRenderLayer;
import net.minecraft.client.render.entity.model.TridentEntityModel;
import net.minecraft.client.util.math.Vector3f;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class TridentEntityRenderer extends EntityRenderer<TridentEntity> {
    public static final Identifier SKIN = new Identifier("textures/entity/trident.png");
    private final TridentEntityModel model = new TridentEntityModel();

    public TridentEntityRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    public void method_4133(TridentEntity tridentEntity, double d, double e, double f, float g, float h, class_4587 lvt10, class_4597 lvt11) {
        lvt10.method_22903();
        lvt10.method_22907(Vector3f.field_20705.method_23214(MathHelper.lerp(h, tridentEntity.prevYaw, tridentEntity.yaw) - 90.0F, true));
        lvt10.method_22907(Vector3f.field_20707.method_23214(MathHelper.lerp(h, tridentEntity.prevPitch, tridentEntity.pitch) + 90.0F, true));
        int i = tridentEntity.getLightmapCoordinates();
        class_4588 lvt13 = lvt11.getBuffer(BlockRenderLayer.method_23017(this.method_4134(tridentEntity)));
        class_4608.method_23211(lvt13);
        this.model.renderItem(lvt10, lvt13, i);
        lvt13.method_22923();
        lvt10.method_22909();
        super.render(tridentEntity, d, e, f, g, h, lvt10, lvt11);
    }

    public Identifier method_4134(TridentEntity tridentEntity) {
        return SKIN;
    }
}

