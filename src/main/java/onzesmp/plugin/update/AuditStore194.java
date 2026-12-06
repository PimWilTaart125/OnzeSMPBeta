/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.update;

import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.nio.channels.FileChannel;
import java.nio.channels.spi.AbstractInterruptibleChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

final class AuditStore194 {
    final Path root;
    final Properties names = new Properties();
    int peak;

    AuditStore194(Path path) throws IOException {
        Object object;
        this.root = path;
        Files.createDirectories(path, new FileAttribute[0]);
        Path path2 = path.resolve("players.properties");
        if (Files.exists(path2, new LinkOption[0])) {
            object = Files.newInputStream(path2, new OpenOption[0]);
            try {
                this.names.load((InputStream)object);
            }
            finally {
                if (object != null) {
                    ((InputStream)object).close();
                }
            }
        }
        if (Files.exists((Path)(object = path.resolve("record.properties")), new LinkOption[0])) {
            Properties properties = new Properties();
            try (InputStream inputStream = Files.newInputStream((Path)object, new OpenOption[0]);){
                properties.load(inputStream);
            }
            try {
                this.peak = Integer.parseInt(properties.getProperty("peak"));
                if (this.peak < 0) {
                    throw new NumberFormatException();
                }
            }
            catch (NumberFormatException numberFormatException) {
                throw new IOException("Spelersrecord ongeldig; bestand behouden", numberFormatException);
            }
        }
    }

    static String clean(String string) {
        return String.valueOf(string).replaceAll("\u00a7.", "").replaceAll("[\\p{Cntrl}\\u202A-\\u202E\\u2066-\\u2069]", " ");
    }

    static String command(String string) {
        Set<String> set;
        String string2 = AuditStore194.clean(string).trim();
        String[] stringArray = string2.split("\\s+", 2);
        String string3 = stringArray[0];
        String string4 = string3.toLowerCase(Locale.ROOT).replaceFirst("^/", "");
        int n = string4.lastIndexOf(58);
        if (n >= 0) {
            string4 = string4.substring(n + 1);
        }
        String string5 = (set = Set.of("gamemode", "gm", "gms", "gmc", "gma", "gmsp", "tp", "tpa", "tpahere", "tpaccept", "tpdeny", "spawn", "home", "sethome", "delhome", "warp", "warps", "setwarp", "give", "clear", "clearinv", "fly", "god", "heal", "feed", "kick", "ban", "tempban", "mute", "unmute", "warn", "jail", "unjail", "pvp", "team", "shop", "gemsshop", "sell", "orders", "kit", "sit", "welcome", "welkom", "stafflogs", "playerrecord")).contains(string4) ? string2 : string3 + (stringArray.length > 1 ? " [argumenten afgeschermd]" : "");
        return string5.length() > 400 ? string5.substring(0, 400) + "\u2026" : string5;
    }

