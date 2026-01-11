package org.example;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * JSONファイルから踏切情報を読み込むためのルートクラスです。
 * */
public class JsonFileControl {

        @JsonProperty("crossing")
        public List<JsonFileCrossing> crossing;

}
