package com.dev.rohith.portfolio.developer.command.impl;

import com.dev.rohith.portfolio.developer.command.CommandContext;
import com.dev.rohith.portfolio.developer.command.CommandOutput;
import com.dev.rohith.portfolio.developer.command.TerminalCommand;
import org.springframework.boot.SpringBootVersion;
import org.springframework.stereotype.Component;

/** Reports the real runtime this portfolio runs on (JVM + Spring Boot), dressed up as uname. */
@Component
public class UnameCommand implements TerminalCommand {

    @Override
    public String name() {
        return "uname";
    }

    @Override
    public String usage() {
        return "uname [-a]";
    }

    @Override
    public String description() {
        return "System information (-a for the full runtime details)";
    }

    @Override
    public CommandOutput execute(CommandContext context) {
        boolean all = context.arguments().stream().anyMatch(a -> a.equals("-a") || a.equals("--all"));
        if (!all) {
            return CommandOutput.ok("PortfolioOS", context.currentPath());
        }
        String output = "PortfolioOS portfolio Java " + System.getProperty("java.version")
                + " Spring-Boot " + SpringBootVersion.getVersion()
                + " " + System.getProperty("os.arch");
        return CommandOutput.ok(output, context.currentPath());
    }
}
