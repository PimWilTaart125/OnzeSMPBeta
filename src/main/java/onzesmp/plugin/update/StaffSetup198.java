/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.update;

import static onzesmp.feature.rewards.Season1Features.*;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import onzesmp.util.Reflect;

public final class StaffSetup198 {
    private static boolean started;
    private final Logger log;
    private final Path dir;
    private final Properties rules = new Properties();
    private final Properties done = new Properties();

    StaffSetup198(Logger logger, Path path) {
        this.log = logger;
        this.dir = path;
    }

    public static synchronized void install(Object object) {
        if (started) {
            return;
        }
        Logger logger = (Logger)Reflect.call(object, "getLogger", new Object[0]);
        try {
            Object object2 = Reflect.call(Reflect.type("net.luckperms.api.LuckPermsProvider"), "get", new Object[0]);
            Object object3 = Reflect.call(object2, "getGroupManager", new Object[0]);
            StaffSetup198 staffSetup198 = new StaffSetup198(logger, ((File)Reflect.call(object, "getDataFolder", new Object[0])).toPath().resolve("staff-permissions198"));
            staffSetup198.load();
            started = true;
            CompletionStage<Object> completionStage = CompletableFuture.completedFuture(null);
            for (String string : staffSetup198.groups()) {
                completionStage = ((CompletableFuture)completionStage.thenCompose(void_ -> staffSetup198.apply(object3, string))).exceptionally(throwable -> {
                    logger.log(Level.SEVERE, "Staffrechten voor " + string + " niet volledig opgeslagen; controleer backup en LuckPerms.", (Throwable)throwable);
                    return null;
                });
            }
            ((CompletableFuture)completionStage.thenCompose(void_ -> staffSetup198.staffChat(object3))).thenRun(() -> logger.info("Staffrechten-inrichting afgerond. Zie eventuele waarschuwingen voor overgeslagen groepen."));
        }
        catch (Exception exception) {
            logger.log(Level.SEVERE, "Automatische staffrechten vereisen actieve LuckPerms 5.x; inrichting niet gestart.", exception);
        }
    }

    CompletableFuture<Void> staffChat(Object object) {
        try {
            Object object2;
            Object object3;
            StaffSetup198 staffSetup198 = new StaffSetup198(this.log, this.dir.resolveSibling("staff-chat199"));
            Files.createDirectories(staffSetup198.dir, new FileAttribute[0]);
            Path path = staffSetup198.dir.resolve("applied.properties");
            if (Files.exists(path, new LinkOption[0])) {
                object3 = Files.newInputStream(path, new OpenOption[0]);
                try {
                    staffSetup198.done.load((InputStream)object3);
                }
                finally {
                    if (object3 != null) {
                        ((InputStream)object3).close();
                    }
                }
            }
            object3 = new TreeSet<String>(List.of("trail-helper", "helper", "mod", "hoofd-mod", "trail-admin", "admin", "hoofd-admin", "helper-dev", "dev", "eigenaar"));
            ((TreeSet<String>)object3).addAll(this.groups());
            java.util.Iterator object4 = ((TreeSet<?>)object3).iterator();
            while (object4.hasNext()) {
                object2 = (String)object4.next();
                staffSetup198.rules.setProperty((String)object2 + ".onzesmp.staffchat", "true");
            }
            CompletableFuture<Void> cf = CompletableFuture.completedFuture(null);
            java.util.Iterator it2 = ((TreeSet<?>)object3).iterator();
            while (it2.hasNext()) {
                String string = (String)it2.next();
                cf = ((CompletableFuture)((CompletableFuture)cf).thenCompose(void_ -> staffSetup198.apply(object, string))).exceptionally(throwable -> {
                    this.log.log(Level.SEVERE, "Staffchat voor " + string + " niet ingesteld", (Throwable)throwable);
                    return null;
                });
            }
            return cf;
        }
        catch (IOException iOException) {
            return CompletableFuture.failedFuture(iOException);
        }
    }

    void load() throws IOException {
        InputStream inputStream;
        Files.createDirectories(this.dir, new FileAttribute[0]);
        Path path = this.dir.resolve("ranks.properties");
        if (Files.exists(path, new LinkOption[0])) {
            inputStream = Files.newInputStream(path, new OpenOption[0]);
            try {
                this.rules.load(inputStream);
            }
            finally {
                if (inputStream != null) {
                    inputStream.close();
                }
            }
        }
        inputStream = StaffSetup198.class.getResourceAsStream("/staff-ranks198.properties");
        try {
            if (inputStream == null) {
                throw new IOException("Rangconfig ontbreekt");
            }
            this.rules.load(inputStream);
        }
        finally {
            if (inputStream != null) {
                inputStream.close();
            }
        }
        StaffSetup198.write(path, this.rules);
        if (Files.exists(this.dir.resolve("applied.properties"), new LinkOption[0])) {
            inputStream = Files.newInputStream(this.dir.resolve("applied.properties"), new OpenOption[0]);
            try {
                this.done.load(inputStream);
            }
            finally {
                if (inputStream != null) {
                    inputStream.close();
                }
            }
        }
    }

