/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.update;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import onzesmp.plugin.update.DuelAnimations228;
import onzesmp.plugin.update.DuelExpansion217;
import onzesmp.plugin.update.DuelMapTool218;
import onzesmp.plugin.update.DuelMenu216;
import onzesmp.plugin.update.DuelPresentation224;
import onzesmp.plugin.update.DuelStore203;
import onzesmp.plugin.update.Duels216;
import onzesmp.feature.rewards.Season1Features;

final class DuelSetup226 {
    static final Map<String, Job> jobs = new HashMap<String, Job>();

    DuelSetup226() {
    }

    static boolean command(Object object, String[] stringArray) throws Throwable {
        String string;
        if (!Season1Features.isPlayer(object)) {
            Season1Features.msg(object, "\u00a7cGebruik /duel in Minecraft.");
            return true;
        }
        if (!Season1Features.perm(object, "onzesmp.player") && !Season1Features.perm(object, "onzesmp.admin")) {
            Season1Features.msg(object, "\u00a7cJe hebt geen toegang tot duels.");
            return true;
        }
        String string2 = string = stringArray.length == 0 ? "" : stringArray[0].toLowerCase(Locale.ROOT);
        if (string.equals("animaties") || string.equals("animations")) {
            DuelAnimations228.menu(object, false);
            return true;
        }
        if (string.equals("setup") || string.equals("help") || string.equals("info") && stringArray.length == 1) {
            if (Duels216.active(object)) {
                Season1Features.msg(object, "\u00a7eVerlaat eerst je duel met /duel leave.");
                return true;
            }
            if (string.equals("help")) {
                DuelSetup226.help(object);
                return true;
            }
            if (!Season1Features.perm(object, "onzesmp.admin")) {
                Season1Features.msg(object, "\u00a7cDuelbeheer is alleen voor staff.");
                return true;
            }
            if (stringArray.length == 2) {
                String string3 = stringArray[1].toLowerCase(Locale.ROOT);
                if (!DuelStore203.valid(string3)) {
                    Season1Features.msg(object, "\u00a7cGebruik 1-32 kleine letters, cijfers, - of _.");
                    return true;
                }
                if (DuelStore203.get("maps." + string3) == null) {
                    if (!DuelSetup226.writable(object)) {
                        return true;
                    }
                    DuelSetup226.create(object, string3);
                } else {
                    DuelStore203.editors.put(Season1Features.uuid(object), string3);
                }
            }
            DuelSetup226.editor(object);
            return true;
        }
        if (string.equals("map") || string.equals("arena") || string.equals("kit") || Duels216.EDIT.contains(string)) {
            if (!Season1Features.perm(object, "onzesmp.admin")) {
                Season1Features.msg(object, "\u00a7cDuelbeheer is alleen voor staff.");
                return true;
            }
            if (!DuelSetup226.writable(object)) {
                return true;
            }
        }
        if ((string.equals("map") || string.equals("arena")) && stringArray.length == 3 && stringArray[1].equalsIgnoreCase("pregenerate")) {
            DuelSetup226.pregen(object, stringArray[2].toLowerCase(Locale.ROOT));
            return true;
        }
        return DuelMapTool218.command(object, stringArray);
    }

    static boolean writable(Object object) throws Throwable {
        if (!Season1Features.perm(object, "onzesmp.admin")) {
            Season1Features.msg(object, "\u00a7cGeen toestemming voor duelbeheer.");
            return false;
        }
        if (!DuelStore203.healthy) {
            Season1Features.msg(object, "\u00a7cDe duelopslag heeft een fout. Controleer eerst de console.");
            return false;
        }
        if (!Duels216.arenas.isEmpty() || Duels216.active(object) || !jobs.isEmpty()) {
            Season1Features.msg(object, "\u00a7eWacht tot actieve duels en mapvoorbereiding klaar zijn.");
            return false;
        }
        return true;
    }

    static void create(Object object, String string) throws Throwable {
        if (!DuelStore203.valid(string) || DuelStore203.get("maps." + string) != null) {
            throw new IllegalArgumentException("Map bestaat of naam ongeldig");
        }
        DuelStore203.set("maps." + string + ".min", 1);
        DuelStore203.set("maps." + string + ".max", 10);
        DuelStore203.set("maps." + string + ".enabled", false);
        DuelStore203.save();
        DuelStore203.editors.put(Season1Features.uuid(object), string);
        Season1Features.msg(object, "\u00a7bMap \u00a7f" + string + " \u00a7bis aangemaakt. Begin met de twee hoeken.");
    }

