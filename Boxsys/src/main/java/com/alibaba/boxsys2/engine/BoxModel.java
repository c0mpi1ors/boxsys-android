package com.taobao.tao.ju.boxsys2.engine;

import java.util.HashMap;
import java.util.Map;

/**
 * [name]
 * <p/>
 * [description]
 * <p/>
 * Created by chunyi.zhoucy on 14-4-24.
 */
public class BoxModel {

    // Box的名字，唯一区分一个BoxModel
    public String name = null;

    // Box的类型
    public String type = null;

    // Box对应数据里的相对位置
    public String map = null;

    // Box的宽度
    public double width = 0.0;

    // Box的高度
    public double height = 0.0;

    /**
     * 装载模型信息
     * 基本信息：
     * {
     *     "type":"xxx",
     *     "name":"xxx"
     * }
     * @param name 模板名字
     * @param modelMap 模板数据
     * @return 成功或失败
     */
    public boolean load(String name, Map modelMap) {

        try {
            // 增加版本管理
            if (!Version.verify(modelMap)) {
                return false;
            }

            this.name = name;

            this.map = BoxSys.getStringFromMap(modelMap, "map");

            Number nw = BoxSys.getNumberFromMap(modelMap, "width");
            if (nw!=null) {
                this.width = nw.doubleValue();
            }

            Number nh = BoxSys.getNumberFromMap(modelMap, "height");
            if (nh!=null) {
                this.height = nh.doubleValue();
            }

            return true;

        } catch (Exception e) {

            return false;
        }
    }
}
