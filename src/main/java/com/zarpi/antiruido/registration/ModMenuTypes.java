package com.zarpi.antiruido.registration;

import com.zarpi.antiruido.menu.AntiNoiseMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

// Registrador de todos los tipos de menús lógicos del mod
public class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, "antiruido");

    // Registra el menú lógico usando la extensión de NeoForge para permitir la lectura de buffers personalizados (BlockPos)
    public static final Supplier<MenuType<AntiNoiseMenu>> ANTI_NOISE_MENU =
            MENUS.register("anti_noise", () -> IMenuTypeExtension.create(AntiNoiseMenu::new));
}
