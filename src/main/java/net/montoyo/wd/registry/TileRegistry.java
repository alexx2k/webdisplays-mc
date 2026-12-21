package net.montoyo.wd.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.montoyo.wd.entity.*;

public class TileRegistry {
    public static final DeferredRegister<BlockEntityType<?>> TILE_TYPES = DeferredRegister
            .create(Registries.BLOCK_ENTITY_TYPE, "webdisplays");

    //Register tile entities
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ScreenBlockEntity>> SCREEN_BLOCK_ENTITY = TILE_TYPES
            .register("screen", () -> new BlockEntityType<>(ScreenBlockEntity::new,
                        BlockRegistry.SCREEN_BLOCk.get(),
                        BlockRegistry.SCREEN_THIN_BLOCK.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KeyboardBlockEntity>> KEYBOARD = TILE_TYPES.register("kb_left", () -> new BlockEntityType<>(KeyboardBlockEntity::new, BlockRegistry.KEYBOARD_BLOCK.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RemoteControlBlockEntity>> REMOTE_CONTROLLER = TILE_TYPES.register("rctrl",
            () -> new BlockEntityType<>(RemoteControlBlockEntity::new, BlockRegistry.REMOTE_CONTROLLER_BLOCK.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RedstoneControlBlockEntity>> REDSTONE_CONTROLLER = TILE_TYPES.register("redctrl",
            () -> new BlockEntityType<>(RedstoneControlBlockEntity::new, BlockRegistry.REDSTONE_CONTROL_BLOCK.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ServerBlockEntity>> SERVER = TILE_TYPES.register("server",
            () -> new BlockEntityType<>(ServerBlockEntity::new, BlockRegistry.SERVER_BLOCK.get()));

    public static void init(IEventBus bus) {
        TILE_TYPES.register(bus);
    }
}
