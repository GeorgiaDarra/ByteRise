package com.byterise.common;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public final class HttpUtil{

    private HttpUtil(){};

    public static String readBody(HttpExchange ex) throws IOException{
        byte[]a=ex.getRequestBody().readAllBytes();
        return new String(a, StandardCharsets.UTF_8);
    }

    public static void sendJson(HttpExchange ex, int s, Object b) throws IOException{
        byte[]a=Json.toJson(b).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json");
        ex.sendResponseHeaders(s, a.length);
        try (OutputStream o = ex.getResponseBody()){
            o.write(a);
        }
    }
    public static void sendError(HttpExchange ex, ErrorCode code, String message) throws IOException {
        sendJson(ex, code.getStatus(), new ErrorResponse(code.name(), message));
    }
    public static void sendError(HttpExchange ex, ErrorCode code) throws IOException{
        sendError(ex, code, code.getDescription());
    }

}