import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DbHelper {
    private static final Map<String, String> ENV = loadEnv();

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC sürücüsü bulunamadı (lib/mysql-connector-j-*.jar)", e);
        }
    }

    private static Map<String, String> loadEnv() {
        Map<String, String> map = new HashMap<>();
        Path envPath = Paths.get(".env");
        if (!Files.exists(envPath)) {
            return map;
        }
        try {
            List<String> lines = Files.readAllLines(envPath, StandardCharsets.UTF_8);
            for (String raw : lines) {
                String line = raw.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                int idx = line.indexOf('=');
                if (idx <= 0) {
                    continue;
                }
                String key = line.substring(0, idx).trim();
                String val = line.substring(idx + 1).trim();
                if ((val.startsWith("\"") && val.endsWith("\"")) || (val.startsWith("'") && val.endsWith("'"))) {
                    if (val.length() >= 2) {
                        val = val.substring(1, val.length() - 1);
                    }
                }
                map.put(key, val);
            }
        } catch (IOException e) {
            System.err.println(".env okuma hatası: " + e.getMessage());
        }
        return map;
    }

    public static String getEnv(String key, String defaultValue) {
        if (ENV.containsKey(key) && !ENV.get(key).isEmpty()) {
            return ENV.get(key);
        }
        String sysVal = System.getenv(key);
        return (sysVal != null && !sysVal.isEmpty()) ? sysVal : defaultValue;
    }

    public static int getEnvInt(String key, int defaultValue) {
        String val = getEnv(key, "");
        if (val.isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static Connection getConnection() throws SQLException {
        String host = getEnv("DB_HOST", "127.0.0.1");
        int port = getEnvInt("DB_PORT", 3306);
        String user = getEnv("DB_USER", "root");
        String password = getEnv("DB_PASSWORD", "");
        String dbName = getEnv("DB_NAME", "kyk_db");

        String url = String.format(
            "jdbc:mysql://%s:%d/%s?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=UTF-8&serverTimezone=Europe/Istanbul",
            host, port, dbName
        );
        return DriverManager.getConnection(url, user, password);
    }

    public static void logEkle(Connection conn, String islem, String detay) throws SQLException {
        String sql = "INSERT INTO log_kayitlari (islem, detay) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, islem);
            ps.setString(2, detay);
            ps.executeUpdate();
        }
    }

    public static String escapeJson(String text) {
        if (text == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(text.length() + 16);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.toString();
    }

    public static String quoteJson(String text) {
        if (text == null) {
            return "null";
        }
        return "\"" + escapeJson(text) + "\"";
    }

    public static String formatDecimal(BigDecimal val) {
        if (val == null) {
            return "0.00";
        }
        return val.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    public static String formatTimestamp(Timestamp ts) {
        if (ts == null) {
            return quoteJson(Instant.now().toString());
        }
        return quoteJson(ts.toInstant().toString());
    }

    public static String formatTimestampOrNull(Timestamp ts) {
        if (ts == null) {
            return "null";
        }
        return quoteJson(ts.toInstant().toString());
    }
}
