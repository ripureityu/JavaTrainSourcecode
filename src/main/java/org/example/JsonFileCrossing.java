package org.example;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * JSONファイル内の個々の踏切情報を表すクラスです。
 */
public class JsonFileCrossing {
    @JsonProperty("id")
    public String id;
    @JsonProperty("name")
    public String name;
    @JsonProperty("lat")
    public double lat;
    @JsonProperty("lon")
    public double lon;
}
