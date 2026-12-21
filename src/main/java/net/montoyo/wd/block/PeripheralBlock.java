/*
 * Copyright (C) 2019 BARBOTIN Nicolas
 */

package net.montoyo.wd.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.montoyo.wd.core.DefaultPeripheral;
import net.montoyo.wd.entity.AbstractInterfaceBlockEntity;
import net.montoyo.wd.entity.AbstractPeripheralBlockEntity;
import net.montoyo.wd.entity.ServerBlockEntity;
import net.montoyo.wd.item.ItemLinker;
import net.montoyo.wd.net.WDNetworkRegistry;
import net.montoyo.wd.net.client_bound.S2CMessageCloseGui;
import net.montoyo.wd.utilities.Log;
import org.jetbrains.annotations.Nullable;

public class PeripheralBlock extends WDContainerBlock {
    DefaultPeripheral type;

    public PeripheralBlock(Properties props, DefaultPeripheral type) {
        // Build Properties manually — ofFullCopy(STONE) carries requiresCorrectToolForDrops=true,
        // which would force pickaxe-only drops. Original mod always drops.
        super(props.pushReaction(PushReaction.IMMOVEABLE)
                .mapColor(net.minecraft.world.level.material.MapColor.STONE)
                .sound(net.minecraft.world.level.block.sounds.BlockSoundSets.STONE)
                .strength(1.5f, 10.f));
        this.type = type;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        BlockEntityType.BlockEntitySupplier<? extends BlockEntity> cls = type.getTEClass();
        if (cls == null)
            return null;

        try {
            return cls.create(pos, state);
        } catch (Throwable t) {
            Log.errorEx("Couldn't instantiate peripheral TileEntity:", t);
        }

        return null;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (player.isShiftKeyDown())
            return InteractionResult.TRY_WITH_EMPTY_HAND;

        if (stack.getItem() instanceof ItemLinker)
            return InteractionResult.TRY_WITH_EMPTY_HAND;

        BlockEntity te = world.getBlockEntity(pos);

        if (te instanceof AbstractPeripheralBlockEntity)
            return ((AbstractPeripheralBlockEntity) te).onRightClick(player, hand);
        else if (te instanceof ServerBlockEntity) {
            ((ServerBlockEntity) te).onPlayerRightClick(player);
            return InteractionResult.SUCCESS;
        } else
            return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (world.isClientSide())
            return;

        if (placer instanceof Player) {
            BlockEntity te = world.getBlockEntity(pos);

            if (te instanceof ServerBlockEntity)
                ((ServerBlockEntity) te).setOwner((Player) placer);
            else if (te instanceof AbstractInterfaceBlockEntity)
                ((AbstractInterfaceBlockEntity) te).setOwner((Player) placer);
        }
    }


    @Override
    public void neighborChanged(BlockState state, Level world, BlockPos pos, Block neighborType, net.minecraft.world.level.redstone.Orientation orientation, boolean isMoving) {
        BlockEntity te = world.getBlockEntity(pos);
        if (te instanceof AbstractPeripheralBlockEntity)
            ((AbstractPeripheralBlockEntity) te).onNeighborChange(neighborType);
    }

    @Override
    public void playerDestroy(net.minecraft.server.level.ServerLevel world, net.minecraft.server.level.ServerPlayer player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack tool) {
        if (!world.isClientSide()) {
            WDNetworkRegistry.sendToNear(world, pos, 64.0, new S2CMessageCloseGui(pos));
        }
        super.playerDestroy(world, player, pos, state, blockEntity, tool);
    }

    @Override
    public void onBlockExploded(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, Explosion explosion) {
        WDNetworkRegistry.sendToNear(level, pos, 64.0, new S2CMessageCloseGui(pos));
        super.onBlockExploded(state, level, pos, explosion);
    }

}
