package com.aeldrin.amble.advancement;

import com.aeldrin.amble.Amble;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModTriggers {

	public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS =
		DeferredRegister.create(Registries.TRIGGER_TYPE, Amble.MODID);

	public static final Supplier<FallSaveTrigger> FALL_SAVE =
		TRIGGERS.register("fall_save", FallSaveTrigger::new);
}