    static String map(Object object) throws Throwable {
        return DuelStore203.editors.get(Season1Features.uuid(object));
    }

    static List<String> problems(String string) throws Throwable {
        Object object;
        ArrayList<String> arrayList = new ArrayList<String>();
        String string2 = "maps." + string;
        Object object2 = Duels216.get(string2 + ".hoek1");
        Object object3 = Duels216.get(string2 + ".hoek2");
        if (object2 == null) {
            arrayList.add("Hoek 1 ontbreekt");
        }
        if (object3 == null) {
            arrayList.add("Hoek 2 ontbreekt");
        }
        if (object2 != null && object3 != null && !Objects.equals(Season1Features.invoke(object2, "getWorld", new Object[0]), Season1Features.invoke(object3, "getWorld", new Object[0]))) {
            arrayList.add("Hoeken liggen in verschillende werelden");
        }
        for (int i = 1; i <= 2; ++i) {
            object = Duels216.get(string2 + ".team" + i);
            if (object == null) {
                arrayList.add("Startpositie " + i + " ontbreekt");
                continue;
            }
            if (DuelStore203.inside(object, object2, object3) && DuelStore203.safe(object)) continue;
            arrayList.add("Startpositie " + i + " is onveilig of buiten de arena");
        }
        Object object4 = Duels216.get(string2 + ".team1");
        object = Duels216.get(string2 + ".team2");
        if (object4 != null && object != null && Objects.equals(Season1Features.invoke(object4, "getWorld", new Object[0]), Season1Features.invoke(object, "getWorld", new Object[0]))) {
            Object[] objectArray = new Object[]{object};
            if (((Number)Season1Features.invoke(object4, "distanceSquared", objectArray)).doubleValue() < 4.0) {
                arrayList.add("Startposities staan minder dan 2 blokken uit elkaar");
            }
        }
        if (Duels216.kits(string).isEmpty()) {
            arrayList.add("Geen complete kit gekoppeld");
        }
        int n = Duels216.integer(string2 + ".min", 0);
        int n2 = Duels216.integer(string2 + ".max", 0);
        if (n < 1 || n2 < n || n2 > 60) {
            arrayList.add("Rondetijd moet tussen 1 en 60 minuten liggen");
        }
        return arrayList;
    }

    static String status(boolean bl) {
        return bl ? "\u00a7aGereed" : "\u00a7cNog instellen";
    }

