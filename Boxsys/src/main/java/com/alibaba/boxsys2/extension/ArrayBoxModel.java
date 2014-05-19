package com.taobao.tao.ju.boxsys2.extension;

import com.taobao.tao.ju.boxsys2.engine.BoxModel;
import com.taobao.tao.ju.boxsys2.engine.BoxSys;
import com.taobao.tao.ju.boxsys2.engine.ListBoxModel;

import java.util.Map;

/**
 * ArrayBoxModel
 * <p/>
 * 简单列表显示的内容。
 * 宽度为外部设置的宽度，高度无限高的
 * <p/>
 * Created by chunyi.zhoucy on 14-4-26.
 */
public class ArrayBoxModel extends ListBoxModel {

    public class RelativeBoxModel extends ListBoxModel.RelativeBoxModel {

        BoxModel model = null; // 模板

        String map = null; // 映射名，到数据的映射关系
    }

    @Override
    protected RelativeBoxModel loadItem(int index, Map itemMap) {

        RelativeBoxModel relative = new RelativeBoxModel();

        String name = BoxSys.getStringFromMap(itemMap, "name");
        if (name == null) return null;

        relative.model = BoxSys.getBoxModel(name);
        if (relative.model == null) {
            return null;
        }

        // 如果对应的模板没有配置高度，这就不行了，array是无法自己知道高度的。
        if (relative.model.height>0.0) {
            relative.map = BoxSys.getStringFromMap(itemMap, "map");

            return relative;
        } else {
            return null;
        }
    }
}
