package com.andmcadams.wikisync.location.messages.response;

import com.andmcadams.wikisync.location.BoatType;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
public class BoatLocationChanged extends LocationChanged
{
    private BoatType _boatType;
}
