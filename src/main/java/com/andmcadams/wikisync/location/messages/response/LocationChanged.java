package com.andmcadams.wikisync.location.messages.response;

import com.andmcadams.wikisync.location.LocationType;
import com.andmcadams.wikisync.ws.messages.RequestType;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@AllArgsConstructor
@SuperBuilder
public class LocationChanged {
    RequestType _wsType;
    LocationType _locationType;
    String _locationName;
    int x;
    int y;
}
