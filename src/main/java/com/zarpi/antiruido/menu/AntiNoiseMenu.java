package com.zarpi.antiruido.menu;

import com.zarpi.antiruido.registration.ModMenuTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

// Menú contenedor lógico que conecta la interacción del bloque con la pantalla GUI
public class AntiNoiseMenu extends AbstractContainerMenu {
    // Posición física del bloque en el mundo
    private final BlockPos pos;

    // Constructor utilizado en el servidor
    public AntiNoiseMenu(int containerId, Inventory playerInventory, BlockPos pos) {
        super(ModMenuTypes.ANTI_NOISE_MENU.get(), containerId);
        this.pos = pos;
    }

    // Constructor utilizado en el cliente para instanciar el menú a partir de los datos recibidos por red
    public AntiNoiseMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        this(containerId, playerInventory, buf.readBlockPos());
    }

    public BlockPos getBlockPos() {
        return pos;
    }

    // No requerimos transferencias rápidas de items (Shift-clic) ya que es un menú interactivo puro sin inventario
    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        return ItemStack.EMPTY;
    }

    // El menú siempre es válido de forma predeterminada
    @Override
    public boolean stillValid(Player player) {
        return true;
    }
}