    static void editor(Object object) throws Throwable {
        if (!Season1Features.perm(object, "onzesmp.admin")) {
            return;
        }
        String string = DuelSetup226.map(object);
        if (string != null && Duels216.get("maps." + string) == null) {
            DuelStore203.editors.remove(Season1Features.uuid(object));
            string = null;
        }
        String string2 = string;
        Object object2 = DuelMenu216.base("Duelsetup");
        HashMap<Integer, DuelMenu216.Action> hashMap = new HashMap<Integer, DuelMenu216.Action>();
        DuelMenu216.add(object2, hashMap, 4, "BOOK", "\u00a7b\u00a7lBEGIN HIER", () -> DuelSetup226.help(object), "\u00a771. Maak of kies een map.", "\u00a772. Stel twee hoeken en twee startplekken in.", "\u00a773. Koppel een kit en kies de rondetijden.", "\u00a774. Controleer en schakel de map in.", "\u00a77Alles wordt bij iedere wijziging opgeslagen.");
        DuelMenu216.add(object2, hashMap, 10, "LIME_CONCRETE", "\u00a7aNieuwe map maken", () -> {
            if (!DuelSetup226.writable(object)) {
                return;
            }
            int n = 1;
            while (Duels216.get("maps.arena_" + n) != null) {
                ++n;
            }
            DuelSetup226.create(object, "arena_" + n);
            DuelSetup226.editor(object);
        }, "\u00a77Klik voor een nieuwe map met een vrije naam.", "\u00a77Eigen naam? /duel setup <naam>");
        DuelMenu216.add(object2, hashMap, 12, "CHEST", "\u00a7bBestaande map kiezen", () -> DuelSetup226.maps(object, 0), "\u00a77Beheer ook je eerder opgeslagen maps.");
        DuelMenu216.add(object2, hashMap, 14, "GRASS_BLOCK", "\u00a7bGeselecteerd: \u00a7f" + Objects.toString(string, "geen map"), () -> DuelSetup226.maps(object, 0), "\u00a77Alle knoppen hieronder wijzigen deze map.");
        DuelMenu216.add(object2, hashMap, 16, "NOTE_BLOCK", "\u00a7bGeluiden: \u00a7f" + (DuelPresentation224.enabled() ? "aan" : "uit"), () -> {
            if (!DuelSetup226.writable(object)) {
                return;
            }
            DuelStore203.set("presentation.sounds", !DuelPresentation224.enabled());
            DuelStore203.save();
            DuelSetup226.editor(object);
        }, "\u00a77Klik om duelgeluiden serverbreed aan/uit te zetten.");
        if (string != null) {
            String string3 = "maps." + string;
            List<String> list = DuelSetup226.problems(string);
            boolean bl = !Boolean.FALSE.equals(Duels216.get(string3 + ".enabled"));
            DuelMenu216.add(object2, hashMap, 19, "WOODEN_AXE", "\u00a7b1. Hoek 1 \u00a78\u2022 " + DuelSetup226.status(Duels216.get(string3 + ".hoek1") != null), () -> DuelSetup226.corner(object, string2, 1), "\u00a77Ga naar een lage hoek van je arena.", "\u00a77Open /duel setup en klik hier.", "\u00a7eJe huidige positie wordt Hoek 1.");
            DuelMenu216.add(object2, hashMap, 20, "GOLDEN_AXE", "\u00a7b2. Hoek 2 \u00a78\u2022 " + DuelSetup226.status(Duels216.get(string3 + ".hoek2") != null), () -> DuelSetup226.corner(object, string2, 2), "\u00a77Ga naar de tegenoverliggende hoge hoek.", "\u00a77Neem genoeg hoogte voor springen en spectaten.", "\u00a7eJe huidige positie wordt Hoek 2.");
            DuelMenu216.add(object2, hashMap, 22, "BLUE_BED", "\u00a7b3. Startplek 1 \u00a78\u2022 " + DuelSetup226.status(Duels216.get(string3 + ".team1") != null), () -> DuelSetup226.spawn(object, string2, 1), "\u00a77Ga veilig IN de arena staan.", "\u00a77Kijk naar waar speler 1 heen moet kijken.", "\u00a7eKlik: huidige plek + kijkrichting opslaan.");
            DuelMenu216.add(object2, hashMap, 23, "RED_BED", "\u00a7b4. Startplek 2 \u00a78\u2022 " + DuelSetup226.status(Duels216.get(string3 + ".team2") != null), () -> DuelSetup226.spawn(object, string2, 2), "\u00a77Ga aan de andere kant van de arena staan.", "\u00a77Houd minstens 2 blokken afstand.", "\u00a7eKlik: huidige plek + kijkrichting opslaan.");
            DuelMenu216.add(object2, hashMap, 25, "DIAMOND_CHESTPLATE", "\u00a7b5. Kits \u00a78\u2022 " + DuelSetup226.status(!Duels216.kits(string).isEmpty()), () -> DuelSetup226.kits(object, string2, 0), "\u00a77Kits koppelen of je uitrusting opslaan.", "\u00a77Gekoppeld: " + String.join((CharSequence)", ", Duels216.kits(string)));
            DuelMenu216.add(object2, hashMap, 28, "CLOCK", "\u00a7b6. Rondetijden \u00a78\u2022 \u00a7f" + Duels216.integer(string3 + ".min", 1) + " - " + Duels216.integer(string3 + ".max", 10) + " min", () -> DuelSetup226.times(object, string2), "\u00a77Klik voor minimum en maximum.", "\u00a77Spelers kiezen hierbinnen hun tijd per ronde.");
            Job job = jobs.get(string);
            DuelMenu216.add(object2, hashMap, 30, "FURNACE", "\u00a7b7. Map voorbereiden", () -> DuelSetup226.pregen(object, string2), new String[]{job == null ? "\u00a77Klik om chunks vooraf te laten genereren." : "\u00a7eBezig: " + job.done + " / " + job.total + " chunks", "\u00a77Maakt geen gebouwen en reset geen blokken.", "\u00a77Optioneel; helpt laden bij het eerste duel.", "\u00a77Maximaal 1024 chunks per opdracht."});
            ArrayList<Object> arrayList = new ArrayList<Object>();
            if (list.isEmpty()) {
                arrayList.add("\u00a7aAlle verplichte instellingen zijn compleet.");
            } else {
                for (String string4 : list) {
                    arrayList.add("\u00a7c\u2022 " + string4);
                }
            }
            arrayList.add("\u00a77Klik om de checklist te verversen.");
            DuelMenu216.add(object2, hashMap, 32, list.isEmpty() ? "LIME_DYE" : "RED_DYE", "\u00a7b8. Controle \u00a78\u2022 \u00a7f" + list.size() + " aandachtspunten", () -> DuelSetup226.editor(object), (String[])arrayList.toArray(String[]::new));
            DuelMenu216.add(object2, hashMap, 34, bl ? "RED_CONCRETE" : "LIME_CONCRETE", bl ? "\u00a7eMap uitschakelen" : "\u00a7aMap inschakelen", () -> {
                boolean blT;
                if (!DuelSetup226.writable(object)) {
                    return;
                }
                boolean bl2 = blT = !Boolean.FALSE.equals(Duels216.get("maps." + string2 + ".enabled"));
                if (!bl2 && !DuelSetup226.problems(string2).isEmpty()) {
                    Season1Features.msg(object, "\u00a7eVoltooi eerst alle rode punten van de checklist.");
                    DuelSetup226.editor(object);
                    return;
                }
                DuelStore203.set("maps." + string2 + ".enabled", !blT);
                DuelStore203.save();
                if (blT) {
                    DuelExpansion217.disabled.add(string2);
                } else {
                    DuelExpansion217.disabled.remove(string2);
                }
                DuelSetup226.editor(object);
            }, "\u00a77Status: " + (bl ? "\u00a7aingeschakeld" : "\u00a7euitgeschakeld"), "\u00a77Inschakelen kan pas als de checklist compleet is.");
            DuelMenu216.add(object2, hashMap, 40, "SPYGLASS", "\u00a7bGrenzen en mapinfo", () -> DuelSetup226.details(object, string2), "\u00a77Bekijk exacte co\u00f6rdinaten en de uitleg.");
        } else {
            DuelMenu216.button(object2, 31, "PAPER", "\u00a7eMaak eerst een map of kies een bestaande.", "\u00a77Klik linksboven op Nieuwe map maken.");
        }
        DuelMenu216.add(object2, hashMap, 45, "ARROW", "\u00a7bTerug naar duels", () -> DuelMenu216.open(object), new String[0]);
        DuelMenu216.add(object2, hashMap, 49, "COMPASS", "\u00a7bVerversen", () -> DuelSetup226.editor(object), new String[0]);
        DuelMenu216.add(object2, hashMap, 53, "BARRIER", "\u00a7cSluiten en positie kiezen", () -> Season1Features.invoke(object, "closeInventory", new Object[0]), "\u00a77Loop naar je volgende hoek of startplek.", "\u00a77Open daarna opnieuw /duel setup.");
        DuelMenu216.show(object, object2, true, hashMap);
    }

