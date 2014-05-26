package com.alibaba.boxsys2.engine;

import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import java.util.Map;

/**
 * Box
 * <p/>
 * 显示元素类，所有显示元素都需要从这个类继承。
 * 与BoxModel存放配置信息不同，Box存放实际用于显示的内容。
 * <p/>
 * Created by chunyi.zhoucy on 14-4-24.
 */
public class Box {

    // Box相对与外部容器的x
    public double x;

    // Box相对与外部容器的y
    public double y;

    // Box相对与外部容器的宽度
    public double width;

    // Box相对与外部容器的高度
    public double height;

    // Box对应的处理句柄
    protected IBoxSysHandler handler;

    // Box对应的Model
    protected BoxModel model;

    // Box对应的数据
    protected Map dataMap;

    // View对象，需要子类里实现
    public View boxView = null;

    // android特有的View对象标记，唯一的，用于事件等地方。
    static int ids = 1;

    // 包容本Box的外部Box，用于刷新使用
    public Box father;

    /**
     * 获得一个唯一id。
     * 由于Boxsys是动态化构造出来的，需要动态分配唯一的id。
     * @return
     */
    public static synchronized int getId() {
        if (ids < 1000000)
            return ids++;
        else {
            ids = 1;
            return ids;
        }
    }

    /**
     * 装载入数据
     * @param dataMap 显示数据
     * @param x       显示开始位置
     * @param y       显示开始位置
     * @param width   显示宽度
     * @param height  显示高度
     * @param handler 回调处理入口
     * @param model   对应的模型
     * @return
     */
    public boolean load(Map dataMap, double x, double y, double width, double height, IBoxSysHandler handler, BoxModel model) {

        // 如果不提供外框的大小（只要有一个维度也算OK的），则直接不可显示
        if ((width<=0.1) && (height<=0.1)) return false;

        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.handler = handler;
        this.model = model;

        // 如果配置了数据map，需要进入对应的数据map做处理
        this.dataMap = dataMap;
        if (model.map!=null) {
            this.dataMap = BoxSys.getMapFromMap(dataMap, model.map);
        }
        if(this.dataMap==null) {
            return false;
        }

        return true;
    }

    /**
     * 在指定的容器里显示内容
     * @param container
     */
    public void showOn(Object container) {

        if (this.boxView == null) return;
        if (container == null) return;

        // 从父容器里删除
        ViewGroup p = (ViewGroup) boxView.getParent();
        if (p != null) {
            p.removeView(boxView);
            //p.removeAllViewsInLayout();
        }

        // 加入新的父容器
        if (container instanceof RelativeLayout) {

            RelativeLayout.LayoutParams position;
            position = new RelativeLayout.LayoutParams((int)this.width, (int)this.height);
            position.leftMargin = (int)this.x;
            position.topMargin = (int)this.y;

            RelativeLayout containerLayout = (RelativeLayout)container;

            containerLayout.addView(this.boxView, position);

        } else if (container instanceof LinearLayout) {

            RelativeLayout.LayoutParams position;
            position = new RelativeLayout.LayoutParams((int)this.width, (int)this.height);
            position.leftMargin = (int)this.x;
            position.topMargin = (int)this.y;

            LinearLayout containerLayout = (LinearLayout)container;

            containerLayout.addView(this.boxView, (int)this.width, (int)this.height);
        }

    }

    /**
     * 更新显示。
     * 在一些延迟加载的box里，可能显示的不同的内容，或者不显示。等子线程更新完以后，需要让Boxsys重
     * 新渲染。这个函数就是提供重新渲染功能的。
     * 为了提到性能，只重新渲染上一层，不渲染不需要更新的部分。
     * 这个方法是给内部实现用的，如果要调用，请使用JuBoxSys2里的统一方法。
     */
    public void update(boolean needflush) {

        if (this.father != null) {
            this.father.update(needflush);
        } else {
            this.showOn(handler.getLayout());

            // 通知最外部控制器需要刷新
            this.handler.update(this.boxView);
        }
    }

    /**
     * 外部Activity/Fragment发生暂停
     */
    public void onPause() {

    }

    /**
     * 外部Activity/Fragment发生恢复
     */
    public void onResume() {

    }

    /**
     * 外部Activity/Fragment发生删除操作
     */
    public void onDestroy() {

        if (this.boxView!=null) {

            // 从父容器里删除
            ViewGroup p = (ViewGroup) boxView.getParent();
            if (p != null) {
                p.removeView(boxView);
            }
        }
        this.boxView = null;
        this.dataMap = null;
        this.father = null;
        this.handler = null;
        this.model = null;
    }

}
