package com.mygdx.jumphero.managers;

import com.badlogic.gdx.physics.box2d.*;
import com.mygdx.jumphero.entities.Player;

import static com.mygdx.jumphero.util.Constants.FOOT_SENSOR;

public class B2dContactListener implements ContactListener {

    @Override
    public void beginContact(Contact contact) {
        Fixture foot = getFootSensor(contact);
        if (foot != null) {
            Fixture other = getOther(contact, foot);
            if ("platform".equals(other.getBody().getUserData())) {
                getPlayer(foot).beginGroundContact();
            }
            return;
        }

        Player player = getContactPlayer(contact);
        if (player == null)
            return;

        Object otherData = getOther(contact, playerFixture(contact)).getBody().getUserData();
        if ("slope-left".equals(otherData)) {
            player.slopeLeftGlide();
        } else if ("slope-right".equals(otherData)) {
            player.slopeRightGlide();
        }
    }

    @Override
    public void endContact(Contact contact) {
        Fixture foot = getFootSensor(contact);
        if (foot != null) {
            Fixture other = getOther(contact, foot);
            if ("platform".equals(other.getBody().getUserData())) {
                getPlayer(foot).endGroundContact();
            }
        }
    }

    private Fixture getFootSensor(Contact contact) {
        if (FOOT_SENSOR.equals(contact.getFixtureA().getUserData()))
            return contact.getFixtureA();
        if (FOOT_SENSOR.equals(contact.getFixtureB().getUserData()))
            return contact.getFixtureB();
        return null;
    }

    private Fixture playerFixture(Contact contact) {
        if (contact.getFixtureA().getBody().getUserData() instanceof Player)
            return contact.getFixtureA();
        if (contact.getFixtureB().getBody().getUserData() instanceof Player)
            return contact.getFixtureB();
        return null;
    }

    private Player getContactPlayer(Contact contact) {
        Fixture fixture = playerFixture(contact);
        return fixture == null ? null : getPlayer(fixture);
    }

    private Player getPlayer(Fixture fixture) {
        return (Player) fixture.getBody().getUserData();
    }

    private Fixture getOther(Contact contact, Fixture fixture) {
        return contact.getFixtureA() == fixture ? contact.getFixtureB() : contact.getFixtureA();
    }

    @Override
    public void preSolve(Contact contact, Manifold oldManifold) {

    }

    @Override
    public void postSolve(Contact contact, ContactImpulse impulse) {

    }
}
