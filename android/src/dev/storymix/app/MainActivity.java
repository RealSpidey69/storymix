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
    private static final int INK=0xfff5f3ff, MUTED=0xffc0bad2, BLUE=0xffd1b7ff,
        PAPER=0xff141119, WHITE=0xff241e2e, CORAL=0xffdecbff, RULE=0xff494052;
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
    private boolean original, comparing, artistScreen;
    private int intensity=100, tab, zoom=100, pan=50, placement=2;
    private boolean exporting;
    private final ExecutorService imageWork=Executors.newSingleThreadExecutor();
    private String captionOverride;
    private Draft song;
    private final ArrayDeque<EditState> history=new ArrayDeque<>(), future=new ArrayDeque<>();

    private LinearLayout tools, captionPanel, actionBar;
    private FrameLayout stage;
    private ScrollView controls;
    private boolean expanded;
    private static final class EditState {
        final int edits, intensity, zoom, pan, placement;
        final Draft song;
        final String mood, caption;
        EditState(int edits,int intensity,String mood,String caption,int zoom,int pan,int placement,Draft song){
            this.edits=edits;this.intensity=intensity;this.mood=mood;this.caption=caption;this.zoom=zoom;this.pan=pan;this.placement=placement;this.song=song;
        }
    }
    private LinearLayout root, draftPanel, editPanel, results, savedPanel;
    private TextView artistsButton, compare;
    private EditText searchInput;
    private CanvasPreview preview;
    private File pending;

    private static final class Draft {
        final String artist, title, art;
        final int rank, fit;
        Draft(String artist, String title, int rank, int fit) {
            this(artist,title,rank,fit,"");
        }
        Draft(String artist,String title,int rank,int fit,String art){
            this.artist=artist;this.title=title;this.rank=rank;this.fit=fit;this.art=art;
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
        restoreDraft();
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

    private GradientDrawable surface(int fill,int border,int radius) {
        GradientDrawable shape=new GradientDrawable();
        shape.setColor(fill);
        shape.setCornerRadius(dp(radius));
        if(border!=0)shape.setStroke(dp(1),border);
        return shape;
    }

    private TextView headline(String value,int size,int color) {
        TextView title=text(value,size,color,false);
        title.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        title.setLetterSpacing(-.03f);
        if(Build.VERSION.SDK_INT>=28)title.setAccessibilityHeading(true);
        return title;
    }

    private void rule(LinearLayout parent,int color) {
        View line=new View(this);
        line.setBackgroundColor(color);
        parent.addView(line,new LinearLayout.LayoutParams(-1,dp(1)));
    }

    private TextView text(String value,int size,int color,boolean bold) {
        TextView v=new TextView(this);
        v.setText(value);v.setTextSize(size);v.setTextColor(color);
        if(bold)v.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        return v;
    }

    private TextView button(String label, boolean primary, Runnable action) {
        Button v=new Button(this);
        v.setText(label); v.setTextSize(14); v.setAllCaps(false);
        v.setTextColor(primary?PAPER:INK);
        v.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        v.setGravity(Gravity.CENTER);v.setMinHeight(dp(48));v.setMinimumWidth(0);v.setMinWidth(0);
        v.setPadding(dp(12),dp(7),dp(12),dp(7));
        v.setBackground(new RippleDrawable(ColorStateList.valueOf(0x29244adb),
            surface(primary?CORAL:WHITE,0,14),null));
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
        box.setBackground(surface(WHITE,0,18));
        parent.addView(box,new LinearLayout.LayoutParams(-1,-2));return box;
    }

    private void page(String title,String action,Runnable onAction) {
        LinearLayout shell=col();shell.setBackgroundColor(PAPER);
        shell.setOnApplyWindowInsetsListener((view,insets)->{
            if(Build.VERSION.SDK_INT>=30){
                Insets bars=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
                view.setPadding(bars.left,bars.top,bars.right,bars.bottom);
                if(!artistScreen&&stage!=null){
                    stage.setVisibility(insets.isVisible(WindowInsets.Type.ime())?View.GONE:View.VISIBLE);
                }
                return WindowInsets.CONSUMED;
            }
            return insets;
        });
        if(Build.VERSION.SDK_INT<30) shell.setFitsSystemWindows(true);
        LinearLayout bar=row();bar.setPadding(dp(16),dp(4),dp(16),dp(4));
        weighted(bar,headline(title,artistScreen?25:22,INK));
        artistsButton=button(action,false,onAction);bar.addView(artistsButton);
        shell.addView(bar);
        if(!artistScreen){
            stage=new FrameLayout(this);
            LinearLayout.LayoutParams stageSize=new LinearLayout.LayoutParams(-1,0,1);
            stageSize.setMargins(dp(10),0,dp(10),0);
            shell.addView(stage,stageSize);
            tools=col();
            tools.setPadding(dp(10),dp(6),dp(10),0);
            shell.addView(tools);
        }
        controls=new ScrollView(this);controls.setFillViewport(artistScreen);
        root=col();root.setPadding(dp(10),dp(8),dp(10),dp(8));
        controls.addView(root);
        if(artistScreen){
            shell.addView(controls,new LinearLayout.LayoutParams(-1,0,1));
        }else{
            int available=getResources().getConfiguration().screenHeightDp;
            shell.addView(controls,new LinearLayout.LayoutParams(-1,dp(Math.min(310,Math.max(104,available*34/100)))));
            actionBar=row();actionBar.setPadding(dp(10),dp(7),dp(10),dp(7));
            shell.addView(actionBar);
        }
        setContentView(shell);
    }

    private void showStudio() {
        artistScreen=false;searchId++;
        page("Storymix","Artists"+(favorites.isEmpty()?"":" · "+favorites.size()),this::showArtists);
        stage.setBackground(surface(0xff211b29,0,22));
        stage.setClipToOutline(true);
        preview=new CanvasPreview();
        stage.addView(preview,new FrameLayout.LayoutParams(-1,-1));
        compare=button("Compare",false,()->{original=!original;updatePreview();});
        compare.setOnTouchListener((view,event)->{
            switch(event.getActionMasked()){
                case MotionEvent.ACTION_DOWN:
                    comparing=true;preview.invalidate();return true;
                case MotionEvent.ACTION_UP:
                    if(original)view.performClick();
                    comparing=false;preview.invalidate();return true;
                case MotionEvent.ACTION_CANCEL:
                    comparing=false;preview.invalidate();return true;
                default:return true;
            }
        });
        compare.setBackground(new RippleDrawable(ColorStateList.valueOf(0x35ffffff),
            surface(0xdf191520,0x66ffffff,22),null));
        FrameLayout.LayoutParams comparePosition=new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.END);
        comparePosition.setMargins(0,dp(8),dp(8),0);stage.addView(compare,comparePosition);
        TextView choose=button("Photo",false,this::pickPhoto);
        choose.setContentDescription("Choose a photo");
        weighted(actionBar,choose);
        actionBar.addView(new View(this),new LinearLayout.LayoutParams(dp(8),1));
        weighted(actionBar,button("Share draft",true,this::previewExport));
        showToolbar();
        editPanel=panel(root);
        LinearLayout moodPanel=col();editPanel.addView(moodPanel); moodPanel.addView(headline("Mood",26,INK));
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
            background.addState(new int[]{android.R.attr.state_checked},surface(0xff413354,BLUE,12));
            background.addState(new int[]{},surface(PAPER,0,12));
            item.setBackground(background);
            RadioGroup.LayoutParams size=new RadioGroup.LayoutParams(0,-2,1);size.setMargins(dp(2),0,dp(2),0);
            radios.addView(item,size);item.setChecked(option.equals(mood));
            item.setOnClickListener(v->{
                if(mood.equals(option))return;
                remember();mood=option;song=null;original=false;updateDrafts();showEdits();showCaption();saveDraft();
            });
        }
        moodPanel.addView(radios);
        draftPanel=panel(root);
        captionPanel=panel(root);
        updateDrafts();showEdits();showCaption();showTab();
    }

    private void showToolbar(){
        tools.removeAllViews();
        LinearLayout bar=row();
        bar.setBackgroundColor(PAPER);
        String[] labels={"Looks","Music","Caption"};
        for(int i=0;i<labels.length;i++){
            int index=i;
            boolean active=expanded&&tab==i;
            TextView item=button(labels[i],active,()->{
                expanded=!(expanded&&tab==index);
                tab=index;showToolbar();showTab();
            });
            item.setSelected(active);
            if(i>0)bar.addView(new View(this),new LinearLayout.LayoutParams(dp(6),1));
            weighted(bar,item);
        }
        tools.addView(bar);
    }

    private void showTab(){
        editPanel.setVisibility(tab==0?View.VISIBLE:View.GONE);
        draftPanel.setVisibility(tab==1?View.VISIBLE:View.GONE);
        captionPanel.setVisibility(tab==2?View.VISIBLE:View.GONE);
        controls.setVisibility(expanded?View.VISIBLE:View.GONE);
        controls.scrollTo(0,0);
    }

    private LinearLayout lookControls;
    private void showEdits() {
        if(lookControls==null||lookControls.getParent()!=editPanel){
            lookControls=col();editPanel.addView(lookControls);
        }
        lookControls.removeAllViews();
        if(image==null)return;
        gap(lookControls,10);
        lookControls.addView(headline("Suggested edits",27,INK));
        LinearLayout options=row();
        addEdit(options,image.exposure(mood)>=0?"Brighten":"Dim",StoryImage.EXPOSURE);
        addEdit(options,image.colorLabel(mood),StoryImage.COLOR);
        lookControls.addView(options);
        TextView amount=text("Intensity · "+intensity+"%",14,MUTED,false);
        lookControls.addView(amount);
        SeekBar slider=new SeekBar(this);slider.setMax(150);slider.setProgress(intensity);
        slider.setContentDescription("Look intensity");
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onStartTrackingTouch(SeekBar bar){remember();}
            public void onProgressChanged(SeekBar bar,int value,boolean user){
                if(!user)return;
                intensity=value;amount.setText("Intensity · "+value+"%");
                original=false;updatePreview();saveDraft();
            }
            public void onStopTrackingTouch(SeekBar bar){showDraft();}
        });
        lookControls.addView(slider);
        android.widget.LinearLayout crop=col();
        crop.addView(adjustment("Crop zoom",100,200,zoom,value->zoom=value));
        crop.addView(adjustment("Vertical framing",0,100,pan,value->pan=value));
        LinearLayout.LayoutParams cropSize=new LinearLayout.LayoutParams(-1,-2);
        crop.setVisibility(View.GONE);
        lookControls.addView(button("Crop controls",false,()->crop.setVisibility(crop.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE)));
        lookControls.addView(crop,cropSize);
        lookControls.addView(button("Try sample photo",false,this::sample));
        pair(lookControls,button("Undo",false,()->step(history,future)),button("Redo",false,()->step(future,history)));
    }

    private void addEdit(LinearLayout box,String label,int bit) {
        LinearLayout tile=col();
        View thumb=new View(this){
            @Override protected void onDraw(Canvas canvas){
                if(image==null)return;
                canvas.save();
                int width=getHeight()*9/16;
                canvas.translate((getWidth()-width)/2f,0);
                canvas.clipRect(0,0,width,getHeight());
                image.draw(canvas,width,getHeight(),mood,bit,"",1f,zoom,pan,placement);
                canvas.restore();
            }
        };
        thumb.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        tile.addView(thumb,new LinearLayout.LayoutParams(-1,dp(100)));
        CheckBox toggle=new CheckBox(this);toggle.setText(label);toggle.setTextSize(14);
        toggle.setTextColor(INK);toggle.setMinHeight(dp(48));toggle.setChecked((edits&bit)!=0);
        toggle.setOnCheckedChangeListener((b,on)->{
            remember();
            if(on)edits|=bit;else edits&=~bit;
            original=false;updatePreview();showDraft();saveDraft();
        });
        tile.addView(toggle);
        weighted(box,tile);
    }

    private EditState snapshot(){
        return new EditState(edits,intensity,mood,captionOverride,zoom,pan,placement,song);
    }

    private void remember(){
        if(history.size()==30)history.removeFirst();
        history.addLast(snapshot());
        future.clear();
    }

    private void step(ArrayDeque<EditState> from, ArrayDeque<EditState> to){
        if(from.isEmpty()){toast("No more changes.");return;}
        to.addLast(snapshot());
        EditState previous=from.removeLast();
        edits=previous.edits;intensity=previous.intensity;mood=previous.mood;captionOverride=previous.caption;
        zoom=previous.zoom;pan=previous.pan;placement=previous.placement;song=previous.song;
        original=false;showStudio();saveDraft();
    }

    private LinearLayout adjustment(String name,int min,int max,int current,java.util.function.IntConsumer update){
        LinearLayout box=col();
        TextView label=text(name+" · "+current+"%",14,MUTED,false);
        SeekBar bar=new SeekBar(this);bar.setMax(max-min);bar.setProgress(current-min);
        bar.setContentDescription(name);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            private boolean tracking;
            public void onStartTrackingTouch(SeekBar source){remember();tracking=true;}
            public void onProgressChanged(SeekBar source,int value,boolean user){
                if(!user)return;
                if(!tracking)remember();
                update.accept(min+value);label.setText(name+" · "+(min+value)+"%");
                original=false;updatePreview();saveDraft();
            }
            public void onStopTrackingTouch(SeekBar source){tracking=false;}
        });
        box.addView(label);box.addView(bar);return box;
    }

    private void showCaption(){
        captionPanel.removeAllViews();
        captionPanel.addView(headline("Caption",28,INK));
        EditText field=new EditText(this);
        field.setText(caption());field.setTextColor(INK);
        field.setFilters(new InputFilter[]{new InputFilter.LengthFilter(100)});
        field.setHint("Write a caption");field.setTextSize(16);
        field.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence value,int start,int count,int after){}
            public void onTextChanged(CharSequence value,int start,int before,int count){
                if(!Objects.equals(captionOverride,value.toString())){
                    remember();captionOverride=value.toString();updatePreview();saveDraft();
                }
            }
            public void afterTextChanged(Editable value){}
        });
        captionPanel.addView(field);
        CheckBox include=new CheckBox(this);include.setText("Include in exported image");
        include.setChecked((edits&StoryImage.CAPTION)!=0);
        include.setOnCheckedChangeListener((button,on)->{
            remember();
            if(on)edits|=StoryImage.CAPTION;else edits&=~StoryImage.CAPTION;
            updatePreview();showDraft();saveDraft();
        });
        captionPanel.addView(include);
        LinearLayout positions=row();
        String[] labels={"Top","Middle","Bottom"};
        for(int i=0;i<labels.length;i++){
            int position=i;
            weighted(positions,button(labels[i],placement==i,()->{
                if(placement==position)return;
                remember();placement=position;updatePreview();saveDraft();showCaption();
            }));
        }
        captionPanel.addView(positions);
        captionPanel.addView(button("Copy caption",false,()->copy(caption())));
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
            image.draw(canvas,width,height,mood,original||comparing?0:edits,caption(),intensity/100f,original||comparing?100:zoom,original||comparing?50:pan,placement);canvas.restore();
        }
    }

    private void updatePreview(){
        if(preview==null||artistScreen)return;
        compare.setText(original?"Show edits":"Hold to compare");
        compare.setContentDescription(original?"Show edited preview":"Hold to see the original. Activate to switch views.");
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
            if(choice!=null)candidates.add(new Draft(entry.getKey(),choice.optString("trackName"),10+(fit>0?2:0),fit,choice.optString("artworkUrl100")));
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
        if(song!=null){
            for(int i=0;i<drafts.size();i++){
                Draft d=drafts.get(i);
                if(d.title.equals(song.title)&&d.artist.equals(song.artist)){song=d;selected=i;break;}
            }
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
        if(captionOverride!=null)return captionOverride;
        if(catalog==null||image==null)return "";
        JSONObject config=catalog.optJSONObject("moods").optJSONObject(mood);
        JSONArray captions=config.optJSONArray("captions");
        int offset=image.light<.36?1:image.light>.68?2:0;
        return captions.optString((selected+offset)%captions.length());
    }

    private void showDraft() {
        draftPanel.removeAllViews();
        draftPanel.addView(headline("Story draft",28,INK));
        if(drafts.isEmpty())return;
        Draft draft=song==null?drafts.get(selected):song;
        int score=70+draft.fit+Integer.bitCount(edits&StoryImage.CAPTION)*4
            +(int)Math.round(Integer.bitCount(edits&(StoryImage.COLOR|StoryImage.EXPOSURE))*4*Math.min(1,intensity/100.0));
        LinearLayout track=row();
        if(!draft.art.isEmpty()){
            ImageView art=new ImageView(this);art.setScaleType(ImageView.ScaleType.CENTER_CROP);
            track.addView(art,new LinearLayout.LayoutParams(dp(48),dp(48)));
            loadArtwork(draft.art,art);
        }
        weighted(track,headline(draft.title,30,INK));
        gap(draftPanel,8);
        draftPanel.addView(track);
        rule(draftPanel,RULE);
        gap(draftPanel,6);
        draftPanel.addView(text(draft.artist+"  ·  Story Fit "+score+"/100",14,BLUE,true));
        draftPanel.addView(text(draft.fit==0?"Favorite artist pick. Mood match is uncertain.":"Score reflects mood match and applied edits.",13,MUTED,false));
        gap(draftPanel,8);
        draftPanel.addView(button("Copy song and artist",false,()->copy(draft.title+" — "+draft.artist)));
        for(int i=0;i<drafts.size();i++){
            int index=i;
            Draft option=drafts.get(i);
            if(option.title.equals(draft.title)&&option.artist.equals(draft.artist))continue;
            gap(draftPanel,5);
            draftPanel.addView(button(option.title+" · "+option.artist,false,()->{
                remember();captionOverride=caption();selected=index;song=option;
                showDraft();updatePreview();saveDraft();
            }));
        }
        gap(draftPanel,5);
        pair(draftPanel,button("Find a song",true,this::findSong),button("Favorite artists",false,this::showArtists));
    }

    private void findSong(){
        LinearLayout body=col();body.setPadding(dp(16),dp(10),dp(16),dp(10));
        EditText query=new EditText(this);query.setSingleLine(true);query.setHint("Song or artist");
        query.setFilters(new InputFilter[]{new InputFilter.LengthFilter(120)});
        query.setContentDescription("Search for a song");
        query.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        body.addView(query);
        LinearLayout matches=col();
        ScrollView area=new ScrollView(this);area.addView(matches);
        body.addView(area,new LinearLayout.LayoutParams(-1,dp(Math.min(290,getResources().getConfiguration().screenHeightDp/3))));
        android.app.AlertDialog dialog=new android.app.AlertDialog.Builder(this).setTitle("Find a song")
            .setView(body).setNegativeButton("Close",null).create();
        int[] revision={0};
        Runnable search=()->{
            int request=++revision[0];
            matches.removeAllViews();
            String term=query.getText().toString().trim();
            if(term.length()<2){
                matches.addView(text("Enter at least two characters.",14,MUTED,false));return;
            }
            matches.addView(text("Searching Apple Music…",14,MUTED,false));
            network.execute(()->{
                JSONArray found=null;
                try{found=MusicCatalog.searchTracks(term);}catch(Exception ignored){}
                JSONArray tracks=found;
                main.post(()->{
                    if(isDestroyed()||!dialog.isShowing()||revision[0]!=request)return;
                    matches.removeAllViews();
                    if(tracks==null){matches.addView(text("Search unavailable. Try again.",14,MUTED,false));return;}
                    if(tracks.length()==0)matches.addView(text("No songs found. Try a different title.",14,MUTED,false));
                    for(int i=0;i<tracks.length();i++){
                        JSONObject track=tracks.optJSONObject(i);
                        Draft option=new Draft(track.optString("artistName"),track.optString("trackName"),0,
                            genreMatch(track.optString("primaryGenreName"))?5:0,track.optString("artworkUrl100"));
                        matches.addView(button(option.title+" · "+option.artist,false,()->{
                            remember();captionOverride=caption();song=option;
                            showDraft();updatePreview();saveDraft();dialog.dismiss();
                        }));
                    }
                });
            });
        };
        body.addView(button("Search catalog",true,search));
        query.setOnEditorActionListener((field,action,event)->{
            if(action!=android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH)return false;
            search.run();return true;
        });
        dialog.show();
    }

    private final android.util.LruCache<String,Bitmap> artwork=new android.util.LruCache<>(16);
    private void loadArtwork(String address,ImageView view){
        Bitmap cached=artwork.get(address);
        if(cached!=null){view.setImageBitmap(cached);return;}
        network.execute(()->{
            Bitmap bitmap=MusicCatalog.artwork(address);
            if(bitmap!=null)main.post(()->{if(!isDestroyed()){artwork.put(address,bitmap);view.setImageBitmap(bitmap);}});
        });
    }

    private void showArtists() {
        artistScreen=true;
        page("Artists","Back",this::leaveArtists);
        root.setFocusableInTouchMode(true);root.requestFocus();
        searchInput=new EditText(this);searchInput.setSingleLine();searchInput.setHint("Search favorite artists");
        searchInput.setContentDescription("Search artists in Apple Music");
        searchInput.setTextSize(16);searchInput.setTextColor(INK);searchInput.setHintTextColor(MUTED);
        searchInput.setPadding(dp(15),dp(8),dp(15),dp(8));searchInput.setMinHeight(dp(52));
        searchInput.setBackground(surface(WHITE,RULE,14));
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

    @Override public void onBackPressed(){if(artistScreen)leaveArtists();else if(expanded){expanded=false;showToolbar();showTab();}else super.onBackPressed();}

    private void showSaved() {
        savedPanel.removeAllViews();savedPanel.addView(headline("Saved artists",27,INK));
        if(favorites.isEmpty())savedPanel.addView(text("Your saved artists will appear here.",14,MUTED,false));
        for(String name:new ArrayList<>(favorites.keySet())) artistRow(savedPanel,name,favorites.get(name));
    }

    private void search(String query){
        int run=++searchId;
        results.removeAllViews();
        if(query.length()<2){results.addView(text("Enter at least two characters to search Apple Music.",14,MUTED,false));return;}
        results.addView(text("Searching Apple Music…",14,MUTED,false));
        main.postDelayed(()->{
            if(run!=searchId||!artistScreen||isDestroyed())return;
            network.execute(()->{
                try{
                    JSONArray rows=MusicCatalog.artists(query);
                    main.post(()->{
                        if(run!=searchId||!artistScreen||isDestroyed())return;
                        results.removeAllViews();
                        if(rows.length()==0)results.addView(text("No artists found. Try another spelling.",14,MUTED,false));
                        for(int i=0;i<rows.length();i++){
                            JSONObject item=rows.optJSONObject(i);
                            artistRow(results,item.optString("artistName"),item.optLong("artistId"));
                        }
                    });
                }catch(Exception failure){main.post(()->{
                    if(run!=searchId||!artistScreen||isDestroyed())return;
                    results.removeAllViews();
                    results.addView(text("Artist search is unavailable. Check your connection and retry.",14,MUTED,false));
                    results.addView(button("Retry search",false,()->search(query)));
                });}
            });
        },300);
    }

    private void artistRow(LinearLayout list,String name,long id){
        gap(list,5);LinearLayout line=row();line.setPadding(dp(12),dp(4),dp(4),dp(4));
        line.setBackground(surface(WHITE,0,18));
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
                main.post(()->{loading.remove(id);if(isDestroyed())return;if(loaded!=null)live.put(id,loaded);if(!artistScreen)updateDrafts();});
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
        image=new StoryImage(bitmap);edits=ALL;intensity=100;original=false;captionOverride=null;song=null;history.clear();future.clear();zoom=100;pan=50;placement=2;
        savePhoto(bitmap);
        if(!artistScreen){showEdits();updateDrafts();showCaption();}
        saveDraft();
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

    private void previewExport(){
        if(image==null)return;
        ImageView frame=new ImageView(this);
        Bitmap bitmap=image.render(mood,edits,caption(),intensity/100f,zoom,pan,placement);
        frame.setImageBitmap(bitmap);frame.setAdjustViewBounds(true);
        frame.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout container=col();container.setGravity(Gravity.CENTER);
        container.addView(frame,new LinearLayout.LayoutParams(-1,dp(Math.min(440,getResources().getConfiguration().screenHeightDp/2))));
        android.app.AlertDialog dialog=new android.app.AlertDialog.Builder(this)
            .setTitle("Share draft").setMessage("Add the image to Instagram, then find your track in the Music sticker.").setView(container)
            .setNegativeButton("Back",null).setNeutralButton("Save",(d,w)->export(false))
            .setPositiveButton("Share",(d,w)->export(true)).create();
        dialog.setOnDismissListener(d->{frame.setImageDrawable(null);bitmap.recycle();});
        dialog.show();
    }

    private android.util.AtomicFile draftPhoto(){
        return new android.util.AtomicFile(new File(getFilesDir(),"draft.jpg"));
    }

    private void savePhoto(Bitmap bitmap){
        android.util.AtomicFile file=draftPhoto();
        FileOutputStream output=null;
        try{
            output=file.startWrite();
            if(!bitmap.compress(Bitmap.CompressFormat.JPEG,93,output))throw new IOException("Cannot encode image");
            file.finishWrite(output);
        }catch(IOException failure){
            if(output!=null)file.failWrite(output);
            toast("Could not save the draft photo.");
        }
    }

    private void saveDraft(){
        Draft active=song==null?(drafts.isEmpty()?null:drafts.get(selected)):song;
        SharedPreferences.Editor saved=getPreferences(0).edit().putString("draftMood",mood)
            .putInt("draftZoom",zoom).putInt("draftPan",pan).putInt("draftPlacement",placement)
            .putInt("draftEdits",edits).putInt("draftIntensity",intensity).putString("draftCaption",captionOverride);
        if(active!=null)saved.putString("draftSong",active.title).putString("draftArtist",active.artist)
            .putInt("draftFit",active.fit).putString("draftArt",active.art);
        saved.apply();
    }

    private void restoreDraft(){
        SharedPreferences saved=getPreferences(0);
        String previousMood=saved.getString("draftMood",mood);
        if(Arrays.asList(moods).contains(previousMood))mood=previousMood;
        edits=saved.getInt("draftEdits",ALL)&ALL;
        intensity=Math.max(0,Math.min(150,saved.getInt("draftIntensity",100)));
        zoom=Math.max(100,Math.min(200,saved.getInt("draftZoom",100)));
        pan=Math.max(0,Math.min(100,saved.getInt("draftPan",50)));
        placement=Math.max(0,Math.min(2,saved.getInt("draftPlacement",2)));
        captionOverride=saved.getString("draftCaption",null);
        String title=saved.getString("draftSong","");
        if(!title.isEmpty())song=new Draft(saved.getString("draftArtist",""),title,0,saved.getInt("draftFit",0),saved.getString("draftArt",""));
        try(InputStream input=draftPhoto().openRead()){
            Bitmap restored=BitmapFactory.decodeStream(input);
            if(restored!=null)image=new StoryImage(restored);
        }catch(IOException ignored){}
    }

    @Override protected void onStop(){saveDraft();super.onStop();}

    private void export(boolean share){
        if(image==null||exporting||(!share&&pending!=null))return;
        File folder=new File(getCacheDir(),"shared");
        if(!folder.isDirectory()&&!folder.mkdirs()){toast("Could not prepare the image.");return;}
        File[] old=folder.listFiles();if(old!=null)for(File file:old)if(System.currentTimeMillis()-file.lastModified()>86400000L)file.delete();
        File file=new File(folder,"storymix-"+UUID.randomUUID()+".jpg");
        StoryImage source=image;
        String selectedMood=mood, text=caption();
        int selectedEdits=edits, selectedZoom=zoom, selectedPan=pan, selectedPlacement=placement;
        float strength=intensity/100f;
        exporting=true;
        toast("Preparing Story image…");
        imageWork.execute(()->{
            Bitmap bitmap=null;
            boolean ready=false;
            try(OutputStream output=new FileOutputStream(file)){
                bitmap=source.render(selectedMood,selectedEdits,text,strength,selectedZoom,selectedPan,selectedPlacement);
                ready=bitmap.compress(Bitmap.CompressFormat.JPEG,93,output);
            }catch(IOException|RuntimeException failure){ready=false;}
            finally{if(bitmap!=null)bitmap.recycle();}
            if(!ready)file.delete();
            boolean encoded=ready;
            main.post(()->{
                exporting=false;
                if(isDestroyed()||isFinishing()){file.delete();return;}
                if(encoded)sendExport(file,share);else toast("Could not prepare the image.");
            });
        });
    }

    private void sendExport(File file,boolean share){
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
    @Override protected void onDestroy(){main.removeCallbacksAndMessages(null);network.shutdownNow();imageWork.shutdown();super.onDestroy();}
}
