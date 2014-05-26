package com.alibaba.boxsys2.extension;

import com.alibaba.boxsys2.engine.BoxModel;
import com.alibaba.boxsys2.engine.BoxSys;

import java.util.Map;

/**
 * TableBoxModel
 * <p/>
 * 表格，就是对应Android里的ListView
 * <p/>
 * Created by chunyi.zhoucy on 14-5-20.
 */
public class TableBoxModel extends BoxModel {

    public BoxModel header = null; // 头部
    public String headerMap = null;

    public BoxModel body = null; // 身体
    public String bodyMap = null;

    public BoxModel footer = null; // 尾部
    public String footerMap = null;

    @Override
    public boolean load(String name, Map modelMap) {
        if (!super.load(name, modelMap)) return false;

        // 根据模板名找到对应模板配置
        String header = BoxSys.getStringFromMap(modelMap, "header");
        if (header != null) {
            this.header = BoxSys.getBoxModel(header);
            this.headerMap = BoxSys.getStringFromMap(modelMap, "headerMap");
        }

        // 根据模板名找到对应模板配置
        String body = BoxSys.getStringFromMap(modelMap, "body");
        if (body != null) {
            this.body = BoxSys.getBoxModel(body);
            this.bodyMap = BoxSys.getStringFromMap(modelMap, "bodyMap");
        }

        // 根据模板名找到对应模板配置
        String footer = BoxSys.getStringFromMap(modelMap, "footer");
        if (footer != null) {
            this.footer = BoxSys.getBoxModel(footer);
            this.footerMap = BoxSys.getStringFromMap(modelMap, "footerMap");
        }

        return true;
    }
}
