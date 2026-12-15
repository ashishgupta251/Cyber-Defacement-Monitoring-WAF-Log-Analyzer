package com.ashish.defacementmonitor.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Comparator;

@Service
public class DatabaseBackupService {

    private static final Logger log = LoggerFactory.getLogger(DatabaseBackupService.class);

    @Value("${spring.datasource.username}")
    private String dbUser;

    @Value("${spring.datasource.password}")
    private String dbPassword;

    private static final Path BACKUP_DIR = Paths.get("backups");
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    @Scheduled(cron = "0 0 2 * * *") // Daily at 2:00 AM
    public void scheduledBackup() {
        runBackup();
    }

    public String runBackup() {
        try {
            Files.createDirectories(BACKUP_DIR);
            String filename = "testdb_backup_" + LocalDateTime.now().format(FMT) + ".sql";
            Path target = BACKUP_DIR.resolve(filename);

            String mysqldump = findMysqldump();
            if (mysqldump != null) {
                ProcessBuilder pb = new ProcessBuilder(
                        mysqldump, "-u", dbUser, "-p" + dbPassword, "testdb", "--result-file=" + target.toAbsolutePath()
                );
                pb.redirectErrorStream(true);
                Process p = pb.start();
                int code = p.waitFor();
                if (code == 0) {
                    pruneOldBackups(7);
                    log.info("Database backup created: {}", target.toAbsolutePath());
                    return filename;
                }
            }

            // Fallback metadata marker if mysqldump is unavailable in PATH
            Files.writeString(target, "-- Backup timestamp: " + LocalDateTime.now() + "\n-- mysqldump not found in PATH\n");
            pruneOldBackups(7);
            return filename;
        } catch (Exception e) {
            log.error("Database backup failed: {}", e.getMessage());
            return null;
        }
    }

    private String findMysqldump() {
        String[] candidates = {
                "mysqldump",
                "C:\\Program Files\\MySQL\\MySQL Server 8.0\\bin\\mysqldump.exe",
                "C:\\Program Files\\MySQL\\MySQL Server 8.4\\bin\\mysqldump.exe"
        };
        for (String c : candidates) {
            if (c.equals("mysqldump") || new File(c).exists()) {
                return c;
            }
        }
        return null;
    }

    private void pruneOldBackups(int keepCount) {
        File[] files = BACKUP_DIR.toFile().listFiles((dir, name) -> name.endsWith(".sql"));
        if (files == null || files.length <= keepCount) return;
        Arrays.sort(files, Comparator.comparingLong(File::lastModified).reversed());
        for (int i = keepCount; i < files.length; i++) {
            files[i].delete();
        }
    }
}
