/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 */
package onzesmp.plugin.managers;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import onzesmp.plugin.OnzeSMP;
import org.bukkit.entity.Player;

public final class ModCheckerManager {
    private final OnzeSMP plugin;
    private final Map<UUID, ScanResult> lastResults = new ConcurrentHashMap<UUID, ScanResult>();

    public ModCheckerManager(OnzeSMP onzeSMP) {
        this.plugin = onzeSMP;
    }

    public boolean enabled() {
        return this.plugin.getConfig().getBoolean("mods.enabled", true);
    }

    public ScanResult scan(Player player, boolean bl) {
        if (player == null) {
            return ScanResult.empty();
        }
        String string = this.detectBrand(player);
        List<String> list = this.detectChannels(player);
        List list2 = this.plugin.getConfig().getStringList("mods.banned-mods");
        if (list2.isEmpty()) {
            list2 = this.plugin.getConfig().getStringList("mod-checker.banned-mods");
        }
        LinkedHashSet<String> linkedHashSet = new LinkedHashSet<String>();
        if (!(string == null || string.isBlank() || string.equalsIgnoreCase("unknown") || string.equalsIgnoreCase("onbekend"))) {
            linkedHashSet.add(string);
        }
        linkedHashSet.addAll(list);
        List<String> list3 = this.matchIdentifiers(linkedHashSet, list2);
        List<String> list4 = this.extractHints(string, list);
        ScanResult scanResult = new ScanResult(string == null ? "onbekend" : string, list, list4, list3);
        this.lastResults.put(player.getUniqueId(), scanResult);
        return scanResult;
    }

    public ScanResult getLastResult(UUID uUID) {
        return this.lastResults.get(uUID);
    }

    private String detectBrand(Player player) {
        try {
            Method method = player.getClass().getMethod("getClientBrandName", new Class[0]);
            Object object = method.invoke(player, new Object[0]);
            return object == null ? "onbekend" : String.valueOf(object);
        }
        catch (Throwable throwable) {
            try {
                Method method = player.getClass().getMethod("getClientBrand", new Class[0]);
                Object object = method.invoke(player, new Object[0]);
                return object == null ? "onbekend" : String.valueOf(object);
            }
            catch (Throwable throwable2) {
                return "onbekend";
            }
        }
    }

    private List<String> detectChannels(Player player) {
        try {
            Method method = player.getClass().getMethod("getListeningPluginChannels", new Class[0]);
            Object object = method.invoke(player, new Object[0]);
            if (!(object instanceof Collection)) {
                return List.of();
            }
            Collection collection = (Collection)object;
            ArrayList<String> arrayList = new ArrayList<String>();
            for (Object e : collection) {
                if (e == null) continue;
                arrayList.add(String.valueOf(e));
            }
            arrayList.sort(String.CASE_INSENSITIVE_ORDER);
            return List.copyOf(arrayList);
        }
        catch (Throwable throwable) {
            return List.of();
        }
    }

    private List<String> extractHints(String string, List<String> list) {
        LinkedHashSet<String> linkedHashSet = new LinkedHashSet<String>();
        this.addHint(linkedHashSet, string);
        for (String string2 : list) {
            String string3 = string2.toLowerCase(Locale.ROOT);
            if (string3.contains("fabric")) {
                linkedHashSet.add("Fabric");
            }
            if (string3.contains("forge") || string3.contains("fml")) {
                linkedHashSet.add("Forge/FML");
            }
            if (string3.contains("lunar")) {
                linkedHashSet.add("Lunar Client");
            }
            if (string3.contains("badlion")) {
                linkedHashSet.add("Badlion Client");
            }
            if (string3.contains("meteor")) {
                linkedHashSet.add("Meteor-hint");
            }
            if (!string3.contains("wurst")) continue;
            linkedHashSet.add("Wurst-hint");
        }
        return List.copyOf(linkedHashSet);
    }

    private void addHint(Set<String> set, String string) {
        if (string == null || string.isBlank() || string.equalsIgnoreCase("onbekend")) {
            return;
        }
        String string2 = string.toLowerCase(Locale.ROOT);
        if (string2.contains("fabric")) {
            set.add("Fabric");
        } else if (string2.contains("forge") || string2.contains("fml")) {
            set.add("Forge/FML");
        } else if (string2.contains("vanilla")) {
            set.add("Vanilla-brand");
        } else {
            set.add("Brand: " + string);
        }
    }

    private List<String> matchIdentifiers(Collection<String> collection, List<String> list) {
        LinkedHashSet<String> linkedHashSet = new LinkedHashSet<String>();
        block0: for (String string : list) {
            String string2;
            if (string == null || string.isBlank() || (string2 = this.normalize(string)).isEmpty()) continue;
            for (String string3 : collection) {
                if (!this.normalize(string3).contains(string2)) continue;
                linkedHashSet.add(string);
                continue block0;
            }
        }
        return List.copyOf(linkedHashSet);
    }

    private String normalize(String string) {
        return string == null ? "" : string.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "");
    }

    public void beginVerification(Player player) {
    }

    public VerificationState pollVerification(Player player) {
        return VerificationState.VERIFIED;
    }

    public boolean isPending(Player player) {
        return false;
    }

    public boolean isVerified(Player player) {
        return true;
    }

    public void handleQuit(Player player) {
    }

    public boolean requireCompanion() {
        return false;
    }

    public static final class ScanResult {
        public final String brand;
        public final List<String> channels;
        public final List<String> reportedMods;
        public final List<String> reportedResourcePacks = List.of();
        public final List<String> matchedMods;
        public final List<String> matchedResourcePacks = List.of();
        public final boolean suspicious;
        public final boolean companionPresent = false;

        public ScanResult(String string, List<String> list, List<String> list2, List<String> list3) {
            this.brand = string;
            this.channels = List.copyOf(list);
            this.reportedMods = List.copyOf(list2);
            this.matchedMods = List.copyOf(list3);
            this.suspicious = !list3.isEmpty();
        }

        static ScanResult empty() {
            return new ScanResult("onbekend", List.of(), List.of(), List.of());
        }
    }

    public static enum VerificationState {
        PENDING,
        VERIFIED,
        DENIED,
        OFFLINE,
        NOT_PENDING;

    }
}

