package com.zarpi.antiruido.client;

import com.zarpi.antiruido.block.entity.AntiNoiseBlockEntity;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

// Registro en memoria del cliente para llevar el control de los bloques antiruido activos y cargados
public class ActiveAntiNoiseBlocks {
    // Colección segura para hilos que contiene las referencias a los BlockEntities cargados
    private static final Set<AntiNoiseBlockEntity> ACTIVE_BLOCKS = Collections.newSetFromMap(new ConcurrentHashMap<>());

    // Registra un bloque cuando entra en el rango de renderizado del cliente
    public static void register(AntiNoiseBlockEntity blockEntity) {
        ACTIVE_BLOCKS.add(blockEntity);
    }

    // Remueve un bloque cuando es destruido o descargado por distancia en el cliente
    public static void unregister(AntiNoiseBlockEntity blockEntity) {
        ACTIVE_BLOCKS.remove(blockEntity);
    }

    public static Set<AntiNoiseBlockEntity> getActiveBlocks() {
        return ACTIVE_BLOCKS;
    }
}
