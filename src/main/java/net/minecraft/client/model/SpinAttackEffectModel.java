package net.minecraft.client.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class SpinAttackEffectModel extends EntityModel<AvatarRenderState> {
    private static final int BOX_COUNT = 2;
    private final ModelPart[] boxes = new ModelPart[2];

    public SpinAttackEffectModel(ModelPart modelPart) {
        super(modelPart);

        for (int i = 0; i < 2; i++) {
            this.boxes[i] = modelPart.getChild(boxName(i));
        }
    }

    private static String boxName(int i) {
        return "box" + i;
    }

    public static LayerDefinition createLayer() {
        // $VF: Couldn't be decompiled
        // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
        //
        // Bytecode:
        // 00: new net/minecraft/client/model/geom/builders/MeshDefinition
        // 03: dup
        // 04: invokespecial net/minecraft/client/model/geom/builders/MeshDefinition.<init> ()V
        // 07: astore 0
        // 08: aload 0
        // 09: invokevirtual net/minecraft/client/model/geom/builders/MeshDefinition.getRoot ()Lnet/minecraft/client/model/geom/builders/PartDefinition;
        // 0c: astore 1
        // 0d: bipush 0
        // 0e: istore 2
        // 0f: iload 2
        // 10: bipush 2
        // 11: if_icmpge 58
        // 14: ldc -3.2
        // 16: ldc 9.6
        // 18: iload 2
        // 19: bipush 1
        // 1a: iadd
        // 1b: i2f
        // 1c: fmul
        // 1d: fadd
        // 1e: fstore 3
        // 1f: ldc 0.75
        // 21: iload 2
        // 22: bipush 1
        // 23: iadd
        // 24: i2f
        // 25: fmul
        // 26: fstore 4
        // 28: aload 1
        // 29: iload 2
        // 2a: invokestatic net/minecraft/client/model/SpinAttackEffectModel.boxName (I)Ljava/lang/String;
        // 2d: invokestatic net/minecraft/client/model/geom/builders/CubeListBuilder.create ()Lnet/minecraft/client/model/geom/builders/CubeListBuilder;
        // 30: bipush 0
        // 31: bipush 0
        // 32: invokevirtual net/minecraft/client/model/geom/builders/CubeListBuilder.texOffs (II)Lnet/minecraft/client/model/geom/builders/CubeListBuilder;
        // 35: ldc -8.0
        // 37: ldc -16.0
        // 39: fload 3
        // 3a: fadd
        // 3b: ldc -8.0
        // 3d: ldc 16.0
        // 3f: ldc 32.0
        // 41: ldc 16.0
        // 43: invokevirtual net/minecraft/client/model/geom/builders/CubeListBuilder.addBox (FFFFFF)Lnet/minecraft/client/model/geom/builders/CubeListBuilder;
        // 46: getstatic net/minecraft/client/model/geom/PartPose.ZERO Lnet/minecraft/client/model/geom/PartPose;
        // 49: fload 4
        // 4b: invokevirtual net/minecraft/client/model/geom/PartPose.withScale (F)Lnet/minecraft/client/model/geom/PartPose;
        // 4e: invokevirtual net/minecraft/client/model/geom/builders/PartDefinition.addOrReplaceChild (Ljava/lang/String;Lnet/minecraft/client/model/geom/builders/CubeListBuilder;Lnet/minecraft/client/model/geom/PartPose;)Lnet/minecraft/client/model/geom/builders/PartDefinition;
        // 51: pop
        // 52: iinc 2 1
        // 55: goto 0f
        // 58: aload 0
        // 59: bipush 64
        // 5b: bipush 64
        // 5d: invokestatic net/minecraft/client/model/geom/builders/LayerDefinition.create (Lnet/minecraft/client/model/geom/builders/MeshDefinition;II)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 60: areturn
    }

    public void setupAnim(AvatarRenderState avatarRenderState) {
        super.setupAnim(avatarRenderState);

        for (int i = 0; i < this.boxes.length; i++) {
            float f = avatarRenderState.ageInTicks * -(45 + (i + 1) * 5);
            this.boxes[i].yRot = Mth.wrapDegrees(f) * (float) (Math.PI / 180.0);
        }
    }
}

