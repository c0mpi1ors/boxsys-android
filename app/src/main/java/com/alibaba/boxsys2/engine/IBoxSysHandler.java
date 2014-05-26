package com.alibaba.boxsys2.engine;

import android.app.Application;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import java.util.Map;

/**
 * BoxSys处理器接口
 * <p/>
 * BoxSys回调处理句柄
 *
 * 设计文档：http://confluence.taobao.ali.com/pages/editpage.action?pageId=215908939
 *
 * <p/>
 * Created by chunyi.zhoucy on 14-1-9.
 */
public interface IBoxSysHandler {

    /**
     * 用于预先分配layout占位
     * @return
     */
    ViewGroup getLayout();

    /**
     * 要求获得上下文，用于Boxsys创建内容
     */
    Context getContext();

    /**
     * 消息事件
     * @param sender   发送事件的对象
     * @param argsMap  事件参数
     */
    void onBoxSysEvent(Object sender, Map argsMap);

    /**
     * 通知刷新外部
     */
    void update(View rect);

    /**
     * 请求获取app
     * @return
     */
    Application getBoxSysApp();
}
