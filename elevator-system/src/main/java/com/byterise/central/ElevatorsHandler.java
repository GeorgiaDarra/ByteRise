package com.byterise.central;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import com.byterise.common.ErrorCode;
import com.byterise.common.HttpStatus;
import com.byterise.common.HttpUtil;

public class ElevatorsHandler implements HttpHandler{
    private final CentralService s;
    public ElevatorsHandler(CentralService s){
        this.s = s;
    }

    @Override
    public void handle(HttpExchange ex) throws IOException{
        if(!"GET".equals(ex.getRequestMethod())){
            HttpUtil.sendError(ex, ErrorCode.INVALID_REQUEST,"Μόνο GET");
            return;
        }
        try{
            HttpUtil.sendJson(ex, HttpStatus.OK, s.elevators());
        }catch (ElevatorUnreachableException e){
            HttpUtil.sendError(ex, ErrorCode.ELEVATOR_UNREACHABLE, e.getMessage());
        }
    }
}