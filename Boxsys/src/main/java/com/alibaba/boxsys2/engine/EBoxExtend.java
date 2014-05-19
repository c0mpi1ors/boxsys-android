package com.taobao.tao.ju.boxsys2.engine;

/**
 * EBoxExtend
 * <p/>
 * 枚举类型，列出了图像的各种缩放模式
 * <p/>
 * Created by chunyi.zhoucy on 14-1-9.
 */
public enum EBoxExtend {
    ExtendNone,   // 以模板中定义的像素1：1显示，不做任何等比扩展
    ExtendWidth,  // 以屏幕高度做等比依据，宽度任意扩展
    ExtendHeight, // 以屏幕宽度做等比依据，高度任意扩展，目前大部分都是以这个为主
    ExtendBoth    // 长和高都以外部框大小扩展，这意味着不是等比缩放
}
