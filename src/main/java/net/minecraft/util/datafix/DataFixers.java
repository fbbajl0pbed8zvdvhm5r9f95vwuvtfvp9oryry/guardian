package net.minecraft.util.datafix;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.DataFixerBuilder;
import com.mojang.datafixers.OpticFinder;
import com.mojang.datafixers.DSL.TypeReference;
import com.mojang.datafixers.DataFixerBuilder.Result;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Dynamic;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.BiFunction;
import java.util.function.UnaryOperator;
import net.minecraft.SharedConstants;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class DataFixers {
    private static final BiFunction<Integer, Schema, Schema> SAME = Schema::new;
    private static final BiFunction<Integer, Schema, Schema> SAME_NAMESPACED = NamespacedSchema::new;
    private static final Result DATA_FIXER = createFixerUpper();
    public static final int BLENDING_VERSION = 4295;

    private DataFixers() {
    }

    public static DataFixer getDataFixer() {
        return DATA_FIXER.fixer();
    }

    private static Result createFixerUpper() {
        DataFixerBuilder dataFixerBuilder = new DataFixerBuilder(SharedConstants.getCurrentVersion().dataVersion().version());
        addFixers(dataFixerBuilder);
        return dataFixerBuilder.build();
    }

    public static CompletableFuture<?> optimize(Set<TypeReference> set) {
        if (set.isEmpty()) {
            return CompletableFuture.completedFuture(null);
        }

        Executor executor = Executors.newSingleThreadExecutor(
            new ThreadFactoryBuilder().setNameFormat("Datafixer Bootstrap").setDaemon(true).setPriority(1).build()
        );
        return DATA_FIXER.optimize(set, executor);
    }

    private static void addFixers(DataFixerBuilder param0) {
        // $VF: Couldn't be decompiled
        // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
        //
        // Bytecode:
        // 0000: aload 0
        // 0001: bipush 99
        // 0003: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V99.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0008: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 000b: pop
        // 000c: aload 0
        // 000d: bipush 100
        // 000f: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V100.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0014: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0017: astore 1
        // 0018: aload 0
        // 0019: new net/minecraft/util/datafix/fixes/EntityEquipmentToArmorAndHandFix
        // 001c: dup
        // 001d: aload 1
        // 001e: invokespecial net/minecraft/util/datafix/fixes/EntityEquipmentToArmorAndHandFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 0021: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0024: aload 0
        // 0025: bipush 101
        // 0027: getstatic net/minecraft/util/datafix/DataFixers.SAME Ljava/util/function/BiFunction;
        // 002a: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 002d: astore 2
        // 002e: aload 0
        // 002f: new net/minecraft/util/datafix/fixes/VillagerSetCanPickUpLootFix
        // 0032: dup
        // 0033: aload 2
        // 0034: invokespecial net/minecraft/util/datafix/fixes/VillagerSetCanPickUpLootFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 0037: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 003a: aload 0
        // 003b: bipush 102
        // 003d: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V102.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0042: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0045: astore 3
        // 0046: aload 0
        // 0047: new net/minecraft/util/datafix/fixes/ItemIdFix
        // 004a: dup
        // 004b: aload 3
        // 004c: bipush 1
        // 004d: invokespecial net/minecraft/util/datafix/fixes/ItemIdFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0050: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0053: aload 0
        // 0054: new net/minecraft/util/datafix/fixes/ItemPotionFix
        // 0057: dup
        // 0058: aload 3
        // 0059: bipush 0
        // 005a: invokespecial net/minecraft/util/datafix/fixes/ItemPotionFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 005d: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0060: aload 0
        // 0061: bipush 105
        // 0063: getstatic net/minecraft/util/datafix/DataFixers.SAME Ljava/util/function/BiFunction;
        // 0066: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0069: astore 4
        // 006b: aload 0
        // 006c: new net/minecraft/util/datafix/fixes/ItemSpawnEggFix
        // 006f: dup
        // 0070: aload 4
        // 0072: bipush 1
        // 0073: invokespecial net/minecraft/util/datafix/fixes/ItemSpawnEggFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0076: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0079: aload 0
        // 007a: bipush 106
        // 007c: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V106.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0081: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0084: astore 5
        // 0086: aload 0
        // 0087: new net/minecraft/util/datafix/fixes/MobSpawnerEntityIdentifiersFix
        // 008a: dup
        // 008b: aload 5
        // 008d: bipush 1
        // 008e: invokespecial net/minecraft/util/datafix/fixes/MobSpawnerEntityIdentifiersFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0091: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0094: aload 0
        // 0095: bipush 107
        // 0097: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V107.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 009c: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 009f: astore 6
        // 00a1: aload 0
        // 00a2: new net/minecraft/util/datafix/fixes/EntityMinecartIdentifiersFix
        // 00a5: dup
        // 00a6: aload 6
        // 00a8: invokespecial net/minecraft/util/datafix/fixes/EntityMinecartIdentifiersFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 00ab: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 00ae: aload 0
        // 00af: bipush 108
        // 00b1: getstatic net/minecraft/util/datafix/DataFixers.SAME Ljava/util/function/BiFunction;
        // 00b4: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 00b7: astore 7
        // 00b9: aload 0
        // 00ba: new net/minecraft/util/datafix/fixes/EntityStringUuidFix
        // 00bd: dup
        // 00be: aload 7
        // 00c0: bipush 1
        // 00c1: invokespecial net/minecraft/util/datafix/fixes/EntityStringUuidFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 00c4: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 00c7: aload 0
        // 00c8: bipush 109
        // 00ca: getstatic net/minecraft/util/datafix/DataFixers.SAME Ljava/util/function/BiFunction;
        // 00cd: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 00d0: astore 8
        // 00d2: aload 0
        // 00d3: new net/minecraft/util/datafix/fixes/EntityHealthFix
        // 00d6: dup
        // 00d7: aload 8
        // 00d9: bipush 1
        // 00da: invokespecial net/minecraft/util/datafix/fixes/EntityHealthFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 00dd: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 00e0: aload 0
        // 00e1: bipush 110
        // 00e3: getstatic net/minecraft/util/datafix/DataFixers.SAME Ljava/util/function/BiFunction;
        // 00e6: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 00e9: astore 9
        // 00eb: aload 0
        // 00ec: new net/minecraft/util/datafix/fixes/EntityHorseSaddleFix
        // 00ef: dup
        // 00f0: aload 9
        // 00f2: bipush 1
        // 00f3: invokespecial net/minecraft/util/datafix/fixes/EntityHorseSaddleFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 00f6: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 00f9: aload 0
        // 00fa: bipush 111
        // 00fc: getstatic net/minecraft/util/datafix/DataFixers.SAME Ljava/util/function/BiFunction;
        // 00ff: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0102: astore 10
        // 0104: aload 0
        // 0105: new net/minecraft/util/datafix/fixes/EntityPaintingItemFrameDirectionFix
        // 0108: dup
        // 0109: aload 10
        // 010b: bipush 1
        // 010c: invokespecial net/minecraft/util/datafix/fixes/EntityPaintingItemFrameDirectionFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 010f: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0112: aload 0
        // 0113: bipush 113
        // 0115: getstatic net/minecraft/util/datafix/DataFixers.SAME Ljava/util/function/BiFunction;
        // 0118: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 011b: astore 11
        // 011d: aload 0
        // 011e: new net/minecraft/util/datafix/fixes/EntityRedundantChanceTagsFix
        // 0121: dup
        // 0122: aload 11
        // 0124: bipush 1
        // 0125: invokespecial net/minecraft/util/datafix/fixes/EntityRedundantChanceTagsFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0128: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 012b: aload 0
        // 012c: sipush 135
        // 012f: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V135.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0134: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0137: astore 12
        // 0139: aload 0
        // 013a: new net/minecraft/util/datafix/fixes/EntityRidingToPassengersFix
        // 013d: dup
        // 013e: aload 12
        // 0140: bipush 1
        // 0141: invokespecial net/minecraft/util/datafix/fixes/EntityRidingToPassengersFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0144: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0147: aload 0
        // 0148: sipush 143
        // 014b: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V143.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0150: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0153: astore 13
        // 0155: aload 0
        // 0156: new net/minecraft/util/datafix/fixes/EntityTippedArrowFix
        // 0159: dup
        // 015a: aload 13
        // 015c: bipush 1
        // 015d: invokespecial net/minecraft/util/datafix/fixes/EntityTippedArrowFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0160: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0163: aload 0
        // 0164: sipush 147
        // 0167: getstatic net/minecraft/util/datafix/DataFixers.SAME Ljava/util/function/BiFunction;
        // 016a: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 016d: astore 14
        // 016f: aload 0
        // 0170: new net/minecraft/util/datafix/fixes/EntityArmorStandSilentFix
        // 0173: dup
        // 0174: aload 14
        // 0176: bipush 1
        // 0177: invokespecial net/minecraft/util/datafix/fixes/EntityArmorStandSilentFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 017a: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 017d: aload 0
        // 017e: sipush 165
        // 0181: getstatic net/minecraft/util/datafix/DataFixers.SAME Ljava/util/function/BiFunction;
        // 0184: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0187: astore 15
        // 0189: aload 0
        // 018a: new net/minecraft/util/datafix/fixes/SignTextStrictJsonFix
        // 018d: dup
        // 018e: aload 15
        // 0190: invokespecial net/minecraft/util/datafix/fixes/SignTextStrictJsonFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 0193: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0196: aload 0
        // 0197: new net/minecraft/util/datafix/fixes/WrittenBookPagesStrictJsonFix
        // 019a: dup
        // 019b: aload 15
        // 019d: invokespecial net/minecraft/util/datafix/fixes/WrittenBookPagesStrictJsonFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 01a0: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 01a3: aload 0
        // 01a4: sipush 501
        // 01a7: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V501.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 01ac: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 01af: astore 16
        // 01b1: aload 0
        // 01b2: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 01b5: dup
        // 01b6: aload 16
        // 01b8: ldc_w "Add 1.10 entities fix"
        // 01bb: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 01be: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 01c1: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 01c4: aload 0
        // 01c5: sipush 502
        // 01c8: getstatic net/minecraft/util/datafix/DataFixers.SAME Ljava/util/function/BiFunction;
        // 01cb: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 01ce: astore 17
        // 01d0: aload 0
        // 01d1: aload 17
        // 01d3: ldc_w "cooked_fished item renamer"
        // 01d6: invokedynamic apply ()Ljava/util/function/Function; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/DataFixers.lambda$addFixers$0 (Ljava/lang/String;)Ljava/lang/String;, (Ljava/lang/String;)Ljava/lang/String; ]
        // 01db: invokestatic net/minecraft/util/datafix/fixes/ItemRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 01de: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 01e1: aload 0
        // 01e2: new net/minecraft/util/datafix/fixes/EntityZombieVillagerTypeFix
        // 01e5: dup
        // 01e6: aload 17
        // 01e8: bipush 0
        // 01e9: invokespecial net/minecraft/util/datafix/fixes/EntityZombieVillagerTypeFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 01ec: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 01ef: aload 0
        // 01f0: sipush 505
        // 01f3: getstatic net/minecraft/util/datafix/DataFixers.SAME Ljava/util/function/BiFunction;
        // 01f6: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 01f9: astore 18
        // 01fb: aload 0
        // 01fc: new net/minecraft/util/datafix/fixes/OptionsForceVBOFix
        // 01ff: dup
        // 0200: aload 18
        // 0202: bipush 0
        // 0203: invokespecial net/minecraft/util/datafix/fixes/OptionsForceVBOFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0206: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0209: aload 0
        // 020a: sipush 700
        // 020d: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V700.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0212: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0215: astore 19
        // 0217: aload 0
        // 0218: new net/minecraft/util/datafix/fixes/EntityElderGuardianSplitFix
        // 021b: dup
        // 021c: aload 19
        // 021e: bipush 1
        // 021f: invokespecial net/minecraft/util/datafix/fixes/EntityElderGuardianSplitFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0222: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0225: aload 0
        // 0226: sipush 701
        // 0229: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V701.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 022e: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0231: astore 20
        // 0233: aload 0
        // 0234: new net/minecraft/util/datafix/fixes/EntitySkeletonSplitFix
        // 0237: dup
        // 0238: aload 20
        // 023a: bipush 1
        // 023b: invokespecial net/minecraft/util/datafix/fixes/EntitySkeletonSplitFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 023e: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0241: aload 0
        // 0242: sipush 702
        // 0245: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V702.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 024a: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 024d: astore 21
        // 024f: aload 0
        // 0250: new net/minecraft/util/datafix/fixes/EntityZombieSplitFix
        // 0253: dup
        // 0254: aload 21
        // 0256: invokespecial net/minecraft/util/datafix/fixes/EntityZombieSplitFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 0259: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 025c: aload 0
        // 025d: sipush 703
        // 0260: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V703.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0265: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0268: astore 22
        // 026a: aload 0
        // 026b: new net/minecraft/util/datafix/fixes/EntityHorseSplitFix
        // 026e: dup
        // 026f: aload 22
        // 0271: bipush 1
        // 0272: invokespecial net/minecraft/util/datafix/fixes/EntityHorseSplitFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0275: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0278: aload 0
        // 0279: sipush 704
        // 027c: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V704.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0281: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0284: astore 23
        // 0286: aload 0
        // 0287: new net/minecraft/util/datafix/fixes/BlockEntityIdFix
        // 028a: dup
        // 028b: aload 23
        // 028d: bipush 1
        // 028e: invokespecial net/minecraft/util/datafix/fixes/BlockEntityIdFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0291: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0294: aload 0
        // 0295: sipush 705
        // 0298: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V705.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 029d: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 02a0: astore 24
        // 02a2: aload 0
        // 02a3: new net/minecraft/util/datafix/fixes/EntityIdFix
        // 02a6: dup
        // 02a7: aload 24
        // 02a9: bipush 1
        // 02aa: invokespecial net/minecraft/util/datafix/fixes/EntityIdFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 02ad: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 02b0: aload 0
        // 02b1: sipush 804
        // 02b4: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 02b7: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 02ba: astore 25
        // 02bc: aload 0
        // 02bd: new net/minecraft/util/datafix/fixes/ItemBannerColorFix
        // 02c0: dup
        // 02c1: aload 25
        // 02c3: bipush 1
        // 02c4: invokespecial net/minecraft/util/datafix/fixes/ItemBannerColorFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 02c7: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 02ca: aload 0
        // 02cb: sipush 806
        // 02ce: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 02d1: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 02d4: astore 26
        // 02d6: aload 0
        // 02d7: new net/minecraft/util/datafix/fixes/ItemWaterPotionFix
        // 02da: dup
        // 02db: aload 26
        // 02dd: bipush 0
        // 02de: invokespecial net/minecraft/util/datafix/fixes/ItemWaterPotionFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 02e1: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 02e4: aload 0
        // 02e5: sipush 808
        // 02e8: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V808.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 02ed: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 02f0: astore 27
        // 02f2: aload 0
        // 02f3: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 02f6: dup
        // 02f7: aload 27
        // 02f9: ldc_w "added shulker box"
        // 02fc: getstatic net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 02ff: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 0302: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0305: aload 0
        // 0306: sipush 808
        // 0309: bipush 1
        // 030a: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 030d: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0310: astore 28
        // 0312: aload 0
        // 0313: new net/minecraft/util/datafix/fixes/EntityShulkerColorFix
        // 0316: dup
        // 0317: aload 28
        // 0319: bipush 0
        // 031a: invokespecial net/minecraft/util/datafix/fixes/EntityShulkerColorFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 031d: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0320: aload 0
        // 0321: sipush 813
        // 0324: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0327: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 032a: astore 29
        // 032c: aload 0
        // 032d: new net/minecraft/util/datafix/fixes/ItemShulkerBoxColorFix
        // 0330: dup
        // 0331: aload 29
        // 0333: bipush 0
        // 0334: invokespecial net/minecraft/util/datafix/fixes/ItemShulkerBoxColorFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0337: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 033a: aload 0
        // 033b: new net/minecraft/util/datafix/fixes/BlockEntityShulkerBoxColorFix
        // 033e: dup
        // 033f: aload 29
        // 0341: bipush 0
        // 0342: invokespecial net/minecraft/util/datafix/fixes/BlockEntityShulkerBoxColorFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0345: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0348: aload 0
        // 0349: sipush 816
        // 034c: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 034f: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0352: astore 30
        // 0354: aload 0
        // 0355: new net/minecraft/util/datafix/fixes/OptionsLowerCaseLanguageFix
        // 0358: dup
        // 0359: aload 30
        // 035b: bipush 0
        // 035c: invokespecial net/minecraft/util/datafix/fixes/OptionsLowerCaseLanguageFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 035f: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0362: aload 0
        // 0363: sipush 820
        // 0366: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0369: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 036c: astore 31
        // 036e: aload 0
        // 036f: aload 31
        // 0371: ldc_w "totem item renamer"
        // 0374: ldc_w "minecraft:totem"
        // 0377: ldc_w "minecraft:totem_of_undying"
        // 037a: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        // 037d: invokestatic net/minecraft/util/datafix/fixes/ItemRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 0380: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0383: aload 0
        // 0384: sipush 1022
        // 0387: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V1022.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 038c: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 038f: astore 32
        // 0391: aload 0
        // 0392: new net/minecraft/util/datafix/fixes/WriteAndReadFix
        // 0395: dup
        // 0396: aload 32
        // 0398: ldc_w "added shoulder entities to players"
        // 039b: getstatic net/minecraft/util/datafix/fixes/References.PLAYER Lcom/mojang/datafixers/DSL$TypeReference;
        // 039e: invokespecial net/minecraft/util/datafix/fixes/WriteAndReadFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 03a1: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 03a4: aload 0
        // 03a5: sipush 1125
        // 03a8: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V1125.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 03ad: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 03b0: astore 33
        // 03b2: aload 0
        // 03b3: new net/minecraft/util/datafix/fixes/ChunkBedBlockEntityInjecterFix
        // 03b6: dup
        // 03b7: aload 33
        // 03b9: bipush 1
        // 03ba: invokespecial net/minecraft/util/datafix/fixes/ChunkBedBlockEntityInjecterFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 03bd: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 03c0: aload 0
        // 03c1: new net/minecraft/util/datafix/fixes/BedItemColorFix
        // 03c4: dup
        // 03c5: aload 33
        // 03c7: bipush 0
        // 03c8: invokespecial net/minecraft/util/datafix/fixes/BedItemColorFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 03cb: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 03ce: aload 0
        // 03cf: sipush 1344
        // 03d2: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 03d5: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 03d8: astore 34
        // 03da: aload 0
        // 03db: new net/minecraft/util/datafix/fixes/OptionsKeyLwjgl3Fix
        // 03de: dup
        // 03df: aload 34
        // 03e1: bipush 0
        // 03e2: invokespecial net/minecraft/util/datafix/fixes/OptionsKeyLwjgl3Fix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 03e5: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 03e8: aload 0
        // 03e9: sipush 1446
        // 03ec: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 03ef: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 03f2: astore 35
        // 03f4: aload 0
        // 03f5: new net/minecraft/util/datafix/fixes/OptionsKeyTranslationFix
        // 03f8: dup
        // 03f9: aload 35
        // 03fb: bipush 0
        // 03fc: invokespecial net/minecraft/util/datafix/fixes/OptionsKeyTranslationFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 03ff: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0402: aload 0
        // 0403: sipush 1450
        // 0406: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0409: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 040c: astore 36
        // 040e: aload 0
        // 040f: new net/minecraft/util/datafix/fixes/BlockStateStructureTemplateFix
        // 0412: dup
        // 0413: aload 36
        // 0415: bipush 0
        // 0416: invokespecial net/minecraft/util/datafix/fixes/BlockStateStructureTemplateFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0419: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 041c: aload 0
        // 041d: sipush 1451
        // 0420: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V1451.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0425: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0428: astore 37
        // 042a: aload 0
        // 042b: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 042e: dup
        // 042f: aload 37
        // 0431: ldc_w "AddTrappedChestFix"
        // 0434: getstatic net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 0437: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 043a: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 043d: aload 0
        // 043e: sipush 1451
        // 0441: bipush 1
        // 0442: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V1451_1.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0447: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 044a: astore 38
        // 044c: aload 0
        // 044d: new net/minecraft/util/datafix/fixes/ChunkPalettedStorageFix
        // 0450: dup
        // 0451: aload 38
        // 0453: bipush 1
        // 0454: invokespecial net/minecraft/util/datafix/fixes/ChunkPalettedStorageFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0457: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 045a: aload 0
        // 045b: sipush 1451
        // 045e: bipush 2
        // 045f: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V1451_2.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0464: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0467: astore 39
        // 0469: aload 0
        // 046a: new net/minecraft/util/datafix/fixes/BlockEntityBlockStateFix
        // 046d: dup
        // 046e: aload 39
        // 0470: bipush 1
        // 0471: invokespecial net/minecraft/util/datafix/fixes/BlockEntityBlockStateFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0474: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0477: aload 0
        // 0478: sipush 1451
        // 047b: bipush 3
        // 047c: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V1451_3.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0481: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0484: astore 40
        // 0486: aload 0
        // 0487: new net/minecraft/util/datafix/fixes/EntityBlockStateFix
        // 048a: dup
        // 048b: aload 40
        // 048d: bipush 1
        // 048e: invokespecial net/minecraft/util/datafix/fixes/EntityBlockStateFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0491: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0494: aload 0
        // 0495: new net/minecraft/util/datafix/fixes/ItemStackMapIdFix
        // 0498: dup
        // 0499: aload 40
        // 049b: bipush 0
        // 049c: invokespecial net/minecraft/util/datafix/fixes/ItemStackMapIdFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 049f: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 04a2: aload 0
        // 04a3: sipush 1451
        // 04a6: bipush 4
        // 04a7: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V1451_4.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 04ac: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 04af: astore 41
        // 04b1: aload 0
        // 04b2: new net/minecraft/util/datafix/fixes/BlockNameFlatteningFix
        // 04b5: dup
        // 04b6: aload 41
        // 04b8: bipush 1
        // 04b9: invokespecial net/minecraft/util/datafix/fixes/BlockNameFlatteningFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 04bc: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 04bf: aload 0
        // 04c0: new net/minecraft/util/datafix/fixes/ItemStackTheFlatteningFix
        // 04c3: dup
        // 04c4: aload 41
        // 04c6: bipush 0
        // 04c7: invokespecial net/minecraft/util/datafix/fixes/ItemStackTheFlatteningFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 04ca: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 04cd: aload 0
        // 04ce: sipush 1451
        // 04d1: bipush 5
        // 04d2: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V1451_5.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 04d7: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 04da: astore 42
        // 04dc: aload 0
        // 04dd: new net/minecraft/util/datafix/fixes/RemoveBlockEntityTagFix
        // 04e0: dup
        // 04e1: aload 42
        // 04e3: ldc_w "minecraft:noteblock"
        // 04e6: ldc_w "minecraft:flower_pot"
        // 04e9: invokestatic java/util/Set.of (Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/Set;
        // 04ec: invokespecial net/minecraft/util/datafix/fixes/RemoveBlockEntityTagFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/util/Set;)V
        // 04ef: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 04f2: aload 0
        // 04f3: new net/minecraft/util/datafix/fixes/ItemStackSpawnEggFix
        // 04f6: dup
        // 04f7: aload 42
        // 04f9: bipush 0
        // 04fa: ldc_w "minecraft:spawn_egg"
        // 04fd: invokespecial net/minecraft/util/datafix/fixes/ItemStackSpawnEggFix.<init> (Lcom/mojang/datafixers/schemas/Schema;ZLjava/lang/String;)V
        // 0500: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0503: aload 0
        // 0504: new net/minecraft/util/datafix/fixes/EntityWolfColorFix
        // 0507: dup
        // 0508: aload 42
        // 050a: bipush 0
        // 050b: invokespecial net/minecraft/util/datafix/fixes/EntityWolfColorFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 050e: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0511: aload 0
        // 0512: new net/minecraft/util/datafix/fixes/BlockEntityBannerColorFix
        // 0515: dup
        // 0516: aload 42
        // 0518: bipush 0
        // 0519: invokespecial net/minecraft/util/datafix/fixes/BlockEntityBannerColorFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 051c: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 051f: aload 0
        // 0520: new net/minecraft/util/datafix/fixes/LevelFlatGeneratorInfoFix
        // 0523: dup
        // 0524: aload 42
        // 0526: bipush 0
        // 0527: invokespecial net/minecraft/util/datafix/fixes/LevelFlatGeneratorInfoFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 052a: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 052d: aload 0
        // 052e: sipush 1451
        // 0531: bipush 6
        // 0533: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V1451_6.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0538: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 053b: astore 43
        // 053d: aload 0
        // 053e: new net/minecraft/util/datafix/fixes/StatsCounterFix
        // 0541: dup
        // 0542: aload 43
        // 0544: bipush 1
        // 0545: invokespecial net/minecraft/util/datafix/fixes/StatsCounterFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0548: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 054b: aload 0
        // 054c: new net/minecraft/util/datafix/fixes/BlockEntityJukeboxFix
        // 054f: dup
        // 0550: aload 43
        // 0552: bipush 0
        // 0553: invokespecial net/minecraft/util/datafix/fixes/BlockEntityJukeboxFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0556: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0559: aload 0
        // 055a: sipush 1451
        // 055d: bipush 7
        // 055f: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0562: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0565: astore 44
        // 0567: aload 0
        // 0568: new net/minecraft/util/datafix/fixes/VillagerTradeFix
        // 056b: dup
        // 056c: aload 44
        // 056e: invokespecial net/minecraft/util/datafix/fixes/VillagerTradeFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 0571: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0574: aload 0
        // 0575: sipush 1456
        // 0578: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 057b: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 057e: astore 45
        // 0580: aload 0
        // 0581: new net/minecraft/util/datafix/fixes/EntityItemFrameDirectionFix
        // 0584: dup
        // 0585: aload 45
        // 0587: bipush 0
        // 0588: invokespecial net/minecraft/util/datafix/fixes/EntityItemFrameDirectionFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 058b: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 058e: aload 0
        // 058f: sipush 1458
        // 0592: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V1458.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0597: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 059a: astore 46
        // 059c: aload 0
        // 059d: new net/minecraft/util/datafix/fixes/EntityCustomNameToComponentFix
        // 05a0: dup
        // 05a1: aload 46
        // 05a3: invokespecial net/minecraft/util/datafix/fixes/EntityCustomNameToComponentFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 05a6: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 05a9: aload 0
        // 05aa: new net/minecraft/util/datafix/fixes/ItemCustomNameToComponentFix
        // 05ad: dup
        // 05ae: aload 46
        // 05b0: invokespecial net/minecraft/util/datafix/fixes/ItemCustomNameToComponentFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 05b3: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 05b6: aload 0
        // 05b7: new net/minecraft/util/datafix/fixes/BlockEntityCustomNameToComponentFix
        // 05ba: dup
        // 05bb: aload 46
        // 05bd: invokespecial net/minecraft/util/datafix/fixes/BlockEntityCustomNameToComponentFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 05c0: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 05c3: aload 0
        // 05c4: sipush 1460
        // 05c7: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V1460.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 05cc: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 05cf: astore 47
        // 05d1: aload 0
        // 05d2: new net/minecraft/util/datafix/fixes/EntityPaintingMotiveFix
        // 05d5: dup
        // 05d6: aload 47
        // 05d8: bipush 0
        // 05d9: invokespecial net/minecraft/util/datafix/fixes/EntityPaintingMotiveFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 05dc: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 05df: aload 0
        // 05e0: sipush 1466
        // 05e3: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V1466.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 05e8: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 05eb: astore 48
        // 05ed: aload 0
        // 05ee: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 05f1: dup
        // 05f2: aload 48
        // 05f4: ldc_w "Add DUMMY block entity"
        // 05f7: getstatic net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 05fa: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 05fd: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0600: aload 0
        // 0601: new net/minecraft/util/datafix/fixes/ChunkToProtochunkFix
        // 0604: dup
        // 0605: aload 48
        // 0607: bipush 1
        // 0608: invokespecial net/minecraft/util/datafix/fixes/ChunkToProtochunkFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 060b: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 060e: aload 0
        // 060f: sipush 1470
        // 0612: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V1470.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0617: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 061a: astore 49
        // 061c: aload 0
        // 061d: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 0620: dup
        // 0621: aload 49
        // 0623: ldc_w "Add 1.13 entities fix"
        // 0626: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 0629: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 062c: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 062f: aload 0
        // 0630: sipush 1474
        // 0633: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0636: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0639: astore 50
        // 063b: aload 0
        // 063c: new net/minecraft/util/datafix/fixes/ColorlessShulkerEntityFix
        // 063f: dup
        // 0640: aload 50
        // 0642: bipush 0
        // 0643: invokespecial net/minecraft/util/datafix/fixes/ColorlessShulkerEntityFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0646: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0649: aload 0
        // 064a: aload 50
        // 064c: ldc_w "Colorless shulker block fixer"
        // 064f: invokedynamic apply ()Ljava/util/function/Function; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/DataFixers.lambda$addFixers$1 (Ljava/lang/String;)Ljava/lang/String;, (Ljava/lang/String;)Ljava/lang/String; ]
        // 0654: invokestatic net/minecraft/util/datafix/fixes/BlockRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 0657: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 065a: aload 0
        // 065b: aload 50
        // 065d: ldc_w "Colorless shulker item fixer"
        // 0660: invokedynamic apply ()Ljava/util/function/Function; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/DataFixers.lambda$addFixers$2 (Ljava/lang/String;)Ljava/lang/String;, (Ljava/lang/String;)Ljava/lang/String; ]
        // 0665: invokestatic net/minecraft/util/datafix/fixes/ItemRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 0668: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 066b: aload 0
        // 066c: sipush 1475
        // 066f: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0672: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0675: astore 51
        // 0677: aload 0
        // 0678: aload 51
        // 067a: ldc_w "Flowing fixer"
        // 067d: ldc_w "minecraft:flowing_water"
        // 0680: ldc_w "minecraft:water"
        // 0683: ldc_w "minecraft:flowing_lava"
        // 0686: ldc_w "minecraft:lava"
        // 0689: invokestatic com/google/common/collect/ImmutableMap.of (Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        // 068c: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 068f: invokestatic net/minecraft/util/datafix/fixes/BlockRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 0692: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0695: aload 0
        // 0696: sipush 1480
        // 0699: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 069c: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 069f: astore 52
        // 06a1: aload 0
        // 06a2: aload 52
        // 06a4: ldc_w "Rename coral blocks"
        // 06a7: getstatic net/minecraft/util/datafix/fixes/RenamedCoralFix.RENAMED_IDS Ljava/util/Map;
        // 06aa: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 06ad: invokestatic net/minecraft/util/datafix/fixes/BlockRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 06b0: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 06b3: aload 0
        // 06b4: aload 52
        // 06b6: ldc_w "Rename coral items"
        // 06b9: getstatic net/minecraft/util/datafix/fixes/RenamedCoralFix.RENAMED_IDS Ljava/util/Map;
        // 06bc: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 06bf: invokestatic net/minecraft/util/datafix/fixes/ItemRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 06c2: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 06c5: aload 0
        // 06c6: sipush 1481
        // 06c9: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V1481.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 06ce: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 06d1: astore 53
        // 06d3: aload 0
        // 06d4: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 06d7: dup
        // 06d8: aload 53
        // 06da: ldc_w "Add conduit"
        // 06dd: getstatic net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 06e0: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 06e3: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 06e6: aload 0
        // 06e7: sipush 1483
        // 06ea: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V1483.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 06ef: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 06f2: astore 54
        // 06f4: aload 0
        // 06f5: new net/minecraft/util/datafix/fixes/EntityPufferfishRenameFix
        // 06f8: dup
        // 06f9: aload 54
        // 06fb: bipush 1
        // 06fc: invokespecial net/minecraft/util/datafix/fixes/EntityPufferfishRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 06ff: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0702: aload 0
        // 0703: aload 54
        // 0705: ldc_w "Rename pufferfish egg item"
        // 0708: getstatic net/minecraft/util/datafix/fixes/EntityPufferfishRenameFix.RENAMED_IDS Ljava/util/Map;
        // 070b: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 070e: invokestatic net/minecraft/util/datafix/fixes/ItemRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 0711: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0714: aload 0
        // 0715: sipush 1484
        // 0718: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 071b: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 071e: astore 55
        // 0720: aload 0
        // 0721: aload 55
        // 0723: ldc_w "Rename seagrass items"
        // 0726: ldc_w "minecraft:sea_grass"
        // 0729: ldc_w "minecraft:seagrass"
        // 072c: ldc_w "minecraft:tall_sea_grass"
        // 072f: ldc_w "minecraft:tall_seagrass"
        // 0732: invokestatic com/google/common/collect/ImmutableMap.of (Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        // 0735: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 0738: invokestatic net/minecraft/util/datafix/fixes/ItemRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 073b: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 073e: aload 0
        // 073f: aload 55
        // 0741: ldc_w "Rename seagrass blocks"
        // 0744: ldc_w "minecraft:sea_grass"
        // 0747: ldc_w "minecraft:seagrass"
        // 074a: ldc_w "minecraft:tall_sea_grass"
        // 074d: ldc_w "minecraft:tall_seagrass"
        // 0750: invokestatic com/google/common/collect/ImmutableMap.of (Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        // 0753: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 0756: invokestatic net/minecraft/util/datafix/fixes/BlockRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 0759: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 075c: aload 0
        // 075d: new net/minecraft/util/datafix/fixes/HeightmapRenamingFix
        // 0760: dup
        // 0761: aload 55
        // 0763: bipush 0
        // 0764: invokespecial net/minecraft/util/datafix/fixes/HeightmapRenamingFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0767: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 076a: aload 0
        // 076b: sipush 1486
        // 076e: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V1486.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0773: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0776: astore 56
        // 0778: aload 0
        // 0779: new net/minecraft/util/datafix/fixes/EntityCodSalmonFix
        // 077c: dup
        // 077d: aload 56
        // 077f: bipush 1
        // 0780: invokespecial net/minecraft/util/datafix/fixes/EntityCodSalmonFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0783: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0786: aload 0
        // 0787: aload 56
        // 0789: ldc_w "Rename cod/salmon egg items"
        // 078c: getstatic net/minecraft/util/datafix/fixes/EntityCodSalmonFix.RENAMED_EGG_IDS Ljava/util/Map;
        // 078f: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 0792: invokestatic net/minecraft/util/datafix/fixes/ItemRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 0795: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0798: aload 0
        // 0799: sipush 1487
        // 079c: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 079f: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 07a2: astore 57
        // 07a4: aload 0
        // 07a5: aload 57
        // 07a7: ldc_w "Rename prismarine_brick(s)_* blocks"
        // 07aa: ldc_w "minecraft:prismarine_bricks_slab"
        // 07ad: ldc_w "minecraft:prismarine_brick_slab"
        // 07b0: ldc_w "minecraft:prismarine_bricks_stairs"
        // 07b3: ldc_w "minecraft:prismarine_brick_stairs"
        // 07b6: invokestatic com/google/common/collect/ImmutableMap.of (Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        // 07b9: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 07bc: invokestatic net/minecraft/util/datafix/fixes/ItemRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 07bf: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 07c2: aload 0
        // 07c3: aload 57
        // 07c5: ldc_w "Rename prismarine_brick(s)_* items"
        // 07c8: ldc_w "minecraft:prismarine_bricks_slab"
        // 07cb: ldc_w "minecraft:prismarine_brick_slab"
        // 07ce: ldc_w "minecraft:prismarine_bricks_stairs"
        // 07d1: ldc_w "minecraft:prismarine_brick_stairs"
        // 07d4: invokestatic com/google/common/collect/ImmutableMap.of (Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        // 07d7: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 07da: invokestatic net/minecraft/util/datafix/fixes/BlockRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 07dd: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 07e0: aload 0
        // 07e1: sipush 1488
        // 07e4: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V1488.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 07e9: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 07ec: astore 58
        // 07ee: aload 0
        // 07ef: aload 58
        // 07f1: ldc_w "Rename kelp/kelptop"
        // 07f4: ldc_w "minecraft:kelp_top"
        // 07f7: ldc_w "minecraft:kelp"
        // 07fa: ldc_w "minecraft:kelp"
        // 07fd: ldc_w "minecraft:kelp_plant"
        // 0800: invokestatic com/google/common/collect/ImmutableMap.of (Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        // 0803: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 0806: invokestatic net/minecraft/util/datafix/fixes/BlockRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 0809: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 080c: aload 0
        // 080d: aload 58
        // 080f: ldc_w "Rename kelptop"
        // 0812: ldc_w "minecraft:kelp_top"
        // 0815: ldc_w "minecraft:kelp"
        // 0818: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        // 081b: invokestatic net/minecraft/util/datafix/fixes/ItemRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 081e: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0821: aload 0
        // 0822: new net/minecraft/util/datafix/DataFixers$1
        // 0825: dup
        // 0826: aload 58
        // 0828: bipush 1
        // 0829: ldc_w "Command block block entity custom name fix"
        // 082c: getstatic net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 082f: ldc_w "minecraft:command_block"
        // 0832: invokespecial net/minecraft/util/datafix/DataFixers$1.<init> (Lcom/mojang/datafixers/schemas/Schema;ZLjava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/lang/String;)V
        // 0835: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0838: aload 0
        // 0839: new net/minecraft/util/datafix/DataFixers$2
        // 083c: dup
        // 083d: aload 58
        // 083f: bipush 0
        // 0840: invokespecial net/minecraft/util/datafix/DataFixers$2.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0843: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0846: aload 0
        // 0847: new net/minecraft/util/datafix/fixes/IglooMetadataRemovalFix
        // 084a: dup
        // 084b: aload 58
        // 084d: bipush 0
        // 084e: invokespecial net/minecraft/util/datafix/fixes/IglooMetadataRemovalFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0851: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0854: aload 0
        // 0855: sipush 1490
        // 0858: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 085b: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 085e: astore 59
        // 0860: aload 0
        // 0861: aload 59
        // 0863: ldc_w "Rename melon_block"
        // 0866: ldc_w "minecraft:melon_block"
        // 0869: ldc_w "minecraft:melon"
        // 086c: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        // 086f: invokestatic net/minecraft/util/datafix/fixes/BlockRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 0872: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0875: aload 0
        // 0876: aload 59
        // 0878: ldc_w "Rename melon_block/melon/speckled_melon"
        // 087b: ldc_w "minecraft:melon_block"
        // 087e: ldc_w "minecraft:melon"
        // 0881: ldc_w "minecraft:melon"
        // 0884: ldc_w "minecraft:melon_slice"
        // 0887: ldc_w "minecraft:speckled_melon"
        // 088a: ldc_w "minecraft:glistering_melon_slice"
        // 088d: invokestatic com/google/common/collect/ImmutableMap.of (Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        // 0890: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 0893: invokestatic net/minecraft/util/datafix/fixes/ItemRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 0896: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0899: aload 0
        // 089a: sipush 1492
        // 089d: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 08a0: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 08a3: astore 60
        // 08a5: aload 0
        // 08a6: new net/minecraft/util/datafix/fixes/ChunkStructuresTemplateRenameFix
        // 08a9: dup
        // 08aa: aload 60
        // 08ac: bipush 0
        // 08ad: invokespecial net/minecraft/util/datafix/fixes/ChunkStructuresTemplateRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 08b0: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 08b3: aload 0
        // 08b4: sipush 1494
        // 08b7: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 08ba: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 08bd: astore 61
        // 08bf: aload 0
        // 08c0: new net/minecraft/util/datafix/fixes/ItemStackEnchantmentNamesFix
        // 08c3: dup
        // 08c4: aload 61
        // 08c6: bipush 0
        // 08c7: invokespecial net/minecraft/util/datafix/fixes/ItemStackEnchantmentNamesFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 08ca: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 08cd: aload 0
        // 08ce: sipush 1496
        // 08d1: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 08d4: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 08d7: astore 62
        // 08d9: aload 0
        // 08da: new net/minecraft/util/datafix/fixes/LeavesFix
        // 08dd: dup
        // 08de: aload 62
        // 08e0: bipush 0
        // 08e1: invokespecial net/minecraft/util/datafix/fixes/LeavesFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 08e4: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 08e7: aload 0
        // 08e8: sipush 1500
        // 08eb: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 08ee: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 08f1: astore 63
        // 08f3: aload 0
        // 08f4: new net/minecraft/util/datafix/fixes/BlockEntityKeepPacked
        // 08f7: dup
        // 08f8: aload 63
        // 08fa: bipush 0
        // 08fb: invokespecial net/minecraft/util/datafix/fixes/BlockEntityKeepPacked.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 08fe: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0901: aload 0
        // 0902: sipush 1501
        // 0905: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0908: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 090b: astore 64
        // 090d: aload 0
        // 090e: new net/minecraft/util/datafix/fixes/AdvancementsFix
        // 0911: dup
        // 0912: aload 64
        // 0914: bipush 0
        // 0915: invokespecial net/minecraft/util/datafix/fixes/AdvancementsFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0918: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 091b: aload 0
        // 091c: sipush 1502
        // 091f: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0922: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0925: astore 65
        // 0927: aload 0
        // 0928: new net/minecraft/util/datafix/fixes/NamespacedTypeRenameFix
        // 092b: dup
        // 092c: aload 65
        // 092e: ldc_w "Recipes fix"
        // 0931: getstatic net/minecraft/util/datafix/fixes/References.RECIPE Lcom/mojang/datafixers/DSL$TypeReference;
        // 0934: getstatic net/minecraft/util/datafix/fixes/RecipesFix.RECIPES Ljava/util/Map;
        // 0937: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 093a: invokespecial net/minecraft/util/datafix/fixes/NamespacedTypeRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/util/function/UnaryOperator;)V
        // 093d: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0940: aload 0
        // 0941: sipush 1506
        // 0944: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0947: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 094a: astore 66
        // 094c: aload 0
        // 094d: new net/minecraft/util/datafix/fixes/LevelDataGeneratorOptionsFix
        // 0950: dup
        // 0951: aload 66
        // 0953: bipush 0
        // 0954: invokespecial net/minecraft/util/datafix/fixes/LevelDataGeneratorOptionsFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0957: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 095a: aload 0
        // 095b: sipush 1510
        // 095e: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V1510.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0963: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0966: astore 67
        // 0968: aload 0
        // 0969: aload 67
        // 096b: ldc_w "Block renamening fix"
        // 096e: getstatic net/minecraft/util/datafix/fixes/EntityTheRenameningFix.RENAMED_BLOCKS Ljava/util/Map;
        // 0971: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 0974: invokestatic net/minecraft/util/datafix/fixes/BlockRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 0977: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 097a: aload 0
        // 097b: aload 67
        // 097d: ldc_w "Item renamening fix"
        // 0980: getstatic net/minecraft/util/datafix/fixes/EntityTheRenameningFix.RENAMED_ITEMS Ljava/util/Map;
        // 0983: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 0986: invokestatic net/minecraft/util/datafix/fixes/ItemRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 0989: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 098c: aload 0
        // 098d: new net/minecraft/util/datafix/fixes/NamespacedTypeRenameFix
        // 0990: dup
        // 0991: aload 67
        // 0993: ldc_w "Recipes renamening fix"
        // 0996: getstatic net/minecraft/util/datafix/fixes/References.RECIPE Lcom/mojang/datafixers/DSL$TypeReference;
        // 0999: getstatic net/minecraft/util/datafix/fixes/RecipesRenameningFix.RECIPES Ljava/util/Map;
        // 099c: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 099f: invokespecial net/minecraft/util/datafix/fixes/NamespacedTypeRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/util/function/UnaryOperator;)V
        // 09a2: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 09a5: aload 0
        // 09a6: new net/minecraft/util/datafix/fixes/EntityTheRenameningFix
        // 09a9: dup
        // 09aa: aload 67
        // 09ac: bipush 1
        // 09ad: invokespecial net/minecraft/util/datafix/fixes/EntityTheRenameningFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 09b0: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 09b3: aload 0
        // 09b4: new net/minecraft/util/datafix/fixes/StatsRenameFix
        // 09b7: dup
        // 09b8: aload 67
        // 09ba: ldc_w "SwimStatsRenameFix"
        // 09bd: ldc_w "minecraft:swim_one_cm"
        // 09c0: ldc_w "minecraft:walk_on_water_one_cm"
        // 09c3: ldc_w "minecraft:dive_one_cm"
        // 09c6: ldc_w "minecraft:walk_under_water_one_cm"
        // 09c9: invokestatic com/google/common/collect/ImmutableMap.of (Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        // 09cc: invokespecial net/minecraft/util/datafix/fixes/StatsRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/Map;)V
        // 09cf: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 09d2: aload 0
        // 09d3: sipush 1514
        // 09d6: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 09d9: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 09dc: astore 68
        // 09de: aload 0
        // 09df: new net/minecraft/util/datafix/fixes/ScoreboardDisplayNameFix
        // 09e2: dup
        // 09e3: aload 68
        // 09e5: ldc_w "ObjectiveDisplayNameFix"
        // 09e8: getstatic net/minecraft/util/datafix/fixes/References.OBJECTIVE Lcom/mojang/datafixers/DSL$TypeReference;
        // 09eb: invokespecial net/minecraft/util/datafix/fixes/ScoreboardDisplayNameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 09ee: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 09f1: aload 0
        // 09f2: new net/minecraft/util/datafix/fixes/ScoreboardDisplayNameFix
        // 09f5: dup
        // 09f6: aload 68
        // 09f8: ldc_w "TeamDisplayNameFix"
        // 09fb: getstatic net/minecraft/util/datafix/fixes/References.TEAM Lcom/mojang/datafixers/DSL$TypeReference;
        // 09fe: invokespecial net/minecraft/util/datafix/fixes/ScoreboardDisplayNameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 0a01: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0a04: aload 0
        // 0a05: new net/minecraft/util/datafix/fixes/ObjectiveRenderTypeFix
        // 0a08: dup
        // 0a09: aload 68
        // 0a0b: invokespecial net/minecraft/util/datafix/fixes/ObjectiveRenderTypeFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 0a0e: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0a11: aload 0
        // 0a12: sipush 1515
        // 0a15: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0a18: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0a1b: astore 69
        // 0a1d: aload 0
        // 0a1e: aload 69
        // 0a20: ldc_w "Rename coral fan blocks"
        // 0a23: getstatic net/minecraft/util/datafix/fixes/RenamedCoralFansFix.RENAMED_IDS Ljava/util/Map;
        // 0a26: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 0a29: invokestatic net/minecraft/util/datafix/fixes/BlockRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 0a2c: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0a2f: aload 0
        // 0a30: sipush 1624
        // 0a33: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0a36: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0a39: astore 70
        // 0a3b: aload 0
        // 0a3c: new net/minecraft/util/datafix/fixes/TrappedChestBlockEntityFix
        // 0a3f: dup
        // 0a40: aload 70
        // 0a42: bipush 0
        // 0a43: invokespecial net/minecraft/util/datafix/fixes/TrappedChestBlockEntityFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0a46: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0a49: aload 0
        // 0a4a: sipush 1800
        // 0a4d: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V1800.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0a52: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0a55: astore 71
        // 0a57: aload 0
        // 0a58: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 0a5b: dup
        // 0a5c: aload 71
        // 0a5e: ldc_w "Added 1.14 mobs fix"
        // 0a61: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 0a64: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 0a67: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0a6a: aload 0
        // 0a6b: aload 71
        // 0a6d: ldc_w "Rename dye items"
        // 0a70: getstatic net/minecraft/util/datafix/fixes/DyeItemRenameFix.RENAMED_IDS Ljava/util/Map;
        // 0a73: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 0a76: invokestatic net/minecraft/util/datafix/fixes/ItemRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 0a79: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0a7c: aload 0
        // 0a7d: sipush 1801
        // 0a80: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V1801.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0a85: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0a88: astore 72
        // 0a8a: aload 0
        // 0a8b: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 0a8e: dup
        // 0a8f: aload 72
        // 0a91: ldc_w "Added Illager Beast"
        // 0a94: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 0a97: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 0a9a: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0a9d: aload 0
        // 0a9e: sipush 1802
        // 0aa1: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0aa4: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0aa7: astore 73
        // 0aa9: aload 0
        // 0aaa: aload 73
        // 0aac: ldc_w "Rename sign blocks & stone slabs"
        // 0aaf: ldc_w "minecraft:stone_slab"
        // 0ab2: ldc_w "minecraft:smooth_stone_slab"
        // 0ab5: ldc_w "minecraft:sign"
        // 0ab8: ldc_w "minecraft:oak_sign"
        // 0abb: ldc_w "minecraft:wall_sign"
        // 0abe: ldc_w "minecraft:oak_wall_sign"
        // 0ac1: invokestatic com/google/common/collect/ImmutableMap.of (Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        // 0ac4: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 0ac7: invokestatic net/minecraft/util/datafix/fixes/BlockRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 0aca: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0acd: aload 0
        // 0ace: aload 73
        // 0ad0: ldc_w "Rename sign item & stone slabs"
        // 0ad3: ldc_w "minecraft:stone_slab"
        // 0ad6: ldc_w "minecraft:smooth_stone_slab"
        // 0ad9: ldc_w "minecraft:sign"
        // 0adc: ldc_w "minecraft:oak_sign"
        // 0adf: invokestatic com/google/common/collect/ImmutableMap.of (Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        // 0ae2: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 0ae5: invokestatic net/minecraft/util/datafix/fixes/ItemRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 0ae8: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0aeb: aload 0
        // 0aec: sipush 1803
        // 0aef: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0af2: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0af5: astore 74
        // 0af7: aload 0
        // 0af8: new net/minecraft/util/datafix/fixes/ItemLoreFix
        // 0afb: dup
        // 0afc: aload 74
        // 0afe: invokespecial net/minecraft/util/datafix/fixes/ItemLoreFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 0b01: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0b04: aload 0
        // 0b05: sipush 1904
        // 0b08: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V1904.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0b0d: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0b10: astore 75
        // 0b12: aload 0
        // 0b13: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 0b16: dup
        // 0b17: aload 75
        // 0b19: ldc_w "Added Cats"
        // 0b1c: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 0b1f: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 0b22: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0b25: aload 0
        // 0b26: new net/minecraft/util/datafix/fixes/EntityCatSplitFix
        // 0b29: dup
        // 0b2a: aload 75
        // 0b2c: bipush 0
        // 0b2d: invokespecial net/minecraft/util/datafix/fixes/EntityCatSplitFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0b30: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0b33: aload 0
        // 0b34: sipush 1905
        // 0b37: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0b3a: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0b3d: astore 76
        // 0b3f: aload 0
        // 0b40: new net/minecraft/util/datafix/fixes/ChunkStatusFix
        // 0b43: dup
        // 0b44: aload 76
        // 0b46: bipush 0
        // 0b47: invokespecial net/minecraft/util/datafix/fixes/ChunkStatusFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0b4a: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0b4d: aload 0
        // 0b4e: sipush 1906
        // 0b51: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V1906.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0b56: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0b59: astore 77
        // 0b5b: aload 0
        // 0b5c: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 0b5f: dup
        // 0b60: aload 77
        // 0b62: ldc_w "Add POI Blocks"
        // 0b65: getstatic net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 0b68: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 0b6b: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0b6e: aload 0
        // 0b6f: sipush 1909
        // 0b72: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V1909.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0b77: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0b7a: astore 78
        // 0b7c: aload 0
        // 0b7d: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 0b80: dup
        // 0b81: aload 78
        // 0b83: ldc_w "Add jigsaw"
        // 0b86: getstatic net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 0b89: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 0b8c: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0b8f: aload 0
        // 0b90: sipush 1911
        // 0b93: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0b96: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0b99: astore 79
        // 0b9b: aload 0
        // 0b9c: new net/minecraft/util/datafix/fixes/ChunkStatusFix2
        // 0b9f: dup
        // 0ba0: aload 79
        // 0ba2: bipush 0
        // 0ba3: invokespecial net/minecraft/util/datafix/fixes/ChunkStatusFix2.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0ba6: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0ba9: aload 0
        // 0baa: sipush 1914
        // 0bad: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0bb0: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0bb3: astore 80
        // 0bb5: aload 0
        // 0bb6: new net/minecraft/util/datafix/fixes/WeaponSmithChestLootTableFix
        // 0bb9: dup
        // 0bba: aload 80
        // 0bbc: bipush 0
        // 0bbd: invokespecial net/minecraft/util/datafix/fixes/WeaponSmithChestLootTableFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0bc0: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0bc3: aload 0
        // 0bc4: sipush 1917
        // 0bc7: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0bca: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0bcd: astore 81
        // 0bcf: aload 0
        // 0bd0: new net/minecraft/util/datafix/fixes/CatTypeFix
        // 0bd3: dup
        // 0bd4: aload 81
        // 0bd6: bipush 0
        // 0bd7: invokespecial net/minecraft/util/datafix/fixes/CatTypeFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0bda: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0bdd: aload 0
        // 0bde: sipush 1918
        // 0be1: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0be4: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0be7: astore 82
        // 0be9: aload 0
        // 0bea: new net/minecraft/util/datafix/fixes/VillagerDataFix
        // 0bed: dup
        // 0bee: aload 82
        // 0bf0: ldc_w "minecraft:villager"
        // 0bf3: invokespecial net/minecraft/util/datafix/fixes/VillagerDataFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;)V
        // 0bf6: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0bf9: aload 0
        // 0bfa: new net/minecraft/util/datafix/fixes/VillagerDataFix
        // 0bfd: dup
        // 0bfe: aload 82
        // 0c00: ldc_w "minecraft:zombie_villager"
        // 0c03: invokespecial net/minecraft/util/datafix/fixes/VillagerDataFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;)V
        // 0c06: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0c09: aload 0
        // 0c0a: sipush 1920
        // 0c0d: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V1920.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0c12: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0c15: astore 83
        // 0c17: aload 0
        // 0c18: new net/minecraft/util/datafix/fixes/NewVillageFix
        // 0c1b: dup
        // 0c1c: aload 83
        // 0c1e: bipush 0
        // 0c1f: invokespecial net/minecraft/util/datafix/fixes/NewVillageFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0c22: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0c25: aload 0
        // 0c26: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 0c29: dup
        // 0c2a: aload 83
        // 0c2c: ldc_w "Add campfire"
        // 0c2f: getstatic net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 0c32: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 0c35: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0c38: aload 0
        // 0c39: sipush 1925
        // 0c3c: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0c3f: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0c42: astore 84
        // 0c44: aload 0
        // 0c45: new net/minecraft/util/datafix/fixes/MapIdFix
        // 0c48: dup
        // 0c49: aload 84
        // 0c4b: invokespecial net/minecraft/util/datafix/fixes/MapIdFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 0c4e: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0c51: aload 0
        // 0c52: sipush 1928
        // 0c55: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V1928.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0c5a: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0c5d: astore 85
        // 0c5f: aload 0
        // 0c60: new net/minecraft/util/datafix/fixes/EntityRavagerRenameFix
        // 0c63: dup
        // 0c64: aload 85
        // 0c66: bipush 1
        // 0c67: invokespecial net/minecraft/util/datafix/fixes/EntityRavagerRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0c6a: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0c6d: aload 0
        // 0c6e: aload 85
        // 0c70: ldc_w "Rename ravager egg item"
        // 0c73: getstatic net/minecraft/util/datafix/fixes/EntityRavagerRenameFix.RENAMED_IDS Ljava/util/Map;
        // 0c76: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 0c79: invokestatic net/minecraft/util/datafix/fixes/ItemRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 0c7c: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0c7f: aload 0
        // 0c80: sipush 1929
        // 0c83: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V1929.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0c88: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0c8b: astore 86
        // 0c8d: aload 0
        // 0c8e: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 0c91: dup
        // 0c92: aload 86
        // 0c94: ldc_w "Add Wandering Trader and Trader Llama"
        // 0c97: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 0c9a: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 0c9d: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0ca0: aload 0
        // 0ca1: sipush 1931
        // 0ca4: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V1931.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0ca9: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0cac: astore 87
        // 0cae: aload 0
        // 0caf: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 0cb2: dup
        // 0cb3: aload 87
        // 0cb5: ldc_w "Added Fox"
        // 0cb8: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 0cbb: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 0cbe: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0cc1: aload 0
        // 0cc2: sipush 1936
        // 0cc5: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0cc8: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0ccb: astore 88
        // 0ccd: aload 0
        // 0cce: new net/minecraft/util/datafix/fixes/OptionsAddTextBackgroundFix
        // 0cd1: dup
        // 0cd2: aload 88
        // 0cd4: bipush 0
        // 0cd5: invokespecial net/minecraft/util/datafix/fixes/OptionsAddTextBackgroundFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0cd8: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0cdb: aload 0
        // 0cdc: sipush 1946
        // 0cdf: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0ce2: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0ce5: astore 89
        // 0ce7: aload 0
        // 0ce8: new net/minecraft/util/datafix/fixes/ReorganizePoi
        // 0ceb: dup
        // 0cec: aload 89
        // 0cee: bipush 0
        // 0cef: invokespecial net/minecraft/util/datafix/fixes/ReorganizePoi.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0cf2: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0cf5: aload 0
        // 0cf6: sipush 1948
        // 0cf9: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0cfc: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0cff: astore 90
        // 0d01: aload 0
        // 0d02: new net/minecraft/util/datafix/fixes/OminousBannerRenameFix
        // 0d05: dup
        // 0d06: aload 90
        // 0d08: invokespecial net/minecraft/util/datafix/fixes/OminousBannerRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 0d0b: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0d0e: aload 0
        // 0d0f: sipush 1953
        // 0d12: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0d15: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0d18: astore 91
        // 0d1a: aload 0
        // 0d1b: new net/minecraft/util/datafix/fixes/OminousBannerBlockEntityRenameFix
        // 0d1e: dup
        // 0d1f: aload 91
        // 0d21: bipush 0
        // 0d22: invokespecial net/minecraft/util/datafix/fixes/OminousBannerBlockEntityRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0d25: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0d28: aload 0
        // 0d29: sipush 1955
        // 0d2c: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0d2f: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0d32: astore 92
        // 0d34: aload 0
        // 0d35: new net/minecraft/util/datafix/fixes/VillagerRebuildLevelAndXpFix
        // 0d38: dup
        // 0d39: aload 92
        // 0d3b: bipush 0
        // 0d3c: invokespecial net/minecraft/util/datafix/fixes/VillagerRebuildLevelAndXpFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0d3f: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0d42: aload 0
        // 0d43: new net/minecraft/util/datafix/fixes/ZombieVillagerRebuildXpFix
        // 0d46: dup
        // 0d47: aload 92
        // 0d49: bipush 0
        // 0d4a: invokespecial net/minecraft/util/datafix/fixes/ZombieVillagerRebuildXpFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0d4d: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0d50: aload 0
        // 0d51: sipush 1961
        // 0d54: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0d57: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0d5a: astore 93
        // 0d5c: aload 0
        // 0d5d: new net/minecraft/util/datafix/fixes/ChunkLightRemoveFix
        // 0d60: dup
        // 0d61: aload 93
        // 0d63: bipush 0
        // 0d64: invokespecial net/minecraft/util/datafix/fixes/ChunkLightRemoveFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0d67: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0d6a: aload 0
        // 0d6b: sipush 1963
        // 0d6e: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0d71: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0d74: astore 94
        // 0d76: aload 0
        // 0d77: new net/minecraft/util/datafix/fixes/RemoveGolemGossipFix
        // 0d7a: dup
        // 0d7b: aload 94
        // 0d7d: bipush 0
        // 0d7e: invokespecial net/minecraft/util/datafix/fixes/RemoveGolemGossipFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0d81: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0d84: aload 0
        // 0d85: sipush 2100
        // 0d88: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V2100.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0d8d: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0d90: astore 95
        // 0d92: aload 0
        // 0d93: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 0d96: dup
        // 0d97: aload 95
        // 0d99: ldc_w "Added Bee and Bee Stinger"
        // 0d9c: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 0d9f: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 0da2: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0da5: aload 0
        // 0da6: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 0da9: dup
        // 0daa: aload 95
        // 0dac: ldc_w "Add beehive"
        // 0daf: getstatic net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 0db2: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 0db5: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0db8: aload 0
        // 0db9: new net/minecraft/util/datafix/fixes/NamespacedTypeRenameFix
        // 0dbc: dup
        // 0dbd: aload 95
        // 0dbf: ldc_w "Rename sugar recipe"
        // 0dc2: getstatic net/minecraft/util/datafix/fixes/References.RECIPE Lcom/mojang/datafixers/DSL$TypeReference;
        // 0dc5: ldc_w "minecraft:sugar"
        // 0dc8: ldc_w "minecraft:sugar_from_sugar_cane"
        // 0dcb: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        // 0dce: invokespecial net/minecraft/util/datafix/fixes/NamespacedTypeRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/util/function/UnaryOperator;)V
        // 0dd1: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0dd4: aload 0
        // 0dd5: new net/minecraft/util/datafix/fixes/AdvancementsRenameFix
        // 0dd8: dup
        // 0dd9: aload 95
        // 0ddb: bipush 0
        // 0ddc: ldc_w "Rename sugar recipe advancement"
        // 0ddf: ldc_w "minecraft:recipes/misc/sugar"
        // 0de2: ldc_w "minecraft:recipes/misc/sugar_from_sugar_cane"
        // 0de5: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        // 0de8: invokespecial net/minecraft/util/datafix/fixes/AdvancementsRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;ZLjava/lang/String;Ljava/util/function/Function;)V
        // 0deb: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0dee: aload 0
        // 0def: sipush 2202
        // 0df2: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0df5: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0df8: astore 96
        // 0dfa: aload 0
        // 0dfb: new net/minecraft/util/datafix/fixes/ChunkBiomeFix
        // 0dfe: dup
        // 0dff: aload 96
        // 0e01: bipush 0
        // 0e02: invokespecial net/minecraft/util/datafix/fixes/ChunkBiomeFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0e05: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0e08: aload 0
        // 0e09: sipush 2209
        // 0e0c: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0e0f: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0e12: astore 97
        // 0e14: ldc_w "minecraft:bee_hive"
        // 0e17: ldc_w "minecraft:beehive"
        // 0e1a: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        // 0e1d: astore 98
        // 0e1f: aload 0
        // 0e20: aload 97
        // 0e22: ldc_w "Rename bee_hive item to beehive"
        // 0e25: aload 98
        // 0e27: invokestatic net/minecraft/util/datafix/fixes/ItemRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 0e2a: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0e2d: aload 0
        // 0e2e: new net/minecraft/util/datafix/fixes/PoiTypeRenameFix
        // 0e31: dup
        // 0e32: aload 97
        // 0e34: ldc_w "Rename bee_hive poi to beehive"
        // 0e37: aload 98
        // 0e39: invokespecial net/minecraft/util/datafix/fixes/PoiTypeRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)V
        // 0e3c: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0e3f: aload 0
        // 0e40: aload 97
        // 0e42: ldc_w "Rename bee_hive block to beehive"
        // 0e45: aload 98
        // 0e47: invokestatic net/minecraft/util/datafix/fixes/BlockRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 0e4a: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0e4d: aload 0
        // 0e4e: sipush 2211
        // 0e51: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0e54: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0e57: astore 99
        // 0e59: aload 0
        // 0e5a: new net/minecraft/util/datafix/fixes/StructureReferenceCountFix
        // 0e5d: dup
        // 0e5e: aload 99
        // 0e60: bipush 0
        // 0e61: invokespecial net/minecraft/util/datafix/fixes/StructureReferenceCountFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0e64: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0e67: aload 0
        // 0e68: sipush 2218
        // 0e6b: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0e6e: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0e71: astore 100
        // 0e73: aload 0
        // 0e74: new net/minecraft/util/datafix/fixes/ForcePoiRebuild
        // 0e77: dup
        // 0e78: aload 100
        // 0e7a: bipush 0
        // 0e7b: invokespecial net/minecraft/util/datafix/fixes/ForcePoiRebuild.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0e7e: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0e81: aload 0
        // 0e82: sipush 2501
        // 0e85: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V2501.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0e8a: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0e8d: astore 101
        // 0e8f: aload 0
        // 0e90: new net/minecraft/util/datafix/fixes/FurnaceRecipeFix
        // 0e93: dup
        // 0e94: aload 101
        // 0e96: bipush 1
        // 0e97: invokespecial net/minecraft/util/datafix/fixes/FurnaceRecipeFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0e9a: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0e9d: aload 0
        // 0e9e: sipush 2502
        // 0ea1: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V2502.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0ea6: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0ea9: astore 102
        // 0eab: aload 0
        // 0eac: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 0eaf: dup
        // 0eb0: aload 102
        // 0eb2: ldc_w "Added Hoglin"
        // 0eb5: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 0eb8: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 0ebb: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0ebe: aload 0
        // 0ebf: sipush 2503
        // 0ec2: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0ec5: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0ec8: astore 103
        // 0eca: aload 0
        // 0ecb: new net/minecraft/util/datafix/fixes/WallPropertyFix
        // 0ece: dup
        // 0ecf: aload 103
        // 0ed1: bipush 0
        // 0ed2: invokespecial net/minecraft/util/datafix/fixes/WallPropertyFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 0ed5: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0ed8: aload 0
        // 0ed9: new net/minecraft/util/datafix/fixes/AdvancementsRenameFix
        // 0edc: dup
        // 0edd: aload 103
        // 0edf: bipush 0
        // 0ee0: ldc_w "Composter category change"
        // 0ee3: ldc_w "minecraft:recipes/misc/composter"
        // 0ee6: ldc_w "minecraft:recipes/decorations/composter"
        // 0ee9: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        // 0eec: invokespecial net/minecraft/util/datafix/fixes/AdvancementsRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;ZLjava/lang/String;Ljava/util/function/Function;)V
        // 0eef: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0ef2: aload 0
        // 0ef3: sipush 2505
        // 0ef6: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V2505.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0efb: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0efe: astore 104
        // 0f00: aload 0
        // 0f01: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 0f04: dup
        // 0f05: aload 104
        // 0f07: ldc_w "Added Piglin"
        // 0f0a: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 0f0d: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 0f10: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0f13: aload 0
        // 0f14: new net/minecraft/util/datafix/fixes/MemoryExpiryDataFix
        // 0f17: dup
        // 0f18: aload 104
        // 0f1a: ldc_w "minecraft:villager"
        // 0f1d: invokespecial net/minecraft/util/datafix/fixes/MemoryExpiryDataFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;)V
        // 0f20: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0f23: aload 0
        // 0f24: sipush 2508
        // 0f27: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0f2a: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0f2d: astore 105
        // 0f2f: aload 0
        // 0f30: aload 105
        // 0f32: ldc_w "Renamed fungi items to fungus"
        // 0f35: ldc_w "minecraft:warped_fungi"
        // 0f38: ldc_w "minecraft:warped_fungus"
        // 0f3b: ldc_w "minecraft:crimson_fungi"
        // 0f3e: ldc_w "minecraft:crimson_fungus"
        // 0f41: invokestatic com/google/common/collect/ImmutableMap.of (Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        // 0f44: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 0f47: invokestatic net/minecraft/util/datafix/fixes/ItemRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 0f4a: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0f4d: aload 0
        // 0f4e: aload 105
        // 0f50: ldc_w "Renamed fungi blocks to fungus"
        // 0f53: ldc_w "minecraft:warped_fungi"
        // 0f56: ldc_w "minecraft:warped_fungus"
        // 0f59: ldc_w "minecraft:crimson_fungi"
        // 0f5c: ldc_w "minecraft:crimson_fungus"
        // 0f5f: invokestatic com/google/common/collect/ImmutableMap.of (Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        // 0f62: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 0f65: invokestatic net/minecraft/util/datafix/fixes/BlockRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 0f68: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0f6b: aload 0
        // 0f6c: sipush 2509
        // 0f6f: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V2509.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0f74: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0f77: astore 106
        // 0f79: aload 0
        // 0f7a: new net/minecraft/util/datafix/fixes/EntityZombifiedPiglinRenameFix
        // 0f7d: dup
        // 0f7e: aload 106
        // 0f80: invokespecial net/minecraft/util/datafix/fixes/EntityZombifiedPiglinRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 0f83: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0f86: aload 0
        // 0f87: aload 106
        // 0f89: ldc_w "Rename zombie pigman egg item"
        // 0f8c: getstatic net/minecraft/util/datafix/fixes/EntityZombifiedPiglinRenameFix.RENAMED_IDS Ljava/util/Map;
        // 0f8f: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 0f92: invokestatic net/minecraft/util/datafix/fixes/ItemRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 0f95: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0f98: aload 0
        // 0f99: sipush 2511
        // 0f9c: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0f9f: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0fa2: astore 107
        // 0fa4: aload 0
        // 0fa5: new net/minecraft/util/datafix/fixes/EntityProjectileOwnerFix
        // 0fa8: dup
        // 0fa9: aload 107
        // 0fab: invokespecial net/minecraft/util/datafix/fixes/EntityProjectileOwnerFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 0fae: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0fb1: aload 0
        // 0fb2: sipush 2511
        // 0fb5: bipush 1
        // 0fb6: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V2511_1.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 0fbb: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0fbe: astore 108
        // 0fc0: aload 0
        // 0fc1: new net/minecraft/util/datafix/fixes/NamedEntityConvertUncheckedFix
        // 0fc4: dup
        // 0fc5: aload 108
        // 0fc7: ldc_w "SplashPotionItemFieldRenameFix"
        // 0fca: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 0fcd: ldc_w "minecraft:potion"
        // 0fd0: invokespecial net/minecraft/util/datafix/fixes/NamedEntityConvertUncheckedFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/lang/String;)V
        // 0fd3: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0fd6: aload 0
        // 0fd7: sipush 2514
        // 0fda: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 0fdd: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 0fe0: astore 109
        // 0fe2: aload 0
        // 0fe3: new net/minecraft/util/datafix/fixes/EntityUUIDFix
        // 0fe6: dup
        // 0fe7: aload 109
        // 0fe9: invokespecial net/minecraft/util/datafix/fixes/EntityUUIDFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 0fec: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0fef: aload 0
        // 0ff0: new net/minecraft/util/datafix/fixes/BlockEntityUUIDFix
        // 0ff3: dup
        // 0ff4: aload 109
        // 0ff6: invokespecial net/minecraft/util/datafix/fixes/BlockEntityUUIDFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 0ff9: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 0ffc: aload 0
        // 0ffd: new net/minecraft/util/datafix/fixes/PlayerUUIDFix
        // 1000: dup
        // 1001: aload 109
        // 1003: invokespecial net/minecraft/util/datafix/fixes/PlayerUUIDFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 1006: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1009: aload 0
        // 100a: new net/minecraft/util/datafix/fixes/LevelUUIDFix
        // 100d: dup
        // 100e: aload 109
        // 1010: invokespecial net/minecraft/util/datafix/fixes/LevelUUIDFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 1013: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1016: aload 0
        // 1017: new net/minecraft/util/datafix/fixes/SavedDataUUIDFix
        // 101a: dup
        // 101b: aload 109
        // 101d: invokespecial net/minecraft/util/datafix/fixes/SavedDataUUIDFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 1020: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1023: aload 0
        // 1024: new net/minecraft/util/datafix/fixes/ItemStackUUIDFix
        // 1027: dup
        // 1028: aload 109
        // 102a: invokespecial net/minecraft/util/datafix/fixes/ItemStackUUIDFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 102d: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1030: aload 0
        // 1031: sipush 2516
        // 1034: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1037: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 103a: astore 110
        // 103c: aload 0
        // 103d: new net/minecraft/util/datafix/fixes/GossipUUIDFix
        // 1040: dup
        // 1041: aload 110
        // 1043: ldc_w "minecraft:villager"
        // 1046: invokespecial net/minecraft/util/datafix/fixes/GossipUUIDFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;)V
        // 1049: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 104c: aload 0
        // 104d: new net/minecraft/util/datafix/fixes/GossipUUIDFix
        // 1050: dup
        // 1051: aload 110
        // 1053: ldc_w "minecraft:zombie_villager"
        // 1056: invokespecial net/minecraft/util/datafix/fixes/GossipUUIDFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;)V
        // 1059: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 105c: aload 0
        // 105d: sipush 2518
        // 1060: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1063: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1066: astore 111
        // 1068: aload 0
        // 1069: new net/minecraft/util/datafix/fixes/JigsawPropertiesFix
        // 106c: dup
        // 106d: aload 111
        // 106f: bipush 0
        // 1070: invokespecial net/minecraft/util/datafix/fixes/JigsawPropertiesFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 1073: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1076: aload 0
        // 1077: new net/minecraft/util/datafix/fixes/JigsawRotationFix
        // 107a: dup
        // 107b: aload 111
        // 107d: invokespecial net/minecraft/util/datafix/fixes/JigsawRotationFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 1080: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1083: aload 0
        // 1084: sipush 2519
        // 1087: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V2519.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 108c: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 108f: astore 112
        // 1091: aload 0
        // 1092: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 1095: dup
        // 1096: aload 112
        // 1098: ldc_w "Added Strider"
        // 109b: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 109e: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 10a1: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 10a4: aload 0
        // 10a5: sipush 2522
        // 10a8: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V2522.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 10ad: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 10b0: astore 113
        // 10b2: aload 0
        // 10b3: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 10b6: dup
        // 10b7: aload 113
        // 10b9: ldc_w "Added Zoglin"
        // 10bc: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 10bf: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 10c2: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 10c5: aload 0
        // 10c6: sipush 2523
        // 10c9: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 10cc: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 10cf: astore 114
        // 10d1: aload 0
        // 10d2: new net/minecraft/util/datafix/fixes/AttributesRenameLegacy
        // 10d5: dup
        // 10d6: aload 114
        // 10d8: ldc_w "Attribute renames"
        // 10db: invokestatic com/google/common/collect/ImmutableMap.builder ()Lcom/google/common/collect/ImmutableMap$Builder;
        // 10de: ldc_w "generic.maxHealth"
        // 10e1: ldc_w "minecraft:generic.max_health"
        // 10e4: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 10e7: ldc_w "Max Health"
        // 10ea: ldc_w "minecraft:generic.max_health"
        // 10ed: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 10f0: ldc_w "zombie.spawnReinforcements"
        // 10f3: ldc_w "minecraft:zombie.spawn_reinforcements"
        // 10f6: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 10f9: ldc_w "Spawn Reinforcements Chance"
        // 10fc: ldc_w "minecraft:zombie.spawn_reinforcements"
        // 10ff: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1102: ldc_w "horse.jumpStrength"
        // 1105: ldc_w "minecraft:horse.jump_strength"
        // 1108: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 110b: ldc_w "Jump Strength"
        // 110e: ldc_w "minecraft:horse.jump_strength"
        // 1111: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1114: ldc_w "generic.followRange"
        // 1117: ldc_w "minecraft:generic.follow_range"
        // 111a: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 111d: ldc_w "Follow Range"
        // 1120: ldc_w "minecraft:generic.follow_range"
        // 1123: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1126: ldc_w "generic.knockbackResistance"
        // 1129: ldc_w "minecraft:generic.knockback_resistance"
        // 112c: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 112f: ldc_w "Knockback Resistance"
        // 1132: ldc_w "minecraft:generic.knockback_resistance"
        // 1135: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1138: ldc_w "generic.movementSpeed"
        // 113b: ldc_w "minecraft:generic.movement_speed"
        // 113e: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1141: ldc_w "Movement Speed"
        // 1144: ldc_w "minecraft:generic.movement_speed"
        // 1147: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 114a: ldc_w "generic.flyingSpeed"
        // 114d: ldc_w "minecraft:generic.flying_speed"
        // 1150: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1153: ldc_w "Flying Speed"
        // 1156: ldc_w "minecraft:generic.flying_speed"
        // 1159: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 115c: ldc_w "generic.attackDamage"
        // 115f: ldc_w "minecraft:generic.attack_damage"
        // 1162: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1165: ldc_w "generic.attackKnockback"
        // 1168: ldc_w "minecraft:generic.attack_knockback"
        // 116b: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 116e: ldc_w "generic.attackSpeed"
        // 1171: ldc_w "minecraft:generic.attack_speed"
        // 1174: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1177: ldc_w "generic.armorToughness"
        // 117a: ldc_w "minecraft:generic.armor_toughness"
        // 117d: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1180: invokevirtual com/google/common/collect/ImmutableMap$Builder.build ()Lcom/google/common/collect/ImmutableMap;
        // 1183: invokestatic net/minecraft/util/datafix/DataFixers.createRenamerNoNamespace (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 1186: invokespecial net/minecraft/util/datafix/fixes/AttributesRenameLegacy.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/UnaryOperator;)V
        // 1189: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 118c: aload 0
        // 118d: sipush 2527
        // 1190: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1193: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1196: astore 115
        // 1198: aload 0
        // 1199: new net/minecraft/util/datafix/fixes/BitStorageAlignFix
        // 119c: dup
        // 119d: aload 115
        // 119f: invokespecial net/minecraft/util/datafix/fixes/BitStorageAlignFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 11a2: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 11a5: aload 0
        // 11a6: sipush 2528
        // 11a9: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 11ac: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 11af: astore 116
        // 11b1: aload 0
        // 11b2: aload 116
        // 11b4: ldc_w "Rename soul fire torch and soul fire lantern"
        // 11b7: ldc_w "minecraft:soul_fire_torch"
        // 11ba: ldc_w "minecraft:soul_torch"
        // 11bd: ldc_w "minecraft:soul_fire_lantern"
        // 11c0: ldc_w "minecraft:soul_lantern"
        // 11c3: invokestatic com/google/common/collect/ImmutableMap.of (Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        // 11c6: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 11c9: invokestatic net/minecraft/util/datafix/fixes/ItemRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 11cc: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 11cf: aload 0
        // 11d0: aload 116
        // 11d2: ldc_w "Rename soul fire torch and soul fire lantern"
        // 11d5: ldc_w "minecraft:soul_fire_torch"
        // 11d8: ldc_w "minecraft:soul_torch"
        // 11db: ldc_w "minecraft:soul_fire_wall_torch"
        // 11de: ldc_w "minecraft:soul_wall_torch"
        // 11e1: ldc_w "minecraft:soul_fire_lantern"
        // 11e4: ldc_w "minecraft:soul_lantern"
        // 11e7: invokestatic com/google/common/collect/ImmutableMap.of (Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        // 11ea: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 11ed: invokestatic net/minecraft/util/datafix/fixes/BlockRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 11f0: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 11f3: aload 0
        // 11f4: sipush 2529
        // 11f7: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 11fa: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 11fd: astore 117
        // 11ff: aload 0
        // 1200: new net/minecraft/util/datafix/fixes/StriderGravityFix
        // 1203: dup
        // 1204: aload 117
        // 1206: bipush 0
        // 1207: invokespecial net/minecraft/util/datafix/fixes/StriderGravityFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 120a: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 120d: aload 0
        // 120e: sipush 2531
        // 1211: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1214: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1217: astore 118
        // 1219: aload 0
        // 121a: new net/minecraft/util/datafix/fixes/RedstoneWireConnectionsFix
        // 121d: dup
        // 121e: aload 118
        // 1220: invokespecial net/minecraft/util/datafix/fixes/RedstoneWireConnectionsFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 1223: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1226: aload 0
        // 1227: sipush 2533
        // 122a: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 122d: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1230: astore 119
        // 1232: aload 0
        // 1233: new net/minecraft/util/datafix/fixes/VillagerFollowRangeFix
        // 1236: dup
        // 1237: aload 119
        // 1239: invokespecial net/minecraft/util/datafix/fixes/VillagerFollowRangeFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 123c: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 123f: aload 0
        // 1240: sipush 2535
        // 1243: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1246: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1249: astore 120
        // 124b: aload 0
        // 124c: new net/minecraft/util/datafix/fixes/EntityShulkerRotationFix
        // 124f: dup
        // 1250: aload 120
        // 1252: invokespecial net/minecraft/util/datafix/fixes/EntityShulkerRotationFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 1255: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1258: aload 0
        // 1259: sipush 2537
        // 125c: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 125f: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1262: astore 121
        // 1264: aload 0
        // 1265: new net/minecraft/util/datafix/fixes/LegacyDimensionIdFix
        // 1268: dup
        // 1269: aload 121
        // 126b: invokespecial net/minecraft/util/datafix/fixes/LegacyDimensionIdFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 126e: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1271: aload 0
        // 1272: sipush 2538
        // 1275: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1278: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 127b: astore 122
        // 127d: aload 0
        // 127e: new net/minecraft/util/datafix/fixes/LevelLegacyWorldGenSettingsFix
        // 1281: dup
        // 1282: aload 122
        // 1284: invokespecial net/minecraft/util/datafix/fixes/LevelLegacyWorldGenSettingsFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 1287: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 128a: aload 0
        // 128b: sipush 2550
        // 128e: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1291: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1294: astore 123
        // 1296: aload 0
        // 1297: new net/minecraft/util/datafix/fixes/WorldGenSettingsFix
        // 129a: dup
        // 129b: aload 123
        // 129d: invokespecial net/minecraft/util/datafix/fixes/WorldGenSettingsFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 12a0: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 12a3: aload 0
        // 12a4: sipush 2551
        // 12a7: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V2551.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 12ac: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 12af: astore 124
        // 12b1: aload 0
        // 12b2: new net/minecraft/util/datafix/fixes/WriteAndReadFix
        // 12b5: dup
        // 12b6: aload 124
        // 12b8: ldc_w "add types to WorldGenData"
        // 12bb: getstatic net/minecraft/util/datafix/fixes/References.WORLD_GEN_SETTINGS Lcom/mojang/datafixers/DSL$TypeReference;
        // 12be: invokespecial net/minecraft/util/datafix/fixes/WriteAndReadFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 12c1: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 12c4: aload 0
        // 12c5: sipush 2552
        // 12c8: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 12cb: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 12ce: astore 125
        // 12d0: aload 0
        // 12d1: new net/minecraft/util/datafix/fixes/NamespacedTypeRenameFix
        // 12d4: dup
        // 12d5: aload 125
        // 12d7: ldc_w "Nether biome rename"
        // 12da: getstatic net/minecraft/util/datafix/fixes/References.BIOME Lcom/mojang/datafixers/DSL$TypeReference;
        // 12dd: ldc_w "minecraft:nether"
        // 12e0: ldc_w "minecraft:nether_wastes"
        // 12e3: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        // 12e6: invokespecial net/minecraft/util/datafix/fixes/NamespacedTypeRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/util/function/UnaryOperator;)V
        // 12e9: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 12ec: aload 0
        // 12ed: sipush 2553
        // 12f0: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 12f3: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 12f6: astore 126
        // 12f8: aload 0
        // 12f9: new net/minecraft/util/datafix/fixes/NamespacedTypeRenameFix
        // 12fc: dup
        // 12fd: aload 126
        // 12ff: ldc_w "Biomes fix"
        // 1302: getstatic net/minecraft/util/datafix/fixes/References.BIOME Lcom/mojang/datafixers/DSL$TypeReference;
        // 1305: getstatic net/minecraft/util/datafix/fixes/BiomeFix.BIOMES Ljava/util/Map;
        // 1308: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 130b: invokespecial net/minecraft/util/datafix/fixes/NamespacedTypeRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/util/function/UnaryOperator;)V
        // 130e: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1311: aload 0
        // 1312: sipush 2558
        // 1315: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1318: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 131b: astore 127
        // 131d: aload 0
        // 131e: new net/minecraft/util/datafix/fixes/MissingDimensionFix
        // 1321: dup
        // 1322: aload 127
        // 1324: bipush 0
        // 1325: invokespecial net/minecraft/util/datafix/fixes/MissingDimensionFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 1328: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 132b: aload 0
        // 132c: new net/minecraft/util/datafix/fixes/OptionsRenameFieldFix
        // 132f: dup
        // 1330: aload 127
        // 1332: bipush 0
        // 1333: ldc_w "Rename swapHands setting"
        // 1336: ldc_w "key_key.swapHands"
        // 1339: ldc_w "key_key.swapOffhand"
        // 133c: invokespecial net/minecraft/util/datafix/fixes/OptionsRenameFieldFix.<init> (Lcom/mojang/datafixers/schemas/Schema;ZLjava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
        // 133f: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1342: aload 0
        // 1343: sipush 2568
        // 1346: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V2568.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 134b: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 134e: astore 128
        // 1350: aload 0
        // 1351: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 1354: dup
        // 1355: aload 128
        // 1357: ldc_w "Added Piglin Brute"
        // 135a: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 135d: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 1360: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1363: aload 0
        // 1364: sipush 2571
        // 1367: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V2571.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 136c: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 136f: astore 129
        // 1371: aload 0
        // 1372: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 1375: dup
        // 1376: aload 129
        // 1378: ldc_w "Added Goat"
        // 137b: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 137e: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 1381: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1384: aload 0
        // 1385: sipush 2679
        // 1388: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 138b: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 138e: astore 130
        // 1390: aload 0
        // 1391: new net/minecraft/util/datafix/fixes/CauldronRenameFix
        // 1394: dup
        // 1395: aload 130
        // 1397: bipush 0
        // 1398: invokespecial net/minecraft/util/datafix/fixes/CauldronRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Z)V
        // 139b: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 139e: aload 0
        // 139f: sipush 2680
        // 13a2: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 13a5: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 13a8: astore 131
        // 13aa: aload 0
        // 13ab: aload 131
        // 13ad: ldc_w "Renamed grass path item to dirt path"
        // 13b0: ldc_w "minecraft:grass_path"
        // 13b3: ldc_w "minecraft:dirt_path"
        // 13b6: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        // 13b9: invokestatic net/minecraft/util/datafix/fixes/ItemRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 13bc: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 13bf: aload 0
        // 13c0: aload 131
        // 13c2: ldc_w "Renamed grass path block to dirt path"
        // 13c5: ldc_w "minecraft:grass_path"
        // 13c8: ldc_w "minecraft:dirt_path"
        // 13cb: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        // 13ce: invokestatic net/minecraft/util/datafix/fixes/BlockRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 13d1: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 13d4: aload 0
        // 13d5: sipush 2684
        // 13d8: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V2684.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 13dd: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 13e0: astore 132
        // 13e2: aload 0
        // 13e3: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 13e6: dup
        // 13e7: aload 132
        // 13e9: ldc_w "Added Sculk Sensor"
        // 13ec: getstatic net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 13ef: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 13f2: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 13f5: aload 0
        // 13f6: sipush 2686
        // 13f9: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V2686.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 13fe: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1401: astore 133
        // 1403: aload 0
        // 1404: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 1407: dup
        // 1408: aload 133
        // 140a: ldc_w "Added Axolotl"
        // 140d: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 1410: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 1413: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1416: aload 0
        // 1417: sipush 2688
        // 141a: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V2688.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 141f: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1422: astore 134
        // 1424: aload 0
        // 1425: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 1428: dup
        // 1429: aload 134
        // 142b: ldc_w "Added Glow Squid"
        // 142e: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 1431: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 1434: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1437: aload 0
        // 1438: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 143b: dup
        // 143c: aload 134
        // 143e: ldc_w "Added Glow Item Frame"
        // 1441: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 1444: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 1447: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 144a: aload 0
        // 144b: sipush 2690
        // 144e: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1451: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1454: astore 135
        // 1456: invokestatic com/google/common/collect/ImmutableMap.builder ()Lcom/google/common/collect/ImmutableMap$Builder;
        // 1459: ldc_w "minecraft:weathered_copper_block"
        // 145c: ldc_w "minecraft:oxidized_copper_block"
        // 145f: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1462: ldc_w "minecraft:semi_weathered_copper_block"
        // 1465: ldc_w "minecraft:weathered_copper_block"
        // 1468: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 146b: ldc_w "minecraft:lightly_weathered_copper_block"
        // 146e: ldc_w "minecraft:exposed_copper_block"
        // 1471: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1474: ldc_w "minecraft:weathered_cut_copper"
        // 1477: ldc_w "minecraft:oxidized_cut_copper"
        // 147a: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 147d: ldc_w "minecraft:semi_weathered_cut_copper"
        // 1480: ldc_w "minecraft:weathered_cut_copper"
        // 1483: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1486: ldc_w "minecraft:lightly_weathered_cut_copper"
        // 1489: ldc_w "minecraft:exposed_cut_copper"
        // 148c: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 148f: ldc_w "minecraft:weathered_cut_copper_stairs"
        // 1492: ldc_w "minecraft:oxidized_cut_copper_stairs"
        // 1495: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1498: ldc_w "minecraft:semi_weathered_cut_copper_stairs"
        // 149b: ldc_w "minecraft:weathered_cut_copper_stairs"
        // 149e: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 14a1: ldc_w "minecraft:lightly_weathered_cut_copper_stairs"
        // 14a4: ldc_w "minecraft:exposed_cut_copper_stairs"
        // 14a7: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 14aa: ldc_w "minecraft:weathered_cut_copper_slab"
        // 14ad: ldc_w "minecraft:oxidized_cut_copper_slab"
        // 14b0: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 14b3: ldc_w "minecraft:semi_weathered_cut_copper_slab"
        // 14b6: ldc_w "minecraft:weathered_cut_copper_slab"
        // 14b9: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 14bc: ldc_w "minecraft:lightly_weathered_cut_copper_slab"
        // 14bf: ldc_w "minecraft:exposed_cut_copper_slab"
        // 14c2: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 14c5: ldc_w "minecraft:waxed_semi_weathered_copper"
        // 14c8: ldc_w "minecraft:waxed_weathered_copper"
        // 14cb: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 14ce: ldc_w "minecraft:waxed_lightly_weathered_copper"
        // 14d1: ldc_w "minecraft:waxed_exposed_copper"
        // 14d4: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 14d7: ldc_w "minecraft:waxed_semi_weathered_cut_copper"
        // 14da: ldc_w "minecraft:waxed_weathered_cut_copper"
        // 14dd: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 14e0: ldc_w "minecraft:waxed_lightly_weathered_cut_copper"
        // 14e3: ldc_w "minecraft:waxed_exposed_cut_copper"
        // 14e6: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 14e9: ldc_w "minecraft:waxed_semi_weathered_cut_copper_stairs"
        // 14ec: ldc_w "minecraft:waxed_weathered_cut_copper_stairs"
        // 14ef: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 14f2: ldc_w "minecraft:waxed_lightly_weathered_cut_copper_stairs"
        // 14f5: ldc_w "minecraft:waxed_exposed_cut_copper_stairs"
        // 14f8: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 14fb: ldc_w "minecraft:waxed_semi_weathered_cut_copper_slab"
        // 14fe: ldc_w "minecraft:waxed_weathered_cut_copper_slab"
        // 1501: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1504: ldc_w "minecraft:waxed_lightly_weathered_cut_copper_slab"
        // 1507: ldc_w "minecraft:waxed_exposed_cut_copper_slab"
        // 150a: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 150d: invokevirtual com/google/common/collect/ImmutableMap$Builder.build ()Lcom/google/common/collect/ImmutableMap;
        // 1510: astore 136
        // 1512: aload 0
        // 1513: aload 135
        // 1515: ldc_w "Renamed copper block items to new oxidized terms"
        // 1518: aload 136
        // 151a: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 151d: invokestatic net/minecraft/util/datafix/fixes/ItemRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 1520: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1523: aload 0
        // 1524: aload 135
        // 1526: ldc_w "Renamed copper blocks to new oxidized terms"
        // 1529: aload 136
        // 152b: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 152e: invokestatic net/minecraft/util/datafix/fixes/BlockRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 1531: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1534: aload 0
        // 1535: sipush 2691
        // 1538: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 153b: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 153e: astore 137
        // 1540: invokestatic com/google/common/collect/ImmutableMap.builder ()Lcom/google/common/collect/ImmutableMap$Builder;
        // 1543: ldc_w "minecraft:waxed_copper"
        // 1546: ldc_w "minecraft:waxed_copper_block"
        // 1549: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 154c: ldc_w "minecraft:oxidized_copper_block"
        // 154f: ldc_w "minecraft:oxidized_copper"
        // 1552: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1555: ldc_w "minecraft:weathered_copper_block"
        // 1558: ldc_w "minecraft:weathered_copper"
        // 155b: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 155e: ldc_w "minecraft:exposed_copper_block"
        // 1561: ldc_w "minecraft:exposed_copper"
        // 1564: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1567: invokevirtual com/google/common/collect/ImmutableMap$Builder.build ()Lcom/google/common/collect/ImmutableMap;
        // 156a: astore 138
        // 156c: aload 0
        // 156d: aload 137
        // 156f: ldc_w "Rename copper item suffixes"
        // 1572: aload 138
        // 1574: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 1577: invokestatic net/minecraft/util/datafix/fixes/ItemRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 157a: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 157d: aload 0
        // 157e: aload 137
        // 1580: ldc_w "Rename copper blocks suffixes"
        // 1583: aload 138
        // 1585: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 1588: invokestatic net/minecraft/util/datafix/fixes/BlockRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 158b: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 158e: aload 0
        // 158f: sipush 2693
        // 1592: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1595: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1598: astore 139
        // 159a: aload 0
        // 159b: new net/minecraft/util/datafix/fixes/AddFlagIfNotPresentFix
        // 159e: dup
        // 159f: aload 139
        // 15a1: getstatic net/minecraft/util/datafix/fixes/References.WORLD_GEN_SETTINGS Lcom/mojang/datafixers/DSL$TypeReference;
        // 15a4: ldc_w "has_increased_height_already"
        // 15a7: bipush 0
        // 15a8: invokespecial net/minecraft/util/datafix/fixes/AddFlagIfNotPresentFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/lang/String;Z)V
        // 15ab: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 15ae: aload 0
        // 15af: sipush 2696
        // 15b2: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 15b5: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 15b8: astore 140
        // 15ba: invokestatic com/google/common/collect/ImmutableMap.builder ()Lcom/google/common/collect/ImmutableMap$Builder;
        // 15bd: ldc_w "minecraft:grimstone"
        // 15c0: ldc_w "minecraft:deepslate"
        // 15c3: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 15c6: ldc_w "minecraft:grimstone_slab"
        // 15c9: ldc_w "minecraft:cobbled_deepslate_slab"
        // 15cc: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 15cf: ldc_w "minecraft:grimstone_stairs"
        // 15d2: ldc_w "minecraft:cobbled_deepslate_stairs"
        // 15d5: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 15d8: ldc_w "minecraft:grimstone_wall"
        // 15db: ldc_w "minecraft:cobbled_deepslate_wall"
        // 15de: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 15e1: ldc_w "minecraft:polished_grimstone"
        // 15e4: ldc_w "minecraft:polished_deepslate"
        // 15e7: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 15ea: ldc_w "minecraft:polished_grimstone_slab"
        // 15ed: ldc_w "minecraft:polished_deepslate_slab"
        // 15f0: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 15f3: ldc_w "minecraft:polished_grimstone_stairs"
        // 15f6: ldc_w "minecraft:polished_deepslate_stairs"
        // 15f9: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 15fc: ldc_w "minecraft:polished_grimstone_wall"
        // 15ff: ldc_w "minecraft:polished_deepslate_wall"
        // 1602: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1605: ldc_w "minecraft:grimstone_tiles"
        // 1608: ldc_w "minecraft:deepslate_tiles"
        // 160b: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 160e: ldc_w "minecraft:grimstone_tile_slab"
        // 1611: ldc_w "minecraft:deepslate_tile_slab"
        // 1614: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1617: ldc_w "minecraft:grimstone_tile_stairs"
        // 161a: ldc_w "minecraft:deepslate_tile_stairs"
        // 161d: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1620: ldc_w "minecraft:grimstone_tile_wall"
        // 1623: ldc_w "minecraft:deepslate_tile_wall"
        // 1626: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1629: ldc_w "minecraft:grimstone_bricks"
        // 162c: ldc_w "minecraft:deepslate_bricks"
        // 162f: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1632: ldc_w "minecraft:grimstone_brick_slab"
        // 1635: ldc_w "minecraft:deepslate_brick_slab"
        // 1638: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 163b: ldc_w "minecraft:grimstone_brick_stairs"
        // 163e: ldc_w "minecraft:deepslate_brick_stairs"
        // 1641: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1644: ldc_w "minecraft:grimstone_brick_wall"
        // 1647: ldc_w "minecraft:deepslate_brick_wall"
        // 164a: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 164d: ldc_w "minecraft:chiseled_grimstone"
        // 1650: ldc_w "minecraft:chiseled_deepslate"
        // 1653: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1656: invokevirtual com/google/common/collect/ImmutableMap$Builder.build ()Lcom/google/common/collect/ImmutableMap;
        // 1659: astore 141
        // 165b: aload 0
        // 165c: aload 140
        // 165e: ldc_w "Renamed grimstone block items to deepslate"
        // 1661: aload 141
        // 1663: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 1666: invokestatic net/minecraft/util/datafix/fixes/ItemRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 1669: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 166c: aload 0
        // 166d: aload 140
        // 166f: ldc_w "Renamed grimstone blocks to deepslate"
        // 1672: aload 141
        // 1674: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 1677: invokestatic net/minecraft/util/datafix/fixes/BlockRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 167a: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 167d: aload 0
        // 167e: sipush 2700
        // 1681: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1684: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1687: astore 142
        // 1689: aload 0
        // 168a: aload 142
        // 168c: ldc_w "Renamed cave vines blocks"
        // 168f: ldc_w "minecraft:cave_vines_head"
        // 1692: ldc_w "minecraft:cave_vines"
        // 1695: ldc_w "minecraft:cave_vines_body"
        // 1698: ldc_w "minecraft:cave_vines_plant"
        // 169b: invokestatic com/google/common/collect/ImmutableMap.of (Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        // 169e: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 16a1: invokestatic net/minecraft/util/datafix/fixes/BlockRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 16a4: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 16a7: aload 0
        // 16a8: sipush 2701
        // 16ab: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 16ae: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 16b1: astore 143
        // 16b3: aload 0
        // 16b4: new net/minecraft/util/datafix/fixes/SavedDataFeaturePoolElementFix
        // 16b7: dup
        // 16b8: aload 143
        // 16ba: invokespecial net/minecraft/util/datafix/fixes/SavedDataFeaturePoolElementFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 16bd: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 16c0: aload 0
        // 16c1: sipush 2702
        // 16c4: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 16c7: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 16ca: astore 144
        // 16cc: aload 0
        // 16cd: new net/minecraft/util/datafix/fixes/AbstractArrowPickupFix
        // 16d0: dup
        // 16d1: aload 144
        // 16d3: invokespecial net/minecraft/util/datafix/fixes/AbstractArrowPickupFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 16d6: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 16d9: aload 0
        // 16da: sipush 2704
        // 16dd: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V2704.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 16e2: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 16e5: astore 145
        // 16e7: aload 0
        // 16e8: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 16eb: dup
        // 16ec: aload 145
        // 16ee: ldc_w "Added Goat"
        // 16f1: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 16f4: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 16f7: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 16fa: aload 0
        // 16fb: sipush 2707
        // 16fe: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V2707.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 1703: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1706: astore 146
        // 1708: aload 0
        // 1709: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 170c: dup
        // 170d: aload 146
        // 170f: ldc_w "Added Marker"
        // 1712: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 1715: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 1718: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 171b: aload 0
        // 171c: new net/minecraft/util/datafix/fixes/AddFlagIfNotPresentFix
        // 171f: dup
        // 1720: aload 146
        // 1722: getstatic net/minecraft/util/datafix/fixes/References.WORLD_GEN_SETTINGS Lcom/mojang/datafixers/DSL$TypeReference;
        // 1725: ldc_w "has_increased_height_already"
        // 1728: bipush 1
        // 1729: invokespecial net/minecraft/util/datafix/fixes/AddFlagIfNotPresentFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/lang/String;Z)V
        // 172c: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 172f: aload 0
        // 1730: sipush 2710
        // 1733: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1736: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1739: astore 147
        // 173b: aload 0
        // 173c: new net/minecraft/util/datafix/fixes/StatsRenameFix
        // 173f: dup
        // 1740: aload 147
        // 1742: ldc_w "Renamed play_one_minute stat to play_time"
        // 1745: ldc_w "minecraft:play_one_minute"
        // 1748: ldc_w "minecraft:play_time"
        // 174b: invokestatic com/google/common/collect/ImmutableMap.of (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        // 174e: invokespecial net/minecraft/util/datafix/fixes/StatsRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/Map;)V
        // 1751: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1754: aload 0
        // 1755: sipush 2717
        // 1758: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 175b: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 175e: astore 148
        // 1760: aload 0
        // 1761: aload 148
        // 1763: ldc_w "Rename azalea_leaves_flowers"
        // 1766: ldc_w "minecraft:azalea_leaves_flowers"
        // 1769: ldc_w "minecraft:flowering_azalea_leaves"
        // 176c: invokestatic com/google/common/collect/ImmutableMap.of (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        // 176f: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 1772: invokestatic net/minecraft/util/datafix/fixes/ItemRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 1775: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1778: aload 0
        // 1779: aload 148
        // 177b: ldc_w "Rename azalea_leaves_flowers items"
        // 177e: ldc_w "minecraft:azalea_leaves_flowers"
        // 1781: ldc_w "minecraft:flowering_azalea_leaves"
        // 1784: invokestatic com/google/common/collect/ImmutableMap.of (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        // 1787: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 178a: invokestatic net/minecraft/util/datafix/fixes/BlockRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 178d: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1790: aload 0
        // 1791: sipush 2825
        // 1794: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1797: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 179a: astore 149
        // 179c: aload 0
        // 179d: new net/minecraft/util/datafix/fixes/AddFlagIfNotPresentFix
        // 17a0: dup
        // 17a1: aload 149
        // 17a3: getstatic net/minecraft/util/datafix/fixes/References.WORLD_GEN_SETTINGS Lcom/mojang/datafixers/DSL$TypeReference;
        // 17a6: ldc_w "has_increased_height_already"
        // 17a9: bipush 0
        // 17aa: invokespecial net/minecraft/util/datafix/fixes/AddFlagIfNotPresentFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/lang/String;Z)V
        // 17ad: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 17b0: aload 0
        // 17b1: sipush 2831
        // 17b4: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V2831.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 17b9: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 17bc: astore 150
        // 17be: aload 0
        // 17bf: new net/minecraft/util/datafix/fixes/SpawnerDataFix
        // 17c2: dup
        // 17c3: aload 150
        // 17c5: invokespecial net/minecraft/util/datafix/fixes/SpawnerDataFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 17c8: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 17cb: aload 0
        // 17cc: sipush 2832
        // 17cf: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V2832.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 17d4: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 17d7: astore 151
        // 17d9: aload 0
        // 17da: new net/minecraft/util/datafix/fixes/WorldGenSettingsHeightAndBiomeFix
        // 17dd: dup
        // 17de: aload 151
        // 17e0: invokespecial net/minecraft/util/datafix/fixes/WorldGenSettingsHeightAndBiomeFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 17e3: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 17e6: aload 0
        // 17e7: new net/minecraft/util/datafix/fixes/ChunkHeightAndBiomeFix
        // 17ea: dup
        // 17eb: aload 151
        // 17ed: invokespecial net/minecraft/util/datafix/fixes/ChunkHeightAndBiomeFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 17f0: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 17f3: aload 0
        // 17f4: sipush 2833
        // 17f7: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 17fa: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 17fd: astore 152
        // 17ff: aload 0
        // 1800: new net/minecraft/util/datafix/fixes/WorldGenSettingsDisallowOldCustomWorldsFix
        // 1803: dup
        // 1804: aload 152
        // 1806: invokespecial net/minecraft/util/datafix/fixes/WorldGenSettingsDisallowOldCustomWorldsFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 1809: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 180c: aload 0
        // 180d: sipush 2838
        // 1810: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1813: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1816: astore 153
        // 1818: aload 0
        // 1819: new net/minecraft/util/datafix/fixes/NamespacedTypeRenameFix
        // 181c: dup
        // 181d: aload 153
        // 181f: ldc_w "Caves and Cliffs biome renames"
        // 1822: getstatic net/minecraft/util/datafix/fixes/References.BIOME Lcom/mojang/datafixers/DSL$TypeReference;
        // 1825: getstatic net/minecraft/util/datafix/fixes/CavesAndCliffsRenames.RENAMES Lcom/google/common/collect/ImmutableMap;
        // 1828: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 182b: invokespecial net/minecraft/util/datafix/fixes/NamespacedTypeRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/util/function/UnaryOperator;)V
        // 182e: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1831: aload 0
        // 1832: sipush 2841
        // 1835: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1838: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 183b: astore 154
        // 183d: aload 0
        // 183e: new net/minecraft/util/datafix/fixes/ChunkProtoTickListFix
        // 1841: dup
        // 1842: aload 154
        // 1844: invokespecial net/minecraft/util/datafix/fixes/ChunkProtoTickListFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 1847: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 184a: aload 0
        // 184b: sipush 2842
        // 184e: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V2842.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 1853: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1856: astore 155
        // 1858: aload 0
        // 1859: new net/minecraft/util/datafix/fixes/ChunkRenamesFix
        // 185c: dup
        // 185d: aload 155
        // 185f: invokespecial net/minecraft/util/datafix/fixes/ChunkRenamesFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 1862: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1865: aload 0
        // 1866: sipush 2843
        // 1869: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 186c: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 186f: astore 156
        // 1871: aload 0
        // 1872: new net/minecraft/util/datafix/fixes/OverreachingTickFix
        // 1875: dup
        // 1876: aload 156
        // 1878: invokespecial net/minecraft/util/datafix/fixes/OverreachingTickFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 187b: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 187e: aload 0
        // 187f: new net/minecraft/util/datafix/fixes/NamespacedTypeRenameFix
        // 1882: dup
        // 1883: aload 156
        // 1885: ldc_w "Remove Deep Warm Ocean"
        // 1888: getstatic net/minecraft/util/datafix/fixes/References.BIOME Lcom/mojang/datafixers/DSL$TypeReference;
        // 188b: ldc_w "minecraft:deep_warm_ocean"
        // 188e: ldc_w "minecraft:warm_ocean"
        // 1891: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        // 1894: invokespecial net/minecraft/util/datafix/fixes/NamespacedTypeRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/util/function/UnaryOperator;)V
        // 1897: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 189a: aload 0
        // 189b: sipush 2846
        // 189e: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 18a1: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 18a4: astore 157
        // 18a6: aload 0
        // 18a7: new net/minecraft/util/datafix/fixes/AdvancementsRenameFix
        // 18aa: dup
        // 18ab: aload 157
        // 18ad: bipush 0
        // 18ae: ldc_w "Rename some C&C part 2 advancements"
        // 18b1: ldc_w "minecraft:husbandry/play_jukebox_in_meadows"
        // 18b4: ldc_w "minecraft:adventure/play_jukebox_in_meadows"
        // 18b7: ldc_w "minecraft:adventure/caves_and_cliff"
        // 18ba: ldc_w "minecraft:adventure/fall_from_world_height"
        // 18bd: ldc_w "minecraft:adventure/ride_strider_in_overworld_lava"
        // 18c0: ldc_w "minecraft:nether/ride_strider_in_overworld_lava"
        // 18c3: invokestatic com/google/common/collect/ImmutableMap.of (Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        // 18c6: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 18c9: invokespecial net/minecraft/util/datafix/fixes/AdvancementsRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;ZLjava/lang/String;Ljava/util/function/Function;)V
        // 18cc: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 18cf: aload 0
        // 18d0: sipush 2852
        // 18d3: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 18d6: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 18d9: astore 158
        // 18db: aload 0
        // 18dc: new net/minecraft/util/datafix/fixes/WorldGenSettingsDisallowOldCustomWorldsFix
        // 18df: dup
        // 18e0: aload 158
        // 18e2: invokespecial net/minecraft/util/datafix/fixes/WorldGenSettingsDisallowOldCustomWorldsFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 18e5: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 18e8: aload 0
        // 18e9: sipush 2967
        // 18ec: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 18ef: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 18f2: astore 159
        // 18f4: aload 0
        // 18f5: new net/minecraft/util/datafix/fixes/StructureSettingsFlattenFix
        // 18f8: dup
        // 18f9: aload 159
        // 18fb: invokespecial net/minecraft/util/datafix/fixes/StructureSettingsFlattenFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 18fe: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1901: aload 0
        // 1902: sipush 2970
        // 1905: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1908: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 190b: astore 160
        // 190d: aload 0
        // 190e: new net/minecraft/util/datafix/fixes/StructuresBecomeConfiguredFix
        // 1911: dup
        // 1912: aload 160
        // 1914: invokespecial net/minecraft/util/datafix/fixes/StructuresBecomeConfiguredFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 1917: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 191a: aload 0
        // 191b: sipush 3076
        // 191e: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3076.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 1923: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1926: astore 161
        // 1928: aload 0
        // 1929: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 192c: dup
        // 192d: aload 161
        // 192f: ldc_w "Added Sculk Catalyst"
        // 1932: getstatic net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 1935: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 1938: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 193b: aload 0
        // 193c: sipush 3077
        // 193f: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1942: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1945: astore 162
        // 1947: aload 0
        // 1948: new net/minecraft/util/datafix/fixes/ChunkDeleteIgnoredLightDataFix
        // 194b: dup
        // 194c: aload 162
        // 194e: invokespecial net/minecraft/util/datafix/fixes/ChunkDeleteIgnoredLightDataFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 1951: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1954: aload 0
        // 1955: sipush 3078
        // 1958: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3078.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 195d: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1960: astore 163
        // 1962: aload 0
        // 1963: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 1966: dup
        // 1967: aload 163
        // 1969: ldc_w "Added Frog"
        // 196c: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 196f: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 1972: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1975: aload 0
        // 1976: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 1979: dup
        // 197a: aload 163
        // 197c: ldc_w "Added Tadpole"
        // 197f: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 1982: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 1985: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1988: aload 0
        // 1989: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 198c: dup
        // 198d: aload 163
        // 198f: ldc_w "Added Sculk Shrieker"
        // 1992: getstatic net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 1995: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 1998: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 199b: aload 0
        // 199c: sipush 3081
        // 199f: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3081.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 19a4: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 19a7: astore 164
        // 19a9: aload 0
        // 19aa: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 19ad: dup
        // 19ae: aload 164
        // 19b0: ldc_w "Added Warden"
        // 19b3: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 19b6: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 19b9: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 19bc: aload 0
        // 19bd: sipush 3082
        // 19c0: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3082.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 19c5: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 19c8: astore 165
        // 19ca: aload 0
        // 19cb: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 19ce: dup
        // 19cf: aload 165
        // 19d1: ldc_w "Added Chest Boat"
        // 19d4: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 19d7: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 19da: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 19dd: aload 0
        // 19de: sipush 3083
        // 19e1: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3083.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 19e6: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 19e9: astore 166
        // 19eb: aload 0
        // 19ec: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 19ef: dup
        // 19f0: aload 166
        // 19f2: ldc_w "Added Allay"
        // 19f5: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 19f8: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 19fb: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 19fe: aload 0
        // 19ff: sipush 3084
        // 1a02: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1a05: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1a08: astore 167
        // 1a0a: aload 0
        // 1a0b: new net/minecraft/util/datafix/fixes/NamespacedTypeRenameFix
        // 1a0e: dup
        // 1a0f: aload 167
        // 1a11: ldc_w "game_event_renames_3084"
        // 1a14: getstatic net/minecraft/util/datafix/fixes/References.GAME_EVENT_NAME Lcom/mojang/datafixers/DSL$TypeReference;
        // 1a17: invokestatic com/google/common/collect/ImmutableMap.builder ()Lcom/google/common/collect/ImmutableMap$Builder;
        // 1a1a: ldc_w "minecraft:block_press"
        // 1a1d: ldc_w "minecraft:block_activate"
        // 1a20: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1a23: ldc_w "minecraft:block_switch"
        // 1a26: ldc_w "minecraft:block_activate"
        // 1a29: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1a2c: ldc_w "minecraft:block_unpress"
        // 1a2f: ldc_w "minecraft:block_deactivate"
        // 1a32: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1a35: ldc_w "minecraft:block_unswitch"
        // 1a38: ldc_w "minecraft:block_deactivate"
        // 1a3b: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1a3e: ldc_w "minecraft:drinking_finish"
        // 1a41: ldc_w "minecraft:drink"
        // 1a44: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1a47: ldc_w "minecraft:elytra_free_fall"
        // 1a4a: ldc_w "minecraft:elytra_glide"
        // 1a4d: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1a50: ldc_w "minecraft:entity_damaged"
        // 1a53: ldc_w "minecraft:entity_damage"
        // 1a56: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1a59: ldc_w "minecraft:entity_dying"
        // 1a5c: ldc_w "minecraft:entity_die"
        // 1a5f: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1a62: ldc_w "minecraft:entity_killed"
        // 1a65: ldc_w "minecraft:entity_die"
        // 1a68: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1a6b: ldc_w "minecraft:mob_interact"
        // 1a6e: ldc_w "minecraft:entity_interact"
        // 1a71: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1a74: ldc_w "minecraft:ravager_roar"
        // 1a77: ldc_w "minecraft:entity_roar"
        // 1a7a: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1a7d: ldc_w "minecraft:ring_bell"
        // 1a80: ldc_w "minecraft:block_change"
        // 1a83: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1a86: ldc_w "minecraft:shulker_close"
        // 1a89: ldc_w "minecraft:container_close"
        // 1a8c: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1a8f: ldc_w "minecraft:shulker_open"
        // 1a92: ldc_w "minecraft:container_open"
        // 1a95: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1a98: ldc_w "minecraft:wolf_shaking"
        // 1a9b: ldc_w "minecraft:entity_shake"
        // 1a9e: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1aa1: invokevirtual com/google/common/collect/ImmutableMap$Builder.build ()Lcom/google/common/collect/ImmutableMap;
        // 1aa4: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 1aa7: invokespecial net/minecraft/util/datafix/fixes/NamespacedTypeRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/util/function/UnaryOperator;)V
        // 1aaa: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1aad: aload 0
        // 1aae: sipush 3086
        // 1ab1: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1ab4: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1ab7: astore 168
        // 1ab9: aload 0
        // 1aba: new net/minecraft/util/datafix/fixes/EntityVariantFix
        // 1abd: dup
        // 1abe: aload 168
        // 1ac0: ldc_w "Change cat variant type"
        // 1ac3: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 1ac6: ldc_w "minecraft:cat"
        // 1ac9: ldc_w "CatType"
        // 1acc: new it/unimi/dsi/fastutil/ints/Int2ObjectOpenHashMap
        // 1acf: dup
        // 1ad0: invokespecial it/unimi/dsi/fastutil/ints/Int2ObjectOpenHashMap.<init> ()V
        // 1ad3: invokedynamic accept ()Ljava/util/function/Consumer; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)V, net/minecraft/util/datafix/DataFixers.lambda$addFixers$3 (Lit/unimi/dsi/fastutil/ints/Int2ObjectOpenHashMap;)V, (Lit/unimi/dsi/fastutil/ints/Int2ObjectOpenHashMap;)V ]
        // 1ad8: invokestatic net/minecraft/Util.make (Ljava/lang/Object;Ljava/util/function/Consumer;)Ljava/lang/Object;
        // 1adb: checkcast it/unimi/dsi/fastutil/ints/Int2ObjectOpenHashMap
        // 1ade: dup
        // 1adf: invokestatic java/util/Objects.requireNonNull (Ljava/lang/Object;)Ljava/lang/Object;
        // 1ae2: pop
        // 1ae3: invokedynamic apply (Lit/unimi/dsi/fastutil/ints/Int2ObjectOpenHashMap;)Ljava/util/function/IntFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (I)Ljava/lang/Object;, it/unimi/dsi/fastutil/ints/Int2ObjectOpenHashMap.get (I)Ljava/lang/Object;, (I)Ljava/lang/String; ]
        // 1ae8: invokespecial net/minecraft/util/datafix/fixes/EntityVariantFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/lang/String;Ljava/lang/String;Ljava/util/function/IntFunction;)V
        // 1aeb: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1aee: invokestatic com/google/common/collect/ImmutableMap.builder ()Lcom/google/common/collect/ImmutableMap$Builder;
        // 1af1: ldc_w "textures/entity/cat/tabby.png"
        // 1af4: ldc_w "minecraft:tabby"
        // 1af7: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1afa: ldc_w "textures/entity/cat/black.png"
        // 1afd: ldc_w "minecraft:black"
        // 1b00: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1b03: ldc_w "textures/entity/cat/red.png"
        // 1b06: ldc_w "minecraft:red"
        // 1b09: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1b0c: ldc_w "textures/entity/cat/siamese.png"
        // 1b0f: ldc_w "minecraft:siamese"
        // 1b12: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1b15: ldc_w "textures/entity/cat/british_shorthair.png"
        // 1b18: ldc_w "minecraft:british"
        // 1b1b: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1b1e: ldc_w "textures/entity/cat/calico.png"
        // 1b21: ldc_w "minecraft:calico"
        // 1b24: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1b27: ldc_w "textures/entity/cat/persian.png"
        // 1b2a: ldc_w "minecraft:persian"
        // 1b2d: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1b30: ldc_w "textures/entity/cat/ragdoll.png"
        // 1b33: ldc_w "minecraft:ragdoll"
        // 1b36: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1b39: ldc_w "textures/entity/cat/white.png"
        // 1b3c: ldc_w "minecraft:white"
        // 1b3f: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1b42: ldc_w "textures/entity/cat/jellie.png"
        // 1b45: ldc_w "minecraft:jellie"
        // 1b48: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1b4b: ldc_w "textures/entity/cat/all_black.png"
        // 1b4e: ldc_w "minecraft:all_black"
        // 1b51: invokevirtual com/google/common/collect/ImmutableMap$Builder.put (Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;
        // 1b54: invokevirtual com/google/common/collect/ImmutableMap$Builder.build ()Lcom/google/common/collect/ImmutableMap;
        // 1b57: astore 169
        // 1b59: aload 0
        // 1b5a: new net/minecraft/util/datafix/fixes/CriteriaRenameFix
        // 1b5d: dup
        // 1b5e: aload 168
        // 1b60: ldc_w "Migrate cat variant advancement"
        // 1b63: ldc_w "minecraft:husbandry/complete_catalogue"
        // 1b66: aload 169
        // 1b68: invokedynamic apply (Lcom/google/common/collect/ImmutableMap;)Ljava/util/function/UnaryOperator; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/DataFixers.lambda$addFixers$4 (Lcom/google/common/collect/ImmutableMap;Ljava/lang/String;)Ljava/lang/String;, (Ljava/lang/String;)Ljava/lang/String; ]
        // 1b6d: invokespecial net/minecraft/util/datafix/fixes/CriteriaRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Ljava/util/function/UnaryOperator;)V
        // 1b70: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1b73: aload 0
        // 1b74: sipush 3087
        // 1b77: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1b7a: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1b7d: astore 170
        // 1b7f: aload 0
        // 1b80: new net/minecraft/util/datafix/fixes/EntityVariantFix
        // 1b83: dup
        // 1b84: aload 170
        // 1b86: ldc_w "Change frog variant type"
        // 1b89: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 1b8c: ldc_w "minecraft:frog"
        // 1b8f: ldc_w "Variant"
        // 1b92: new it/unimi/dsi/fastutil/ints/Int2ObjectOpenHashMap
        // 1b95: dup
        // 1b96: invokespecial it/unimi/dsi/fastutil/ints/Int2ObjectOpenHashMap.<init> ()V
        // 1b99: invokedynamic accept ()Ljava/util/function/Consumer; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)V, net/minecraft/util/datafix/DataFixers.lambda$addFixers$5 (Lit/unimi/dsi/fastutil/ints/Int2ObjectOpenHashMap;)V, (Lit/unimi/dsi/fastutil/ints/Int2ObjectOpenHashMap;)V ]
        // 1b9e: invokestatic net/minecraft/Util.make (Ljava/lang/Object;Ljava/util/function/Consumer;)Ljava/lang/Object;
        // 1ba1: checkcast it/unimi/dsi/fastutil/ints/Int2ObjectOpenHashMap
        // 1ba4: dup
        // 1ba5: invokestatic java/util/Objects.requireNonNull (Ljava/lang/Object;)Ljava/lang/Object;
        // 1ba8: pop
        // 1ba9: invokedynamic apply (Lit/unimi/dsi/fastutil/ints/Int2ObjectOpenHashMap;)Ljava/util/function/IntFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (I)Ljava/lang/Object;, it/unimi/dsi/fastutil/ints/Int2ObjectOpenHashMap.get (I)Ljava/lang/Object;, (I)Ljava/lang/String; ]
        // 1bae: invokespecial net/minecraft/util/datafix/fixes/EntityVariantFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/lang/String;Ljava/lang/String;Ljava/util/function/IntFunction;)V
        // 1bb1: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1bb4: aload 0
        // 1bb5: sipush 3090
        // 1bb8: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1bbb: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1bbe: astore 171
        // 1bc0: aload 0
        // 1bc1: new net/minecraft/util/datafix/fixes/EntityFieldsRenameFix
        // 1bc4: dup
        // 1bc5: aload 171
        // 1bc7: ldc_w "EntityPaintingFieldsRenameFix"
        // 1bca: ldc_w "minecraft:painting"
        // 1bcd: ldc_w "Motive"
        // 1bd0: ldc_w "variant"
        // 1bd3: ldc_w "Facing"
        // 1bd6: ldc_w "facing"
        // 1bd9: invokestatic java/util/Map.of (Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/Map;
        // 1bdc: invokespecial net/minecraft/util/datafix/fixes/EntityFieldsRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Ljava/util/Map;)V
        // 1bdf: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1be2: aload 0
        // 1be3: sipush 3093
        // 1be6: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1be9: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1bec: astore 172
        // 1bee: aload 0
        // 1bef: new net/minecraft/util/datafix/fixes/EntityGoatMissingStateFix
        // 1bf2: dup
        // 1bf3: aload 172
        // 1bf5: invokespecial net/minecraft/util/datafix/fixes/EntityGoatMissingStateFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 1bf8: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1bfb: aload 0
        // 1bfc: sipush 3094
        // 1bff: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1c02: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1c05: astore 173
        // 1c07: aload 0
        // 1c08: new net/minecraft/util/datafix/fixes/GoatHornIdFix
        // 1c0b: dup
        // 1c0c: aload 173
        // 1c0e: invokespecial net/minecraft/util/datafix/fixes/GoatHornIdFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 1c11: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1c14: aload 0
        // 1c15: sipush 3097
        // 1c18: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1c1b: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1c1e: astore 174
        // 1c20: aload 0
        // 1c21: new net/minecraft/util/datafix/fixes/FilteredBooksFix
        // 1c24: dup
        // 1c25: aload 174
        // 1c27: invokespecial net/minecraft/util/datafix/fixes/FilteredBooksFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 1c2a: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1c2d: aload 0
        // 1c2e: new net/minecraft/util/datafix/fixes/FilteredSignsFix
        // 1c31: dup
        // 1c32: aload 174
        // 1c34: invokespecial net/minecraft/util/datafix/fixes/FilteredSignsFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 1c37: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1c3a: ldc_w "minecraft:british"
        // 1c3d: ldc_w "minecraft:british_shorthair"
        // 1c40: invokestatic java/util/Map.of (Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/Map;
        // 1c43: astore 175
        // 1c45: aload 0
        // 1c46: new net/minecraft/util/datafix/fixes/VariantRenameFix
        // 1c49: dup
        // 1c4a: aload 174
        // 1c4c: ldc_w "Rename british shorthair"
        // 1c4f: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 1c52: ldc_w "minecraft:cat"
        // 1c55: aload 175
        // 1c57: invokespecial net/minecraft/util/datafix/fixes/VariantRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/lang/String;Ljava/util/Map;)V
        // 1c5a: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1c5d: aload 0
        // 1c5e: new net/minecraft/util/datafix/fixes/CriteriaRenameFix
        // 1c61: dup
        // 1c62: aload 174
        // 1c64: ldc_w "Migrate cat variant advancement for british shorthair"
        // 1c67: ldc_w "minecraft:husbandry/complete_catalogue"
        // 1c6a: aload 175
        // 1c6c: invokedynamic apply (Ljava/util/Map;)Ljava/util/function/UnaryOperator; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/DataFixers.lambda$addFixers$6 (Ljava/util/Map;Ljava/lang/String;)Ljava/lang/String;, (Ljava/lang/String;)Ljava/lang/String; ]
        // 1c71: invokespecial net/minecraft/util/datafix/fixes/CriteriaRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Ljava/util/function/UnaryOperator;)V
        // 1c74: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1c77: aload 0
        // 1c78: new net/minecraft/util/datafix/fixes/PoiTypeRemoveFix
        // 1c7b: dup
        // 1c7c: aload 174
        // 1c7e: ldc_w "Remove unpopulated villager PoI types"
        // 1c81: ldc_w "minecraft:unemployed"
        // 1c84: ldc_w "minecraft:nitwit"
        // 1c87: invokestatic java/util/Set.of (Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/Set;
        // 1c8a: dup
        // 1c8b: invokestatic java/util/Objects.requireNonNull (Ljava/lang/Object;)Ljava/lang/Object;
        // 1c8e: pop
        // 1c8f: invokedynamic test (Ljava/util/Set;)Ljava/util/function/Predicate; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Z, java/util/Set.contains (Ljava/lang/Object;)Z, (Ljava/lang/String;)Z ]
        // 1c94: invokespecial net/minecraft/util/datafix/fixes/PoiTypeRemoveFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Predicate;)V
        // 1c97: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1c9a: aload 0
        // 1c9b: sipush 3108
        // 1c9e: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1ca1: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1ca4: astore 176
        // 1ca6: aload 0
        // 1ca7: new net/minecraft/util/datafix/fixes/BlendingDataRemoveFromNetherEndFix
        // 1caa: dup
        // 1cab: aload 176
        // 1cad: invokespecial net/minecraft/util/datafix/fixes/BlendingDataRemoveFromNetherEndFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 1cb0: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1cb3: aload 0
        // 1cb4: sipush 3201
        // 1cb7: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1cba: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1cbd: astore 177
        // 1cbf: aload 0
        // 1cc0: new net/minecraft/util/datafix/fixes/OptionsProgrammerArtFix
        // 1cc3: dup
        // 1cc4: aload 177
        // 1cc6: invokespecial net/minecraft/util/datafix/fixes/OptionsProgrammerArtFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 1cc9: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1ccc: aload 0
        // 1ccd: sipush 3202
        // 1cd0: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3202.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 1cd5: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1cd8: astore 178
        // 1cda: aload 0
        // 1cdb: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 1cde: dup
        // 1cdf: aload 178
        // 1ce1: ldc_w "Added Hanging Sign"
        // 1ce4: getstatic net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 1ce7: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 1cea: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1ced: aload 0
        // 1cee: sipush 3203
        // 1cf1: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3203.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 1cf6: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1cf9: astore 179
        // 1cfb: aload 0
        // 1cfc: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 1cff: dup
        // 1d00: aload 179
        // 1d02: ldc_w "Added Camel"
        // 1d05: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 1d08: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 1d0b: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1d0e: aload 0
        // 1d0f: sipush 3204
        // 1d12: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3204.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 1d17: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1d1a: astore 180
        // 1d1c: aload 0
        // 1d1d: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 1d20: dup
        // 1d21: aload 180
        // 1d23: ldc_w "Added Chiseled Bookshelf"
        // 1d26: getstatic net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 1d29: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 1d2c: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1d2f: aload 0
        // 1d30: sipush 3209
        // 1d33: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1d36: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1d39: astore 181
        // 1d3b: aload 0
        // 1d3c: new net/minecraft/util/datafix/fixes/ItemStackSpawnEggFix
        // 1d3f: dup
        // 1d40: aload 181
        // 1d42: bipush 0
        // 1d43: ldc_w "minecraft:pig_spawn_egg"
        // 1d46: invokespecial net/minecraft/util/datafix/fixes/ItemStackSpawnEggFix.<init> (Lcom/mojang/datafixers/schemas/Schema;ZLjava/lang/String;)V
        // 1d49: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1d4c: aload 0
        // 1d4d: sipush 3214
        // 1d50: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1d53: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1d56: astore 182
        // 1d58: aload 0
        // 1d59: new net/minecraft/util/datafix/fixes/OptionsAmbientOcclusionFix
        // 1d5c: dup
        // 1d5d: aload 182
        // 1d5f: invokespecial net/minecraft/util/datafix/fixes/OptionsAmbientOcclusionFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 1d62: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1d65: aload 0
        // 1d66: sipush 3319
        // 1d69: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1d6c: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1d6f: astore 183
        // 1d71: aload 0
        // 1d72: new net/minecraft/util/datafix/fixes/OptionsAccessibilityOnboardFix
        // 1d75: dup
        // 1d76: aload 183
        // 1d78: invokespecial net/minecraft/util/datafix/fixes/OptionsAccessibilityOnboardFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 1d7b: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1d7e: aload 0
        // 1d7f: sipush 3322
        // 1d82: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1d85: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1d88: astore 184
        // 1d8a: aload 0
        // 1d8b: new net/minecraft/util/datafix/fixes/EffectDurationFix
        // 1d8e: dup
        // 1d8f: aload 184
        // 1d91: invokespecial net/minecraft/util/datafix/fixes/EffectDurationFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 1d94: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1d97: aload 0
        // 1d98: sipush 3325
        // 1d9b: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3325.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 1da0: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1da3: astore 185
        // 1da5: aload 0
        // 1da6: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 1da9: dup
        // 1daa: aload 185
        // 1dac: ldc_w "Added displays"
        // 1daf: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 1db2: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 1db5: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1db8: aload 0
        // 1db9: sipush 3326
        // 1dbc: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3326.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 1dc1: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1dc4: astore 186
        // 1dc6: aload 0
        // 1dc7: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 1dca: dup
        // 1dcb: aload 186
        // 1dcd: ldc_w "Added Sniffer"
        // 1dd0: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 1dd3: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 1dd6: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1dd9: aload 0
        // 1dda: sipush 3327
        // 1ddd: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3327.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 1de2: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1de5: astore 187
        // 1de7: aload 0
        // 1de8: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 1deb: dup
        // 1dec: aload 187
        // 1dee: ldc_w "Archaeology"
        // 1df1: getstatic net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 1df4: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 1df7: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1dfa: aload 0
        // 1dfb: sipush 3328
        // 1dfe: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3328.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 1e03: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1e06: astore 188
        // 1e08: aload 0
        // 1e09: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 1e0c: dup
        // 1e0d: aload 188
        // 1e0f: ldc_w "Added interaction"
        // 1e12: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 1e15: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 1e18: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1e1b: aload 0
        // 1e1c: sipush 3438
        // 1e1f: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3438.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 1e24: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1e27: astore 189
        // 1e29: aload 0
        // 1e2a: aload 189
        // 1e2c: ldc_w "Rename Suspicious Sand to Brushable Block"
        // 1e2f: ldc_w "minecraft:suspicious_sand"
        // 1e32: ldc_w "minecraft:brushable_block"
        // 1e35: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        // 1e38: invokestatic net/minecraft/util/datafix/fixes/BlockEntityRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/UnaryOperator;)Lcom/mojang/datafixers/DataFix;
        // 1e3b: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1e3e: aload 0
        // 1e3f: new net/minecraft/util/datafix/fixes/EntityBrushableBlockFieldsRenameFix
        // 1e42: dup
        // 1e43: aload 189
        // 1e45: invokespecial net/minecraft/util/datafix/fixes/EntityBrushableBlockFieldsRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 1e48: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1e4b: aload 0
        // 1e4c: aload 189
        // 1e4e: ldc_w "Pottery shard renaming"
        // 1e51: ldc_w "minecraft:pottery_shard_archer"
        // 1e54: ldc_w "minecraft:archer_pottery_shard"
        // 1e57: ldc_w "minecraft:pottery_shard_prize"
        // 1e5a: ldc_w "minecraft:prize_pottery_shard"
        // 1e5d: ldc_w "minecraft:pottery_shard_arms_up"
        // 1e60: ldc_w "minecraft:arms_up_pottery_shard"
        // 1e63: ldc_w "minecraft:pottery_shard_skull"
        // 1e66: ldc_w "minecraft:skull_pottery_shard"
        // 1e69: invokestatic com/google/common/collect/ImmutableMap.of (Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;
        // 1e6c: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 1e6f: invokestatic net/minecraft/util/datafix/fixes/ItemRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 1e72: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1e75: aload 0
        // 1e76: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 1e79: dup
        // 1e7a: aload 189
        // 1e7c: ldc_w "Added calibrated sculk sensor"
        // 1e7f: getstatic net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 1e82: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 1e85: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1e88: aload 0
        // 1e89: sipush 3439
        // 1e8c: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3439.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 1e91: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1e94: astore 190
        // 1e96: aload 0
        // 1e97: new net/minecraft/util/datafix/fixes/BlockEntitySignDoubleSidedEditableTextFix
        // 1e9a: dup
        // 1e9b: aload 190
        // 1e9d: ldc_w "Updated sign text format for Signs"
        // 1ea0: ldc_w "minecraft:sign"
        // 1ea3: invokespecial net/minecraft/util/datafix/fixes/BlockEntitySignDoubleSidedEditableTextFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;)V
        // 1ea6: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1ea9: aload 0
        // 1eaa: sipush 3439
        // 1ead: bipush 1
        // 1eae: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3439_1.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 1eb3: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1eb6: astore 191
        // 1eb8: aload 0
        // 1eb9: new net/minecraft/util/datafix/fixes/BlockEntitySignDoubleSidedEditableTextFix
        // 1ebc: dup
        // 1ebd: aload 191
        // 1ebf: ldc_w "Updated sign text format for Hanging Signs"
        // 1ec2: ldc_w "minecraft:hanging_sign"
        // 1ec5: invokespecial net/minecraft/util/datafix/fixes/BlockEntitySignDoubleSidedEditableTextFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;)V
        // 1ec8: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1ecb: aload 0
        // 1ecc: sipush 3440
        // 1ecf: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1ed2: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1ed5: astore 192
        // 1ed7: aload 0
        // 1ed8: new net/minecraft/util/datafix/fixes/NamespacedTypeRenameFix
        // 1edb: dup
        // 1edc: aload 192
        // 1ede: ldc_w "Replace experimental 1.20 overworld"
        // 1ee1: getstatic net/minecraft/util/datafix/fixes/References.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST Lcom/mojang/datafixers/DSL$TypeReference;
        // 1ee4: ldc_w "minecraft:overworld_update_1_20"
        // 1ee7: ldc_w "minecraft:overworld"
        // 1eea: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        // 1eed: invokespecial net/minecraft/util/datafix/fixes/NamespacedTypeRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/util/function/UnaryOperator;)V
        // 1ef0: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1ef3: aload 0
        // 1ef4: new net/minecraft/util/datafix/fixes/FeatureFlagRemoveFix
        // 1ef7: dup
        // 1ef8: aload 192
        // 1efa: ldc_w "Remove 1.20 feature toggle"
        // 1efd: ldc_w "minecraft:update_1_20"
        // 1f00: invokestatic java/util/Set.of (Ljava/lang/Object;)Ljava/util/Set;
        // 1f03: invokespecial net/minecraft/util/datafix/fixes/FeatureFlagRemoveFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/Set;)V
        // 1f06: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1f09: aload 0
        // 1f0a: sipush 3447
        // 1f0d: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1f10: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1f13: astore 193
        // 1f15: aload 0
        // 1f16: aload 193
        // 1f18: ldc_w "Pottery shard item renaming to Pottery sherd"
        // 1f1b: bipush 20
        // 1f1d: anewarray 2044
        // 1f20: dup
        // 1f21: bipush 0
        // 1f22: ldc_w "minecraft:angler_pottery_shard"
        // 1f25: aastore
        // 1f26: dup
        // 1f27: bipush 1
        // 1f28: ldc_w "minecraft:archer_pottery_shard"
        // 1f2b: aastore
        // 1f2c: dup
        // 1f2d: bipush 2
        // 1f2e: ldc_w "minecraft:arms_up_pottery_shard"
        // 1f31: aastore
        // 1f32: dup
        // 1f33: bipush 3
        // 1f34: ldc_w "minecraft:blade_pottery_shard"
        // 1f37: aastore
        // 1f38: dup
        // 1f39: bipush 4
        // 1f3a: ldc_w "minecraft:brewer_pottery_shard"
        // 1f3d: aastore
        // 1f3e: dup
        // 1f3f: bipush 5
        // 1f40: ldc_w "minecraft:burn_pottery_shard"
        // 1f43: aastore
        // 1f44: dup
        // 1f45: bipush 6
        // 1f47: ldc_w "minecraft:danger_pottery_shard"
        // 1f4a: aastore
        // 1f4b: dup
        // 1f4c: bipush 7
        // 1f4e: ldc_w "minecraft:explorer_pottery_shard"
        // 1f51: aastore
        // 1f52: dup
        // 1f53: bipush 8
        // 1f55: ldc_w "minecraft:friend_pottery_shard"
        // 1f58: aastore
        // 1f59: dup
        // 1f5a: bipush 9
        // 1f5c: ldc_w "minecraft:heart_pottery_shard"
        // 1f5f: aastore
        // 1f60: dup
        // 1f61: bipush 10
        // 1f63: ldc_w "minecraft:heartbreak_pottery_shard"
        // 1f66: aastore
        // 1f67: dup
        // 1f68: bipush 11
        // 1f6a: ldc_w "minecraft:howl_pottery_shard"
        // 1f6d: aastore
        // 1f6e: dup
        // 1f6f: bipush 12
        // 1f71: ldc_w "minecraft:miner_pottery_shard"
        // 1f74: aastore
        // 1f75: dup
        // 1f76: bipush 13
        // 1f78: ldc_w "minecraft:mourner_pottery_shard"
        // 1f7b: aastore
        // 1f7c: dup
        // 1f7d: bipush 14
        // 1f7f: ldc_w "minecraft:plenty_pottery_shard"
        // 1f82: aastore
        // 1f83: dup
        // 1f84: bipush 15
        // 1f86: ldc_w "minecraft:prize_pottery_shard"
        // 1f89: aastore
        // 1f8a: dup
        // 1f8b: bipush 16
        // 1f8d: ldc_w "minecraft:sheaf_pottery_shard"
        // 1f90: aastore
        // 1f91: dup
        // 1f92: bipush 17
        // 1f94: ldc_w "minecraft:shelter_pottery_shard"
        // 1f97: aastore
        // 1f98: dup
        // 1f99: bipush 18
        // 1f9b: ldc_w "minecraft:skull_pottery_shard"
        // 1f9e: aastore
        // 1f9f: dup
        // 1fa0: bipush 19
        // 1fa2: ldc_w "minecraft:snort_pottery_shard"
        // 1fa5: aastore
        // 1fa6: invokestatic java/util/stream/Stream.of ([Ljava/lang/Object;)Ljava/util/stream/Stream;
        // 1fa9: invokestatic java/util/function/Function.identity ()Ljava/util/function/Function;
        // 1fac: invokedynamic apply ()Ljava/util/function/Function; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/DataFixers.lambda$addFixers$7 (Ljava/lang/String;)Ljava/lang/String;, (Ljava/lang/String;)Ljava/lang/String; ]
        // 1fb1: invokestatic java/util/stream/Collectors.toMap (Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/stream/Collector;
        // 1fb4: invokeinterface java/util/stream/Stream.collect (Ljava/util/stream/Collector;)Ljava/lang/Object; 2
        // 1fb9: checkcast java/util/Map
        // 1fbc: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 1fbf: invokestatic net/minecraft/util/datafix/fixes/ItemRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 1fc2: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1fc5: aload 0
        // 1fc6: sipush 3448
        // 1fc9: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3448.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 1fce: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1fd1: astore 194
        // 1fd3: aload 0
        // 1fd4: new net/minecraft/util/datafix/fixes/DecoratedPotFieldRenameFix
        // 1fd7: dup
        // 1fd8: aload 194
        // 1fda: invokespecial net/minecraft/util/datafix/fixes/DecoratedPotFieldRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 1fdd: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 1fe0: aload 0
        // 1fe1: sipush 3450
        // 1fe4: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 1fe7: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 1fea: astore 195
        // 1fec: aload 0
        // 1fed: new net/minecraft/util/datafix/fixes/RemapChunkStatusFix
        // 1ff0: dup
        // 1ff1: aload 195
        // 1ff3: ldc_w "Remove liquid_carvers and heightmap chunk statuses"
        // 1ff6: ldc_w "minecraft:liquid_carvers"
        // 1ff9: ldc_w "minecraft:carvers"
        // 1ffc: ldc_w "minecraft:heightmaps"
        // 1fff: ldc_w "minecraft:spawn"
        // 2002: invokestatic java/util/Map.of (Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/Map;
        // 2005: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 2008: invokespecial net/minecraft/util/datafix/fixes/RemapChunkStatusFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/UnaryOperator;)V
        // 200b: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 200e: aload 0
        // 200f: sipush 3451
        // 2012: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 2015: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2018: astore 196
        // 201a: aload 0
        // 201b: new net/minecraft/util/datafix/fixes/ChunkDeleteLightFix
        // 201e: dup
        // 201f: aload 196
        // 2021: invokespecial net/minecraft/util/datafix/fixes/ChunkDeleteLightFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2024: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2027: aload 0
        // 2028: sipush 3459
        // 202b: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 202e: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2031: astore 197
        // 2033: aload 0
        // 2034: new net/minecraft/util/datafix/fixes/LegacyDragonFightFix
        // 2037: dup
        // 2038: aload 197
        // 203a: invokespecial net/minecraft/util/datafix/fixes/LegacyDragonFightFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 203d: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2040: aload 0
        // 2041: sipush 3564
        // 2044: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 2047: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 204a: astore 198
        // 204c: aload 0
        // 204d: new net/minecraft/util/datafix/fixes/DropInvalidSignDataFix
        // 2050: dup
        // 2051: aload 198
        // 2053: ldc_w "minecraft:sign"
        // 2056: invokespecial net/minecraft/util/datafix/fixes/DropInvalidSignDataFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;)V
        // 2059: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 205c: aload 0
        // 205d: sipush 3564
        // 2060: bipush 1
        // 2061: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 2064: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2067: astore 199
        // 2069: aload 0
        // 206a: new net/minecraft/util/datafix/fixes/DropInvalidSignDataFix
        // 206d: dup
        // 206e: aload 199
        // 2070: ldc_w "minecraft:hanging_sign"
        // 2073: invokespecial net/minecraft/util/datafix/fixes/DropInvalidSignDataFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;)V
        // 2076: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2079: aload 0
        // 207a: sipush 3565
        // 207d: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 2080: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2083: astore 200
        // 2085: aload 0
        // 2086: new net/minecraft/util/datafix/fixes/RandomSequenceSettingsFix
        // 2089: dup
        // 208a: aload 200
        // 208c: invokespecial net/minecraft/util/datafix/fixes/RandomSequenceSettingsFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 208f: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2092: aload 0
        // 2093: sipush 3566
        // 2096: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 2099: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 209c: astore 201
        // 209e: aload 0
        // 209f: new net/minecraft/util/datafix/fixes/ScoreboardDisplaySlotFix
        // 20a2: dup
        // 20a3: aload 201
        // 20a5: invokespecial net/minecraft/util/datafix/fixes/ScoreboardDisplaySlotFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 20a8: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 20ab: aload 0
        // 20ac: sipush 3568
        // 20af: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 20b2: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 20b5: astore 202
        // 20b7: aload 0
        // 20b8: new net/minecraft/util/datafix/fixes/MobEffectIdFix
        // 20bb: dup
        // 20bc: aload 202
        // 20be: invokespecial net/minecraft/util/datafix/fixes/MobEffectIdFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 20c1: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 20c4: aload 0
        // 20c5: sipush 3682
        // 20c8: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3682.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 20cd: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 20d0: astore 203
        // 20d2: aload 0
        // 20d3: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 20d6: dup
        // 20d7: aload 203
        // 20d9: ldc_w "Added Crafter"
        // 20dc: getstatic net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 20df: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 20e2: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 20e5: aload 0
        // 20e6: sipush 3683
        // 20e9: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3683.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 20ee: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 20f1: astore 204
        // 20f3: aload 0
        // 20f4: new net/minecraft/util/datafix/fixes/PrimedTntBlockStateFixer
        // 20f7: dup
        // 20f8: aload 204
        // 20fa: invokespecial net/minecraft/util/datafix/fixes/PrimedTntBlockStateFixer.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 20fd: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2100: aload 0
        // 2101: sipush 3685
        // 2104: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3685.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 2109: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 210c: astore 205
        // 210e: aload 0
        // 210f: new net/minecraft/util/datafix/fixes/FixProjectileStoredItem
        // 2112: dup
        // 2113: aload 205
        // 2115: invokespecial net/minecraft/util/datafix/fixes/FixProjectileStoredItem.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2118: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 211b: aload 0
        // 211c: sipush 3689
        // 211f: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3689.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 2124: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2127: astore 206
        // 2129: aload 0
        // 212a: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 212d: dup
        // 212e: aload 206
        // 2130: ldc_w "Added Breeze"
        // 2133: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 2136: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 2139: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 213c: aload 0
        // 213d: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 2140: dup
        // 2141: aload 206
        // 2143: ldc_w "Added Trial Spawner"
        // 2146: getstatic net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 2149: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 214c: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 214f: aload 0
        // 2150: sipush 3692
        // 2153: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 2156: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2159: astore 207
        // 215b: ldc_w "minecraft:grass"
        // 215e: ldc_w "minecraft:short_grass"
        // 2161: invokestatic java/util/Map.of (Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/Map;
        // 2164: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 2167: astore 208
        // 2169: aload 0
        // 216a: aload 207
        // 216c: ldc_w "Rename grass block to short_grass"
        // 216f: aload 208
        // 2171: invokestatic net/minecraft/util/datafix/fixes/BlockRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 2174: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2177: aload 0
        // 2178: aload 207
        // 217a: ldc_w "Rename grass item to short_grass"
        // 217d: aload 208
        // 217f: invokestatic net/minecraft/util/datafix/fixes/ItemRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 2182: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2185: aload 0
        // 2186: sipush 3799
        // 2189: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3799.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 218e: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2191: astore 209
        // 2193: aload 0
        // 2194: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 2197: dup
        // 2198: aload 209
        // 219a: ldc_w "Added Armadillo"
        // 219d: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 21a0: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 21a3: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 21a6: aload 0
        // 21a7: sipush 3800
        // 21aa: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 21ad: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 21b0: astore 210
        // 21b2: ldc_w "minecraft:scute"
        // 21b5: ldc_w "minecraft:turtle_scute"
        // 21b8: invokestatic java/util/Map.of (Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/Map;
        // 21bb: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/util/Map;)Ljava/util/function/UnaryOperator;
        // 21be: astore 211
        // 21c0: aload 0
        // 21c1: aload 210
        // 21c3: ldc_w "Rename scute item to turtle_scute"
        // 21c6: aload 211
        // 21c8: invokestatic net/minecraft/util/datafix/fixes/ItemRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 21cb: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 21ce: aload 0
        // 21cf: sipush 3803
        // 21d2: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 21d5: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 21d8: astore 212
        // 21da: aload 0
        // 21db: new net/minecraft/util/datafix/fixes/RenameEnchantmentsFix
        // 21de: dup
        // 21df: aload 212
        // 21e1: ldc_w "Rename sweeping enchant to sweeping_edge"
        // 21e4: ldc_w "minecraft:sweeping"
        // 21e7: ldc_w "minecraft:sweeping_edge"
        // 21ea: invokestatic java/util/Map.of (Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/Map;
        // 21ed: invokespecial net/minecraft/util/datafix/fixes/RenameEnchantmentsFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/Map;)V
        // 21f0: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 21f3: aload 0
        // 21f4: sipush 3807
        // 21f7: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3807.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 21fc: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 21ff: astore 213
        // 2201: aload 0
        // 2202: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 2205: dup
        // 2206: aload 213
        // 2208: ldc_w "Added Vault"
        // 220b: getstatic net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 220e: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 2211: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2214: aload 0
        // 2215: sipush 3807
        // 2218: bipush 1
        // 2219: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 221c: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 221f: astore 214
        // 2221: aload 0
        // 2222: new net/minecraft/util/datafix/fixes/MapBannerBlockPosFormatFix
        // 2225: dup
        // 2226: aload 214
        // 2228: invokespecial net/minecraft/util/datafix/fixes/MapBannerBlockPosFormatFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 222b: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 222e: aload 0
        // 222f: sipush 3808
        // 2232: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3808.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 2237: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 223a: astore 215
        // 223c: aload 0
        // 223d: new net/minecraft/util/datafix/fixes/HorseBodyArmorItemFix
        // 2240: dup
        // 2241: aload 215
        // 2243: ldc_w "minecraft:horse"
        // 2246: ldc_w "ArmorItem"
        // 2249: bipush 1
        // 224a: invokespecial net/minecraft/util/datafix/fixes/HorseBodyArmorItemFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Z)V
        // 224d: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2250: aload 0
        // 2251: sipush 3808
        // 2254: bipush 1
        // 2255: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3808_1.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 225a: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 225d: astore 216
        // 225f: aload 0
        // 2260: new net/minecraft/util/datafix/fixes/HorseBodyArmorItemFix
        // 2263: dup
        // 2264: aload 216
        // 2266: ldc_w "minecraft:llama"
        // 2269: ldc_w "DecorItem"
        // 226c: bipush 0
        // 226d: invokespecial net/minecraft/util/datafix/fixes/HorseBodyArmorItemFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Z)V
        // 2270: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2273: aload 0
        // 2274: sipush 3808
        // 2277: bipush 2
        // 2278: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3808_2.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 227d: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2280: astore 217
        // 2282: aload 0
        // 2283: new net/minecraft/util/datafix/fixes/HorseBodyArmorItemFix
        // 2286: dup
        // 2287: aload 217
        // 2289: ldc_w "minecraft:trader_llama"
        // 228c: ldc_w "DecorItem"
        // 228f: bipush 0
        // 2290: invokespecial net/minecraft/util/datafix/fixes/HorseBodyArmorItemFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Z)V
        // 2293: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2296: aload 0
        // 2297: sipush 3809
        // 229a: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 229d: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 22a0: astore 218
        // 22a2: aload 0
        // 22a3: new net/minecraft/util/datafix/fixes/ChestedHorsesInventoryZeroIndexingFix
        // 22a6: dup
        // 22a7: aload 218
        // 22a9: invokespecial net/minecraft/util/datafix/fixes/ChestedHorsesInventoryZeroIndexingFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 22ac: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 22af: aload 0
        // 22b0: sipush 3812
        // 22b3: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 22b6: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 22b9: astore 219
        // 22bb: aload 0
        // 22bc: new net/minecraft/util/datafix/fixes/FixWolfHealth
        // 22bf: dup
        // 22c0: aload 219
        // 22c2: invokespecial net/minecraft/util/datafix/fixes/FixWolfHealth.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 22c5: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 22c8: aload 0
        // 22c9: sipush 3813
        // 22cc: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3813.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 22d1: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 22d4: astore 220
        // 22d6: aload 0
        // 22d7: new net/minecraft/util/datafix/fixes/BlockPosFormatAndRenamesFix
        // 22da: dup
        // 22db: aload 220
        // 22dd: invokespecial net/minecraft/util/datafix/fixes/BlockPosFormatAndRenamesFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 22e0: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 22e3: aload 0
        // 22e4: sipush 3814
        // 22e7: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 22ea: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 22ed: astore 221
        // 22ef: aload 0
        // 22f0: new net/minecraft/util/datafix/fixes/AttributesRenameLegacy
        // 22f3: dup
        // 22f4: aload 221
        // 22f6: ldc_w "Rename jump strength attribute"
        // 22f9: ldc_w "minecraft:horse.jump_strength"
        // 22fc: ldc_w "minecraft:generic.jump_strength"
        // 22ff: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        // 2302: invokespecial net/minecraft/util/datafix/fixes/AttributesRenameLegacy.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/UnaryOperator;)V
        // 2305: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2308: aload 0
        // 2309: sipush 3816
        // 230c: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3816.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 2311: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2314: astore 222
        // 2316: aload 0
        // 2317: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 231a: dup
        // 231b: aload 222
        // 231d: ldc_w "Added Bogged"
        // 2320: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 2323: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 2326: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2329: aload 0
        // 232a: sipush 3818
        // 232d: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3818.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 2332: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2335: astore 223
        // 2337: aload 0
        // 2338: new net/minecraft/util/datafix/fixes/BeehiveFieldRenameFix
        // 233b: dup
        // 233c: aload 223
        // 233e: invokespecial net/minecraft/util/datafix/fixes/BeehiveFieldRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2341: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2344: aload 0
        // 2345: new net/minecraft/util/datafix/fixes/EmptyItemInHotbarFix
        // 2348: dup
        // 2349: aload 223
        // 234b: invokespecial net/minecraft/util/datafix/fixes/EmptyItemInHotbarFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 234e: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2351: aload 0
        // 2352: sipush 3818
        // 2355: bipush 1
        // 2356: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 2359: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 235c: astore 224
        // 235e: aload 0
        // 235f: new net/minecraft/util/datafix/fixes/BannerPatternFormatFix
        // 2362: dup
        // 2363: aload 224
        // 2365: invokespecial net/minecraft/util/datafix/fixes/BannerPatternFormatFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2368: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 236b: aload 0
        // 236c: sipush 3818
        // 236f: bipush 2
        // 2370: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 2373: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2376: astore 225
        // 2378: aload 0
        // 2379: new net/minecraft/util/datafix/fixes/TippedArrowPotionToItemFix
        // 237c: dup
        // 237d: aload 225
        // 237f: invokespecial net/minecraft/util/datafix/fixes/TippedArrowPotionToItemFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2382: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2385: aload 0
        // 2386: sipush 3818
        // 2389: bipush 3
        // 238a: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3818_3.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 238f: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2392: astore 226
        // 2394: aload 0
        // 2395: new net/minecraft/util/datafix/fixes/WriteAndReadFix
        // 2398: dup
        // 2399: aload 226
        // 239b: ldc_w "Inject data component types"
        // 239e: getstatic net/minecraft/util/datafix/fixes/References.DATA_COMPONENTS Lcom/mojang/datafixers/DSL$TypeReference;
        // 23a1: invokespecial net/minecraft/util/datafix/fixes/WriteAndReadFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 23a4: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 23a7: aload 0
        // 23a8: sipush 3818
        // 23ab: bipush 4
        // 23ac: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3818_4.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 23b1: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 23b4: astore 227
        // 23b6: aload 0
        // 23b7: new net/minecraft/util/datafix/fixes/ParticleUnflatteningFix
        // 23ba: dup
        // 23bb: aload 227
        // 23bd: invokespecial net/minecraft/util/datafix/fixes/ParticleUnflatteningFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 23c0: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 23c3: aload 0
        // 23c4: sipush 3818
        // 23c7: bipush 5
        // 23c8: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3818_5.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 23cd: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 23d0: astore 228
        // 23d2: aload 0
        // 23d3: new net/minecraft/util/datafix/fixes/ItemStackComponentizationFix
        // 23d6: dup
        // 23d7: aload 228
        // 23d9: invokespecial net/minecraft/util/datafix/fixes/ItemStackComponentizationFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 23dc: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 23df: aload 0
        // 23e0: sipush 3818
        // 23e3: bipush 6
        // 23e5: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 23e8: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (IILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 23eb: astore 229
        // 23ed: aload 0
        // 23ee: new net/minecraft/util/datafix/fixes/AreaEffectCloudPotionFix
        // 23f1: dup
        // 23f2: aload 229
        // 23f4: invokespecial net/minecraft/util/datafix/fixes/AreaEffectCloudPotionFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 23f7: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 23fa: aload 0
        // 23fb: sipush 3820
        // 23fe: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 2401: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2404: astore 230
        // 2406: aload 0
        // 2407: new net/minecraft/util/datafix/fixes/PlayerHeadBlockProfileFix
        // 240a: dup
        // 240b: aload 230
        // 240d: invokespecial net/minecraft/util/datafix/fixes/PlayerHeadBlockProfileFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2410: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2413: aload 0
        // 2414: new net/minecraft/util/datafix/fixes/LodestoneCompassComponentFix
        // 2417: dup
        // 2418: aload 230
        // 241a: invokespecial net/minecraft/util/datafix/fixes/LodestoneCompassComponentFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 241d: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2420: aload 0
        // 2421: sipush 3825
        // 2424: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3825.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 2429: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 242c: astore 231
        // 242e: aload 0
        // 242f: new net/minecraft/util/datafix/fixes/ItemStackCustomNameToOverrideComponentFix
        // 2432: dup
        // 2433: aload 231
        // 2435: invokespecial net/minecraft/util/datafix/fixes/ItemStackCustomNameToOverrideComponentFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2438: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 243b: aload 0
        // 243c: new net/minecraft/util/datafix/fixes/BannerEntityCustomNameToOverrideComponentFix
        // 243f: dup
        // 2440: aload 231
        // 2442: invokespecial net/minecraft/util/datafix/fixes/BannerEntityCustomNameToOverrideComponentFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2445: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2448: aload 0
        // 2449: new net/minecraft/util/datafix/fixes/TrialSpawnerConfigFix
        // 244c: dup
        // 244d: aload 231
        // 244f: invokespecial net/minecraft/util/datafix/fixes/TrialSpawnerConfigFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2452: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2455: aload 0
        // 2456: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 2459: dup
        // 245a: aload 231
        // 245c: ldc_w "Added Ominous Item Spawner"
        // 245f: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 2462: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 2465: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2468: aload 0
        // 2469: sipush 3828
        // 246c: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 246f: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2472: astore 232
        // 2474: aload 0
        // 2475: new net/minecraft/util/datafix/fixes/EmptyItemInVillagerTradeFix
        // 2478: dup
        // 2479: aload 232
        // 247b: invokespecial net/minecraft/util/datafix/fixes/EmptyItemInVillagerTradeFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 247e: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2481: aload 0
        // 2482: sipush 3833
        // 2485: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 2488: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 248b: astore 233
        // 248d: aload 0
        // 248e: new net/minecraft/util/datafix/fixes/RemoveEmptyItemInBrushableBlockFix
        // 2491: dup
        // 2492: aload 233
        // 2494: invokespecial net/minecraft/util/datafix/fixes/RemoveEmptyItemInBrushableBlockFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2497: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 249a: aload 0
        // 249b: sipush 3938
        // 249e: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V3938.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 24a3: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 24a6: astore 234
        // 24a8: aload 0
        // 24a9: new net/minecraft/util/datafix/fixes/ProjectileStoredWeaponFix
        // 24ac: dup
        // 24ad: aload 234
        // 24af: invokespecial net/minecraft/util/datafix/fixes/ProjectileStoredWeaponFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 24b2: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 24b5: aload 0
        // 24b6: sipush 3939
        // 24b9: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 24bc: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 24bf: astore 235
        // 24c1: aload 0
        // 24c2: new net/minecraft/util/datafix/fixes/FeatureFlagRemoveFix
        // 24c5: dup
        // 24c6: aload 235
        // 24c8: ldc_w "Remove 1.21 feature toggle"
        // 24cb: ldc_w "minecraft:update_1_21"
        // 24ce: invokestatic java/util/Set.of (Ljava/lang/Object;)Ljava/util/Set;
        // 24d1: invokespecial net/minecraft/util/datafix/fixes/FeatureFlagRemoveFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/Set;)V
        // 24d4: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 24d7: aload 0
        // 24d8: sipush 3943
        // 24db: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 24de: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 24e1: astore 236
        // 24e3: aload 0
        // 24e4: new net/minecraft/util/datafix/fixes/OptionsMenuBlurrinessFix
        // 24e7: dup
        // 24e8: aload 236
        // 24ea: invokespecial net/minecraft/util/datafix/fixes/OptionsMenuBlurrinessFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 24ed: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 24f0: aload 0
        // 24f1: sipush 3945
        // 24f4: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 24f7: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 24fa: astore 237
        // 24fc: aload 0
        // 24fd: new net/minecraft/util/datafix/fixes/AttributeModifierIdFix
        // 2500: dup
        // 2501: aload 237
        // 2503: invokespecial net/minecraft/util/datafix/fixes/AttributeModifierIdFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2506: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2509: aload 0
        // 250a: new net/minecraft/util/datafix/fixes/JukeboxTicksSinceSongStartedFix
        // 250d: dup
        // 250e: aload 237
        // 2510: invokespecial net/minecraft/util/datafix/fixes/JukeboxTicksSinceSongStartedFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2513: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2516: aload 0
        // 2517: sipush 4054
        // 251a: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 251d: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2520: astore 238
        // 2522: aload 0
        // 2523: new net/minecraft/util/datafix/fixes/OminousBannerRarityFix
        // 2526: dup
        // 2527: aload 238
        // 2529: invokespecial net/minecraft/util/datafix/fixes/OminousBannerRarityFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 252c: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 252f: aload 0
        // 2530: sipush 4055
        // 2533: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 2536: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2539: astore 239
        // 253b: aload 0
        // 253c: new net/minecraft/util/datafix/fixes/AttributeIdPrefixFix
        // 253f: dup
        // 2540: aload 239
        // 2542: invokespecial net/minecraft/util/datafix/fixes/AttributeIdPrefixFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2545: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2548: aload 0
        // 2549: sipush 4057
        // 254c: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 254f: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2552: astore 240
        // 2554: aload 0
        // 2555: new net/minecraft/util/datafix/fixes/CarvingStepRemoveFix
        // 2558: dup
        // 2559: aload 240
        // 255b: invokespecial net/minecraft/util/datafix/fixes/CarvingStepRemoveFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 255e: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2561: aload 0
        // 2562: sipush 4059
        // 2565: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V4059.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 256a: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 256d: astore 241
        // 256f: aload 0
        // 2570: new net/minecraft/util/datafix/fixes/FoodToConsumableFix
        // 2573: dup
        // 2574: aload 241
        // 2576: invokespecial net/minecraft/util/datafix/fixes/FoodToConsumableFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2579: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 257c: aload 0
        // 257d: sipush 4061
        // 2580: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 2583: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2586: astore 242
        // 2588: aload 0
        // 2589: new net/minecraft/util/datafix/fixes/TrialSpawnerConfigInRegistryFix
        // 258c: dup
        // 258d: aload 242
        // 258f: invokespecial net/minecraft/util/datafix/fixes/TrialSpawnerConfigInRegistryFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2592: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2595: aload 0
        // 2596: sipush 4064
        // 2599: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 259c: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 259f: astore 243
        // 25a1: aload 0
        // 25a2: new net/minecraft/util/datafix/fixes/FireResistantToDamageResistantComponentFix
        // 25a5: dup
        // 25a6: aload 243
        // 25a8: invokespecial net/minecraft/util/datafix/fixes/FireResistantToDamageResistantComponentFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 25ab: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 25ae: aload 0
        // 25af: sipush 4067
        // 25b2: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V4067.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 25b7: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 25ba: astore 244
        // 25bc: aload 0
        // 25bd: new net/minecraft/util/datafix/fixes/BoatSplitFix
        // 25c0: dup
        // 25c1: aload 244
        // 25c3: invokespecial net/minecraft/util/datafix/fixes/BoatSplitFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 25c6: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 25c9: aload 0
        // 25ca: new net/minecraft/util/datafix/fixes/FeatureFlagRemoveFix
        // 25cd: dup
        // 25ce: aload 244
        // 25d0: ldc_w "Remove Bundle experimental feature flag"
        // 25d3: ldc_w "minecraft:bundle"
        // 25d6: invokestatic java/util/Set.of (Ljava/lang/Object;)Ljava/util/Set;
        // 25d9: invokespecial net/minecraft/util/datafix/fixes/FeatureFlagRemoveFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/Set;)V
        // 25dc: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 25df: aload 0
        // 25e0: sipush 4068
        // 25e3: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 25e6: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 25e9: astore 245
        // 25eb: aload 0
        // 25ec: new net/minecraft/util/datafix/fixes/LockComponentPredicateFix
        // 25ef: dup
        // 25f0: aload 245
        // 25f2: invokespecial net/minecraft/util/datafix/fixes/LockComponentPredicateFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 25f5: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 25f8: aload 0
        // 25f9: new net/minecraft/util/datafix/fixes/ContainerBlockEntityLockPredicateFix
        // 25fc: dup
        // 25fd: aload 245
        // 25ff: invokespecial net/minecraft/util/datafix/fixes/ContainerBlockEntityLockPredicateFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2602: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2605: aload 0
        // 2606: sipush 4070
        // 2609: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V4070.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 260e: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2611: astore 246
        // 2613: aload 0
        // 2614: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 2617: dup
        // 2618: aload 246
        // 261a: ldc_w "Added Pale Oak Boat and Pale Oak Chest Boat"
        // 261d: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 2620: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 2623: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2626: aload 0
        // 2627: sipush 4071
        // 262a: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V4071.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 262f: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2632: astore 247
        // 2634: aload 0
        // 2635: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 2638: dup
        // 2639: aload 247
        // 263b: ldc_w "Added Creaking"
        // 263e: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 2641: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 2644: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2647: aload 0
        // 2648: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 264b: dup
        // 264c: aload 247
        // 264e: ldc_w "Added Creaking Heart"
        // 2651: getstatic net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 2654: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 2657: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 265a: aload 0
        // 265b: sipush 4081
        // 265e: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 2661: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2664: astore 248
        // 2666: aload 0
        // 2667: new net/minecraft/util/datafix/fixes/EntitySalmonSizeFix
        // 266a: dup
        // 266b: aload 248
        // 266d: invokespecial net/minecraft/util/datafix/fixes/EntitySalmonSizeFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2670: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2673: aload 0
        // 2674: sipush 4173
        // 2677: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 267a: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 267d: astore 249
        // 267f: aload 0
        // 2680: new net/minecraft/util/datafix/fixes/EntityFieldsRenameFix
        // 2683: dup
        // 2684: aload 249
        // 2686: ldc_w "Rename TNT Minecart fuse"
        // 2689: ldc_w "minecraft:tnt_minecart"
        // 268c: ldc_w "TNTFuse"
        // 268f: ldc_w "fuse"
        // 2692: invokestatic java/util/Map.of (Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/Map;
        // 2695: invokespecial net/minecraft/util/datafix/fixes/EntityFieldsRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Ljava/util/Map;)V
        // 2698: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 269b: aload 0
        // 269c: sipush 4175
        // 269f: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 26a2: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 26a5: astore 250
        // 26a7: aload 0
        // 26a8: new net/minecraft/util/datafix/fixes/EquippableAssetRenameFix
        // 26ab: dup
        // 26ac: aload 250
        // 26ae: invokespecial net/minecraft/util/datafix/fixes/EquippableAssetRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 26b1: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 26b4: aload 0
        // 26b5: new net/minecraft/util/datafix/fixes/CustomModelDataExpandFix
        // 26b8: dup
        // 26b9: aload 250
        // 26bb: invokespecial net/minecraft/util/datafix/fixes/CustomModelDataExpandFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 26be: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 26c1: aload 0
        // 26c2: sipush 4176
        // 26c5: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 26c8: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 26cb: astore 251
        // 26cd: aload 0
        // 26ce: new net/minecraft/util/datafix/fixes/InvalidBlockEntityLockFix
        // 26d1: dup
        // 26d2: aload 251
        // 26d4: invokespecial net/minecraft/util/datafix/fixes/InvalidBlockEntityLockFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 26d7: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 26da: aload 0
        // 26db: new net/minecraft/util/datafix/fixes/InvalidLockComponentFix
        // 26de: dup
        // 26df: aload 251
        // 26e1: invokespecial net/minecraft/util/datafix/fixes/InvalidLockComponentFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 26e4: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 26e7: aload 0
        // 26e8: sipush 4180
        // 26eb: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 26ee: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 26f1: astore 252
        // 26f3: aload 0
        // 26f4: new net/minecraft/util/datafix/fixes/FeatureFlagRemoveFix
        // 26f7: dup
        // 26f8: aload 252
        // 26fa: ldc_w "Remove Winter Drop toggle"
        // 26fd: ldc_w "minecraft:winter_drop"
        // 2700: invokestatic java/util/Set.of (Ljava/lang/Object;)Ljava/util/Set;
        // 2703: invokespecial net/minecraft/util/datafix/fixes/FeatureFlagRemoveFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/Set;)V
        // 2706: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2709: aload 0
        // 270a: sipush 4181
        // 270d: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 2710: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2713: astore 253
        // 2715: aload 0
        // 2716: new net/minecraft/util/datafix/fixes/BlockEntityFurnaceBurnTimeFix
        // 2719: dup
        // 271a: aload 253
        // 271c: ldc_w "minecraft:furnace"
        // 271f: invokespecial net/minecraft/util/datafix/fixes/BlockEntityFurnaceBurnTimeFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;)V
        // 2722: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2725: aload 0
        // 2726: new net/minecraft/util/datafix/fixes/BlockEntityFurnaceBurnTimeFix
        // 2729: dup
        // 272a: aload 253
        // 272c: ldc_w "minecraft:smoker"
        // 272f: invokespecial net/minecraft/util/datafix/fixes/BlockEntityFurnaceBurnTimeFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;)V
        // 2732: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2735: aload 0
        // 2736: new net/minecraft/util/datafix/fixes/BlockEntityFurnaceBurnTimeFix
        // 2739: dup
        // 273a: aload 253
        // 273c: ldc_w "minecraft:blast_furnace"
        // 273f: invokespecial net/minecraft/util/datafix/fixes/BlockEntityFurnaceBurnTimeFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;)V
        // 2742: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2745: aload 0
        // 2746: sipush 4187
        // 2749: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 274c: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 274f: astore 254
        // 2751: aload 0
        // 2752: new net/minecraft/util/datafix/fixes/EntityAttributeBaseValueFix
        // 2755: dup
        // 2756: aload 254
        // 2758: ldc_w "Villager follow range fix undo"
        // 275b: ldc_w "minecraft:villager"
        // 275e: ldc_w "minecraft:follow_range"
        // 2761: invokedynamic applyAsDouble ()Ljava/util/function/DoubleUnaryOperator; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (D)D, net/minecraft/util/datafix/DataFixers.lambda$addFixers$8 (D)D, (D)D ]
        // 2766: invokespecial net/minecraft/util/datafix/fixes/EntityAttributeBaseValueFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/function/DoubleUnaryOperator;)V
        // 2769: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 276c: aload 0
        // 276d: new net/minecraft/util/datafix/fixes/EntityAttributeBaseValueFix
        // 2770: dup
        // 2771: aload 254
        // 2773: ldc_w "Bee follow range fix"
        // 2776: ldc_w "minecraft:bee"
        // 2779: ldc_w "minecraft:follow_range"
        // 277c: invokedynamic applyAsDouble ()Ljava/util/function/DoubleUnaryOperator; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (D)D, net/minecraft/util/datafix/DataFixers.lambda$addFixers$9 (D)D, (D)D ]
        // 2781: invokespecial net/minecraft/util/datafix/fixes/EntityAttributeBaseValueFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/function/DoubleUnaryOperator;)V
        // 2784: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2787: aload 0
        // 2788: new net/minecraft/util/datafix/fixes/EntityAttributeBaseValueFix
        // 278b: dup
        // 278c: aload 254
        // 278e: ldc_w "Allay follow range fix"
        // 2791: ldc_w "minecraft:allay"
        // 2794: ldc_w "minecraft:follow_range"
        // 2797: invokedynamic applyAsDouble ()Ljava/util/function/DoubleUnaryOperator; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (D)D, net/minecraft/util/datafix/DataFixers.lambda$addFixers$10 (D)D, (D)D ]
        // 279c: invokespecial net/minecraft/util/datafix/fixes/EntityAttributeBaseValueFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/function/DoubleUnaryOperator;)V
        // 279f: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 27a2: aload 0
        // 27a3: new net/minecraft/util/datafix/fixes/EntityAttributeBaseValueFix
        // 27a6: dup
        // 27a7: aload 254
        // 27a9: ldc_w "Llama follow range fix"
        // 27ac: ldc_w "minecraft:llama"
        // 27af: ldc_w "minecraft:follow_range"
        // 27b2: invokedynamic applyAsDouble ()Ljava/util/function/DoubleUnaryOperator; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (D)D, net/minecraft/util/datafix/DataFixers.lambda$addFixers$11 (D)D, (D)D ]
        // 27b7: invokespecial net/minecraft/util/datafix/fixes/EntityAttributeBaseValueFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/function/DoubleUnaryOperator;)V
        // 27ba: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 27bd: aload 0
        // 27be: new net/minecraft/util/datafix/fixes/EntityAttributeBaseValueFix
        // 27c1: dup
        // 27c2: aload 254
        // 27c4: ldc_w "Piglin Brute follow range fix"
        // 27c7: ldc_w "minecraft:piglin_brute"
        // 27ca: ldc_w "minecraft:follow_range"
        // 27cd: invokedynamic applyAsDouble ()Ljava/util/function/DoubleUnaryOperator; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (D)D, net/minecraft/util/datafix/DataFixers.lambda$addFixers$12 (D)D, (D)D ]
        // 27d2: invokespecial net/minecraft/util/datafix/fixes/EntityAttributeBaseValueFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/function/DoubleUnaryOperator;)V
        // 27d5: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 27d8: aload 0
        // 27d9: new net/minecraft/util/datafix/fixes/EntityAttributeBaseValueFix
        // 27dc: dup
        // 27dd: aload 254
        // 27df: ldc_w "Warden follow range fix"
        // 27e2: ldc_w "minecraft:warden"
        // 27e5: ldc_w "minecraft:follow_range"
        // 27e8: invokedynamic applyAsDouble ()Ljava/util/function/DoubleUnaryOperator; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (D)D, net/minecraft/util/datafix/DataFixers.lambda$addFixers$13 (D)D, (D)D ]
        // 27ed: invokespecial net/minecraft/util/datafix/fixes/EntityAttributeBaseValueFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/function/DoubleUnaryOperator;)V
        // 27f0: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 27f3: aload 0
        // 27f4: sipush 4290
        // 27f7: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V4290.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 27fc: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 27ff: astore 255
        // 2801: aload 0
        // 2802: new net/minecraft/util/datafix/fixes/UnflattenTextComponentFix
        // 2805: dup
        // 2806: aload 255
        // 2808: invokespecial net/minecraft/util/datafix/fixes/UnflattenTextComponentFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 280b: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 280e: aload 0
        // 280f: sipush 4291
        // 2812: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 2815: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2818: wide astore 256
        // 281c: aload 0
        // 281d: new net/minecraft/util/datafix/fixes/LegacyHoverEventFix
        // 2820: dup
        // 2821: wide aload 256
        // 2825: invokespecial net/minecraft/util/datafix/fixes/LegacyHoverEventFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2828: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 282b: aload 0
        // 282c: new net/minecraft/util/datafix/fixes/TextComponentStringifiedFlagsFix
        // 282f: dup
        // 2830: wide aload 256
        // 2834: invokespecial net/minecraft/util/datafix/fixes/TextComponentStringifiedFlagsFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2837: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 283a: aload 0
        // 283b: sipush 4292
        // 283e: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V4292.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 2843: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2846: wide astore 257
        // 284a: aload 0
        // 284b: new net/minecraft/util/datafix/fixes/TextComponentHoverAndClickEventFix
        // 284e: dup
        // 284f: wide aload 257
        // 2853: invokespecial net/minecraft/util/datafix/fixes/TextComponentHoverAndClickEventFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2856: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2859: aload 0
        // 285a: sipush 4293
        // 285d: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 2860: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2863: wide astore 258
        // 2867: aload 0
        // 2868: new net/minecraft/util/datafix/fixes/DropChancesFormatFix
        // 286b: dup
        // 286c: wide aload 258
        // 2870: invokespecial net/minecraft/util/datafix/fixes/DropChancesFormatFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2873: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2876: aload 0
        // 2877: sipush 4294
        // 287a: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 287d: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2880: wide astore 259
        // 2884: aload 0
        // 2885: new net/minecraft/util/datafix/fixes/BlockPropertyRenameAndFix
        // 2888: dup
        // 2889: wide aload 259
        // 288d: ldc_w "CreakingHeartBlockStateFix"
        // 2890: ldc_w "minecraft:creaking_heart"
        // 2893: ldc_w "active"
        // 2896: ldc_w "creaking_heart_state"
        // 2899: invokedynamic apply ()Ljava/util/function/UnaryOperator; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/DataFixers.lambda$addFixers$14 (Ljava/lang/String;)Ljava/lang/String;, (Ljava/lang/String;)Ljava/lang/String; ]
        // 289e: invokespecial net/minecraft/util/datafix/fixes/BlockPropertyRenameAndFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/function/UnaryOperator;)V
        // 28a1: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 28a4: aload 0
        // 28a5: sipush 4295
        // 28a8: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 28ab: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 28ae: wide astore 260
        // 28b2: aload 0
        // 28b3: new net/minecraft/util/datafix/fixes/BlendingDataFix
        // 28b6: dup
        // 28b7: wide aload 260
        // 28bb: invokespecial net/minecraft/util/datafix/fixes/BlendingDataFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 28be: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 28c1: aload 0
        // 28c2: sipush 4296
        // 28c5: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 28c8: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 28cb: wide astore 261
        // 28cf: aload 0
        // 28d0: new net/minecraft/util/datafix/fixes/AreaEffectCloudDurationScaleFix
        // 28d3: dup
        // 28d4: wide aload 261
        // 28d8: invokespecial net/minecraft/util/datafix/fixes/AreaEffectCloudDurationScaleFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 28db: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 28de: aload 0
        // 28df: sipush 4297
        // 28e2: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 28e5: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 28e8: wide astore 262
        // 28ec: aload 0
        // 28ed: new net/minecraft/util/datafix/fixes/ForcedChunkToTicketFix
        // 28f0: dup
        // 28f1: wide aload 262
        // 28f5: invokespecial net/minecraft/util/datafix/fixes/ForcedChunkToTicketFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 28f8: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 28fb: aload 0
        // 28fc: sipush 4299
        // 28ff: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 2902: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2905: wide astore 263
        // 2909: aload 0
        // 290a: new net/minecraft/util/datafix/fixes/EntitySpawnerItemVariantComponentFix
        // 290d: dup
        // 290e: wide aload 263
        // 2912: invokespecial net/minecraft/util/datafix/fixes/EntitySpawnerItemVariantComponentFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2915: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2918: aload 0
        // 2919: sipush 4300
        // 291c: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V4300.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 2921: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2924: wide astore 264
        // 2928: aload 0
        // 2929: new net/minecraft/util/datafix/fixes/SaddleEquipmentSlotFix
        // 292c: dup
        // 292d: wide aload 264
        // 2931: invokespecial net/minecraft/util/datafix/fixes/SaddleEquipmentSlotFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2934: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2937: aload 0
        // 2938: sipush 4301
        // 293b: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V4301.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 2940: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2943: wide astore 265
        // 2947: aload 0
        // 2948: new net/minecraft/util/datafix/fixes/EquipmentFormatFix
        // 294b: dup
        // 294c: wide aload 265
        // 2950: invokespecial net/minecraft/util/datafix/fixes/EquipmentFormatFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2953: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2956: aload 0
        // 2957: sipush 4302
        // 295a: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V4302.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 295f: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2962: wide astore 266
        // 2966: aload 0
        // 2967: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 296a: dup
        // 296b: wide aload 266
        // 296f: ldc_w "Added Test and Test Instance Block Entities"
        // 2972: getstatic net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 2975: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 2978: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 297b: aload 0
        // 297c: sipush 4303
        // 297f: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 2982: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2985: wide astore 267
        // 2989: aload 0
        // 298a: new net/minecraft/util/datafix/fixes/EntityFallDistanceFloatToDoubleFix
        // 298d: dup
        // 298e: wide aload 267
        // 2992: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 2995: invokespecial net/minecraft/util/datafix/fixes/EntityFallDistanceFloatToDoubleFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 2998: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 299b: aload 0
        // 299c: new net/minecraft/util/datafix/fixes/EntityFallDistanceFloatToDoubleFix
        // 299f: dup
        // 29a0: wide aload 267
        // 29a4: getstatic net/minecraft/util/datafix/fixes/References.PLAYER Lcom/mojang/datafixers/DSL$TypeReference;
        // 29a7: invokespecial net/minecraft/util/datafix/fixes/EntityFallDistanceFloatToDoubleFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 29aa: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 29ad: aload 0
        // 29ae: sipush 4305
        // 29b1: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 29b4: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 29b7: wide astore 268
        // 29bb: aload 0
        // 29bc: new net/minecraft/util/datafix/fixes/BlockPropertyRenameAndFix
        // 29bf: dup
        // 29c0: wide aload 268
        // 29c4: ldc_w "rename test block mode"
        // 29c7: ldc_w "minecraft:test_block"
        // 29ca: ldc_w "test_block_mode"
        // 29cd: ldc_w "mode"
        // 29d0: invokedynamic apply ()Ljava/util/function/UnaryOperator; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/DataFixers.lambda$addFixers$15 (Ljava/lang/String;)Ljava/lang/String;, (Ljava/lang/String;)Ljava/lang/String; ]
        // 29d5: invokespecial net/minecraft/util/datafix/fixes/BlockPropertyRenameAndFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/function/UnaryOperator;)V
        // 29d8: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 29db: aload 0
        // 29dc: sipush 4306
        // 29df: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V4306.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 29e4: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 29e7: wide astore 269
        // 29eb: aload 0
        // 29ec: new net/minecraft/util/datafix/fixes/ThrownPotionSplitFix
        // 29ef: dup
        // 29f0: wide aload 269
        // 29f4: invokespecial net/minecraft/util/datafix/fixes/ThrownPotionSplitFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 29f7: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 29fa: aload 0
        // 29fb: sipush 4307
        // 29fe: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V4307.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 2a03: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2a06: wide astore 270
        // 2a0a: aload 0
        // 2a0b: new net/minecraft/util/datafix/fixes/TooltipDisplayComponentFix
        // 2a0e: dup
        // 2a0f: wide aload 270
        // 2a13: invokespecial net/minecraft/util/datafix/fixes/TooltipDisplayComponentFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2a16: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2a19: aload 0
        // 2a1a: sipush 4309
        // 2a1d: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 2a20: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2a23: wide astore 271
        // 2a27: aload 0
        // 2a28: new net/minecraft/util/datafix/fixes/RaidRenamesDataFix
        // 2a2b: dup
        // 2a2c: wide aload 271
        // 2a30: invokespecial net/minecraft/util/datafix/fixes/RaidRenamesDataFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2a33: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2a36: aload 0
        // 2a37: new net/minecraft/util/datafix/fixes/ChunkTicketUnpackPosFix
        // 2a3a: dup
        // 2a3b: wide aload 271
        // 2a3f: invokespecial net/minecraft/util/datafix/fixes/ChunkTicketUnpackPosFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2a42: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2a45: aload 0
        // 2a46: sipush 4311
        // 2a49: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 2a4c: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2a4f: wide astore 272
        // 2a53: aload 0
        // 2a54: new net/minecraft/util/datafix/fixes/AdvancementsRenameFix
        // 2a57: dup
        // 2a58: wide aload 272
        // 2a5c: bipush 0
        // 2a5d: ldc_w "Use lodestone category change"
        // 2a60: ldc_w "minecraft:nether/use_lodestone"
        // 2a63: ldc_w "minecraft:adventure/use_lodestone"
        // 2a66: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        // 2a69: invokespecial net/minecraft/util/datafix/fixes/AdvancementsRenameFix.<init> (Lcom/mojang/datafixers/schemas/Schema;ZLjava/lang/String;Ljava/util/function/Function;)V
        // 2a6c: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2a6f: aload 0
        // 2a70: sipush 4312
        // 2a73: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V4312.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 2a78: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2a7b: wide astore 273
        // 2a7f: aload 0
        // 2a80: new net/minecraft/util/datafix/fixes/PlayerEquipmentFix
        // 2a83: dup
        // 2a84: wide aload 273
        // 2a88: invokespecial net/minecraft/util/datafix/fixes/PlayerEquipmentFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2a8b: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2a8e: aload 0
        // 2a8f: sipush 4314
        // 2a92: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 2a95: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2a98: wide astore 274
        // 2a9c: aload 0
        // 2a9d: new net/minecraft/util/datafix/fixes/InlineBlockPosFormatFix
        // 2aa0: dup
        // 2aa1: wide aload 274
        // 2aa5: invokespecial net/minecraft/util/datafix/fixes/InlineBlockPosFormatFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2aa8: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2aab: aload 0
        // 2aac: sipush 4420
        // 2aaf: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V4420.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 2ab4: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2ab7: wide astore 275
        // 2abb: aload 0
        // 2abc: new net/minecraft/util/datafix/fixes/NamedEntityConvertUncheckedFix
        // 2abf: dup
        // 2ac0: wide aload 275
        // 2ac4: ldc_w "AreaEffectCloudCustomParticleFix"
        // 2ac7: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 2aca: ldc_w "minecraft:area_effect_cloud"
        // 2acd: invokespecial net/minecraft/util/datafix/fixes/NamedEntityConvertUncheckedFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/lang/String;)V
        // 2ad0: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2ad3: aload 0
        // 2ad4: sipush 4421
        // 2ad7: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V4421.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 2adc: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2adf: wide astore 276
        // 2ae3: aload 0
        // 2ae4: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 2ae7: dup
        // 2ae8: wide aload 276
        // 2aec: ldc_w "Added Happy Ghast"
        // 2aef: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 2af2: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 2af5: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2af8: aload 0
        // 2af9: sipush 4424
        // 2afc: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 2aff: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2b02: wide astore 277
        // 2b06: aload 0
        // 2b07: new net/minecraft/util/datafix/fixes/FeatureFlagRemoveFix
        // 2b0a: dup
        // 2b0b: wide aload 277
        // 2b0f: ldc_w "Remove Locator Bar experimental feature flag"
        // 2b12: ldc_w "minecraft:locator_bar"
        // 2b15: invokestatic java/util/Set.of (Ljava/lang/Object;)Ljava/util/Set;
        // 2b18: invokespecial net/minecraft/util/datafix/fixes/FeatureFlagRemoveFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/Set;)V
        // 2b1b: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2b1e: aload 0
        // 2b1f: new net/minecraft/util/datafix/fixes/AddFieldFix
        // 2b22: dup
        // 2b23: wide aload 277
        // 2b27: getstatic net/minecraft/util/datafix/fixes/References.PLAYER Lcom/mojang/datafixers/DSL$TypeReference;
        // 2b2a: ldc_w "style"
        // 2b2d: invokedynamic apply ()Ljava/util/function/Function; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/DataFixers.lambda$addFixers$16 (Lcom/mojang/serialization/Dynamic;)Lcom/mojang/serialization/Dynamic;, (Lcom/mojang/serialization/Dynamic;)Lcom/mojang/serialization/Dynamic; ]
        // 2b32: bipush 1
        // 2b33: anewarray 2044
        // 2b36: dup
        // 2b37: bipush 0
        // 2b38: ldc_w "locator_bar_icon"
        // 2b3b: aastore
        // 2b3c: invokespecial net/minecraft/util/datafix/fixes/AddFieldFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/lang/String;Ljava/util/function/Function;[Ljava/lang/String;)V
        // 2b3f: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2b42: aload 0
        // 2b43: new net/minecraft/util/datafix/fixes/AddFieldFix
        // 2b46: dup
        // 2b47: wide aload 277
        // 2b4b: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 2b4e: ldc_w "style"
        // 2b51: invokedynamic apply ()Ljava/util/function/Function; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/DataFixers.lambda$addFixers$17 (Lcom/mojang/serialization/Dynamic;)Lcom/mojang/serialization/Dynamic;, (Lcom/mojang/serialization/Dynamic;)Lcom/mojang/serialization/Dynamic; ]
        // 2b56: bipush 1
        // 2b57: anewarray 2044
        // 2b5a: dup
        // 2b5b: bipush 0
        // 2b5c: ldc_w "locator_bar_icon"
        // 2b5f: aastore
        // 2b60: invokespecial net/minecraft/util/datafix/fixes/AddFieldFix.<init> (Lcom/mojang/datafixers/schemas/Schema;Lcom/mojang/datafixers/DSL$TypeReference;Ljava/lang/String;Ljava/util/function/Function;[Ljava/lang/String;)V
        // 2b63: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2b66: aload 0
        // 2b67: sipush 4531
        // 2b6a: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V4531.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 2b6f: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2b72: wide astore 278
        // 2b76: aload 0
        // 2b77: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 2b7a: dup
        // 2b7b: wide aload 278
        // 2b7f: ldc_w "Added Copper Golem"
        // 2b82: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 2b85: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 2b88: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2b8b: aload 0
        // 2b8c: sipush 4532
        // 2b8f: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V4532.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 2b94: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2b97: wide astore 279
        // 2b9b: aload 0
        // 2b9c: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 2b9f: dup
        // 2ba0: wide aload 279
        // 2ba4: ldc_w "Added Copper Golem Statue Block Entity"
        // 2ba7: getstatic net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 2baa: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 2bad: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2bb0: aload 0
        // 2bb1: sipush 4533
        // 2bb4: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V4533.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 2bb9: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2bbc: wide astore 280
        // 2bc0: aload 0
        // 2bc1: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 2bc4: dup
        // 2bc5: wide aload 280
        // 2bc9: ldc_w "Added Shelf"
        // 2bcc: getstatic net/minecraft/util/datafix/fixes/References.BLOCK_ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 2bcf: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 2bd2: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2bd5: aload 0
        // 2bd6: sipush 4535
        // 2bd9: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 2bdc: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2bdf: wide astore 281
        // 2be3: aload 0
        // 2be4: new net/minecraft/util/datafix/fixes/CopperGolemWeatherStateFix
        // 2be7: dup
        // 2be8: wide aload 281
        // 2bec: invokespecial net/minecraft/util/datafix/fixes/CopperGolemWeatherStateFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2bef: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2bf2: aload 0
        // 2bf3: sipush 4537
        // 2bf6: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 2bf9: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2bfc: wide astore 282
        // 2c00: aload 0
        // 2c01: new net/minecraft/util/datafix/fixes/ChunkDeleteLightFix
        // 2c04: dup
        // 2c05: wide aload 282
        // 2c09: invokespecial net/minecraft/util/datafix/fixes/ChunkDeleteLightFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2c0c: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2c0f: aload 0
        // 2c10: sipush 4541
        // 2c13: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 2c16: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2c19: wide astore 283
        // 2c1d: aload 0
        // 2c1e: wide aload 283
        // 2c22: ldc_w "Rename chain to iron_chain"
        // 2c25: ldc_w "minecraft:chain"
        // 2c28: ldc_w "minecraft:iron_chain"
        // 2c2b: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        // 2c2e: invokestatic net/minecraft/util/datafix/fixes/BlockRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 2c31: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2c34: aload 0
        // 2c35: wide aload 283
        // 2c39: ldc_w "Rename chain to iron_chain"
        // 2c3c: ldc_w "minecraft:chain"
        // 2c3f: ldc_w "minecraft:iron_chain"
        // 2c42: invokestatic net/minecraft/util/datafix/DataFixers.createRenamer (Ljava/lang/String;Ljava/lang/String;)Ljava/util/function/UnaryOperator;
        // 2c45: invokestatic net/minecraft/util/datafix/fixes/ItemRenameFix.create (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Ljava/util/function/Function;)Lcom/mojang/datafixers/DataFix;
        // 2c48: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2c4b: aload 0
        // 2c4c: sipush 4543
        // 2c4f: invokedynamic apply ()Ljava/util/function/BiFunction; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;, net/minecraft/util/datafix/schemas/V4543.<init> (ILcom/mojang/datafixers/schemas/Schema;)V, (Ljava/lang/Integer;Lcom/mojang/datafixers/schemas/Schema;)Lcom/mojang/datafixers/schemas/Schema; ]
        // 2c54: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2c57: wide astore 284
        // 2c5b: aload 0
        // 2c5c: new net/minecraft/util/datafix/fixes/AddNewChoices
        // 2c5f: dup
        // 2c60: wide aload 284
        // 2c64: ldc_w "Added Mannequin"
        // 2c67: getstatic net/minecraft/util/datafix/fixes/References.ENTITY Lcom/mojang/datafixers/DSL$TypeReference;
        // 2c6a: invokespecial net/minecraft/util/datafix/fixes/AddNewChoices.<init> (Lcom/mojang/datafixers/schemas/Schema;Ljava/lang/String;Lcom/mojang/datafixers/DSL$TypeReference;)V
        // 2c6d: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2c70: aload 0
        // 2c71: sipush 4544
        // 2c74: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 2c77: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2c7a: wide astore 285
        // 2c7e: aload 0
        // 2c7f: new net/minecraft/util/datafix/fixes/LegacyWorldBorderFix
        // 2c82: dup
        // 2c83: wide aload 285
        // 2c87: invokespecial net/minecraft/util/datafix/fixes/LegacyWorldBorderFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2c8a: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2c8d: aload 0
        // 2c8e: sipush 4548
        // 2c91: getstatic net/minecraft/util/datafix/DataFixers.SAME_NAMESPACED Ljava/util/function/BiFunction;
        // 2c94: invokevirtual com/mojang/datafixers/DataFixerBuilder.addSchema (ILjava/util/function/BiFunction;)Lcom/mojang/datafixers/schemas/Schema;
        // 2c97: wide astore 286
        // 2c9b: aload 0
        // 2c9c: new net/minecraft/util/datafix/fixes/WorldSpawnDataFix
        // 2c9f: dup
        // 2ca0: wide aload 286
        // 2ca4: invokespecial net/minecraft/util/datafix/fixes/WorldSpawnDataFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2ca7: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2caa: aload 0
        // 2cab: new net/minecraft/util/datafix/fixes/PlayerRespawnDataFix
        // 2cae: dup
        // 2caf: wide aload 286
        // 2cb3: invokespecial net/minecraft/util/datafix/fixes/PlayerRespawnDataFix.<init> (Lcom/mojang/datafixers/schemas/Schema;)V
        // 2cb6: invokevirtual com/mojang/datafixers/DataFixerBuilder.addFixer (Lcom/mojang/datafixers/DataFix;)V
        // 2cb9: return
    }

    private static UnaryOperator<String> createRenamerNoNamespace(Map<String, String> map) {
        return string -> map.getOrDefault(string, string);
    }

    private static UnaryOperator<String> createRenamer(Map<String, String> map) {
        return string -> map.getOrDefault(NamespacedSchema.ensureNamespaced(string), string);
    }

    private static UnaryOperator<String> createRenamer(String string, String string2) {
        return string3 -> Objects.equals(NamespacedSchema.ensureNamespaced(string3), string) ? string2 : string3;
    }
}

