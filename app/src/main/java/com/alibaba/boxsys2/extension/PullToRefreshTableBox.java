package com.alibaba.boxsys2.extension;

import android.content.Context;
import android.os.AsyncTask;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.HeaderViewListAdapter;
import android.widget.ListAdapter;
import android.widget.ListView;

import com.alibaba.boxsys.demo.DemoApplication;
import com.alibaba.boxsys2.engine.Box;
import com.alibaba.boxsys2.engine.BoxModel;
import com.alibaba.boxsys2.engine.BoxSys;
import com.alibaba.boxsys2.engine.IBoxSysHandler;
import com.alibaba.boxsys2.engine.JsonMapper;
import com.markupartist.android.widget.PullToRefreshListView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * PullToRefreshTableBox
 * <p/>
 * 下拉刷新的TableBox
 * <p/>
 * Created by chunyi.zhoucy on 14-5-26.
 */
public class PullToRefreshTableBox extends Box implements AbsListView.OnScrollListener {

    List bodyData = new ArrayList();

    @Override
    public boolean load(Map dataMap, double x, double y, double width, double height, IBoxSysHandler handler, BoxModel model) {

        if (!super.load(dataMap, x, y, width, height, handler, model)) return false;

        PullToRefreshTableBoxModel tableModel = (PullToRefreshTableBoxModel)model;

        Context context = handler.getContext();
        if (context == null) {
            return false;
        }

        // 验证body
        if (tableModel.body == null) return false;

        // 设置ListView
        PullToRefreshListView listView = new PullToRefreshListView(context);

        // 设置下拉刷新事件监听
        listView.setOnRefreshListener(new PullToRefreshListView.OnRefreshListener() {
            @Override
            public void onRefresh() {

                // 刷新列表数据，如果使用下面这行代码，只刷新列表里的内容
                // getData(false);

                // 通知外部全部重新装载，如果使用下面这行代码，刷新整个fragment
                PullToRefreshTableBox.this.handler.onBoxSysEvent(PullToRefreshTableBox.this, null);

            }
        });

        // 设置动态加载监听
        listView.setOnScrollListener(this);

        PullToRefreshTableBoxAdapter tableBoxAdapter = new PullToRefreshTableBoxAdapter(tableModel.body, this.bodyData, this);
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

        // 开始请求数据
        getData(false);

        return true;
    }


    int lastItem = 1;

    @Override
    public void onScroll(AbsListView absListView, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
        lastItem = firstVisibleItem + visibleItemCount;
    }

    @Override
    public void onScrollStateChanged(AbsListView absListView, int scrollState) {
        if (lastItem >= bodyData.size()
                && scrollState == AbsListView.OnScrollListener.SCROLL_STATE_IDLE) {

            absListView.setSelection(lastItem-1);
            getData(true);
        }
    }

    private class PullToRefreshTableBoxAdapter extends BaseAdapter {

        private PullToRefreshTableBox tableBox = null;
        private BoxModel cellBoxModel = null;
        private List cellDataArray = null;

        public PullToRefreshTableBoxAdapter(BoxModel boxModel, List data, PullToRefreshTableBox box) {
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

    private void getData (final boolean isMore)
    {
        new AsyncTask<Void, Void, List>() {

            @Override
            protected List doInBackground(Void... params) {

                // 模拟后台异步加载数据
                PullToRefreshTableBoxModel tableModel = (PullToRefreshTableBoxModel)model;
                if (tableModel.bodyRequest == null) return null;

                // 获取参数
                String query = BoxSys.getStringFromMap(tableModel.bodyRequest, "query");
                String map = BoxSys.getStringFromMap(tableModel.bodyRequest, "map");

                if (query == null) return null;
                if (map == null) return null;

                // 模拟获取数据
                DemoApplication app = (DemoApplication)handler.getBoxSysApp();

                String response = app.getMtopResponse(query);

                Map newGetData = null;
                try {
                    JSONTokener jsonParser1 = new JSONTokener(response);
                    JSONObject obj = (JSONObject) jsonParser1.nextValue();
                    newGetData = JsonMapper.json2map(obj);
                } catch (JSONException e) {
                    e.printStackTrace();
                    return null;
                }
                if (newGetData == null) return null;

                // 映射到实际数据
                List listdata = BoxSys.getListFromMap(newGetData, map);

                return listdata;
            }

            @Override
            protected void onPostExecute(List result) {

                if (result != null) {
                    if (!isMore) {
                        bodyData.clear();
                    }
                    bodyData.addAll(result);

                }

                if (!isMore) {
                    // 通知下拉刷新完成
                    ((PullToRefreshListView) boxView).onRefreshComplete();
                } else {
                    ListAdapter adapter = ((PullToRefreshListView) boxView).getAdapter();
                    if (adapter instanceof HeaderViewListAdapter) {
                        HeaderViewListAdapter headAdapter = (HeaderViewListAdapter)adapter;
                        PullToRefreshTableBoxAdapter pullAdapter = (PullToRefreshTableBoxAdapter)headAdapter.getWrappedAdapter();
                        pullAdapter.notifyDataSetChanged();
                    }
                }

                super.onPostExecute(result);
            }
        }.execute();
    }
}
