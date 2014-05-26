package com.alibaba.boxsys2.engine;

import android.app.Application;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

import com.alibaba.boxsys2.extension.ArrayBox;
import com.alibaba.boxsys2.extension.ArrayBoxModel;
import com.alibaba.boxsys2.extension.ButtonBox;
import com.alibaba.boxsys2.extension.ButtonBoxModel;
import com.alibaba.boxsys2.extension.GroupBox;
import com.alibaba.boxsys2.extension.GroupBoxModel;
import com.alibaba.boxsys2.extension.PullToRefreshTableBox;
import com.alibaba.boxsys2.extension.PullToRefreshTableBoxModel;
import com.alibaba.boxsys2.extension.TableBox;
import com.alibaba.boxsys2.extension.TableBoxModel;


import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * BOXSYS 2.0: BOX SYSTEM的缩写，是块状显示系统。这个版本是2.0版本。从2.0版本开始，将block和box整合成一套体系里。
 * <p/>
 * BOX SYSTEM是用来提供动态化显示的系统，使用JSON作为模板和数据源，动态拼装显示
 * 模块是按照单独模块设计的。可以完整抽取出来单独运行（业务无关的）。
 * 整体代码分为：
 * （1）模板系：BoxModel
 * （2）数据系：Box
 * （3）容器：ListBoxModel
 *
 * 设计文档：http://confluence.taobao.ali.com/pages/editpage.action?pageId=215908939
 *
 * <p/>
 * Created by chunyi.zhoucy on 14-1-9.
 */
public class BoxSys {

    // 内部锁，防止线程间干扰
    private Lock internalLock = new ReentrantLock();

    // 模型库
    private Map<String, BoxModel> namedModel = new HashMap<String, BoxModel>();

    // 元素缓存
    private BoxCache boxCache = new BoxCache();

    // 单例
    private static final BoxSys instance = new BoxSys();

    // 应用
    private Application application;

    // 版本号
    static int version = 100; // 默认版本号

    // 类型名->模型类的字典
    static private Map<String, Class> typeModelClass = new HashMap<String, Class>();

    // 类型名->显示元素类的字典
    static private Map<String, Class> typeBoxClass = new HashMap<String, Class>();

    /**
     * 创建默认类型。
     * 即使不在model里手工配置，系统也会给每个类型分配一个同名模板，这样可以大大方便配置
     * @param type 模板类型
     */
    private static void createDefaultBoxModel(String type) {

        BoxModel boxModel = BoxSys.generateModel(type);
        if (boxModel != null) {
            Map modelMap = new HashMap();
            if (boxModel.load(type, modelMap)) {
                instance.namedModel.put(type, boxModel);
            }
        }
    }


    /**
     * 注册<Box类型，模型类，元素类>
     * @param type
     * @param modelClass
     * @param boxClass
     */
    static private void register(String type, Class modelClass, Class boxClass) {

        typeModelClass.put(type, modelClass);
        typeBoxClass.put(type, boxClass);

        // 构造保留控件
        BoxSys.createDefaultBoxModel(type);
    }

    /**
     * 反注册
     * @param type
     */
    static private void unregister(String type) {

        typeModelClass.remove(type);
        typeBoxClass.remove(type);
    }

    /**
     * 生成模型
     * @param type
     * @return
     */
    public static BoxModel generateModel(String type) {

        Class clazz = typeModelClass.get(type);
        BoxModel model = null;
        try {
        	if(clazz !=null ){
        		model = (BoxModel) clazz.newInstance();
                model.type = type;
        	}
            
        } catch (InstantiationException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }

        if (model == null) {
            Log.i("Boxsys2", "无法生成boxmodel" + type);
        }

        return model;
    }

    /**
     * 生成显示元素
     * @param type 类型
     * @param father 父亲
     * @return
     */
    public static Box generateBox(String type, Box father) {

        if (type == null) {return null;}

        Class clazz = typeBoxClass.get(type);
        Box box = null;
        try {
            if (clazz != null) {
                box = (Box) clazz.newInstance();

                if (box!=null) {
                    box.father = father;
                }
            }

        } catch (InstantiationException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }

        if (box == null) {
            Log.i("Boxsys2", "无法生成box" + type);
        }

        return box;

    }

    /**
     * 初始化系统
     * @param application 应用
     * @param versionNumber 应用版本号
     */
    public static void initBoxSys(Application application, int versionNumber) {

        BoxSys.version = versionNumber;
        instance.application = application;

        // 注册控件

        BoxSys.register("button", ButtonBoxModel.class, ButtonBox.class);
        BoxSys.register("group", GroupBoxModel.class, GroupBox.class);
        BoxSys.register("array", ArrayBoxModel.class, ArrayBox.class);
        BoxSys.register("table", TableBoxModel.class, TableBox.class);
        BoxSys.register("pulltorefreshtable", PullToRefreshTableBoxModel.class, PullToRefreshTableBox.class);

        Log.e("Boxsys2", "注册完成");
    }

    /**
     * 获得应用对象
     * @return
     */
    public static Application getApplication() {

        return instance.application;
    }


    /**
     * 根据名字获取模型对象
     * @param name 模板名字
     * @return 模板对象，如果是null，表示获取失败
     */
    public static BoxModel getBoxModel(String name) {

        return instance.namedModel.get(name);
    }

