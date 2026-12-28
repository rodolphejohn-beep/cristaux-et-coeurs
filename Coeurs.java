package com.monmod.cristaux;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class Coeurs {
    public static final List<DeferredBlock<CoeurBlock>> ALL = new ArrayList<>();
    private static final DeferredRegister<BlockEntityType<?>> TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Cristaux.MODID);

    static {
        for (String color : new String[] {"rubis", "saphir", "emeraude", "ambre", "givre"}) {
            DeferredBlock<CoeurBlock> block = Cristaux.BLOCKS.register("coeur_" + color, () -> new CoeurBlock(
                    BlockBehaviour.Properties.of().strength(1.5F).sound(SoundType.AMETHYST)
                            .lightLevel(state -> 15).noOcclusion()));
            Cristaux.ITEMS.registerSimpleBlockItem(block);
            ALL.add(block);
        }
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoeurBlockEntity>> TYPE =
            TYPES.register("coeur", () -> BlockEntityType.Builder.of(CoeurBlockEntity::new,
                    ALL.stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));

    public static void register(IEventBus bus) {
        TYPES.register(bus);
    }
}
