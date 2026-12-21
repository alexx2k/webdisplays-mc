package net.montoyo.wd.controls;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.montoyo.wd.controls.builtin.*;
import net.montoyo.wd.utilities.Log;

import java.util.HashMap;

// TODO: enable deferred registry of these
public class ScreenControlRegistry {
    private static final HashMap<Identifier, ScreenControlType<?>> CONTROL_TYPES = new HashMap<>();

    public static void register(Identifier name, ScreenControlType<?> type) {
        if (CONTROL_TYPES.containsKey(name)) {
            Log.warning("ScreenControlRegistry#CONTROL_TYPES already contains an entry with name " + name);
            throw new IllegalArgumentException("Cannot have two entries with the same name.");
        }
        CONTROL_TYPES.put(name, type);
    }

    static {
        register(SetURLControl.id, new ScreenControlType<>(SetURLControl.class, SetURLControl::new));
        register(KeyTypedControl.id, new ScreenControlType<>(KeyTypedControl.class, KeyTypedControl::new));
        register(AutoVolumeControl.id, new ScreenControlType<>(AutoVolumeControl.class, AutoVolumeControl::new));
        register(OwnerVolumeControl.id, new ScreenControlType<>(OwnerVolumeControl.class, OwnerVolumeControl::new));
        register(JSRequestControl.id, new ScreenControlType<>(JSRequestControl.class, JSRequestControl::new));
        register(LaserControl.id, new ScreenControlType<>(LaserControl.class, LaserControl::new));
        register(ScreenModifyControl.id, new ScreenControlType<>(ScreenModifyControl.class, ScreenModifyControl::new));
        register(ModifyFriendListControl.id, new ScreenControlType<>(ModifyFriendListControl.class, ModifyFriendListControl::new));
        register(ManageRightsAndUpdgradesControl.id, new ScreenControlType<>(ManageRightsAndUpdgradesControl.class, ManageRightsAndUpdgradesControl::new));
        register(ClickControl.id, new ScreenControlType<>(ClickControl.class, ClickControl::new));
        register(OwnerControl.id, new ScreenControlType<>(OwnerControl.class, OwnerControl::new));
        register(TurnOffControl.id, new ScreenControlType<>(TurnOffControl.class, (buf) -> TurnOffControl.INSTANCE));
        register(VideoSyncControl.id, new ScreenControlType<>(VideoSyncControl.class, VideoSyncControl::new));
        register(ForceSyncControl.id, new ScreenControlType<>(ForceSyncControl.class, ForceSyncControl::new));
        register(ForceSyncBroadcast.id, new ScreenControlType<>(ForceSyncBroadcast.class, ForceSyncBroadcast::new));
        register(SyncEnabledControl.id, new ScreenControlType<>(SyncEnabledControl.class, SyncEnabledControl::new));
    }

    public static ScreenControl parse(FriendlyByteBuf buf) {
        return CONTROL_TYPES.get(Identifier.parse(buf.readUtf()))
                .deserializer.apply(buf);
    }

    public static void init() {
        /* NO-OP: allows static init to run during mod init in dev env */
    }
}