    Set<String> groups() {
        TreeSet<String> treeSet = new TreeSet<String>();
        for (String string : this.rules.stringPropertyNames()) {
            int n = string.indexOf(46);
            if (n < 1) {
                throw new IllegalArgumentException(string);
            }
            String string2 = string.substring(0, n);
            if (!string2.matches("[a-z0-9_-]+")) {
                throw new IllegalArgumentException(string2);
            }
            treeSet.add(string2);
        }
        return treeSet;
    }

    Map<String, Boolean> policy(String string) {
        TreeMap<String, Boolean> treeMap = new TreeMap<String, Boolean>();
        for (String string2 : this.rules.stringPropertyNames()) {
            if (!string2.startsWith(string + ".")) continue;
            String string3 = string2.substring(string.length() + 1);
            String string4 = this.rules.getProperty(string2);
            if (!string3.startsWith("onzesmp.") || !string4.equals("true") && !string4.equals("false")) {
                throw new IllegalArgumentException(string2);
            }
            treeMap.put(string3, Boolean.parseBoolean(string4));
        }
        return treeMap;
    }

    CompletableFuture<Void> apply(Object object, String string) {
        if (this.done.containsKey(string)) {
            return CompletableFuture.completedFuture(null);
        }
        return ((CompletableFuture)Reflect.call(object, "loadGroup", string)).thenCompose(optional -> {
            if (((Optional<?>)optional).isEmpty()) {
                this.log.warning("Staffgroep ontbreekt, niet aangemaakt: " + string);
                return CompletableFuture.completedFuture(null);
            }
            Object t = ((Optional<?>)optional).get();
            Object object4 = Reflect.call(t, "data", new Object[0]);
            Map<String, Boolean> map = this.policy(string);
            ArrayList arrayList = new ArrayList((Collection)Reflect.call(object4, "toCollection", new Object[0]));
            Properties properties = new Properties();
            ArrayList<String> arrayList2 = new ArrayList<String>();
            for (String object32 : map.keySet()) {
                properties.setProperty(object32, "ABSENT");
            }
            for (Object string2 : arrayList) {
                String string3 = Reflect.call(string2, "getKey", new Object[0]).toString();
                if (!map.containsKey(string3)) continue;
                if (!((Boolean)Reflect.call(Reflect.call(string2, "getContexts", new Object[0]), "isEmpty", new Object[0])).booleanValue() || ((Boolean)Reflect.call(string2, "hasExpiry", new Object[0])).booleanValue()) {
                    throw new IllegalStateException("Groep " + string + " heeft contextuele/tijdelijke staffrechten; geen wijzigingen toegepast.");
                }
                properties.setProperty(string3, Reflect.call(string2, "getValue", new Object[0]).toString());
                arrayList2.add((String)string2);
            }
            Path path = this.dir.resolve(string + "-before.properties");
            try {
                if (!Files.exists(path, new LinkOption[0])) {
                    StaffSetup198.write(path, properties);
                }
            }
            catch (IOException iOException) {
                throw new UncheckedIOException(iOException);
            }
            ArrayList<Object> arrayList3 = new ArrayList<Object>();
            for (Map.Entry entry : map.entrySet()) {
                Object object2 = Reflect.call(Reflect.type("net.luckperms.api.node.Node"), "builder", entry.getKey());
                Reflect.call(object2, "value", entry.getValue());
                arrayList3.add(Reflect.call(object2, "build", new Object[0]));
            }
            for (Object e : arrayList2) {
                Reflect.call(object4, "remove", e);
            }
            for (Object e : arrayList3) {
                Reflect.call(object4, "add", e);
            }
            return ((CompletableFuture)Reflect.call(object, "saveGroup", t)).thenRun(() -> {
                this.done.setProperty(string, "true");
                try {
                    StaffSetup198.write(this.dir.resolve("applied.properties"), this.done);
                }
                catch (IOException iOException) {
                    this.done.remove(string);
                    throw new UncheckedIOException(iOException);
                }
                this.log.info("LuckPerms staffrechten ingesteld: " + string);
            });
        });
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void write(Path path, Properties properties) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        properties.store(byteArrayOutputStream, "OnzeSMP staff permission migration");
        Path path2 = Files.createTempFile(path.getParent(), "staff-", ".tmp", new FileAttribute[0]);
        try {
            Files.write(path2, byteArrayOutputStream.toByteArray(), new OpenOption[0]);
            try (FileChannel fileChannel = FileChannel.open(path2, StandardOpenOption.WRITE);){
                fileChannel.force(true);
            }
            Files.move(path2, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        }
        finally {
            Files.deleteIfExists(path2);
        }
    }
}

