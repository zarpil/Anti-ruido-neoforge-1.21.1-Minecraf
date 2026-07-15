package com.zarpi.antiruido.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

// Representa el paquete de red enviado al servidor para actualizar la configuración de un bloque antiruido
public record UpdateAntiNoisePayload(BlockPos pos, int radius, List<String> sounds) implements CustomPacketPayload {
    
    // Identificador único del paquete en el canal de red de NeoForge
    public static final Type<UpdateAntiNoisePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("antiruido", "update_anti_noise"));
    
    // Codec de red para codificar y decodificar los datos del paquete de forma eficiente
    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateAntiNoisePayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, UpdateAntiNoisePayload::pos,
            ByteBufCodecs.VAR_INT, UpdateAntiNoisePayload::radius,
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), UpdateAntiNoisePayload::sounds,
            UpdateAntiNoisePayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    // Código ejecutado exclusivamente en el hilo principal del servidor al recibir el paquete
    public void handleServer(IPayloadContext context) {
        context.enqueueWork(() -> {
            var player = context.player();
            var level = player.level();
            // Comprobamos si el chunk está cargado antes de procesar el bloque
            if (level.isLoaded(pos)) {
                var blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof com.zarpi.antiruido.block.entity.AntiNoiseBlockEntity antiNoiseBE) {
                    // Verificación de distancia en el servidor para evitar que clientes modificados alteren bloques lejanos
                    if (player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0) {
                        antiNoiseBE.setConfig(radius, sounds);
                    }
                }
            }
        });
    }
}
