package com.github.zhgzhg.drizzle.remote;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * The files in a folder and its subfolders, to tell afterwards which ones a step wrote. Arduino IDE doesn't say which
 * files an export of the compiled binary copied into the sketch folder: they depend on the board's platform, whose
 * hooks may add more, even in subfolders (e.g. esp32's build/&lt;fqbn&gt;/). Hidden folders (.git, ...) are skipped.
 */
public final class FolderSnapshot {
    private final Path folder;
    private final Map<Path, State> files;

    private FolderSnapshot(final Path folder, final Map<Path, State> files) {
        this.folder = folder;
        this.files = files;
    }

    public static FolderSnapshot of(final File folder) {
        Path root = folder.toPath();
        Map<Path, State> files = new HashMap<>();
        if (!Files.isDirectory(root)) return new FolderSnapshot(root, files);

        try {
            Files.walkFileTree(root, new SimpleFileVisitor<Path>() {
                @Override
                public FileVisitResult preVisitDirectory(final Path dir, final BasicFileAttributes attrs) {
                    return !dir.equals(root) && dir.getFileName().toString().startsWith(".")
                            ? FileVisitResult.SKIP_SUBTREE : FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFile(final Path file, final BasicFileAttributes attrs) {
                    if (attrs.isRegularFile()) {
                        files.put(root.relativize(file), new State(attrs.lastModifiedTime().toMillis(), attrs.size()));
                    }
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFileFailed(final Path file, final IOException e) {
                    return FileVisitResult.CONTINUE; // unreadable - not something to report
                }
            });
        } catch (IOException e) {
            // the visitor swallows the failures; nothing else throws
        }
        return new FolderSnapshot(root, files);
    }

    /**
     * Files rewritten with the same content and modification time (copies often keep the source's) can't be told
     * apart from untouched ones, so they're missing.
     *
     * @return the files that appeared or changed since the snapshot, sorted by their path inside the folder
     */
    public List<File> writtenSince() {
        List<Path> written = new ArrayList<>();
        for (Map.Entry<Path, State> now : of(folder.toFile()).files.entrySet()) {
            if (!now.getValue().equals(files.get(now.getKey()))) {
                written.add(now.getKey());
            }
        }
        written.sort(null);

        List<File> result = new ArrayList<>(written.size());
        for (Path relative : written) {
            result.add(folder.resolve(relative).toFile());
        }
        return result;
    }

    private static final class State {
        final long lastModified;
        final long length;

        State(final long lastModified, final long length) {
            this.lastModified = lastModified;
            this.length = length;
        }

        @Override
        public boolean equals(final Object o) {
            if (this == o) return true;
            if (!(o instanceof State)) return false;
            State state = (State) o;
            return lastModified == state.lastModified && length == state.length;
        }

        @Override
        public int hashCode() {
            return Objects.hash(lastModified, length);
        }
    }
}
