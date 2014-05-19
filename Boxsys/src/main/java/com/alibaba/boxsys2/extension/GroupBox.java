package com.taobao.tao.ju.boxsys2.extension;

import android.content.Context;
import android.widget.RelativeLayout;

import com.taobao.tao.ju.boxsys2.engine.Box;
import com.taobao.tao.ju.boxsys2.engine.BoxSys;
import com.taobao.tao.ju.boxsys2.engine.EBoxExtend;
import com.taobao.tao.ju.boxsys2.engine.IBoxSysHandler;
import com.taobao.tao.ju.boxsys2.engine.ListBox;
import com.taobao.tao.ju.boxsys2.engine.ListBoxModel;

import java.util.Map;

/**
 * GroupBox
 * <p/>
 * [description]
 * <p/>
 * Created by chunyi.zhoucy on 14-4-24.
 */
public class GroupBox extends ListBox {

    @Override
    public boolean load(Map dataMap, double x, double y, double width, double height, IBoxSysHandler handler, com.taobao.tao.ju.boxsys2.engine.BoxModel model) {

        if (!super.load(dataMap, x, y, width, height, handler, model)) return false;

        GroupBoxModel groupModel = (GroupBoxModel)model;

        Context context = handler.getContext();
        if (context == null) {
            return false;
        }

        // 根据扩展，计算缩放
        if (groupModel.boxExtend == EBoxExtend.ExtendHeight) {

            this.width = width;
            this.height = groupModel.height * this.width / groupModel.width;

        } else if (groupModel.boxExtend == EBoxExtend.ExtendNone) {

            this.width = groupModel.width;
            this.height = groupModel.height;

        } else if (groupModel.boxExtend == EBoxExtend.ExtendWidth) {

            this.height = height;
            this.width = groupModel.width * this.height / groupModel.height;

        } else if (groupModel.boxExtend == EBoxExtend.ExtendBoth) {

            this.height = height;
            this.width = width;
        }

        // 初始化布局
        this.boxView = new RelativeLayout(context);

        for (ListBoxModel.RelativeBoxModel r : groupModel.subBoxModelList) {

            GroupBoxModel.RelativeBoxModel relative = (GroupBoxModel.RelativeBoxModel)r;

            if (relative.model==null) {
                continue;
            }

            // 如果配置了数据map，需要进入对应的数据map做处理
            Map itemData = null;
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

            // 计算相对坐标
            double itemX = relative.x * this.width/groupModel.width;
            double itemY = relative.y * this.height/groupModel.height;
            double itemWidth = relative.width * this.width/groupModel.width;
            double itemHeight = relative.height * this.height/groupModel.height;

            // 初始化Box
            if (!itemBox.load(itemData, itemX, itemY, itemWidth, itemHeight, handler, relative.model)) continue;

            // 显示Box
            itemBox.showOn(this.boxView);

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

            RelativeLayout layout = (RelativeLayout)this.boxView;

            // 删除layout里的全部框架，然后重新填充
            layout.removeAllViewsInLayout();

            for (Box box : this.subBoxList) {

                // 显示Box
                box.showOn(this.boxView);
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