    /**
     * 装载入模型数据
     * 收到模型配置后调用，运行结果是在系统里构造出模型库
     * @param model 服务端获取到的模型数据
     */
    public static void loadModel(List<Map> model) {

        instance.internalLock.lock();

        try {

            // 逐一处理Boxsys模型
            for (Map m : model) {

                // 获得模块名字
                String modelName = BoxSys.getStringFromMap(m, "name");
                if (modelName == null) continue;

                // 判断是否已经存在，如果有重复存在，就以最后那个为准
                BoxModel boxModel = instance.namedModel.get(modelName);

                if (boxModel!=null) {

                    instance.namedModel.remove(modelName);
                }

                if (m!=null) {

                    // 生成模型对象，然后初始化他
                    String modelType = BoxSys.getStringFromMap(m, "type");
                    if (modelType == null) {
                        continue;
                    }
                    boxModel = BoxSys.generateModel(modelType);
                    if (boxModel==null) {
                        continue;
                    }

                    // 如果初始化正确，就放入模形库里
                    if (boxModel.load(modelName, m)) {

                        instance.namedModel.put(modelName, boxModel);
                    }
                }
            }

        } finally {
            instance.internalLock.unlock();
        }
    }

    /**
     * 渲染出Box
     * 收到数据配置后调用
     * @param name 入口模板名
     * @param key  存入cache的key
     * @param width 容器宽度
     * @param height 容器高度
     * @param handler 处理器
     */
    public static void loadBox(String name, String key, Map dataMap, double width, double height, IBoxSysHandler handler) {

        // 判断是否已经存在显示元素，如果已经存在，就用已有的，如果没有，就构造一个
        if (key == null) {
            return;
        }

        instance.internalLock.lock();

        try {

            Box box = instance.boxCache.get(name, key);
            if (box==null) {

                // 根据模板名找到模板
                BoxModel boxModel = instance.namedModel.get(name);
                if (boxModel==null) { return; }

                // 根据模板类型构造对象
                box = BoxSys.generateBox(boxModel.type, null);
                if (box==null) { return; }

                // 初始化元素
                if (box.load(dataMap,0, 0, width,height,handler,boxModel)) {
                    instance.boxCache.set(name, key, box);
                }
            }

            box.showOn(handler.getLayout());

            // 通知最外部控制器需要刷新
            handler.update(box.boxView);

        } finally {

            instance.internalLock.unlock();
        }
    }

    /**
     * 删除该handler关联的某模板对应的Box
     * @param name 模板名
     * @param key Cache中的键名
     */
    public static void removeBox(String name, String key) {

        instance.internalLock.lock();

        try {
            instance.boxCache.clear(name, key);
        } finally {
            instance.internalLock.unlock();
        }
    }

    /**
     * 从字典中获取字典
     * @param dataMap
     * @param name
     * @return
     */
    public static Map getMapFromMap(Map dataMap, String name) {

        if (dataMap == null) {
            return null;
        }
        if (name == null) {
            return null;
        }
        Object tmp = dataMap.get(name);
        if ((tmp == null)||!(tmp instanceof Map)) {
            return null;
        }
        Map map = (Map)tmp;
        return map;
    }

    /**
     * 从字典中获取列表
     * @param dataMap
     * @param name
     * @return
     */
    public static List getListFromMap(Map dataMap, String name) {

        if (dataMap == null) {
            return null;
        }
        if (name == null) {
            return null;
        }
        Object tmp = dataMap.get(name);
        if ((tmp == null)||!(tmp instanceof List)) {
            return null;
        }
        List lst = (List)tmp;
        return lst;
    }

    /**
     * 从字典中获取字符串
     * @param dataMap
     * @param name
     * @return
     */
    public static String getStringFromMap(Map dataMap, String name) {

        if (dataMap == null) {
            return null;
        }
        if (name == null) {
            return null;
        }
        Object tmp = dataMap.get(name);
        if ((tmp == null)||!(tmp instanceof String)) {
            return null;
        }
        String str = (String)tmp;
        return str;
    }

    /**
     * 从字典中获取数字
     * @param dataMap
     * @param name
     * @return
     */
    public static Number getNumberFromMap(Map dataMap, String name) {

        if (dataMap == null) {
            return null;
        }
        if (name == null) {
            return null;
        }
        Object tmp = dataMap.get(name);
        if ((tmp == null)||!(tmp instanceof Number)) {
            return null;
        }
        Number num = (Number)tmp;
        return num;
    }


    private static final int MSG_UITHREAD_START = 0;

    // UI线程处理句柄
    private static Handler mHandler = new Handler(){
        public void handleMessage (Message msg) {
            switch(msg.what) {
                case MSG_UITHREAD_START:
                    Box box = (Box)msg.obj;
                    if (box!=null) { // add by Evan Joe, Why box can be null?
                        box.update(true);
                    }
            }
        }
    };

    /**
     * 在异步回调中用于更新Box，可以按包容关系刷新界面，不会刷新多余的界面。
     * 注意：不能在load方法中直接调用，而只能用在异步线程里。否则会被锁住。
     */
    public static void updateBox(Box box) {

        instance.internalLock.lock();

        mHandler.obtainMessage(MSG_UITHREAD_START, box).sendToTarget();

        instance.internalLock.unlock();
    }

    /**
     * boxsys 需要销毁的东西
     */
    public static void destroyHandler(String key) {

        instance.internalLock.lock();

        // 释放缓存
        instance.boxCache.clearHandler(key);

        instance.internalLock.unlock();
    }

    /**
     * boxsys 需要销毁的东西
     */
    public static void destroy() {

        instance.internalLock.lock();

        // 释放缓存
        instance.boxCache.clearAll();

        // 释放锁

        // 释放

        instance.internalLock.unlock();
    }


}
