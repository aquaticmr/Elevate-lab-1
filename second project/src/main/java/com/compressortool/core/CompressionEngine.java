package com.compressortool.core;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

public class CompressionEngine {

    public interface ProgressListener {
        void onProgress(double percentage, String currentFile, long bytesProcessed, long totalBytes, double speedMbPerSec);
        void onComplete(CompressionStats stats);
        void onError(String message, Throwable t);
    }

    public static class CompressionStats {
        public long originalSize;
        public long compressedSize;
        public double ratio; // originalSize / compressedSize or compressedSize / originalSize
        public long timeElapsedMs;
        public double averageSpeedMbPerSec;
        public int totalFiles;
        
        @Override
        public String toString() {
            double ratioPct = originalSize > 0 ? ((double) compressedSize / originalSize) * 100.0 : 0.0;
            double compressionSavedPct = 100.0 - ratioPct;
            return String.format(Locale.US,
                "Original Size: %s\n" +
                "Compressed Size: %s\n" +
                "Space Saved: %.2f%%\n" +
                "Time Elapsed: %.2f seconds\n" +
                "Average Speed: %.2f MB/s\n" +
                "Total Files Processed: %d",
                formatSize(originalSize),
                formatSize(compressedSize),
                compressionSavedPct,
                timeElapsedMs / 1000.0,
                averageSpeedMbPerSec,
                totalFiles
            );
        }
    }

