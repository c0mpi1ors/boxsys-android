package com.alibaba.boxsys.demo;

import android.app.Application;
import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import com.alibaba.boxsys2.engine.BoxSys;
import com.alibaba.boxsys2.engine.IBoxSysHandler;
import com.alibaba.boxsys2.engine.JsonMapper;
import com.alibaba.boxsys2.extension.PullToRefreshTableBox;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Map;

/**
 * PullToRefreshBoxsysFragment
 * <p/>
 * 支持下拉刷新的Boxsys Fragment
 * 里面的数据获取都是异步的
 * <p/>
 * Created by chunyi.zhoucy on 14-5-26.
 */
public class PullToRefreshBoxsysFragment extends Fragment implements IBoxSysHandler {

    private static final String TAG = BoxsysFragment.class.getName();

    private LinearLayout mBoxSysLayout = null;

    public PullToRefreshBoxsysFragment() {
        super();
    }

    /**
     * 初始化Fragment
     * @param modelName 模型名
     * @param dataKey 数据的Key
     * @param dataGroup 数据的分组
     */
    public PullToRefreshBoxsysFragment(String modelName, String dataKey, String dataGroup) {
        super();

        Bundle bundle = new Bundle();
        bundle.putString("modelName", modelName);
        bundle.putString("dataKey", dataKey);
        bundle.putString("dataGroup", dataGroup);

        this.setArguments(bundle);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View rootView = inflater.inflate(R.layout.simple_boxsys, container, false);

        mBoxSysLayout = (LinearLayout)rootView;

        asyncGetBoxSys();

        return rootView;
    }



    @Override
    public LinearLayout getLayout() {
        return mBoxSysLayout;
    }

    @Override
    public Context getContext() {
        return getActivity();
    }

    @Override
    public void onBoxSysEvent(Object sender, Map argsMap) {

        if (sender instanceof PullToRefreshTableBox) {
            // 要求刷新时
            asyncGetBoxSys();
        }

        Log.d(TAG, sender.getClass().toString());
    }

    @Override
    public void update(View rect) {

    }

    @Override
    public Application getBoxSysApp() {
        return getActivity().getApplication();
    }

    private DemoApplication getApp() {
        return (DemoApplication)getActivity().getApplication();
    };

    public void asyncGetBoxSys() {

        Bundle bundle = this.getArguments();
        String modelName = bundle.getString("modelName");
        String dataKey = bundle.getString("dataKey");
        String dataGroup = bundle.getString("dataGroup");

        new AsyncTask<String, Void, Void>() {

            private List<Map> sBoxsysModel = null;
            private Map sBoxsysData = null;
            private String modelName = null;
            private String dataKey = null;
            private String dataValue = null;

            @Override
            protected Void doInBackground(String... paramters) {

                this.modelName = paramters[0];
                this.dataKey = paramters[1];
                this.dataValue = paramters[2];

                try {
                    String smodel = getApp().getMtopResponse("model.json");
                    JSONTokener jsonParser1 = new JSONTokener(smodel);
                    JSONArray obj1 = (JSONArray) jsonParser1.nextValue();
                    this.sBoxsysModel = JsonMapper.json2List(obj1);

                    String sdata = getApp().getMtopResponse(dataKey);
                    JSONTokener jsonParser2 = new JSONTokener(sdata);
                    JSONObject obj2 = (JSONObject) jsonParser2.nextValue();
                    this.sBoxsysData = JsonMapper.json2map(obj2);


                } catch (JSONException e) {
                    e.printStackTrace();
                }

                return null;
            }

            @Override
            protected void onPostExecute(Void o) {

                if (this.sBoxsysModel != null) {
                    BoxSys.loadModel(sBoxsysModel);
                }

                // 判断是否加入了activity
                if (!PullToRefreshBoxsysFragment.this.isAdded()) return;

                if (this.sBoxsysData != null) {
                    BoxSys.removeBox(this.modelName, this.modelName);
                    BoxSys.loadBox(this.modelName,
                            this.modelName,
                            this.sBoxsysData,
                            getResources().getDisplayMetrics().widthPixels,
                            getResources().getDisplayMetrics().heightPixels,
                            PullToRefreshBoxsysFragment.this);
                }
            }
        }.execute(modelName, dataKey, dataGroup);

    }


}