    static void corner(Object object, String string, int n) throws Throwable {
        if (!DuelSetup226.writable(object)) {
            return;
        }
        Object object2 = Season1Features.invoke(Season1Features.invoke(object, "getLocation", new Object[0]), "clone", new Object[0]);
        Object object3 = Duels216.get("maps." + string + ".hoek" + (n == 1 ? 2 : 1));
        if (object3 != null && !Objects.equals(Season1Features.invoke(object3, "getWorld", new Object[0]), Season1Features.invoke(object2, "getWorld", new Object[0]))) {
            Season1Features.msg(object, "\u00a7cBeide hoeken moeten in dezelfde wereld staan.");
            return;
        }
        DuelStore203.set("maps." + string + ".hoek" + n, object2);
        DuelStore203.set("maps." + string + ".enabled", false);
        DuelStore203.set("maps." + string + ".pregenerated", false);
        DuelStore203.save();
        Season1Features.msg(object, "\u00a7bHoek " + n + " opgeslagen. \u00a77De map staat uit totdat je de checklist controleert en inschakelt.");
        DuelSetup226.editor(object);
    }

    static void spawn(Object object, String string, int n) throws Throwable {
        if (!DuelSetup226.writable(object)) {
            return;
        }
        DuelStore203.editors.put(Season1Features.uuid(object), string);
        DuelStore203.command(object, new String[]{"setspawn", "team" + n});
        DuelSetup226.editor(object);
    }

