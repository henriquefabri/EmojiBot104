package br.emojibot;
import android.app.*;import android.content.*;import android.graphics.*;import android.hardware.display.*;import android.media.*;import android.media.projection.*;import android.os.*;import android.util.DisplayMetrics;import android.view.WindowManager;import java.nio.ByteBuffer;
public class CaptureService extends Service {
 static volatile int[] pixels; static volatile int width,height; static volatile long frame;
 private MediaProjection projection; private VirtualDisplay display; private ImageReader reader; private HandlerThread worker;
 public IBinder onBind(Intent i){return null;}
 public int onStartCommand(Intent i,int flags,int id){
 if(i==null){stopSelf();return START_NOT_STICKY;}
 NotificationManager nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel("capture","Captura do jogo",NotificationManager.IMPORTANCE_LOW));
 startForeground(104,new Notification.Builder(this,"capture").setSmallIcon(android.R.drawable.ic_menu_camera).setContentTitle("EmojiBot: captura ativa").setContentText("Captura local autorizada").build());
 try{projection=getSystemService(MediaProjectionManager.class).getMediaProjection(i.getIntExtra("result",0),i.getParcelableExtra("data"));worker=new HandlerThread("frames");worker.start();Handler handler=new Handler(worker.getLooper());
 projection.registerCallback(new MediaProjection.Callback(){public void onStop(){stopSelf();}},handler);
 DisplayMetrics m=new DisplayMetrics();getSystemService(WindowManager.class).getDefaultDisplay().getRealMetrics(m);width=m.widthPixels;height=m.heightPixels;
 reader=ImageReader.newInstance(width,height,PixelFormat.RGBA_8888,2);
 reader.setOnImageAvailableListener(r->{try(Image image=r.acquireLatestImage()){if(image==null)return;Image.Plane p=image.getPlanes()[0];ByteBuffer buf=p.getBuffer();int stride=p.getRowStride(),step=p.getPixelStride();int[] out=new int[width*height];for(int y=0;y<height;y+=4)for(int x=0;x<width;x+=4){int k=y*stride+x*step;if(k+2<buf.limit())out[y*width+x]=0xff000000|((buf.get(k)&255)<<16)|((buf.get(k+1)&255)<<8)|(buf.get(k+2)&255);}pixels=out;frame++;}catch(Exception ignored){}},handler);
 display=projection.createVirtualDisplay("EmojiBot",width,height,m.densityDpi,DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,reader.getSurface(),null,handler);
 }catch(Exception e){stopSelf();}return START_NOT_STICKY;}
 public void onDestroy(){if(display!=null)display.release();if(reader!=null)reader.close();if(projection!=null)projection.stop();if(worker!=null)worker.quitSafely();pixels=null;super.onDestroy();}
}