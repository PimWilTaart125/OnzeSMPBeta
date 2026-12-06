/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.configuration.InvalidConfigurationException
 *  org.bukkit.configuration.file.YamlConfiguration
 *  org.bukkit.plugin.java.JavaPlugin
 */
package onzesmp.plugin.utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public final class DataFile {
    private final File file;
    private final File backupFile;
    private final Logger logger;
    private YamlConfiguration config;

    public DataFile(JavaPlugin javaPlugin, String string) {
        this.logger = javaPlugin.getLogger();
        File file = javaPlugin.getDataFolder();
        if (!file.exists() && !file.mkdirs()) {
            this.logger.warning("Kon de pluginmap niet aanmaken.");
        }
        this.file = new File(file, string);
        this.backupFile = new File(file, string + ".bak");
        this.config = this.loadSafely(false);
        if (!this.file.exists()) {
            this.save();
        } else if (this.hasData(this.config) && !this.backupFile.exists()) {
            this.updateBackup();
        }
    }

    public YamlConfiguration get() {
        return this.config;
    }

    public void reload() {
        this.config = this.loadSafely(true);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void save() {
        Path path = null;
        try {
            Path path2 = this.file.toPath().toAbsolutePath().getParent();
            Files.createDirectories(path2, new FileAttribute[0]);
            path = Files.createTempFile(path2, this.file.getName() + "-", ".tmp", new FileAttribute[0]);
            this.config.save(path.toFile());
            this.readYaml(path.toFile());
            DataFile.replaceAtomically(path, this.file.toPath());
            path = null;
            this.updateBackup();
            if (path == null) return;
        }
        catch (IOException | InvalidConfigurationException throwable) {
            try {
                throw new IllegalStateException("Kon databestand niet veilig opslaan: " + this.file.getName(), throwable);
            }
            catch (Throwable throwable2) {
                if (path == null) throw throwable2;
                try {
                    Files.deleteIfExists(path);
                    throw throwable2;
                }
                catch (IOException iOException) {
                    this.logger.log(Level.FINE, "Tijdelijk databestand opruimen", iOException);
                }
                throw throwable2;
            }
        }
        try {
            Files.deleteIfExists(path);
            return;
        }
        catch (IOException iOException) {
            this.logger.log(Level.FINE, "Tijdelijk databestand opruimen", iOException);
            return;
        }
    }

    private YamlConfiguration loadSafely(boolean bl) {
        YamlConfiguration yamlConfiguration = new YamlConfiguration();
        Throwable throwable = null;
        if (this.file.exists()) {
            try {
                yamlConfiguration = this.readYaml(this.file);
            }
            catch (IOException | InvalidConfigurationException throwable2) {
                throwable = throwable2;
            }
        }
        if (throwable == null && this.hasData(yamlConfiguration)) {
            return yamlConfiguration;
        }
        YamlConfiguration yamlConfiguration2 = this.readBackup();
        if (this.hasData(yamlConfiguration2)) {
            this.logger.warning("Databestand " + this.file.getName() + (throwable == null ? " is leeg; " : " kon niet worden gelezen; ") + "de laatste geldige back-up wordt teruggezet.");
            this.restoreBackup();
            return yamlConfiguration2;
        }
        if (throwable != null) {
            if (bl && this.hasData(this.config)) {
                this.logger.log(Level.WARNING, "Ongeldige " + this.file.getName() + "; de huidige gegevens blijven in geheugen staan.", throwable);
                return this.config;
            }
            this.preserveUnreadableFile();
            this.logger.log(Level.SEVERE, "Databestand " + this.file.getName() + " is ongeldig en er is geen geldige back-up. Het originele bestand blijft bewaard; de plugin start met lege gegevens voor dit bestand.", throwable);
            return yamlConfiguration;
        }
        if (bl && this.hasData(this.config)) {
            this.logger.warning("Databestand " + this.file.getName() + " bevat geen gegevens; de huidige gegevens blijven in geheugen staan.");
            return this.config;
        }
        return yamlConfiguration;
    }

    private void preserveUnreadableFile() {
        if (!this.file.isFile()) {
            return;
        }
        File file = new File(this.file.getParentFile(), this.file.getName() + ".corrupt");
        if (file.exists()) {
            file = new File(this.file.getParentFile(), this.file.getName() + ".corrupt-" + System.currentTimeMillis());
        }
        try {
            Files.copy(this.file.toPath(), file.toPath(), new CopyOption[0]);
            this.logger.severe("Beschadigd bestand apart bewaard als " + file.getName() + ".");
        }
        catch (IOException iOException) {
            this.logger.log(Level.SEVERE, "Kon " + this.file.getName() + " niet apart bewaren; het originele bestand blijft staan.", iOException);
        }
    }

    private YamlConfiguration readBackup() {
        if (!this.backupFile.isFile()) {
            return null;
        }
        try {
            return this.readYaml(this.backupFile);
        }
        catch (IOException | InvalidConfigurationException throwable) {
            this.logger.log(Level.WARNING, "Back-up " + this.backupFile.getName() + " kon niet worden gelezen.", throwable);
            return null;
        }
    }

    private YamlConfiguration readYaml(File file) throws IOException, InvalidConfigurationException {
        YamlConfiguration yamlConfiguration = new YamlConfiguration();
        yamlConfiguration.load(file);
        return yamlConfiguration;
    }

    private boolean hasData(YamlConfiguration yamlConfiguration) {
        if (yamlConfiguration == null) {
            return false;
        }
        if ("economy.yml".equalsIgnoreCase(this.file.getName())) {
            ConfigurationSection configurationSection = yamlConfiguration.getConfigurationSection("accounts");
            return configurationSection != null && !configurationSection.getKeys(false).isEmpty();
        }
        return !yamlConfiguration.getKeys(false).isEmpty();
    }

    private void updateBackup() {
        if (!this.file.isFile() || !this.hasData(this.config)) {
            return;
        }
        try {
            DataFile.copyAtomically(this.file.toPath(), this.backupFile.toPath());
        }
        catch (IOException iOException) {
            this.logger.log(Level.WARNING, "Back-up van " + this.file.getName() + " kon niet worden bijgewerkt.", iOException);
        }
    }

    private void restoreBackup() {
        if (!this.backupFile.isFile()) {
            return;
        }
        try {
            DataFile.copyAtomically(this.backupFile.toPath(), this.file.toPath());
        }
        catch (IOException iOException) {
            this.logger.log(Level.WARNING, "Back-up van " + this.file.getName() + " kon niet naar het databestand worden teruggezet.", iOException);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void copyAtomically(Path path, Path path2) throws IOException {
        Path path3 = path2.toAbsolutePath().getParent();
        Files.createDirectories(path3, new FileAttribute[0]);
        Path path4 = Files.createTempFile(path3, path2.getFileName().toString() + "-", ".tmp", new FileAttribute[0]);
        try {
            Files.copy(path, path4, StandardCopyOption.REPLACE_EXISTING);
            DataFile.replaceAtomically(path4, path2);
            path4 = null;
        }
        finally {
            if (path4 != null) {
                Files.deleteIfExists(path4);
            }
        }
    }

    private static void replaceAtomically(Path path, Path path2) throws IOException {
        try {
            Files.move(path, path2, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        }
        catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException) {
            Files.move(path, path2, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}