    static void maps(Object object, int n) throws Throwable {
        ArrayList<String> arrayList = new ArrayList<String>();
        for (Object mapKey : DuelStore203.keys("maps")) {
            arrayList.add(mapKey.toString());
        }
        Collections.sort(arrayList);
        int n2 = Math.max(0, Math.min(n, Math.max(0, (arrayList.size() - 1) / 21)));
        Object object22 = DuelMenu216.base("Bestaande maps");
        HashMap<Integer, DuelMenu216.Action> hashMap = new HashMap<Integer, DuelMenu216.Action>();
        for (int i = 0; i < 21 && n2 * 21 + i < arrayList.size(); ++i) {
            String string = (String)arrayList.get(n2 * 21 + i);
            DuelMenu216.add(object22, hashMap, DuelMenu216.LIST_SLOTS[i], Duels216.ready(string) ? "GRASS_BLOCK" : "DIRT", "\u00a7b" + string, () -> {
                DuelStore203.editors.put(Season1Features.uuid(object), string);
                DuelSetup226.editor(object);
            }, "\u00a77Klik om deze map te beheren.", "\u00a77Status: " + (Duels216.ready(string) ? "\u00a7aspeelbaar" : "\u00a7enog niet speelbaar"));
        }
        if (arrayList.isEmpty()) {
            DuelMenu216.button(object22, 22, "BOOK", "\u00a7eNog geen maps", "\u00a77Ga terug en klik op Nieuwe map maken.");
        }
        DuelMenu216.add(object22, hashMap, 45, "ARROW", "\u00a7bTerug", () -> DuelSetup226.editor(object), new String[0]);
        if (n2 > 0) {
            DuelMenu216.add(object22, hashMap, 48, "ARROW", "\u00a7bVorige", () -> DuelSetup226.maps(object, n2 - 1), new String[0]);
        }
        if ((n2 + 1) * 21 < arrayList.size()) {
            DuelMenu216.add(object22, hashMap, 50, "ARROW", "\u00a7bVolgende", () -> DuelSetup226.maps(object, n2 + 1), new String[0]);
        }
        DuelMenu216.show(object, object22, true, hashMap);
    }

    static void kits(Object object, String string, int n) throws Throwable {
        List<String> object222;
        ArrayList<String> arrayList = new ArrayList<String>();
        for (Object kitKey : DuelStore203.keys("kits")) {
            arrayList.add(kitKey.toString());
        }
        Collections.sort(arrayList);
        int n2 = Math.max(0, Math.min(n, Math.max(0, (arrayList.size() - 1) / 21)));
        object222 = (List<String>)Duels216.kits(string);
        Object object3 = DuelMenu216.base("Kits voor " + string);
        HashMap<Integer, DuelMenu216.Action> hashMap = new HashMap<Integer, DuelMenu216.Action>();
        DuelMenu216.button(object3, 4, "BOOK", "\u00a7bJe huidige uitrusting als kit", "\u00a77Sluit dit menu. Vul je inventaris en hotbar.", "\u00a77Trek armor aan en vul je offhand.", "\u00a77Kom terug en klik onderaan op Kit opslaan.", "\u00a77Je uitrusting blijft in je inventaris.");
        for (int i = 0; i < 21 && n2 * 21 + i < arrayList.size(); ++i) {
            String string2 = (String)arrayList.get(n2 * 21 + i);
            DuelMenu216.add(object3, hashMap, DuelMenu216.LIST_SLOTS[i], object222.contains(string2) ? "LIME_DYE" : "DIAMOND_SWORD", "\u00a7b" + string2 + (object222.contains(string2) ? " \u00a7a[gekoppeld]" : ""), () -> {
                if (!DuelSetup226.writable(object)) {
                    return;
                }
                ArrayList<String> kitList = new ArrayList<String>((List)Season1Features.invoke(DuelStore203.yaml, "getStringList", "maps." + string + ".kits"));
                if (!kitList.remove(string2)) {
                    kitList.add(string2);
                }
                DuelStore203.set("maps." + string + ".kits", kitList);
                DuelStore203.save();
                DuelSetup226.kits(object, string, n2);
            }, "\u00a77Klik om te koppelen of los te koppelen.", "\u00a77De opgeslagen kit zelf blijft behouden.");
        }
        DuelMenu216.add(object3, hashMap, 40, "CHEST", "\u00a7aNieuwe kit van mijn uitrusting", () -> {
            if (!DuelSetup226.writable(object)) {
                return;
            }
            int nKit = 1;
            while (Duels216.get("kits.kit_" + nKit) != null) {
                ++nKit;
            }
            String string2 = "kit_" + nKit;
            DuelStore203.command(object, new String[]{"setkit", string2});
            if (Duels216.get("kits." + string2) != null) {
                DuelStore203.editors.put(Season1Features.uuid(object), string);
                DuelStore203.command(object, new String[]{"allowkit", string2});
            }
            DuelSetup226.kits(object, string, n2);
        }, "\u00a77Slaat 36 slots, 4 armor-slots en offhand op.", "\u00a77Maakt een nieuwe naam; overschrijft niets.", "\u00a77Wordt meteen aan deze map gekoppeld.");
        DuelMenu216.add(object3, hashMap, 42, "WRITABLE_BOOK", "\u00a7bEigen naam of bestaande kit wijzigen", () -> {
            Season1Features.invoke(object, "closeInventory", new Object[0]);
            Season1Features.msg(object, "\u00a7bNieuwe kit: \u00a7f/duel setkit <naam> \u00a77(uitrusting eerst samenstellen).");
            Season1Features.msg(object, "\u00a7bBestaande kit overschrijven: \u00a7f/duel setkit <naam> \u00a77en volg de bevestiging.");
            Season1Features.msg(object, "\u00a77Open daarna /duel setup en koppel de kit in het kitmenu.");
        }, "\u00a77Klik voor de twee naamcommands.", "\u00a77Bestaande kits vragen om bevestiging.");
        DuelMenu216.add(object3, hashMap, 45, "ARROW", "\u00a7bTerug", () -> DuelSetup226.editor(object), new String[0]);
        if (n2 > 0) {
            DuelMenu216.add(object3, hashMap, 48, "ARROW", "\u00a7bVorige", () -> DuelSetup226.kits(object, string, n2 - 1), new String[0]);
        }
        if ((n2 + 1) * 21 < arrayList.size()) {
            DuelMenu216.add(object3, hashMap, 50, "ARROW", "\u00a7bVolgende", () -> DuelSetup226.kits(object, string, n2 + 1), new String[0]);
        }
        DuelMenu216.add(object3, hashMap, 53, "BARRIER", "\u00a7cSluiten en uitrusting samenstellen", () -> Season1Features.invoke(object, "closeInventory", new Object[0]), new String[0]);
        DuelMenu216.show(object, object3, true, hashMap);
    }

