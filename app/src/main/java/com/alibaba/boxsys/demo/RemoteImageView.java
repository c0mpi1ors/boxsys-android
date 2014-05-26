package com.alibaba.boxsys.demo;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.widget.ImageView;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * [name]
 * <p/>
 * [description]
 * <p/>
 * Created by chunyi.zhoucy on 14-5-19.
 */
public class RemoteImageView extends ImageView {

    private final String TAG = RemoteImageView.class.getName();

    // 要加载的图片URL
    private String url;

    private Handler handler = new Handler(){

        @Override
        public void handleMessage(Message msg) {

            Bitmap bitmap = (Bitmap)msg.obj;
            setImageBitmap(bitmap);
        }
    };

    public RemoteImageView(Context context) {
        super(context);
    }

    static Map<String, Bitmap> imagePool = new HashMap<String, Bitmap>();

    /**
     * 异步加载图片
     *
     * @param url        加载的图片URL
     */
    private void loadImageData(final String url) {

        new Thread(){
            @Override
            public void run() {

                Bitmap bitmap = imagePool.get(url);
                if (bitmap == null) {
                    byte[] data = getByteByUrl(url);
                    if (data!=null){
                        bitmap = BitmapFactory.decodeByteArray(data, 0, data.length);
                        if (bitmap!=null) {
                            imagePool.put(url, bitmap);
                        }
                    }
                }

                if (bitmap!=null) {
                    Message msg = handler.obtainMessage(1);
                    msg.obj = bitmap;
                    handler.sendMessage(msg);
                }

            }
        }.start();
    }

    /**
     * 设置新的图片
     *
     * @param url
     */
    public void setUrl(String url) {
        this.url = url;
        if(url == null || url.equals("")) {
            Log.d(TAG, "the remote url can not be null");
            return;
        }
        Log.d(TAG, "set remote image url : "+url);
        loadImageData(url);
    }

    /**
     * 加载图片流
     *
     * @param url        图片地址
     *
     * @return
     */
    private byte[] getByteByUrl(String url) {
        URL _url = null;
        HttpURLConnection connection = null;
        InputStream is = null;
        ByteArrayOutputStream bos = null;
        byte[] ret = null;
        try {
            _url = new URL(url);
            connection = (HttpURLConnection) _url.openConnection();
            connection.setDoInput(true);
            is = connection.getInputStream();
            bos = new ByteArrayOutputStream();
            byte[] buff = new byte[512];
            int len = -1;
            while((len = is.read(buff))!=-1) {
                bos.write(buff, 0, len);
            }
            ret = bos.toByteArray();
        } catch (Exception e0) {
            Log.e(TAG, e0.getMessage());
            return null;
        } finally {
            try {bos.close();} catch(Exception e){};
            try {is.close();} catch(Exception e){};
            try {connection.disconnect();} catch(Exception e){};
        }
        return ret;
    }
}
