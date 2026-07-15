package com.zarpi.antiruido.registration;

import com.zarpi.antiruido.block.entity.AntiNoiseBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

// Registrador de los Block Entities (entidades de bloque que guardan datos persistentes)
public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "antiruido");

    // Vincula el bloque antiruido físico con su clase BlockEntity lógica
    public static final Supplier<BlockEntityType<AntiNoiseBlockEntity>> ANTI_NOISE_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("anti_noise_block",
                    () -> BlockEntityType.Builder.of(AntiNoiseBlockEntity::new, ModBlocks.ANTI_NOISE_BLOCK.get()).build(null));
}
