package com.dev.rohith.portfolio.developer.command.impl;

import com.dev.rohith.portfolio.developer.command.CommandContext;
import com.dev.rohith.portfolio.developer.command.CommandOutput;
import com.dev.rohith.portfolio.developer.command.TerminalCommand;
import org.springframework.stereotype.Component;

@Component
public class EchoCommand implements TerminalCommand {

    @Override
    public String name() {
        return "echo";
    }

    @Override
    public String usage() {
        return "echo [text...]";
    }

    @Override
    public String description() {
        return "Print text";
    }

    @Override
    public CommandOutput execute(CommandContext context) {
        String text = String.join(" ", context.arguments());
        // Strip one layer of matching surrounding quotes, like a shell would.
        if (text.length() >= 2 && (text.startsWith("\"") && text.endsWith("\"")
                || text.startsWith("'") && text.endsWith("'"))) {
            text = text.substring(1, text.length() - 1);
        }
        return CommandOutput.ok(text, context.currentPath());
    }
}
