package org.kd.common;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;

public final class ClickToStart implements ApplicationListener {

    private final ApplicationListener demo;
    private boolean demoStarted = false;
    private int windowWidth, windowHeight;

    public ClickToStart(ApplicationListener demo) {
        this.demo = demo;
    }

    @Override
    public void create() {
        System.out.println("Waiting for a mouse click to start");
    }

    @Override
    public void render() {
        if (demoStarted) {
            demo.render();
            return;
        }
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        if (Gdx.input.justTouched())
            startDemo();
    }

    private void startDemo() {
        Gdx.graphics = new RestartedFrameCountGraphics(Gdx.graphics);
        demo.create();
        demo.resize(windowWidth, windowHeight);
        demoStarted = true;
    }

    @Override
    public void resize(int width, int height) {
        windowWidth = width;
        windowHeight = height;
        if (demoStarted)
            demo.resize(width, height);
    }

    @Override
    public void pause() {
        if (demoStarted)
            demo.pause();
    }

    @Override
    public void resume() {
        if (demoStarted)
            demo.resume();
    }

    @Override
    public void dispose() {
        if (demoStarted)
            demo.dispose();
    }
}
