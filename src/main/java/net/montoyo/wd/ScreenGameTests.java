package net.montoyo.wd;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.TagValueInput;
import net.montoyo.wd.block.ScreenBlock;
import net.montoyo.wd.entity.ScreenBlockEntity;
import net.montoyo.wd.registry.BlockRegistry;
import net.montoyo.wd.registry.ItemRegistry;
import net.montoyo.wd.utilities.data.BlockSide;
import net.montoyo.wd.utilities.math.Vector2i;
import net.montoyo.wd.utilities.serialization.NameUUIDPair;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.UUID;

final class ScreenGameTests {
    private static final Identifier ID = Identifier.fromNamespaceAndPath("webdisplays", "screen_round_trip");

    static void register(IEventBus bus) {
        bus.addListener((RegisterEvent event) ->
                event.register(Registries.TEST_FUNCTION, ID, () -> ScreenGameTests::roundTrip));
        bus.addListener((RegisterGameTestsEvent event) -> {
            var environment = event.registerEnvironment(ID);
            event.registerTest(ID, new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, ID),
                    new TestData<>(environment, Identifier.withDefaultNamespace("empty"), 40, 1, true)));
        });
    }

    private static void roundTrip(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var owner = new NameUUIDPair("owner", UUID.randomUUID());
        for (var block : new ScreenBlock[]{BlockRegistry.SCREEN_BLOCk.get(), BlockRegistry.SCREEN_THIN_BLOCK.get()}) {
            var pos = new BlockPos(1, 1, 1);
            var recipeId = ResourceKey.create(Registries.RECIPE, block.builtInRegistryHolder().key().identifier());
            helper.assertTrue(helper.getLevel().recipeAccess().byKey(recipeId).isPresent(), "Missing recipe for " + block);
            helper.setBlock(pos, block.defaultBlockState());
            helper.setBlock(pos, block.defaultBlockState().setValue(ScreenBlock.hasTE, true));
            var entity = helper.getBlockEntity(pos, ScreenBlockEntity.class);
            var screen = entity.addScreen(BlockSide.NORTH, new Vector2i(2, 2), new Vector2i(320, 240), null, false);
            screen.owner = owner;
            screen.url = "https://example.com/";
            screen.ownerVolume = 42;
            screen.syncMasterUUID = owner.uuid;
            screen.upgrades.add(new ItemStack(ItemRegistry.getUpgradeItem(0).get()));
            var tag = entity.getUpdateTag(registries);
            var copy = new ScreenBlockEntity(entity.getBlockPos(), entity.getBlockState());
            copy.loadCustomOnly(TagValueInput.create(ProblemReporter.DISCARDING, registries, tag));
            var restored = copy.getScreen(BlockSide.NORTH);
            helper.assertTrue(restored != null && restored.owner.uuid.equals(owner.uuid)
                    && restored.url.equals(screen.url) && restored.ownerVolume == 42
                    && restored.resolution.x == 320 && restored.resolution.y == 240
                    && restored.syncMasterUUID.equals(owner.uuid) && restored.upgrades.size() == 1
                    && restored.upgrades.getFirst().is(ItemRegistry.getUpgradeItem(0).get()),
                    "Lost screen data in " + block);
        }
        helper.succeed();
    }
}
