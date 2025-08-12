package com.selina.chatplatform.service;

import com.google.gson.Gson;
import com.selina.chatplatform.dto.HeartbeatMessage;
import jakarta.websocket.DecodeException;
import jakarta.websocket.Decoder;
import jakarta.websocket.EndpointConfig;

public class HeartbeatMessageDecode implements Decoder.Text<HeartbeatMessage> {
    @Override
    public HeartbeatMessage decode(String s) throws DecodeException {
        return new Gson().fromJson(s, HeartbeatMessage.class);
    }

    @Override
    public boolean willDecode(String s) {
        return s != null;
    }

    @Override
    public void init(EndpointConfig endpointConfig) {}

    @Override
    public void destroy() {}
}