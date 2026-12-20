package com.smarthome.command;

import java.util.ArrayList;
import java.util.List;

public class Scene implements Command {

    private final String name;
    private final List<Command> commands = new ArrayList<>();

    public Scene(String name) {
        this.name = name;
    }

    public void addCommand(Command command) {
        commands.add(command);
    }

    @Override
    public void execute() {
        for (Command command : commands) {
            command.execute();
        }
    }

    @Override
    public void undo() {
        for (int i = commands.size() - 1; i >= 0; i--) {
            commands.get(i).undo();
        }
    }

    public String getName() {
        return name;
    }
}