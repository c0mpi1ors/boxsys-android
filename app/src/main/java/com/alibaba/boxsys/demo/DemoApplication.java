package com.alibaba.boxsys.demo;

import android.app.Application;
import android.support.v4.app.Fragment;

import com.alibaba.boxsys2.engine.BoxSys;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * [name]
 * <p/>
 * [description]
 * <p/>
 * Created by chunyi.zhoucy on 14-5-21.
 */
public class DemoApplication extends Application {

    // call stack
    public List<Fragment> callStack = new ArrayList<Fragment>();;

    @Override
    public void onCreate() {
        super.onCreate();

        BoxSys.initBoxSys(this, 100);
    }

    @Override
    public void onTerminate() {
        super.onTerminate();
    }

    /**
     * 从配置文件中模拟获取内容
     * @param fileName
     * @return
     */
    private String getFromAssets(String fileName){
        try {
            InputStreamReader inputReader = new InputStreamReader(getResources().getAssets().open(fileName) );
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

    public String getMtopResponse(String param) {

        return getFromAssets(param);
    }
}
