package com.andmcadams.wikisync.location;

import com.andmcadams.wikisync.dps.messages.response.UsernameChanged;
import com.andmcadams.wikisync.location.messages.response.BoatLocationChanged;
import com.andmcadams.wikisync.location.messages.response.LocationChanged;
import com.andmcadams.wikisync.location.messages.response.PlayerLocationChanged;
import com.andmcadams.wikisync.ws.messages.RequestType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Player;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.GameTick;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.Objects;

@Slf4j
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class LocationDataFetcher
{

    private final Client client;
    private final EventBus eventBus;
    private WorldPoint playerWorldPoint;
    private WorldPoint activeBoatWorldPoint;
    private WorldPoint[] boatWorldPoints = new WorldPoint[5];
    private boolean haveLoggedUnchanged = false;
    private String username;

    @Subscribe
    public void onGameTick(GameTick e)
    {
        if (client.getGameState() != GameState.LOGGED_IN)
        {
            return;
        }

        checkUsername();
        getLocation();
    }

    private void getLocation() {
        WorldPoint newWorldPoint = null;
        LocalPoint newLocalPoint = null;
        WorldView playerWorldView = client.getLocalPlayer().getWorldView();
        boolean onBoat = false;

        // On a boat
        if (!playerWorldView.isTopLevel() && playerWorldView.getId() != -1) {
             newLocalPoint = client.getTopLevelWorldView()
                     .worldEntities()
                     .byIndex(playerWorldView.getId())
                     .transformToMainWorld(client.getLocalPlayer().getLocalLocation());
             onBoat = true;
        }
        // On top-level worldview
        else
        {
            newLocalPoint = client.getLocalPlayer().getLocalLocation();
        }

        if (newLocalPoint == null) {
            log.debug("New world point is null, last=[{},{}]", playerWorldPoint.getX(), playerWorldPoint.getY());
            haveLoggedUnchanged = false;
            return;
        }

        newWorldPoint = WorldPoint.fromLocal(client, newLocalPoint);

        if (hasChanged(newWorldPoint)) {
            this.playerWorldPoint = newWorldPoint;
            LocationType locationType = onBoat ? LocationType.Boat : LocationType.Player;

            if (!onBoat) {
                eventBus.post(PlayerLocationChanged.builder()
                        ._locationType(locationType)
                        ._locationName(username)
                        .x(playerWorldPoint.getX())
                        .y(playerWorldPoint.getY())
                        ._wsType(RequestType.LocationChanged)
                        .build());
            } else {
                BoatType bt = BoatType.Skiff;
                eventBus.post(BoatLocationChanged.builder()
                        ._locationType(locationType)
                        ._locationName("Test Ship Name")
                        .x(playerWorldPoint.getX())
                        .y(playerWorldPoint.getY())
                        ._wsType(RequestType.LocationChanged)
                        ._boatType(bt)
                        .build());
            }
            haveLoggedUnchanged = false;
        }
    }

    private void checkUsername()
    {
        String currentName = null;
        if (client.getGameState() == GameState.LOGGED_IN)
        {
            Player p = client.getLocalPlayer();
            if (p != null)
            {
                currentName = p.getName();
            }
        }

        if (!Objects.equals(this.username, currentName))
        {
            log.debug("WS player name changed prev=[{}] next=[{}]", this.username, currentName);
            this.username = currentName;
            eventBus.post(new UsernameChanged(this.username));
        }
    }

    private boolean hasChanged(WorldPoint newWorldPoint) {
        if (Objects.equals(playerWorldPoint, newWorldPoint)) {
            if (!haveLoggedUnchanged) {
                log.debug("New world points are the same");
                haveLoggedUnchanged = true;
            }
            return false;
        }

        if (playerWorldPoint == null) {
            log.debug("Old world location is null, next=[{},{}]", newWorldPoint.getX(), newWorldPoint.getY());
        }
        else {
            log.debug("Current world location changed prev= [{},{}], next=[{},{}]", playerWorldPoint.getX(), playerWorldPoint.getY(), newWorldPoint.getX(), newWorldPoint.getY());
        }

        haveLoggedUnchanged = false;
        return true;
    }
}
