/*
 * Copyright (C) 2018 BARBOTIN Nicolas
 */

package net.montoyo.wd.item;

import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.montoyo.wd.WebDisplays;
import net.montoyo.wd.config.CommonConfig;
import net.montoyo.wd.core.CraftComponent;
import net.montoyo.wd.net.WDNetworkRegistry;
import net.montoyo.wd.net.server_bound.C2SMessageMinepadUrl;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.UUID;

public class ItemMinePad2 extends Item implements WDItem {
    private final boolean upgraded;

    public ItemMinePad2(Properties properties, boolean upgraded) {
        super(properties
                        .stacksTo(1)
//				.tab(WebDisplays.CREATIVE_TAB)
        );
        this.upgraded = upgraded;
    }

    public boolean isUpgraded() {
        return upgraded;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<net.minecraft.network.chat.Component> tooltip, net.minecraft.world.item.TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        if (upgraded) {
            tooltip.accept(net.minecraft.network.chat.Component.translatable("webdisplays.minepad2.info").withStyle(net.minecraft.ChatFormatting.RED));
        }
    }

    private static String getURL(ItemStack is) {
        CompoundTag tag = is.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (tag.isEmpty() || !tag.contains("PadURL"))
            return CommonConfig.Browser.homepage;
        else
            return tag.getStringOr("PadURL", "");
    }

    @Override
    @Nonnull
    public InteractionResult use(Level world, Player ply, @Nonnull InteractionHand hand) {
        ItemStack is = ply.getItemInHand(hand);
        if (world.isClientSide()) {
            CompoundTag tag = is.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            var padId = tag.read("PadID", UUIDUtil.CODEC);
            if (ply.isShiftKeyDown()) {
                WebDisplays.PROXY.displaySetPadURLGui(is, getURL(is));
            } else if (padId.isPresent()) {
                WebDisplays.PROXY.openMinePadGui(padId.get());
            } else {
                UUID uuid = UUID.randomUUID();
                String url = getURL(is);
                tag.store("PadID", UUIDUtil.CODEC, uuid);
                tag.putString("PadURL", url);
                is.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
                WDNetworkRegistry.sendToServer(new C2SMessageMinepadUrl(uuid, url));
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity ent) {
        if (ent.onGround() && !ent.level().isClientSide()) {
            CompoundTag tag = ent.getItem().getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();

            if (!tag.isEmpty() && tag.contains("ThrowHeight")) {
                //Delete it, it touched the ground
                double height = tag.getDoubleOr("ThrowHeight", 0.0);
                UUID thrower = null;

                if (tag.contains("ThrowerMSB") && tag.contains("ThrowerLSB"))
                    thrower = new UUID(tag.getLongOr("ThrowerMSB", 0L), tag.getLongOr("ThrowerLSB", 0L));

                if (tag.contains("PadID") || tag.contains("PadURL")) {
                    tag.remove("ThrowerMSB");
                    tag.remove("ThrowerLSB");
                    tag.remove("ThrowHeight");
                    ent.getItem().set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
                } else //We can delete the whole tag
                    ent.getItem().remove(DataComponents.CUSTOM_DATA);

                if (thrower != null && height - ent.getBlockY() >= 20.0) {
                    ent.level().playSound(null, ent.getBlockX(), ent.getBlockY(), ent.getBlockZ(), SoundEvents.GLASS.breakSound().orElseThrow().value(), SoundSource.BLOCKS, 4.0f, 1.0f);
                    ent.level().addFreshEntity(new ItemEntity(ent.level(), ent.getBlockX(), ent.getBlockY(), ent.getBlockZ(), CraftComponent.EXTCARD.makeItemStack()));
                    ent.setRemoved(Entity.RemovalReason.CHANGED_DIMENSION);

                    Player ply = ent.level().getPlayerByUUID(thrower);
                    if (ply instanceof ServerPlayer)
                        WebDisplays.CRITERION_PAD_BREAK.get().trigger((ServerPlayer) ply);
                }
            }
        }

        return false;
    }

    @Nullable
    @Override
    public String getWikiName(@Nonnull ItemStack is) {
        return is.getItem().getName(is).getString();
    }
}
