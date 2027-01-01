package app.tabletlauncher;

import android.app.Activity;
import android.appwidget.AppWidgetHost;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;

/** Separate, on-demand widget picker; no persistent service or polling. */
public final class WidgetPickerActivity extends Activity {
    private AppWidgetHost host;
    private AppWidgetManager manager;
    private LinearLayout rows;
    private static final int BIND_WIDGET=31, CONFIGURE_WIDGET=32;
    @Override public void onCreate(Bundle state){super.onCreate(state);getWindow().setStatusBarColor(0xffedf0f5);getWindow().setNavigationBarColor(0xffedf0f5);host=new AppWidgetHost(this,0x5357);manager=AppWidgetManager.getInstance(this);ScrollView scroll=new ScrollView(this);rows=new LinearLayout(this);rows.setPadding(24,24,24,24);rows.setOrientation(LinearLayout.VERTICAL);scroll.addView(rows);setContentView(scroll);loadProviders();}
    private void loadProviders(){List<AppWidgetProviderInfo> list=manager.getInstalledProviders();for(AppWidgetProviderInfo info:list){TextView row=new TextView(this);CharSequence label=info.loadLabel(getPackageManager());row.setText(label==null?info.provider.getPackageName():label);row.setTextSize(18);row.setPadding(12,18,12,18);row.setMinHeight(56);row.setOnClickListener(v->addWidget(info));rows.addView(row);}}
    private void addWidget(AppWidgetProviderInfo info){int id=host.allocateAppWidgetId();if(manager.bindAppWidgetIdIfAllowed(id,info.provider)){configureOrReturn(id,info);}else{Intent bind=new Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id).putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER,info.provider);startActivityForResult(bind,BIND_WIDGET);}}
    private void configureOrReturn(int id,AppWidgetProviderInfo info){if(info.configure!=null){Intent i=new Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE).setComponent(info.configure).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id);startActivityForResult(i,CONFIGURE_WIDGET);}else finishWith(id,info);}
    @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==BIND_WIDGET){if(result==RESULT_OK){int id=data==null?-1:data.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,-1);if(id>=0){AppWidgetProviderInfo info=manager.getAppWidgetInfo(id);if(info!=null){configureOrReturn(id,info);return;}}}finish();}else if(request==CONFIGURE_WIDGET){if(result==RESULT_OK){int id=data==null?-1:data.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,-1);AppWidgetProviderInfo info=id<0?null:manager.getAppWidgetInfo(id);if(info!=null)finishWith(id,info);}else finish();}}
    private void finishWith(int id,AppWidgetProviderInfo info){Intent out=new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id).putExtra("provider",info.provider.flattenToString());setResult(RESULT_OK,out);finish();}
}
