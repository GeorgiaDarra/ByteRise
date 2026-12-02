package com.byterise.central;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;
import com.byterise.common.CallRequest;
import com.byterise.common.CallResponse;
import com.byterise.common.ErrorCode;
import com.byterise.common.HttpStatus;
import com.byterise.common.HttpUtil;
import com.byterise.common.Json;

public class CallsHandler implements HttpHandler {
    private final CentralService par;
    private final int floors;
    private final AtomicInteger callCounter = new AtomicInteger(0);

    public CallsHandler(CentralService par, int floors) {
        this.par = par;
        this.floors = floors;
    }

    public void handle(HttpExchange ex) throws IOException {
        if (!"POST".equals(ex.getRequestMethod())) {
            HttpUtil.sendError(ex, ErrorCode.INVALID_REQUEST);
            return;
        }
        CallRequest request;
        try {
            request = Json.fromJson(HttpUtil.readBody(ex), CallRequest.class);
        } catch (IllegalArgumentException e) {
            HttpUtil.sendError(ex, ErrorCode.INVALID_REQUEST, e.getMessage());
            return;
        }
        if (request == null) {
            HttpUtil.sendError(ex, ErrorCode.INVALID_REQUEST);
            return;
        }
        int from = request.getFromFloor();
        int to = request.getToFloor();
        if (from < 0 || to < 0) {
            HttpUtil.sendError(ex, ErrorCode.FLOOR_OUT_OF_RANGE);
            return;
        } else if (from >= floors || to >= floors) {
            HttpUtil.sendError(ex, ErrorCode.FLOOR_OUT_OF_RANGE);
            return;
        } else if (from == to) {
            HttpUtil.sendError(ex, ErrorCode.SAME_FLOOR);
            return;
        }

        int callId = callCounter.incrementAndGet();
        try {
            String elevator = par.assign(callId, from, to);
            HttpUtil.sendJson(ex, HttpStatus.CREATED, new CallResponse(callId, elevator));
        } catch (NoElevatorAvailableException e) {
            HttpUtil.sendError(ex, ErrorCode.NO_ELEVATOR_AVAILABLE, e.getMessage());
        } catch (ElevatorUnreachableException e) {
            HttpUtil.sendError(ex, ErrorCode.ELEVATOR_UNREACHABLE, e.getMessage());
        }
    }
}
