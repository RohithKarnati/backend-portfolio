package com.dev.rohith.portfolio.developer.command.impl;

import com.dev.rohith.portfolio.developer.command.CommandContext;
import com.dev.rohith.portfolio.developer.command.CommandOutput;
import com.dev.rohith.portfolio.developer.command.TerminalCommand;
import com.dev.rohith.portfolio.developer.filesystem.VirtualDirectory;
import com.dev.rohith.portfolio.developer.filesystem.VirtualFileSystem;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class TreeCommand implements TerminalCommand {

    private final VirtualFileSystem fileSystem;

    public TreeCommand(VirtualFileSystem fileSystem) {
        this.fileSystem = fileSystem;
    }

    @Override
    public String name() {
        return "tree";
    }

    @Override
    public String usage() {
        return "tree [dir]";
    }

    @Override
    public String description() {
        return "Show the directory tree";
    }

    @Override
    public CommandOutput execute(CommandContext context) {
        String argument = context.firstArgument();
        String targetPath = argument == null
                ? context.currentPath()
                : fileSystem.normalize(context.currentPath(), argument);

        Optional<VirtualDirectory> directory = fileSystem.resolveDirectory(targetPath);
        if (directory.isEmpty()) {
            return CommandOutput.error("tree: " + argument + ": No such directory", context.currentPath());
        }

        StringBuilder out = new StringBuilder(argument == null ? "." : argument);
        int[] counts = new int[2]; // [directories, files]
        render(directory.get(), "", out, counts);
        out.append("\n\n").append(counts[0]).append(counts[0] == 1 ? " directory, " : " directories, ")
                .append(counts[1]).append(counts[1] == 1 ? " file" : " files");
        return CommandOutput.ok(out.toString(), context.currentPath());
    }

    private static void render(VirtualDirectory dir, String indent, StringBuilder out, int[] counts) {
        List<VirtualDirectory> subdirs = dir.subdirectories();
        List<String> files = dir.fileNames();
        int total = subdirs.size() + files.size();
        int index = 0;

        for (VirtualDirectory sub : subdirs) {
            boolean last = ++index == total;
            out.append('\n').append(indent).append(last ? "└── " : "├── ").append(sub.getName()).append('/');
            counts[0]++;
            render(sub, indent + (last ? "    " : "│   "), out, counts);
        }
        for (String file : files) {
            boolean last = ++index == total;
            out.append('\n').append(indent).append(last ? "└── " : "├── ").append(file);
            counts[1]++;
        }
    }
}
