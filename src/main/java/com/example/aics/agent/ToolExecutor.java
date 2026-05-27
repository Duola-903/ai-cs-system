package com.example.aics.agent;

@FunctionalInterface
public interface ToolExecutor {
    String execute(String functionName, String arguments);
}
