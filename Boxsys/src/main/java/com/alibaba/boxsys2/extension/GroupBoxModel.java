package com.taobao.tao.ju.boxsys2.extension;

import com.taobao.tao.ju.boxsys2.engine.BoxModel;
import com.taobao.tao.ju.boxsys2.engine.BoxSys;
import com.taobao.tao.ju.boxsys2.engine.EBoxExtend;
import com.taobao.tao.ju.boxsys2.engine.ListBoxModel;

import java.util.List;
import java.util.Map;

/**
 * 组显示元素模型定义
 * <p/>
 * 定义了一组相对位置布局的元素关系
 * <p/>
 * Created by chunyi.zhoucy on 14-4-24.
 */
public class GroupBoxModel extends ListBoxModel {

    // 扩展类型
    protected EBoxExtend boxExtend;

    public class RelativeBoxModel extends ListBoxModel.RelativeBoxModel {

        BoxModel model; // 模板

        String map; // 映射名，到数据的映射关系

        double x; // x坐标

        double y; // y坐标

        double width; // 宽度

        double height; // 高度

        Map parameters; // 设置值
    }

    @Override
    public boolean load(String name, Map modelMap) {

        if (!super.load(name, modelMap)) return false;

        this.boxExtend = EBoxExtend.ExtendHeight;
        String strExtend = BoxSys.getStringFromMap(modelMap, "extend");
        if (strExtend!=null) {
            if (strExtend.equalsIgnoreCase("none")) {
                this.boxExtend = EBoxExtend.ExtendNone;
            } else if (strExtend.equalsIgnoreCase("width")) {
                this.boxExtend = EBoxExtend.ExtendWidth;
            } else if (strExtend.equalsIgnoreCase("height")) {
                this.boxExtend = EBoxExtend.ExtendHeight;
            } else if (strExtend.equalsIgnoreCase("both")) {
                this.boxExtend = EBoxExtend.ExtendBoth;
            }
        }

        return true;
    }

    /**
     * {
     *     "name":"image",
     *     "map":"1",
     *     "position":[10,10,300,220]
     * }
     *
     * @param itemMap
     * @return
     */
    @Override
    protected RelativeBoxModel loadItem(int index, Map itemMap) {

        RelativeBoxModel relative = new RelativeBoxModel();

        String name = BoxSys.getStringFromMap(itemMap,"name");
        relative.model = BoxSys.getBoxModel(name);
        if (relative.model == null) {
            return null;
        }

        relative.map = BoxSys.getStringFromMap(itemMap,"map");

        relative.parameters = BoxSys.getMapFromMap(itemMap, "parameters");

        // 判断是否设置了parameters，有的话，直接重新构造
        if (relative.parameters!=null) {
            BoxModel itemModel = BoxSys.generateModel(relative.model.type);
            if(itemModel == null) {return null;}
            if (!itemModel.load("temp", relative.parameters)) return null;
            relative.model = itemModel;
        }

        List arr = BoxSys.getListFromMap(itemMap, "position");
        if (arr==null) return null;
        if (arr.size()!=4) return null;

        Object tmp = arr.get(0);
        if ((tmp==null)||!(tmp instanceof Number)) return null;
        Number x = (Number)tmp;
        relative.x = x.doubleValue();

        tmp = arr.get(1);
        if ((tmp==null)||!(tmp instanceof Number)) return null;
        Number y = (Number)tmp;
        relative.y = y.doubleValue();

        tmp = arr.get(2);
        if ((tmp==null)||!(tmp instanceof Number)) return null;
        Number width = (Number)tmp;
        relative.width = width.doubleValue();

        tmp = arr.get(3);
        if ((tmp==null)||!(tmp instanceof Number)) return null;
        Number height = (Number)tmp;
        relative.height = height.doubleValue();

        return relative;
    }
}
