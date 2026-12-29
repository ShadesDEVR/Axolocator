package dev.axolocator.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.List;

public final class AxolocatorScreen extends Screen {
    private static final int PW=560, PH=430, RH=40;
    private int px,py,scroll,panelW,panelH,controlsTop,listTop;
    private EditBox searchBox;
    public AxolocatorScreen(){ super(Component.literal("Axolocator")); }

    private void text(GuiGraphicsExtractor g,String s,int x,int y,int c){ g.text(font,fit(s,Math.max(20,panelW-44)),x,y,c); }
    private String fit(String s,int max){
        if(font.width(s)<=max)return s;
        String suffix="…"; int end=s.length();
        while(end>0&&font.width(s.substring(0,end)+suffix)>max)end--;
        return s.substring(0,end)+suffix;
    }
    private void button(GuiGraphicsExtractor g,String s,int x,int y,int w,int h,int color){
        g.fill(x,y,x+w,y+h,color);
        String label=fit(s,Math.max(12,w-12));
        text(g,label,x+(w-font.width(label))/2,y+(h-9)/2,0xFFF0FAFF);
    }
    private boolean narrow(){return panelW<500;}
    @Override protected void init(){
        panelW=Math.max(1,Math.min(PW,width-16));
        panelH=Math.max(1,Math.min(PH,height-16));
        px=Math.max(8,(width-panelW)/2); py=Math.max(8,(height-panelH)/2);
        controlsTop=92;
        listTop=narrow()?166:132;
        searchBox=new EditBox(font,px+16,py+60,Math.max(1,panelW-32),22,Component.literal("Axolotl search"));
        searchBox.setMaxLength(80);
        searchBox.setHint(Component.literal("Search: pink axolotl, blue axolotl, white axolotl"));
        searchBox.setValue(AxolocatorClient.query());
        searchBox.setResponder(AxolocatorClient::setQuery);
        addRenderableWidget(searchBox);
        setFocused(searchBox); searchBox.setFocused(true);
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g){
        int x=px,y=py,w=panelW,h=panelH;
        g.fill(0,0,width,height,0x99030A12);
        g.fill(x,y,x+w,y+h,0xF0111D2A);
        g.fill(x,y,x+w,y+4,0xFF35D9CF);
        text(g,"AXOLOCATOR",x+16,y+14,0xFFFFFFFF);
        text(g,"LIVE AXOLOTL RADAR  ·  "+(AxolocatorClient.highlightsEnabled()?"HIGHLIGHTS ON":"HIGHLIGHTS OFF"),x+16,y+33,0xFF8EA9C1);
        button(g,"RESCAN",x+w-94,y+14,78,27,0xFF205A64);
        if(narrow()){
            int gap=6,bw=(w-38)/2;
            button(g,"SELECT ALL",x+16,y+controlsTop,bw,27,0xFF24475A);
            button(g,"CLEAR",x+22+bw,y+controlsTop,bw,27,0xFF24475A);
            button(g,AxolocatorClient.highlightsEnabled()?"HIGHLIGHTS: ON":"HIGHLIGHTS: OFF",x+16,y+controlsTop+32,bw,27,
                    AxolocatorClient.highlightsEnabled()?0xFF176B60:0xFF60404A);
            button(g,"OUTLINE: "+AxolocatorClient.outlineColorName(),x+22+bw,y+controlsTop+32,bw,27,0xFF24475A);
        }else{
            int gap=6,bw=(w-32-gap*3)/4, bx=x+16;
            button(g,"SELECT ALL",bx,y+controlsTop,bw,27,0xFF24475A);
            button(g,"CLEAR SELECTION",bx+bw+gap,y+controlsTop,bw,27,0xFF24475A);
            button(g,AxolocatorClient.highlightsEnabled()?"HIGHLIGHTS ON":"HIGHLIGHTS OFF",bx+(bw+gap)*2,y+controlsTop,bw,27,
                    AxolocatorClient.highlightsEnabled()?0xFF176B60:0xFF60404A);
            button(g,"OUTLINE: "+AxolocatorClient.outlineColorName(),bx+(bw+gap)*3,y+controlsTop,bw,27,0xFF24475A);
        }
        g.fill(x+16,y+listTop-9,x+w-16,y+listTop-8,0xFF304657);
        text(g,"AXOLOTLS FOUND  ·  VARIANT COLOUR OUTLINES",x+18,y+listTop,0xFF83A6BE);
        List<AxolocatorClient.SearchResult> rs=AxolocatorClient.results();
        int top=y+listTop+18,footer=y+h-54;
        int visible=Math.max(0,Math.min(7,(footer-top-8)/RH));
        if(rs.isEmpty()){
            text(g,"No axolotls detected yet.",x+20,top+16,0xFFE6F4FA);
            text(g,"Move near loaded water areas or press RESCAN.",x+20,top+35,0xFF88A4BA);
            text(g,"Only entities currently loaded by your client can be found.",x+20,top+54,0xFF68849B);
        }else{
            for(int i=0;i<visible&&i+scroll<rs.size();i++){
                var r=rs.get(i+scroll); int ry=top+i*RH;
                boolean selected=!AxolocatorClient.selectionMode()||AxolocatorClient.isSelected(r);
                g.fill(x+16,ry,x+w-16,ry+RH-3,selected?0xFF1C3040:0xFF172431);
                g.fill(x+22,ry+10,x+36,ry+24,r.color());
                text(g,r.name(),x+44,ry+5,0xFFF0F8FC);
                String detail="X "+r.pos().getX()+"  Y "+r.pos().getY()+"  Z "+r.pos().getZ()+"  ·  "+AxolocatorClient.distance(r);
                text(g,detail,x+44,ry+21,0xFF9AB5C9);
            }
        }
        g.fill(x+16,footer,x+w-16,footer+1,0xFF304657);
        text(g,AxolocatorClient.nearbyMobSummary(),x+18,footer+9,0xFF9AB5C9);
        text(g,"/axolocator · /axolocator toggle · /axolocator scan · H toggles highlights",x+18,footer+27,0xFF718BA3);
        super.extractRenderState(g);
    }
    @Override public boolean mouseClicked(MouseButtonEvent click,boolean doubleClick){
        if(click.button()!=0)return super.mouseClicked(click,doubleClick);
        double mx=click.x(),my=click.y(); int x=px,y=py,w=panelW;
        if(mx>=x+w-94&&mx<=x+w-16&&my>=y+14&&my<=y+41){AxolocatorClient.rescan();scroll=0;return true;}
        if(narrow()){
            int bw=(w-38)/2,top=y+controlsTop;
            if(my>=top&&my<=top+27){
                if(mx>=x+16&&mx<=x+16+bw)AxolocatorClient.selectAll();
                else if(mx>=x+22+bw&&mx<=x+22+bw+bw)AxolocatorClient.clearSelection();
                return true;
            }
            if(my>=top+32&&my<=top+59){
                if(mx>=x+16&&mx<=x+16+bw)AxolocatorClient.toggleHighlights();
                else if(mx>=x+22+bw&&mx<=x+22+bw+bw)AxolocatorClient.cycleOutlineColor();
                return true;
            }
        }else if(my>=y+controlsTop&&my<=y+controlsTop+27){
            int gap=6,bw=(w-32-gap*3)/4,bx=x+16;
            if(mx>=bx&&mx<bx+bw)AxolocatorClient.selectAll();
            else if(mx>=bx+bw+gap&&mx<bx+(bw+gap)*2)AxolocatorClient.clearSelection();
            else if(mx>=bx+(bw+gap)*2&&mx<bx+(bw+gap)*3)AxolocatorClient.toggleHighlights();
            else if(mx>=bx+(bw+gap)*3&&mx<=x+w-16)AxolocatorClient.cycleOutlineColor();
            return true;
        }
        int top=y+listTop+18,footer=y+panelH-54;
        if(mx>=x+16&&mx<=x+w-16&&my>=top&&my<footer){
            int index=scroll+(int)((my-top)/RH);
            List<AxolocatorClient.SearchResult> rs=AxolocatorClient.results();
            if(index>=0&&index<rs.size())AxolocatorClient.toggleSelection(rs.get(index));
            return true;
        }
        return super.mouseClicked(click,doubleClick);
    }
    @Override public boolean mouseScrolled(double mx,double my,double horizontal,double vertical){
        int max=Math.max(0,AxolocatorClient.results().size()-7);
        scroll=Math.max(0,Math.min(max,scroll-(int)Math.signum(vertical)*3));
        return true;
    }
}