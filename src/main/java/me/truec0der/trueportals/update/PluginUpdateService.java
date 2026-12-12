package me.truec0der.trueportals.update;

import lombok.RequiredArgsConstructor;
import me.truec0der.trueportals.config.LangConfig;
import me.truec0der.trueportals.config.ReloadService;
import me.truec0der.trueportals.util.MessageUtil;
import org.bukkit.plugin.InvalidDescriptionException;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginDescriptionFile;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.IOException;
import java.lang.module.ModuleDescriptor.Version;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.Map;
import java.util.jar.JarFile;
import java.util.logging.Level;

@RequiredArgsConstructor
public final class PluginUpdateService {
    private static final URI RELEASES = URI.create("https://truec0der.github.io/plugin/truePortals.json");

    private final Plugin plugin;
    private final ReloadService settings;

    public void check(Path pluginFile, boolean autoUpdate) {
        String current = plugin.getDescription().getVersion();
        String name = plugin.getName();
        Path updateDirectory = plugin.getServer().getUpdateFolderFile().toPath();
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .followRedirects(HttpClient.Redirect.NORMAL)
                    .build();
            PluginVersion latest;
            try {
                latest = latestVersion(client);
                if (Version.parse(latest.version()).compareTo(Version.parse(current)) <= 0) return;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (IOException | ParseException | RuntimeException e) {
                plugin.getLogger().log(Level.WARNING, "Cannot check for updates", e);
                onServer(() -> send(settings.current().lang().getUpdateNotifyFailed()));
                return;
            }

            onServer(() -> notifyUpdate(latest, current));
            if (!autoUpdate) return;

            try {
                stageUpdate(client, latest, name, pluginFile, updateDirectory);
                onServer(() -> send(settings.current().lang().getUpdateAction()));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (IOException | InvalidDescriptionException | RuntimeException e) {
                plugin.getLogger().log(Level.WARNING, "Cannot stage plugin update", e);
                onServer(() -> send(settings.current().lang().getUpdateActionFailed()));
            }
        });
    }

    private PluginVersion latestVersion(HttpClient client) throws IOException, InterruptedException, ParseException {
        var request = HttpRequest.newBuilder(RELEASES).timeout(Duration.ofSeconds(15)).build();
        var response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) throw new IOException("Release metadata HTTP " + response.statusCode());
        var versions = (JSONArray) new JSONParser().parse(response.body());
        if (versions.isEmpty()) throw new IOException("Empty release list");
        return PluginVersion.fromJson((JSONObject) versions.get(versions.size() - 1));
    }

    private void stageUpdate(HttpClient client, PluginVersion latest, String name, Path pluginFile, Path directory)
            throws IOException, InterruptedException, InvalidDescriptionException {
        Files.createDirectories(directory);
        if (Files.isSameFile(directory, pluginFile.toAbsolutePath().getParent())) {
            throw new IOException("A separate plugin update folder is required");
        }
        Path temporary = Files.createTempFile(directory, "truePortals-", ".tmp");
        try {
            var request = HttpRequest.newBuilder(latest.url()).timeout(Duration.ofMinutes(1)).build();
            var response = client.send(request, HttpResponse.BodyHandlers.ofFile(temporary));
            if (response.statusCode() != 200) throw new IOException("Plugin download HTTP " + response.statusCode());
            verifyJar(temporary, name, latest.version());
            Path target = directory.resolve(pluginFile.getFileName());
            try {
                Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private void verifyJar(Path path, String name, String version) throws IOException, InvalidDescriptionException {
        try (JarFile jar = new JarFile(path.toFile())) {
            var entry = jar.getJarEntry("plugin.yml");
            if (entry == null) throw new IOException("Missing plugin.yml");
            try (var stream = jar.getInputStream(entry)) {
                var description = new PluginDescriptionFile(stream);
                if (!name.equals(description.getName()) || !version.equals(description.getVersion())
                        || jar.getJarEntry(description.getMain().replace('.', '/') + ".class") == null) {
                    throw new IOException("Expected " + name + " " + version + " in downloaded JAR");
                }
            }
        }
    }

    private void onServer(Runnable action) {
        if (plugin.isEnabled()) plugin.getServer().getScheduler().runTask(plugin, action);
    }

    private void notifyUpdate(PluginVersion latest, String current) {
        LangConfig lang = settings.current().lang();
        Map<String, String> placeholders = Map.of(
                "current_version", current, "new_version", latest.version(), "url", latest.url().toString());
        for (String line : lang.getUpdateNotify().split("\n")) {
            if (line.contains("%version_info%")) {
                for (String info : latest.info()) {
                    send(lang.getUpdateVersionInfoLine().replace("%version_info_line%", info));
                }
            } else {
                plugin.getServer().getConsoleSender().sendMessage(MessageUtil.create(line, placeholders));
            }
        }
    }

    private void send(String message) {
        plugin.getServer().getConsoleSender().sendMessage(MessageUtil.create(message));
    }
}
