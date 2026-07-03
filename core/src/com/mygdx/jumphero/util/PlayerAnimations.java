package com.mygdx.jumphero.util;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class PlayerAnimations {

    private Animation<TextureRegion> runRightAnimation;
    private Animation<TextureRegion> runLeftAnimation;
    private Animation<TextureRegion> idleRightAnimation;
    private Animation<TextureRegion> idleLeftAnimation;
    private final Texture animationSheet;
    private final TextureRegion[][] sheetRegions;

    public PlayerAnimations() {
        this.animationSheet = new Texture(Gdx.files.internal("player_animation_sheet.png"));
        this.sheetRegions = TextureRegion.split(animationSheet,
                animationSheet.getWidth() / 8,
                animationSheet.getHeight() / 8);

        loadRunningLeftAnimation();
        loadRunningRightAnimation();
        loadIdleRightAnimation();
        loadIdleLeftAnimation();
    }

    private void loadRunningLeftAnimation() {
        this.runLeftAnimation = new Animation<TextureRegion>(0.1f, copyRow(1, 8, true));
    }

    private void loadRunningRightAnimation() {
        this.runRightAnimation = new Animation<TextureRegion>(0.1f, copyRow(1, 8, false));
    }

    private void loadIdleRightAnimation() {
        this.idleRightAnimation = new Animation<TextureRegion>(0.1f, copyRow(0, 5, false));
    }

    private void loadIdleLeftAnimation() {
        this.idleLeftAnimation = new Animation<TextureRegion>(0.1f, copyRow(0, 5, true));
    }

    // Copies frames so flipping one animation does not affect the others.
    private TextureRegion[] copyRow(int row, int frameCount, boolean flip) {
        TextureRegion[] frames = new TextureRegion[frameCount];
        for (int i = 0; i < frameCount; i++) {
            frames[i] = new TextureRegion(sheetRegions[row][i]);
            if (flip) {
                frames[i].flip(true, false);
            }
        }
        return frames;
    }

    public TextureRegion getTexureFrame(float stateTime, boolean isFacingRight, boolean isMoving) {
        if (isFacingRight && isMoving) {
            return runRightAnimation.getKeyFrame(stateTime, true);
        } else if (!isFacingRight && isMoving) {
            return runLeftAnimation.getKeyFrame(stateTime, true);
        } else if (isFacingRight){
            return idleRightAnimation.getKeyFrame(stateTime, true);
        } else {
            return idleLeftAnimation.getKeyFrame(stateTime, true);
        }
    }

    public void dispose() {
        animationSheet.dispose();
    }

}
