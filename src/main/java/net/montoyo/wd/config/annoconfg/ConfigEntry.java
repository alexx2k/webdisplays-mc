package net.montoyo.wd.config.annoconfg;

import java.lang.reflect.Field;
import java.util.function.Supplier;

record ConfigEntry(Field field, Supplier<?> supplier) {
	void apply() {
		try {
			field.set(null, supplier.get());
		} catch (IllegalAccessException e) {
			throw new IllegalStateException("Unable to update " + field, e);
		}
	}
}
