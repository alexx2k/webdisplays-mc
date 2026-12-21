package net.montoyo.wd.client.renderers;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.montoyo.wd.block.ScreenBlock;
import net.montoyo.wd.block.ScreenThinBlock;
import net.montoyo.wd.utilities.data.BlockSide;
import net.montoyo.wd.utilities.math.Vector3i;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;
import net.neoforged.neoforge.client.model.quad.MutableQuad;

/** Retexture vanilla geometry using the four adjacent blocks in each face's plane. */
public final class ConnectedScreenModel extends DelegateBlockStateModel {
    private final Material.Baked[] sprites;
    private final ConcurrentHashMap<Integer, List<BlockStateModelPart>> cache = new ConcurrentHashMap<>();

    private ConnectedScreenModel(BlockStateModel delegate, Material.Baked[] sprites) {
        super(delegate);
        this.sprites = sprites;
    }

    public static void bake(ModelEvent.ModifyBakingResult event) {
        var atlas = event.getBlockAtlasPreparations();
        var sprites = new Material.Baked[16];
        for (int i = 0; i < sprites.length; ++i) {
            var sprite = atlas.getSprite(Identifier.fromNamespaceAndPath("webdisplays", "block/screen" + i));
            if (sprite == null) return;
            sprites[i] = new Material.Baked(sprite, false);
        }
        event.getBakingResult().blockStateModels().replaceAll((state, model) ->
                state.getBlock() instanceof ScreenBlock ? new ConnectedScreenModel(model, sprites) : model);
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random,
                             List<BlockStateModelPart> output) {
        int neighbors = 0;
        for (Direction direction : Direction.values()) {
            BlockState adjacent = level.getBlockState(pos.relative(direction));
            if (adjacent.is(state.getBlock()) && (!(state.getBlock() instanceof ScreenThinBlock)
                    || adjacent.getValue(ScreenThinBlock.FACING) == state.getValue(ScreenThinBlock.FACING))) {
                neighbors |= 1 << direction.ordinal();
            }
        }
        // Each block state has one static variant. Cache at most 64 neighbor arrangements per state.
        output.addAll(cache.computeIfAbsent(neighbors, mask -> {
            var parts = new ArrayList<BlockStateModelPart>();
            delegate.collectParts(level, pos, state, random, parts);
            parts.replaceAll(part -> new ConnectedPart(part, mask));
            return List.copyOf(parts);
        }));
    }

    private static int edge(int neighbors, Vector3i offset, int bit) {
        var direction = Direction.getNearest(offset.x, offset.y, offset.z, Direction.NORTH);
        return (neighbors & (1 << direction.ordinal())) == 0 ? bit : 0;
    }

    private BakedQuad retexture(BakedQuad quad, int neighbors) {
        BlockSide side = BlockSide.fromInt(quad.direction().ordinal());
        int index = edge(neighbors, side.down, 1) | edge(neighbors, side.right, 2)
                | edge(neighbors, side.up, 4) | edge(neighbors, side.left, 8);
        return new MutableQuad().setFrom(quad).setSpriteAndMoveUv(sprites[index]).toBakedQuad();
    }

    private final class ConnectedPart implements BlockStateModelPart {
        private final BlockStateModelPart original;
        private final List<List<BakedQuad>> faces = new ArrayList<>(7);

        ConnectedPart(BlockStateModelPart original, int neighbors) {
            this.original = original;
            for (int i = 0; i < 7; i++) {
                Direction direction = i == 6 ? null : Direction.values()[i];
                faces.add(original.getQuads(direction).stream().map(q -> retexture(q, neighbors)).toList());
            }
        }

        @Override public List<BakedQuad> getQuads(Direction side) { return faces.get(side == null ? 6 : side.ordinal()); }
        @Override public boolean useAmbientOcclusion() { return original.useAmbientOcclusion(); }
        @Override public Material.Baked particleMaterial() { return original.particleMaterial(); }
        @Override public int materialFlags() { return original.materialFlags(); }
    }
}