    static void times(Object object, String string) throws Throwable {
        Object object2 = DuelMenu216.base("Rondetijden");
        HashMap<Integer, DuelMenu216.Action> hashMap = new HashMap<Integer, DuelMenu216.Action>();
        int n = Duels216.integer("maps." + string + ".min", 1);
        int n2 = Duels216.integer("maps." + string + ".max", 10);
        DuelMenu216.button(object2, 4, "CLOCK", "\u00a7bTijd per ronde", "\u00a77Spelers kiezen tussen minimum en maximum.", "\u00a77Bij tijdslimiet: ronde gelijk, geen rondepunt.");
        DuelMenu216.button(object2, 20, "PAPER", "\u00a7bMinimum: \u00a7f" + n + " minuten", new String[0]);
        DuelMenu216.button(object2, 24, "PAPER", "\u00a7bMaximum: \u00a7f" + n2 + " minuten", new String[0]);
        DuelMenu216.add(object2, hashMap, 19, "RED_DYE", "\u00a7cMinimum -1", () -> DuelSetup226.time(object, string, n - 1, n2), new String[0]);
        DuelMenu216.add(object2, hashMap, 21, "LIME_DYE", "\u00a7aMinimum +1", () -> DuelSetup226.time(object, string, n + 1, n2), new String[0]);
        DuelMenu216.add(object2, hashMap, 23, "RED_DYE", "\u00a7cMaximum -1", () -> DuelSetup226.time(object, string, n, n2 - 1), new String[0]);
        DuelMenu216.add(object2, hashMap, 25, "LIME_DYE", "\u00a7aMaximum +1", () -> DuelSetup226.time(object, string, n, n2 + 1), new String[0]);
        DuelMenu216.add(object2, hashMap, 31, "CLOCK", "\u00a7bStandaard: 1 tot 10 minuten", () -> DuelSetup226.time(object, string, 1, 10), new String[0]);
        DuelMenu216.add(object2, hashMap, 45, "ARROW", "\u00a7bTerug", () -> DuelSetup226.editor(object), new String[0]);
        DuelMenu216.show(object, object2, true, hashMap);
    }

    static void time(Object object, String string, int n, int n2) throws Throwable {
        if (!DuelSetup226.writable(object)) {
            return;
        }
        if (n < 1 || n2 > 60 || n > n2) {
            Season1Features.msg(object, "\u00a7eGebruik 1-60 minuten. Minimum mag niet hoger zijn dan maximum.");
            return;
        }
        DuelStore203.editors.put(Season1Features.uuid(object), string);
        DuelStore203.command(object, new String[]{"settime", "" + n, "" + n2});
        DuelSetup226.times(object, string);
    }

