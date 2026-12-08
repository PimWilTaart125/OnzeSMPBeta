/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.util.Locale;

public final class ResourcePackBadges157 {
    private ResourcePackBadges157() {
    }

    public static String render(Object object, String string) {
        if (object == null) {
            return string;
        }
        try {
            Object object2 = object.getClass().getMethod("id", new Class[0]).invoke(object, new Object[0]);
            String string2 = String.valueOf(object2);
            String string3 = ResourcePackBadges157.glyph(string2);
            if (string3 == null) {
                return string;
            }
            return "\u00a7r\u00a7f" + string3 + "\u00a7r\u00a7f " + string;
        }
        catch (Throwable throwable) {
            return string;
        }
    }

    public static String glyphOriginal232(String string) {
        if (string == null) {
            return null;
        }
        return switch (string.toLowerCase(Locale.ROOT)) {
            case "owner" -> "\ue100";
            case "developer" -> "\ue101";
            case "hoofd_admin" -> "\ue102";
            case "admin" -> "\ue103";
            case "trial_admin" -> "\ue104";
            case "hoofd_mod" -> "\ue105";
            case "mod" -> "\ue106";
            case "helper" -> "\ue107";
            case "trial_helper" -> "\ue108";
            case "creator" -> "\ue109";
            case "newbie" -> "\ue10a";
            case "survivor" -> "\ue10b";
            case "regular" -> "\ue10c";
            case "veteran" -> "\ue10d";
            case "nolifer" -> "\ue10e";
            case "og" -> "\ue10f";
            case "killer" -> "\ue110";
            case "slayer" -> "\ue111";
            case "reaper" -> "\ue112";
            case "mobhunter" -> "\ue113";
            case "monsterslayer" -> "\ue114";
            case "raider" -> "\ue115";
            case "raidboss" -> "\ue116";
            case "fisher" -> "\ue117";
            case "masterfisher" -> "\ue118";
            case "breeder" -> "\ue119";
            case "rancher" -> "\ue11a";
            case "jumper" -> "\ue11b";
            case "parkour" -> "\ue11c";
            case "walker" -> "\ue11d";
            case "explorer" -> "\ue11e";
            case "runner" -> "\ue11f";
            case "speedster" -> "\ue120";
            case "swimmer" -> "\ue121";
            case "trader" -> "\ue122";
            case "merchant" -> "\ue123";
            case "rich" -> "\ue124";
            case "wealthy" -> "\ue125";
            case "millionaire" -> "\ue126";
            case "gemcollector" -> "\ue127";
            case "gemhoarder" -> "\ue128";
            case "landowner" -> "\ue129";
            case "landlord" -> "\ue12a";
            case "tycoon" -> "\ue12b";
            case "chatter" -> "\ue12c";
            case "social" -> "\ue12d";
            case "apprentice" -> "\ue12e";
            case "settler" -> "\ue12f";
            case "resident" -> "\ue130";
            case "dedicated" -> "\ue131";
            case "addicted" -> "\ue132";
            case "ancient" -> "\ue133";
            case "immortal" -> "\ue134";
            case "timeless" -> "\ue135";
            case "duelist" -> "\ue136";
            case "fighter" -> "\ue137";
            case "gladiator" -> "\ue138";
            case "warlord" -> "\ue139";
            case "champion" -> "\ue13a";
            case "conqueror" -> "\ue13b";
            case "pestcontrol" -> "\ue13c";
            case "beastslayer" -> "\ue13d";
            case "exterminator" -> "\ue13e";
            case "doomslayer" -> "\ue13f";
            case "apocalypse" -> "\ue140";
            case "extinction" -> "\ue141";
            case "defender" -> "\ue142";
            case "raidhunter" -> "\ue143";
            case "hero" -> "\ue144";
            case "villagelegend" -> "\ue145";
            case "pillagerbane" -> "\ue146";
            case "angler" -> "\ue147";
            case "trawler" -> "\ue148";
            case "deepsea" -> "\ue149";
            case "seaking" -> "\ue14a";
            case "poseidon" -> "\ue14b";
            case "animallover" -> "\ue14c";
            case "caretaker" -> "\ue14d";
            case "zookeeper" -> "\ue14e";
            case "noah" -> "\ue14f";
            case "arkkeeper" -> "\ue150";
            case "bunny" -> "\ue151";
            case "acrobat" -> "\ue152";
            case "kangaroo" -> "\ue153";
            case "skyhopper" -> "\ue154";
            case "gravitydenier" -> "\ue155";
            case "wanderer" -> "\ue156";
            case "traveler" -> "\ue157";
            case "adventurer" -> "\ue158";
            case "nomad" -> "\ue159";
            case "globetrotter" -> "\ue15a";
            case "roadlegend" -> "\ue15b";
            case "jogger" -> "\ue15c";
            case "sprinter" -> "\ue15d";
            case "marathoner" -> "\ue15e";
            case "sonic" -> "\ue15f";
            case "lightning" -> "\ue160";
            case "paddler" -> "\ue161";
            case "diver" -> "\ue162";
            case "dolphin" -> "\ue163";
            case "aquanaut" -> "\ue164";
            case "oceanmaster" -> "\ue165";
            case "customer" -> "\ue166";
            case "businessman" -> "\ue167";
            case "entrepreneur" -> "\ue168";
            case "marketking" -> "\ue169";
            case "magnate" -> "\ue16a";
            case "funded" -> "\ue16b";
            case "comfortable" -> "\ue16c";
            case "baller" -> "\ue16d";
            case "mogul" -> "\ue16e";
            case "multimillionaire" -> "\ue16f";
            case "cashking" -> "\ue170";
            case "billionaire" -> "\ue171";
            case "spark" -> "\ue172";
            case "gemrich" -> "\ue173";
            case "jeweler" -> "\ue174";
            case "gemlord" -> "\ue175";
            case "crystalking" -> "\ue176";
            case "baron" -> "\ue177";
            case "empire" -> "\ue178";
            case "kingdom" -> "\ue179";
            case "worldowner" -> "\ue17a";
            case "hello" -> "\ue17b";
            case "talkative" -> "\ue17c";
            case "broadcaster" -> "\ue17d";
            case "fresh_spawn" -> "\ue17e";
            case "first_steps" -> "\ue17f";
            case "warming_up" -> "\ue180";
            case "getting_started" -> "\ue181";
            case "mob_poke" -> "\ue182";
            case "creature_hunter" -> "\ue183";
            case "bouncy" -> "\ue184";
            case "hop_hop" -> "\ue185";
            case "short_walk" -> "\ue186";
            case "quick_feet" -> "\ue187";
            case "splash" -> "\ue188";
            case "hooked" -> "\ue189";
            case "ranch_hand" -> "\ue18a";
            case "pocket_change" -> "\ue18b";
            case "saver" -> "\ue18c";
            case "gem_rookie" -> "\ue18d";
            case "homesteader" -> "\ue18e";
            case "hello_there" -> "\ue18f";
            case "chatterbox" -> "\ue190";
            default -> null;
        };
    }

    public static String glyph(String string) {
        // Geen custom resource pack meer: tags gebruiken Unicode-iconen via LuckPerms suffix.
        return null;
    }
}

