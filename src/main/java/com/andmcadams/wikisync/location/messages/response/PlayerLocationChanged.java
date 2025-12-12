package com.andmcadams.wikisync.location.messages.response;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.Value;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
public class PlayerLocationChanged extends LocationChanged {
}
