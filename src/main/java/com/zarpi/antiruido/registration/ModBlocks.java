package com.zarpi.antiruido.registration;

import com.zarpi.antiruido.block.AntiNoiseBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

// Registrador de todos los bloques del mod
public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, "antiruido");

    // Registro del bloque antiruido con sus propiedades de dureza y resistencia a explosiones
    public static final Supplier<Block> ANTI_NOISE_BLOCK = BLOCKS.register("anti_noise_block",
            () -> new AntiNoiseBlock(BlockBehaviour.Properties.of()
                    .destroyTime(2.0f) // Tiempo que tarda en minarse
                    .explosionResistance(6.0f))); // Resistencia a explosiones (igual al de la piedra)
}
