package com.dev.rohith.portfolio.developer.command.impl;

import com.dev.rohith.portfolio.developer.command.CommandContext;
import com.dev.rohith.portfolio.developer.command.CommandOutput;
import com.dev.rohith.portfolio.developer.command.CommandRegistry;
import com.dev.rohith.portfolio.developer.command.RegistryAware;
import com.dev.rohith.portfolio.developer.command.TerminalCommand;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

/**
 * {@code help} lists every command; {@code help <command>} (also reachable as {@code <command> --help})
 * prints that command's usage. "--help" / "-h" on their own are routed here by TerminalService.
 */
@Component
public class HelpCommand implements TerminalCommand, RegistryAware {

    /** Commands handled entirely in the browser (developer.js), so they aren't registry beans. */
    private static final Map<String, String[]> FRONTEND_COMMANDS = Map.of(
            "clear", new String[]{"clear   (or Ctrl+L)", "Clear the terminal screen"},
            "history", new String[]{"history", "Show commands entered this session (Up/Down arrows to recall)"}
    );

    private CommandRegistry registry;

    @Override
    public void setRegistry(CommandRegistry registry) {
        this.registry = registry;
    }

    @Override
    public String name() {
        return "help";
    }

    @Override
    public String usage() {
        return "help [command]   (also: --help, -h, <command> --help)";
    }

    @Override
    public String description() {
        return "List available commands, or show usage for one command";
    }

    @Override
    public CommandOutput execute(CommandContext context) {
        String topic = context.firstArgument();
        if (topic == null) {
            return CommandOutput.ok(overview(), context.currentPath());
        }

        Optional<TerminalCommand> command = registry == null ? Optional.empty() : registry.find(topic);
        if (command.isPresent()) {
            return CommandOutput.ok(detail(command.get().usage(), command.get().description()), context.currentPath());
        }

        String[] frontend = FRONTEND_COMMANDS.get(topic.toLowerCase());
        if (frontend != null) {
            return CommandOutput.ok(detail(frontend[0], frontend[1]), context.currentPath());
        }

        return CommandOutput.error("help: no help topic for '" + topic + "'. Type 'help' to list commands.",
                context.currentPath());
    }

    private static String detail(String usage, String description) {
        return "Usage: " + usage + "\n\n" + description;
    }

    private static String overview() {
        return """
                Available commands:

                Navigation
                  ls          List directory contents
                  cd          Change directory
                  pwd         Show current directory
                  cat         Read a file
                  tree        Show the directory tree

                Profile
                  whoami      Display professional identity
                  about       About me
                  experience  Professional experience
                  skills      Technical skills
                  projects    Projects
                  github      GitHub profile
                  contact     Contact information
                  resume      Resume

                System
                  metrics     Live server metrics: requests, p95 latency, uptime
                  uptime      How long this server has been running
                  uname       System information
                  date        Current date and time
                  echo        Print text

                Terminal
                  history     Command history
                  clear       Clear terminal
                  help        This list

                Tip: '<command> --help' or 'help <command>' shows usage for one command.""";
    }
}
