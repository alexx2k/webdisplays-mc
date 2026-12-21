package net.montoyo.wd.registry;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.montoyo.wd.block.KeyboardBlockLeft;
import net.montoyo.wd.block.KeyboardBlockRight;
import net.montoyo.wd.block.PeripheralBlock;
import net.montoyo.wd.block.ScreenBlock;
import net.montoyo.wd.block.ScreenThinBlock;
import net.montoyo.wd.core.DefaultPeripheral;

public class BlockRegistry {
    public static void init(IEventBus bus) {
        BLOCKS.register(bus);
    }

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("webdisplays");

    // Build Properties manually instead of ofFullCopy(STONE) — STONE carries requiresCorrectToolForDrops=true,
    // which would force players to use a pickaxe. Original mod behavior is "always drop".
    private static BlockBehaviour.Properties stoneLikeProps() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .sound(BlockSoundSets.STONE);
    }

    public static final DeferredHolder<Block, ScreenBlock> SCREEN_BLOCk = BLOCKS.registerBlock("screen", ScreenBlock::new, BlockRegistry::stoneLikeProps);
    public static final DeferredHolder<Block, ScreenThinBlock> SCREEN_THIN_BLOCK = BLOCKS.registerBlock("screen_thin", ScreenThinBlock::new, BlockRegistry::stoneLikeProps);

    public static final DeferredHolder<Block, KeyboardBlockLeft> KEYBOARD_BLOCK = BlockRegistry.BLOCKS.registerBlock("kb_left", KeyboardBlockLeft::new);
    public static final DeferredHolder<Block, KeyboardBlockRight> blockKbRight = BLOCKS.registerBlock("kb_right", KeyboardBlockRight::new, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE));

    public static final DeferredHolder<Block, PeripheralBlock> REDSTONE_CONTROL_BLOCK = BlockRegistry.BLOCKS.registerBlock("redctrl", props -> new PeripheralBlock(props, DefaultPeripheral.REDSTONE_CONTROLLER));
    public static final DeferredHolder<Block, PeripheralBlock> REMOTE_CONTROLLER_BLOCK = BlockRegistry.BLOCKS.registerBlock("rctrl", props -> new PeripheralBlock(props, DefaultPeripheral.REMOTE_CONTROLLER));
    public static final DeferredHolder<Block, PeripheralBlock> SERVER_BLOCK = BlockRegistry.BLOCKS.registerBlock("server", props -> new PeripheralBlock(props, DefaultPeripheral.SERVER));
}
