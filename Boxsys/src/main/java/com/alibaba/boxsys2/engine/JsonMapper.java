package com.taobao.tao.ju.boxsys2.engine;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * JSON Mapper
 *
 * @author chunyi.zhoucy
 */
public class JsonMapper {

    public static Map json2map(JSONObject object) throws JSONException {

        Map result = new HashMap();

        JSONArray names = object.names();
        if(names == null) {
            return result;
        }
        for (int i=0;i<names.length();i++) {
            Object data;
            String name = names.getString(i);
            Object value = object.get(name);
            if (value instanceof String) {

                data = value;

            } else if (value instanceof Number) {

                data = value;

            } else if (value instanceof JSONArray) {

                data = JsonMapper.json2List((JSONArray)value);

            } else if (value instanceof JSONObject) {

                data  = JsonMapper.json2map((JSONObject)value);

            } else {

                throw new JSONException("not support type");
            }

            result.put(name, data);
        }


        return result;
    }

    public static List json2List(JSONArray array) throws JSONException {

        List result = new ArrayList();

        for (int i=0;i<array.length();i++) {
            Object data;
            Object value = array.get(i);
            if (value instanceof String) {

                data = value;

            } else if (value instanceof Number) {

                data = value;

            } else if (value instanceof JSONArray) {

                data = JsonMapper.json2List((JSONArray)value);

            } else if (value instanceof JSONObject) {

                data  = JsonMapper.json2map((JSONObject)value);

            } else {

                throw new JSONException("not support type");
            }

            result.add(data);
        }


        return result;
    }
}
