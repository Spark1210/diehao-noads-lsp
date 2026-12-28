package com.diehao.noads;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TextView text = new TextView(this);
        text.setPadding(64, 64, 64, 64);
        text.setTextSize(16);
        text.setText("叠号去广告（LSPosed 模块）\n\n"
                + "作用域：叠号原版 com.ldjx.accountmanager\n\n"
                + "在 LSPosed 里启用本模块并勾选叠号原版后，重启叠号即可："
                + "赞助横幅、侧栏/「我」页赞助专区、顶栏赞助商入口、代理池内嵌赞助"
                + "和设置里的赞助开关都会被去掉，get_sponsors 数据请求被拦截返回空。\n\n"
                + "福利抽奖、公告、特别感谢不受影响。");
        setContentView(text);
    }
}
