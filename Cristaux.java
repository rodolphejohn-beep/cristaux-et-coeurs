package com.monmod.cristaux;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Cristaux.MODID)
public class Cristaux {
    public static final String MODID = "cristaux";

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    // Pour ajouter un cristal : une ligne ici, une dans l'onglet, puis ses fichiers JSON et sa texture.
    public static final DeferredBlock<AmethystClusterBlock> RUBIS = crystal("cristal_rubis", 15);
    public static final DeferredBlock<AmethystClusterBlock> SAPHIR = crystal("cristal_saphir", 15);
    public static final DeferredBlock<AmethystClusterBlock> EMERAUDE = crystal("cristal_emeraude", 15);
    public static final DeferredBlock<AmethystClusterBlock> AMBRE = crystal("cristal_ambre", 15);
    public static final DeferredBlock<AmethystClusterBlock> GIVRE = crystal("cristal_givre", 15);

    static {
        TABS.register("cristaux", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.cristaux"))
                .icon(() -> new ItemStack(RUBIS.get()))
                .displayItems((params, output) -> {
                        output.accept(RUBIS.get());
                        output.accept(SAPHIR.get());
                        output.accept(EMERAUDE.get());
                        output.accept(AMBRE.get());
                        output.accept(GIVRE.get());
                    Coeurs.ALL.forEach(block -> output.accept(block.get()));
                })
                .build());
    }

    private static DeferredBlock<AmethystClusterBlock> crystal(String name, int light) {
        DeferredBlock<AmethystClusterBlock> block = BLOCKS.register(name, () -> new AmethystClusterBlock(
                14.0F, 2.0F,
                BlockBehaviour.Properties.of()
                        .strength(1.5F)
                        .sound(SoundType.AMETHYST_CLUSTER)
                        .lightLevel(state -> light)
                        .noOcclusion()
                        .forceSolidOn()
                        .pushReaction(PushReaction.DESTROY)));
        ITEMS.registerSimpleBlockItem(block);
        return block;
    }

    public Cristaux(IEventBus bus) {
        Coeurs.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
    }
}