    // Helper to format file sizes
    public static String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        char pre = "KMGTPE".charAt(exp - 1);
        return String.format(Locale.US, "%.2f %sB", bytes / Math.pow(1024, exp), pre);
    }

    /**
     * Compresses multiple files and folders into a ZIP archive.
     */
    public static void compress(List<File> sourceFiles, File destZipFile, int compressionLevel, ProgressListener listener) {
        long startTime = System.currentTimeMillis();
        long totalBytes = 0;
        int totalFilesCount = 0;

        // Calculate total size and count files
        List<FileEntry> entriesToCompress = new ArrayList<>();
        try {
            for (File source : sourceFiles) {
                if (!source.exists()) continue;
                // We want to preserve the folder name itself as the root entry.
                // E.g., if we select folder "project", its files in ZIP should be "project/file.txt".
                File parentDir = source.getParentFile();
                calculateTotalSizeAndCollect(source, parentDir, entriesToCompress);
            }
            for (FileEntry entry : entriesToCompress) {
                if (!entry.isDirectory) {
                    totalBytes += entry.file.length();
                    totalFilesCount++;
                }
            }
        } catch (Exception e) {
            listener.onError("Error calculating source files sizes: " + e.getMessage(), e);
            return;
        }

        if (entriesToCompress.isEmpty()) {
            listener.onError("No files or folders selected for compression.", new IOException("Empty selection"));
            return;
        }

        long finalTotalBytes = totalBytes;
        int finalTotalFiles = totalFilesCount;
        
        // Start ZipOutputStream
        byte[] buffer = new byte[8192];
        long bytesProcessed = 0;
        int filesProcessed = 0;

        // Make sure destination directory exists
        File destParent = destZipFile.getParentFile();
        if (destParent != null && !destParent.exists()) {
            destParent.mkdirs();
        }

        try (FileOutputStream fos = new FileOutputStream(destZipFile);
             BufferedOutputStream bos = new BufferedOutputStream(fos);
             ZipOutputStream zos = new ZipOutputStream(bos)) {

            zos.setLevel(compressionLevel);

            for (FileEntry entry : entriesToCompress) {
                String entryName = entry.zipPath;
                if (entry.isDirectory) {
                    // Directories must end with '/' in ZIP entries
                    if (!entryName.endsWith("/")) {
                        entryName += "/";
                    }
                    zos.putNextEntry(new ZipEntry(entryName));
                    zos.closeEntry();
                } else {
                    zos.putNextEntry(new ZipEntry(entryName));
                    
                    try (FileInputStream fis = new FileInputStream(entry.file);
                         BufferedInputStream bis = new BufferedInputStream(fis)) {
                        
                        int len;
                        while ((len = bis.read(buffer)) > 0) {
                            zos.write(buffer, 0, len);
                            bytesProcessed += len;

                            // Calculate progress speed
                            long currentTime = System.currentTimeMillis();
                            long elapsed = currentTime - startTime;
                            double speed = 0;
                            if (elapsed > 0) {
                                speed = ((double) bytesProcessed / (1024 * 1024)) / (elapsed / 1000.0);
                            }
                            
                            double progress = finalTotalBytes > 0 ? (double) bytesProcessed / finalTotalBytes : 0;
                            listener.onProgress(progress, entry.file.getName(), bytesProcessed, finalTotalBytes, speed);
                        }
                    }
                    zos.closeEntry();
                    filesProcessed++;
                }
            }
            
            // Finish Zip stream
            zos.finish();
            zos.flush();
            bos.flush();
            fos.flush();
            
            long endTime = System.currentTimeMillis();
            long timeElapsed = endTime - startTime;
            long compressedSize = destZipFile.length();
            
            CompressionStats stats = new CompressionStats();
            stats.originalSize = finalTotalBytes;
            stats.compressedSize = compressedSize;
            stats.ratio = finalTotalBytes > 0 ? (double) compressedSize / finalTotalBytes : 1.0;
            stats.timeElapsedMs = timeElapsed;
            stats.totalFiles = finalTotalFiles;
            
            double averageSpeed = 0;
            if (timeElapsed > 0) {
                averageSpeed = ((double) finalTotalBytes / (1024 * 1024)) / (timeElapsed / 1000.0);
            }
            stats.averageSpeedMbPerSec = averageSpeed;

            listener.onComplete(stats);

        } catch (Exception e) {
            listener.onError("Error during compression: " + e.getMessage(), e);
        }
    }

    private static void calculateTotalSizeAndCollect(File file, File rootDir, List<FileEntry> collect) throws IOException {
        String relativePath = "";
        if (rootDir != null) {
            relativePath = rootDir.toURI().relativize(file.toURI()).getPath();
        } else {
            relativePath = file.getName();
        }
        
        // Standardize path separator to forward slashes for ZIP compatibility
        relativePath = relativePath.replace('\\', '/');

        if (file.isDirectory()) {
            collect.add(new FileEntry(file, relativePath, true));
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    calculateTotalSizeAndCollect(child, rootDir, collect);
                }
            }
        } else {
            collect.add(new FileEntry(file, relativePath, false));
        }
    }

    private static class FileEntry {
        File file;
        String zipPath;
        boolean isDirectory;

        FileEntry(File file, String zipPath, boolean isDirectory) {
            this.file = file;
            this.zipPath = zipPath;
            this.isDirectory = isDirectory;
        }
    }

    /**
     * Extracts a ZIP file to a target destination directory.
     */
    public static void decompress(File zipFile, File destDir, ProgressListener listener) {
        long startTime = System.currentTimeMillis();
        long totalUncompressedBytes = 0;
        int totalFilesCount = 0;

        if (!zipFile.exists()) {
            listener.onError("Source ZIP file does not exist.", new FileNotFoundException(zipFile.getAbsolutePath()));
            return;
        }

        // 1. Calculate total uncompressed size and file count by reading the ZIP directory structure first
        try (ZipFile zf = new ZipFile(zipFile)) {
            Enumeration<? extends ZipEntry> entries = zf.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                if (!entry.isDirectory()) {
                    totalUncompressedBytes += entry.getSize();
                    totalFilesCount++;
                }
            }
        } catch (Exception e) {
            listener.onError("Error reading ZIP header metadata: " + e.getMessage(), e);
            return;
        }

        long finalTotalBytes = totalUncompressedBytes;
        int finalTotalFiles = totalFilesCount;

        // Ensure output directory exists
        if (!destDir.exists()) {
            destDir.mkdirs();
        }

        // 2. Perform Extraction
        byte[] buffer = new byte[8192];
        long bytesProcessed = 0;
        int filesProcessed = 0;

        try (FileInputStream fis = new FileInputStream(zipFile);
             BufferedInputStream bis = new BufferedInputStream(fis);
             ZipInputStream zis = new ZipInputStream(bis)) {

            ZipEntry entry;
            String canonicalTargetPath = destDir.getCanonicalPath();

            while ((entry = zis.getNextEntry()) != null) {
                // Secure against Zip Slip Vulnerability
                File targetFile = new File(destDir, entry.getName());
                String canonicalDestinationPath = targetFile.getCanonicalPath();
                if (!canonicalDestinationPath.startsWith(canonicalTargetPath + File.separator) && 
                    !canonicalDestinationPath.equals(canonicalTargetPath)) {
                    throw new SecurityException("Security Exception: ZIP entry attempted to write outside destination: " + entry.getName());
                }

                if (entry.isDirectory()) {
                    targetFile.mkdirs();
                } else {
                    // Create parent folders if necessary
                    File parent = targetFile.getParentFile();
                    if (parent != null && !parent.exists()) {
                        parent.mkdirs();
                    }

                    // Write file
                    try (FileOutputStream fos = new FileOutputStream(targetFile);
                         BufferedOutputStream bos = new BufferedOutputStream(fos)) {
                        
                        int len;
                        while ((len = zis.read(buffer)) > 0) {
                            bos.write(buffer, 0, len);
                            bytesProcessed += len;

                            // Calculate progress speed
                            long currentTime = System.currentTimeMillis();
                            long elapsed = currentTime - startTime;
                            double speed = 0;
                            if (elapsed > 0) {
                                speed = ((double) bytesProcessed / (1024 * 1024)) / (elapsed / 1000.0);
                            }
                            
                            double progress = finalTotalBytes > 0 ? (double) bytesProcessed / finalTotalBytes : 0;
                            listener.onProgress(progress, entry.getName(), bytesProcessed, finalTotalBytes, speed);
                        }
                        bos.flush();
                    }
                    filesProcessed++;
                }
                zis.closeEntry();
            }

            long endTime = System.currentTimeMillis();
            long timeElapsed = endTime - startTime;
            long zipSize = zipFile.length();

            CompressionStats stats = new CompressionStats();
            stats.originalSize = finalTotalBytes; // For decompression, original size is the uncompressed size
            stats.compressedSize = zipSize;      // Compressed size is the ZIP archive file size
            stats.ratio = finalTotalBytes > 0 ? (double) zipSize / finalTotalBytes : 1.0;
            stats.timeElapsedMs = timeElapsed;
            stats.totalFiles = finalTotalFiles;

            double averageSpeed = 0;
            if (timeElapsed > 0) {
                averageSpeed = ((double) finalTotalBytes / (1024 * 1024)) / (timeElapsed / 1000.0);
            }
            stats.averageSpeedMbPerSec = averageSpeed;

            listener.onComplete(stats);

        } catch (Exception e) {
            listener.onError("Error during extraction: " + e.getMessage(), e);
        }
    }

    /**
     * Read the metadata entries inside a ZIP file (for UI previewing).
     */
    public static List<ZipEntryMetadata> getZipEntries(File zipFile) throws IOException {
        List<ZipEntryMetadata> list = new ArrayList<>();
        try (ZipFile zf = new ZipFile(zipFile)) {
            Enumeration<? extends ZipEntry> entries = zf.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                list.add(new ZipEntryMetadata(
                    entry.getName(),
                    entry.isDirectory(),
                    entry.getSize(),
                    entry.getCompressedSize(),
                    entry.getTime()
                ));
            }
        }
        return list;
    }

    public static class ZipEntryMetadata {
        public String name;
        public boolean isDirectory;
        public long size;
        public long compressedSize;
        public long time;

        public ZipEntryMetadata(String name, boolean isDirectory, long size, long compressedSize, long time) {
            this.name = name;
            this.isDirectory = isDirectory;
            this.size = size;
            this.compressedSize = compressedSize;
            this.time = time;
        }
    }
}
