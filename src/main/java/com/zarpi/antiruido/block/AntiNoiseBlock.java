package com.zarpi.antiruido.block;

import com.zarpi.antiruido.block.entity.AntiNoiseBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

// Bloque personalizado que sirve como emisor del silenciador de sonidos
public class AntiNoiseBlock extends BaseEntityBlock {
    // Requerido a partir de 1.21 para la serialización y recreación del bloque
    public static final MapCodec<AntiNoiseBlock> CODEC = simpleCodec(AntiNoiseBlock::new);

    public AntiNoiseBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    // Le decimos a Minecraft que use el modelo 3D JSON estándar para renderizar este bloque
    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    // Instancia el BlockEntity que almacena la información de configuración
    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AntiNoiseBlockEntity(pos, state);
    }

    // Evento que se ejecuta al hacer clic derecho sobre el bloque
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof AntiNoiseBlockEntity antiNoiseBE) {
                if (player instanceof ServerPlayer serverPlayer) {
                    // Abrimos el menú enviando la posición del bloque al cliente
                    serverPlayer.openMenu(antiNoiseBE, buf -> buf.writeBlockPos(pos));
                }
            }
        }
        return InteractionResult.SUCCESS;
    }
}
