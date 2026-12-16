package local.rustclear;

import java.lang.reflect.*;
import org.lwjgl.input.Keyboard;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import org.lwjgl.opengl.GL11;

@Mod(modid="rustclearcorner",name="RustClear Corner Map",version="4.2",clientSideOnly=true,acceptableRemoteVersions="*")
public final class CornerMap {
    // Cancel the physical press before Minecraft queues an attack or starts swinging.
    // The local server marks only the enabled player's AOTV, including after swaps.
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public void mouse(net.minecraftforge.client.event.MouseEvent event) {
        if(event.button!=0 || !event.buttonstate || shortcutFailed) return;
        try {
            if(screen.get(mc)!=null || world.get(mc)==null) return;
            Object s=server.invoke(mc);
            if(s==null) return;
            String host=(String)address.get(s);
            if(!"127.0.0.1:4972".equals(host) && !"localhost:4972".equalsIgnoreCase(host)) return;
            if(shortcut==null) shortcut=new Shortcut();
            shortcut.click(mc,event);
        } catch(Exception e) {
            shortcutFailed=true;
            e.printStackTrace();
        }
    }

    private Shortcut shortcut;
    private boolean shortcutFailed;
    private static final class Shortcut {
        final Class<?> game=type("client.Minecraft"), entity=type("entity.Entity"),
            stack=type("item.ItemStack"), action=type("network.play.client.C0BPacketEntityAction$Action");
        final Field player=game.getField("field_71439_g"), focus=game.getField("field_71415_G"),
            controller=game.getField("field_71442_b"), settings=game.getField("field_71474_y"),
            attack=type("client.settings.GameSettings").getField("field_74312_F"),
            yaw=entity.getField("field_70177_z"), pitch=entity.getField("field_70125_A"),
            ground=entity.getField("field_70122_E");
        final Method key=type("client.settings.KeyBinding").getMethod("func_151463_i"),
            held=type("entity.EntityLivingBase").getMethod("func_70694_bm"),
            tag=stack.getMethod("func_77978_p"),
            flag=type("nbt.NBTTagCompound").getMethod("func_74767_n",String.class),
            sneaking=type("client.entity.EntityPlayerSP").getMethod("func_70093_af"),
            sync=type("client.multiplayer.PlayerControllerMP").getDeclaredMethod("func_78750_j"),
            network=game.getMethod("func_147114_u"),
            send=type("client.network.NetHandlerPlayClient").getMethod("func_147297_a",type("network.Packet"));
        final Constructor<?> pose=type("network.play.client.C0BPacketEntityAction").getConstructor(entity,action),
            use=type("network.play.client.C08PacketPlayerBlockPlacement").getConstructor(stack),
            look=type("network.play.client.C03PacketPlayer$C05PacketPlayerLook").getConstructor(float.class,float.class,boolean.class);
        final Object start,stop;

        Shortcut() throws Exception {
            sync.setAccessible(true);
            Method valueOf=action.getMethod("valueOf",String.class);
            start=valueOf.invoke(null,"START_SNEAKING");
            stop=valueOf.invoke(null,"STOP_SNEAKING");
        }

        void click(Object mc,net.minecraftforge.client.event.MouseEvent event) throws ReflectiveOperationException {
            Object p=player.get(mc);
            if(p==null || !focus.getBoolean(mc) || (Integer)key.invoke(attack.get(settings.get(mc)))!=-100) return;
            Object item=held.invoke(p);
            Object nbt=item==null?null:tag.invoke(item);
            if(nbt==null || !(Boolean)flag.invoke(nbt,"RustClearEtherwarp")) return;
            Object net=network.invoke(mc);
            if(net==null) return;
            boolean alreadySneaking=(Boolean)sneaking.invoke(p);
            Object rightClick=use.newInstance(item);
            Object release=alreadySneaking?null:pose.newInstance(p,stop);
            event.setCanceled(true);
            sync.invoke(controller.get(mc));
            send.invoke(net,look.newInstance(yaw.getFloat(p),pitch.getFloat(p),ground.getBoolean(p)));
            // A shift press can arrive before the next vanilla movement update.
            send.invoke(net,pose.newInstance(p,start));
            try {
                send.invoke(net,rightClick);
            } finally {
                if(release!=null) send.invoke(net,release);
            }
        }
    }

