package com.taobao.tao.ju.boxsys2.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 列表元素模型定义
 * <p/>
 * 定义了一个包含子模型的列表
 * <p/>
 * Created by chunyi.zhoucy on 14-4-24.
 */
public class ListBoxModel extends BoxModel {

    /**
     * 定义了于BoxModel的关系
     *
     */
    public class RelativeBoxModel {

    }

    // 子类的列表
    public List<RelativeBoxModel> subBoxModelList = new ArrayList<RelativeBoxModel>();

    @Override
    public boolean load(String name, Map modelMap) {
        /**
         * 调用基类里的装载函数
         */
        if (!super.load(name, modelMap)) return false;

        try {
            List arr = BoxSys.getListFromMap(modelMap, "blocks");
            if (arr == null) {
                return false;
            }
            int index = 0;
            for (Map itemMap : (List<Map>)arr) {

                if (!(itemMap instanceof Map)) continue;

                RelativeBoxModel relative = loadItem(index, itemMap);
                if (relative!=null) {
                    subBoxModelList.add(relative);
                }

                index ++;
            }
        } catch (Exception e) {
            return false;
        }

        return true;
    }

    /**
     * 装载每条配置关系，需要子类override。
     * @param  index 子box model中的序号
     * @param itemMap 子box model的对应配置
     * @return
     */
    protected RelativeBoxModel loadItem(int index, Map itemMap) {

        return null;
    }
}
