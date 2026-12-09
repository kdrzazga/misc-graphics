package org.kd.common;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.backends.lwjgl.LwjglApplicationConfiguration;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public abstract class Demo {

    public static boolean logging = true;
    protected static boolean fullscreen = true;
    protected static boolean triggered = false;

    protected static void analyzeArguments(String[] args) {
        Set<String> argsSet = new HashSet<>(List.of(args));
        fullscreen = !(argsSet.contains("w") || argsSet.contains("window") || argsSet.contains("windowed")
                || argsSet.contains("--window") || argsSet.contains("nofullscreen"));
        logging = !(argsSet.contains("no-logging") || argsSet.contains("nologging") || argsSet.contains("no-log"));
        triggered = argsSet.contains("t") || argsSet.contains("trigger") || argsSet.contains("triggered");
    }

    public static ApplicationListener withStartTrigger(ApplicationListener demo) {
        return triggered ? new ClickToStart(demo) : demo;
    }

    public static LwjglApplicationConfiguration createConfig(String title) {
        var config = new LwjglApplicationConfiguration();
        config.title = title;
        config.width = Globals.SCREEN_WIDTH;
        config.height = Globals.SCREEN_HEIGHT;
        config.resizable = false;
        config.fullscreen = fullscreen;

        return config;
    }
}
