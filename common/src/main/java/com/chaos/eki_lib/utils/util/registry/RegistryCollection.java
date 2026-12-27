package com.chaos.eki_lib.utils.util.registry;

import com.chaos.eki_lib.objects.blocks.SideSlabBlock;
import com.chaos.eki_lib.utils.handlers.RegistryHandler;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.List;
import java.util.function.Supplier;

/**
 * A base block plus its "_stairs", "_slab" and "_side_slab" variants and their block items.
 * <p>
 * Upstream took Forge DeferredRegisters and an ItemGroup. Fabric: {@link #init(Supplier, String)} registers
 * everything immediately under the given namespace, and {@code group} is the creative tab entry list the block items
 * are appended to (null = no tab). Getter names are unchanged; {@code getBlock()}/{@code getItem()} return suppliers
 * so upstream-style {@code getBaseBlock().getBlock().get()} still works.
 */
public class RegistryCollection<T extends Block> {
    protected final String name;
    private final BlockBehaviour.Properties blkProp;
    private final List<Item> group;

    protected RegistryPair<T> BASE_BLOCK;
    protected RegistryPair<? extends StairBlock> STAIRS_BLOCK;
    protected RegistryPair<? extends SlabBlock> SLAB_BLOCK;
    protected RegistryPair<? extends SideSlabBlock> SIDE_SLAB_BLOCK;

    private RegistryCollection(String name,
                               BlockBehaviour.Properties blockProperties,
                               List<Item> group) {
        this.name = name;
        this.blkProp = blockProperties;
        this.group = group;
    }

    public static <T extends Block> RegistryCollection<T> create(final String name,
                                                                 final BlockBehaviour.Properties blockProperties,
                                                                 final List<Item> group) {
        return new RegistryCollection<>(name, blockProperties, group);
    }

    public RegistryCollection<T> init(final Supplier<T> blkConstructor, final String namespace) {
        final Item.Properties item = new Item.Properties();
        this.BASE_BLOCK = new RegistryPair<>(namespace, this.name, blkConstructor.get(), item);
        // NB: as upstream, the stairs use the collection's block properties, the slabs copy the base block's
        this.STAIRS_BLOCK = new RegistryPair<>(namespace, this.name + "_stairs",
                new StairBlock(this.BASE_BLOCK.get().defaultBlockState(), this.blkProp), item);
        this.SLAB_BLOCK = new RegistryPair<>(namespace, this.name + "_slab",
                new SlabBlock(BlockBehaviour.Properties.copy(this.BASE_BLOCK.get())), item);
        this.SIDE_SLAB_BLOCK = new RegistryPair<>(namespace, this.name + "_side_slab",
                new SideSlabBlock<>(this.BASE_BLOCK.getBlock()), item);
        return this;
    }

    public RegistryPair<T> getBaseBlock() {
        return BASE_BLOCK;
    }

    public T getBase() {
        return getBaseBlock().get();
    }

    public RegistryPair<? extends StairBlock> getStairsBlock() {
        return STAIRS_BLOCK;
    }

    @SuppressWarnings("unchecked")
    public <I extends StairBlock> I getStairs() {
        return (I) getStairsBlock().get();
    }

    public RegistryPair<? extends SlabBlock> getSlabBlock() {
        return SLAB_BLOCK;
    }

    @SuppressWarnings("unchecked")
    public <J extends SlabBlock> J getSlab() {
        return (J) getSlabBlock().get();
    }

    public RegistryPair<? extends SideSlabBlock> getSideSlabBlock() {
        return SIDE_SLAB_BLOCK;
    }

    @SuppressWarnings("unchecked")
    public <K extends SideSlabBlock> K getSideSlab() {
        return (K) getSideSlabBlock().get();
    }

    public class RegistryPair<B extends Block> {
        private final B BLOCK;
        private final BlockItem BLOCK_ITEM;

        public RegistryPair(String namespace, String path, B block, Item.Properties prop) {
            this.BLOCK = RegistryHandler.block(namespace, path, block);
            this.BLOCK_ITEM = RegistryHandler.item(namespace, path, new BlockItem(this.BLOCK, prop), group);
        }

        public B get() {
            return BLOCK;
        }

        public Supplier<B> getBlock() {
            return () -> BLOCK;
        }

        public Supplier<BlockItem> getItem() {
            return () -> BLOCK_ITEM;
        }
    }
}
