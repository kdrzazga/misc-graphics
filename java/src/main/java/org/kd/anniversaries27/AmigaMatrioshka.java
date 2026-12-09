package org.kd.anniversaries27;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.HdpiUtils;
import com.badlogic.gdx.math.Rectangle;

import java.util.ArrayList;
import java.util.List;

public final class AmigaMatrioshka {

    private record Computer(Texture picture, Rectangle screen) {
        float width() {
            return picture.getWidth();
        }

        float height() {
            return picture.getHeight();
        }
    }

    private record Layer(Computer computer, Rectangle bounds) {
    }

    private final Rectangle displayArea;
    private final long durationFrames = 9 * 60;
    private final int layerCount = 8;
    private final float zoomPerSecond = 2f;
    private final float startWidthFraction = 0.05f;
    private final float disappearAreaFraction = 0.9f;
    private final float screenFill = 0.95f;

    private final Computer a500;
    private final Computer a2000;
    private final Texture blackPixel;

    public AmigaMatrioshka(Rectangle displayArea) {
        this.displayArea = new Rectangle(displayArea);
        a500 = new Computer(loadPicture("anniversaries27/pics/1987/a500.png"), new Rectangle(216, 293, 309, 226));
        a2000 = new Computer(loadPicture("anniversaries27/pics/1987/a2000.png"), new Rectangle(138, 354, 239, 168));
        blackPixel = createBlackPixel();
    }

    public long durationFrames() {
        return durationFrames;
    }

    public void draw(SpriteBatch batch, long animationFrame) {
        if (animationFrame < 0 || animationFrame >= durationFrames)
            return;

        List<Layer> layers = layersAt(animationFrame / 60f);

        Gdx.gl.glEnable(GL20.GL_SCISSOR_TEST);
        HdpiUtils.glScissor((int) displayArea.x, (int) displayArea.y, (int) displayArea.width, (int) displayArea.height);
        batch.begin();
        batch.draw(blackPixel, displayArea.x, displayArea.y, displayArea.width, displayArea.height);
        for (Layer layer : layers) {
            Rectangle bounds = layer.bounds();
            batch.draw(layer.computer().picture(), bounds.x, bounds.y, bounds.width, bounds.height);
        }
        batch.end();
        Gdx.gl.glDisable(GL20.GL_SCISSOR_TEST);
    }

    private List<Layer> layersAt(float seconds) {
        Computer outermost = a500;
        float outermostScale = startWidthFraction * displayArea.width / a500.width()
                * (float) Math.pow(zoomPerSecond, seconds);
        float disappearArea = disappearAreaFraction * displayArea.area();

        while (outermostScale * outermostScale * outermost.width() * outermost.height() >= disappearArea) {
            Computer inner = other(outermost);
            outermostScale *= fitScale(outermost, inner);
            outermost = inner;
        }

        List<Layer> layers = nestedLayers(outermost, outermostScale);
        centreInnermostOnDisplay(layers);
        return layers;
    }

    private List<Layer> nestedLayers(Computer outermost, float outermostScale) {
        List<Layer> layers = new ArrayList<>(layerCount);
        Computer computer = outermost;
        float scale = outermostScale;
        Rectangle bounds = new Rectangle(0, 0, scale * computer.width(), scale * computer.height());
        layers.add(new Layer(computer, bounds));

        for (int depth = 1; depth < layerCount; depth++) {
            Computer inner = other(computer);
            float innerScale = scale * fitScale(computer, inner);
            Rectangle screen = computer.screen();
            float screenCentreX = bounds.x + scale * (screen.x + screen.width / 2);
            float screenCentreY = bounds.y + scale * (screen.y + screen.height / 2);
            float innerWidth = innerScale * inner.width();
            float innerHeight = innerScale * inner.height();
            bounds = new Rectangle(screenCentreX - innerWidth / 2, screenCentreY - innerHeight / 2, innerWidth, innerHeight);
            layers.add(new Layer(inner, bounds));
            computer = inner;
            scale = innerScale;
        }
        return layers;
    }

    private void centreInnermostOnDisplay(List<Layer> layers) {
        Rectangle innermost = layers.getLast().bounds();
        float shiftX = displayArea.x + displayArea.width / 2 - (innermost.x + innermost.width / 2);
        float shiftY = displayArea.y + displayArea.height / 2 - (innermost.y + innermost.height / 2);
        for (Layer layer : layers) {
            Rectangle bounds = layer.bounds();
            bounds.setPosition(bounds.x + shiftX, bounds.y + shiftY);
        }
    }

    private float fitScale(Computer outer, Computer inner) {
        Rectangle screen = outer.screen();
        return screenFill * Math.min(screen.width / inner.width(), screen.height / inner.height());
    }

    private Computer other(Computer computer) {
        return computer == a500 ? a2000 : a500;
    }

    private Texture loadPicture(String path) {
        var texture = new Texture(Gdx.files.internal(path), true);
        texture.setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear);
        return texture;
    }

    private Texture createBlackPixel() {
        var pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.BLACK);
        pixmap.fill();
        var texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }
}
