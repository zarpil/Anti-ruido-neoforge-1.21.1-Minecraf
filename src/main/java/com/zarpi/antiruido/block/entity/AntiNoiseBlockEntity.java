package com.zarpi.antiruido.block.entity;

import com.zarpi.antiruido.client.ActiveAntiNoiseBlocks;
import com.zarpi.antiruido.menu.AntiNoiseMenu;
import com.zarpi.antiruido.registration.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

// Almacena y gestiona los datos de un bloque antiruido colocado en el mundo
public class AntiNoiseBlockEntity extends BlockEntity implements MenuProvider {
    // Lista de identificadores de sonido que deben silenciarse
    private final List<String> muffledSounds = new ArrayList<>();
    // Radio de acción del bloque (por defecto 16 bloques)
    private int globalRadius = 16;

    public AntiNoiseBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ANTI_NOISE_BLOCK_ENTITY.get(), pos, state);
    }

    public List<String> getMuffledSounds() {
        return this.muffledSounds;
    }

    public int getGlobalRadius() {
        return this.globalRadius;
    }

    // Actualiza la configuración local y marca el bloque para que se guarde y sincronice
    public void setConfig(int radius, List<String> sounds) {
        this.globalRadius = radius;
        this.muffledSounds.clear();
        this.muffledSounds.addAll(sounds);
        setChanged(); // Le dice a Minecraft que guarde los cambios en el disco
        if (this.level != null && !this.level.isClientSide()) {
            // Sincroniza los datos con los clientes que tienen cargado este chunk
            this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    // Retorna si un sonido específico está en la lista de silenciados
    public boolean isSoundMuffled(String soundId) {
        for (String sound : this.muffledSounds) {
            if (sound.equalsIgnoreCase(soundId)) {
                return true;
            }
        }
        return false;
    }

    // Carga los datos guardados en el archivo NBT
    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.muffledSounds.clear();
        if (tag.contains("GlobalRadius", Tag.TAG_INT)) {
            this.globalRadius = tag.getInt("GlobalRadius");
        } else {
            this.globalRadius = 16;
        }
        if (tag.contains("MuffledSounds", Tag.TAG_LIST)) {
            ListTag list = tag.getList("MuffledSounds", Tag.TAG_STRING);
            for (int i = 0; i < list.size(); i++) {
                this.muffledSounds.add(list.getString(i));
            }
        }
    }

    // Escribe los datos para guardarlos en el archivo NBT
    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("GlobalRadius", this.globalRadius);
        ListTag list = new ListTag();
        for (String sound : this.muffledSounds) {
            list.add(StringTag.valueOf(sound));
        }
        tag.put("MuffledSounds", list);
    }

    // Prepara el paquete para enviar la actualización del bloque desde el servidor al cliente
    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    // Retorna los datos NBT requeridos por el cliente al cargar el bloque
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    // Se ejecuta al cargar el chunk/bloque en el mundo
    @Override
    public void onLoad() {
        super.onLoad();
        // Si estamos en el cliente, registramos este bloque en nuestro gestor local activo
        if (this.level != null && this.level.isClientSide()) {
            ActiveAntiNoiseBlocks.register(this);
        }
    }

    // Se ejecuta al remover o destruir el bloque
    @Override
    public void setRemoved() {
        // Removemos el bloque del gestor de sonidos del cliente para dejar de filtrar
        if (this.level != null && this.level.isClientSide()) {
            ActiveAntiNoiseBlocks.unregister(this);
        }
        super.setRemoved();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.antiruido.anti_noise_block");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new AntiNoiseMenu(containerId, playerInventory, this.getBlockPos());
    }
}
