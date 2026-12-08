package com.gla.client;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int PICK_IMAGE = 4101;
    private static final int GREEN = Color.rgb(57,255,20);
    private static final int BG = Color.rgb(5,9,7);
    private static final Palette[] PALETTE = {
        new Palette("minecraft:white_concrete",207,213,214), new Palette("minecraft:orange_concrete",224,97,0),
        new Palette("minecraft:magenta_concrete",169,48,159), new Palette("minecraft:light_blue_concrete",36,137,199),
        new Palette("minecraft:yellow_concrete",241,175,21), new Palette("minecraft:lime_concrete",94,169,24),
        new Palette("minecraft:pink_concrete",214,101,143), new Palette("minecraft:gray_concrete",55,58,62),
        new Palette("minecraft:light_gray_concrete",125,125,115), new Palette("minecraft:cyan_concrete",21,119,136),
        new Palette("minecraft:purple_concrete",100,31,156), new Palette("minecraft:blue_concrete",44,46,143),
        new Palette("minecraft:brown_concrete",96,60,32), new Palette("minecraft:green_concrete",73,91,36),
        new Palette("minecraft:red_concrete",142,32,32), new Palette("minecraft:black_concrete",8,10,15),
        new Palette("minecraft:white_terracotta",209,178,161), new Palette("minecraft:orange_terracotta",161,83,37),
        new Palette("minecraft:magenta_terracotta",149,88,108), new Palette("minecraft:light_blue_terracotta",113,108,137),
        new Palette("minecraft:yellow_terracotta",186,133,35), new Palette("minecraft:lime_terracotta",103,117,52),
        new Palette("minecraft:pink_terracotta",160,77,78), new Palette("minecraft:gray_terracotta",57,42,35),
        new Palette("minecraft:light_gray_terracotta",135,107,98), new Palette("minecraft:cyan_terracotta",86,91,91),
        new Palette("minecraft:purple_terracotta",118,70,86), new Palette("minecraft:blue_terracotta",74,60,91),
        new Palette("minecraft:brown_terracotta",77,51,36), new Palette("minecraft:green_terracotta",76,83,42),
        new Palette("minecraft:red_terracotta",143,61,47), new Palette("minecraft:black_terracotta",37,23,16),
        new Palette("minecraft:terracotta",152,94,67), new Palette("minecraft:stone",125,125,125),
        new Palette("minecraft:web",225,225,225), new Palette("minecraft:diamond_ore",100,145,143),
        new Palette("minecraft:redstone_ore",120,76,70), new Palette("minecraft:gold_ore",143,140,105),
        new Palette("minecraft:iron_ore",136,130,126), new Palette("minecraft:emerald_ore",109,143,99),
        new Palette("minecraft:quartz_block",235,229,218)
    };

    private Uri imageUri;
    private TextView imageStatus, outputStatus, sizeStatus;
    private int mapsX=1, mapsZ=1;
    private Button generateButton;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        makeUi();
    }

    private void makeUi() {
        ScrollView scroll=new ScrollView(this);
        scroll.setBackgroundColor(BG);
        LinearLayout page=new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20),dp(24),dp(20),dp(30));
        scroll.addView(page);

        page.addView(label("G R E E N   L I G H T N I N G   A R T S",11,GREEN,true));
        TextView title=label("GLA CLIENT",34,Color.WHITE,true);
        title.setPadding(0,dp(8),0,0);
        page.addView(title);
        page.addView(label("ANDROID  •  ALPHA 0.1.0",12,0xFF8EA596,true));

        LinearLayout status=card();
        add(status,"STATUS DO PROJETO",11,GREEN,true);
        add(status,"Aplicativo Android independente",18,Color.WHITE,true);
        add(status,"Esta versão não depende do LeviLauncher. A ponte com o motor do Minecraft ainda está pendente.",13,0xFFB4C2B8,false);
        page.addView(status,lp(0,18));

        LinearLayout map=card();
        add(map,"01  /  AUTOMAPART",12,GREEN,true);
        add(map,"Planejador de mapas",21,Color.WHITE,true);
        add(map,"Importe uma imagem para gerar o plano de blocos e a lista de materiais. A paleta atual é aproximada.",13,0xFFB4C2B8,false);
        Button choose=button("ESCOLHER IMAGEM");
        choose.setOnClickListener(v->chooseImage());
        map.addView(choose,lp(12,6));
        imageStatus=label("Nenhuma imagem selecionada",12,0xFF9BAFA2,false);
        map.addView(imageStatus);
        Button size=button("TAMANHO: 1 × 1 MAPA");
        size.setOnClickListener(v->chooseSize(size));
        map.addView(size,lp(10,6));
        sizeStatus=label("128 × 128 blocos",12,0xFF9BAFA2,false);
        map.addView(sizeStatus);
        generateButton=button("GERAR PLANO AUTOMAPART");
        generateButton.setOnClickListener(v->generatePlan());
        map.addView(generateButton,lp(12,6));
        outputStatus=label("Os CSV serão salvos em Downloads/GLA Client.",12,0xFFB4C2B8,false);
        map.addView(outputStatus);
        page.addView(map,lp(0,18));

        LinearLayout build=card();
        add(build,"02  /  AUTOBUILD",12,GREEN,true);
        add(build,"Construtor automático",21,Color.WHITE,true);
        add(build,"A lógica será baseada nas mecânicas documentadas do UNIVERSAL. Ainda não há ligação ao mundo do jogo nesta alpha.",13,0xFFB4C2B8,false);
        badge(build,"PONTE DO MOTOR PENDENTE");
        page.addView(build,lp(0,18));

        LinearLayout pvp=card();
        add(pvp,"03  /  PVP + ESP",12,GREEN,true);
        add(pvp,"Módulos de combate e visualização",21,Color.WHITE,true);
        add(pvp,"Gayto será usado como referência de comportamento e interface. Esta alpha ainda não lê entidades do Minecraft.",13,0xFFB4C2B8,false);
        badge(pvp,"PONTE DO MOTOR PENDENTE");
        page.addView(pvp,lp(0,18));

        TextView footer=label("GLA CLIENT  •  GREEN / BLACK  •  BUILD ALPHA",10,0xFF668071,true);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0,dp(16),0,0);
        page.addView(footer);
        setContentView(scroll);
    }

    private void chooseImage() {
        Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("image/*");
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(i,PICK_IMAGE);
    }

    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data) {
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode==PICK_IMAGE&&resultCode==RESULT_OK&&data!=null&&data.getData()!=null) {
            imageUri=data.getData();
            try { getContentResolver().takePersistableUriPermission(imageUri,Intent.FLAG_GRANT_READ_URI_PERMISSION); }
            catch(SecurityException ignored) { }
            imageStatus.setText("Imagem selecionada: "+imageUri.getLastPathSegment());
            outputStatus.setText("Pronto para gerar o plano.");
        }
    }

    private void chooseSize(Button sizeButton) {
        String[] choices={"1 × 1 mapa (128 × 128)","2 × 2 mapas (256 × 256)","3 × 5 mapas (384 × 640)"};
        new AlertDialog.Builder(this).setTitle("Tamanho do AutoMapArt").setItems(choices,(d,which)->{
            mapsX=which==0?1:(which==1?2:3);
            mapsZ=which==0?1:(which==1?2:5);
            sizeStatus.setText((mapsX*128)+" × "+(mapsZ*128)+" blocos");
            sizeButton.setText("TAMANHO: "+mapsX+" × "+mapsZ+" MAPAS");
        }).show();
    }

    private void generatePlan() {
        if(imageUri==null){chooseImage();return;}
        generateButton.setEnabled(false);
        outputStatus.setText("Processando imagem...");
        final Uri source=imageUri;
        final int mx=mapsX,mz=mapsZ;
        new Thread(()->{
            try {
                Bitmap original=decode(source);
                if(original==null)throw new IOException("Formato de imagem não reconhecido.");
                int w=mx*128,h=mz*128;
                Bitmap bmp=Bitmap.createScaledBitmap(original,w,h,true);
                if(bmp!=original)original.recycle();
                int[] indexes=new int[w*h];
                long[] counts=new long[PALETTE.length];
                for(int y=0;y<h;y++)for(int x=0;x<w;x++){
                    int c=bmp.getPixel(x,y);
                    int ix=nearest(Color.red(c),Color.green(c),Color.blue(c));
                    indexes[y*w+x]=ix;counts[ix]++;
                }
                bmp.recycle();
                String stamp=new SimpleDateFormat("yyyyMMdd-HHmmss",Locale.US).format(new Date());
                String plan="GLA-MapArt-Plan-"+stamp+".csv";
                String materials="GLA-MapArt-Materials-"+stamp+".csv";
                saveCsv(plan,out->{
                    out.write("x,z,map_x,map_z,block_id\n");
                    for(int z=0;z<h;z++)for(int x=0;x<w;x++)
                        out.write(x+","+z+","+(x/128)+","+(z/128)+","+PALETTE[indexes[z*w+x]].id+"\n");
                });
                saveCsv(materials,out->{
                    out.write("block_id,quantity\n");
                    long total=0;
                    for(int i=0;i<PALETTE.length;i++)if(counts[i]>0){out.write(PALETTE[i].id+","+counts[i]+"\n");total+=counts[i];}
                    out.write("TOTAL,"+total+"\n");
                });
                int kinds=0;for(long n:counts)if(n>0)kinds++;
                String report="Plano gerado: "+w+" × "+h+" blocos.\n"+plan+"\n"+materials+"\n\nTotal: "+(w*h)+" blocos; "+kinds+" tipos.\nPasta: Downloads/GLA Client";
                runOnUiThread(()->{outputStatus.setText(report);generateButton.setEnabled(true);Toast.makeText(this,"Plano exportado.",Toast.LENGTH_LONG).show();});
            }catch(Exception e){
                String msg=e.getMessage()==null?"Erro desconhecido":e.getMessage();
                runOnUiThread(()->{outputStatus.setText("Falha: "+msg);generateButton.setEnabled(true);});
            }
        }).start();
    }

    private Bitmap decode(Uri uri)throws IOException{
        BitmapFactory.Options b=new BitmapFactory.Options();b.inJustDecodeBounds=true;
        try(InputStream in=getContentResolver().openInputStream(uri)){if(in==null)throw new IOException("Falha ao abrir imagem.");BitmapFactory.decodeStream(in,null,b);}
        int sample=1;while(b.outWidth/sample>4096||b.outHeight/sample>4096)sample*=2;
        BitmapFactory.Options o=new BitmapFactory.Options();o.inSampleSize=sample;
        try(InputStream in=getContentResolver().openInputStream(uri)){if(in==null)throw new IOException("Falha ao reler imagem.");return BitmapFactory.decodeStream(in,null,o);}
    }

    private int nearest(int r,int g,int b){
        int best=0;long bestD=Long.MAX_VALUE;
        for(int i=0;i<PALETTE.length;i++){Palette p=PALETTE[i];long dr=r-p.r,dg=g-p.g,db=b-p.b;long d=3*dr*dr+4*dg*dg+2*db*db;if(d<bestD){bestD=d;best=i;}}
        return best;
    }

    private interface Writer{void write(BufferedWriter out)throws IOException;}
    private void saveCsv(String name,Writer action)throws IOException{
        if(Build.VERSION.SDK_INT>=29){
            ContentValues v=new ContentValues();
            v.put(MediaStore.MediaColumns.DISPLAY_NAME,name);
            v.put(MediaStore.MediaColumns.MIME_TYPE,"text/csv");
            v.put(MediaStore.MediaColumns.RELATIVE_PATH,Environment.DIRECTORY_DOWNLOADS+"/GLA Client");
            v.put(MediaStore.MediaColumns.IS_PENDING,1);
            Uri uri=getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,v);
            if(uri==null)throw new IOException("Não foi possível criar "+name);
            try{
                OutputStream stream=getContentResolver().openOutputStream(uri);
                if(stream==null)throw new IOException("Falha ao gravar "+name);
                try(BufferedWriter out=new BufferedWriter(new OutputStreamWriter(stream,StandardCharsets.UTF_8))){action.write(out);}
                ContentValues ready=new ContentValues();ready.put(MediaStore.MediaColumns.IS_PENDING,0);
                getContentResolver().update(uri,ready,null,null);
            }catch(Exception e){getContentResolver().delete(uri,null,null);if(e instanceof IOException)throw(IOException)e;throw new IOException(e);}
        }else{
            java.io.File dir=new java.io.File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS),"GLA Client");
            if(!dir.exists()&&!dir.mkdirs())throw new IOException("Falha ao criar pasta.");
            try(BufferedWriter out=new BufferedWriter(new OutputStreamWriter(new java.io.FileOutputStream(new java.io.File(dir,name)),StandardCharsets.UTF_8))){action.write(out);}
        }
    }

    private LinearLayout card(){
        LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(dp(16),dp(16),dp(16),dp(16));
        GradientDrawable bg=new GradientDrawable();bg.setColor(0xFF0D1711);bg.setCornerRadius(dp(18));bg.setStroke(dp(1),0x6639FF14);l.setBackground(bg);return l;
    }
    private TextView label(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private void add(LinearLayout l,String s,int size,int color,boolean bold){TextView t=label(s,size,color,bold);t.setPadding(0,dp(3),0,dp(7));l.addView(t);}
    private Button button(String s){Button b=new Button(this);b.setText(s);b.setTextSize(12);b.setAllCaps(false);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setTextColor(0xFF020C05);GradientDrawable bg=new GradientDrawable();bg.setColor(GREEN);bg.setCornerRadius(dp(12));b.setBackground(bg);return b;}
    private void badge(LinearLayout l,String s){TextView t=label(s,10,GREEN,true);t.setPadding(dp(10),dp(8),dp(10),dp(8));GradientDrawable bg=new GradientDrawable();bg.setColor(0x2239FF14);bg.setCornerRadius(dp(8));t.setBackground(bg);l.addView(t);}
    private LinearLayout.LayoutParams lp(int top,int bottom){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(top);p.bottomMargin=dp(bottom);return p;}
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private static final class Palette{final String id;final int r,g,b;Palette(String id,int r,int g,int b){this.id=id;this.r=r;this.g=g;this.b=b;}}
}
