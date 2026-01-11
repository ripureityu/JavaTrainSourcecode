package org.example;


import com.fasterxml.jackson.databind.ObjectMapper;
import io.javalin.Javalin;
import io.javalin.config.StaticFilesConfig;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.rendering.template.JavalinMustache;
import io.javalin.rendering.template.JavalinPebble;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.InputStream;

//TIP コードを<b>実行</b>するには、<shortcut actionId="Run"/> を押すか
// ガターの <icon src="AllIcons.Actions.Execute"/> アイコンをクリックします。
public class Main {
    static void main() throws IOException {
        //jsonfile読み込み
        ObjectMapper mapper = new ObjectMapper();
        InputStream jsondata = Main.class.getResourceAsStream("/crossing.json");
        Webapp.json = mapper.readValue(jsondata, JsonFileControl.class);



        //webアプリ起動
        Javalin app = Javalin.create( config -> {
            config.staticFiles.add("/static");
            config.fileRenderer(new JavalinPebble());
            config.http.maxRequestSize = 10L * 1024L * 1024L;

        });
        app.get("/",ImageHTML::index);
        app.get("/train",Webapp::train);
        app.get("/image/{crossingId}", Webapp::imageGet);
        app.post("/image/{crossingId}",Webapp::imagePost);
        app.ws("/crossing.json/{crossingId}", Webapp::crossingWithId);
        app.get("/ai",Webapp::ai);
        app.start(7070);

    }

}
