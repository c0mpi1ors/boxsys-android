package com.taobao.tao.ju.boxsys2.engine;

import java.util.Map;

/**
 * [name] 版本控制
 * <p/>
 * [description] 用于版本控制。从目前的情况看，不同的app版本，需要有版本控制，才能保证正常的显示。否则无法保证向下和向上兼容。
 * <p/>
 * Created by chunyi.zhoucy on 14-4-10.
 */
public class Version {

    /**
     * 验证数据是否是符合版本要求的
     * @param dic 字典数据
     * @return
     */
    static boolean verify(Map dic) {

        int version = BoxSys.version;

        try {

            Map map = BoxSys.getMapFromMap(dic, "version");
            if (map == null) {
                // 如果没有指定版本，就是表示版本OK的
                return true;
            }

            Number min = BoxSys.getNumberFromMap(dic, "min");
            if (min != null) {
                // 如果最小版本大于当前版本，表示版本不可用
                if(min.intValue()>version) {
                    return false;
                }
            }

            Number max = BoxSys.getNumberFromMap(dic, "max");
            if (max != null) {
                // 如果最大版本小于当前版本，表示版本不可用
                if(max.intValue()<version) {
                    return false;
                }
            }

        } catch (Exception e) {

            return false;
        }

        return true;
    }
}

