package org.example;

import org.bytedeco.javacpp.Loader;
import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.opencv_java;
import org.eclipse.jetty.websocket.api.RemoteEndpoint;
import org.eclipse.jetty.websocket.api.Session;
import org.eclipse.jetty.websocket.api.WebSocketListener;
import org.eclipse.jetty.websocket.api.WriteCallback;
import org.eclipse.jetty.websocket.client.WebSocketClient;
import org.opencv.core.MatOfByte;
import org.opencv.highgui.HighGui;
import info.repy.java.yolo11.Camera;
import org.opencv.imgcodecs.Imgcodecs;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;

//TIP コードを<b>実行</b>するには、<shortcut actionId="Run"/> を押すか
// ガターの <icon src="AllIcons.Actions.Execute"/> アイコンをクリックします。
public class Main {
    static void main() throws Exception {
        Loader.load(opencv_java.class);


        WebSocketClient webSocketClient = new WebSocketClient();
        webSocketClient.start();
        WebSocketListener clientEndPoint = new WebSocketListener(){

            private Session session;

            @Override
            public void onWebSocketConnect(Session session)
            {
                // The WebSocket connection is established.

                // Store the session to be able to send data to the remote peer.
                this.session = session;

                // You may configure the session.
                session.setMaxTextMessageSize(16 * 1024);

                // You may immediately send a message to the remote peer.
                session.getRemote().sendString("connected", WriteCallback.NOOP);
            }

            @Override
            public void onWebSocketClose(int statusCode, String reason)
            {
                // The WebSocket connection is closed.

                // You may dispose resources.
            }

            @Override
            public void onWebSocketError(Throwable cause)
            {
                // The WebSocket connection failed.

                // You may log the error.
                cause.printStackTrace();

                // You may dispose resources.
            }

            private Camera cam = new Camera();

            @Override
            public void onWebSocketText(String message)
            {
                if (message.equals("get")){
                    try {
                        org.opencv.core.Mat image = cam.getImage();
                        MatOfByte buf = new MatOfByte();
                        Imgcodecs.imencode(".png",image,buf);
                        var client = HttpClient.newHttpClient();
                        //nameキーを受け取ってString生成
                        var req = HttpRequest.newBuilder()
                                .uri(URI.create("http://localhost:7070/image/0"))
                                .header("Content-Type","image/png")
                                .POST(HttpRequest.BodyPublishers.ofByteArray(buf.toArray()))
                                .build();
                        HttpResponse<String> res = null;
                        res = client.send(req, HttpResponse.BodyHandlers.ofString());
                        System.out.println(res.body());
                        image.release();
                    } catch (IOException | InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
            }

            @Override
            public void onWebSocketBinary(byte[] payload, int offset, int length)
            {
                // A WebSocket binary message is received.

                // Save only PNG images.
                byte[] pngBytes = new byte[]{(byte)0x89, 'P', 'N', 'G'};
                for (int i = 0; i < pngBytes.length; ++i)
                {
                    if (pngBytes[i] != payload[offset + i])
                        return;
                }
            }
        };
        URI serverURI = URI.create("ws://localhost:7070/crossing.json/0");
        CompletableFuture<Session> clientSessionPromise = webSocketClient.connect(clientEndPoint,serverURI);
        Session client = clientSessionPromise.get();
        while(true){
            client.getRemote().sendString("a");
            Thread.sleep(1000);
        }







    }
}
