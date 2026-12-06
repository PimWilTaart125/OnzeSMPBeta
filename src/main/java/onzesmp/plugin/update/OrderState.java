/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.update;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;

final class OrderState {
    static final int MAX_ORDERS = 1000;
    static final int MAX_PLAYER_ORDERS = 20;
    static final int MAX_AMOUNT = 4096;
    static final long MAX_PRICE = 100000000L;
    long next = 1L;
    final Map<Long, Order> orders = new LinkedHashMap<Long, Order>();
    final Map<UUID, Long> wallets = new HashMap<UUID, Long>();

    OrderState() {
    }

    OrderState copy() {
        OrderState orderState = new OrderState();
        orderState.next = this.next;
        orderState.orders.putAll(this.orders);
        orderState.wallets.putAll(this.wallets);
        return orderState;
    }

    long balance(UUID uUID) {
        return this.wallets.getOrDefault(uUID, 0L);
    }

    void credit(UUID uUID, long l) {
        if (l < 0L) {
            throw new IllegalArgumentException("Negatief bedrag");
        }
        this.wallets.put(uUID, Math.addExact(this.balance(uUID), l));
    }

    long create(UUID uUID, String string, String string2, int n, long l) {
        if (n < 1 || n > 4096 || l < 1L || l > 100000000L) {
            throw new IllegalArgumentException("Aantal 1-4096; prijs \u20ac0,01-\u20ac1.000.000 per item.");
        }
        if (this.orders.size() >= 1000 || this.orders.values().stream().filter(order -> order.owner.equals(uUID)).count() >= 20L) {
            throw new IllegalArgumentException("Maximum aantal bestellingen bereikt.");
        }
        long l2 = this.next++;
        this.orders.put(l2, new Order(l2, uUID, string, string2, n, 0, l));
        return l2;
    }

    void deliver(long l, UUID uUID, int n) {
        Order order = this.require(l);
        if (order.owner.equals(uUID)) {
            throw new IllegalArgumentException("Je kunt niet aan jezelf leveren.");
        }
        if (n < 1 || n > order.remaining) {
            throw new IllegalArgumentException("Ongeldig aantal; nog nodig: " + order.remaining);
        }
        this.orders.put(l, order.amounts(order.remaining - n, Math.addExact(order.stored, n)));
        this.credit(uUID, Math.multiplyExact(order.cents, n));
    }

    Order require(long l) {
        Order order = this.orders.get(l);
        if (order == null) {
            throw new IllegalArgumentException("Bestelling bestaat niet.");
        }
        return order;
    }

    void cancel(long l, UUID uUID) {
        Order order = this.require(l);
        if (!order.owner.equals(uUID)) {
            throw new IllegalArgumentException("Dit is niet jouw bestelling.");
        }
        this.credit(uUID, Math.multiplyExact(order.cents, order.remaining));
        if (order.stored == 0) {
            this.orders.remove(l);
        } else {
            this.orders.put(l, order.amounts(0, order.stored));
        }
    }

    void collect(long l, UUID uUID, int n) {
        Order order = this.require(l);
        if (!order.owner.equals(uUID)) {
            throw new IllegalArgumentException("Dit is niet jouw bestelling.");
        }
        if (n < 1 || n > order.stored) {
            throw new IllegalArgumentException("Geen items beschikbaar.");
        }
        if (order.remaining == 0 && order.stored == n) {
            this.orders.remove(l);
        } else {
            this.orders.put(l, order.amounts(order.remaining, order.stored - n));
        }
    }

    byte[] bytes() throws IOException {
        Properties properties = new Properties();
        properties.setProperty("format", "1");
        properties.setProperty("next", Long.toString(this.next));
        for (Order object : this.orders.values()) {
            properties.setProperty("order." + object.id, String.valueOf(object.owner) + "|" + object.name + "|" + object.material + "|" + object.remaining + "|" + object.stored + "|" + object.cents);
        }
        for (Map.Entry entry : this.wallets.entrySet()) {
            if ((Long)entry.getValue() == 0L) continue;
            properties.setProperty("wallet." + String.valueOf(entry.getKey()), Long.toString((Long)entry.getValue()));
        }
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        properties.store(byteArrayOutputStream, "OnzeSMP Orders");
        return byteArrayOutputStream.toByteArray();
    }

    static OrderState parse(byte[] byArray) throws IOException {
        Properties properties = new Properties();
        properties.load(new ByteArrayInputStream(byArray));
        OrderState orderState = new OrderState();
        if (!"1".equals(properties.getProperty("format"))) {
            throw new IOException("Onbekend Orders-formaat");
        }
        try {
            orderState.next = Long.parseLong(properties.getProperty("next"));
            for (String string : properties.stringPropertyNames()) {
                long l;
                if (string.startsWith("order.")) {
                    l = Long.parseLong(string.substring(6));
                    String[] stringArray = properties.getProperty(string).split("\\|", -1);
                    if (stringArray.length != 6) {
                        throw new IllegalArgumentException();
                    }
                    Order order = new Order(l, UUID.fromString(stringArray[0]), stringArray[1], stringArray[2], Integer.parseInt(stringArray[3]), Integer.parseInt(stringArray[4]), Long.parseLong(stringArray[5]));
                    if (l < 1L || l >= orderState.next || !order.material.matches("[A-Z0-9_]+") || !order.name.matches("[A-Za-z0-9_.-]{1,64}") || order.remaining < 0 || order.stored < 0 || (long)order.remaining + (long)order.stored > 4096L || order.cents < 1L || order.cents > 100000000L) {
                        throw new IllegalArgumentException();
                    }
                    orderState.orders.put(l, order);
                    continue;
                }
                if (!string.startsWith("wallet.")) continue;
                l = Long.parseLong(properties.getProperty(string));
                if (l < 0L) {
                    throw new IllegalArgumentException();
                }
                orderState.wallets.put(UUID.fromString(string.substring(7)), l);
            }
            if (orderState.next < 1L || orderState.orders.size() > 1000) {
                throw new IllegalArgumentException();
            }
        }
        catch (RuntimeException runtimeException) {
            throw new IOException("Orders-opslag is ongeldig; niet automatisch overschreven.", runtimeException);
        }
        return orderState;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void write(Path path, byte[] byArray) throws IOException {
        Files.createDirectories(path.getParent(), new FileAttribute[0]);
        Path path2 = Files.createTempFile(path.getParent(), "orders-", ".tmp", new FileAttribute[0]);
        try {
            try (FileChannel fileChannel = FileChannel.open(path2, StandardOpenOption.WRITE);){
                ByteBuffer byteBuffer = ByteBuffer.wrap(byArray);
                while (byteBuffer.hasRemaining()) {
                    fileChannel.write(byteBuffer);
                }
                fileChannel.force(true);
            }
            Files.move(path2, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            OrderState.syncDirectory(path.getParent());
        }
        finally {
            Files.deleteIfExists(path2);
        }
    }

    static void syncDirectory(Path path) throws IOException {
        if (System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win")) {
            return;
        }
        try (FileChannel fileChannel = FileChannel.open(path, StandardOpenOption.READ);){
            fileChannel.force(true);
        }
    }

    record Order(long id, UUID owner, String name, String material, int remaining, int stored, long cents) {
        Order amounts(int n, int n2) {
            return new Order(this.id, this.owner, this.name, this.material, n, n2, this.cents);
        }
    }
}