    private Object mc;
    private Field world, renderer, address;
    private Method server, lookup, maps, draw, color, depthOff, depthOn, alphaOn;
    private Class<?> data;
    private boolean failed,ready;
    private Field pixelsField, iconsField, localPlayer, xPos, zPos, oldX, oldZ, yaw, oldYaw;
    private Method iconX,iconZ;
    private final int[] palette=new int[256], before=new int[16384], frame=new int[16384];
    private final byte[] target=new byte[16384];
    private final java.nio.ByteBuffer rgba=org.lwjgl.BufferUtils.createByteBuffer(65536);
    private long start;
    private boolean animating;
    private Object lastMap;
    private int texture;
    private double ox=4,oz=4;
    private void prepare() throws Exception {
        Class<?> ent=type("entity.Entity"), vec=type("util.Vec4b"), mcColor=type("block.material.MapColor");
        localPlayer=mc.getClass().getField("field_71439_g");
        xPos=ent.getField("field_70165_t");zPos=ent.getField("field_70161_v");
        oldX=ent.getField("field_70169_q");oldZ=ent.getField("field_70166_s");
        yaw=ent.getField("field_70177_z");oldYaw=ent.getField("field_70126_B");
        pixelsField=data.getField("field_76198_e");iconsField=data.getField("field_76203_h");
        iconX=vec.getMethod("func_176112_b");iconZ=vec.getMethod("func_176113_c");
        Object[] colors=(Object[])mcColor.getField("field_76281_a").get(null);
        Method get=mcColor.getMethod("func_151643_b",int.class);
        for(int i=4;i<256;i++)if(colors[i/4]!=null)palette[i]=0xff000000|(Integer)get.invoke(colors[i/4],i%4);
    }
    static int blend(int a,int b,float f){
        if(f<=0)return a; if(a==b || f>=1)return b;
        if(a==0)return (b&0xffffff)|((int)(255*f)<<24);
        if(b==0)return (a&0xffffff)|((int)((a>>>24)*(1-f))<<24);
        int v=0;
        for(int i=0;i<32;i+=8)v|=(int)(((a>>>i)&255)*(1-f)+((b>>>i)&255)*f+.5f)<<i;
        return v;
    }
    boolean advance(Object map,byte[] now,long time){
        boolean initial=lastMap!=map;
        if(initial || !java.util.Arrays.equals(now,target)){
            System.arraycopy(frame,0,before,0,16384);
            System.arraycopy(now,0,target,0,16384);
            start=time-(initial?160000000L:0L);animating=true;lastMap=map;
        }
        if(!animating)return false;
        float t=Math.min(1f,(time-start)/160000000f);
        float f=t*t*(3-2*t);
        rgba.clear();
        for(int i=0;i<16384;i++){
            int c=frame[i]=blend(before[i],palette[target[i]&255],f);
            rgba.put((byte)(c>>16)).put((byte)(c>>8)).put((byte)c).put((byte)(c>>>24));
        }
        rgba.flip();animating=t<1;return true;
    }
    static float turn(float a,float b,float t){return a+(float)Math.IEEEremainder(b-a,360)*t;}
    private void arrow(float r){
        GL11.glBegin(GL11.GL_TRIANGLES);
        GL11.glVertex2f(0,r); GL11.glVertex2f(-r*.76f,-r*.78f); GL11.glVertex2f(0,-r*.42f);
        GL11.glVertex2f(0,r); GL11.glVertex2f(0,-r*.42f); GL11.glVertex2f(r*.76f,-r*.78f);
        GL11.glEnd();
    }
    private void smooth(Object map,float t)throws Exception{
        Object p=localPlayer.get(mc);
        java.util.Map<?,?> icons=(java.util.Map<?,?>)iconsField.get(map);
        if(p==null || icons.size()>1){draw.invoke(maps.invoke(renderer.get(mc)),map,false);return;}
        double x=xPos.getDouble(p),z=zPos.getDouble(p);
        if(!icons.isEmpty()){
            Object marker=icons.values().iterator().next();
            double dx=64+((Byte)iconX.invoke(marker))*.5-(x+200)*.625;
            double dz=64+((Byte)iconZ.invoke(marker))*.5-(z+200)*.625;
            // Dungeon grids are centered in 10-pixel steps. Ignore delayed icons during warps.
            if(dx>=2 && dx<=56 && Math.abs(Math.IEEEremainder(dx-4,10))<1)ox=4+10*Math.rint((dx-4)/10);
            if(dz>=2 && dz<=56 && Math.abs(Math.IEEEremainder(dz-4,10))<1)oz=4+10*Math.rint((dz-4)/10);
        }
        double px=ox+(200+oldX.getDouble(p)*(1-t)+x*t)*.625;
        double pz=oz+(200+oldZ.getDouble(p)*(1-t)+z*t)*.625;
        boolean upload=advance(map,(byte[])pixelsField.get(map),System.nanoTime());
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT|GL11.GL_TEXTURE_BIT|GL11.GL_COLOR_BUFFER_BIT|GL11.GL_CURRENT_BIT);
        try{
            GL11.glDisable(GL11.GL_ALPHA_TEST);GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glEnable(GL11.GL_BLEND);GL11.glBlendFunc(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            if(texture==0){
                texture=GL11.glGenTextures();GL11.glBindTexture(GL11.GL_TEXTURE_2D,texture);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MIN_FILTER,GL11.GL_NEAREST);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MAG_FILTER,GL11.GL_NEAREST);
                GL11.glTexImage2D(GL11.GL_TEXTURE_2D,0,GL11.GL_RGBA,128,128,0,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,rgba);
            }else{
                GL11.glBindTexture(GL11.GL_TEXTURE_2D,texture);
                if(upload)GL11.glTexSubImage2D(GL11.GL_TEXTURE_2D,0,0,0,128,128,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,rgba);
            }
            GL11.glColor4f(1,1,1,1); GL11.glBegin(GL11.GL_QUADS);
            GL11.glTexCoord2f(0,0);GL11.glVertex2f(0,0);GL11.glTexCoord2f(1,0);GL11.glVertex2f(128,0);
            GL11.glTexCoord2f(1,1);GL11.glVertex2f(128,128);GL11.glTexCoord2f(0,1);GL11.glVertex2f(0,128);
            GL11.glEnd();
            if(px>=0&&pz>=0&&px<=128&&pz<=128){
                GL11.glDisable(GL11.GL_TEXTURE_2D);GL11.glTranslated(px,pz,0);
                GL11.glRotatef(turn(oldYaw.getFloat(p),yaw.getFloat(p),t),0,0,1);
                GL11.glColor4f(0,0,0,.92f);arrow(4.6f);GL11.glColor4f(.35f,1,.46f,1);arrow(3.2f);
            }
        }finally{GL11.glPopAttrib();}
    }
    private static Class<?> type(String suffix) throws Exception {
        return Class.forName("net.minecraft."+suffix);
    }
    @Mod.EventHandler public void init(FMLInitializationEvent event) {
        try {
            Class<?> c=type("client.Minecraft"), gl=type("client.renderer.GlStateManager");
            mc=c.getMethod("func_71410_x").invoke(null);
            world=c.getField("field_71441_e");
            renderer=c.getField("field_71460_t");
            server=c.getMethod("func_147104_D");
            address=type("client.multiplayer.ServerData").getField("field_78845_b");
            data=type("world.storage.MapData");
            lookup=type("world.World").getMethod("func_72943_a",Class.class,String.class);
            maps=type("client.renderer.EntityRenderer").getMethod("func_147701_i");
            draw=type("client.gui.MapItemRenderer").getMethod("func_148250_a",data,boolean.class);
            color=gl.getMethod("func_179131_c",float.class,float.class,float.class,float.class);
            depthOff=gl.getMethod("func_179097_i");
            depthOn=gl.getMethod("func_179126_j");
            alphaOn=gl.getMethod("func_179141_d");
            Class<?> sr=type("client.gui.ScaledResolution");
            resolution=sr.getConstructor(c);
            factor=sr.getMethod("func_78325_e");
            height=sr.getMethod("func_78328_b");
            screen=c.getField("field_71462_r");
            loadPreferences();
            try {registerMapCommand();} catch(Exception e){e.printStackTrace();}
            MinecraftForge.EVENT_BUS.register(this);
            try {prepare();ready=true;}catch(Exception e){e.printStackTrace();}
        } catch(Exception e) { e.printStackTrace(); }
    }
    private final java.io.File prefs = new java.io.File("config/rustclear-map-size.txt");
    private int size=160, held;
    private boolean visible=true;

    private void loadPreferences() {
        // Older versions stored just the size.
        if(!prefs.isFile()) return;
        try(java.util.Scanner in=new java.util.Scanner(prefs)){
            if(in.hasNextInt()) size=adjusted(in.nextInt(),0);
            if(in.hasNextBoolean()) visible=in.nextBoolean();
        } catch(java.io.IOException e){System.err.println("[RustClear] Can't read map settings: "+e);}
    }

    private boolean savePreferences() {
        try(java.io.PrintWriter out=new java.io.PrintWriter(prefs)){
            out.println(size);
            out.println(visible);
            return !out.checkError();
        } catch(java.io.IOException e){
            System.err.println("[RustClear] Can't save map settings: "+e);
            return false;
        }
    }

    private String mapCommand(String[] args) throws Exception {
        Object current=server.invoke(mc);
        String host=current==null?null:(String)address.get(current);
        if(!"127.0.0.1:4972".equals(host) && !"localhost:4972".equalsIgnoreCase(host))
            return "Join RustClear to use /rcmap.";
        if(args.length!=0) return "Usage: /rcmap";
        visible=!visible;
        held=0;
        lastMap=null;
        String status=visible?"Corner map shown.":"Corner map hidden.";
        return savePreferences()?status:status+" Could not save this setting.";
    }

    // Use Forge's client command dispatcher so /rcmap never needs a server round trip.
    // Minecraft classes are available only at runtime in the standalone Forge build.
    private void registerMapCommand() throws Exception {
        Class<?> handler=Class.forName("net.minecraftforge.client.ClientCommandHandler");
        Class<?> command=type("command.ICommand");
        Method chat=type("command.ICommandSender").getMethod("func_145747_a",type("util.IChatComponent"));
        Constructor<?> message=type("util.ChatComponentText").getConstructor(String.class);
        Object toggle=Proxy.newProxyInstance(command.getClassLoader(),new Class<?>[]{command},(self,method,args)->{
            switch(method.getName()){
                case "func_71517_b": case "toString": return "rcmap";
                case "func_71518_a": return "/rcmap";
                case "func_71519_b": return true;
                case "func_71514_a": case "func_180525_a": return java.util.Collections.emptyList();
                case "func_82358_a": return false;
                case "func_71515_b":
                    chat.invoke(args[0],message.newInstance(mapCommand((String[])args[1])));
                    return null;
                case "hashCode": return System.identityHashCode(self);
                case "equals": return self==args[0];
                case "compareTo": return "rcmap".compareTo((String)command.getMethod("func_71517_b").invoke(args[0]));
                default: throw new UnsupportedOperationException(method.getName());
            }
        });
        handler.getMethod("func_71560_a",command).invoke(handler.getField("instance").get(null),toggle);
    }

    private Method factor, height;
    private Field screen;
    private Constructor<?> resolution;
    private Object full, info;
    private Object[] elements;
    private final float[][] saved=new float[3][3];
    private Method getX,getY,getScale,setX,setY,setScale,width,enabled;
    private boolean tried, docked;

    static int adjusted(int current,int dir) { return Math.min(256,Math.max(64,current+dir*8)); }
    private void resize() throws Exception {
        int dir=0;
        if(screen.get(mc)==null && (Keyboard.isKeyDown(Keyboard.KEY_LSHIFT)||Keyboard.isKeyDown(Keyboard.KEY_RSHIFT))) {
            if(Keyboard.isKeyDown(Keyboard.KEY_RBRACKET)) dir=1;
            if(Keyboard.isKeyDown(Keyboard.KEY_LBRACKET)) dir=-1;
        }
        if(dir!=0 && dir!=held){
            size=adjusted(size,dir);
            savePreferences();
        }
        held=dir;
    }
    private void setupOdin() throws Exception {
        tried=true;
        Class<?> m=Class.forName("me.odinmain.features.impl.dungeon.MapInfo");
        info=m.getField("INSTANCE").get(null);
        width=m.getMethod("access$getFullWidth",m);
        Object[] parts=new Object[3];
        String[] names={"FullHud","CompactSecrets","CompactScore"};
        for(int i=0;i<3;i++) parts[i]=m.getMethod("access$get"+names[i],m).invoke(null,info);
        Class<?> h=parts[0].getClass();
        enabled=h.getMethod("getEnabled");
        getX=h.getMethod("getX");getY=h.getMethod("getY");getScale=h.getMethod("getScale");
        setX=h.getMethod("setX",float.class);setY=h.getMethod("setY",float.class);setScale=h.getMethod("setScale",float.class);
        elements=parts;full=parts[0];
    }
    private void dock(float pixels,float unit) throws Exception {
        if(!tried) setupOdin();
        if(full==null || !(Boolean)enabled.invoke(full))return;
        float w=(Float)width.invoke(null,info);
        if(w<=0)return;
        for(int i=0;i<3;i++){
            Object h=elements[i];
            saved[i][0]=(Float)getX.invoke(h);saved[i][1]=(Float)getY.invoke(h);saved[i][2]=(Float)getScale.invoke(h);
        }
        docked=true;
        setX.invoke(full,6f*unit);
        setY.invoke(full,9f*unit+pixels);
        setScale.invoke(full,pixels/w);
        // Full HUD already includes secrets and score. Hide duplicates for this draw only.
        for(int i=1;i<3;i++)setX.invoke(elements[i],-10000f);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public void restore(RenderGameOverlayEvent.Post event) {
        if(!docked || event.type!=RenderGameOverlayEvent.ElementType.ALL)return;
        docked=false;
        try {
            for(int i=0;i<3;i++){
                Object h=elements[i];
                setX.invoke(h,saved[i][0]);setY.invoke(h,saved[i][1]);setScale.invoke(h,saved[i][2]);
            }
        } catch(Exception e){full=null;e.printStackTrace();}
    }
    @SubscribeEvent(priority=EventPriority.HIGHEST) public void hud(RenderGameOverlayEvent.Post event) {
        if(!visible || event.type!=RenderGameOverlayEvent.ElementType.ALL) return;
        try {
            Object w=world.get(mc), s=server.invoke(mc);
            if(w==null || s==null) return;
            String host=(String)address.get(s);
            if(!"127.0.0.1:4972".equals(host) && !"localhost:4972".equalsIgnoreCase(host)) return;

            if(failed) return;
            Object pixels=lookup.invoke(w,data,"map_1");
            if(pixels==null) return;
            resize();
            Object sr=resolution.newInstance(mc);
            float unit=(Integer)factor.invoke(sr);
            float side=Math.min(size,Math.max(64,((Integer)height.invoke(sr)-28)*0.82f));
            try {dock(side*unit,unit);} catch(ClassNotFoundException ignored){}
            catch(Exception | LinkageError e){full=null;e.printStackTrace();}
            boolean depth=GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
            GL11.glPushMatrix();
            try {
                depthOff.invoke(null);
                color.invoke(null,1f,1f,1f,1f);
                GL11.glTranslatef(6,6,0);
                GL11.glScalef(side/128f,side/128f,1);
                if(ready)try{smooth(pixels,event.partialTicks);}catch(Exception e){ready=false;e.printStackTrace();}
                if(!ready)draw.invoke(maps.invoke(renderer.get(mc)),pixels,false);
            } finally {
                GL11.glPopMatrix();
                if(depth) depthOn.invoke(null);
                alphaOn.invoke(null);
            }
        } catch(Exception e) { failed=true; e.printStackTrace(); }
    }
}
