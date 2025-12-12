package com.andmcadams.wikisync.dps.messages.response;

import com.andmcadams.wikisync.ws.messages.RequestType;
import lombok.Value;

@Value
public class UsernameChanged
{

	RequestType _wsType = RequestType.UsernameChanged;
	String username;

}
