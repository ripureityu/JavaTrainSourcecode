package org.example;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.javalin.http.Context;
import io.javalin.websocket.*;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Webapp {
    public static JsonFileControl json;
    public static ObjectMapper mapper = new ObjectMapper();

    public static void ai(@NotNull Context context) {

    }


    public static class TrainResponse {
        @JsonProperty("crossing")
        public List<TrainResponseCrossing> crossing;
    }

    public static class TrainResponseCrossing {
        @JsonProperty("id")
        public String id;
        @JsonProperty("name")
        public String name;
        @JsonProperty("distance")
        public double distance;

    }

    //map:dict{}
    static Map<String, WsConnectContext> map = new HashMap<>();


    public static void train(@NotNull Context ctx) throws JsonProcessingException {
        double lat = ctx.queryParamAsClass("lat", Double.class).get();
        double lon = ctx.queryParamAsClass("lon", Double.class).get();
        double threshold = ctx.queryParamAsClass("threshold", Double.class).getOrDefault(50.0);

        List<TrainResponseCrossing> retList = new ArrayList<>();
        //for : = inの意味
        for (JsonFileCrossing crossing : json.crossing) {
            double distance = SIS.calculateDistance(lat, lon, crossing.lat, crossing.lon);
            if (distance < threshold) {
                WsConnectContext wsConnectContext = map.get(crossing.id);

                if (wsConnectContext != null) {
                    //写真リクエスト
                    wsConnectContext.send("get");
                }

                TrainResponseCrossing trainResponseCrossing = new TrainResponseCrossing();
                trainResponseCrossing.id = crossing.id;
                trainResponseCrossing.name = crossing.name;
                trainResponseCrossing.distance = distance;

                retList.add(trainResponseCrossing);
            }
        }
        TrainResponse crossing = new TrainResponse();
        crossing.crossing = retList;
        byte[] retval = mapper.writeValueAsBytes(crossing);
        ctx.status(200);
        ctx.result(retval);
    }

    //{"crossing":[{"id":"0","name":"下菅谷えき","distance":distance}]}
    static Map<String, byte[]> mapImage = new HashMap<>();

    /// image/{crossingId}
    public static void imageGet(@NotNull Context context) {
        String crossingId = context.pathParam("crossingId");
        byte[] image = mapImage.get(crossingId);
        if (image != null) {
            context.status(200);
            context.result(image);
        } else {
            context.status(404);
            context.result("Not found");
        }
    }

    public static void imagePost(@NotNull Context context) {
        String crossingId = context.pathParam("crossingId");
        byte[] image=context.bodyAsBytes();
        mapImage.put(crossingId, image);
        context.status(200);
        context.result("OK");
    }

    //crossing.json/{crossing_id}
    public static void crossingWithId(@NotNull WsConfig wsConfig) {
        wsConfig.onConnect(Webapp::crossingWithIdConnect);
        wsConfig.onBinaryMessage(Webapp::crossingWithIdMessage);
        wsConfig.onClose(Webapp::crossingWithIdClose);


    }

    public static void crossingWithIdConnect(@NotNull WsConnectContext wsConnectContext) {
        String crossingId = wsConnectContext.pathParam("crossingId");
        map.put(crossingId, wsConnectContext);
        System.out.println("connect");
    }

    public static void crossingWithIdMessage(@NotNull WsBinaryMessageContext wsBinaryMessageContext) {
        String crossingId = wsBinaryMessageContext.pathParam("crossingId");
        System.out.println("message:" + crossingId);

    }


    public static void crossingWithIdClose(@NotNull WsCloseContext wsCloseContext) {
        String crossingId = wsCloseContext.pathParam("crossingId");
        System.out.println("Close:" + crossingId);

    }

    public static void crossingError(@NotNull WsErrorContext wsErrorContext) {
        String crossingId = wsErrorContext.pathParam("crossingId");
        System.out.println("Error:" + crossingId);
        wsErrorContext.error().printStackTrace();
    }
}


