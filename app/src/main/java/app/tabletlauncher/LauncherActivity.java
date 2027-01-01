package app.tabletlauncher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.LauncherActivityInfo;
import android.content.pm.LauncherApps;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.UserHandle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewConfiguration;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** A small, offline Android HOME surface. */
public final class LauncherActivity extends Activity {
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final Map<String, Drawable.ConstantState> iconCache = new HashMap<>();
    private final List<AppEntry> apps = new ArrayList<>();
    private final List<String> favorites = new ArrayList<>();
    private final List<HomeItem> homeItems = new ArrayList<>();
    private SharedPreferences prefs;
    private LauncherApps launcherApps;
    private LauncherApps.Callback packageCallback;
    private FrameLayout root;
    private LinearLayout pageContent;
    private LinearLayout dock;
    private TextView dots;
    private int page = 0;
    private int columns = 6;
    private int pageSize = 18;
    private boolean libraryOpen = false;
    private Uri customWallpaper;
    private Bitmap wallpaperBitmap;
    private static final int PICK_WALLPAPER = 4401;

    private static final class AppEntry {
        final String label, pkg, cls;
        final UserHandle user;
        final LauncherActivityInfo info;
        AppEntry(String l, String p, String c, UserHandle u, LauncherActivityInfo i) { label=l; pkg=p; cls=c; user=u; info=i; }
        String key() { return pkg + "/" + cls; }
    }
    private static final class HomeItem {
        String key, folder, title;
        HomeItem(String k) { key=k; }
        JSONObject json() { JSONObject o=new JSONObject(); try { o.put("key",key); if(folder!=null)o.put("folder",folder); if(title!=null)o.put("title",title); } catch(Exception ignored){} return o; }
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs=getSharedPreferences("home",MODE_PRIVATE);
        Window w=getWindow(); w.setStatusBarColor(Color.TRANSPARENT); w.setNavigationBarColor(Color.TRANSPARENT);
        w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        launcherApps=(LauncherApps)getSystemService(LAUNCHER_APPS_SERVICE);
        loadState(); buildShell(); discover(); registerPackageCallback();
    }
    private void loadState() {
        try { JSONArray a=new JSONArray(prefs.getString("items","[]")); for(int i=0;i<a.length();i++){JSONObject o=a.getJSONObject(i); HomeItem h=new HomeItem(o.getString("key")); h.folder=o.optString("folder",null); h.title=o.optString("title",null); homeItems.add(h);} } catch(Exception ignored){}
        try { JSONArray a=new JSONArray(prefs.getString("favorites","[]")); for(int i=0;i<a.length();i++)favorites.add(a.getString(i)); } catch(Exception ignored){}
        String uri=prefs.getString("wallpaper",null); if(uri!=null){customWallpaper=Uri.parse(uri);worker.execute(()->{Bitmap b=decodeWallpaper(customWallpaper);runOnUiThread(()->{if(!isFinishing()){wallpaperBitmap=b;root.setBackground(new LakeBackdrop(this));}});});}
    }
    private void saveState() {
        JSONArray a=new JSONArray(); for(HomeItem h:homeItems)a.put(h.json()); JSONArray f=new JSONArray(); for(String k:favorites)f.put(k);
        prefs.edit().putString("items",a.toString()).putString("favorites",f.toString()).apply();
    }
    private void registerPackageCallback() {
        packageCallback=new LauncherApps.Callback(){ public void onPackageAdded(String p,UserHandle u){ discover(); } public void onPackageRemoved(String p,UserHandle u){ discover(); } public void onPackageChanged(String p,UserHandle u){ discover(); } public void onPackagesAvailable(String[] p,UserHandle u,boolean r){discover();} public void onPackagesUnavailable(String[] p,UserHandle u,boolean r){discover();} };
    }
    @Override protected void onStart(){super.onStart();try{launcherApps.registerCallback(packageCallback);discover();}catch(Exception ignored){}}
    @Override protected void onStop(){try{launcherApps.unregisterCallback(packageCallback);}catch(Exception ignored){}super.onStop();}
    private void discover() {
        worker.execute(()->{
            List<AppEntry> found=new ArrayList<>();
            try { for(LauncherActivityInfo i:launcherApps.getActivityList(null, android.os.Process.myUserHandle())) { String label=i.getLabel().toString(); found.add(new AppEntry(label,i.getComponentName().getPackageName(),i.getComponentName().getClassName(),i.getUser(),i)); } } catch(Exception ignored){}
            Collections.sort(found,Comparator.comparing(x->x.label.toLowerCase(java.util.Locale.ROOT)));
            runOnUiThread(()->{apps.clear();apps.addAll(found); pruneAndSeed(); render();});
        });
    }
    private void pruneAndSeed() {
        Set<String> keys=new HashSet<>(); for(AppEntry a:apps)keys.add(a.key()); homeItems.removeIf(h->h.folder==null&&!h.key.startsWith("folder-")&&!keys.contains(h.key)); favorites.removeIf(k->!keys.contains(k));
        if(homeItems.isEmpty()) for(int i=0;i<Math.min(apps.size(),pageSize);i++)homeItems.add(new HomeItem(apps.get(i).key()));
        saveState();
    }
    private void buildShell() {
        root=new FrameLayout(this); root.setBackground(new LakeBackdrop(this)); setContentView(root);
        LinearLayout whole=new LinearLayout(this); whole.setOrientation(LinearLayout.VERTICAL); whole.setPadding(dp(24),dp(32),dp(24),dp(12)); root.addView(whole,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout top=new LinearLayout(this); top.setGravity(Gravity.CENTER_VERTICAL); TextView clock=text("",16,Color.WHITE); clock.setTypeface(null,1); clock.setShadowLayer(3,0,1,0x66000000); top.addView(clock,new LinearLayout.LayoutParams(0,dp(36),1));
        java.text.SimpleDateFormat fmt=new java.text.SimpleDateFormat("h:mm a   EEE, MMM d",java.util.Locale.getDefault()); clock.setText(fmt.format(new java.util.Date())); whole.addView(top);
        pageContent=new LinearLayout(this); pageContent.setGravity(Gravity.CENTER); whole.addView(pageContent,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout bottom=new LinearLayout(this); bottom.setOrientation(LinearLayout.VERTICAL); bottom.setGravity(Gravity.CENTER); dots=text("",18,Color.WHITE); dots.setShadowLayer(3,0,1,0x66000000); bottom.addView(dots); whole.addView(bottom,new LinearLayout.LayoutParams(-1,dp(28)));
        dock=new LinearLayout(this); dock.setGravity(Gravity.CENTER); dock.setPadding(dp(12),dp(10),dp(12),dp(10)); dock.setBackground(new SurfaceDrawable(0x66ffffff,dp(30))); FrameLayout.LayoutParams dlp=new FrameLayout.LayoutParams(-2,dp(76),Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL); dlp.setMargins(dp(22),0,dp(22),dp(16)); root.addView(dock,dlp);
        root.setOnTouchListener(new View.OnTouchListener(){float x,y; public boolean onTouch(View v,android.view.MotionEvent e){if(e.getAction()==0){x=e.getX();y=e.getY();return true;}if(e.getAction()==1){float dx=e.getX()-x;if(Math.abs(dx)>dp(70)){page=Math.max(0,Math.min(pageCount()-1,page+(dx<0?1:-1)));render();return true;}return true;}return true;}});
    }
    private int pageCount(){return Math.max(1,(homeItems.size()+pageSize-1)/pageSize);}
    private void render() {
        if(pageContent==null)return;
        int width=getResources().getDisplayMetrics().widthPixels; int dpw=(int)(width/getResources().getDisplayMetrics().density); columns=dpw>=1000?7:dpw>=700?6:4; pageSize=columns*3; page=Math.min(page,pageCount()-1);
        pageContent.removeAllViews();
        GridView grid=new GridView(this); grid.setNumColumns(columns); grid.setVerticalSpacing(dp(14)); grid.setHorizontalSpacing(dp(8)); grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH); grid.setSelector(android.R.color.transparent); grid.setAdapter(new HomeAdapter()); pageContent.addView(grid,new LinearLayout.LayoutParams(-1,-1));
        dots.setText(pageCount()>1?pageDots():""); renderDock();
    }
    private String pageDots(){StringBuilder s=new StringBuilder();for(int i=0;i<pageCount();i++)s.append(i==page?"●  ":"○  ");return s.toString().trim();}
    private final class HomeAdapter extends BaseAdapter {
        public int getCount(){int start=page*pageSize;return Math.min(pageSize,Math.max(0,homeItems.size()-start));}
        public Object getItem(int i){return homeItems.get(page*pageSize+i);} public long getItemId(int i){return i;}
        public View getView(int pos,View convert,ViewGroup parent){HomeItem item=(HomeItem)getItem(pos); AppEntry a=byKey(item.key); if(item.folder!=null)return appTile(null,item.title==null?"Folder":item.title,()->openFolder(item.folder),item); return appTile(a,a==null?"Unavailable":a.label,()->launch(a),item);}
    }
    private View appTile(AppEntry app,String label,Runnable tap,HomeItem home) {
        LinearLayout tile=new LinearLayout(this); tile.setOrientation(LinearLayout.VERTICAL); tile.setGravity(Gravity.CENTER); tile.setPadding(dp(4),dp(4),dp(4),dp(4)); tile.setContentDescription(label); tile.setFocusable(true); tile.setMinimumHeight(dp(76));
        ImageView icon=new ImageView(this); icon.setScaleType(ImageView.ScaleType.FIT_CENTER); icon.setImageDrawable(app==null?folderIcon():icon(app)); tile.addView(icon,new LinearLayout.LayoutParams(dp(56),dp(56)));
        TextView name=text(label,13,Color.WHITE); name.setGravity(Gravity.CENTER); name.setMaxLines(1); name.setShadowLayer(3,0,1,0x99000000); LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-1,dp(22));np.topMargin=dp(4);tile.addView(name,np);
        tile.setOnLongClickListener(v->{v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS); if(app!=null){v.startDragAndDrop(android.content.ClipData.newPlainText("app",app.key()),new View.DragShadowBuilder(v),app,0);return true;}folderActions(home);return true;});
        tile.setOnClickListener(v->{if(app!=null)tap.run();else openFolder(home.folder);});
        tile.setOnDragListener((v,e)->{if(e.getAction()==android.view.DragEvent.ACTION_DROP && app!=null){Object local=e.getLocalState();if(local instanceof AppEntry){makeFolder((AppEntry)local,app);return true;}}return true;});

