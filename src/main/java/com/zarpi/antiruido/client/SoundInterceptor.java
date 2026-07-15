package com.zarpi.antiruido.client;

import com.zarpi.antiruido.block.entity.AntiNoiseBlockEntity;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

// Intercepta la reproducción de sonido del juego a nivel de cliente físico
@EventBusSubscriber(value = Dist.CLIENT)
public class SoundInterceptor {
    // Almacena un historial exclusivo del cliente de los sonidos escuchados recientemente
    private static final List<String> RECENT_SOUNDS = new CopyOnWriteArrayList<>();

    public static List<String> getRecentSounds() {
        return new ArrayList<>(RECENT_SOUNDS);
    }

    // Se ejecuta cada vez que el motor de sonido del juego intenta reproducir algo
    @SubscribeEvent
    public static void onPlaySound(PlaySoundEvent event) {
        SoundInstance sound = event.getOriginalSound();
        if (sound == null) return;

        String soundId = sound.getLocation().toString();
        
        // Excluimos música y sonidos de interfaz
        if (soundId.startsWith("minecraft:music") || soundId.startsWith("minecraft:ui")) {
            return;
        }
        
        // Historial de sonidos escuchados recientemente (evitamos vibración en la GUI reordenando solo si no está entre los primeros 8)
        int index = RECENT_SOUNDS.indexOf(soundId);
        if (index == -1) {
            RECENT_SOUNDS.add(0, soundId);
        } else if (index >= 8) {
            RECENT_SOUNDS.remove(index);
            RECENT_SOUNDS.add(0, soundId);
        }
        if (RECENT_SOUNDS.size() > 50) {
            RECENT_SOUNDS.remove(RECENT_SOUNDS.size() - 1);
        }

        // Comprobamos la distancia de cada bloque antiruido activo
        double soundX = sound.getX();
        double soundY = sound.getY();
        double soundZ = sound.getZ();

        for (AntiNoiseBlockEntity blockEntity : ActiveAntiNoiseBlocks.getActiveBlocks()) {
            if (blockEntity.isRemoved() || blockEntity.getLevel() == null) {
                continue;
            }

            // Si el sonido actual está configurado en el bloque
            if (blockEntity.isSoundMuffled(soundId)) {
                double distanceSq = blockEntity.getBlockPos().distToCenterSqr(soundX, soundY, soundZ);
                double radius = blockEntity.getGlobalRadius();
                // Si el sonido se produce dentro del radio del bloque, cancelamos la reproducción estableciendo null
                if (distanceSq <= radius * radius) {
                    event.setSound(null);
                    break;
                }
            }
        }
    }
}
