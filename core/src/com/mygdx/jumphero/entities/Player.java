package com.mygdx.jumphero.entities;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.physics.box2d.*;
import com.mygdx.jumphero.util.PlayerAnimations;

import static com.mygdx.jumphero.util.Constants.*;

public class Player extends Sprite {

    private final World world;
    private final Body player;
    private final PlayerAnimations playerAnimations;

    private float velocity = 0;
    private boolean isMoving = false;
    private boolean facingRight;

    // Grounded when the foot sensor overlaps at least one platform fixture.
    private int groundContacts = 0;

    private boolean isCharging = false;
    private float chargeTime = 0f;

    private float stateTime;

    public Player(World world) {
        this.world = world;
        this.stateTime = 0f;
        player = createPlayer();
        facingRight = true;

        this.playerAnimations = new PlayerAnimations();
    }

    @Override
    public void draw(Batch batch) {
        boolean showRunning = isMoving && !isCharging && isGrounded();
        TextureRegion temp = playerAnimations.getTexureFrame(stateTime, facingRight, showRunning);
        batch.draw(temp, getBodyX(), getBodyY(), temp.getRegionWidth() / PPM, temp.getRegionHeight() / PPM);
    }

    public Body createPlayer() {
        Body pbody;
        BodyDef bdef = new BodyDef();
        bdef.type = BodyDef.BodyType.DynamicBody;
        bdef.position.set(70.0f / PPM, 80f / PPM);
        bdef.fixedRotation = true;

        pbody = this.world.createBody(bdef);
        pbody.setUserData(this);

        PolygonShape shape = new PolygonShape();
        shape.setAsBox((16f / 2f) / PPM, (16f / 2f) / PPM);
        FixtureDef fdef = new FixtureDef();
        fdef.shape = shape;
        fdef.friction = PLAYER_FRICTION;
        pbody.createFixture(fdef);
        shape.dispose();

        // Thin sensor under the feet; the contact listener counts what it touches.
        PolygonShape footShape = new PolygonShape();
        footShape.setAsBox((12f / 2f) / PPM, (4f / 2f) / PPM, new com.badlogic.gdx.math.Vector2(0, -8f / PPM), 0);
        FixtureDef footDef = new FixtureDef();
        footDef.shape = footShape;
        footDef.isSensor = true;
        pbody.createFixture(footDef).setUserData(FOOT_SENSOR);
        footShape.dispose();

        return pbody;
    }

    public void update(float dt) {
        stateTime += dt;

        if (isCharging) {
            chargeTime = Math.min(chargeTime + dt, MAX_CHARGE_TIME);
        } else if (isMoving && isGrounded()) {
            player.applyLinearImpulse(velocity, 0, getBodyX(), getBodyY(), true);
        }
    }

    public void startCharge() {
        if (isGrounded() && !isCharging) {
            isCharging = true;
            chargeTime = 0f;
        }
    }

    public void releaseJump() {
        if (!isCharging)
            return;
        isCharging = false;

        if (!isGrounded())
            return;

        float t = chargeTime / MAX_CHARGE_TIME;
        float x = MathUtils.lerp(MIN_JUMP_X, MAX_JUMP_X, t);
        float y = MathUtils.lerp(MIN_JUMP_Y, MAX_JUMP_Y, t);
        player.applyLinearImpulse(facingRight ? x : -x, y, getBodyX(), getBodyY(), true);
    }

    public void setMoving(boolean moving, float velocity) {
        this.isMoving = moving;
        this.velocity = velocity;
    }

    public void slopeLeftGlide() {
        player.setLinearVelocity(4.0f, 0f);
    }

    public void slopeRightGlide() {
        player.setLinearVelocity(-4.0f, 0f);
    }

    public void beginGroundContact() {
        groundContacts++;
        player.setLinearDamping(GROUND_DAMPING);
    }

    public void endGroundContact() {
        groundContacts = Math.max(0, groundContacts - 1);
        if (groundContacts == 0) {
            player.setLinearDamping(0);
        }
    }

    public boolean isGrounded() {
        return groundContacts > 0;
    }

    public boolean isCharging() {
        return isCharging;
    }

    public float getChargePercent() {
        return chargeTime / MAX_CHARGE_TIME;
    }

    public boolean isFacingRight() {
        return facingRight;
    }

    public Body getPlayerBody() {
        return player;
    }

    public void setFacingRight(boolean facingRight) {
        this.facingRight = facingRight;
    }

    public float getBodyX() {
        return player.getPosition().x - 32 / PPM;
    }

    public float getBodyY() {
        return player.getPosition().y - 25 / PPM;
    }

    public float getActualBodyY() {
        return player.getPosition().y - 8 / PPM;
    }

    public float getActualBodyX() {
        return player.getPosition().x - 8 / PPM;
    }

    public void dispose() {
        playerAnimations.dispose();
    }

}
