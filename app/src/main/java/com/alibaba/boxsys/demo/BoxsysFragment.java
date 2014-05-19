package com.alibaba.boxsys.demo;

import android.content.Context;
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

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Map;


/**
 * [name]
 * <p/>
 * [description]
 * <p/>
 * Created by chunyi.zhoucy on 14-5-19.
 */
public class BoxsysFragment extends Fragment implements IBoxSysHandler {

    private static final String TAG = BoxsysFragment.class.getName();

    private LinearLayout mBoxSysLayout = null;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View rootView = inflater.inflate(R.layout.simple_boxsys, container, false);

        mBoxSysLayout = (LinearLayout)rootView;

        try {
            String smodel = getFromAssets("model.json");
            JSONTokener jsonParser1 = new JSONTokener(smodel);
            JSONArray obj1 = (JSONArray) jsonParser1.nextValue();
            List<Map> sBoxsysModel = JsonMapper.json2List(obj1);
            BoxSys.loadModel(sBoxsysModel);

            String sdata = getFromAssets("data_1.json");
            JSONTokener jsonParser2 = new JSONTokener(sdata);
            JSONObject obj2 = (JSONObject) jsonParser2.nextValue();
            Map sBoxsysData = JsonMapper.json2map(obj2);
            BoxSys.removeBox("Today", "TODAY");
            BoxSys.loadBox("Today",
                    "TODAY",
                    sBoxsysData,
                    getResources().getDisplayMetrics().widthPixels,
                    0,
                    this);

        } catch (JSONException e) {
            e.printStackTrace();
        }


        return rootView;
    }

    public String getFromAssets(String fileName){
        try {
            InputStreamReader inputReader = new InputStreamReader(getActivity().getResources().getAssets().open(fileName) );
            BufferedReader bufReader = new BufferedReader(inputReader);
            String line="";
            String Result="";
            while((line = bufReader.readLine()) != null)
                Result += line;
            return Result;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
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

        Log.d(TAG, sender.getClass().toString());
    }

    @Override
    public void update(View rect) {

    }
}
