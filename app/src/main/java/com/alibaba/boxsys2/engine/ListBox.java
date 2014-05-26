package com.alibaba.boxsys2.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * ListBox
 * <p/>
 * BOX的容器类
 * <p/>
 * Created by chunyi.zhoucy on 14-5-4.
 */
public class ListBox extends Box {

    // 子类的列表
    public List<Box> subBoxList = new ArrayList<Box>();

    @Override
    public boolean load(Map dataMap, double x, double y, double width, double height, IBoxSysHandler handler, BoxModel model) {

        // 清空
        this.subBoxList.clear();

        return super.load(dataMap, x, y, width, height, handler, model);
    }

    @Override
    public void onPause() {

        if (this.subBoxList!=null) {

            for (Box box : this.subBoxList) {

                box.onPause();
            }
        }

        super.onPause();
    }

    @Override
    public void onResume() {

        if (this.subBoxList!=null) {

            for (Box box : this.subBoxList) {

                box.onResume();
            }
        }

        super.onResume();
    }

    @Override
    public void onDestroy() {

        if (this.subBoxList!=null) {

            for (Box box : this.subBoxList) {

                box.onDestroy();
            }

            subBoxList.clear();
        }

        super.onDestroy();
    }
}
