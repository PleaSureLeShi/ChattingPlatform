package com.selina.chatplatform.service;

import com.google.gson.Gson;
import com.selina.chatplatform.dto.HeartbeatMessage;
import jakarta.websocket.EncodeException;
import jakarta.websocket.Encoder;
import jakarta.websocket.EndpointConfig;

public class HeartbeatMessageEncode implements Encoder.Text<HeartbeatMessage> {
    @Override
    public String encode(HeartbeatMessage heartbeatMessage) throws EncodeException {
        return new Gson().toJson(heartbeatMessage);
    }

    @Override
    public void init(EndpointConfig endpointConfig) {}

    @Override
    public void destroy() {}
}