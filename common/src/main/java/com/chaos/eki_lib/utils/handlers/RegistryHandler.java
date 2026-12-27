package com.chaos.eki_lib.utils.handlers;

import com.chaos.eki_lib.EkiLib;
import com.chaos.eki_lib.objects.blocks.StationNameplateBlock;
import com.chaos.eki_lib.objects.blocks.TicketGateBlock;
import com.chaos.eki_lib.objects.blocks.TicketVendorBlock;
import com.chaos.eki_lib.objects.items.StationTunerItem;
import com.chaos.eki_lib.objects.items.TicketItem;
import com.google.common.collect.Lists;
import com.chaos.eki_lib.platform.EkiLibPlatform;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.List;

/**
 * Upstream: Forge DeferredRegisters. Here: registered at once ({@link EkiLibPlatform#register}; Forge: inside
 * {@link EkiLibPlatform#openRegistries()}, held open by {@link EkiLib#init()}) when this class is initialised (from
 * {@link EkiLib#init()}), blocks first, then items in upstream order (= creative tab order).
 */
public class RegistryHandler {
    // Forge: the blocks / items below are made and registered in this class's static init, which may run whenever a mod
    // first touches this class (also before EkiLib.init, e.g. from another mod's constructor): the registries are held
    // open for the whole static init (re-entrant), closed at its end. Fabric: no-op.
    private static final Runnable CLOSE_REGISTRIES = EkiLibPlatform.openRegistries();

    /** Items shown in the "eki_lib_tab" creative tab, in registration order (upstream: Item.Properties.group). */
    public static final List<Item> EKI_LIB_GROUP = Lists.newArrayList();

    // BLOCKS
    public static final TicketGateBlock TICKET_GATE = block("ticket_gate", new TicketGateBlock());
    public static final TicketVendorBlock TICKET_VENDOR = block("ticket_vendor", new TicketVendorBlock());
    public static final StationNameplateBlock STATION_NAME_PLATE = block("station_nameplate", new StationNameplateBlock());

    // ITEMS
    public static final StationTunerItem STATION_TUNER = item("station_tuner", new StationTunerItem(), EKI_LIB_GROUP);
    public static final TicketItem TICKET = item("ticket", new TicketItem(0), EKI_LIB_GROUP);
    public static final TicketItem CUT_TICKET = item("cut_ticket", new TicketItem(1), EKI_LIB_GROUP);
    public static final TicketItem IC_TICKET = item("ic_ticket", new TicketItem(2), EKI_LIB_GROUP);

    // BLOCK ITEM
    public static final BlockItem TICKET_GATE_ITEM = item("ticket_gate", new BlockItem(TICKET_GATE, new Item.Properties()), EKI_LIB_GROUP);
    public static final BlockItem TICKET_VENDOR_ITEM = item("ticket_vendor", new BlockItem(TICKET_VENDOR, new Item.Properties()), EKI_LIB_GROUP);
    public static final BlockItem STATION_NAME_PLATE_ITEM = item("station_nameplate", new BlockItem(STATION_NAME_PLATE, new Item.Properties()), EKI_LIB_GROUP);

    static {
        CLOSE_REGISTRIES.run();
    }

    public static void init() {
    }

    /** Registers a block as {@code namespace:name}. */
    public static <B extends Block> B block(String namespace, String name, B block) {
        EkiLibPlatform.register(BuiltInRegistries.BLOCK, new ResourceLocation(namespace, name), block);
        return block;
    }

    /** Registers an item as {@code namespace:name}; adds it to {@code group} (a creative tab entry list) unless null. */
    public static <I extends Item> I item(String namespace, String name, I item, List<Item> group) {
        EkiLibPlatform.register(BuiltInRegistries.ITEM, new ResourceLocation(namespace, name), item);
        if (group != null)
            group.add(item);
        return item;
    }

    private static <B extends Block> B block(String name, B block) {
        return block(EkiLib.MODID, name, block);
    }

    private static <I extends Item> I item(String name, I item, List<Item> group) {
        return item(EkiLib.MODID, name, item, group);
    }
}
