package com.taobao.tao.ju.boxsys2.extension;

import com.taobao.tao.ju.boxsys2.engine.BoxModel;

import java.util.Map;

/**
 * [name]
 * <p/>
 * [description]
 * <p/>
 * Created by chunyi.zhoucy on 14-4-28.
 */
public class ZdqBoxModel extends BoxModel {
    //整点抢上边距
    public double marginTop = 0.0;
    //整点抢下边距
    public double marginBottom = 0.0;
    //TODO 背景url
    public String background;


    @Override
    public boolean load(String name, Map modelMap) {
        if (!super.load(name, modelMap)) return false;
        if(this.width == 0) {
            this.width = 320;
        }
        if(this.height == 0) {
            this.height = 235;
        }
        this.marginTop = getDouble(modelMap, "marginTop", 10);
        this.marginBottom = getDouble(modelMap, "marginBottom", 10);

        return true;
    }

    public double getDouble(Map modelMap, String name, double defaultValue) {
        Number nw = (Number) modelMap.get(name);
        if (nw != null) {
            return nw.doubleValue();
        } else {
            return defaultValue;
        }
    }
}