    static String coords(Object object) throws Throwable {
        return object == null ? "\u00a7cNiet ingesteld" : (Season1Features.invoke(object, "getWorld", new Object[0]) == null ? "\u00a7cWereld niet geladen" : "\u00a7f" + String.valueOf(Season1Features.invoke(Season1Features.invoke(object, "getWorld", new Object[0]), "getName", new Object[0])) + " " + String.valueOf(Season1Features.invoke(object, "getBlockX", new Object[0])) + ", " + String.valueOf(Season1Features.invoke(object, "getBlockY", new Object[0])) + ", " + String.valueOf(Season1Features.invoke(object, "getBlockZ", new Object[0])));
    }

    static void details(Object object, String string) throws Throwable {
        Object object2 = DuelMenu216.base("Mapinfo");
        HashMap<Integer, DuelMenu216.Action> hashMap = new HashMap<Integer, DuelMenu216.Action>();
        int n = 19;
        for (String string2 : List.of("hoek1", "hoek2", "team1", "team2")) {
            DuelMenu216.button(object2, n++, "PAPER", "\u00a7b" + string2, DuelSetup226.coords(Duels216.get("maps." + string + "." + string2)));
        }
        DuelMenu216.button(object2, 31, "IRON_BARS", "\u00a7bDe arena heeft een 3D-grens", "\u00a77Hoek 1 en 2 bepalen X, Y en Z.", "\u00a77Spelers kunnen tijdens het duel niet naar buiten.", "\u00a77Ook enderpearls moeten binnen de arena landen.", "\u00a77Selecteer de bovenhoek ruim boven de vloer.");
        DuelMenu216.add(object2, hashMap, 45, "ARROW", "\u00a7bTerug", () -> DuelSetup226.editor(object), new String[0]);
        DuelMenu216.show(object, object2, true, hashMap);
    }

    static void help(Object object) throws Throwable {
        Object object2 = DuelMenu216.base("Duelhandleiding");
        HashMap<Integer, DuelMenu216.Action> hashMap = new HashMap<Integer, DuelMenu216.Action>();
        DuelMenu216.button(object2, 10, "GRASS_BLOCK", "\u00a7b1. Kies een map", "\u00a77/duel opent de wedstrijdinstellingen.", "\u00a77Klik op Map om beschikbare arena's te zien.", "\u00a77Alleen complete, ingeschakelde maps verschijnen.");
        DuelMenu216.button(object2, 12, "DIAMOND_CHESTPLATE", "\u00a7b2. Kies je kit", "\u00a77Een kit bevat hotbar, inventaris, armor en offhand.", "\u00a77Beide spelers krijgen dezelfde kit.", "\u00a77Je eigen uitrusting komt na afloop terug.");
        DuelMenu216.button(object2, 14, "CLOCK", "\u00a7b3. Tijd en rondes", "\u00a77Tijd geldt per ronde. Best-of is de rondelimiet.", "\u00a77Best-of 3: eerste met 2 rondezeges wint.", "\u00a77Na de rondelimiet wint de hoogste score.", "\u00a77Gelijke score aan het eind = gelijkspel.");
        DuelMenu216.button(object2, 16, "PLAYER_HEAD", "\u00a7b4. Uitnodigen", "\u00a77Kies een speler en klik Uitnodiging versturen.", "\u00a77De ander heeft 60 seconden om te accepteren.", "\u00a77/duel accept of de groene knop in /duel.");
        DuelMenu216.button(object2, 28, "DIAMOND_SWORD", "\u00a7bTijdens de wedstrijd", "\u00a77Je staat stil tijdens 3, 2, 1.", "\u00a77Bij VECHT! kun je bewegen en aanvallen.", "\u00a77Totems werken als je ze in een hand vasthoudt.", "\u00a77Een verloren ronde: 3 seconden spectator.", "\u00a77Daarna een nieuwe kit en een nieuwe countdown.");
        DuelMenu216.button(object2, 30, "SPYGLASS", "\u00a7bKijken en verlaten", "\u00a77/duel \u2192 Actieve duels bekijken.", "\u00a77Stop kijken: /duel spectate stop.", "\u00a77Opgeven: /duel leave. Tegenstander wint.", "\u00a77Uitloggen tijdens je duel telt als opgeven.");
        DuelMenu216.button(object2, 32, "FURNACE", "\u00a7bWat betekent pregenereren?", "\u00a77De server maakt de chunks vooraf gereed.", "\u00a77Dit bouwt geen arena en herstelt geen blokken.", "\u00a77Maak eerst zelf de arena in de wereld.", "\u00a77Staff: /duel setup \u2192 Map voorbereiden.");
        if (Season1Features.perm(object, "onzesmp.admin")) {
            DuelMenu216.add(object2, hashMap, 34, "COMPARATOR", "\u00a7bStaff: begeleide setup", () -> DuelSetup226.editor(object), "\u00a77Klik om maps en kits stap voor stap in te stellen.", "\u00a77/duel setup werkt altijd buiten een duel.");
        }
        DuelMenu216.add(object2, hashMap, 45, "ARROW", "\u00a7bTerug naar duels", () -> DuelMenu216.open(object), new String[0]);
        DuelMenu216.show(object, object2, false, hashMap);
    }

