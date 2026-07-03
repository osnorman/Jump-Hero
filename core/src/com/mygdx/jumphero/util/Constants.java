package com.mygdx.jumphero.util;

public class Constants {

    public static final float PPM = 50f;

    public static final int D_WIDTH = 560;
    public static final int D_HEIGHT = 320;

    // Physics runs at a fixed rate so the game behaves the same on every monitor.
    public static final float TIME_STEP = 1f / 60f;
    public static final float GRAVITY = -14f;

    public static final float PLAYER_FRICTION = 100f;
    public static final float GROUND_DAMPING = 20f;
    public static final float MOVE_IMPULSE = 2f;

    // Jump strength scales between MIN and MAX with how long SPACE is held.
    public static final float MAX_CHARGE_TIME = 1f;
    public static final float MIN_JUMP_X = 3f;
    public static final float MIN_JUMP_Y = 4f;
    public static final float MAX_JUMP_X = 5f;
    public static final float MAX_JUMP_Y = 8f;

    public static final String FOOT_SENSOR = "foot";

}
