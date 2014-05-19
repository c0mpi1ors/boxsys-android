package com.taobao.tao.ju.boxsys2.extension;

import android.os.Handler.Callback;
import android.os.Message;
import android.taobao.util.SafeHandler;
import android.widget.RelativeLayout;

import com.taobao.tao.ju.boxsys2.engine.Box;
import com.taobao.tao.ju.boxsys2.engine.BoxModel;
import com.taobao.tao.ju.boxsys2.engine.BoxSys;
import com.taobao.tao.ju.boxsys2.engine.IBoxSysHandler;
import com.taobao.tao.ju.zdq.BoxZdqView;
import com.taobao.tao.ju.zdq.bussiness.CategoryZdqBussiness;
import com.taobao.tao.ju.zdq.bussiness.ZdqItemsBussiness;

import java.util.List;
import java.util.Map;

import mtopclass.com.taobao.mtop.ju.item.search.ItemMO;
import mtopclass.com.taobao.mtop.ju.option.get.OptionModel;

/**
 * [name]
 * <p/>
 * [description]
 * <p/>
 * Created by chunyi.zhoucy on 14-4-28.
 */
public class ZdqBox extends Box implements Callback {

    //整点抢
    private CategoryZdqBussiness mZdqBussiness;
    private ZdqItemsBussiness mZdqItemBussiness;
    private SafeHandler mSafeHandler;

    @Override
    public boolean load(Map dataMap, double x, double y, double width, double height, IBoxSysHandler handler, BoxModel model) {

        if (!super.load(dataMap, x, y, width, height, handler, model)) return false;

//        ZdqBoxModel zdqBoxModel = (ZdqBoxModel) model;

        mSafeHandler = new SafeHandler(this);
        this.boxView = new BoxZdqView(handler.getContext());

        //设置上下边距
//        RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
//        params.topMargin = (int)zdqBoxModel.marginTop;
//        params.bottomMargin = (int)zdqBoxModel.marginBottom;
//        this.boxView.setLayoutParams(params);

        mZdqBussiness = new CategoryZdqBussiness(this.mSafeHandler);
        mZdqItemBussiness = new ZdqItemsBussiness(this.mSafeHandler);
        requestLoadZdqCategory();

        return true;
    }

    private void initZdqArea() {

        //缩放比
        double rate = this.width / this.model.width;

        // 等比缩放
        this.height = this.model.height * rate;

        // 刷新
        BoxSys.updateBox(this);
    }


    @Override
    public boolean handleMessage(Message msg) {

        switch (msg.what) {
            case CategoryZdqBussiness.WHAT_ZDQ_SUCC:
                initZdqArea();
                handleZdqCategory();
                break;
            case CategoryZdqBussiness.WHAT_ZDQ_FAILED://请求整点聚信息失败
                break;
            case ZdqItemsBussiness.WHAT_ZDQITEM_SUCC:
                initZdqArea();
                handleZdqItems();
                break;
            case ZdqItemsBussiness.WHAT_ZDQITEM_FAILED://请求整点聚详细信息失败
                break;
        }

        return true;
    }
//---------------------------------整点抢操作-------------------------------

    /**
     * 请求加载整点抢类目
     */
    private void requestLoadZdqCategory() {
        List<OptionModel.Option> options = mZdqBussiness.getZdqCategory();
        if (options != null) {
            handleZdqCategory();
        }
    }

    /**
     * 处理整点聚类目数据加载
     */
    private void handleZdqCategory() {
        List<OptionModel.Option> options = mZdqBussiness.getZdqCategory();
        BoxZdqView mZdqView = (BoxZdqView) boxView;
        //add 整点抢card
        if (mZdqView != null) {
            mZdqView.updateZdjTime(options);
            if (mZdqView.getPreZdq() != null) {
                List<ItemMO> items = mZdqItemBussiness.getZdqItems(mZdqView.getPreZdq().optStr);
                if (items != null) {//如果又Items则处理Items
                    handleZdqItems();
                }
            }
        }
    }

    /**
     * 处理整点抢Items
     */
    private void handleZdqItems() {
        BoxZdqView mZdqView = (BoxZdqView) boxView;
        if (mZdqView != null) {
            mZdqView.updateZdqItems(mZdqItemBussiness.getZdqItems());
        }
    }
}
