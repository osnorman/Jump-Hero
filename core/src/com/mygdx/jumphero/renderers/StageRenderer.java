package com.mygdx.jumphero.renderers;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.physics.box2d.World;
import com.mygdx.jumphero.entities.Player;
import com.mygdx.jumphero.util.TiledObjectUtil;

import static com.mygdx.jumphero.util.Constants.*;

public class StageRenderer {

    private static final float CAMERA_LERP = 0.15f;

    private final OrthogonalTiledMapRendererBleeding tiledMapRenderer;
    private final TiledMap tiledMap;
    private final OrthographicCamera camera;
    private final Player player;

    public StageRenderer(World world, OrthographicCamera camera, Player player) {
        this.player = player;
        this.camera = camera;
        this.tiledMap = new TmxMapLoader().load("fullmap.tmx");
        this.tiledMapRenderer = new OrthogonalTiledMapRendererBleeding(tiledMap, 1f / PPM);

        TiledObjectUtil.parseTiledObjectLayer(world, tiledMap.getLayers().get("platform").getObjects(), "platform");
        TiledObjectUtil.parseTiledObjectLayer(world, tiledMap.getLayers().get("walls").getObjects(), "walls");
        TiledObjectUtil.parseTiledObjectLayer(world, tiledMap.getLayers().get("slope-left").getObjects(), "slope-left");
        TiledObjectUtil.parseTiledObjectLayer(world, tiledMap.getLayers().get("slope-right").getObjects(), "slope-right");
    }

    public void render() {
        // Each map "screen" is one viewport tall; ease the camera toward the
        // center of whichever screen the player is on.
        float screenHeight = D_HEIGHT / PPM;
        int screen = Math.max(0, (int) Math.floor(player.getActualBodyY() / screenHeight));
        float targetY = screen * screenHeight + screenHeight / 2f;

        camera.position.y = MathUtils.lerp(camera.position.y, targetY, CAMERA_LERP);
        camera.update();

        this.tiledMapRenderer.setView(camera);
        tiledMapRenderer.render();
    }

    public void dispose() {
        tiledMapRenderer.dispose();
        tiledMap.dispose();
    }

}
