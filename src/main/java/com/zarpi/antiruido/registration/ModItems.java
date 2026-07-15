package com.zarpi.antiruido.registration;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

// Registrador de todos los items y bloques con forma de item del mod
public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, "antiruido");

    // Registra el item del bloque antiruido para poder tenerlo en el inventario
    public static final Supplier<Item> ANTI_NOISE_BLOCK_ITEM = ITEMS.register("anti_noise_block",
            () -> new BlockItem(ModBlocks.ANTI_NOISE_BLOCK.get(), new Item.Properties()));

    // Agrega de forma dinámica nuestro item a la pestaña de bloques funcionales en creativo
    public static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(ANTI_NOISE_BLOCK_ITEM.get());
        }
    }
}
