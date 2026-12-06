/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.CommandSender
 */
package onzesmp.plugin.commands;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import onzesmp.plugin.managers.JailAddonManager;
import onzesmp.plugin.managers.JailManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.command.CommandSender;

public final class JailDeleteSupport {
    private JailDeleteSupport() {
    }

    public static boolean handle(JailManager jailManager, JailAddonManager jailAddonManager, CommandSender commandSender, String string, String[] stringArray) {
        if (string == null || !string.equalsIgnoreCase("jail") || stringArray == null || stringArray.length == 0) {
            return false;
        }
        String string2 = stringArray[0].toLowerCase(Locale.ROOT);
        if (!(string2.equals("delete") || string2.equals("remove") || string2.equals("verwijder") || string2.equals("reset"))) {
            return false;
        }
        if (!(commandSender.isOp() || commandSender.hasPermission("onzesmp.admin") || commandSender.hasPermission("onzesmp.jail"))) {
            MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming om de jail te verwijderen."));
            return true;
        }
        try {
            Object throwable;
            Object object3;
            Field field = JailManager.class.getDeclaredField("data");
            field.setAccessible(true);
            Object object4 = field.get(jailManager);
            Method method = object4.getClass().getMethod("get", new Class[0]);
            Object object5 = method.invoke(object4, new Object[0]);
            Method method2 = object5.getClass().getMethod("contains", String.class);
            boolean bl = Boolean.TRUE.equals(method2.invoke(object5, "setup"));
            ArrayList<UUID> arrayList = new ArrayList<UUID>();
            try {
                Method object6;
                Method method3 = object5.getClass().getMethod("getConfigurationSection", String.class);
                object3 = method3.invoke(object5, "players");
                if (object3 != null && (throwable = (object6 = object3.getClass().getMethod("getKeys", Boolean.TYPE)).invoke(object3, false)) instanceof Set) {
                    Set set = (Set)throwable;
                    for (Object e : set) {
                        if (e == null) continue;
                        try {
                            arrayList.add(UUID.fromString(String.valueOf(e)));
                        }
                        catch (IllegalArgumentException illegalArgumentException) {}
                    }
                }
            }
            catch (ReflectiveOperationException reflectiveOperationException) {
                // empty catch block
            }
            int n = 0;
            for (UUID uUID : arrayList) {
                try {
                    if (jailAddonManager.releaseAndReturn(uUID)) {
                        ++n;
                    } else {
                        jailManager.unjail(uUID);
                    }
                }
                catch (Throwable throwable2) {
                    try {
                        jailManager.unjail(uUID);
                    }
                    catch (Throwable throwable3) {
                        // empty catch block
                    }
                }
                try {
                    jailAddonManager.clear(uUID);
                }
                catch (Throwable throwable4) {}
            }
            try {
                jailManager.shutdown();
            }
            catch (Throwable throwable5) {
                // empty catch block
            }
            object3 = object5.getClass().getMethod("set", String.class, Object.class);
            ((Method)object3).invoke(object5, "players", null);
            ((Method)object3).invoke(object5, "setup", null);
            Method method3 = object4.getClass().getMethod("save", new Class[0]);
            method3.invoke(object4, new Object[0]);
            JailDeleteSupport.clearCollectionField(jailManager, "setupPlayers");
            JailDeleteSupport.clearCollectionField(jailManager, "buttonMode");
            JailDeleteSupport.clearCollectionField(jailManager, "lastSetupBlock");
            JailDeleteSupport.clearCollectionField(jailManager, "setupPos1");
            JailDeleteSupport.clearCollectionField(jailManager, "expectedButtons");
            JailDeleteSupport.clearCollectionField(jailManager, "lastMoveAt");
            JailDeleteSupport.clearCollectionField(jailManager, "blackWoolSince");
            JailDeleteSupport.clearCollectionField(jailManager, "escapeCooldown");
            JailDeleteSupport.clearCollectionField(jailManager, "floorStates");
            try {
                jailManager.reloadTasks();
            }
            catch (Throwable throwable6) {
                // empty catch block
            }
            if (!bl && arrayList.isEmpty()) {
                MessageUtil.send(commandSender, MessageUtil.jail("Er is geen opgeslagen jail om te verwijderen."));
            } else {
                throwable = n > 0 ? " Vrijgelaten spelers: " + n + "." : "";
                MessageUtil.send(commandSender, MessageUtil.jailSuccess("Jail verwijderd." + (String)throwable + " Je kunt nu opnieuw /jail setup gebruiken."));
            }
            return true;
        }
        catch (Throwable throwable) {
            MessageUtil.send(commandSender, MessageUtil.error("Kon de jail niet verwijderen: " + throwable.getClass().getSimpleName() + "."));
            return true;
        }
    }

    private static void clearCollectionField(Object object, String string) {
        try {
            Field field = object.getClass().getDeclaredField(string);
            field.setAccessible(true);
            Object object2 = field.get(object);
            if (object2 instanceof Map) {
                Map map = (Map)object2;
                map.clear();
            } else if (object2 instanceof Collection) {
                Collection collection = (Collection)object2;
                collection.clear();
            }
        }
        catch (ReflectiveOperationException reflectiveOperationException) {
            // empty catch block
        }
    }
}

