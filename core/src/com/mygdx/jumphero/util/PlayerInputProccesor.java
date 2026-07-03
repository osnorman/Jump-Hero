package com.mygdx.jumphero.util;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.mygdx.jumphero.entities.Player;

import static com.mygdx.jumphero.util.Constants.MOVE_IMPULSE;

public class PlayerInputProccesor extends InputAdapter {

    private final Player player;

    public PlayerInputProccesor(Player player) {
        this.player = player;
    }

    @Override
    public boolean keyDown(int keycode) {
        switch (keycode) {
            case Input.Keys.SPACE:
                player.startCharge();
                return true;

            case Input.Keys.ESCAPE:
                Gdx.app.exit();
                return true;

            case Input.Keys.RIGHT:
                if (player.isGrounded()) {
                    player.setFacingRight(true);
                    player.setMoving(true, MOVE_IMPULSE);
                }
                return true;

            case Input.Keys.LEFT:
                if (player.isGrounded()) {
                    player.setFacingRight(false);
                    player.setMoving(true, -MOVE_IMPULSE);
                }
                return true;
        }

        return false;
    }

    @Override
    public boolean keyUp(int keycode) {
        switch (keycode) {
            case Input.Keys.SPACE:
                player.releaseJump();
                return true;

            case Input.Keys.RIGHT:
            case Input.Keys.LEFT:
                // Fall back to the other direction key if it is still held.
                if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) && player.isGrounded()) {
                    player.setFacingRight(true);
                    player.setMoving(true, MOVE_IMPULSE);
                } else if (Gdx.input.isKeyPressed(Input.Keys.LEFT) && player.isGrounded()) {
                    player.setFacingRight(false);
                    player.setMoving(true, -MOVE_IMPULSE);
                } else {
                    player.setMoving(false, 0);
                }
                return true;
        }

        return false;
    }

}
