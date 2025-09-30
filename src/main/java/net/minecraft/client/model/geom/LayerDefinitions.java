package net.minecraft.client.model.geom;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;

@Environment(EnvType.CLIENT)
public class LayerDefinitions {
    private static final CubeDeformation FISH_PATTERN_DEFORMATION = new CubeDeformation(0.008F);
    private static final CubeDeformation OUTER_ARMOR_DEFORMATION = new CubeDeformation(1.0F);
    private static final CubeDeformation INNER_ARMOR_DEFORMATION = new CubeDeformation(0.5F);

    public static Map<ModelLayerLocation, LayerDefinition> createRoots() {
        // $VF: Couldn't be decompiled
        // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
        //
        // Bytecode:
        // 0000: invokestatic com/google/common/collect/ImmutableMap.builder ()Lcom/google/common/collect/ImmutableMap$Builder;
        // 0003: astore 0
        // 0004: getstatic net/minecraft/client/model/geom/builders/CubeDeformation.NONE Lnet/minecraft/client/model/geom/builders/CubeDeformation;
        // 0007: fconst_0
        // 0008: invokestatic net/minecraft/client/model/HumanoidModel.createMesh (Lnet/minecraft/client/model/geom/builders/CubeDeformation;F)Lnet/minecraft/client/model/geom/builders/MeshDefinition;
        // 000b: bipush 64
        // 000d: bipush 64
        // 000f: invokestatic net/minecraft/client/model/geom/builders/LayerDefinition.create (Lnet/minecraft/client/model/geom/builders/MeshDefinition;II)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0012: astore 1
        // 0013: getstatic net/minecraft/client/model/geom/LayerDefinitions.INNER_ARMOR_DEFORMATION Lnet/minecraft/client/model/geom/builders/CubeDeformation;
        // 0016: getstatic net/minecraft/client/model/geom/LayerDefinitions.OUTER_ARMOR_DEFORMATION Lnet/minecraft/client/model/geom/builders/CubeDeformation;
        // 0019: invokestatic net/minecraft/client/model/HumanoidModel.createArmorMeshSet (Lnet/minecraft/client/model/geom/builders/CubeDeformation;Lnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 001c: invokedynamic apply ()Ljava/util/function/Function; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/client/model/geom/LayerDefinitions.lambda$createRoots$0 (Lnet/minecraft/client/model/geom/builders/MeshDefinition;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;, (Lnet/minecraft/client/model/geom/builders/MeshDefinition;)Lnet/minecraft/client/model/geom/builders/LayerDefinition; ]
        // 0021: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.map (Ljava/util/function/Function;)Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 0024: astore 2
        // 0025: aload 2
        // 0026: invokedynamic apply ()Ljava/util/function/Function; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/client/model/geom/LayerDefinitions.lambda$createRoots$1 (Lnet/minecraft/client/model/geom/builders/LayerDefinition;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;, (Lnet/minecraft/client/model/geom/builders/LayerDefinition;)Lnet/minecraft/client/model/geom/builders/LayerDefinition; ]
        // 002b: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.map (Ljava/util/function/Function;)Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 002e: astore 3
        // 002f: getstatic net/minecraft/client/model/geom/LayerDefinitions.INNER_ARMOR_DEFORMATION Lnet/minecraft/client/model/geom/builders/CubeDeformation;
        // 0032: getstatic net/minecraft/client/model/geom/LayerDefinitions.OUTER_ARMOR_DEFORMATION Lnet/minecraft/client/model/geom/builders/CubeDeformation;
        // 0035: invokestatic net/minecraft/client/model/PlayerModel.createArmorMeshSet (Lnet/minecraft/client/model/geom/builders/CubeDeformation;Lnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 0038: invokedynamic apply ()Ljava/util/function/Function; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/client/model/geom/LayerDefinitions.lambda$createRoots$2 (Lnet/minecraft/client/model/geom/builders/MeshDefinition;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;, (Lnet/minecraft/client/model/geom/builders/MeshDefinition;)Lnet/minecraft/client/model/geom/builders/LayerDefinition; ]
        // 003d: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.map (Ljava/util/function/Function;)Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 0040: astore 4
        // 0042: getstatic net/minecraft/client/model/geom/LayerDefinitions.INNER_ARMOR_DEFORMATION Lnet/minecraft/client/model/geom/builders/CubeDeformation;
        // 0045: new net/minecraft/client/model/geom/builders/CubeDeformation
        // 0048: dup
        // 0049: ldc 1.02
        // 004b: invokespecial net/minecraft/client/model/geom/builders/CubeDeformation.<init> (F)V
        // 004e: invokestatic net/minecraft/client/model/PiglinModel.createArmorMeshSet (Lnet/minecraft/client/model/geom/builders/CubeDeformation;Lnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 0051: invokedynamic apply ()Ljava/util/function/Function; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/client/model/geom/LayerDefinitions.lambda$createRoots$3 (Lnet/minecraft/client/model/geom/builders/MeshDefinition;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;, (Lnet/minecraft/client/model/geom/builders/MeshDefinition;)Lnet/minecraft/client/model/geom/builders/LayerDefinition; ]
        // 0056: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.map (Ljava/util/function/Function;)Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 0059: astore 5
        // 005b: aload 5
        // 005d: invokedynamic apply ()Ljava/util/function/Function; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/client/model/geom/LayerDefinitions.lambda$createRoots$4 (Lnet/minecraft/client/model/geom/builders/LayerDefinition;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;, (Lnet/minecraft/client/model/geom/builders/LayerDefinition;)Lnet/minecraft/client/model/geom/builders/LayerDefinition; ]
        // 0062: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.map (Ljava/util/function/Function;)Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 0065: astore 6
        // 0067: invokestatic net/minecraft/client/model/MinecartModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 006a: astore 7
        // 006c: invokestatic net/minecraft/client/model/SkullModel.createMobHeadLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 006f: astore 8
        // 0071: getstatic net/minecraft/client/model/geom/builders/CubeDeformation.NONE Lnet/minecraft/client/model/geom/builders/CubeDeformation;
        // 0074: invokestatic net/minecraft/client/model/AbstractEquineModel.createBodyMesh (Lnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/model/geom/builders/MeshDefinition;
        // 0077: bipush 64
        // 0079: bipush 64
        // 007b: invokestatic net/minecraft/client/model/geom/builders/LayerDefinition.create (Lnet/minecraft/client/model/geom/builders/MeshDefinition;II)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 007e: astore 9
        // 0080: getstatic net/minecraft/client/model/geom/builders/CubeDeformation.NONE Lnet/minecraft/client/model/geom/builders/CubeDeformation;
        // 0083: invokestatic net/minecraft/client/model/AbstractEquineModel.createBabyMesh (Lnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/model/geom/builders/MeshDefinition;
        // 0086: bipush 64
        // 0088: bipush 64
        // 008a: invokestatic net/minecraft/client/model/geom/builders/LayerDefinition.create (Lnet/minecraft/client/model/geom/builders/MeshDefinition;II)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 008d: astore 10
        // 008f: bipush 0
        // 0090: invokestatic net/minecraft/client/model/EquineSaddleModel.createSaddleLayer (Z)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0093: astore 11
        // 0095: bipush 1
        // 0096: invokestatic net/minecraft/client/model/EquineSaddleModel.createSaddleLayer (Z)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0099: astore 12
        // 009b: ldc 0.9375
        // 009d: invokestatic net/minecraft/client/model/geom/builders/MeshTransformer.scaling (F)Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 00a0: astore 13
        // 00a2: invokestatic net/minecraft/client/model/IllagerModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 00a5: aload 13
        // 00a7: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 00aa: astore 14
        // 00ac: invokestatic net/minecraft/client/model/AxolotlModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 00af: astore 15
        // 00b1: invokestatic net/minecraft/client/model/BeeModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 00b4: astore 16
        // 00b6: invokestatic net/minecraft/client/model/CowModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 00b9: astore 17
        // 00bb: invokestatic net/minecraft/client/model/ColdChickenModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 00be: astore 18
        // 00c0: invokestatic net/minecraft/client/model/ColdCowModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 00c3: astore 19
        // 00c5: getstatic net/minecraft/client/model/geom/builders/CubeDeformation.NONE Lnet/minecraft/client/model/geom/builders/CubeDeformation;
        // 00c8: invokestatic net/minecraft/client/model/ColdPigModel.createBodyLayer (Lnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 00cb: astore 20
        // 00cd: invokestatic net/minecraft/client/model/ElytraModel.createLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 00d0: astore 21
        // 00d2: getstatic net/minecraft/client/model/geom/builders/CubeDeformation.NONE Lnet/minecraft/client/model/geom/builders/CubeDeformation;
        // 00d5: invokestatic net/minecraft/client/model/FelineModel.createBodyMesh (Lnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/model/geom/builders/MeshDefinition;
        // 00d8: bipush 64
        // 00da: bipush 32
        // 00dc: invokestatic net/minecraft/client/model/geom/builders/LayerDefinition.create (Lnet/minecraft/client/model/geom/builders/MeshDefinition;II)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 00df: astore 22
        // 00e1: aload 22
        // 00e3: getstatic net/minecraft/client/model/FelineModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 00e6: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 00e9: astore 23
        // 00eb: new net/minecraft/client/model/geom/builders/CubeDeformation
        // 00ee: dup
        // 00ef: ldc 0.01
        // 00f1: invokespecial net/minecraft/client/model/geom/builders/CubeDeformation.<init> (F)V
        // 00f4: invokestatic net/minecraft/client/model/FelineModel.createBodyMesh (Lnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/model/geom/builders/MeshDefinition;
        // 00f7: bipush 64
        // 00f9: bipush 32
        // 00fb: invokestatic net/minecraft/client/model/geom/builders/LayerDefinition.create (Lnet/minecraft/client/model/geom/builders/MeshDefinition;II)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 00fe: astore 24
        // 0100: getstatic net/minecraft/client/model/geom/builders/CubeDeformation.NONE Lnet/minecraft/client/model/geom/builders/CubeDeformation;
        // 0103: invokestatic net/minecraft/client/model/PiglinModel.createMesh (Lnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/model/geom/builders/MeshDefinition;
        // 0106: bipush 64
        // 0108: bipush 64
        // 010a: invokestatic net/minecraft/client/model/geom/builders/LayerDefinition.create (Lnet/minecraft/client/model/geom/builders/MeshDefinition;II)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 010d: astore 25
        // 010f: invokestatic net/minecraft/client/model/PiglinHeadModel.createHeadModel ()Lnet/minecraft/client/model/geom/builders/MeshDefinition;
        // 0112: bipush 64
        // 0114: bipush 64
        // 0116: invokestatic net/minecraft/client/model/geom/builders/LayerDefinition.create (Lnet/minecraft/client/model/geom/builders/MeshDefinition;II)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0119: astore 26
        // 011b: invokestatic net/minecraft/client/model/SkullModel.createHumanoidHeadLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 011e: astore 27
        // 0120: getstatic net/minecraft/client/model/geom/builders/CubeDeformation.NONE Lnet/minecraft/client/model/geom/builders/CubeDeformation;
        // 0123: invokestatic net/minecraft/client/model/LlamaModel.createBodyLayer (Lnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0126: astore 28
        // 0128: new net/minecraft/client/model/geom/builders/CubeDeformation
        // 012b: dup
        // 012c: ldc 0.5
        // 012e: invokespecial net/minecraft/client/model/geom/builders/CubeDeformation.<init> (F)V
        // 0131: invokestatic net/minecraft/client/model/LlamaModel.createBodyLayer (Lnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0134: astore 29
        // 0136: invokestatic net/minecraft/client/model/StriderModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0139: astore 30
        // 013b: invokestatic net/minecraft/client/model/HoglinModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 013e: astore 31
        // 0140: invokestatic net/minecraft/client/model/HoglinModel.createBabyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0143: astore 32
        // 0145: invokestatic net/minecraft/client/model/SkeletonModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0148: astore 33
        // 014a: invokestatic net/minecraft/client/model/VillagerModel.createBodyModel ()Lnet/minecraft/client/model/geom/builders/MeshDefinition;
        // 014d: bipush 64
        // 014f: bipush 64
        // 0151: invokestatic net/minecraft/client/model/geom/builders/LayerDefinition.create (Lnet/minecraft/client/model/geom/builders/MeshDefinition;II)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0154: aload 13
        // 0156: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0159: astore 34
        // 015b: invokestatic net/minecraft/client/model/VillagerModel.createNoHatModel ()Lnet/minecraft/client/model/geom/builders/MeshDefinition;
        // 015e: bipush 64
        // 0160: bipush 64
        // 0162: invokestatic net/minecraft/client/model/geom/builders/LayerDefinition.create (Lnet/minecraft/client/model/geom/builders/MeshDefinition;II)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0165: aload 13
        // 0167: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 016a: astore 35
        // 016c: invokestatic net/minecraft/client/model/SpiderModel.createSpiderBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 016f: astore 36
        // 0171: invokestatic net/minecraft/client/model/ArmadilloModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0174: astore 37
        // 0176: invokestatic net/minecraft/client/model/CamelModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0179: astore 38
        // 017b: invokestatic net/minecraft/client/model/CamelSaddleModel.createSaddleLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 017e: astore 39
        // 0180: invokestatic net/minecraft/client/model/ChickenModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0183: astore 40
        // 0185: invokestatic net/minecraft/client/model/GoatModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0188: astore 41
        // 018a: invokestatic net/minecraft/client/model/PandaModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 018d: astore 42
        // 018f: getstatic net/minecraft/client/model/geom/builders/CubeDeformation.NONE Lnet/minecraft/client/model/geom/builders/CubeDeformation;
        // 0192: invokestatic net/minecraft/client/model/PigModel.createBodyLayer (Lnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0195: astore 43
        // 0197: new net/minecraft/client/model/geom/builders/CubeDeformation
        // 019a: dup
        // 019b: ldc 0.5
        // 019d: invokespecial net/minecraft/client/model/geom/builders/CubeDeformation.<init> (F)V
        // 01a0: invokestatic net/minecraft/client/model/PigModel.createBodyLayer (Lnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 01a3: astore 44
        // 01a5: invokestatic net/minecraft/client/model/SheepModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 01a8: astore 45
        // 01aa: invokestatic net/minecraft/client/model/SheepFurModel.createFurLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 01ad: astore 46
        // 01af: invokestatic net/minecraft/client/model/SnifferModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 01b2: astore 47
        // 01b4: invokestatic net/minecraft/client/model/TurtleModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 01b7: astore 48
        // 01b9: invokestatic net/minecraft/client/model/WarmCowModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 01bc: astore 49
        // 01be: getstatic net/minecraft/client/model/geom/builders/CubeDeformation.NONE Lnet/minecraft/client/model/geom/builders/CubeDeformation;
        // 01c1: invokestatic net/minecraft/client/model/WolfModel.createMeshDefinition (Lnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/model/geom/builders/MeshDefinition;
        // 01c4: bipush 64
        // 01c6: bipush 32
        // 01c8: invokestatic net/minecraft/client/model/geom/builders/LayerDefinition.create (Lnet/minecraft/client/model/geom/builders/MeshDefinition;II)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 01cb: astore 50
        // 01cd: new net/minecraft/client/model/geom/builders/CubeDeformation
        // 01d0: dup
        // 01d1: ldc_w 0.2
        // 01d4: invokespecial net/minecraft/client/model/geom/builders/CubeDeformation.<init> (F)V
        // 01d7: invokestatic net/minecraft/client/model/WolfModel.createMeshDefinition (Lnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/model/geom/builders/MeshDefinition;
        // 01da: bipush 64
        // 01dc: bipush 32
        // 01de: invokestatic net/minecraft/client/model/geom/builders/LayerDefinition.create (Lnet/minecraft/client/model/geom/builders/MeshDefinition;II)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 01e1: astore 51
        // 01e3: invokestatic net/minecraft/client/model/ZombieVillagerModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 01e6: astore 52
        // 01e8: invokestatic net/minecraft/client/model/ZombieVillagerModel.createNoHatLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 01eb: astore 53
        // 01ed: invokestatic net/minecraft/client/model/ArmorStandModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 01f0: astore 54
        // 01f2: getstatic net/minecraft/client/model/geom/LayerDefinitions.INNER_ARMOR_DEFORMATION Lnet/minecraft/client/model/geom/builders/CubeDeformation;
        // 01f5: getstatic net/minecraft/client/model/geom/LayerDefinitions.OUTER_ARMOR_DEFORMATION Lnet/minecraft/client/model/geom/builders/CubeDeformation;
        // 01f8: invokestatic net/minecraft/client/model/ArmorStandArmorModel.createArmorLayerSet (Lnet/minecraft/client/model/geom/builders/CubeDeformation;Lnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 01fb: astore 55
        // 01fd: getstatic net/minecraft/client/model/geom/builders/CubeDeformation.NONE Lnet/minecraft/client/model/geom/builders/CubeDeformation;
        // 0200: invokestatic net/minecraft/client/model/DrownedModel.createBodyLayer (Lnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0203: astore 56
        // 0205: new net/minecraft/client/model/geom/builders/CubeDeformation
        // 0208: dup
        // 0209: ldc_w 0.25
        // 020c: invokespecial net/minecraft/client/model/geom/builders/CubeDeformation.<init> (F)V
        // 020f: invokestatic net/minecraft/client/model/DrownedModel.createBodyLayer (Lnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0212: astore 57
        // 0214: invokestatic net/minecraft/client/model/SquidModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0217: astore 58
        // 0219: invokestatic net/minecraft/client/model/DolphinModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 021c: astore 59
        // 021e: invokestatic net/minecraft/client/model/SalmonModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0221: astore 60
        // 0223: aload 0
        // 0224: getstatic net/minecraft/client/model/geom/ModelLayers.ALLAY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0227: invokestatic net/minecraft/client/model/AllayModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 022a: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 022d: pop
        // 022e: aload 0
        // 022f: getstatic net/minecraft/client/model/geom/ModelLayers.ARMADILLO Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0232: aload 37
        // 0234: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0237: pop
        // 0238: aload 0
        // 0239: getstatic net/minecraft/client/model/geom/ModelLayers.ARMADILLO_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 023c: aload 37
        // 023e: getstatic net/minecraft/client/model/ArmadilloModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0241: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0244: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0247: pop
        // 0248: aload 0
        // 0249: getstatic net/minecraft/client/model/geom/ModelLayers.ARMOR_STAND Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 024c: aload 54
        // 024e: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0251: pop
        // 0252: getstatic net/minecraft/client/model/geom/ModelLayers.ARMOR_STAND_ARMOR Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 0255: aload 55
        // 0257: aload 0
        // 0258: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.putFrom (Lnet/minecraft/client/renderer/entity/ArmorModelSet;Lcom/google/common/collect/ImmutableMap$Builder;)V
        // 025b: aload 0
        // 025c: getstatic net/minecraft/client/model/geom/ModelLayers.ARMOR_STAND_SMALL Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 025f: aload 54
        // 0261: getstatic net/minecraft/client/model/HumanoidModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0264: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0267: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 026a: pop
        // 026b: getstatic net/minecraft/client/model/geom/ModelLayers.ARMOR_STAND_SMALL_ARMOR Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 026e: aload 55
        // 0270: invokedynamic apply ()Ljava/util/function/Function; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/client/model/geom/LayerDefinitions.lambda$createRoots$5 (Lnet/minecraft/client/model/geom/builders/LayerDefinition;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;, (Lnet/minecraft/client/model/geom/builders/LayerDefinition;)Lnet/minecraft/client/model/geom/builders/LayerDefinition; ]
        // 0275: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.map (Ljava/util/function/Function;)Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 0278: aload 0
        // 0279: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.putFrom (Lnet/minecraft/client/renderer/entity/ArmorModelSet;Lcom/google/common/collect/ImmutableMap$Builder;)V
        // 027c: aload 0
        // 027d: getstatic net/minecraft/client/model/geom/ModelLayers.ARROW Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0280: invokestatic net/minecraft/client/model/ArrowModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0283: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0286: pop
        // 0287: aload 0
        // 0288: getstatic net/minecraft/client/model/geom/ModelLayers.AXOLOTL Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 028b: aload 15
        // 028d: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0290: pop
        // 0291: aload 0
        // 0292: getstatic net/minecraft/client/model/geom/ModelLayers.AXOLOTL_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0295: aload 15
        // 0297: getstatic net/minecraft/client/model/AxolotlModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 029a: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 029d: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 02a0: pop
        // 02a1: aload 0
        // 02a2: getstatic net/minecraft/client/model/geom/ModelLayers.STANDING_BANNER Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 02a5: bipush 1
        // 02a6: invokestatic net/minecraft/client/model/BannerModel.createBodyLayer (Z)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 02a9: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 02ac: pop
        // 02ad: aload 0
        // 02ae: getstatic net/minecraft/client/model/geom/ModelLayers.WALL_BANNER Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 02b1: bipush 0
        // 02b2: invokestatic net/minecraft/client/model/BannerModel.createBodyLayer (Z)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 02b5: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 02b8: pop
        // 02b9: aload 0
        // 02ba: getstatic net/minecraft/client/model/geom/ModelLayers.STANDING_BANNER_FLAG Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 02bd: bipush 1
        // 02be: invokestatic net/minecraft/client/model/BannerFlagModel.createFlagLayer (Z)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 02c1: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 02c4: pop
        // 02c5: aload 0
        // 02c6: getstatic net/minecraft/client/model/geom/ModelLayers.WALL_BANNER_FLAG Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 02c9: bipush 0
        // 02ca: invokestatic net/minecraft/client/model/BannerFlagModel.createFlagLayer (Z)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 02cd: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 02d0: pop
        // 02d1: aload 0
        // 02d2: getstatic net/minecraft/client/model/geom/ModelLayers.BAT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 02d5: invokestatic net/minecraft/client/model/BatModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 02d8: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 02db: pop
        // 02dc: aload 0
        // 02dd: getstatic net/minecraft/client/model/geom/ModelLayers.BED_FOOT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 02e0: invokestatic net/minecraft/client/renderer/blockentity/BedRenderer.createFootLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 02e3: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 02e6: pop
        // 02e7: aload 0
        // 02e8: getstatic net/minecraft/client/model/geom/ModelLayers.BED_HEAD Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 02eb: invokestatic net/minecraft/client/renderer/blockentity/BedRenderer.createHeadLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 02ee: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 02f1: pop
        // 02f2: aload 0
        // 02f3: getstatic net/minecraft/client/model/geom/ModelLayers.BEE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 02f6: aload 16
        // 02f8: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 02fb: pop
        // 02fc: aload 0
        // 02fd: getstatic net/minecraft/client/model/geom/ModelLayers.BEE_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0300: aload 16
        // 0302: getstatic net/minecraft/client/model/BeeModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0305: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0308: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 030b: pop
        // 030c: aload 0
        // 030d: getstatic net/minecraft/client/model/geom/ModelLayers.BEE_STINGER Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0310: invokestatic net/minecraft/client/model/BeeStingerModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0313: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0316: pop
        // 0317: aload 0
        // 0318: getstatic net/minecraft/client/model/geom/ModelLayers.BELL Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 031b: invokestatic net/minecraft/client/model/BellModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 031e: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0321: pop
        // 0322: aload 0
        // 0323: getstatic net/minecraft/client/model/geom/ModelLayers.BLAZE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0326: invokestatic net/minecraft/client/model/BlazeModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0329: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 032c: pop
        // 032d: aload 0
        // 032e: getstatic net/minecraft/client/model/geom/ModelLayers.BOAT_WATER_PATCH Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0331: invokestatic net/minecraft/client/model/BoatModel.createWaterPatch ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0334: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0337: pop
        // 0338: aload 0
        // 0339: getstatic net/minecraft/client/model/geom/ModelLayers.BOGGED Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 033c: invokestatic net/minecraft/client/model/BoggedModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 033f: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0342: pop
        // 0343: getstatic net/minecraft/client/model/geom/ModelLayers.BOGGED_ARMOR Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 0346: aload 2
        // 0347: aload 0
        // 0348: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.putFrom (Lnet/minecraft/client/renderer/entity/ArmorModelSet;Lcom/google/common/collect/ImmutableMap$Builder;)V
        // 034b: aload 0
        // 034c: getstatic net/minecraft/client/model/geom/ModelLayers.BOGGED_OUTER_LAYER Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 034f: new net/minecraft/client/model/geom/builders/CubeDeformation
        // 0352: dup
        // 0353: ldc_w 0.2
        // 0356: invokespecial net/minecraft/client/model/geom/builders/CubeDeformation.<init> (F)V
        // 0359: fconst_0
        // 035a: invokestatic net/minecraft/client/model/HumanoidModel.createMesh (Lnet/minecraft/client/model/geom/builders/CubeDeformation;F)Lnet/minecraft/client/model/geom/builders/MeshDefinition;
        // 035d: bipush 64
        // 035f: bipush 32
        // 0361: invokestatic net/minecraft/client/model/geom/builders/LayerDefinition.create (Lnet/minecraft/client/model/geom/builders/MeshDefinition;II)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0364: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0367: pop
        // 0368: aload 0
        // 0369: getstatic net/minecraft/client/model/geom/ModelLayers.BOOK Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 036c: invokestatic net/minecraft/client/model/BookModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 036f: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0372: pop
        // 0373: aload 0
        // 0374: getstatic net/minecraft/client/model/geom/ModelLayers.BREEZE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0377: invokestatic net/minecraft/client/model/BreezeModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 037a: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 037d: pop
        // 037e: aload 0
        // 037f: getstatic net/minecraft/client/model/geom/ModelLayers.BREEZE_WIND Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0382: invokestatic net/minecraft/client/model/BreezeModel.createWindLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0385: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0388: pop
        // 0389: aload 0
        // 038a: getstatic net/minecraft/client/model/geom/ModelLayers.BREEZE_EYES Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 038d: invokestatic net/minecraft/client/model/BreezeModel.createEyesLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0390: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0393: pop
        // 0394: aload 0
        // 0395: getstatic net/minecraft/client/model/geom/ModelLayers.CAT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0398: aload 22
        // 039a: getstatic net/minecraft/client/model/CatModel.CAT_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 039d: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 03a0: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 03a3: pop
        // 03a4: aload 0
        // 03a5: getstatic net/minecraft/client/model/geom/ModelLayers.CAT_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 03a8: aload 23
        // 03aa: getstatic net/minecraft/client/model/CatModel.CAT_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 03ad: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 03b0: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 03b3: pop
        // 03b4: aload 0
        // 03b5: getstatic net/minecraft/client/model/geom/ModelLayers.CAT_COLLAR Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 03b8: aload 24
        // 03ba: getstatic net/minecraft/client/model/CatModel.CAT_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 03bd: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 03c0: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 03c3: pop
        // 03c4: aload 0
        // 03c5: getstatic net/minecraft/client/model/geom/ModelLayers.CAT_BABY_COLLAR Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 03c8: aload 24
        // 03ca: getstatic net/minecraft/client/model/FelineModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 03cd: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 03d0: getstatic net/minecraft/client/model/CatModel.CAT_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 03d3: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 03d6: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 03d9: pop
        // 03da: aload 0
        // 03db: getstatic net/minecraft/client/model/geom/ModelLayers.CAMEL Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 03de: aload 38
        // 03e0: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 03e3: pop
        // 03e4: aload 0
        // 03e5: getstatic net/minecraft/client/model/geom/ModelLayers.CAMEL_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 03e8: aload 38
        // 03ea: getstatic net/minecraft/client/model/CamelModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 03ed: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 03f0: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 03f3: pop
        // 03f4: aload 0
        // 03f5: getstatic net/minecraft/client/model/geom/ModelLayers.CAMEL_SADDLE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 03f8: aload 39
        // 03fa: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 03fd: pop
        // 03fe: aload 0
        // 03ff: getstatic net/minecraft/client/model/geom/ModelLayers.CAMEL_BABY_SADDLE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0402: aload 39
        // 0404: getstatic net/minecraft/client/model/CamelModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0407: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 040a: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 040d: pop
        // 040e: aload 0
        // 040f: getstatic net/minecraft/client/model/geom/ModelLayers.CAVE_SPIDER Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0412: aload 36
        // 0414: ldc_w 0.7
        // 0417: invokestatic net/minecraft/client/model/geom/builders/MeshTransformer.scaling (F)Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 041a: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 041d: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0420: pop
        // 0421: aload 0
        // 0422: getstatic net/minecraft/client/model/geom/ModelLayers.CHEST Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0425: invokestatic net/minecraft/client/model/ChestModel.createSingleBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0428: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 042b: pop
        // 042c: aload 0
        // 042d: getstatic net/minecraft/client/model/geom/ModelLayers.CHEST_MINECART Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0430: aload 7
        // 0432: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0435: pop
        // 0436: aload 0
        // 0437: getstatic net/minecraft/client/model/geom/ModelLayers.CHICKEN Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 043a: aload 40
        // 043c: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 043f: pop
        // 0440: aload 0
        // 0441: getstatic net/minecraft/client/model/geom/ModelLayers.CHICKEN_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0444: aload 40
        // 0446: getstatic net/minecraft/client/model/ChickenModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0449: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 044c: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 044f: pop
        // 0450: aload 0
        // 0451: getstatic net/minecraft/client/model/geom/ModelLayers.COD Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0454: invokestatic net/minecraft/client/model/CodModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0457: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 045a: pop
        // 045b: aload 0
        // 045c: getstatic net/minecraft/client/model/geom/ModelLayers.COLD_CHICKEN Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 045f: aload 18
        // 0461: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0464: pop
        // 0465: aload 0
        // 0466: getstatic net/minecraft/client/model/geom/ModelLayers.COLD_CHICKEN_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0469: aload 18
        // 046b: getstatic net/minecraft/client/model/ChickenModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 046e: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0471: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0474: pop
        // 0475: aload 0
        // 0476: getstatic net/minecraft/client/model/geom/ModelLayers.COLD_COW Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0479: aload 19
        // 047b: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 047e: pop
        // 047f: aload 0
        // 0480: getstatic net/minecraft/client/model/geom/ModelLayers.COLD_COW_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0483: aload 19
        // 0485: getstatic net/minecraft/client/model/CowModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0488: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 048b: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 048e: pop
        // 048f: aload 0
        // 0490: getstatic net/minecraft/client/model/geom/ModelLayers.COLD_PIG Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0493: aload 20
        // 0495: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0498: pop
        // 0499: aload 0
        // 049a: getstatic net/minecraft/client/model/geom/ModelLayers.COLD_PIG_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 049d: aload 20
        // 049f: getstatic net/minecraft/client/model/PigModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 04a2: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 04a5: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 04a8: pop
        // 04a9: aload 0
        // 04aa: getstatic net/minecraft/client/model/geom/ModelLayers.COMMAND_BLOCK_MINECART Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 04ad: aload 7
        // 04af: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 04b2: pop
        // 04b3: aload 0
        // 04b4: getstatic net/minecraft/client/model/geom/ModelLayers.CONDUIT_EYE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 04b7: invokestatic net/minecraft/client/renderer/blockentity/ConduitRenderer.createEyeLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 04ba: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 04bd: pop
        // 04be: aload 0
        // 04bf: getstatic net/minecraft/client/model/geom/ModelLayers.CONDUIT_WIND Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 04c2: invokestatic net/minecraft/client/renderer/blockentity/ConduitRenderer.createWindLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 04c5: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 04c8: pop
        // 04c9: aload 0
        // 04ca: getstatic net/minecraft/client/model/geom/ModelLayers.CONDUIT_SHELL Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 04cd: invokestatic net/minecraft/client/renderer/blockentity/ConduitRenderer.createShellLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 04d0: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 04d3: pop
        // 04d4: aload 0
        // 04d5: getstatic net/minecraft/client/model/geom/ModelLayers.CONDUIT_CAGE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 04d8: invokestatic net/minecraft/client/renderer/blockentity/ConduitRenderer.createCageLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 04db: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 04de: pop
        // 04df: aload 0
        // 04e0: getstatic net/minecraft/client/model/geom/ModelLayers.COPPER_GOLEM Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 04e3: invokestatic net/minecraft/client/model/CopperGolemModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 04e6: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 04e9: pop
        // 04ea: aload 0
        // 04eb: getstatic net/minecraft/client/model/geom/ModelLayers.COPPER_GOLEM_EYES Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 04ee: invokestatic net/minecraft/client/model/CopperGolemModel.createEyesLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 04f1: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 04f4: pop
        // 04f5: aload 0
        // 04f6: getstatic net/minecraft/client/model/geom/ModelLayers.COPPER_GOLEM_RUNNING Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 04f9: invokestatic net/minecraft/client/model/CopperGolemModel.createRunningPoseBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 04fc: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 04ff: pop
        // 0500: aload 0
        // 0501: getstatic net/minecraft/client/model/geom/ModelLayers.COPPER_GOLEM_SITTING Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0504: invokestatic net/minecraft/client/model/CopperGolemModel.createSittingPoseBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0507: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 050a: pop
        // 050b: aload 0
        // 050c: getstatic net/minecraft/client/model/geom/ModelLayers.COPPER_GOLEM_STAR Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 050f: invokestatic net/minecraft/client/model/CopperGolemModel.createStarPoseBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0512: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0515: pop
        // 0516: aload 0
        // 0517: getstatic net/minecraft/client/model/geom/ModelLayers.COW Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 051a: aload 17
        // 051c: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 051f: pop
        // 0520: aload 0
        // 0521: getstatic net/minecraft/client/model/geom/ModelLayers.COW_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0524: aload 17
        // 0526: getstatic net/minecraft/client/model/CowModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0529: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 052c: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 052f: pop
        // 0530: aload 0
        // 0531: getstatic net/minecraft/client/model/geom/ModelLayers.CREAKING Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0534: invokestatic net/minecraft/client/model/CreakingModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0537: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 053a: pop
        // 053b: aload 0
        // 053c: getstatic net/minecraft/client/model/geom/ModelLayers.CREAKING_EYES Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 053f: invokestatic net/minecraft/client/model/CreakingModel.createEyesLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0542: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0545: pop
        // 0546: aload 0
        // 0547: getstatic net/minecraft/client/model/geom/ModelLayers.CREEPER Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 054a: getstatic net/minecraft/client/model/geom/builders/CubeDeformation.NONE Lnet/minecraft/client/model/geom/builders/CubeDeformation;
        // 054d: invokestatic net/minecraft/client/model/CreeperModel.createBodyLayer (Lnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0550: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0553: pop
        // 0554: aload 0
        // 0555: getstatic net/minecraft/client/model/geom/ModelLayers.CREEPER_ARMOR Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0558: new net/minecraft/client/model/geom/builders/CubeDeformation
        // 055b: dup
        // 055c: fconst_2
        // 055d: invokespecial net/minecraft/client/model/geom/builders/CubeDeformation.<init> (F)V
        // 0560: invokestatic net/minecraft/client/model/CreeperModel.createBodyLayer (Lnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0563: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0566: pop
        // 0567: aload 0
        // 0568: getstatic net/minecraft/client/model/geom/ModelLayers.CREEPER_HEAD Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 056b: aload 8
        // 056d: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0570: pop
        // 0571: aload 0
        // 0572: getstatic net/minecraft/client/model/geom/ModelLayers.DECORATED_POT_BASE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0575: invokestatic net/minecraft/client/renderer/blockentity/DecoratedPotRenderer.createBaseLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0578: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 057b: pop
        // 057c: aload 0
        // 057d: getstatic net/minecraft/client/model/geom/ModelLayers.DECORATED_POT_SIDES Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0580: invokestatic net/minecraft/client/renderer/blockentity/DecoratedPotRenderer.createSidesLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0583: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0586: pop
        // 0587: aload 0
        // 0588: getstatic net/minecraft/client/model/geom/ModelLayers.DOLPHIN Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 058b: aload 59
        // 058d: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0590: pop
        // 0591: aload 0
        // 0592: getstatic net/minecraft/client/model/geom/ModelLayers.DOLPHIN_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0595: aload 59
        // 0597: getstatic net/minecraft/client/model/DolphinModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 059a: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 059d: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 05a0: pop
        // 05a1: aload 0
        // 05a2: getstatic net/minecraft/client/model/geom/ModelLayers.DONKEY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 05a5: ldc_w 0.87
        // 05a8: invokestatic net/minecraft/client/model/DonkeyModel.createBodyLayer (F)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 05ab: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 05ae: pop
        // 05af: aload 0
        // 05b0: getstatic net/minecraft/client/model/geom/ModelLayers.DONKEY_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 05b3: ldc_w 0.87
        // 05b6: invokestatic net/minecraft/client/model/DonkeyModel.createBabyLayer (F)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 05b9: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 05bc: pop
        // 05bd: aload 0
        // 05be: getstatic net/minecraft/client/model/geom/ModelLayers.DONKEY_SADDLE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 05c1: ldc_w 0.87
        // 05c4: bipush 0
        // 05c5: invokestatic net/minecraft/client/model/DonkeyModel.createSaddleLayer (FZ)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 05c8: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 05cb: pop
        // 05cc: aload 0
        // 05cd: getstatic net/minecraft/client/model/geom/ModelLayers.DONKEY_BABY_SADDLE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 05d0: ldc_w 0.87
        // 05d3: bipush 1
        // 05d4: invokestatic net/minecraft/client/model/DonkeyModel.createSaddleLayer (FZ)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 05d7: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 05da: pop
        // 05db: aload 0
        // 05dc: getstatic net/minecraft/client/model/geom/ModelLayers.DOUBLE_CHEST_LEFT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 05df: invokestatic net/minecraft/client/model/ChestModel.createDoubleBodyLeftLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 05e2: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 05e5: pop
        // 05e6: aload 0
        // 05e7: getstatic net/minecraft/client/model/geom/ModelLayers.DOUBLE_CHEST_RIGHT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 05ea: invokestatic net/minecraft/client/model/ChestModel.createDoubleBodyRightLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 05ed: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 05f0: pop
        // 05f1: aload 0
        // 05f2: getstatic net/minecraft/client/model/geom/ModelLayers.DRAGON_SKULL Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 05f5: invokestatic net/minecraft/client/model/dragon/DragonHeadModel.createHeadLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 05f8: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 05fb: pop
        // 05fc: aload 0
        // 05fd: getstatic net/minecraft/client/model/geom/ModelLayers.DROWNED Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0600: aload 56
        // 0602: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0605: pop
        // 0606: getstatic net/minecraft/client/model/geom/ModelLayers.DROWNED_ARMOR Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 0609: aload 2
        // 060a: aload 0
        // 060b: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.putFrom (Lnet/minecraft/client/renderer/entity/ArmorModelSet;Lcom/google/common/collect/ImmutableMap$Builder;)V
        // 060e: aload 0
        // 060f: getstatic net/minecraft/client/model/geom/ModelLayers.DROWNED_OUTER_LAYER Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0612: aload 57
        // 0614: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0617: pop
        // 0618: aload 0
        // 0619: getstatic net/minecraft/client/model/geom/ModelLayers.DROWNED_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 061c: aload 56
        // 061e: getstatic net/minecraft/client/model/HumanoidModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0621: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0624: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0627: pop
        // 0628: getstatic net/minecraft/client/model/geom/ModelLayers.DROWNED_BABY_ARMOR Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 062b: aload 3
        // 062c: aload 0
        // 062d: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.putFrom (Lnet/minecraft/client/renderer/entity/ArmorModelSet;Lcom/google/common/collect/ImmutableMap$Builder;)V
        // 0630: aload 0
        // 0631: getstatic net/minecraft/client/model/geom/ModelLayers.DROWNED_BABY_OUTER_LAYER Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0634: aload 57
        // 0636: getstatic net/minecraft/client/model/HumanoidModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0639: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 063c: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 063f: pop
        // 0640: aload 0
        // 0641: getstatic net/minecraft/client/model/geom/ModelLayers.ELDER_GUARDIAN Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0644: invokestatic net/minecraft/client/model/GuardianModel.createElderGuardianLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0647: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 064a: pop
        // 064b: aload 0
        // 064c: getstatic net/minecraft/client/model/geom/ModelLayers.ELYTRA Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 064f: aload 21
        // 0651: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0654: pop
        // 0655: aload 0
        // 0656: getstatic net/minecraft/client/model/geom/ModelLayers.ELYTRA_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0659: aload 21
        // 065b: getstatic net/minecraft/client/model/ElytraModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 065e: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0661: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0664: pop
        // 0665: aload 0
        // 0666: getstatic net/minecraft/client/model/geom/ModelLayers.ENDERMAN Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0669: invokestatic net/minecraft/client/model/EndermanModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 066c: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 066f: pop
        // 0670: aload 0
        // 0671: getstatic net/minecraft/client/model/geom/ModelLayers.ENDERMITE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0674: invokestatic net/minecraft/client/model/EndermiteModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0677: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 067a: pop
        // 067b: aload 0
        // 067c: getstatic net/minecraft/client/model/geom/ModelLayers.ENDER_DRAGON Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 067f: invokestatic net/minecraft/client/model/dragon/EnderDragonModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0682: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0685: pop
        // 0686: aload 0
        // 0687: getstatic net/minecraft/client/model/geom/ModelLayers.END_CRYSTAL Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 068a: invokestatic net/minecraft/client/model/EndCrystalModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 068d: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0690: pop
        // 0691: aload 0
        // 0692: getstatic net/minecraft/client/model/geom/ModelLayers.EVOKER Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0695: aload 14
        // 0697: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 069a: pop
        // 069b: aload 0
        // 069c: getstatic net/minecraft/client/model/geom/ModelLayers.EVOKER_FANGS Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 069f: invokestatic net/minecraft/client/model/EvokerFangsModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 06a2: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 06a5: pop
        // 06a6: aload 0
        // 06a7: getstatic net/minecraft/client/model/geom/ModelLayers.FOX Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 06aa: invokestatic net/minecraft/client/model/FoxModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 06ad: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 06b0: pop
        // 06b1: aload 0
        // 06b2: getstatic net/minecraft/client/model/geom/ModelLayers.FOX_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 06b5: invokestatic net/minecraft/client/model/FoxModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 06b8: getstatic net/minecraft/client/model/FoxModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 06bb: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 06be: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 06c1: pop
        // 06c2: aload 0
        // 06c3: getstatic net/minecraft/client/model/geom/ModelLayers.FROG Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 06c6: invokestatic net/minecraft/client/model/FrogModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 06c9: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 06cc: pop
        // 06cd: aload 0
        // 06ce: getstatic net/minecraft/client/model/geom/ModelLayers.FURNACE_MINECART Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 06d1: aload 7
        // 06d3: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 06d6: pop
        // 06d7: aload 0
        // 06d8: getstatic net/minecraft/client/model/geom/ModelLayers.GHAST Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 06db: invokestatic net/minecraft/client/model/GhastModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 06de: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 06e1: pop
        // 06e2: ldc_w 6.0
        // 06e5: invokestatic net/minecraft/client/model/geom/builders/MeshTransformer.scaling (F)Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 06e8: astore 61
        // 06ea: aload 0
        // 06eb: getstatic net/minecraft/client/model/geom/ModelLayers.GIANT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 06ee: aload 1
        // 06ef: aload 61
        // 06f1: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 06f4: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 06f7: pop
        // 06f8: getstatic net/minecraft/client/model/geom/ModelLayers.GIANT_ARMOR Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 06fb: aload 2
        // 06fc: aload 61
        // 06fe: invokedynamic apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Ljava/util/function/Function; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/client/model/geom/LayerDefinitions.lambda$createRoots$6 (Lnet/minecraft/client/model/geom/builders/MeshTransformer;Lnet/minecraft/client/model/geom/builders/LayerDefinition;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;, (Lnet/minecraft/client/model/geom/builders/LayerDefinition;)Lnet/minecraft/client/model/geom/builders/LayerDefinition; ]
        // 0703: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.map (Ljava/util/function/Function;)Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 0706: aload 0
        // 0707: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.putFrom (Lnet/minecraft/client/renderer/entity/ArmorModelSet;Lcom/google/common/collect/ImmutableMap$Builder;)V
        // 070a: aload 0
        // 070b: getstatic net/minecraft/client/model/geom/ModelLayers.GLOW_SQUID Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 070e: aload 58
        // 0710: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0713: pop
        // 0714: aload 0
        // 0715: getstatic net/minecraft/client/model/geom/ModelLayers.GLOW_SQUID_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0718: aload 58
        // 071a: getstatic net/minecraft/client/model/SquidModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 071d: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0720: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0723: pop
        // 0724: aload 0
        // 0725: getstatic net/minecraft/client/model/geom/ModelLayers.GOAT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0728: aload 41
        // 072a: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 072d: pop
        // 072e: aload 0
        // 072f: getstatic net/minecraft/client/model/geom/ModelLayers.GOAT_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0732: aload 41
        // 0734: getstatic net/minecraft/client/model/GoatModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0737: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 073a: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 073d: pop
        // 073e: aload 0
        // 073f: getstatic net/minecraft/client/model/geom/ModelLayers.GUARDIAN Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0742: invokestatic net/minecraft/client/model/GuardianModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0745: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0748: pop
        // 0749: aload 0
        // 074a: getstatic net/minecraft/client/model/geom/ModelLayers.HAPPY_GHAST Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 074d: bipush 0
        // 074e: getstatic net/minecraft/client/model/geom/builders/CubeDeformation.NONE Lnet/minecraft/client/model/geom/builders/CubeDeformation;
        // 0751: invokestatic net/minecraft/client/model/HappyGhastModel.createBodyLayer (ZLnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0754: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0757: pop
        // 0758: aload 0
        // 0759: getstatic net/minecraft/client/model/geom/ModelLayers.HAPPY_GHAST_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 075c: bipush 1
        // 075d: getstatic net/minecraft/client/model/geom/builders/CubeDeformation.NONE Lnet/minecraft/client/model/geom/builders/CubeDeformation;
        // 0760: invokestatic net/minecraft/client/model/HappyGhastModel.createBodyLayer (ZLnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0763: getstatic net/minecraft/client/model/HappyGhastModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0766: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0769: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 076c: pop
        // 076d: aload 0
        // 076e: getstatic net/minecraft/client/model/geom/ModelLayers.HAPPY_GHAST_HARNESS Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0771: bipush 0
        // 0772: invokestatic net/minecraft/client/model/HappyGhastHarnessModel.createHarnessLayer (Z)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0775: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0778: pop
        // 0779: aload 0
        // 077a: getstatic net/minecraft/client/model/geom/ModelLayers.HAPPY_GHAST_BABY_HARNESS Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 077d: bipush 1
        // 077e: invokestatic net/minecraft/client/model/HappyGhastHarnessModel.createHarnessLayer (Z)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0781: getstatic net/minecraft/client/model/HappyGhastModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0784: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0787: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 078a: pop
        // 078b: aload 0
        // 078c: getstatic net/minecraft/client/model/geom/ModelLayers.HAPPY_GHAST_ROPES Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 078f: bipush 0
        // 0790: new net/minecraft/client/model/geom/builders/CubeDeformation
        // 0793: dup
        // 0794: ldc_w 0.2
        // 0797: invokespecial net/minecraft/client/model/geom/builders/CubeDeformation.<init> (F)V
        // 079a: invokestatic net/minecraft/client/model/HappyGhastModel.createBodyLayer (ZLnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 079d: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 07a0: pop
        // 07a1: aload 0
        // 07a2: getstatic net/minecraft/client/model/geom/ModelLayers.HAPPY_GHAST_BABY_ROPES Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 07a5: bipush 1
        // 07a6: new net/minecraft/client/model/geom/builders/CubeDeformation
        // 07a9: dup
        // 07aa: ldc_w 0.2
        // 07ad: invokespecial net/minecraft/client/model/geom/builders/CubeDeformation.<init> (F)V
        // 07b0: invokestatic net/minecraft/client/model/HappyGhastModel.createBodyLayer (ZLnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 07b3: getstatic net/minecraft/client/model/HappyGhastModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 07b6: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 07b9: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 07bc: pop
        // 07bd: aload 0
        // 07be: getstatic net/minecraft/client/model/geom/ModelLayers.HOGLIN Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 07c1: aload 31
        // 07c3: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 07c6: pop
        // 07c7: aload 0
        // 07c8: getstatic net/minecraft/client/model/geom/ModelLayers.HOGLIN_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 07cb: aload 32
        // 07cd: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 07d0: pop
        // 07d1: aload 0
        // 07d2: getstatic net/minecraft/client/model/geom/ModelLayers.HOPPER_MINECART Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 07d5: aload 7
        // 07d7: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 07da: pop
        // 07db: ldc_w 1.1
        // 07de: invokestatic net/minecraft/client/model/geom/builders/MeshTransformer.scaling (F)Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 07e1: astore 62
        // 07e3: aload 0
        // 07e4: getstatic net/minecraft/client/model/geom/ModelLayers.HORSE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 07e7: aload 9
        // 07e9: aload 62
        // 07eb: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 07ee: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 07f1: pop
        // 07f2: aload 0
        // 07f3: getstatic net/minecraft/client/model/geom/ModelLayers.HORSE_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 07f6: aload 10
        // 07f8: aload 62
        // 07fa: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 07fd: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0800: pop
        // 0801: aload 0
        // 0802: getstatic net/minecraft/client/model/geom/ModelLayers.HORSE_ARMOR Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0805: new net/minecraft/client/model/geom/builders/CubeDeformation
        // 0808: dup
        // 0809: ldc_w 0.1
        // 080c: invokespecial net/minecraft/client/model/geom/builders/CubeDeformation.<init> (F)V
        // 080f: invokestatic net/minecraft/client/model/AbstractEquineModel.createBodyMesh (Lnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/model/geom/builders/MeshDefinition;
        // 0812: bipush 64
        // 0814: bipush 64
        // 0816: invokestatic net/minecraft/client/model/geom/builders/LayerDefinition.create (Lnet/minecraft/client/model/geom/builders/MeshDefinition;II)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0819: aload 62
        // 081b: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 081e: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0821: pop
        // 0822: aload 0
        // 0823: getstatic net/minecraft/client/model/geom/ModelLayers.HORSE_BABY_ARMOR Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0826: new net/minecraft/client/model/geom/builders/CubeDeformation
        // 0829: dup
        // 082a: ldc_w 0.1
        // 082d: invokespecial net/minecraft/client/model/geom/builders/CubeDeformation.<init> (F)V
        // 0830: invokestatic net/minecraft/client/model/AbstractEquineModel.createBabyMesh (Lnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/model/geom/builders/MeshDefinition;
        // 0833: bipush 64
        // 0835: bipush 64
        // 0837: invokestatic net/minecraft/client/model/geom/builders/LayerDefinition.create (Lnet/minecraft/client/model/geom/builders/MeshDefinition;II)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 083a: aload 62
        // 083c: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 083f: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0842: pop
        // 0843: aload 0
        // 0844: getstatic net/minecraft/client/model/geom/ModelLayers.HORSE_SADDLE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0847: aload 11
        // 0849: aload 62
        // 084b: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 084e: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0851: pop
        // 0852: aload 0
        // 0853: getstatic net/minecraft/client/model/geom/ModelLayers.HORSE_BABY_SADDLE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0856: aload 12
        // 0858: aload 62
        // 085a: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 085d: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0860: pop
        // 0861: ldc_w 1.0625
        // 0864: invokestatic net/minecraft/client/model/geom/builders/MeshTransformer.scaling (F)Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0867: astore 63
        // 0869: aload 0
        // 086a: getstatic net/minecraft/client/model/geom/ModelLayers.HUSK Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 086d: aload 1
        // 086e: aload 63
        // 0870: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0873: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0876: pop
        // 0877: getstatic net/minecraft/client/model/geom/ModelLayers.HUSK_ARMOR Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 087a: aload 2
        // 087b: aload 63
        // 087d: invokedynamic apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Ljava/util/function/Function; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/client/model/geom/LayerDefinitions.lambda$createRoots$7 (Lnet/minecraft/client/model/geom/builders/MeshTransformer;Lnet/minecraft/client/model/geom/builders/LayerDefinition;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;, (Lnet/minecraft/client/model/geom/builders/LayerDefinition;)Lnet/minecraft/client/model/geom/builders/LayerDefinition; ]
        // 0882: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.map (Ljava/util/function/Function;)Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 0885: aload 0
        // 0886: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.putFrom (Lnet/minecraft/client/renderer/entity/ArmorModelSet;Lcom/google/common/collect/ImmutableMap$Builder;)V
        // 0889: aload 0
        // 088a: getstatic net/minecraft/client/model/geom/ModelLayers.HUSK_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 088d: aload 1
        // 088e: getstatic net/minecraft/client/model/HumanoidModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0891: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0894: aload 63
        // 0896: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0899: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 089c: pop
        // 089d: getstatic net/minecraft/client/model/geom/ModelLayers.HUSK_BABY_ARMOR Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 08a0: aload 3
        // 08a1: aload 63
        // 08a3: invokedynamic apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Ljava/util/function/Function; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/client/model/geom/LayerDefinitions.lambda$createRoots$8 (Lnet/minecraft/client/model/geom/builders/MeshTransformer;Lnet/minecraft/client/model/geom/builders/LayerDefinition;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;, (Lnet/minecraft/client/model/geom/builders/LayerDefinition;)Lnet/minecraft/client/model/geom/builders/LayerDefinition; ]
        // 08a8: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.map (Ljava/util/function/Function;)Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 08ab: aload 0
        // 08ac: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.putFrom (Lnet/minecraft/client/renderer/entity/ArmorModelSet;Lcom/google/common/collect/ImmutableMap$Builder;)V
        // 08af: aload 0
        // 08b0: getstatic net/minecraft/client/model/geom/ModelLayers.ILLUSIONER Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 08b3: aload 14
        // 08b5: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 08b8: pop
        // 08b9: aload 0
        // 08ba: getstatic net/minecraft/client/model/geom/ModelLayers.IRON_GOLEM Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 08bd: invokestatic net/minecraft/client/model/IronGolemModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 08c0: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 08c3: pop
        // 08c4: aload 0
        // 08c5: getstatic net/minecraft/client/model/geom/ModelLayers.LEASH_KNOT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 08c8: invokestatic net/minecraft/client/model/LeashKnotModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 08cb: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 08ce: pop
        // 08cf: aload 0
        // 08d0: getstatic net/minecraft/client/model/geom/ModelLayers.LLAMA Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 08d3: aload 28
        // 08d5: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 08d8: pop
        // 08d9: aload 0
        // 08da: getstatic net/minecraft/client/model/geom/ModelLayers.LLAMA_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 08dd: aload 28
        // 08df: getstatic net/minecraft/client/model/LlamaModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 08e2: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 08e5: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 08e8: pop
        // 08e9: aload 0
        // 08ea: getstatic net/minecraft/client/model/geom/ModelLayers.LLAMA_DECOR Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 08ed: aload 29
        // 08ef: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 08f2: pop
        // 08f3: aload 0
        // 08f4: getstatic net/minecraft/client/model/geom/ModelLayers.LLAMA_BABY_DECOR Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 08f7: aload 29
        // 08f9: getstatic net/minecraft/client/model/LlamaModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 08fc: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 08ff: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0902: pop
        // 0903: aload 0
        // 0904: getstatic net/minecraft/client/model/geom/ModelLayers.LLAMA_SPIT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0907: invokestatic net/minecraft/client/model/LlamaSpitModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 090a: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 090d: pop
        // 090e: aload 0
        // 090f: getstatic net/minecraft/client/model/geom/ModelLayers.MAGMA_CUBE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0912: invokestatic net/minecraft/client/model/LavaSlimeModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0915: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0918: pop
        // 0919: aload 0
        // 091a: getstatic net/minecraft/client/model/geom/ModelLayers.MINECART Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 091d: aload 7
        // 091f: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0922: pop
        // 0923: aload 0
        // 0924: getstatic net/minecraft/client/model/geom/ModelLayers.MOOSHROOM Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0927: aload 17
        // 0929: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 092c: pop
        // 092d: aload 0
        // 092e: getstatic net/minecraft/client/model/geom/ModelLayers.MOOSHROOM_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0931: aload 17
        // 0933: getstatic net/minecraft/client/model/CowModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0936: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0939: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 093c: pop
        // 093d: aload 0
        // 093e: getstatic net/minecraft/client/model/geom/ModelLayers.MULE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0941: ldc_w 0.92
        // 0944: invokestatic net/minecraft/client/model/DonkeyModel.createBodyLayer (F)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0947: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 094a: pop
        // 094b: aload 0
        // 094c: getstatic net/minecraft/client/model/geom/ModelLayers.MULE_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 094f: ldc_w 0.92
        // 0952: invokestatic net/minecraft/client/model/DonkeyModel.createBabyLayer (F)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0955: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0958: pop
        // 0959: aload 0
        // 095a: getstatic net/minecraft/client/model/geom/ModelLayers.MULE_SADDLE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 095d: ldc_w 0.92
        // 0960: bipush 0
        // 0961: invokestatic net/minecraft/client/model/DonkeyModel.createSaddleLayer (FZ)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0964: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0967: pop
        // 0968: aload 0
        // 0969: getstatic net/minecraft/client/model/geom/ModelLayers.MULE_BABY_SADDLE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 096c: ldc_w 0.92
        // 096f: bipush 1
        // 0970: invokestatic net/minecraft/client/model/DonkeyModel.createSaddleLayer (FZ)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0973: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0976: pop
        // 0977: aload 0
        // 0978: getstatic net/minecraft/client/model/geom/ModelLayers.OCELOT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 097b: aload 22
        // 097d: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0980: pop
        // 0981: aload 0
        // 0982: getstatic net/minecraft/client/model/geom/ModelLayers.OCELOT_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0985: aload 23
        // 0987: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 098a: pop
        // 098b: aload 0
        // 098c: getstatic net/minecraft/client/model/geom/ModelLayers.PANDA Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 098f: aload 42
        // 0991: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0994: pop
        // 0995: aload 0
        // 0996: getstatic net/minecraft/client/model/geom/ModelLayers.PANDA_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0999: aload 42
        // 099b: getstatic net/minecraft/client/model/PandaModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 099e: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 09a1: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 09a4: pop
        // 09a5: aload 0
        // 09a6: getstatic net/minecraft/client/model/geom/ModelLayers.PARROT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 09a9: invokestatic net/minecraft/client/model/ParrotModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 09ac: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 09af: pop
        // 09b0: aload 0
        // 09b1: getstatic net/minecraft/client/model/geom/ModelLayers.PHANTOM Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 09b4: invokestatic net/minecraft/client/model/PhantomModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 09b7: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 09ba: pop
        // 09bb: aload 0
        // 09bc: getstatic net/minecraft/client/model/geom/ModelLayers.PIG Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 09bf: aload 43
        // 09c1: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 09c4: pop
        // 09c5: aload 0
        // 09c6: getstatic net/minecraft/client/model/geom/ModelLayers.PIG_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 09c9: aload 43
        // 09cb: getstatic net/minecraft/client/model/PigModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 09ce: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 09d1: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 09d4: pop
        // 09d5: aload 0
        // 09d6: getstatic net/minecraft/client/model/geom/ModelLayers.PIG_SADDLE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 09d9: aload 44
        // 09db: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 09de: pop
        // 09df: aload 0
        // 09e0: getstatic net/minecraft/client/model/geom/ModelLayers.PIG_BABY_SADDLE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 09e3: aload 44
        // 09e5: getstatic net/minecraft/client/model/PigModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 09e8: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 09eb: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 09ee: pop
        // 09ef: aload 0
        // 09f0: getstatic net/minecraft/client/model/geom/ModelLayers.PIGLIN Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 09f3: aload 25
        // 09f5: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 09f8: pop
        // 09f9: getstatic net/minecraft/client/model/geom/ModelLayers.PIGLIN_ARMOR Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 09fc: aload 5
        // 09fe: aload 0
        // 09ff: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.putFrom (Lnet/minecraft/client/renderer/entity/ArmorModelSet;Lcom/google/common/collect/ImmutableMap$Builder;)V
        // 0a02: aload 0
        // 0a03: getstatic net/minecraft/client/model/geom/ModelLayers.PIGLIN_BRUTE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0a06: aload 25
        // 0a08: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0a0b: pop
        // 0a0c: getstatic net/minecraft/client/model/geom/ModelLayers.PIGLIN_BRUTE_ARMOR Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 0a0f: aload 5
        // 0a11: aload 0
        // 0a12: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.putFrom (Lnet/minecraft/client/renderer/entity/ArmorModelSet;Lcom/google/common/collect/ImmutableMap$Builder;)V
        // 0a15: aload 0
        // 0a16: getstatic net/minecraft/client/model/geom/ModelLayers.PIGLIN_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0a19: aload 25
        // 0a1b: getstatic net/minecraft/client/model/HumanoidModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0a1e: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0a21: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0a24: pop
        // 0a25: getstatic net/minecraft/client/model/geom/ModelLayers.PIGLIN_BABY_ARMOR Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 0a28: aload 6
        // 0a2a: aload 0
        // 0a2b: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.putFrom (Lnet/minecraft/client/renderer/entity/ArmorModelSet;Lcom/google/common/collect/ImmutableMap$Builder;)V
        // 0a2e: aload 0
        // 0a2f: getstatic net/minecraft/client/model/geom/ModelLayers.PIGLIN_HEAD Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0a32: aload 26
        // 0a34: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0a37: pop
        // 0a38: aload 0
        // 0a39: getstatic net/minecraft/client/model/geom/ModelLayers.PILLAGER Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0a3c: aload 14
        // 0a3e: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0a41: pop
        // 0a42: aload 0
        // 0a43: getstatic net/minecraft/client/model/geom/ModelLayers.PLAYER Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0a46: getstatic net/minecraft/client/model/geom/builders/CubeDeformation.NONE Lnet/minecraft/client/model/geom/builders/CubeDeformation;
        // 0a49: bipush 0
        // 0a4a: invokestatic net/minecraft/client/model/PlayerModel.createMesh (Lnet/minecraft/client/model/geom/builders/CubeDeformation;Z)Lnet/minecraft/client/model/geom/builders/MeshDefinition;
        // 0a4d: bipush 64
        // 0a4f: bipush 64
        // 0a51: invokestatic net/minecraft/client/model/geom/builders/LayerDefinition.create (Lnet/minecraft/client/model/geom/builders/MeshDefinition;II)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0a54: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0a57: pop
        // 0a58: aload 0
        // 0a59: getstatic net/minecraft/client/model/geom/ModelLayers.PLAYER_EARS Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0a5c: invokestatic net/minecraft/client/model/PlayerEarsModel.createEarsLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0a5f: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0a62: pop
        // 0a63: aload 0
        // 0a64: getstatic net/minecraft/client/model/geom/ModelLayers.PLAYER_CAPE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0a67: invokestatic net/minecraft/client/model/PlayerCapeModel.createCapeLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0a6a: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0a6d: pop
        // 0a6e: aload 0
        // 0a6f: getstatic net/minecraft/client/model/geom/ModelLayers.PLAYER_HEAD Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0a72: aload 27
        // 0a74: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0a77: pop
        // 0a78: getstatic net/minecraft/client/model/geom/ModelLayers.PLAYER_ARMOR Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 0a7b: aload 4
        // 0a7d: aload 0
        // 0a7e: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.putFrom (Lnet/minecraft/client/renderer/entity/ArmorModelSet;Lcom/google/common/collect/ImmutableMap$Builder;)V
        // 0a81: aload 0
        // 0a82: getstatic net/minecraft/client/model/geom/ModelLayers.PLAYER_SLIM Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0a85: getstatic net/minecraft/client/model/geom/builders/CubeDeformation.NONE Lnet/minecraft/client/model/geom/builders/CubeDeformation;
        // 0a88: bipush 1
        // 0a89: invokestatic net/minecraft/client/model/PlayerModel.createMesh (Lnet/minecraft/client/model/geom/builders/CubeDeformation;Z)Lnet/minecraft/client/model/geom/builders/MeshDefinition;
        // 0a8c: bipush 64
        // 0a8e: bipush 64
        // 0a90: invokestatic net/minecraft/client/model/geom/builders/LayerDefinition.create (Lnet/minecraft/client/model/geom/builders/MeshDefinition;II)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0a93: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0a96: pop
        // 0a97: getstatic net/minecraft/client/model/geom/ModelLayers.PLAYER_SLIM_ARMOR Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 0a9a: aload 4
        // 0a9c: aload 0
        // 0a9d: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.putFrom (Lnet/minecraft/client/renderer/entity/ArmorModelSet;Lcom/google/common/collect/ImmutableMap$Builder;)V
        // 0aa0: aload 0
        // 0aa1: getstatic net/minecraft/client/model/geom/ModelLayers.PLAYER_SPIN_ATTACK Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0aa4: invokestatic net/minecraft/client/model/SpinAttackEffectModel.createLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0aa7: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0aaa: pop
        // 0aab: aload 0
        // 0aac: getstatic net/minecraft/client/model/geom/ModelLayers.POLAR_BEAR Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0aaf: bipush 0
        // 0ab0: invokestatic net/minecraft/client/model/PolarBearModel.createBodyLayer (Z)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0ab3: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0ab6: pop
        // 0ab7: aload 0
        // 0ab8: getstatic net/minecraft/client/model/geom/ModelLayers.POLAR_BEAR_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0abb: bipush 1
        // 0abc: invokestatic net/minecraft/client/model/PolarBearModel.createBodyLayer (Z)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0abf: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0ac2: pop
        // 0ac3: aload 0
        // 0ac4: getstatic net/minecraft/client/model/geom/ModelLayers.PUFFERFISH_BIG Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0ac7: invokestatic net/minecraft/client/model/PufferfishBigModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0aca: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0acd: pop
        // 0ace: aload 0
        // 0acf: getstatic net/minecraft/client/model/geom/ModelLayers.PUFFERFISH_MEDIUM Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0ad2: invokestatic net/minecraft/client/model/PufferfishMidModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0ad5: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0ad8: pop
        // 0ad9: aload 0
        // 0ada: getstatic net/minecraft/client/model/geom/ModelLayers.PUFFERFISH_SMALL Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0add: invokestatic net/minecraft/client/model/PufferfishSmallModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0ae0: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0ae3: pop
        // 0ae4: aload 0
        // 0ae5: getstatic net/minecraft/client/model/geom/ModelLayers.RABBIT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0ae8: bipush 0
        // 0ae9: invokestatic net/minecraft/client/model/RabbitModel.createBodyLayer (Z)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0aec: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0aef: pop
        // 0af0: aload 0
        // 0af1: getstatic net/minecraft/client/model/geom/ModelLayers.RABBIT_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0af4: bipush 1
        // 0af5: invokestatic net/minecraft/client/model/RabbitModel.createBodyLayer (Z)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0af8: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0afb: pop
        // 0afc: aload 0
        // 0afd: getstatic net/minecraft/client/model/geom/ModelLayers.RAVAGER Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0b00: invokestatic net/minecraft/client/model/RavagerModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0b03: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0b06: pop
        // 0b07: aload 0
        // 0b08: getstatic net/minecraft/client/model/geom/ModelLayers.SALMON Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0b0b: aload 60
        // 0b0d: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0b10: pop
        // 0b11: aload 0
        // 0b12: getstatic net/minecraft/client/model/geom/ModelLayers.SALMON_SMALL Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0b15: aload 60
        // 0b17: getstatic net/minecraft/client/model/SalmonModel.SMALL_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0b1a: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0b1d: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0b20: pop
        // 0b21: aload 0
        // 0b22: getstatic net/minecraft/client/model/geom/ModelLayers.SALMON_LARGE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0b25: aload 60
        // 0b27: getstatic net/minecraft/client/model/SalmonModel.LARGE_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0b2a: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0b2d: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0b30: pop
        // 0b31: aload 0
        // 0b32: getstatic net/minecraft/client/model/geom/ModelLayers.SHEEP Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0b35: aload 45
        // 0b37: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0b3a: pop
        // 0b3b: aload 0
        // 0b3c: getstatic net/minecraft/client/model/geom/ModelLayers.SHEEP_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0b3f: aload 45
        // 0b41: getstatic net/minecraft/client/model/SheepModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0b44: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0b47: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0b4a: pop
        // 0b4b: aload 0
        // 0b4c: getstatic net/minecraft/client/model/geom/ModelLayers.SHEEP_WOOL Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0b4f: aload 46
        // 0b51: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0b54: pop
        // 0b55: aload 0
        // 0b56: getstatic net/minecraft/client/model/geom/ModelLayers.SHEEP_BABY_WOOL Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0b59: aload 46
        // 0b5b: getstatic net/minecraft/client/model/SheepModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0b5e: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0b61: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0b64: pop
        // 0b65: aload 0
        // 0b66: getstatic net/minecraft/client/model/geom/ModelLayers.SHEEP_WOOL_UNDERCOAT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0b69: aload 45
        // 0b6b: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0b6e: pop
        // 0b6f: aload 0
        // 0b70: getstatic net/minecraft/client/model/geom/ModelLayers.SHEEP_BABY_WOOL_UNDERCOAT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0b73: aload 45
        // 0b75: getstatic net/minecraft/client/model/SheepModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0b78: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0b7b: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0b7e: pop
        // 0b7f: aload 0
        // 0b80: getstatic net/minecraft/client/model/geom/ModelLayers.SHIELD Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0b83: invokestatic net/minecraft/client/model/ShieldModel.createLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0b86: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0b89: pop
        // 0b8a: aload 0
        // 0b8b: getstatic net/minecraft/client/model/geom/ModelLayers.SHULKER Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0b8e: invokestatic net/minecraft/client/model/ShulkerModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0b91: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0b94: pop
        // 0b95: aload 0
        // 0b96: getstatic net/minecraft/client/model/geom/ModelLayers.SHULKER_BOX Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0b99: invokestatic net/minecraft/client/model/ShulkerModel.createBoxLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0b9c: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0b9f: pop
        // 0ba0: aload 0
        // 0ba1: getstatic net/minecraft/client/model/geom/ModelLayers.SHULKER_BULLET Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0ba4: invokestatic net/minecraft/client/model/ShulkerBulletModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0ba7: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0baa: pop
        // 0bab: aload 0
        // 0bac: getstatic net/minecraft/client/model/geom/ModelLayers.SILVERFISH Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0baf: invokestatic net/minecraft/client/model/SilverfishModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0bb2: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0bb5: pop
        // 0bb6: aload 0
        // 0bb7: getstatic net/minecraft/client/model/geom/ModelLayers.SKELETON Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0bba: aload 33
        // 0bbc: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0bbf: pop
        // 0bc0: getstatic net/minecraft/client/model/geom/ModelLayers.SKELETON_ARMOR Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 0bc3: aload 2
        // 0bc4: aload 0
        // 0bc5: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.putFrom (Lnet/minecraft/client/renderer/entity/ArmorModelSet;Lcom/google/common/collect/ImmutableMap$Builder;)V
        // 0bc8: aload 0
        // 0bc9: getstatic net/minecraft/client/model/geom/ModelLayers.SKELETON_HORSE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0bcc: aload 9
        // 0bce: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0bd1: pop
        // 0bd2: aload 0
        // 0bd3: getstatic net/minecraft/client/model/geom/ModelLayers.SKELETON_HORSE_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0bd6: aload 10
        // 0bd8: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0bdb: pop
        // 0bdc: aload 0
        // 0bdd: getstatic net/minecraft/client/model/geom/ModelLayers.SKELETON_HORSE_SADDLE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0be0: aload 11
        // 0be2: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0be5: pop
        // 0be6: aload 0
        // 0be7: getstatic net/minecraft/client/model/geom/ModelLayers.SKELETON_HORSE_BABY_SADDLE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0bea: aload 12
        // 0bec: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0bef: pop
        // 0bf0: aload 0
        // 0bf1: getstatic net/minecraft/client/model/geom/ModelLayers.SKELETON_SKULL Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0bf4: aload 8
        // 0bf6: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0bf9: pop
        // 0bfa: aload 0
        // 0bfb: getstatic net/minecraft/client/model/geom/ModelLayers.SLIME Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0bfe: invokestatic net/minecraft/client/model/SlimeModel.createInnerBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0c01: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0c04: pop
        // 0c05: aload 0
        // 0c06: getstatic net/minecraft/client/model/geom/ModelLayers.SLIME_OUTER Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0c09: invokestatic net/minecraft/client/model/SlimeModel.createOuterBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0c0c: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0c0f: pop
        // 0c10: aload 0
        // 0c11: getstatic net/minecraft/client/model/geom/ModelLayers.SNIFFER Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0c14: aload 47
        // 0c16: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0c19: pop
        // 0c1a: aload 0
        // 0c1b: getstatic net/minecraft/client/model/geom/ModelLayers.SNIFFER_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0c1e: aload 47
        // 0c20: getstatic net/minecraft/client/model/SnifferModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0c23: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0c26: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0c29: pop
        // 0c2a: aload 0
        // 0c2b: getstatic net/minecraft/client/model/geom/ModelLayers.SNOW_GOLEM Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0c2e: invokestatic net/minecraft/client/model/SnowGolemModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0c31: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0c34: pop
        // 0c35: aload 0
        // 0c36: getstatic net/minecraft/client/model/geom/ModelLayers.SPAWNER_MINECART Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0c39: aload 7
        // 0c3b: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0c3e: pop
        // 0c3f: aload 0
        // 0c40: getstatic net/minecraft/client/model/geom/ModelLayers.SPIDER Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0c43: aload 36
        // 0c45: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0c48: pop
        // 0c49: aload 0
        // 0c4a: getstatic net/minecraft/client/model/geom/ModelLayers.SQUID Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0c4d: aload 58
        // 0c4f: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0c52: pop
        // 0c53: aload 0
        // 0c54: getstatic net/minecraft/client/model/geom/ModelLayers.SQUID_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0c57: aload 58
        // 0c59: getstatic net/minecraft/client/model/SquidModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0c5c: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0c5f: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0c62: pop
        // 0c63: aload 0
        // 0c64: getstatic net/minecraft/client/model/geom/ModelLayers.STRAY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0c67: aload 33
        // 0c69: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0c6c: pop
        // 0c6d: getstatic net/minecraft/client/model/geom/ModelLayers.STRAY_ARMOR Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 0c70: aload 2
        // 0c71: aload 0
        // 0c72: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.putFrom (Lnet/minecraft/client/renderer/entity/ArmorModelSet;Lcom/google/common/collect/ImmutableMap$Builder;)V
        // 0c75: aload 0
        // 0c76: getstatic net/minecraft/client/model/geom/ModelLayers.STRAY_OUTER_LAYER Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0c79: new net/minecraft/client/model/geom/builders/CubeDeformation
        // 0c7c: dup
        // 0c7d: ldc_w 0.25
        // 0c80: invokespecial net/minecraft/client/model/geom/builders/CubeDeformation.<init> (F)V
        // 0c83: fconst_0
        // 0c84: invokestatic net/minecraft/client/model/HumanoidModel.createMesh (Lnet/minecraft/client/model/geom/builders/CubeDeformation;F)Lnet/minecraft/client/model/geom/builders/MeshDefinition;
        // 0c87: bipush 64
        // 0c89: bipush 32
        // 0c8b: invokestatic net/minecraft/client/model/geom/builders/LayerDefinition.create (Lnet/minecraft/client/model/geom/builders/MeshDefinition;II)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0c8e: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0c91: pop
        // 0c92: aload 0
        // 0c93: getstatic net/minecraft/client/model/geom/ModelLayers.STRIDER Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0c96: aload 30
        // 0c98: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0c9b: pop
        // 0c9c: aload 0
        // 0c9d: getstatic net/minecraft/client/model/geom/ModelLayers.STRIDER_SADDLE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0ca0: aload 30
        // 0ca2: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0ca5: pop
        // 0ca6: aload 0
        // 0ca7: getstatic net/minecraft/client/model/geom/ModelLayers.STRIDER_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0caa: aload 30
        // 0cac: getstatic net/minecraft/client/model/StriderModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0caf: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0cb2: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0cb5: pop
        // 0cb6: aload 0
        // 0cb7: getstatic net/minecraft/client/model/geom/ModelLayers.STRIDER_BABY_SADDLE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0cba: aload 30
        // 0cbc: getstatic net/minecraft/client/model/StriderModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0cbf: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0cc2: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0cc5: pop
        // 0cc6: aload 0
        // 0cc7: getstatic net/minecraft/client/model/geom/ModelLayers.TADPOLE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0cca: invokestatic net/minecraft/client/model/TadpoleModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0ccd: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0cd0: pop
        // 0cd1: aload 0
        // 0cd2: getstatic net/minecraft/client/model/geom/ModelLayers.TNT_MINECART Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0cd5: aload 7
        // 0cd7: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0cda: pop
        // 0cdb: aload 0
        // 0cdc: getstatic net/minecraft/client/model/geom/ModelLayers.TRADER_LLAMA Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0cdf: aload 28
        // 0ce1: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0ce4: pop
        // 0ce5: aload 0
        // 0ce6: getstatic net/minecraft/client/model/geom/ModelLayers.TRADER_LLAMA_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0ce9: aload 28
        // 0ceb: getstatic net/minecraft/client/model/LlamaModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0cee: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0cf1: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0cf4: pop
        // 0cf5: aload 0
        // 0cf6: getstatic net/minecraft/client/model/geom/ModelLayers.TRIDENT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0cf9: invokestatic net/minecraft/client/model/TridentModel.createLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0cfc: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0cff: pop
        // 0d00: aload 0
        // 0d01: getstatic net/minecraft/client/model/geom/ModelLayers.TROPICAL_FISH_LARGE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0d04: getstatic net/minecraft/client/model/geom/builders/CubeDeformation.NONE Lnet/minecraft/client/model/geom/builders/CubeDeformation;
        // 0d07: invokestatic net/minecraft/client/model/TropicalFishModelB.createBodyLayer (Lnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0d0a: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0d0d: pop
        // 0d0e: aload 0
        // 0d0f: getstatic net/minecraft/client/model/geom/ModelLayers.TROPICAL_FISH_LARGE_PATTERN Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0d12: getstatic net/minecraft/client/model/geom/LayerDefinitions.FISH_PATTERN_DEFORMATION Lnet/minecraft/client/model/geom/builders/CubeDeformation;
        // 0d15: invokestatic net/minecraft/client/model/TropicalFishModelB.createBodyLayer (Lnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0d18: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0d1b: pop
        // 0d1c: aload 0
        // 0d1d: getstatic net/minecraft/client/model/geom/ModelLayers.TROPICAL_FISH_SMALL Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0d20: getstatic net/minecraft/client/model/geom/builders/CubeDeformation.NONE Lnet/minecraft/client/model/geom/builders/CubeDeformation;
        // 0d23: invokestatic net/minecraft/client/model/TropicalFishModelA.createBodyLayer (Lnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0d26: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0d29: pop
        // 0d2a: aload 0
        // 0d2b: getstatic net/minecraft/client/model/geom/ModelLayers.TROPICAL_FISH_SMALL_PATTERN Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0d2e: getstatic net/minecraft/client/model/geom/LayerDefinitions.FISH_PATTERN_DEFORMATION Lnet/minecraft/client/model/geom/builders/CubeDeformation;
        // 0d31: invokestatic net/minecraft/client/model/TropicalFishModelA.createBodyLayer (Lnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0d34: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0d37: pop
        // 0d38: aload 0
        // 0d39: getstatic net/minecraft/client/model/geom/ModelLayers.TURTLE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0d3c: aload 48
        // 0d3e: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0d41: pop
        // 0d42: aload 0
        // 0d43: getstatic net/minecraft/client/model/geom/ModelLayers.TURTLE_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0d46: aload 48
        // 0d48: getstatic net/minecraft/client/model/TurtleModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0d4b: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0d4e: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0d51: pop
        // 0d52: aload 0
        // 0d53: getstatic net/minecraft/client/model/geom/ModelLayers.VEX Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0d56: invokestatic net/minecraft/client/model/VexModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0d59: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0d5c: pop
        // 0d5d: aload 0
        // 0d5e: getstatic net/minecraft/client/model/geom/ModelLayers.VILLAGER Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0d61: aload 34
        // 0d63: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0d66: pop
        // 0d67: aload 0
        // 0d68: getstatic net/minecraft/client/model/geom/ModelLayers.VILLAGER_NO_HAT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0d6b: aload 35
        // 0d6d: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0d70: pop
        // 0d71: aload 0
        // 0d72: getstatic net/minecraft/client/model/geom/ModelLayers.VILLAGER_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0d75: aload 34
        // 0d77: getstatic net/minecraft/client/model/VillagerModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0d7a: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0d7d: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0d80: pop
        // 0d81: aload 0
        // 0d82: getstatic net/minecraft/client/model/geom/ModelLayers.VILLAGER_BABY_NO_HAT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0d85: aload 35
        // 0d87: getstatic net/minecraft/client/model/VillagerModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0d8a: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0d8d: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0d90: pop
        // 0d91: aload 0
        // 0d92: getstatic net/minecraft/client/model/geom/ModelLayers.VINDICATOR Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0d95: aload 14
        // 0d97: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0d9a: pop
        // 0d9b: aload 0
        // 0d9c: getstatic net/minecraft/client/model/geom/ModelLayers.WARDEN Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0d9f: invokestatic net/minecraft/client/model/WardenModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0da2: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0da5: pop
        // 0da6: aload 0
        // 0da7: getstatic net/minecraft/client/model/geom/ModelLayers.WARDEN_TENDRILS Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0daa: invokestatic net/minecraft/client/model/WardenModel.createTendrilsLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0dad: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0db0: pop
        // 0db1: aload 0
        // 0db2: getstatic net/minecraft/client/model/geom/ModelLayers.WARDEN_HEART Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0db5: invokestatic net/minecraft/client/model/WardenModel.createHeartLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0db8: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0dbb: pop
        // 0dbc: aload 0
        // 0dbd: getstatic net/minecraft/client/model/geom/ModelLayers.WARDEN_BIOLUMINESCENT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0dc0: invokestatic net/minecraft/client/model/WardenModel.createBioluminescentLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0dc3: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0dc6: pop
        // 0dc7: aload 0
        // 0dc8: getstatic net/minecraft/client/model/geom/ModelLayers.WARDEN_PULSATING_SPOTS Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0dcb: invokestatic net/minecraft/client/model/WardenModel.createPulsatingSpotsLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0dce: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0dd1: pop
        // 0dd2: aload 0
        // 0dd3: getstatic net/minecraft/client/model/geom/ModelLayers.WARM_COW Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0dd6: aload 49
        // 0dd8: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0ddb: pop
        // 0ddc: aload 0
        // 0ddd: getstatic net/minecraft/client/model/geom/ModelLayers.WARM_COW_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0de0: aload 49
        // 0de2: getstatic net/minecraft/client/model/CowModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0de5: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0de8: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0deb: pop
        // 0dec: aload 0
        // 0ded: getstatic net/minecraft/client/model/geom/ModelLayers.WANDERING_TRADER Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0df0: aload 34
        // 0df2: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0df5: pop
        // 0df6: aload 0
        // 0df7: getstatic net/minecraft/client/model/geom/ModelLayers.WIND_CHARGE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0dfa: invokestatic net/minecraft/client/model/WindChargeModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0dfd: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0e00: pop
        // 0e01: aload 0
        // 0e02: getstatic net/minecraft/client/model/geom/ModelLayers.WITCH Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0e05: invokestatic net/minecraft/client/model/WitchModel.createBodyLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0e08: aload 13
        // 0e0a: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0e0d: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0e10: pop
        // 0e11: aload 0
        // 0e12: getstatic net/minecraft/client/model/geom/ModelLayers.WITHER Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0e15: getstatic net/minecraft/client/model/geom/builders/CubeDeformation.NONE Lnet/minecraft/client/model/geom/builders/CubeDeformation;
        // 0e18: invokestatic net/minecraft/client/model/WitherBossModel.createBodyLayer (Lnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0e1b: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0e1e: pop
        // 0e1f: aload 0
        // 0e20: getstatic net/minecraft/client/model/geom/ModelLayers.WITHER_ARMOR Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0e23: getstatic net/minecraft/client/model/geom/LayerDefinitions.INNER_ARMOR_DEFORMATION Lnet/minecraft/client/model/geom/builders/CubeDeformation;
        // 0e26: invokestatic net/minecraft/client/model/WitherBossModel.createBodyLayer (Lnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0e29: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0e2c: pop
        // 0e2d: aload 0
        // 0e2e: getstatic net/minecraft/client/model/geom/ModelLayers.WITHER_SKULL Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0e31: invokestatic net/minecraft/client/renderer/entity/WitherSkullRenderer.createSkullLayer ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0e34: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0e37: pop
        // 0e38: ldc_w 1.2
        // 0e3b: invokestatic net/minecraft/client/model/geom/builders/MeshTransformer.scaling (F)Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0e3e: astore 64
        // 0e40: aload 0
        // 0e41: getstatic net/minecraft/client/model/geom/ModelLayers.WITHER_SKELETON Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0e44: aload 33
        // 0e46: aload 64
        // 0e48: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0e4b: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0e4e: pop
        // 0e4f: getstatic net/minecraft/client/model/geom/ModelLayers.WITHER_SKELETON_ARMOR Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 0e52: aload 2
        // 0e53: aload 64
        // 0e55: invokedynamic apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Ljava/util/function/Function; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/client/model/geom/LayerDefinitions.lambda$createRoots$9 (Lnet/minecraft/client/model/geom/builders/MeshTransformer;Lnet/minecraft/client/model/geom/builders/LayerDefinition;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;, (Lnet/minecraft/client/model/geom/builders/LayerDefinition;)Lnet/minecraft/client/model/geom/builders/LayerDefinition; ]
        // 0e5a: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.map (Ljava/util/function/Function;)Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 0e5d: aload 0
        // 0e5e: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.putFrom (Lnet/minecraft/client/renderer/entity/ArmorModelSet;Lcom/google/common/collect/ImmutableMap$Builder;)V
        // 0e61: aload 0
        // 0e62: getstatic net/minecraft/client/model/geom/ModelLayers.WITHER_SKELETON_SKULL Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0e65: aload 8
        // 0e67: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0e6a: pop
        // 0e6b: aload 0
        // 0e6c: getstatic net/minecraft/client/model/geom/ModelLayers.WOLF Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0e6f: aload 50
        // 0e71: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0e74: pop
        // 0e75: aload 0
        // 0e76: getstatic net/minecraft/client/model/geom/ModelLayers.WOLF_ARMOR Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0e79: aload 51
        // 0e7b: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0e7e: pop
        // 0e7f: aload 0
        // 0e80: getstatic net/minecraft/client/model/geom/ModelLayers.WOLF_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0e83: aload 50
        // 0e85: getstatic net/minecraft/client/model/WolfModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0e88: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0e8b: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0e8e: pop
        // 0e8f: aload 0
        // 0e90: getstatic net/minecraft/client/model/geom/ModelLayers.WOLF_BABY_ARMOR Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0e93: aload 51
        // 0e95: getstatic net/minecraft/client/model/WolfModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0e98: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0e9b: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0e9e: pop
        // 0e9f: aload 0
        // 0ea0: getstatic net/minecraft/client/model/geom/ModelLayers.ZOGLIN Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0ea3: aload 31
        // 0ea5: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0ea8: pop
        // 0ea9: aload 0
        // 0eaa: getstatic net/minecraft/client/model/geom/ModelLayers.ZOGLIN_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0ead: aload 32
        // 0eaf: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0eb2: pop
        // 0eb3: aload 0
        // 0eb4: getstatic net/minecraft/client/model/geom/ModelLayers.ZOMBIE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0eb7: aload 1
        // 0eb8: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0ebb: pop
        // 0ebc: getstatic net/minecraft/client/model/geom/ModelLayers.ZOMBIE_ARMOR Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 0ebf: aload 2
        // 0ec0: aload 0
        // 0ec1: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.putFrom (Lnet/minecraft/client/renderer/entity/ArmorModelSet;Lcom/google/common/collect/ImmutableMap$Builder;)V
        // 0ec4: aload 0
        // 0ec5: getstatic net/minecraft/client/model/geom/ModelLayers.ZOMBIE_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0ec8: aload 1
        // 0ec9: getstatic net/minecraft/client/model/HumanoidModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0ecc: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0ecf: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0ed2: pop
        // 0ed3: getstatic net/minecraft/client/model/geom/ModelLayers.ZOMBIE_BABY_ARMOR Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 0ed6: aload 3
        // 0ed7: aload 0
        // 0ed8: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.putFrom (Lnet/minecraft/client/renderer/entity/ArmorModelSet;Lcom/google/common/collect/ImmutableMap$Builder;)V
        // 0edb: aload 0
        // 0edc: getstatic net/minecraft/client/model/geom/ModelLayers.ZOMBIE_HEAD Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0edf: aload 27
        // 0ee1: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0ee4: pop
        // 0ee5: aload 0
        // 0ee6: getstatic net/minecraft/client/model/geom/ModelLayers.ZOMBIE_HORSE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0ee9: aload 9
        // 0eeb: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0eee: pop
        // 0eef: aload 0
        // 0ef0: getstatic net/minecraft/client/model/geom/ModelLayers.ZOMBIE_HORSE_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0ef3: aload 10
        // 0ef5: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0ef8: pop
        // 0ef9: aload 0
        // 0efa: getstatic net/minecraft/client/model/geom/ModelLayers.ZOMBIE_HORSE_SADDLE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0efd: aload 11
        // 0eff: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0f02: pop
        // 0f03: aload 0
        // 0f04: getstatic net/minecraft/client/model/geom/ModelLayers.ZOMBIE_HORSE_BABY_SADDLE Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0f07: aload 12
        // 0f09: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0f0c: pop
        // 0f0d: aload 0
        // 0f0e: getstatic net/minecraft/client/model/geom/ModelLayers.ZOMBIE_VILLAGER Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0f11: aload 52
        // 0f13: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0f16: pop
        // 0f17: aload 0
        // 0f18: getstatic net/minecraft/client/model/geom/ModelLayers.ZOMBIE_VILLAGER_NO_HAT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0f1b: aload 53
        // 0f1d: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0f20: pop
        // 0f21: getstatic net/minecraft/client/model/geom/LayerDefinitions.INNER_ARMOR_DEFORMATION Lnet/minecraft/client/model/geom/builders/CubeDeformation;
        // 0f24: getstatic net/minecraft/client/model/geom/LayerDefinitions.OUTER_ARMOR_DEFORMATION Lnet/minecraft/client/model/geom/builders/CubeDeformation;
        // 0f27: invokestatic net/minecraft/client/model/ZombieVillagerModel.createArmorLayerSet (Lnet/minecraft/client/model/geom/builders/CubeDeformation;Lnet/minecraft/client/model/geom/builders/CubeDeformation;)Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 0f2a: astore 65
        // 0f2c: getstatic net/minecraft/client/model/geom/ModelLayers.ZOMBIE_VILLAGER_ARMOR Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 0f2f: aload 65
        // 0f31: aload 0
        // 0f32: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.putFrom (Lnet/minecraft/client/renderer/entity/ArmorModelSet;Lcom/google/common/collect/ImmutableMap$Builder;)V
        // 0f35: aload 0
        // 0f36: getstatic net/minecraft/client/model/geom/ModelLayers.ZOMBIE_VILLAGER_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0f39: aload 52
        // 0f3b: getstatic net/minecraft/client/model/HumanoidModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0f3e: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0f41: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0f44: pop
        // 0f45: aload 0
        // 0f46: getstatic net/minecraft/client/model/geom/ModelLayers.ZOMBIE_VILLAGER_BABY_NO_HAT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0f49: aload 53
        // 0f4b: getstatic net/minecraft/client/model/HumanoidModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0f4e: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0f51: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0f54: pop
        // 0f55: getstatic net/minecraft/client/model/geom/ModelLayers.ZOMBIE_VILLAGER_BABY_ARMOR Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 0f58: aload 65
        // 0f5a: invokedynamic apply ()Ljava/util/function/Function; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/client/model/geom/LayerDefinitions.lambda$createRoots$10 (Lnet/minecraft/client/model/geom/builders/LayerDefinition;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;, (Lnet/minecraft/client/model/geom/builders/LayerDefinition;)Lnet/minecraft/client/model/geom/builders/LayerDefinition; ]
        // 0f5f: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.map (Ljava/util/function/Function;)Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 0f62: aload 0
        // 0f63: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.putFrom (Lnet/minecraft/client/renderer/entity/ArmorModelSet;Lcom/google/common/collect/ImmutableMap$Builder;)V
        // 0f66: aload 0
        // 0f67: getstatic net/minecraft/client/model/geom/ModelLayers.ZOMBIFIED_PIGLIN Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0f6a: aload 25
        // 0f6c: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0f6f: pop
        // 0f70: getstatic net/minecraft/client/model/geom/ModelLayers.ZOMBIFIED_PIGLIN_ARMOR Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 0f73: aload 5
        // 0f75: aload 0
        // 0f76: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.putFrom (Lnet/minecraft/client/renderer/entity/ArmorModelSet;Lcom/google/common/collect/ImmutableMap$Builder;)V
        // 0f79: aload 0
        // 0f7a: getstatic net/minecraft/client/model/geom/ModelLayers.ZOMBIFIED_PIGLIN_BABY Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0f7d: aload 25
        // 0f7f: getstatic net/minecraft/client/model/HumanoidModel.BABY_TRANSFORMER Lnet/minecraft/client/model/geom/builders/MeshTransformer;
        // 0f82: invokevirtual net/minecraft/client/model/geom/builders/LayerDefinition.apply (Lnet/minecraft/client/model/geom/builders/MeshTransformer;)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0f85: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0f88: pop
        // 0f89: getstatic net/minecraft/client/model/geom/ModelLayers.ZOMBIFIED_PIGLIN_BABY_ARMOR Lnet/minecraft/client/renderer/entity/ArmorModelSet;
        // 0f8c: aload 6
        // 0f8e: aload 0
        // 0f8f: invokevirtual net/minecraft/client/renderer/entity/ArmorModelSet.putFrom (Lnet/minecraft/client/renderer/entity/ArmorModelSet;Lcom/google/common/collect/ImmutableMap$Builder;)V
        // 0f92: aload 0
        // 0f93: getstatic net/minecraft/client/model/geom/ModelLayers.BAMBOO_RAFT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0f96: invokestatic net/minecraft/client/model/RaftModel.createRaftModel ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0f99: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0f9c: pop
        // 0f9d: aload 0
        // 0f9e: getstatic net/minecraft/client/model/geom/ModelLayers.BAMBOO_CHEST_RAFT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0fa1: invokestatic net/minecraft/client/model/RaftModel.createChestRaftModel ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0fa4: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0fa7: pop
        // 0fa8: invokestatic net/minecraft/client/model/BoatModel.createBoatModel ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0fab: astore 66
        // 0fad: invokestatic net/minecraft/client/model/BoatModel.createChestBoatModel ()Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 0fb0: astore 67
        // 0fb2: aload 0
        // 0fb3: getstatic net/minecraft/client/model/geom/ModelLayers.OAK_BOAT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0fb6: aload 66
        // 0fb8: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0fbb: pop
        // 0fbc: aload 0
        // 0fbd: getstatic net/minecraft/client/model/geom/ModelLayers.OAK_CHEST_BOAT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0fc0: aload 67
        // 0fc2: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0fc5: pop
        // 0fc6: aload 0
        // 0fc7: getstatic net/minecraft/client/model/geom/ModelLayers.SPRUCE_BOAT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0fca: aload 66
        // 0fcc: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0fcf: pop
        // 0fd0: aload 0
        // 0fd1: getstatic net/minecraft/client/model/geom/ModelLayers.SPRUCE_CHEST_BOAT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0fd4: aload 67
        // 0fd6: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0fd9: pop
        // 0fda: aload 0
        // 0fdb: getstatic net/minecraft/client/model/geom/ModelLayers.BIRCH_BOAT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0fde: aload 66
        // 0fe0: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0fe3: pop
        // 0fe4: aload 0
        // 0fe5: getstatic net/minecraft/client/model/geom/ModelLayers.BIRCH_CHEST_BOAT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0fe8: aload 67
        // 0fea: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0fed: pop
        // 0fee: aload 0
        // 0fef: getstatic net/minecraft/client/model/geom/ModelLayers.JUNGLE_BOAT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0ff2: aload 66
        // 0ff4: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 0ff7: pop
        // 0ff8: aload 0
        // 0ff9: getstatic net/minecraft/client/model/geom/ModelLayers.JUNGLE_CHEST_BOAT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 0ffc: aload 67
        // 0ffe: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1001: pop
        // 1002: aload 0
        // 1003: getstatic net/minecraft/client/model/geom/ModelLayers.ACACIA_BOAT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 1006: aload 66
        // 1008: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 100b: pop
        // 100c: aload 0
        // 100d: getstatic net/minecraft/client/model/geom/ModelLayers.ACACIA_CHEST_BOAT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 1010: aload 67
        // 1012: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1015: pop
        // 1016: aload 0
        // 1017: getstatic net/minecraft/client/model/geom/ModelLayers.CHERRY_BOAT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 101a: aload 66
        // 101c: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 101f: pop
        // 1020: aload 0
        // 1021: getstatic net/minecraft/client/model/geom/ModelLayers.CHERRY_CHEST_BOAT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 1024: aload 67
        // 1026: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1029: pop
        // 102a: aload 0
        // 102b: getstatic net/minecraft/client/model/geom/ModelLayers.DARK_OAK_BOAT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 102e: aload 66
        // 1030: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1033: pop
        // 1034: aload 0
        // 1035: getstatic net/minecraft/client/model/geom/ModelLayers.DARK_OAK_CHEST_BOAT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 1038: aload 67
        // 103a: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 103d: pop
        // 103e: aload 0
        // 103f: getstatic net/minecraft/client/model/geom/ModelLayers.PALE_OAK_BOAT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 1042: aload 66
        // 1044: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1047: pop
        // 1048: aload 0
        // 1049: getstatic net/minecraft/client/model/geom/ModelLayers.PALE_OAK_CHEST_BOAT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 104c: aload 67
        // 104e: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1051: pop
        // 1052: aload 0
        // 1053: getstatic net/minecraft/client/model/geom/ModelLayers.MANGROVE_BOAT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 1056: aload 66
        // 1058: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 105b: pop
        // 105c: aload 0
        // 105d: getstatic net/minecraft/client/model/geom/ModelLayers.MANGROVE_CHEST_BOAT Lnet/minecraft/client/model/geom/ModelLayerLocation;
        // 1060: aload 67
        // 1062: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1065: pop
        // 1066: bipush 1
        // 1067: invokestatic net/minecraft/client/renderer/blockentity/SignRenderer.createSignLayer (Z)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 106a: astore 68
        // 106c: bipush 0
        // 106d: invokestatic net/minecraft/client/renderer/blockentity/SignRenderer.createSignLayer (Z)Lnet/minecraft/client/model/geom/builders/LayerDefinition;
        // 1070: astore 69
        // 1072: invokestatic net/minecraft/world/level/block/state/properties/WoodType.values ()Ljava/util/stream/Stream;
        // 1075: aload 0
        // 1076: aload 68
        // 1078: aload 69
        // 107a: invokedynamic accept (Lcom/google/common/collect/ImmutableMap$Builder;Lnet/minecraft/client/model/geom/builders/LayerDefinition;Lnet/minecraft/client/model/geom/builders/LayerDefinition;)Ljava/util/function/Consumer; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)V, net/minecraft/client/model/geom/LayerDefinitions.lambda$createRoots$11 (Lcom/google/common/collect/ImmutableMap$Builder;Lnet/minecraft/client/model/geom/builders/LayerDefinition;Lnet/minecraft/client/model/geom/builders/LayerDefinition;Lnet/minecraft/world/level/block/state/properties/WoodType;)V, (Lnet/minecraft/world/level/block/state/properties/WoodType;)V ]
        // 107f: invokeinterface java/util/stream/Stream.forEach (Ljava/util/function/Consumer;)V 2
        // 1084: aload 0
        // 1085: invokevirtual com/google/common/collect/ImmutableMap$Builder.build ()Lcom/google/common/collect/ImmutableMap;
        // 1088: astore 70
        // 108a: invokestatic net/minecraft/client/model/geom/ModelLayers.getKnownLocations ()Ljava/util/stream/Stream;
        // 108d: aload 70
        // 108f: invokedynamic test (Lcom/google/common/collect/ImmutableMap;)Ljava/util/function/Predicate; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Z, net/minecraft/client/model/geom/LayerDefinitions.lambda$createRoots$12 (Lcom/google/common/collect/ImmutableMap;Lnet/minecraft/client/model/geom/ModelLayerLocation;)Z, (Lnet/minecraft/client/model/geom/ModelLayerLocation;)Z ]
        // 1094: invokeinterface java/util/stream/Stream.filter (Ljava/util/function/Predicate;)Ljava/util/stream/Stream; 2
        // 1099: invokeinterface java/util/stream/Stream.toList ()Ljava/util/List; 1
        // 109e: astore 71
        // 10a0: aload 71
        // 10a2: invokeinterface java/util/List.isEmpty ()Z 1
        // 10a7: ifne 10bc
        // 10aa: new java/lang/IllegalStateException
        // 10ad: dup
        // 10ae: aload 71
        // 10b0: invokestatic java/lang/String.valueOf (Ljava/lang/Object;)Ljava/lang/String;
        // 10b3: invokedynamic makeConcatWithConstants (Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Missing layer definitions: \u0001" ]
        // 10b8: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 10bb: athrow
        // 10bc: aload 70
        // 10be: areturn
    }
}

