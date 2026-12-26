package com.college.attendance.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.sql.DataSource;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class DatabaseBackupService {
    private static final Pattern INSERT = Pattern.compile("(?is)^INSERT\\s+INTO\\s+`?([a-zA-Z0-9_]+)`?.*?VALUES\\s*(.*);\\s*$");
    private final DataSource dataSource;

    public DatabaseBackupService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public byte[] createBackup() {
        try (Connection connection = dataSource.getConnection(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            StringBuilder sql = new StringBuilder("-- Student Attendance database backup\\nSET FOREIGN_KEY_CHECKS=0;\\n");
            DatabaseMetaData metadata = connection.getMetaData();
            List<String> tables = new ArrayList<>();
            try (ResultSet rs = metadata.getTables(connection.getCatalog(), null, "%", new String[]{"TABLE"})) {
                while (rs.next()) tables.add(rs.getString("TABLE_NAME"));
            }
            for (String table : tables) {
                String quoted = quoteIdentifier(table);
                try (Statement statement = connection.createStatement(); ResultSet rs = statement.executeQuery("SHOW CREATE TABLE " + quoted)) {
                    if (rs.next()) sql.append("DROP TABLE IF EXISTS ").append(quoted).append(";\\n").append(rs.getString(2)).append(";\\n");
                }
                try (Statement statement = connection.createStatement(); ResultSet rs = statement.executeQuery("SELECT * FROM " + quoted)) {
                    int columns = rs.getMetaData().getColumnCount();
                    while (rs.next()) {
                        sql.append("INSERT INTO ").append(quoted).append(" VALUES (");
                        for (int col = 1; col <= columns; col++) {
                            if (col > 1) sql.append(',');
                            Object value = rs.getObject(col);
                            if (value == null) sql.append("NULL");
                            else if (value instanceof Number || value instanceof Boolean) sql.append(value);
                            else if (value instanceof byte[] bytes) sql.append("X'").append(java.util.HexFormat.of().formatHex(bytes)).append('\'');
                            else sql.append('\'').append(value.toString().replace("\\", "\\\\").replace("'", "\\'").replace("\0", "\\0")).append('\'');
                        }
                        sql.append(");\\n");
                    }
                }
            }
            sql.append("SET FOREIGN_KEY_CHECKS=1;\\n");
            out.write(sql.toString().getBytes(StandardCharsets.UTF_8));
            return out.toByteArray();
        } catch (SQLException | IOException e) {
            throw new IllegalStateException("Could not create database backup: " + e.getMessage(), e);
        }
    }

    public void restore(MultipartFile file) {
        if (file == null || file.isEmpty() || file.getSize() > 100L * 1024 * 1024) throw new IllegalArgumentException("Choose a non-empty SQL backup file up to 100 MB.");
        String name = file.getOriginalFilename();
        if (name == null || !name.toLowerCase(Locale.ROOT).endsWith(".sql")) throw new IllegalArgumentException("Only .sql backup files are accepted.");
        String script;
        try { script = new String(file.getBytes(), StandardCharsets.UTF_8); }
        catch (IOException e) { throw new IllegalArgumentException("Could not read the uploaded backup file.", e); }
        if (!script.startsWith("-- Student Attendance database backup\\n")) throw new IllegalArgumentException("This file is not a supported Student Attendance backup.");
        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            connection.setAutoCommit(false);
            statement.execute("SET FOREIGN_KEY_CHECKS=0");
            for (String raw : script.split(";(?=(?:[^']*'[^']*')*[^']*$)")) {
                String command = raw.trim();
                if (command.isEmpty() || command.startsWith("--") || command.equalsIgnoreCase("SET FOREIGN_KEY_CHECKS=0") || command.equalsIgnoreCase("SET FOREIGN_KEY_CHECKS=1")) continue;
                Matcher match = INSERT.matcher(command + ";");
                if (command.toUpperCase(Locale.ROOT).startsWith("DROP TABLE IF EXISTS ")) {
                    statement.execute(command);
                } else if (command.toUpperCase(Locale.ROOT).startsWith("CREATE TABLE ")) {
                    statement.execute(command);
                } else if (match.matches()) {
                    statement.execute(command);
                } else throw new IllegalArgumentException("Unsupported SQL statement in backup file.");
            }
            connection.commit();
            statement.execute("SET FOREIGN_KEY_CHECKS=1");
        } catch (SQLException e) {
            throw new IllegalStateException("Database restore failed: " + e.getMessage(), e);
        }
    }

    private String quoteIdentifier(String identifier) {
        return "`" + identifier.replace("`", "``") + "`";
    }
}
