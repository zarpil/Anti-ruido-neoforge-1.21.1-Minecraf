package com.zarpi.antiruido;

import com.zarpi.antiruido.client.AntiNoiseScreen;
import com.zarpi.antiruido.network.UpdateAntiNoisePayload;
import com.zarpi.antiruido.registration.ModBlockEntities;
import com.zarpi.antiruido.registration.ModBlocks;
import com.zarpi.antiruido.registration.ModItems;
import com.zarpi.antiruido.registration.ModMenuTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

// Inicializamos el mod bajo el ID "antiruido"
@Mod("antiruido")
public class AntiRuido {
    public AntiRuido(IEventBus modEventBus) {
        // Registramos todos los bloques, items, block entities y menús en el bus del mod
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModMenuTypes.MENUS.register(modEventBus);

        // Listener para añadir nuestros objetos a la pestaña creativa correspondiente
        modEventBus.addListener(ModItems::addCreative);
        
        // Listener para el registro de los paquetes de red (payloads)
        modEventBus.addListener(this::registerNetwork);

        // Si estamos ejecutando físicamente el cliente, registramos las pantallas
        if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
            modEventBus.addListener(ClientModEvents::registerScreens);
        }
    }

    // Registra nuestro payload personalizado para sincronizar la configuración del cliente al servidor
    private void registerNetwork(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("antiruido");
        registrar.playToServer(
                UpdateAntiNoisePayload.TYPE,
                UpdateAntiNoisePayload.STREAM_CODEC,
                UpdateAntiNoisePayload::handleServer
        );
    }

    // Clase estática encargada únicamente de inicializaciones y eventos exclusivos del cliente
    public static class ClientModEvents {
        public static void registerScreens(RegisterMenuScreensEvent event) {
            // Vinculamos el menú lógico con su pantalla GUI física
            event.register(ModMenuTypes.ANTI_NOISE_MENU.get(), AntiNoiseScreen::new);
        }
    }
}
