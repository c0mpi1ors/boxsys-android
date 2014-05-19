package com.taobao.tao.ju.boxsys2.extension;

import android.content.Context;
import android.widget.LinearLayout;

import com.taobao.tao.ju.boxsys2.engine.Box;
import com.taobao.tao.ju.boxsys2.engine.BoxModel;
import com.taobao.tao.ju.boxsys2.engine.BoxSys;
import com.taobao.tao.ju.boxsys2.engine.IBoxSysHandler;
import com.taobao.tao.ju.boxsys2.engine.ListBox;
import com.taobao.tao.ju.boxsys2.engine.ListBoxModel;

import java.util.Map;

/**
 * ArrayBox
 * <p/>
 * [description]
 * <p/>
 * Created by chunyi.zhoucy on 14-4-26.
 */
public class ArrayBox extends ListBox {

    @Override
    public boolean load(Map dataMap, double x, double y, double width, double height, IBoxSysHandler handler, BoxModel model) {

        if (!super.load(dataMap, x, y, width, height, handler, model)) return false;

        ArrayBoxModel arrayModel  = (ArrayBoxModel)model;

        Context context = handler.getContext();
        if (context == null) {
            return false;
        }

        // 初始化布局
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        this.boxView = layout;
        this.height = 0.0;

        for (ListBoxModel.RelativeBoxModel r : arrayModel.subBoxModelList) {

            ArrayBoxModel.RelativeBoxModel relative = (ArrayBoxModel.RelativeBoxModel)r;

            if (relative.model==null) {
                continue;
            }

            // 如果配置了数据map，需要进入对应的数据map做处理
            Map itemData = dataMap;
            if (relative.map!=null) {
                itemData = BoxSys.getMapFromMap(this.dataMap, relative.map);
            }
            if (itemData == null) { // 找不到对应的数据，只好不显示了
                continue;
            }

            // 获取对应的模型定义,Box实例
            Box itemBox = BoxSys.generateBox(relative.model.type, this);
            if (itemBox == null) {
                continue;
            }

            // 初始化Box
            if (!itemBox.load(itemData, 0, 0, width, height, handler, relative.model)) continue;

            // 显示Box
            itemBox.showOn(this.boxView);

            // 高度等比变高
            this.height += itemBox.height;

            // 保存
            this.subBoxList.add(itemBox);
        }

        return true;
    }

    @Override
    public void update(boolean needflush) {

        if (this.boxView == null) return;

        // 如果不需要刷新，只需要调用一下父类就可以了
        if (!needflush) {

            super.update(false);

        } else {

            LinearLayout layout = (LinearLayout)this.boxView;

            // 删除layout里的全部框架，然后重新填充
            layout.removeAllViewsInLayout();

            this.height = 0;

            for (Box box : this.subBoxList) {

                // 显示Box
                box.showOn(this.boxView);

                // 高度等比变高
                this.height += box.height;
            }

            // 对于android，如果没有变成0，其实是不需要重新刷新外部框架的
            if (this.height == 0) {

                super.update(true);

            } else {

                super.update(false);
            }
        }


    }

}