    void append(UUID uUID, String string, String string2, String string3) throws IOException {
        String string4 = uUID.toString();
        String string5 = AuditStore194.clean(string);
        if (!string5.equals(this.names.getProperty(string4))) {
            this.names.setProperty(string4, string5);
            AuditStore194.save(this.root.resolve("players.properties"), this.names);
        }
        Path path = this.root.resolve(string4);
        Files.createDirectories(path, new FileAttribute[0]);
        Object object = String.valueOf(Instant.now()) + " | " + AuditStore194.clean(string2) + " | " + AuditStore194.clean(string3);
        if (((String)object).length() > 700) {
            object = ((String)object).substring(0, 700);
        }
        Files.writeString(path.resolve(String.valueOf(LocalDate.now(ZoneOffset.UTC)) + ".log"), (CharSequence)((String)object + "\n"), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    UUID resolve(String string) {
        try {
            UUID uUID = UUID.fromString(string);
            return this.names.containsKey(uUID.toString()) ? uUID : null;
        }
        catch (IllegalArgumentException illegalArgumentException) {
            List<String> list = this.names.stringPropertyNames().stream().filter(string2 -> this.names.getProperty((String)string2).equalsIgnoreCase(string)).toList();
            if (list.size() > 1) {
                throw new IllegalArgumentException("Meerdere UUID's met deze naam; gebruik de UUID.");
            }
            return list.isEmpty() ? null : UUID.fromString(list.get(0));
        }
    }

    List<String> page(UUID uUID, int n) throws IOException {
        List<Path> list;
        if (n < 1 || n > 1000) {
            throw new IllegalArgumentException("Pagina moet tussen 1 en 1000 liggen.");
        }
        Path path2 = this.root.resolve(uUID.toString());
        if (!Files.isDirectory(path2, new LinkOption[0])) {
            return List.of();
        }
        try (Stream<Path> stream = Files.list(path2);){
            list = stream.filter(path -> path.getFileName().toString().matches("[0-9]{4}-[0-9]{2}-[0-9]{2}\\.log")).sorted(Comparator.reverseOrder()).toList();
        }
        int n2 = (n - 1) * 8;
        ArrayList<String> arrayList = new ArrayList<String>();
        for (Path path3 : list) {
            try (RandomAccessFile randomAccessFile = new RandomAccessFile(path3.toFile(), "r");){
                Object object;
                long l = randomAccessFile.length() - 1L;
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                while (l >= 0L) {
                    randomAccessFile.seek(l--);
                    int n3 = randomAccessFile.read();
                    if (n3 == 10) {
                        if (byteArrayOutputStream.size() <= 0) continue;
                        object = AuditStore194.decode(byteArrayOutputStream);
                        if (n2 > 0) {
                            --n2;
                        } else {
                            arrayList.add((String)object);
                        }
                        if (arrayList.size() != 8) continue;
                        ArrayList<String> arrayList2 = arrayList;
                        return arrayList2;
                    }
                    if (byteArrayOutputStream.size() > 16384) {
                        throw new IOException("Onverwacht lange logregel");
                    }
                    byteArrayOutputStream.write(n3);
                }
                if (byteArrayOutputStream.size() <= 0) continue;
                String string = AuditStore194.decode(byteArrayOutputStream);
                if (n2 > 0) {
                    --n2;
                } else {
                    arrayList.add(string);
                }
                if (arrayList.size() != 8) continue;
                return arrayList;
            }
        }
        return arrayList;
    }

    private static String decode(ByteArrayOutputStream byteArrayOutputStream) {
        byte[] byArray = byteArrayOutputStream.toByteArray();
        byteArrayOutputStream.reset();
        int n = 0;
        for (int i = byArray.length - 1; n < i; ++n, --i) {
            byte by = byArray[n];
            byArray[n] = byArray[i];
            byArray[i] = by;
        }
        return new String(byArray, StandardCharsets.UTF_8);
    }

    boolean record(int n) throws IOException {
        if (n <= this.peak) {
            return false;
        }
        Properties properties = new Properties();
        properties.setProperty("peak", Integer.toString(n));
        properties.setProperty("reached-at", Instant.now().toString());
        AuditStore194.save(this.root.resolve("record.properties"), properties);
        this.peak = n;
        return true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void save(Path path, Properties properties) throws IOException {
        Path path2 = Files.createTempFile(path.getParent(), "audit-", ".tmp", new FileAttribute[0]);
        try {
            try (Closeable closeable2 = Files.newOutputStream(path2, new OpenOption[0]);){
                properties.store((OutputStream)closeable2, "OnzeSMP stafflogs / player record");
            }
            Closeable closeable = FileChannel.open(path2, StandardOpenOption.WRITE);
            try {
                ((FileChannel)closeable).force(true);
            }
            finally {
                if (closeable != null) {
                    ((AbstractInterruptibleChannel)closeable).close();
                }
            }
            Files.move(path2, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        }
        finally {
            Files.deleteIfExists(path2);
        }
    }
}

