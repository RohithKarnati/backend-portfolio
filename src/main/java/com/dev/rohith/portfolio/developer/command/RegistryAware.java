package com.dev.rohith.portfolio.developer.command;

/**
 * Implemented by commands that need to look up other commands (e.g. {@code help <command>}).
 * {@link CommandRegistry} hands itself to them once it's built, which avoids a circular
 * constructor dependency between the registry and the commands it holds.
 */
public interface RegistryAware {

    void setRegistry(CommandRegistry registry);
}
