package com.chaos.eki_lib.utils.util.registry;

import com.chaos.eki_lib.utils.handlers.RegistryHandler;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.function.Supplier;
import java.util.stream.IntStream;

/**
 * Registers one block (+ block item) per enum constant ("baseName_enum") or per pair of constants
 * ("baseName_enumA_enumB"). Upstream filled arrays of Forge RegistryObjects from DeferredRegisters; here the arrays
 * get the registered blocks/items, registered under {@code namespace}, items appended to {@code group} (creative tab
 * entry list, null = none).
 */
public class UtilSubblockRegistry<A extends Block> {
    private final Supplier<A> blockIniter;
    private final Item.Properties itemProp;
    private final List<Item> group;

    public UtilSubblockRegistry(Supplier<A> blockIniter, Item.Properties itemProp, List<Item> group) {
        this.blockIniter = blockIniter;
        this.itemProp = itemProp;
        this.group = group;
    }

    public <I extends Enum<I> & StringRepresentable> void registerSubblocksWithOneEnum(A[] blocksToAssign,
                                                                                       BlockItem[] itemsToAssign,
                                                                                       String namespace,
                                                                                       String baseName,
                                                                                       Class<I> enumClazz) {
        I[] enums = enumClazz.getEnumConstants();
        IntStream.range(0, enums.length)
                .forEach(i -> {
                    final String name = baseName + "_" + enums[i].getSerializedName();
                    blocksToAssign[i] = RegistryHandler.block(namespace, name, blockIniter.get());
                    itemsToAssign[i] = RegistryHandler.item(namespace, name, new BlockItem(blocksToAssign[i], itemProp), group);
                });
    }

    public <I extends Enum<I> & StringRepresentable, J extends Enum<J> & StringRepresentable> void registerSubblocksWithTwoEnum(A[] blocksToAssign,
                                                                                                                                BlockItem[] itemsToAssign,
                                                                                                                                String namespace,
                                                                                                                                String baseName,
                                                                                                                                Class<I> enumClazzA,
                                                                                                                                Class<J> enumClazzB) {
        I[] enumsA = enumClazzA.getEnumConstants();
        J[] enumsB = enumClazzB.getEnumConstants();
        IntStream.range(0, enumsA.length)
                .forEach(i ->
                        IntStream.range(0, enumsB.length)
                                .forEach(j -> {
                                    final String name = baseName + "_" + enumsA[i].getSerializedName() + "_" + enumsB[j].getSerializedName();
                                    blocksToAssign[i * enumsB.length + j] = RegistryHandler.block(namespace, name, blockIniter.get());
                                    itemsToAssign[i * enumsB.length + j] = RegistryHandler.item(namespace, name,
                                            new BlockItem(blocksToAssign[i * enumsB.length + j], itemProp), group);
                                }));
    }
}
