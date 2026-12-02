package dev.storymix.app;

import android.app.Activity;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.*;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import org.json.*;

public final class MainActivity extends Activity {
    private static final int INK=0xff101930, MUTED=0xff45536e, BLUE=0xff244adb, PAPER=0xfff7f8fc;
    private static final int ALL=StoryImage.EXPOSURE | StoryImage.COLOR | StoryImage.CAPTION;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final ExecutorService network = Executors.newFixedThreadPool(3);
    private final Map<Long, JSONArray> live = new HashMap<>();
    private final Set<Long> loading = new HashSet<>();
    private final LinkedHashMap<String, Long> favorites = new LinkedHashMap<>();
    private final ArrayList<Draft> drafts = new ArrayList<>();
    private final String[] moods = {"Nostalgic","Chill","Romantic","Hype"};
    private JSONObject catalog;
    private StoryImage image;
    private String mood = moods[0];
    private int selected = 0, edits = ALL, searchId, photoId;
    private boolean original, artistScreen;
    private LinearLayout root, draftPanel, editPanel, results, savedPanel;
    private TextView artistsButton, compare;
    private EditText searchInput;
    private CanvasPreview preview;
    private File pending;

    private static final class Draft {
        final String artist, title;
        final int rank, fit;
        Draft(String artist, String title, int rank, int fit) {
            this.artist=artist; this.title=title; this.rank=rank; this.fit=fit;
        }
    }

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        if (saved != null && saved.getString("export") != null) {
            pending = new File(new File(getCacheDir(),"shared"), saved.getString("export"));
        }
        try (InputStream data=getAssets().open("catalog.json"); InputStream sample=getAssets().open("demo.jpg")) {
            catalog=new JSONObject(MusicCatalog.read(data, 64000));
            image=new StoryImage(BitmapFactory.decodeStream(sample));
            JSONObject stored=new JSONObject(getPreferences(0).getString("artists","{}"));
            for (Iterator<String> it=stored.keys();it.hasNext();) {
                String artist=it.next();
                favorites.put(artist,stored.getLong(artist));
            }
        } catch (Exception failure) { toast("Could not open the Storymix starter files."); }
        showStudio();
        loadFavoriteTracks();
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        if (pending != null) state.putString("export",pending.getName());
        super.onSaveInstanceState(state);
    }

    private int dp(float value) {return Math.round(value*getResources().getDisplayMetrics().density);}
    private LinearLayout col() {LinearLayout v=new LinearLayout(this); v.setOrientation(LinearLayout.VERTICAL);return v;}
    private LinearLayout row() {LinearLayout v=new LinearLayout(this);v.setGravity(Gravity.CENTER_VERTICAL);return v;}

    private GradientDrawable glass(int color, int border, int radius) {
        GradientDrawable shape = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{color,Color.argb(Color.alpha(color),Math.max(0,Color.red(color)-9),
                Math.max(0,Color.green(color)-5),Color.blue(color))});
        shape.setCornerRadius(dp(radius));
        shape.setStroke(dp(1),border);
        return shape;
    }

    private TextView text(String value,int size,int color,boolean bold) {
        TextView v=new TextView(this);
        v.setText(value);v.setTextSize(size);v.setTextColor(color);
        if(bold)v.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        return v;
    }

    private TextView button(String label, boolean primary, Runnable action) {
        TextView v=new Button(this);
        v.setText(label); v.setTextSize(14); ((Button)v).setAllCaps(false);
        v.setTextColor(primary?Color.WHITE:INK);
        v.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        v.setGravity(Gravity.CENTER);v.setMinHeight(dp(48));v.setMinimumWidth(0);((Button)v).setMinWidth(0);
        v.setPadding(dp(12),dp(7),dp(12),dp(7));
        v.setBackground(new RippleDrawable(ColorStateList.valueOf(0x29244adb),
            glass(primary?BLUE:0xf2ffffff,primary?0xff657ff1:0xffdce3f1,24),null));
        v.setOnClickListener(view->action.run());
        return v;
    }

    private void gap(LinearLayout box,int height) {box.addView(new View(this),new LinearLayout.LayoutParams(1,dp(height)));}
    private void weighted(LinearLayout box,View view) {box.addView(view,new LinearLayout.LayoutParams(0,-2,1));}
    private void pair(LinearLayout box,View first,View second) {
        LinearLayout r=row();weighted(r,first);r.addView(new View(this),new LinearLayout.LayoutParams(dp(8),1));weighted(r,second);box.addView(r);
    }
    private LinearLayout panel(LinearLayout parent) {
        LinearLayout box=col();box.setPadding(dp(14),dp(14),dp(14),dp(14));
        box.setBackground(glass(0xfaffffff,0xffdce3f1,22));
        parent.addView(box,new LinearLayout.LayoutParams(-1,-2));return box;
    }

    private void page(String title,String action,Runnable onAction) {
        LinearLayout shell=col();shell.setBackgroundColor(PAPER);
        shell.setOnApplyWindowInsetsListener((view,insets)->{
            if(Build.VERSION.SDK_INT>=30){
                Insets bars=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
                view.setPadding(bars.left,bars.top,bars.right,bars.bottom);
                return WindowInsets.CONSUMED;
            }
            return insets;
        });
        if(Build.VERSION.SDK_INT<30) shell.setFitsSystemWindows(true);
        LinearLayout bar=row();bar.setPadding(dp(18),dp(8),dp(18),dp(8));
        bar.setBackground(glass(0xf5ffffff,0xffe1e6f1,0));
        weighted(bar,text(title,25,INK,true));
        artistsButton=button(action,false,onAction);bar.addView(artistsButton);
        shell.addView(bar);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);
        root=col();root.setPadding(dp(16),dp(14),dp(16),dp(22));
        scroll.addView(root);shell.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(shell);
    }

    private void showStudio() {
        artistScreen=false;searchId++;
        page("Storymix","Artists"+(favorites.isEmpty()?"":" · "+favorites.size()),this::showArtists);
        FrameLayout photo=new FrameLayout(this);
        photo.setBackground(glass(0xff1c2640,0xff354465,22));
        photo.setClipToOutline(true);
        preview=new CanvasPreview();photo.addView(preview,new FrameLayout.LayoutParams(-1,-1));
        compare=button("Before",false,()->{original=!original;updatePreview();});
        compare.setBackground(new RippleDrawable(ColorStateList.valueOf(0x30244adb),
            glass(0xe9ffffff,0xfff4f7ff,24),null));
        FrameLayout.LayoutParams overlay=new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.END);
        overlay.setMargins(0,dp(10),dp(10),0);photo.addView(compare,overlay);
        int height=Math.min(340,Math.max(200,getResources().getConfiguration().screenHeightDp/3));
        root.addView(photo,new LinearLayout.LayoutParams(-1,dp(height)));
        gap(root,8);
        pair(root,button("Choose photo",true,this::pickPhoto),button("Use sample",false,this::sample));
        gap(root,12);
        editPanel=panel(root);
        gap(root,12);
        LinearLayout moodPanel=panel(root); moodPanel.addView(text("Mood",18,INK,true));
        gap(moodPanel,5);
        RadioGroup radios=new RadioGroup(this);radios.setOrientation(LinearLayout.HORIZONTAL);
        for(String option:moods){
            RadioButton item=new RadioButton(this);
            item.setId(View.generateViewId());item.setText(option);item.setTextColor(INK);
            item.setButtonDrawable(null);item.setGravity(Gravity.CENTER);item.setTextSize(13);
            item.setMinHeight(dp(48));item.setPadding(dp(2),0,dp(2),0);
            item.setTextColor(new ColorStateList(new int[][]{{android.R.attr.state_checked},{}},new int[]{BLUE,INK}));
            item.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
            android.graphics.drawable.StateListDrawable background=new android.graphics.drawable.StateListDrawable();
            background.addState(new int[]{android.R.attr.state_checked},glass(0xffe8eeff,0xff879de8,18));
            background.addState(new int[]{},glass(0xfff3f6fc,0xffeef1f9,18));
            item.setBackground(background);
            RadioGroup.LayoutParams size=new RadioGroup.LayoutParams(0,-2,1);size.setMargins(dp(2),0,dp(2),0);
            radios.addView(item,size);item.setChecked(option.equals(mood));
            item.setOnClickListener(v->{mood=option;selected=0;edits=ALL;original=false;updateDrafts();showEdits();});
        }
        moodPanel.addView(radios);
        gap(root,12);draftPanel=panel(root);
        gap(root,12);
        LinearLayout export=panel(root);export.addView(text("Finish in Instagram",19,INK,true));
        export.addView(text("Add the exported image to your Story, then find the song in the Music sticker.",14,MUTED,false));
        gap(export,8);
        pair(export,button("Share image",true,()->export(true)),button("Save image",false,()->export(false)));
        updateDrafts();showEdits();
    }

    private void showEdits() {
        editPanel.removeAllViews();
        editPanel.addView(text("Suggested edits",18,INK,true));
        if(image==null)return;
        LinearLayout options=row();
        String exposure=image.exposure(mood)>=0?"Brighten":"Dim";
        addEdit(options,exposure,StoryImage.EXPOSURE);
        addEdit(options,image.colorLabel(mood),StoryImage.COLOR);
        addEdit(options,"Caption",StoryImage.CAPTION);
        editPanel.addView(options);
    }

    private void addEdit(LinearLayout box,String label,int bit) {
        CheckBox toggle=new CheckBox(this);toggle.setText(label);toggle.setTextSize(13);
        toggle.setTextColor(INK);toggle.setMinHeight(dp(48));toggle.setChecked((edits&bit)!=0);
        toggle.setOnCheckedChangeListener((b,on)->{
            if(on)edits|=bit;else edits&=~bit;
            original=false;updatePreview();showDraft();
        });
        weighted(box,toggle);
    }

    private final class CanvasPreview extends View {
        CanvasPreview(){super(MainActivity.this);setContentDescription("Story image preview");}
        @Override protected void onDraw(Canvas canvas){
            super.onDraw(canvas); if(image==null)return;
            int height=getHeight(),width=height*9/16;
            if(width>getWidth()){width=getWidth();height=width*16/9;}
            if(width<=0||height<=0)return;
            canvas.save();canvas.translate((getWidth()-width)/2f,(getHeight()-height)/2f);
            canvas.clipRect(0,0,width,height);
            image.draw(canvas,width,height,mood,original?0:edits,caption());canvas.restore();
        }
    }

    private void updatePreview(){
        if(preview==null||artistScreen)return;
        compare.setText(original?"After":"Before");
        compare.setContentDescription(original?"Show edited preview":"Show original preview");
        preview.invalidate();
    }

    private void updateDrafts() {
        if(catalog==null||artistScreen)return;
        Draft previous=drafts.isEmpty()?null:drafts.get(Math.min(selected,drafts.size()-1));
        ArrayList<Draft> candidates=new ArrayList<>();
        JSONArray tracks=catalog.optJSONArray("tracks");
        if(tracks!=null) for(int i=0;i<tracks.length();i++){
            JSONArray t=tracks.optJSONArray(i);if(t==null)continue;
            boolean primary=mood.equals(t.optString(2));
            if(!primary&&!mood.equals(t.optString(3)))continue;
            String artist=t.optString(0);
            candidates.add(new Draft(artist,t.optString(1),(favorite(artist)?10:0)+(primary?4:3),primary?12:5));
        }
        for(Map.Entry<String,Long> entry:favorites.entrySet()){
            JSONArray items=live.get(entry.getValue());
            if(items==null||items.length()==0)continue;
            JSONObject choice=items.optJSONObject(0);
            int fit=0;
            for(int i=0;i<items.length();i++){
                JSONObject candidate=items.optJSONObject(i);
                if(candidate!=null&&genreMatch(candidate.optString("primaryGenreName"))){choice=candidate;fit=5;break;}
            }
            if(choice!=null)candidates.add(new Draft(entry.getKey(),choice.optString("trackName"),10+(fit>0?2:0),fit));
        }
        candidates.sort((a,b)->Integer.compare(b.rank,a.rank));
        HashSet<String> distinct=new HashSet<>();drafts.clear();
        for(Draft draft:candidates){
            if(distinct.add((draft.artist+" "+draft.title).toLowerCase(Locale.ROOT)))drafts.add(draft);
            if(drafts.size()==3)break;
        }
        selected=0;
        if(previous!=null)for(int i=0;i<drafts.size();i++){
            Draft d=drafts.get(i);if(d.artist.equals(previous.artist)&&d.title.equals(previous.title))selected=i;
        }
        showDraft();updatePreview();
    }

    private boolean favorite(String name){for(String saved:favorites.keySet())if(saved.equalsIgnoreCase(name))return true;return false;}
    private boolean genreMatch(String value) {
        String genre=value.toLowerCase(Locale.ROOT);
        switch(mood){
            case "Hype":return genre.matches(".*(dance|electronic|hip-hop|house).*");
            case "Chill":return genre.matches(".*(jazz|ambient|acoustic|songwriter).*");
            case "Romantic":return genre.matches(".*(jazz|r&b|soul).*");
            default:return genre.matches(".*(oldies|classic|folk|songwriter).*");
        }
    }

    private String caption(){
        if(catalog==null||image==null)return "";
        JSONObject config=catalog.optJSONObject("moods").optJSONObject(mood);
        JSONArray captions=config.optJSONArray("captions");
        int offset=image.light<.36?1:image.light>.68?2:0;
        return captions.optString((selected+offset)%captions.length());
    }

    private void showDraft() {
        draftPanel.removeAllViews();
        draftPanel.addView(text("Story draft",19,INK,true));
        if(drafts.isEmpty())return;
        Draft draft=drafts.get(selected);
        int score=70+draft.fit+Integer.bitCount(edits)*4;
        draftPanel.addView(text(draft.title,25,INK,true));
        draftPanel.addView(text(draft.artist+"  ·  Story Fit "+score+"/100",14,BLUE,true));
        draftPanel.addView(text(draft.fit==0?"Favorite artist pick. Mood match is uncertain.":"Score reflects mood match and applied edits.",13,MUTED,false));
        gap(draftPanel,8);draftPanel.addView(text(caption(),16,INK,false));gap(draftPanel,8);
        pair(draftPanel,button("Copy song",false,()->copy(draft.title+" — "+draft.artist)),button("Copy caption",false,()->copy(caption())));
        if(drafts.size()>1){gap(draftPanel,5);draftPanel.addView(button("Next draft",false,()->{
            selected=(selected+1)%drafts.size();showDraft();updatePreview();
        }));}
    }

    private void showArtists() {
        artistScreen=true;
        page("Artists","Back",this::leaveArtists);
        root.setFocusableInTouchMode(true);root.requestFocus();
        searchInput=new EditText(this);searchInput.setSingleLine();searchInput.setHint("Search favorite artists");
        searchInput.setContentDescription("Search artists in Apple Music");
        searchInput.setTextSize(16);searchInput.setTextColor(INK);searchInput.setHintTextColor(MUTED);
        searchInput.setPadding(dp(15),dp(8),dp(15),dp(8));searchInput.setMinHeight(dp(52));
        searchInput.setBackground(glass(0xffffffff,0xffc9d4ed,22));
        searchInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(120)});
        root.addView(searchInput,new LinearLayout.LayoutParams(-1,-2));
        gap(root,10);results=col();root.addView(results);gap(root,12);savedPanel=panel(root);showSaved();
        searchInput.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            public void onTextChanged(CharSequence s,int start,int before,int count){search(s.toString().trim());}
            public void afterTextChanged(Editable s){}
        });
        search("");
    }

    private void leaveArtists(){
        if(searchInput!=null)((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE))
            .hideSoftInputFromWindow(searchInput.getWindowToken(),0);
        showStudio();
    }

    @Override public void onBackPressed(){if(artistScreen)leaveArtists();else super.onBackPressed();}

    private void showSaved() {
        savedPanel.removeAllViews();savedPanel.addView(text("Saved artists",18,INK,true));
        if(favorites.isEmpty())savedPanel.addView(text("Your saved artists will appear here.",14,MUTED,false));
        for(String name:new ArrayList<>(favorites.keySet())) artistRow(savedPanel,name,favorites.get(name));
    }

    private void search(String query){
        int run=++searchId;
        results.removeAllViews();
        if(query.length()<2){results.addView(text("Enter at least two characters to search Apple Music.",14,MUTED,false));return;}
        results.addView(text("Searching Apple Music…",14,MUTED,false));
        main.postDelayed(()->{
            if(run!=searchId||!artistScreen)return;
            network.execute(()->{
                try{
                    JSONArray rows=MusicCatalog.artists(query);
                    main.post(()->{
                        if(run!=searchId||!artistScreen)return;
                        results.removeAllViews();
                        if(rows.length()==0)results.addView(text("No artists found. Try another spelling.",14,MUTED,false));
                        for(int i=0;i<rows.length();i++){
                            JSONObject item=rows.optJSONObject(i);
                            artistRow(results,item.optString("artistName"),item.optLong("artistId"));
                        }
                    });
                }catch(Exception failure){main.post(()->{
                    if(run!=searchId||!artistScreen)return;
                    results.removeAllViews();
                    results.addView(text("Artist search is unavailable. Check your connection and retry.",14,MUTED,false));
                    results.addView(button("Retry search",false,()->search(query)));
                });}
            });
        },300);
    }

    private void artistRow(LinearLayout list,String name,long id){
        gap(list,5);LinearLayout line=row();line.setPadding(dp(12),dp(4),dp(4),dp(4));
        line.setBackground(glass(0xfaffffff,0xffdce3f1,18));
        weighted(line,text(name,16,INK,true));
        TextView action=button(favorite(name)?"Remove":"Save",false,()->{
            if(favorite(name)){favorites.keySet().removeIf(item->item.equalsIgnoreCase(name));}
            else if(favorites.size()<30){favorites.put(name,id);}
            else{toast("You can save up to 30 artists.");return;}
            getPreferences(0).edit().putString("artists",new JSONObject(favorites).toString()).apply();
            showSaved();
            for(int i=0;i<results.getChildCount();i++){
                View child=results.getChildAt(i);
                if(child instanceof LinearLayout&&child.getTag() instanceof String){
                    String artist=(String)child.getTag();
                    ((TextView)((LinearLayout)child).getChildAt(1)).setText(favorite(artist)?"Remove":"Save");
                }
            }
            loadFavoriteTracks();
        });
        line.setTag(name);line.addView(action);list.addView(line);
    }

    private void loadFavoriteTracks(){
        for(long id:favorites.values()){
            if(live.containsKey(id)||!loading.add(id))continue;
            network.execute(()->{
                JSONArray rows=null;
                try{rows=MusicCatalog.tracks(id);}catch(Exception ignored){}
                JSONArray loaded=rows;
                main.post(()->{loading.remove(id);if(loaded!=null)live.put(id,loaded);if(!artistScreen)updateDrafts();});
            });
        }
    }

    private void sample(){
        photoId++;
        try(InputStream data=getAssets().open("demo.jpg")){useImage(BitmapFactory.decodeStream(data));}
        catch(IOException failure){toast("Could not open the sample image.");}
    }

    private void useImage(Bitmap bitmap){
        if(bitmap==null){toast("Could not read this photo.");return;}
        image=new StoryImage(bitmap);edits=ALL;original=false;
        if(!artistScreen){showEdits();updateDrafts();}
    }

    private void pickPhoto(){
        launchPicker(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE),1);
    }
    private void launchPicker(Intent intent,int code){
        try{startActivityForResult(intent,code);}
        catch(ActivityNotFoundException failure){
            if(code==2&&pending!=null){pending.delete();pending=null;}
            toast("Android couldn’t open the file picker.");
        }
    }

    @Override protected void onActivityResult(int code,int result,Intent data){
        super.onActivityResult(code,result,data);
        Uri uri=result==RESULT_OK&&data!=null?data.getData():null;
        if(code==1&&uri!=null){
            int version=++photoId;
            network.execute(()->{
                Bitmap bitmap=null;
                try{
                    if(Build.VERSION.SDK_INT>=28){
                        bitmap=ImageDecoder.decodeBitmap(ImageDecoder.createSource(getContentResolver(),uri),(decoder,info,source)->{
                            int max=Math.max(info.getSize().getWidth(),info.getSize().getHeight());
                            decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
                            if(max>2200)decoder.setTargetSampleSize((max+2199)/2200);
                        });
                    }else{
                        BitmapFactory.Options opts=new BitmapFactory.Options();opts.inJustDecodeBounds=true;
                        try(InputStream input=getContentResolver().openInputStream(uri)){BitmapFactory.decodeStream(input,null,opts);}
                        opts.inSampleSize=1;
                        while(Math.max(opts.outHeight,opts.outWidth)/opts.inSampleSize>2200)opts.inSampleSize*=2;
                        opts.inJustDecodeBounds=false;
                        try(InputStream input=getContentResolver().openInputStream(uri)){bitmap=BitmapFactory.decodeStream(input,null,opts);}
                    }
                }catch(IOException|RuntimeException ignored){}
                Bitmap decoded=bitmap;
                main.post(()->{if(version==photoId&&!isDestroyed())useImage(decoded);else if(decoded!=null)decoded.recycle();});
            });
        }
        if(code==2&&pending!=null){
            File file=pending;pending=null;
            try{
                if(uri==null)return;
                try(InputStream input=new FileInputStream(file);OutputStream output=getContentResolver().openOutputStream(uri)){
                    if(output==null)throw new IOException("No destination");
                    byte[] bytes=new byte[8192];int size;
                    while((size=input.read(bytes))!=-1)output.write(bytes,0,size);
                }
                toast("Story image saved.");
            }catch(IOException|SecurityException failure){toast("Could not save the image.");}
            finally{file.delete();}
        }
    }

    private void export(boolean share){
        if(image==null||(!share&&pending!=null))return;
        File folder=new File(getCacheDir(),"shared");
        if(!folder.isDirectory()&&!folder.mkdirs()){toast("Could not prepare the image.");return;}
        File[] old=folder.listFiles();if(old!=null)for(File file:old)if(System.currentTimeMillis()-file.lastModified()>86400000L)file.delete();
        File file=new File(folder,"storymix-"+UUID.randomUUID()+".jpg");
        Bitmap bitmap=image.render(mood,edits,caption());
        try(OutputStream output=new FileOutputStream(file)){
            if(!bitmap.compress(Bitmap.CompressFormat.JPEG,93,output))throw new IOException("Cannot encode");
        }catch(IOException failure){file.delete();toast("Could not prepare the image.");return;}
        finally{bitmap.recycle();}
        if(!share){
            pending=file;
            launchPicker(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                .setType("image/jpeg").putExtra(Intent.EXTRA_TITLE,"storymix-story.jpg"),2);
            return;
        }
        Uri uri=Uri.parse("content://dev.storymix.app.story/"+file.getName());
        Intent send=new Intent(Intent.ACTION_SEND).setType("image/jpeg")
            .putExtra(Intent.EXTRA_STREAM,uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        send.setClipData(ClipData.newUri(getContentResolver(),"Story image",uri));
        startActivity(Intent.createChooser(send,"Share Story image"));
    }

    private void copy(String value){
        ((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Storymix",value));
        toast("Copied.");
    }
    private void toast(String value){Toast.makeText(this,value,Toast.LENGTH_SHORT).show();}
    @Override protected void onDestroy(){main.removeCallbacksAndMessages(null);network.shutdownNow();super.onDestroy();}
}