        return tile;
    }
    private void homeActions(AppEntry a,HomeItem item){String[] choices={"Open",favorites.contains(a.key())?"Remove from Dock":"Add to Dock","App info","Remove from Home","Uninstall"};new AlertDialog.Builder(this).setTitle(a.label).setItems(choices,(d,w)->{if(w==0)launch(a);else if(w==1){if(favorites.contains(a.key()))favorites.remove(a.key());else if(favorites.size()<6)favorites.add(a.key());saveState();renderDock();}else if(w==2)appInfo(a);else if(w==3){if(item!=null)homeItems.remove(item);saveState();render();}else uninstall(a);}).show();}
    private void folderActions(HomeItem h){String[] c={"Rename folder","Remove app","Remove folder"};new AlertDialog.Builder(this).setItems(c,(d,w)->{if(w==0){EditText e=new EditText(this);e.setText(h.title);new AlertDialog.Builder(this).setTitle("Folder name").setView(e).setPositiveButton("Save",(dd,ww)->{h.title=e.getText().toString().trim();saveState();render();}).setNegativeButton("Cancel",null).show();}else if(w==1){String id=h.folder;homeItems.remove(h);List<HomeItem> left=new ArrayList<>();for(HomeItem x:homeItems)if(id.equals(x.folder))left.add(x);if(left.size()==1){left.get(0).folder=null;left.get(0).title=null;}saveState();render();}else{String id=h.folder;homeItems.removeIf(x->id.equals(x.folder));saveState();render();}}).show();}
    private void makeFolder(AppEntry from,AppEntry to){HomeItem first=null,second=null;for(HomeItem h:homeItems)if(h.folder==null&&h.key.equals(from.key()))first=h;for(HomeItem h:homeItems)if(h.folder==null&&h.key.equals(to.key()))second=h;if(first==null||second==null||first==second)return;String id="folder-"+System.nanoTime();first.folder=id;first.key=from.key();first.title="Folder";second.folder=id;second.key=to.key();homeItems.remove(second);homeItems.add(homeItems.indexOf(first)+1,second);saveState();render();}
    private void openFolder(String id){List<HomeItem> stored=new ArrayList<>();List<AppEntry> contents=new ArrayList<>();for(HomeItem h:homeItems)if(id.equals(h.folder)){AppEntry a=byKey(h.key);if(a!=null){contents.add(a);stored.add(h);}}if(contents.isEmpty())return;GridView g=new GridView(this);g.setNumColumns(Math.min(4,columns));g.setAdapter(new BaseAdapter(){public int getCount(){return contents.size();}public Object getItem(int i){return contents.get(i);}public long getItemId(int i){return i;}public View getView(int i,View c,ViewGroup p){AppEntry a=contents.get(i);HomeItem h=stored.get(i);return appTile(a,a.label,()->launch(a),h);}});new AlertDialog.Builder(this).setTitle("Folder").setView(g).setPositiveButton("Done",null).show();}
    private void renderDock(){if(dock==null)return;dock.removeAllViews();for(int i=0;i<favorites.size();i++){AppEntry a=byKey(favorites.get(i));if(a==null)continue;final int index=i;ImageView iv=new ImageView(this);iv.setImageDrawable(icon(a));iv.setScaleType(ImageView.ScaleType.FIT_CENTER);iv.setContentDescription(a.label);iv.setPadding(dp(9),dp(4),dp(9),dp(4));iv.setOnClickListener(v->launch(a));iv.setOnLongClickListener(v->{dockActions(a,index);return true;});iv.setOnDragListener((v,e)->{if(e.getAction()==android.view.DragEvent.ACTION_DROP&&e.getLocalState() instanceof String){String key=(String)e.getLocalState();favorites.remove(key);favorites.add(Math.min(index,favorites.size()),key);saveState();renderDock();return true;}return true;});iv.setOnLongClickListener(v->{v.startDragAndDrop(android.content.ClipData.newPlainText("favorite",a.key()),new View.DragShadowBuilder(v),a.key(),0);return true;});dock.addView(iv,new LinearLayout.LayoutParams(dp(68),dp(56)));}if(!favorites.isEmpty()){View sep=new View(this);sep.setBackgroundColor(0x88ffffff);LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(dp(1),dp(42));sp.setMargins(dp(4),0,dp(4),0);dock.addView(sep,sp);}TextView all=text("⠿",28,0xff243044);all.setGravity(Gravity.CENTER);all.setContentDescription("Open app library");all.setBackground(new SurfaceDrawable(0x77ffffff,dp(18)));all.setOnClickListener(v->showLibrary());all.setOnLongClickListener(v->{showSettings();return true;});dock.addView(all,new LinearLayout.LayoutParams(dp(56),dp(52)));}
    private void dockActions(AppEntry a,int index){String[] c={"Remove from Dock","Move left","Move right","App info"};new AlertDialog.Builder(this).setTitle(a.label).setItems(c,(d,w)->{if(w==0)favorites.remove(a.key());else if(w==1&&index>0)Collections.swap(favorites,index,index-1);else if(w==2&&index<favorites.size()-1)Collections.swap(favorites,index,index+1);else if(w==3)appInfo(a);saveState();renderDock();}).show();}
    private void showLibrary(){final android.app.Dialog dialog=new android.app.Dialog(this);dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(dp(16),dp(12),dp(16),dp(12));EditText search=new EditText(this);search.setSingleLine();search.setHint("Search apps");box.addView(search,new LinearLayout.LayoutParams(-1,dp(56)));GridView g=new GridView(this);g.setNumColumns(Math.min(6,columns));g.setVerticalSpacing(dp(10));final List<AppEntry> filtered=new ArrayList<>(apps);BaseAdapter adapter=new BaseAdapter(){public int getCount(){return filtered.size();}public Object getItem(int i){return filtered.get(i);}public long getItemId(int i){return i;}public View getView(int i,View c,ViewGroup p){AppEntry a=filtered.get(i);return appTile(a,a.label,()->{libraryOpen=false;dialog.dismiss();launch(a);},null);}};g.setAdapter(adapter);search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int af){}public void onTextChanged(CharSequence s,int st,int before,int count){String q=s.toString().toLowerCase(java.util.Locale.ROOT);filtered.clear();for(AppEntry a:apps)if(a.label.toLowerCase(java.util.Locale.ROOT).contains(q))filtered.add(a);adapter.notifyDataSetChanged();}public void afterTextChanged(android.text.Editable e){}});box.addView(g,new LinearLayout.LayoutParams(-1,0,1));dialog.setContentView(box);Window w=dialog.getWindow();if(w!=null){w.setBackgroundDrawable(new SurfaceDrawable(0xeeffffff,dp(24)));w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);WindowManager.LayoutParams lp=new WindowManager.LayoutParams();lp.copyFrom(w.getAttributes());lp.width=Math.min(getResources().getDisplayMetrics().widthPixels-dp(48),dp(900));lp.height=Math.min(getResources().getDisplayMetrics().heightPixels-dp(140),dp(620));lp.gravity=Gravity.CENTER;lp.dimAmount=.28f;w.setAttributes(lp);}dialog.setOnDismissListener(d->libraryOpen=false);dialog.show();w.setLayout(Math.min(getResources().getDisplayMetrics().widthPixels-dp(48),dp(900)),Math.min(getResources().getDisplayMetrics().heightPixels-dp(140),dp(620)));}
    private void showSettings(){String[] options={"Choose wallpaper","Reset app order","Manage favorite dock","Widgets","Android Home settings"};new AlertDialog.Builder(this).setTitle("Home settings").setItems(options,(d,w)->{if(w==0)pickWallpaper();else if(w==1){homeItems.clear();favorites.clear();pruneAndSeed();render();}else if(w==2)manageDock();else if(w==3)startActivity(new Intent(this,WidgetPickerActivity.class));else startActivity(new Intent(Settings.ACTION_HOME_SETTINGS));}).show();}
    private void manageDock(){List<String> names=new ArrayList<>();boolean[] selected=new boolean[apps.size()];for(int i=0;i<apps.size();i++){AppEntry a=apps.get(i);names.add(a.label);selected[i]=favorites.contains(a.key());}new AlertDialog.Builder(this).setTitle("Choose dock apps").setMultiChoiceItems(names.toArray(new String[0]),selected,(d,w,checked)->{AppEntry a=apps.get(w);if(checked&&!favorites.contains(a.key())&&favorites.size()<5){favorites.add(a.key());selected[w]=true;}else if(checked&&!favorites.contains(a.key())){Toast.makeText(this,"Dock is full",Toast.LENGTH_SHORT).show();((android.widget.ListView)((AlertDialog)d).getListView()).setItemChecked(w,false);}if(!checked)favorites.remove(a.key());saveState();}).setPositiveButton("Done",(d,w)->renderDock()).show();}
    private void onWidgetResult(int request,int result,Intent data){if(request==779&&result==RESULT_OK&&data!=null){int id=data.getIntExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_ID,-1);String flat=data.getStringExtra("provider");if(id>=0&&flat!=null){try{ComponentName provider=ComponentName.unflattenFromString(flat);android.appwidget.AppWidgetProviderInfo info=android.appwidget.AppWidgetManager.getInstance(this).getAppWidgetInfo(id);if(provider!=null&&info!=null){android.appwidget.AppWidgetHost host=new android.appwidget.AppWidgetHost(this,0x5357);android.appwidget.AppWidgetHostView view=host.createView(this,id,info);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(Math.min(info.minWidth,dp(480)),Math.min(info.minHeight,dp(220)));lp.gravity=Gravity.CENTER;pageContent.addView(view,0,lp);host.startListening();}}catch(Exception e){Toast.makeText(this,"Widget could not be placed",Toast.LENGTH_SHORT).show();}}}}
    @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==PICK_WALLPAPER&&result==RESULT_OK&&data!=null&&data.getData()!=null){try{Uri u=data.getData();getContentResolver().takePersistableUriPermission(u,data.getFlags()&Intent.FLAG_GRANT_READ_URI_PERMISSION);customWallpaper=u;prefs.edit().putString("wallpaper",u.toString()).apply();worker.execute(()->{Bitmap b=decodeWallpaper(u);runOnUiThread(()->{if(!isFinishing()){if(wallpaperBitmap!=null)wallpaperBitmap.recycle();wallpaperBitmap=b;root.setBackground(new LakeBackdrop(this));}});});}catch(Exception e){Toast.makeText(this,"Could not save wallpaper",Toast.LENGTH_SHORT).show();}}}
    private Bitmap decodeWallpaper(Uri uri){try(android.os.ParcelFileDescriptor fd=getContentResolver().openFileDescriptor(uri,"r")){if(fd==null)return null;BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;BitmapFactory.decodeFileDescriptor(fd.getFileDescriptor(),null,o);int max=Math.max(getResources().getDisplayMetrics().widthPixels,getResources().getDisplayMetrics().heightPixels);o.inSampleSize=1;while(o.outWidth/o.inSampleSize>max*2||o.outHeight/o.inSampleSize>max*2)o.inSampleSize*=2;o.inJustDecodeBounds=false;o.inPreferredConfig=Bitmap.Config.RGB_565;return BitmapFactory.decodeFileDescriptor(fd.getFileDescriptor(),null,o);}catch(Exception ignored){return null;}}
    private void launch(AppEntry a){if(a==null)return;try{launcherApps.startMainActivity(a.info.getComponentName(),a.user,null,null);}catch(Exception e){Toast.makeText(this,"App is unavailable",Toast.LENGTH_SHORT).show();}}
    private void appInfo(AppEntry a){startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+a.pkg)));}
    private void uninstall(AppEntry a){try{startActivity(new Intent(Intent.ACTION_DELETE,Uri.parse("package:"+a.pkg)));}catch(Exception ignored){}}
    private AppEntry byKey(String k){for(AppEntry a:apps)if(a.key().equals(k))return a;return null;}
    private Drawable icon(AppEntry a){Drawable.ConstantState state=iconCache.get(a.key());if(state!=null)return state.newDrawable(getResources());try{Drawable d=a.info.getBadgedIcon(0);if(d==null)d=getPackageManager().getActivityIcon(new ComponentName(a.pkg,a.cls));iconCache.put(a.key(),d.getConstantState());return d;}catch(Exception e){return getDrawable(android.R.drawable.sym_def_app_icon);}}
    private Drawable folderIcon(){return getDrawable(android.R.drawable.ic_menu_agenda);}
    private TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
    @Override public void onTrimMemory(int level){super.onTrimMemory(level);if(level>=TRIM_MEMORY_RUNNING_LOW){iconCache.clear();if(level>=TRIM_MEMORY_COMPLETE&&wallpaperBitmap!=null){wallpaperBitmap.recycle();wallpaperBitmap=null;}}}
    @Override protected void onDestroy(){if(packageCallback!=null)try{launcherApps.unregisterCallback(packageCallback);}catch(Exception ignored){}worker.shutdownNow();if(wallpaperBitmap!=null)wallpaperBitmap.recycle();super.onDestroy();}

    private static final class ViewConfigurationCompat { static long longPress(Context c){return android.view.ViewConfiguration.getLongPressTimeout();} }
    private static final class SurfaceDrawable extends android.graphics.drawable.Drawable {
        final Paint p=new Paint(3); final int color,radius; SurfaceDrawable(int c,int r){color=c;radius=r;}
        public void draw(Canvas c){android.graphics.Rect b=getBounds();p.setColor(color);c.drawRoundRect(new RectF(b),radius,radius,p);p.setColor(0x35ffffff);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1);c.drawRoundRect(new RectF(b.left+1,b.top+1,b.right-1,b.bottom-1),radius,radius,p);p.setStyle(Paint.Style.FILL);}
        public void setAlpha(int a){} public void setColorFilter(android.graphics.ColorFilter f){} public int getOpacity(){return -3;}
    }
    private final class LakeBackdrop extends android.graphics.drawable.Drawable {
        final Paint p=new Paint(3); final Context context; LakeBackdrop(Context c){context=c;}
        public void draw(Canvas c){float w=getBounds().width(),h=getBounds().height();p.setShader(new android.graphics.LinearGradient(0,0,0,h, new int[]{0xff557bb8,0xffe9b5ad,0xff294a63,0xff152b3a},null,android.graphics.Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,p);p.setShader(null);
            p.setColor(0xff43586a);Path m=new Path();m.moveTo(0,h*.48f);m.lineTo(w*.12f,h*.35f);m.lineTo(w*.22f,h*.43f);m.lineTo(w*.40f,h*.29f);m.lineTo(w*.52f,h*.42f);m.lineTo(w*.67f,h*.32f);m.lineTo(w*.82f,h*.44f);m.lineTo(w,h*.34f);m.lineTo(w,h*.68f);m.lineTo(0,h*.68f);m.close();c.drawPath(m,p);
            p.setColor(0xff193b43);c.drawRect(0,h*.53f,w,h*.68f,p);p.setShader(new android.graphics.LinearGradient(0,h*.55f,0,h,new int[]{0x884e8090,0x662e7181,0xaa173846},null,android.graphics.Shader.TileMode.CLAMP));c.drawRect(0,h*.55f,w,h,p);p.setShader(null);
            p.setColor(0x22ffffff);for(int i=0;i<7;i++)c.drawRect(w*(i+1)/9,h*(.70f+i*.025f),w*(i+1)/9+w*.08f,h*(.705f+i*.025f),p);
            if(wallpaperBitmap!=null){p.setAlpha(190);c.drawBitmap(wallpaperBitmap,null,new RectF(0,0,w,h),p);p.setAlpha(255);}
        }
        public void setAlpha(int a){} public void setColorFilter(android.graphics.ColorFilter f){} public int getOpacity(){return -3;}
    }
}
