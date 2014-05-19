package com.taobao.tao.ju.boxsys2.extension;

import android.taobao.imagebinder.ImagePoolBinder;
import android.taobao.util.TaoLog;
import android.view.View;
import android.widget.ImageView;

import com.taobao.plugin.ju.JuApplication;
import com.taobao.plugin.ju.utils.JuUtils;
import com.taobao.statistic.TBS;
import com.taobao.tao.Globals;
import com.taobao.tao.imagepool.ImageCache;
import com.taobao.tao.imagepool.ImageGroup;
import com.taobao.tao.ju.boxsys2.engine.Box;
import com.taobao.tao.ju.boxsys2.engine.BoxModel;
import com.taobao.tao.ju.boxsys2.engine.BoxSys;
import com.taobao.tao.ju.boxsys2.engine.IBoxSysHandler;

import java.util.Map;

/**
 * ButtonBox
 * <p/>
 * 按钮显示元素，实现了按钮BOX。
 * <p/>
 * Created by chunyi.zhoucy on 14-4-24.
 */
public class ButtonBox extends Box implements View.OnClickListener {

    // 跳转用的url
    private String internalUrl = null;

    // 按下时的埋点ID
    private String trackId = null;

    // 按下时的埋点值
    private String trackName = null;

    // 图片容器，这个和实现相关，这个容器是主客插件里使用的。如果在其他地方使用，需要重写对应的实现。
    private static ImagePoolBinder mImagePoolBinder = null;

    // 获取图片，这个和实现相关，这个容器是主客插件里使用的。如果在其他地方使用，需要重写对应的实现。
    public synchronized ImagePoolBinder getImagePoolBinder() {
        if(null == mImagePoolBinder){
            mImagePoolBinder = new ImagePoolBinder("ButtonBox",
                    BoxSys.getApplication(), ImageGroup.PRIORITY_NORMAL,
                    ImageCache.CACHE_CATEGORY_MRU);
        }
        return mImagePoolBinder;
    }

    @Override
    public boolean load(Map dataMap, double x, double y, double width, double height, IBoxSysHandler handler, BoxModel model) {

        if (!super.load(dataMap, x, y, width, height, handler, model)) return false;

        ButtonBoxModel buttonModel = (ButtonBoxModel)model;

        String imageUrl = (String)dataMap.get(buttonModel.imageURL);
        if (imageUrl==null) {
            return false;
        }

        ImageView imageView = new ImageView(Globals.getApplication());
        imageView.setScaleType(ImageView.ScaleType.FIT_XY);
        imageView.setFocusableInTouchMode(false);
        getImagePoolBinder().setImageDrawable(imageUrl, imageView);
        this.boxView = imageView;

        this.boxView.setClickable(true);
        this.boxView.setId(Box.getId());
        this.boxView.setOnClickListener(this);

        if (buttonModel.htmlURL!=null) {
            this.internalUrl = BoxSys.getStringFromMap(dataMap, buttonModel.htmlURL);
        } else if (buttonModel.nativeURL!=null) {
            this.internalUrl = BoxSys.getStringFromMap(dataMap, buttonModel.nativeURL);
        }
        this.trackId = buttonModel.trackId;
        this.trackName = BoxSys.getStringFromMap(dataMap, buttonModel.trackName);

        //TaoLog.Logi("Boxsys2", "增加按钮" + this.trackName);

        return true;
    }

    @Override
    public void onClick(View view) {

        if (this.handler!=null) {
            this.handler.onBoxSysEvent(this, null);
        }

        /**
         * 统一埋点
         */
        if (this.trackId != null && this.trackName!=null) {
            if ((this.trackId != null) && (this.trackName != null)) {
                TBS.Page.buttonClicked("BOXSYS_" + this.trackId + "_" + this.trackName);
            }
        }

        /**
         * 统一跳转HTML
         */
        if (this.internalUrl != null) {
            JuUtils.startActivityByUri(this.handler.getContext(), internalUrl);
        }
    }
}
