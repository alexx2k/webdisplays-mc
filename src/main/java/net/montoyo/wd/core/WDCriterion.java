/*
 * Copyright (C) 2018 BARBOTIN Nicolas
 */

package net.montoyo.wd.core;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import java.util.Optional;

public class WDCriterion extends SimpleCriterionTrigger<WDCriterion.TriggerInstance> {

    private final String id;

    public WDCriterion(@Nonnull String name) {
        id = name;
    }

    public String getId() {
        return id;
    }

    @Override
    public @NotNull Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player) {
        this.trigger(player, instance -> true);
    }

    public record TriggerInstance(Optional<Holder<LootItemCondition>> player) implements SimpleInstance {
        static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(LootItemCondition.CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player))
                        .apply(instance, TriggerInstance::new));
    }
}
