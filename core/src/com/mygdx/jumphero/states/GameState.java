package com.mygdx.jumphero.states;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.mygdx.jumphero.JumpHero;
import com.mygdx.jumphero.entities.Player;
import com.mygdx.jumphero.managers.B2dContactListener;
import com.mygdx.jumphero.managers.GameStateManager;
import com.mygdx.jumphero.managers.State;
import com.mygdx.jumphero.renderers.StageRenderer;
import com.mygdx.jumphero.util.PlayerInputProccesor;

import static com.mygdx.jumphero.util.Constants.*;

public class GameState extends State {

    private final World world;
    private final Box2DDebugRenderer b2dr;
    private final Player player;
    private final StageRenderer stageRenderer;
    private final ShapeRenderer shapeRenderer;

    // Accumulates frame time so physics always steps at TIME_STEP.
    private float accumulator = 0;

    public GameState(GameStateManager gsm) {
        super(gsm);
        this.world = new World(new Vector2(0, GRAVITY), false);
        this.world.setContactListener(new B2dContactListener());
        b2dr = new Box2DDebugRenderer();
        b2dr.setDrawBodies(false);
        player = new Player(this.world);
        shapeRenderer = new ShapeRenderer();

        cam.setToOrtho(false, D_WIDTH / PPM, D_HEIGHT / PPM);

        this.stageRenderer = new StageRenderer(this.world, this.cam, this.player);

        Gdx.input.setInputProcessor(new PlayerInputProccesor(this.player));
    }


    @Override
    public void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            this.gsm.push(new RandomState(this.gsm));
        }
    }

    @Override
    public void update(float dt) {
        handleInput();

        // Cap dt so a long freeze (breakpoint, window drag) can't cause a physics spiral.
        accumulator += Math.min(dt, 0.25f);
        while (accumulator >= TIME_STEP) {
            player.update(TIME_STEP);
            world.step(TIME_STEP, 6, 2);
            accumulator -= TIME_STEP;
        }
    }

    @Override
    public void render(SpriteBatch sb) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        cam.update();

        JumpHero.viewport.apply();
        this.stageRenderer.render();
        b2dr.render(world, cam.combined);

        sb.setProjectionMatrix(cam.combined);
        sb.begin();
        player.draw(sb);
        sb.end();

        if (player.isCharging()) {
            drawChargeBar();
        }
    }

    private void drawChargeBar() {
        float width = 20 / PPM;
        float height = 3 / PPM;
        float x = player.getActualBodyX() - 2 / PPM;
        float y = player.getActualBodyY() + 20 / PPM;
        float fill = player.getChargePercent();

        shapeRenderer.setProjectionMatrix(cam.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.2f, 0.2f, 0.2f, 1f);
        shapeRenderer.rect(x, y, width, height);
        shapeRenderer.setColor(fill, 1f - fill, 0f, 1f);
        shapeRenderer.rect(x, y, width * fill, height);
        shapeRenderer.end();
    }

    @Override
    public void dispose() {
        b2dr.dispose();
        world.dispose();
        player.dispose();
        stageRenderer.dispose();
        shapeRenderer.dispose();
    }

}
