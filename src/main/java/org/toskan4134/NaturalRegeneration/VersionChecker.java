package org.toskan4134.NaturalRegeneration;

import com.hypixel.hytale.logger.HytaleLogger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Checks GitHub and CurseForge for a newer plugin version.
 */
public class VersionChecker {

    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    private static final String GITHUB_API_URL = "https://api.github.com/repos/Toskan4134/NaturalRegeneration-Hytale/releases/latest";
    // CFWidget is a public CurseForge mirror that needs no API key
    private static final String CURSEFORGE_API_URL = "https://api.cfwidget.com/1432385";
    private static final String GITHUB_DOWNLOADS = "https://github.com/Toskan4134/NaturalRegeneration-Hytale/releases";
    private static final String CURSEFORGE_DOWNLOADS = "https://www.curseforge.com/hytale/mods/naturalregeneration";

    private static final Pattern GITHUB_TAG = Pattern.compile("\"tag_name\"\\s*:\\s*\"v?([^\"]+)\"");
    private static final Pattern CURSEFORGE_FILE_NAME = Pattern.compile("\"download\"\\s*:\\s*\\{[^}]*\"name\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern CURSEFORGE_DISPLAY = Pattern.compile("\"display\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern SEMVER = Pattern.compile("([0-9]+\\.[0-9]+\\.[0-9]+)");
    private static final Pattern LEADING_DIGITS = Pattern.compile("^\\d+");
    private static final int TIMEOUT_MS = 5000;

    private final String currentVersion;

    private String latestVersion = "";
    private String updateSource = "";
    private String githubVersion = "";
    private String curseforgeVersion = "";
    // Written by the update thread, read by world threads when players join
    private volatile boolean updateAvailable;

    public VersionChecker(String currentVersion) {
        this.currentVersion = currentVersion;
    }

    /** Blocking: queries both sites and keeps the newest version found. */
    public void checkForUpdates() {
        githubVersion = fetchBody(GITHUB_API_URL).flatMap(body -> findVersion(body, GITHUB_TAG)).orElse("");
        curseforgeVersion = fetchBody(CURSEFORGE_API_URL)
                .flatMap(body -> findVersion(body, CURSEFORGE_FILE_NAME).or(() -> findVersion(body, CURSEFORGE_DISPLAY)))
                .orElse("");

        String newest = currentVersion;
        String source = "";
        if (isNewerVersion(githubVersion, newest)) {
            newest = githubVersion;
            source = "GitHub";
        }
        if (isNewerVersion(curseforgeVersion, newest)) {
            newest = curseforgeVersion;
            source = "CurseForge";
        }
        latestVersion = newest;
        updateSource = source;
        updateAvailable = !source.isEmpty();
        LOGGER.atInfo().log(updateAvailable
                ? "New version available on " + updateSource + ": v" + latestVersion
                : "Plugin is up to date (v" + currentVersion + ")");
    }

    public boolean isUpdateAvailable() {
        return updateAvailable;
    }

    public String getConsoleMessage() {
        return "====================================================\n"
                + "  NaturalRegeneration Update Available!\n"
                + "  Current: v" + currentVersion + " -> Latest: v" + latestVersion + "\n"
                + "  Newest version found on: " + updateSource + "\n"
                + "  ---\n"
                + (githubVersion.isEmpty() ? "" : "  GitHub: v" + githubVersion + "\n")
                + (curseforgeVersion.isEmpty() ? "" : "  CurseForge: v" + curseforgeVersion + "\n")
                + "  ---\n"
                + "  Download links:\n"
                + "  GitHub: " + GITHUB_DOWNLOADS + "\n"
                + "  CurseForge: " + CURSEFORGE_DOWNLOADS + "\n"
                + "====================================================";
    }

    public String getPlayerMessage() {
        return "[NaturalRegeneration] Update available! v" + currentVersion + " -> v" + latestVersion
                + " (Download from " + updateSource + ")";
    }

    // Keeps only the x.y.z part of the match, e.g. "NaturalRegeneration-1.2.1.jar" -> "1.2.1"
    static Optional<String> findVersion(String body, Pattern pattern) {
        Matcher matcher = pattern.matcher(body);
        if (!matcher.find()) {
            return Optional.empty();
        }
        Matcher semver = SEMVER.matcher(matcher.group(1));
        return semver.find() ? Optional.of(semver.group(1)) : Optional.empty();
    }

    // An unreachable site only means no update info from it, never a failed check
    private Optional<String> fetchBody(String url) {
        try {
            return Optional.of(fetchUrl(url));
        } catch (IOException e) {
            LOGGER.atWarning().log("Failed to check " + url + " for updates: " + e.getMessage());
            return Optional.empty();
        }
    }

    private String fetchUrl(String url) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) URI.create(url).toURL().openConnection();
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        connection.setRequestProperty("User-Agent", "NaturalRegeneration-Hytale/" + currentVersion);
        connection.setRequestProperty("Accept", "application/json");
        if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
            throw new IOException("HTTP " + connection.getResponseCode());
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
            return reader.lines().collect(Collectors.joining());
        }
    }

    /** True if remote is a higher x.y.z than local; missing or non-numeric parts count as 0. */
    static boolean isNewerVersion(String remote, String local) {
        String[] remoteParts = remote.replaceFirst("^v", "").split("[.\\-]");
        String[] localParts = local.replaceFirst("^v", "").split("[.\\-]");
        for (int i = 0; i < Math.max(remoteParts.length, localParts.length); i++) {
            int difference = leadingNumber(remoteParts, i) - leadingNumber(localParts, i);
            if (difference != 0) {
                return difference > 0;
            }
        }
        return false;
    }

    private static int leadingNumber(String[] parts, int index) {
        if (index >= parts.length) {
            return 0;
        }
        Matcher digits = LEADING_DIGITS.matcher(parts[index]);
        return digits.find() ? Integer.parseInt(digits.group()) : 0;
    }
}
