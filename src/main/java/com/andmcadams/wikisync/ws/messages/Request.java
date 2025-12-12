package com.andmcadams.wikisync.ws.messages;

import lombok.Value;

@Value
public class Request
{
	RequestType _wsType;
	int sequenceId;
}
