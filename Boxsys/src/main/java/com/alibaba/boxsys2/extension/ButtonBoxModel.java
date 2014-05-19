package com.taobao.tao.ju.boxsys2.extension;

import com.taobao.tao.ju.boxsys2.engine.BoxModel;
import com.taobao.tao.ju.boxsys2.engine.BoxSys;

import java.util.Map;

/**
 * ButtonBoxModel
 * <p/>
 * 按钮模型
 * 提供按钮显示元素配置内容
 * 注意，配置的大部分都是字段名，少量是字段值。
 * 字段名是用来从数据中抽取时使用，字段值是直接定义值进去。
 * <p/>
 * Created by chunyi.zhoucy on 14-4-24.
 */
public class ButtonBoxModel extends BoxModel {

    // 按钮图片的字段名
    public String imageURL = null;

    // 配置HTML的URL的字段名。如果设置了，则会跳转到HTML。
    public String htmlURL = null;

    // 配置native跳转的URL的字段名。如果设置了，则会跳转到native页面。
    public String nativeURL = null;

    // 埋点的ID，这个是仅有的定义值
    public String trackId = null;

    // 埋点的值的字段名
    public String trackName = null;

    @Override
    public boolean load(String name, Map modelMap) {

        if (!super.load(name, modelMap)) return false;

        imageURL = BoxSys.getStringFromMap(modelMap, "imageURL");

        htmlURL = BoxSys.getStringFromMap(modelMap, "htmlURL");

        nativeURL = BoxSys.getStringFromMap(modelMap, "androidURL");

        trackId = BoxSys.getStringFromMap(modelMap, "trackId");

        trackName = BoxSys.getStringFromMap(modelMap, "trackName");

        return true;
    }
}
