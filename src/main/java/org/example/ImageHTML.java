package org.example;


import org.jetbrains.annotations.NotNull;
import io.javalin.http.Context;

public class ImageHTML {
    public  static void index(@NotNull Context ctx){
        ctx.render("index.html");

    }

}