    static void pregen(Object object, String string) throws Throwable {
        if (!DuelSetup226.writable(object)) {
            return;
        }
        if (!DuelStore203.valid(string)) {
            Season1Features.msg(object, "\u00a7cOngeldige mapnaam.");
            return;
        }
        Object object2 = Duels216.get("maps." + string + ".hoek1");
        Object object3 = Duels216.get("maps." + string + ".hoek2");
        if (object2 == null || object3 == null || !Objects.equals(Season1Features.invoke(object2, "getWorld", new Object[0]), Season1Features.invoke(object3, "getWorld", new Object[0]))) {
            Season1Features.msg(object, "\u00a7eStel eerst twee hoeken in dezelfde wereld in.");
            return;
        }
        int n = ((Number)Season1Features.invoke(object2, "getBlockX", new Object[0])).intValue() >> 4;
        int n2 = ((Number)Season1Features.invoke(object3, "getBlockX", new Object[0])).intValue() >> 4;
        int n3 = ((Number)Season1Features.invoke(object2, "getBlockZ", new Object[0])).intValue() >> 4;
        int n4 = ((Number)Season1Features.invoke(object3, "getBlockZ", new Object[0])).intValue() >> 4;
        long l = Math.abs((long)n - (long)n2) + 1L;
        long l2 = l * (Math.abs((long)n3 - (long)n4) + 1L);
        if (l2 > 1024L) {
            Season1Features.msg(object, "\u00a7eDeze selectie is te groot: " + l2 + " chunks. Kies maximaal 1024 chunks.");
            return;
        }
        Job job = new Job(Season1Features.invoke(object2, "getWorld", new Object[0]), object, string, Math.min(n, n2), Math.min(n3, n4), (int)l, (int)l2);
        jobs.put(string, job);
        Season1Features.msg(object, "\u00a7bMap voorbereiden: \u00a7f" + l2 + " chunks. \u00a77Je kunt de voortgang in /duel setup bekijken.");
        Season1Features.schedule(2400L, () -> {
            if (jobs.remove(string, job)) {
                Season1Features.msg(object, "\u00a7eVoorbereiding duurde te lang en is gestopt. Je kunt later opnieuw starten.");
            }
        });
        DuelSetup226.step(job);
    }

    static void step(Job job) {
        if (jobs.get(job.map) != job) {
            return;
        }
        try {
            if (job.done >= job.total) {
                DuelStore203.set("maps." + job.map + ".pregenerated", true);
                DuelStore203.save();
                jobs.remove(job.map);
                Season1Features.msg(job.player, "\u00a7aMap " + job.map + " is voorbereid: " + job.total + " chunks gereed.");
                return;
            }
            CompletableFuture completableFuture = (CompletableFuture)Season1Features.invoke(job.world, "getChunkAtAsync", job.x0 + job.done % job.width, job.z0 + job.done / job.width, true);
            completableFuture.whenComplete((object, throwable) -> Season1Features.schedule(1L, () -> {
                if (jobs.get(job.map) != job) {
                    return;
                }
                if (throwable != null) {
                    jobs.remove(job.map);
                    Season1Features.msg(job.player, "\u00a7cMapvoorbereiding gestopt. Laat staff de console controleren.");
                    Season1Features.log("Duelpregen: " + String.valueOf(throwable));
                    return;
                }
                ++job.done;
                DuelSetup226.step(job);
            }));
        }
        catch (Throwable throwable2) {
            jobs.remove(job.map);
            Season1Features.msg(job.player, "\u00a7cMapvoorbereiding mislukt. Controleer de console.");
            Season1Features.log("Duelpregen: " + String.valueOf(throwable2));
        }
    }

    static final class Job {
        final Object world;
        final Object player;
        final String map;
        final int x0;
        final int z0;
        final int width;
        final int total;
        int done;

        Job(Object object, Object object2, String string, int n, int n2, int n3, int n4) {
            this.world = object;
            this.player = object2;
            this.map = string;
            this.x0 = n;
            this.z0 = n2;
            this.width = n3;
            this.total = n4;
        }
    }
}

