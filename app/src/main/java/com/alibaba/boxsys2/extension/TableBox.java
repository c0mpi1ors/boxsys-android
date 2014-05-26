package com.alibaba.boxsys2.extension;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListView;

import com.alibaba.boxsys2.engine.Box;
import com.alibaba.boxsys2.engine.BoxModel;
import com.alibaba.boxsys2.engine.BoxSys;
import com.alibaba.boxsys2.engine.IBoxSysHandler;

import java.util.List;
import java.util.Map;

/**
 * TableBox
 * <p/>
 * 列表显示模块
 * <p/>
 * Created by chunyi.zhoucy on 14-5-20.
 */
public class TableBox extends Box {

    @Override
    public boolean load(Map dataMap, double x, double y, double width, double height, IBoxSysHandler handler, BoxModel model) {

        if (!super.load(dataMap, x, y, width, height, handler, model)) return false;

        TableBoxModel tableModel = (TableBoxModel)model;

        Context context = handler.getContext();
        if (context == null) {
            return false;
        }

        // 验证body
        if (tableModel.body == null) return false;

        List bodyData = null;
        if (tableModel.bodyMap != null) {
            bodyData = BoxSys.getListFromMap(this.dataMap, tableModel.bodyMap);
        }

        ListView listView = new ListView(context);
        TableBoxAdapter tableBoxAdapter = new TableBoxAdapter(tableModel.body, bodyData, this);
        listView.setAdapter(tableBoxAdapter);

        // 显示header
        if (tableModel.header != null) {

            // 如果配置了数据map，需要进入对应的数据map做处理
            Map itemData = dataMap;
            if (tableModel.headerMap!=null) {
                itemData = BoxSys.getMapFromMap(this.dataMap, tableModel.headerMap);
            }
            if (itemData != null) {
                // 获取对应的模型定义,Box实例
                Box itemBox = BoxSys.generateBox(tableModel.header.type, this);
                if (itemBox != null) {

                    // 初始化Box
                    if (itemBox.load(itemData, 0, 0, width, height, handler, tableModel.header)) {

                        // 显示Box
                        listView.addHeaderView(itemBox.boxView);
                    }
                }
            }
        }

        // 显示footer
        if (tableModel.footer != null) {

            // 如果配置了数据map，需要进入对应的数据map做处理
            Map itemData = dataMap;
            if (tableModel.footerMap!=null) {
                itemData = BoxSys.getMapFromMap(this.dataMap, tableModel.footerMap);
            }
            if (itemData != null) {
                // 获取对应的模型定义,Box实例
                Box itemBox = BoxSys.generateBox(tableModel.footer.type, this);
                if (itemBox != null) {

                    // 初始化Box
                    if (itemBox.load(itemData, 0, 0, width, height, handler, tableModel.footer)) {

                        // 显示Box
                        listView.addHeaderView(itemBox.boxView);
                    }
                }
            }
        }

        this.boxView = listView;

        return true;
    }

    private class TableBoxAdapter extends BaseAdapter {

        private TableBox tableBox = null;
        private BoxModel cellBoxModel = null;
        private List cellDataArray = null;

        public TableBoxAdapter(BoxModel boxModel, List data, TableBox box) {
            super();

            this.cellBoxModel = boxModel;
            this.cellDataArray = data;
            this.tableBox = box;
        }

        @Override
        public int getCount() {
            if (this.cellDataArray!=null) {
                return this.cellDataArray.size();
            }
            return 0;
        }

        @Override
        public Object getItem(int i) {
            if (this.cellDataArray!=null) {
                return this.cellDataArray.get(i);
            }
            return null;
        }

        @Override
        public long getItemId(int i) {
            return (long)i;
        }

        @Override
        public View getView(int i, View view, ViewGroup viewGroup) {
            if (this.cellDataArray!=null) {

                // 获取数据
                Map cellData = (Map)this.cellDataArray.get(i);

                // 获取对应的模型定义,Box实例
                Box itemBox = BoxSys.generateBox(this.cellBoxModel.type, this.tableBox);
                if (itemBox == null) {
                    return null;
                }

                // 初始化Box
                if (!itemBox.load(cellData, 0, 0, width, height, handler, this.cellBoxModel)) return null;

                return itemBox.boxView;
            }
            return null;
        }
    }
}
